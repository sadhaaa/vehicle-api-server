package com.thirdeye.vehicle.api.repository.impl;

import javax.persistence.EntityManager;
import org.springframework.beans.factory.annotation.Autowired;
import com.thirdeye.vehicle.api.entity.Vehicle;
import com.thirdeye.vehicle.api.repository.ExtendedVehicleRepository;

public class ExtendedVehicleRepositoryImpl implements ExtendedVehicleRepository {
  
  @Autowired
  EntityManager em;

  @Override
  public void detachVehicle(Vehicle v) {
    em.detach(v);
  }

}
