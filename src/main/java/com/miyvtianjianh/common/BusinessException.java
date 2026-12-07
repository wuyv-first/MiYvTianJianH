package com.miyvtianjianh.common;

import lombok.Getter;

@Getter
public class BusinessException extends RuntimeException {

    private final int code;

    public BusinessException(ErrorCode errorCode) {
        super(errorCode.message);
        this.code = errorCode.code;
    }

    public BusinessException(int code, String message) {
        super(message);
        this.code = code;
    }

    public BusinessException(ErrorCode errorCode, String message) {
        super(message);
        this.code = errorCode.code;
    }

    public static void throwIf(boolean condition, ErrorCode code) {
        if (condition) throw new BusinessException(code);
    }
}