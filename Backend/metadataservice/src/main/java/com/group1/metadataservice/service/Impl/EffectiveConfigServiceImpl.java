package com.group1.metadataservice.service.Impl;

import com.group1.metadataservice.model.dto.EffectiveConfigDTO;
import com.group1.metadataservice.model.entity.BaseConfig.BaseConfig;
import com.group1.metadataservice.model.entity.RegionOverride.RegionOverride;
import com.group1.metadataservice.service.BaseConfigService;
import com.group1.metadataservice.service.ConfigMergeService;
import com.group1.metadataservice.service.EffectiveConfigService;
import com.group1.metadataservice.service.RegionOverrideService;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class EffectiveConfigServiceImpl implements EffectiveConfigService {
    private final BaseConfigService baseService;
    private final RegionOverrideService regionService;
    private final ConfigMergeService mergeService;

    @Override
    @Cacheable(value = "effective-config", key = "#key + '-' + #regionCode")
    public EffectiveConfigDTO getEffectiveConfig(String key, String regionCode) {

        BaseConfig base = baseService.getByKey(key);

        RegionOverride override = null;

        if (regionCode != null) {
            override = regionService
                    .getByKeyAndRegion(key, regionCode)
                    .orElse(null);
        }

        return mergeService.mergeConfigs(base, override);
    }
}
