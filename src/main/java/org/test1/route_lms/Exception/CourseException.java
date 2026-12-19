package org.test1.route_lms.Exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.client.HttpClientErrorException;

public class CourseException extends HttpClientErrorException {
    public CourseException(HttpStatus httpStatus, String message) {
        super(httpStatus,message);
    }
}
