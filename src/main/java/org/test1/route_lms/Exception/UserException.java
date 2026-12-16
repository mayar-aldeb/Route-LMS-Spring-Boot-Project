package org.test1.route_lms.Exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.client.HttpClientErrorException;

public class UserException extends HttpClientErrorException {
    public UserException(HttpStatus httpStatus, String message) {
        super(httpStatus,message);
    }
}
