package com.group1.app.metadata.dto;

import com.group1.app.metadata.dto.FranchiseDto;
import com.group1.app.metadata.entity.franchise.Franchise;

import java.util.List;

public record StaffWithFranchisesResponse(
        Object staff,
        List<FranchiseDto> franchises
) {}
