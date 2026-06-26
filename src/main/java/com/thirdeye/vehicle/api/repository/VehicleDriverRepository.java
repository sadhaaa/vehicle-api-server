package com.thirdeye.vehicle.api.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import com.thirdeye.vehicle.api.entity.VehicleDriver;

@Repository
public interface VehicleDriverRepository extends JpaRepository<VehicleDriver, Long> {
}
