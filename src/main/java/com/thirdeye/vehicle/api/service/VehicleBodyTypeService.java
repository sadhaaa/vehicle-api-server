package com.thirdeye.vehicle.api.service;

import java.util.List;
import com.thirdeye.vehicle.api.entity.VehicleBodyType;

public interface VehicleBodyTypeService {
  public List<VehicleBodyType> getAllBodyType();

  VehicleBodyType getBodyTypeByCode(String bodyTypeCode);
}
