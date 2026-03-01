package com.group1.metadataservice.controller;

import com.group1.metadataservice.common.response.ApiResponse;
import com.group1.metadataservice.model.dto.EffectiveConfigDTO;
import com.group1.metadataservice.service.ConfigMergeService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/configs")
public class ConfigController {

    private final ConfigMergeService configService;

    // GET /configs/effective?key=timeout&region=VN
    @GetMapping("/effective")
    public ApiResponse<EffectiveConfigDTO> getEffectiveConfig(
            @RequestParam String key,
            @RequestParam String region
    ) {
        return ApiResponse.success(
                configService.getEffectiveConfig(key, region)
        );
    }
}
