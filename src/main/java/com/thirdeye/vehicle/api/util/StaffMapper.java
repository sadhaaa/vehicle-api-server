/**
 *
 * Copyright (c) 2021. 3rd Eye. All Rights Reserved.
 */
package com.thirdeye.vehicle.api.util;

import java.util.List;
import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.mapstruct.factory.Mappers;
import org.springframework.util.CollectionUtils;
import com.thirdeye.api.common.util.DateMapper;
import com.thirdeye.vehicle.api.entity.Staff;
import com.thirdeye.vehicle.api.entity.VehicleDriver;
import com.thirdeye.vehicle.api.model.DriverInfo;

@Mapper(componentModel = "spring", uses = {DateMapper.class})
public interface StaffMapper {

  StaffMapper MAPPER = Mappers.getMapper(StaffMapper.class);

  @Mapping(source = "staff.division.name", target = "divisionName")
  @Mapping(
      expression = "java(com.thirdeye.api.common.util.CommonUtil.formatDisplayName(staff.getLastName(), staff.getFirstName()))",
      target = "displayName")
  @Mapping(expression = "java(mapLastVehicleName(staff))", target = "vehicleName")
  @Mapping(expression = "java(mapVehicleId(staff))", target = "vehicleId")
  @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
  DriverInfo toModelDriverInfo(Staff staff);

  @Mapping(target = "vehicleId", ignore = true)
  @Mapping(expression = "java(mapLastVehicleName(staff))", target = "vehicleName")
  @Mapping(source = "staff.division.name", target = "divisionName")
  @Mapping(
      expression = "java(com.thirdeye.api.common.util.CommonUtil.formatDisplayName(staff.getLastName(), staff.getFirstName()))",
      target = "displayName")
  DriverInfo toModelDriverInfoWithoutVehicle(Staff staff);

  default String mapVehicleName(Staff staff) {
    VehicleDriver vehicleDriver = getFirstVehicleDriver(staff);
    if (vehicleDriver != null && vehicleDriver.getVehicle() != null) {
      return vehicleDriver.getVehicle().getName();
    } else {
      return null;
    }
  }
  
  
  default String mapLastVehicleName(Staff staff) {
	    VehicleDriver vehicleDriver = getLastVehicleDriver(staff);
	    if (vehicleDriver != null && vehicleDriver.getVehicle() != null) {
	      return vehicleDriver.getVehicle().getName();
	    } else {
	      return null;
	    }
	  }

  default Long mapVehicleId(Staff staff) {
    VehicleDriver vehicleDriver = getFirstVehicleDriver(staff);
    if (vehicleDriver == null) {
      return null;
    } else {
      return vehicleDriver.getVehicleId();
    }
  }

  private VehicleDriver getFirstVehicleDriver(Staff staff) {
    List<VehicleDriver> vehicleDrivers = staff.getVehicleDrivers();
    if (CollectionUtils.isEmpty(vehicleDrivers)) {
      return null;
    } else {
      vehicleDrivers
          .sort((v1, v2) -> v1.getShiftStartMinutes().compareTo(v2.getShiftStartMinutes()));
      return vehicleDrivers.get(0);
    }
  }
  
  
  
  private VehicleDriver getLastVehicleDriver(Staff staff) {
	    List<VehicleDriver> vehicleDrivers = staff.getVehicleDrivers();
	    if (CollectionUtils.isEmpty(vehicleDrivers)) {
	      return null;
	    } else {
	      vehicleDrivers
	          .sort((v1, v2) -> v1.getShiftStartMinutes().compareTo(v2.getShiftStartMinutes()));
	      return vehicleDrivers.get(vehicleDrivers.size() - 1);
	    }
	  }

  Staff.Status toStaffEntityStatus(DriverInfo.StatusEnum status);

  @Mapping(target = "bluetoothOptional", ignore = true)
  @Mapping(target = "division", ignore = true)
  @Mapping(target = "jobTitle", ignore = true)
  @Mapping(target = "multidayBasisUsed", ignore = true)
  @Mapping(target = "password", ignore = true)
  @Mapping(target = "tenantId", ignore = true)
  @Mapping(target = "vehicleDrivers", ignore = true)
  @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.SET_TO_NULL)
  void mapToStaffEntity(@MappingTarget Staff staff, DriverInfo driverInfo);
}
