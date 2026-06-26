package com.thirdeye.vehicle.api.repository;

import com.thirdeye.vehicle.api.entity.Vehicle;

public interface ExtendedVehicleRepository {
  void detachVehicle(Vehicle v);
}
