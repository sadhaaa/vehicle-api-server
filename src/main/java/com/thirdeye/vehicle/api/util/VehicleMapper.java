package com.thirdeye.vehicle.api.util;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.mapstruct.factory.Mappers;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.thirdeye.vehicle.api.entity.Breadcrumb;
import com.thirdeye.vehicle.api.entity.CumminsEngineInfo;
import com.thirdeye.vehicle.api.entity.CurrentLiveStatus;
import com.thirdeye.vehicle.api.entity.Vehicle;
import com.thirdeye.vehicle.api.model.VehicleBody;
import com.thirdeye.vehicle.api.model.VehicleBodyType;
import com.thirdeye.vehicle.api.model.VehicleCamera;
import com.thirdeye.vehicle.api.model.VehicleCamera.CameraEnum;
import com.thirdeye.vehicle.api.model.VehicleCamera.LabelEnum;
import com.thirdeye.vehicle.api.model.VehicleCamera.StatusEnum;
import com.thirdeye.vehicle.api.model.VehicleDetails;
import com.thirdeye.vehicle.api.model.VehicleEngine;
import com.thirdeye.vehicle.api.model.VehicleInfo;
import com.thirdeye.vehicle.api.model.VehiclePosition;
import com.thirdeye.vehicle.api.model.VehicleUnit;
import com.thirdeye.vehicle.api.service.VehicleBodyTypeService;


@Mapper(componentModel = "spring", uses = {VehicleBodyTypeService.class})
public interface VehicleMapper {
  VehicleMapper MAPPER = Mappers.getMapper(VehicleMapper.class);

  @Mapping(source = "srcVehicle.id", target = "vehicleId")
  @Mapping(source = "srcVehicle.name", target = "vehicleName")
  @Mapping(source = "srcVehicle.division.id", target = "divisionId")
  @Mapping(source = "srcVehicle.division.name", target = "divisionName")
  @Mapping(source = "srcVehicle.bodyType.bodyTypeCode", target = "bodyTypeCode")
  @Mapping(source = "srcVehicle.bodyType.bodyTypeDescription", target = "bodyTypeDescription")
  @Mapping(expression = "java(getVehicleDriverId(srcVehicle, driverId))", target = "driverId")
  @Mapping(expression = "java(getVehicleDriverName(srcVehicle, driverId))", target = "driverName")
  @Mapping(
      expression = "java(srcVehicle.getLastMaintenanceDate()==null?0:srcVehicle.getLastMaintenanceDate().getTime())",
      target = "lastMaintenanceDate")
  @Mapping(
      expression = "java(srcVehicle.getInServiceSince()==null?0:srcVehicle.getInServiceSince().getTime())",
      target = "inServiceSince")
  @Mapping(
      expression = "java(srcVehicle.getCurrentLiveStatus().isEmpty()?null:srcVehicle.getCurrentLiveStatus().get(0).getUpdatedAt().getTime())",
      target = "lastContact")
  @Mapping(
      expression = "java(mapVehiclePosition(srcVehicle.getCurrentLiveStatus().isEmpty()?null:srcVehicle.getCurrentLiveStatus().get(0)))",
      target = "lastPosition")
  @Mapping(
      expression = "java(srcVehicle.getDecommissionedOn()==null?null:srcVehicle.getDecommissionedOn().getTime())",
      target = "decommissionedDate")
  VehicleInfo toModelVehicleInfo(Vehicle srcVehicle, Long driverId);

  @Mapping(target = "bodyTypeCode", ignore = true)
  @Mapping(target = "bodyTypeDescription", ignore = true)
  @Mapping(target = "decommissionedDate", ignore = true)
  @Mapping(target = "divisionName", ignore = true)
  @Mapping(target = "driverId", ignore = true)
  @Mapping(target = "driverName", ignore = true)
  @Mapping(target = "lastContact", ignore = true)
  @Mapping(target = "lastPosition", ignore = true)
  @Mapping(target = "inServiceSince", ignore = true)
  @Mapping(target = "lastMaintenanceDate", ignore = true)
  @Mapping(source = "srcVehicle.id", target = "vehicleId")
  @Mapping(source = "srcVehicle.name", target = "vehicleName")
  VehicleInfo toModelVehicleInfo(Vehicle srcVehicle);

  default Long getVehicleDriverId(Vehicle srcVehicle, Long driverId) {
    return driverId == null ? srcVehicle.getVehicleDriverId() : driverId;
  }

