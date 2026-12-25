package org.test1.route_lms.serviceImpl;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.test1.route_lms.Exception.EnrollmentException;
import org.test1.route_lms.dto.certificate.CertificateResponse;
import org.test1.route_lms.model.Certificate;
import org.test1.route_lms.model.Enrollment;
import org.test1.route_lms.repository.CertificateRepo;
import org.test1.route_lms.service.CertificateService;

import java.security.SecureRandom;

@Service
@RequiredArgsConstructor
public class CertificateServiceImpl implements CertificateService {
    private final CertificateRepo certificateRepo;
    private static final String CHARACTERS = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";
    private static final SecureRandom RANDOM = new SecureRandom();

    private String generateCode() {
        StringBuilder code = new StringBuilder(8);
        for (int i = 0; i < 8; i++) {
            code.append(CHARACTERS.charAt(RANDOM.nextInt(CHARACTERS.length())));
        }
        String certificateCode = code.toString();
        if(certificateRepo.existsByVerificationCode(certificateCode)){
            certificateCode=generateCode();
        }
        return certificateCode;
    }

    @Override
    public CertificateResponse getCertificate(String certificateCode) {
        Certificate certificate =certificateRepo.findByVerificationCode(certificateCode).orElseThrow(()->new EnrollmentException(HttpStatus.NOT_FOUND,"certificate not found"));
        Enrollment enrollment = certificate.getEnrollment();
        CertificateResponse certificateResponse = new CertificateResponse();
        certificateResponse.setFinalGrade(certificate.getFinalGrade());
        certificateResponse.setIssueDate(certificate.getIssuedAt());
        certificateResponse.setCourseTitle(enrollment.getCohort().getCourse().getTitle());
        certificateResponse.setStudentName(enrollment.getStudent().getFullName());
        return certificateResponse;
    }

    @Override
    public Certificate createCertificate(Enrollment enrollment) {
        Certificate certificate = Certificate.builder()
                .enrollment(enrollment)
                .finalGrade(enrollment.getFinalGrade())
                .verificationCode(generateCode())
                .build();
        return certificateRepo.save(certificate);
    }
}
