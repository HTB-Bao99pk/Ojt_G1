package com.group1.platform.response;

import lombok.*;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ErrorDetail {

    private String errorCode;
    private String message;

}
