/**
 *
 * Copyright (c) 2021. 3rd Eye. All Rights Reserved.
 */
package com.thirdeye.vehicle.api.service.impl;

import javax.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.thirdeye.vehicle.api.entity.TenantSettings;
import com.thirdeye.vehicle.api.pojo.TenantConfig;
import com.thirdeye.vehicle.api.repository.TenantSettingsRepository;
import com.thirdeye.vehicle.api.service.TenantSettingsService;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@Transactional
public class TenantSettingServiceImpl implements TenantSettingsService {

  @Autowired
  TenantSettingsRepository tenantRepo;

  @Override
  public TenantSettings getTenantSettings(Integer tenantId) {
    return tenantRepo.findById(tenantId).orElse(null);
  }

  @Override
  public TenantConfig getTenantConfig(Integer tenantId) {

    try {
      String config = tenantRepo.getConfigById(tenantId);
      ObjectMapper mapper = new ObjectMapper();
      return mapper.readValue(config, TenantConfig.class);
    } catch (JsonProcessingException e) {
      log.error("Failed to read tenant config json", e);
      return null;
    }
  }
}
