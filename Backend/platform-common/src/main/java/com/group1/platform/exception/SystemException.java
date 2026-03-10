package com.group1.platform.exception;

import com.group1.platform.errorcode.ErrorCode;
import org.springframework.http.HttpStatus;

public class SystemException extends BaseException {

    public SystemException(ErrorCode errorCode) {
        super(errorCode, HttpStatus.INTERNAL_SERVER_ERROR);
    }

}
