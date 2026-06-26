package com.thirdeye.vehicle.api.service;

import java.util.List;
import org.springframework.data.domain.PageRequest;
import com.thirdeye.vehicle.api.entity.Staff;
import com.thirdeye.vehicle.api.model.DriverFilter;
import com.thirdeye.vehicle.api.model.DriverInfo;

public interface StaffService {

  List<Staff> getAllDrivers(DriverFilter driverFilter, PageRequest pageRequest);

  Staff updateDriverInfo(Long driverId, DriverInfo driverInfo);
}
