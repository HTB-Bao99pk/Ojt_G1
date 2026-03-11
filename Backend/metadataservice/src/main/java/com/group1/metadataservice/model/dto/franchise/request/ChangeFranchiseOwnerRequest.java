package com.group1.metadataservice.model.dto.franchise.request;

import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;
import java.util.UUID;

public record ChangeFranchiseOwnerRequest(

        @NotNull
        UUID newOwnerId,

        @NotNull
        String role,

        @NotNull
        LocalDate effectiveDate
) {
}
