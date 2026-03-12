package com.group1.app.metadata.controller.franchise;

import com.group1.app.common.response.ApiResponse;
import com.group1.app.metadata.dto.franchise.request.CreateSupplierMappingRequest;
import com.group1.app.metadata.dto.franchise.request.SupplierMappingDecisionRequest;
import com.group1.app.metadata.service.SupplierMappingRequestService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/franchise-service/{franchiseId}/supplier-requests")
@RequiredArgsConstructor
public class SupplierMappingRequestController {

    private final SupplierMappingRequestService service;

    @PostMapping
    public ApiResponse<Void> createRequest(
            @PathVariable UUID franchiseId,
            @RequestBody CreateSupplierMappingRequest request
    ) {

        service.requestSupplierChange(franchiseId, request);

        return ApiResponse.success(null);
    }

    @PostMapping("/decision")
    public ApiResponse<Void> processDecision(
            @RequestBody SupplierMappingDecisionRequest request
    ) {

        service.processDecision(request);

        return ApiResponse.success(null);
    }
}
