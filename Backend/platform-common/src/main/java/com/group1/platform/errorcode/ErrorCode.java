package com.group1.platform.errorcode;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum ErrorCode {

    AUTH_001("AUTH_001", "Token expired"),
    AUTH_002("AUTH_002", "Invalid token"),

    FR_001("FR_001", "Franchise not found"),
    FR_002("FR_002", "Duplicate franchise code"),

    CT_001("CT_001", "Contract not found"),
    CT_002("CT_002", "Duplicate contract"),

    SYS_001("SYS_001", "Internal error"),
    SYS_002("SYS_002", "Dependency timeout");

    private final String code;
    private final String message;
}
