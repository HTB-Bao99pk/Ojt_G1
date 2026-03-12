package com.group1.app.metadata.controller.franchise;

import com.group1.app.common.response.ApiResponse;
import com.group1.app.metadata.dto.franchisestaff.StaffWithFranchisesResponse;
import com.group1.app.metadata.entity.franchisestaff.FranchiseStaff;
import com.group1.app.metadata.service.FranchiseStaffService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/franchise-service/franchise-staff")
@RequiredArgsConstructor
public class FranchiseStaffController {

    private final FranchiseStaffService staffService;

    @PostMapping
    public ResponseEntity<ApiResponse<FranchiseStaff>> create(@RequestBody FranchiseStaff request) {

        UUID franchiseId = request.getFranchise().getId();

        FranchiseStaff result = staffService.assignStaff(franchiseId, request.getStaffId());

        return ResponseEntity.ok(
                ApiResponse.success(result)
        );
    }

    @GetMapping("/franchise/{franchiseId}")
    public ResponseEntity<ApiResponse<List<FranchiseStaff>>> getByFranchise(
            @PathVariable UUID franchiseId) {

        List<FranchiseStaff> result = staffService.getAllByFranchiseId(franchiseId);

        return ResponseEntity.ok(
                ApiResponse.success(result)
        );
    }

    @GetMapping("/staff/{staffId}/franchise")
    public ResponseEntity<ApiResponse<StaffWithFranchisesResponse>>
    getFranchiseByStaffId(@PathVariable String staffId) {

        StaffWithFranchisesResponse result =
                staffService.getFranchiseByStaffId(staffId);

        return ResponseEntity.ok(
                ApiResponse.success(result)
        );
    }
}