package com.group1.platform.exception;

import com.group1.platform.errorcode.ErrorCode;
import com.group1.platform.response.*;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<ApiResponse<?>> handleBusinessException(BusinessException ex) {

        String requestId = MDC.get("requestId");

        ApiResponse<?> response = ApiResponse.builder()
                .success(false)
                .metadata(buildMetadata(requestId))
                .error(buildError(ex.getErrorCode()))
                .build();

        return ResponseEntity
                .status(ex.getHttpStatus())
                .body(response);
    }

    @ExceptionHandler(SystemException.class)
    public ResponseEntity<ApiResponse<?>> handleSystemException(SystemException ex) {

        log.error("System exception", ex);

        String requestId = MDC.get("requestId");

        ApiResponse<?> response = ApiResponse.builder()
                .success(false)
                .metadata(buildMetadata(requestId))
                .error(buildError(ex.getErrorCode()))
                .build();

        return ResponseEntity
                .status(ex.getHttpStatus())
                .body(response);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiResponse<?>> handleUnknownException(Exception ex) {

        log.error("Unhandled exception", ex);

        String requestId = MDC.get("requestId");

        ApiResponse<?> response = ApiResponse.builder()
                .success(false)
                .metadata(buildMetadata(requestId))
                .error(buildError(ErrorCode.SYS_001))
                .build();

        return ResponseEntity
                .internalServerError()
                .body(response);
    }

    private Metadata buildMetadata(String requestId) {
        return Metadata.builder()
                .requestId(requestId)
                .timestamp(Instant.now())
                .build();
    }

    private ErrorDetail buildError(ErrorCode code) {
        return ErrorDetail.builder()
                .errorCode(code.getCode())
                .message(code.getMessage())
                .build();
    }

}
