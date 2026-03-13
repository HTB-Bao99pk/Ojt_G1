package com.group1.app.metadata.dto.contract.response;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public record ContractResponse(
        String contractNumber,
        UUID franchiseId,
        LocalDate startDate,
        LocalDate endDate,
        BigDecimal royaltyRate,
        String status
) {}
