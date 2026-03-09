package com.group1.platform.exception;

import com.group1.platform.errorcode.ErrorCode;
import org.springframework.http.HttpStatus;

public class BusinessException extends BaseException {

    public BusinessException(ErrorCode errorCode) {
        super(errorCode, HttpStatus.BAD_REQUEST);
    }

    public BusinessException(ErrorCode errorCode, HttpStatus status) {
        super(errorCode, status);
    }

}
