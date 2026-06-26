/**
 *
 * Copyright (c) 2021 3rd Eye. All Rights Reserved.
 */
package com.thirdeye.vehicle.api.service.impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.thirdeye.api.common.exception.ResourceNotFoundException;
import com.thirdeye.vehicle.api.entity.Vehicle;
import com.thirdeye.vehicle.api.entity.VehicleHealthNotification;
import com.thirdeye.vehicle.api.model.HealthNotification;
import com.thirdeye.vehicle.api.repository.UserRepository;
import com.thirdeye.vehicle.api.repository.VehicleHealthNotificationRepository;
import com.thirdeye.vehicle.api.repository.VehicleRepository;
import com.thirdeye.vehicle.api.service.VehicleHealthService;
import com.thirdeye.vehicle.api.util.VideoHealthNotificationMapper;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@Transactional
public class VehicleHealthServiceImpl implements VehicleHealthService {

  @Autowired
  VehicleRepository vehicleRepo;

  @Autowired
  VehicleHealthNotificationRepository vehicleHealthNotificationRepo;

  @Autowired
  UserRepository userRepo;

  @Autowired
  VideoHealthNotificationMapper vhnMapper;

  @Override
  public long saveVehicleHealtNotification(HealthNotification healthNotification) {

    // some sanity checking on input
    vehicleRepo.findById(healthNotification.getVehicleId())
        .orElseThrow(() -> new ResourceNotFoundException(Vehicle.class, healthNotification.getVehicleId()));

    //
    // Save the vehicle health notification incident
    //
    VehicleHealthNotification newVHN = vhnMapper.toVideoHealthNotification(healthNotification);
    vehicleHealthNotificationRepo.save(newVHN);

    return 0;
  }

}
