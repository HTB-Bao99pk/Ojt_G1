package com.group1.metadataservice.service.Impl;

import com.group1.metadataservice.common.exception.ApiException;
import com.group1.metadataservice.common.exception.ErrorCode;
import com.group1.metadataservice.model.entity.BaseConfig.BaseConfig;
import com.group1.metadataservice.repository.BaseConfig.BaseConfigRepository;
import com.group1.metadataservice.service.BaseConfigService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class BaseConfigServiceImpl implements BaseConfigService {
    private final BaseConfigRepository repo;

    @Transactional
    public void update(String key, String value) {

        try {
            BaseConfig config = repo.findByConfigKey(key)
                    .orElseThrow(() -> new ApiException(ErrorCode.CONFIG_NOT_FOUND));

            config.setConfigValue(value);

        } catch (ObjectOptimisticLockingFailureException ex) {
            throw new ApiException(ErrorCode.CONFIG_CONFLICT);
        }
    }

    @Override
    public BaseConfig getByKey(String key) {
        return repo.findByConfigKey(key)
                .orElseThrow(() -> new ApiException(ErrorCode.CONFIG_NOT_FOUND));
    }
}
