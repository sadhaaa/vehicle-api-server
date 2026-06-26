package com.thirdeye.vehicle.api.service.impl;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.thirdeye.vehicle.api.entity.VehicleBodyType;
import com.thirdeye.vehicle.api.repository.VehicleBodyTypeRepository;
import com.thirdeye.vehicle.api.service.VehicleBodyTypeService;

@Service
@Transactional
public class VehicleBodyTypeServiceImpl implements VehicleBodyTypeService {

  @Autowired
  private VehicleBodyTypeRepository vehicleBodyTypeRepo;

  @Override
  public List<VehicleBodyType> getAllBodyType() {
    return vehicleBodyTypeRepo.findAll();
  }

  @Override
  public VehicleBodyType getBodyTypeByCode(String bodyTypeCode) {
    return vehicleBodyTypeRepo.findById(bodyTypeCode).orElse(null);
  }
}
