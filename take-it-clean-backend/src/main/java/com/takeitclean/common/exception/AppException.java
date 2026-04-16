package com.takeitclean.common.exception;

import lombok.Getter;
import org.springframework.http.HttpStatus;

@Getter
public class AppException extends RuntimeException {
    private final String errorCode;
    private final HttpStatus httpStatus;

    public AppException(String errorCode, String message, HttpStatus httpStatus) {
        super(message);
        this.errorCode = errorCode;
        this.httpStatus = httpStatus;
    }

    public static AppException unauthorized(String message) {
        return new AppException(ErrorCode.AUTH_001, message, HttpStatus.UNAUTHORIZED);
    }

    public static AppException forbidden(String message) {
        return new AppException(ErrorCode.AUTH_002, message, HttpStatus.FORBIDDEN);
    }

    public static AppException notFound(String message) {
        return new AppException(ErrorCode.NOT_FOUND, message, HttpStatus.NOT_FOUND);
    }

    public static AppException conflict(String message) {
        return new AppException(ErrorCode.CONFLICT_001, message, HttpStatus.CONFLICT);
    }

    public static AppException badRequest(String message) {
        return new AppException(ErrorCode.VALIDATION_001, message, HttpStatus.BAD_REQUEST);
    }
}
