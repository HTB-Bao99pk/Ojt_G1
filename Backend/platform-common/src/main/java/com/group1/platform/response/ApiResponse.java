package com.group1.platform.response;

import lombok.*;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ApiResponse<T> {

    private boolean success;

    private Metadata metadata;

    private T data;

    private ErrorDetail error;

}
