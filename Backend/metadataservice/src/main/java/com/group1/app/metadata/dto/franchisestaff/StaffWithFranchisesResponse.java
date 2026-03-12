package com.group1.app.metadata.dto.franchisestaff;

import com.fasterxml.jackson.databind.JsonNode;

import java.util.List;

public record StaffWithFranchisesResponse(

        JsonNode staff,

        List<FranchiseDTO> franchises

) {}
