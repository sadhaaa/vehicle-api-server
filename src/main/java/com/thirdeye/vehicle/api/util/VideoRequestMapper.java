package com.thirdeye.vehicle.api.util;

import java.util.HashSet;
import java.util.List;
import java.util.stream.Collectors;
import org.apache.commons.lang3.EnumUtils;
import org.apache.commons.lang3.StringUtils;
import org.mapstruct.AfterMapping;
import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.springframework.util.CollectionUtils;
import com.thirdeye.api.common.util.DateMapper;
import com.thirdeye.vehicle.api.entity.User;
import com.thirdeye.vehicle.api.entity.VideoRequestUpload;
import com.thirdeye.vehicle.api.model.VehicleCamera;
import com.thirdeye.vehicle.api.model.VideoRequest;
import com.thirdeye.vehicle.api.model.VideoRequestInfo;


@Mapper(componentModel = "spring", uses = {DateMapper.class})
public interface VideoRequestMapper {


  @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
  public com.thirdeye.vehicle.api.entity.VideoRequest toVideoRequest(
      VideoRequest videoRequestModel);

  @Mapping(target = "camera", ignore = true)
  @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
  @Mapping(source = "vehicle.name", target = "vehicleName")
  @Mapping(source = "division.name", target = "divisionName")
  public VideoRequest toModelVideoRequest(
      com.thirdeye.vehicle.api.entity.VideoRequest videoRequestEntity);

  @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
  @Mapping(source = "division.name", target = "divisionName")
  @Mapping(expression = "java(getUserName(videoRequestEntity.getUser()))", target = "userName")
  @Mapping(expression = "java(getUserName(videoRequestEntity.getRestrictedByUser()))",
      target = "restrictedByUserName")
  @Mapping(
      expression = "java(getVideoRequestEventId(videoRequestEntity.getVideoRequestUploadList()))",
      target = "eventId")
  public VideoRequestInfo toModelVideoRequestInfo(
      com.thirdeye.vehicle.api.entity.VideoRequest videoRequestEntity);

  @AfterMapping
  default void afterMappingModelVideoRequest(@MappingTarget VideoRequest videoRequestProfile,
      com.thirdeye.vehicle.api.entity.VideoRequest videoRequestEntity) {
    VideoRequestInfo videoRequestInfo = toModelVideoRequestInfo(videoRequestEntity);
    videoRequestProfile.setVideoRequestInfo(videoRequestInfo);

    if (StringUtils.isNotEmpty(videoRequestEntity.getCamera())) {
      List<VehicleCamera> vehicleCameraList = VehicleMapper.MAPPER.mapVehicleCamera(videoRequestEntity.getVehicle());
      List<VehicleCamera> videReqCameraList = vehicleCameraList.stream()
          .filter(p -> videoRequestEntity.getCamera().contains(p.getCamera().toString()))
          .collect(Collectors.toList());
      videoRequestProfile.setCamera(videReqCameraList);
    }
  }

  default VideoRequestInfo.RequestStatusEnum mapRequestStatus(
      com.thirdeye.vehicle.api.entity.VideoRequest.RequestStatus reqStatus) {
    return reqStatus == null ? null
        : EnumUtils.getEnumIgnoreCase(VideoRequestInfo.RequestStatusEnum.class, reqStatus.name());
  }

  default Long getVideoRequestEventId(List<VideoRequestUpload> videoRequestUploadList) {
    if (!CollectionUtils.isEmpty(videoRequestUploadList)) {
      VideoRequestUpload validVideoRequestUpload = videoRequestUploadList.stream()
          .filter(v -> v.getEventId() != null).findFirst().orElse(null);
      if (validVideoRequestUpload != null) {
        return validVideoRequestUpload.getEventId();
      }
    }
    return null;
  }

  default String getUserName(User user) {
    StringBuilder userName = new StringBuilder();
    if (user != null) {
      if (user.getFirstName() != null) {
        userName.append(user.getFirstName());
      }
      if (user.getLastName() != null) {
        userName.append(" " + user.getLastName());
      }
    }
    return userName.toString();
  }

  default String mapVehicleCameraToString(List<VehicleCamera> vehicleCameraList) {
    if( CollectionUtils.isEmpty(vehicleCameraList ))
      return null;

    HashSet<Integer> cameraHash = vehicleCameraList.stream().map(p -> p.getCamera().getValue()).collect(Collectors.toCollection(HashSet::new));
    String cameraStr = cameraHash.toString().replaceAll("[^\\d,]", "");
    return  StringUtils.rightPad(StringUtils.isEmpty(cameraStr) ? "0" : cameraStr, 15, ",0" );
  }

}