  default String getVehicleDriverName(Vehicle srcVehicle, Long driverId) {
    return driverId == null ? srcVehicle.getVehicleDriverName()
        : srcVehicle.getVehicleDriverName(driverId);
  }


  default VehicleEngine toModelVehicleEngine(List<CumminsEngineInfo> engineInfo) {
    VehicleEngine vehicleEngine = null;
    if (null != engineInfo && !engineInfo.isEmpty()) {
      try {
        vehicleEngine =
            new ObjectMapper().disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES)
                .readValue(engineInfo.get(0).getJson(), VehicleEngine.class);
      } catch (Exception e) {
      }
    }
    return vehicleEngine;
  }

  VehicleBody toModelVehicleBody(Vehicle srcVehicle);


  @Mapping(
      expression = "java(srcVehicle.getCurrentLiveStatus().isEmpty()?null:srcVehicle.getCurrentLiveStatus().get(0).getCellSigStr())",
      target = "cellSigStr")
  @Mapping(
      expression = "java(srcVehicle.getCurrentLiveStatus().isEmpty()?null:srcVehicle.getCurrentLiveStatus().get(0).getHardwareVersionEnum())",
      target = "hardwareVersion")
  @Mapping(expression = "java(srcVehicle.getPowerBoardSn())", target = "powerBoardSn")
  @Mapping(source = "unitSerialNumber", target = "serialNumber")
  @Mapping(
      expression = "java(srcVehicle.getCurrentLiveStatus().isEmpty()?null:srcVehicle.getCurrentLiveStatus().get(0).getSoftwareVersion())",
      target = "softwareVersion")
  @Mapping(
      expression = "java(srcVehicle.getCurrentLiveStatus().isEmpty()?null: mapDvrStatus(srcVehicle.getCurrentLiveStatus().get(0).getDvrStatus()))",
      target = "dvrStatus")
  VehicleUnit toModelVehicleUnit(Vehicle srcVehicle);

  @Mapping(expression = "java(toModelVehicleInfo(srcVehicle, null))", target = "info")
  @Mapping(expression = "java(toModelVehicleEngine(srcVehicle.getEngineInfo()))", target = "engine")
  @Mapping(expression = "java(toModelVehicleBody(srcVehicle))", target = "body")
  @Mapping(expression = "java(toModelVehicleUnit(srcVehicle))", target = "unit")
  @Mapping(expression = "java(mapVehicleCamera(srcVehicle))", target = "cameras")
  VehicleDetails toModelVehicleDetails(Vehicle srcVehicle);


  @Mapping(source = "vehicleId", target = "id")
  @Mapping(source = "vehicleName", target = "name")
  @Mapping(source = "divisionId", target = "division.id")
  @Mapping(source = "divisionName", target = "division.name")
  @Mapping(expression = "java(new java.util.Date(srcVehicle.getLastMaintenanceDate()))",
      target = "lastMaintenanceDate")
  @Mapping(expression = "java(new java.util.Date(srcVehicle.getInServiceSince()))",
      target = "inServiceSince")
  Vehicle toEntityVehicle(VehicleInfo srcVehicle);

  default VehiclePosition mapVehiclePosition(CurrentLiveStatus currentLiveStatus) {
    VehiclePosition vehiclePosition = null;
    if (null != currentLiveStatus) {
      vehiclePosition = new VehiclePosition();
      vehiclePosition.setDirection(currentLiveStatus.getDirection());
      vehiclePosition.setLatitude(currentLiveStatus.getLatitude());
      vehiclePosition.setLongitude(currentLiveStatus.getLongitude());
      vehiclePosition.setSpeed(currentLiveStatus.getSpeed());
      if (null != currentLiveStatus.getLastValidGpsTime())
        vehiclePosition.setTime(currentLiveStatus.getLastValidGpsTime().getTime());
    }
    return vehiclePosition;

  }

  @Mapping(source = "id.id", target = "breadcrumbId")
  @Mapping(source = "id.vehicleId", target = "vehicleId")
  @Mapping(source = "readingTime", target = "time")
  VehiclePosition mapVehiclePosition(Breadcrumb breadcrumb);

  VehicleCamera.LabelEnum mapVehicleCameraLabelEnum(Vehicle.Label labelEnum);

  Vehicle.Label mapVehicleCameraLabel(VehicleCamera.LabelEnum labelEnum);

  default List<VehicleCamera> mapVehicleCamera(Vehicle srcVehicle) {
    List<VehicleCamera> vehicleCameraList = new ArrayList<>();
    try {
      for (int index = 1; index <= 8; index++) {
        VehicleCamera vehicleCamera = new VehicleCamera();
        vehicleCamera.setCamera(CameraEnum.fromValue(index));
        Method getCameraInstall = Vehicle.class.getMethod("getCamera" + index + "Installed");
        Integer cameraInstall = (Integer) getCameraInstall.invoke(srcVehicle);
        Vehicle.Label labelEnum = Vehicle.Label.get(cameraInstall);
        vehicleCamera.setLabel(mapVehicleCameraLabelEnum(labelEnum));
        // Get camera status from current live status
        Method getC = CurrentLiveStatus.class.getMethod("getC" + index);
        String cameraStatus = (String) getC.invoke(srcVehicle.getCurrentLiveStatus().get(0));
        vehicleCamera.setStatus(mapCameraStatus(cameraStatus));
        vehicleCameraList.add(vehicleCamera);
      }
    } catch (Exception e) {
    }
    return vehicleCameraList;
  }

  default StatusEnum mapCameraStatus(String cameraStatus) {
    switch (cameraStatus) {
      case "00":
        return StatusEnum.DOWN;
      case "01":
        return StatusEnum.DEGRADED;
      case "10":
        return StatusEnum.OFFLINE;
      default:
        return StatusEnum.UP;
    }
  }

  default VehicleUnit.DvrStatusEnum mapDvrStatus(String dvrStatus) {
    if (null == dvrStatus) {
      return VehicleUnit.DvrStatusEnum.OFFLINE;
    }

    switch (dvrStatus) {
      case "00":
        return VehicleUnit.DvrStatusEnum.DOWN;
      case "01":
        return VehicleUnit.DvrStatusEnum.DEGRADED;
      case "10":
        return VehicleUnit.DvrStatusEnum.OFFLINE;
      default:
        return VehicleUnit.DvrStatusEnum.UP;
    }
  }

  default void updateVehicleFromVehicleDetails(VehicleDetails vehicleDetails, Vehicle vehicle) {
    if (!CollectionUtils.isEmpty(vehicleDetails.getCameras())) {
      updateVehicleCamera(vehicleDetails.getCameras(), vehicle);
    }
    if (null != vehicleDetails.getBody()) {
      updateVehicleFromVehicleBody(vehicleDetails.getBody(), vehicle);
    }
    if (null != vehicleDetails.getInfo()) {
      updateVehicleFromVehicleInfo(vehicleDetails.getInfo(), vehicle);
    }
  }


  @Mapping(source = "vehicleName", target = "name")
  @Mapping(source = "bodyTypeCode", target = "bodyType")
  @Mapping(
      expression = "java(vehicleInfo.getLastMaintenanceDate()==null? vehicle.getLastMaintenanceDate() :new java.util.Date(vehicleInfo.getLastMaintenanceDate()))",
      target = "lastMaintenanceDate")
  @Mapping(
      expression = "java(vehicleInfo.getInServiceSince()==null? vehicle.getInServiceSince() :new java.util.Date(vehicleInfo.getInServiceSince()))",
      target = "inServiceSince")
  @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
  void updateVehicleFromVehicleInfo(VehicleInfo vehicleInfo, @MappingTarget Vehicle vehicle);

  @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
  void updateVehicleFromVehicleBody(VehicleBody vehicleBody, @MappingTarget Vehicle vehicle);

  @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
  default void updateVehicleCamera(List<VehicleCamera> vehicleCameraList, Vehicle vehicle) {
    try {
      for (VehicleCamera vehicleCamera : vehicleCameraList) {
        CameraEnum camera = vehicleCamera.getCamera();
        LabelEnum label = vehicleCamera.getLabel();
        Integer cameraNumber = camera.getValue();
        Method setLabelMethod =
            Vehicle.class.getMethod("setCamera" + cameraNumber + "Installed", Integer.class);
        setLabelMethod.invoke(vehicle, mapVehicleCameraLabel(label).getValue());
      }
    } catch (Exception e) {
      e.printStackTrace();
    }
  }

  VehicleBodyType toModelVehicleBodyType(
      com.thirdeye.vehicle.api.entity.VehicleBodyType vehicleBodyType);


  default String emptyToNull(String str) {
    return StringUtils.hasLength(str) ? str : null;
  }

}
