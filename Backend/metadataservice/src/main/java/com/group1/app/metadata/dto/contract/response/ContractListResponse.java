package com.group1.app.metadata.dto.contract.response;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

public record ContractListResponse(
        UUID contractId,
        String contractNumber,
        UUID franchiseId,
        String franchiseCode,
        String status,
        LocalDate startDate,
        LocalDate endDate,
        LocalDateTime createdAt,
        String createdBy,
        LocalDateTime activatedAt,
        String activatedBy
) {}