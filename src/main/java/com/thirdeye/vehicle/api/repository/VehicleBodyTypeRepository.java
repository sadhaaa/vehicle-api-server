package com.thirdeye.vehicle.api.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import com.thirdeye.vehicle.api.entity.VehicleBodyType;

@Repository
public interface VehicleBodyTypeRepository extends JpaRepository<VehicleBodyType, String> {
}
