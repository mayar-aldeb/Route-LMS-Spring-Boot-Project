package org.test1.route_lms.Exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.client.HttpClientErrorException;

public class EnrollmentException extends HttpClientErrorException {
    public EnrollmentException(HttpStatus httpStatus, String message) {
        super(httpStatus,message);
    }
}
