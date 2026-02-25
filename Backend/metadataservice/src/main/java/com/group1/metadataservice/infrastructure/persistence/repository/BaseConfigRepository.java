package com.group1.metadataservice.infrastructure.persistence.repository;

import com.group1.metadataservice.infrastructure.persistence.entity.BaseConfig;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface BaseConfigRepository extends JpaRepository<BaseConfig, UUID> {

    Optional<BaseConfig> findByConfigKey(String key);

    List<BaseConfig> findByConfigGroup(String group);
}
