package com.thirdeye.vehicle.api.util;

import org.mapstruct.Mapper;
import com.thirdeye.api.common.util.DateMapper;
import com.thirdeye.vehicle.api.entity.VehicleHealthNotification;
import com.thirdeye.vehicle.api.model.HealthNotification;
import org.mapstruct.Mapping;


@Mapper(componentModel = "spring", uses = {DateMapper.class})
public interface VideoHealthNotificationMapper {
  
  @Mapping(target = "createdAt", expression = "java( new java.util.Date() )" )
  @Mapping(target = "incidentId", source = "id" )
  @Mapping(target = "incidentStatus",  source = "status")
  @Mapping(target = "incidentTime",  source = "incidentTimeStamp")
  @Mapping(target = "id", ignore = true)
  @Mapping(target = "sendStatus", expression= "java(VehicleHealthNotification.SendStatus.WAITING)" )
  @Mapping(target = "sentAt", ignore = true)
  public VehicleHealthNotification toVideoHealthNotification( HealthNotification healthNotification);


}
