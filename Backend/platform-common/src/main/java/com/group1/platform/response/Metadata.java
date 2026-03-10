package com.group1.platform.response;

import lombok.*;

import java.time.Instant;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class Metadata {

    private String requestId;
    private Instant timestamp;

}
