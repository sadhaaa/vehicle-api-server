/**
 * Copyright (c) 2021. 3rd Eye. All Rights Reserved.
 */

package com.thirdeye.vehicle.api.repository;


import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import com.thirdeye.vehicle.api.entity.VehicleHealthNotification;

@Repository
public interface VehicleHealthNotificationRepository extends JpaRepository<VehicleHealthNotification, Long> {

  VehicleHealthNotification findFirstByIncidentId(Long incidentId);

}
