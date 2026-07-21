package com.transport.shared.exception;

import lombok.Getter;

/**
 * @author bikalpa.chaudharii
 * @project TransPortPro
 * @created 26/7/20
 */
@Getter
public class BusinessException extends RuntimeException{
    private final String errorCode;
    private final int status;

    public BusinessException(String message, String errorCode, int status) {
        super(message);
        this.errorCode = errorCode;
        this.status = status;
    }

    public BusinessException(String message, String errorCode) {
        this(message, errorCode, 400);
    }
}
