/**
 *
 * Copyright (c) 2021.  3rd Eye. All Rights Reserved.
 */
package com.thirdeye.vehicle.api.repository;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;
import com.thirdeye.vehicle.api.entity.TenantSettings;

public interface TenantSettingsRepository extends CrudRepository<TenantSettings, Integer> {

  @Query("SELECT t.config FROM TenantSettings t where t.tenantId = :id")
  String  getConfigById(@Param("id") Integer id);
}
