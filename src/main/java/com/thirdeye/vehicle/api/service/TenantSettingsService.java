/**
 *
 * Copyright (c) 2021. 3rd Eye. All Rights Reserved.
 */
package com.thirdeye.vehicle.api.service;

import org.springframework.cache.annotation.Cacheable;
import com.thirdeye.vehicle.api.entity.TenantSettings;
import com.thirdeye.vehicle.api.pojo.TenantConfig;


public interface TenantSettingsService {

  @Cacheable(value = "tenantSettings")
  TenantSettings getTenantSettings(Integer tenantId);

  @Cacheable(value = "tenantConfig")
  TenantConfig getTenantConfig(Integer tenantId);

}
