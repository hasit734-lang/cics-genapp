package com.genapp.common;

import org.springframework.http.HttpStatus;

public class GenAppException extends RuntimeException {
    private final String returnCode;
    private final HttpStatus status;

    public GenAppException(String returnCode, HttpStatus status, String message) {
        super(message);
        this.returnCode = returnCode;
        this.status = status;
    }

    public String getReturnCode() {
        return returnCode;
    }

    public HttpStatus getStatus() {
        return status;
    }

    public static GenAppException notFound(String message) {
        return new GenAppException("01", HttpStatus.NOT_FOUND, message);
    }

    public static GenAppException conflict(String message) {
        return new GenAppException("02", HttpStatus.CONFLICT, message);
    }

    public static GenAppException foreignKeyViolation(String message) {
        return new GenAppException("70", HttpStatus.UNPROCESSABLE_ENTITY, message);
    }

    public static GenAppException validation(String message) {
        return new GenAppException("98", HttpStatus.BAD_REQUEST, message);
    }

    public static GenAppException unsupported(String message) {
        return new GenAppException("99", HttpStatus.METHOD_NOT_ALLOWED, message);
    }
}
