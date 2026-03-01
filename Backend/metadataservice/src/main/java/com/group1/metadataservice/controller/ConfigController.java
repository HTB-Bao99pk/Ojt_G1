package com.group1.metadataservice.controller;

import com.group1.metadataservice.common.response.ApiResponse;
import com.group1.metadataservice.model.dto.EffectiveConfigDTO;
import com.group1.metadataservice.service.EffectiveConfigService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("api/metadata")
public class ConfigController {

    private final EffectiveConfigService effectiveConfigService;

    // GET /api/metadata/effective?key=timeout&region=VN
    @GetMapping("/effective")
    public ApiResponse<EffectiveConfigDTO> getEffectiveConfig(
            @RequestParam String key,
            @RequestParam(required = false) String region
    ) {
        return ApiResponse.success(
                effectiveConfigService.getEffectiveConfig(key, region)
        );
    }
}
