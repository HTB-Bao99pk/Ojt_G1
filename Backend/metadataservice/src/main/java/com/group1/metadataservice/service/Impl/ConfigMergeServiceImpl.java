package com.group1.metadataservice.service.Impl;

import com.group1.metadataservice.common.exception.ApiException;
import com.group1.metadataservice.common.exception.ErrorCode;
import com.group1.metadataservice.model.dto.EffectiveConfigDTO;
import com.group1.metadataservice.model.entity.BaseConfig.BaseConfig;
import com.group1.metadataservice.model.entity.RegionOverride.RegionOverride;
import com.group1.metadataservice.repository.BaseConfig.BaseConfigRepository;
import com.group1.metadataservice.repository.RegionOverride.RegionOverrideRepository;
import com.group1.metadataservice.service.ConfigMergeService;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ConfigMergeServiceImpl implements ConfigMergeService {

    private final BaseConfigRepository baseRepo;
    private final RegionOverrideRepository regionRepo;

    @Override
    public EffectiveConfigDTO mergeConfigs(
            @NonNull BaseConfig baseConfig,
            RegionOverride regionOverride) {

        // Start with base config values
        EffectiveConfigDTO effective = EffectiveConfigDTO.builder()
                .configKey(baseConfig.getConfigKey())
                .configValue(baseConfig.getConfigValue())
                .configType(baseConfig.getConfigType())
                .configGroup(baseConfig.getConfigGroup())
                .description(baseConfig.getDescription())
                .isOverridden(false)
                .build();

        // Apply override if present and has non-null values
        if (regionOverride != null) {
            if (regionOverride.getOverrideValue() != null) {
                effective.setConfigValue(regionOverride.getOverrideValue());
                effective.setIsOverridden(true);
            }

            if (regionOverride.getEnabled() != null) {
                effective.setEnabled(regionOverride.getEnabled());
            }

            effective.setRegionCode(regionOverride.getRegionCode());
        }

        return effective;
    }

    @Override
    public EffectiveConfigDTO getEffectiveConfig(String key, String regionCode) {
        BaseConfig base = baseRepo.findByConfigKey(key)
                .orElseThrow(() -> new ApiException(ErrorCode.CONFIG_NOT_FOUND));

        RegionOverride override =
                regionRepo.findByBaseConfig_ConfigKeyAndRegionCode(key, regionCode).orElse(null);

        return mergeConfigs(base, override);
    }
}

