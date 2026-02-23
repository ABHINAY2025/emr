package com.fisec_sse.exception;

import com.fisec_sse.entity.ValidationErrorCode;

public class ValidationException extends RuntimeException {

    private final ValidationErrorCode errorCode;
    private String invalidValue;   // 🔥 for ML / correction

    // Existing constructor
    public ValidationException(ValidationErrorCode errorCode) {
        super(errorCode.name());
        this.errorCode = errorCode;
    }

    // 🔥 New constructor for passing invalid data
    public ValidationException(ValidationErrorCode errorCode,
                               String invalidValue) {
        super(errorCode.name());
        this.errorCode = errorCode;
        this.invalidValue = invalidValue;
    }

    public ValidationErrorCode getErrorCode() {
        return errorCode;
    }

    public String getInvalidValue() {
        return invalidValue;
    }
}