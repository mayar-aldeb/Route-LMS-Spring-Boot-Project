package org.test1.route_lms.secuirty.service;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;
import org.test1.route_lms.Exception.UserException;
import org.test1.route_lms.secuirty.config.JwtProperties;
import org.test1.route_lms.secuirty.dto.LoginAttempt;
import org.test1.route_lms.secuirty.dto.LoginRequest;

import javax.crypto.SecretKey;
import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class JwtService {
    private final JwtProperties jwtProperties;
    private final SecretKey secretKey;
    private final ConcurrentHashMap<String, LoginAttempt> attempts = new ConcurrentHashMap<>();


    public JwtService(JwtProperties jwtProperties) {
        this.jwtProperties = jwtProperties;
        this.secretKey = Keys.hmacShaKeyFor(Decoders.BASE64.decode(jwtProperties.getSecretKey()));
    }

    public String generateToken(UserDetails userDetails) {
        List<String> roles = userDetails.getAuthorities()
                .stream()
                .map(GrantedAuthority::getAuthority)
                .toList();
        Date now = new Date();
        return Jwts.builder()
                .subject(userDetails.getUsername())
                .issuedAt(now)
                .expiration(new Date(now.getTime()+jwtProperties.getExpirationMs()))
                .issuer(jwtProperties.getIssuer())
                .claim("roles",roles)
                .signWith(secretKey)
                .compact();
    }

    public long getExpirationMs() {
        return jwtProperties.getExpirationMs();
    }

    public String extractEmailFromToken(String token){
        return Jwts.parser()
                .verifyWith(secretKey)
                .build()
                .parseSignedClaims(token)
                .getPayload()
                .getSubject();
    }

    public void loginFailure(LoginRequest loginRequest){
        String email = loginRequest.getEmail();
        attempts.computeIfPresent(email, (_, attempt)->{
            LocalDateTime now = LocalDateTime.now();
            if (attempt.getFirstFailedAt().plusMinutes(jwtProperties.getTimeBeforeRelogin()).isAfter(now)
                    && attempt.getFailedAttempts() >= jwtProperties.getFailedAttempts())
                throw new UserException(HttpStatus.TOO_MANY_REQUESTS, "Too many failed login attempts. Try again later.");
            if (attempt.getFirstFailedAt().plusMinutes(jwtProperties.getTimeBeforeRelogin()).isBefore(now)) {
                return null;
            }
        return attempt;
        });
    }

    public void incrementFailedAttempts(String email){
        attempts.compute(email, (_, attempt) -> {
            LocalDateTime now = LocalDateTime.now();
            if (attempt == null ||
                    !attempt.getFirstFailedAt()
                            .plusMinutes(jwtProperties.getTimeBeforeRelogin())
                            .isAfter(now)) {
                LoginAttempt newAttempt = new LoginAttempt();
                newAttempt.setFailedAttempts(1);
                newAttempt.setFirstFailedAt(now);
                return newAttempt;
            }
            attempt.setFailedAttempts(attempt.getFailedAttempts() + 1);
            return attempt;
        });
    }

    public void resetFailedAttempts(String email) {
        attempts.remove(email);
    }


}
