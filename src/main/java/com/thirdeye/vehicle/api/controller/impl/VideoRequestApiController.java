package com.thirdeye.vehicle.api.controller.impl;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;
import javax.annotation.security.RolesAllowed;
import javax.validation.Valid;
import javax.validation.constraints.NotNull;
import org.apache.commons.lang3.ObjectUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.domain.Sort.Direction;
import org.springframework.hateoas.Link;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.util.CollectionUtils;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.context.request.NativeWebRequest;
import com.thirdeye.api.common.controller.UserHelper;
import com.thirdeye.api.common.exception.BadRequestException;
import com.thirdeye.api.common.exception.ResourceForbiddenException;
import com.thirdeye.api.common.exception.ResourceNotFoundException;
import com.thirdeye.api.common.exception.ServiceUnavailableException;
import com.thirdeye.vehicle.api.controller.VideoRequestApi;
import com.thirdeye.vehicle.api.entity.CurrentLiveStatus;
import com.thirdeye.vehicle.api.entity.User;
import com.thirdeye.vehicle.api.entity.Vehicle;
import com.thirdeye.vehicle.api.model.Pagination;
import com.thirdeye.vehicle.api.model.Response;
import com.thirdeye.vehicle.api.model.VideoRequest;
import com.thirdeye.vehicle.api.model.VideoRequest.RequestTimeZoneEnum;
import com.thirdeye.vehicle.api.model.VideoRequestFilter;
import com.thirdeye.vehicle.api.service.UserService;
import com.thirdeye.vehicle.api.service.VehicleService;
import com.thirdeye.vehicle.api.service.VideoRequestService;
import com.thirdeye.vehicle.api.util.VideoRequestMapper;
import io.swagger.annotations.Api;
import lombok.extern.slf4j.Slf4j;


@Slf4j
@Controller
@CrossOrigin(origins = "*")
@RequestMapping("/v1")
@Api(value = "VideoRequest", description = "the VideoRequest API", tags = {"VideoRequest",})
public class VideoRequestApiController implements VideoRequestApi {

  @Autowired
  protected final NativeWebRequest request = null;

  @Autowired
  VideoRequestService videoRequestService;

  @Autowired
  VehicleService vehicleService;

  @Autowired
  UserService userService;

  @Autowired
  VideoRequestMapper videoRequestMapper;

  @Override
  public Optional<NativeWebRequest> getRequest() {

    return Optional.of(request);
  }

  private static String VEHICLE_NOT_ACTIVE = "Vehicle is not currently active";

  @Override
  @RolesAllowed({"ADMINISTRATOR", "MANAGER", "COACH", "TROUBLESHOOTER", "VIDEO_REQUEST"})
  public ResponseEntity<List<VideoRequest>> getVideoRequests(@NotNull @Valid Pagination pagination,
      @Valid VideoRequestFilter filters) throws Exception {

    if (filters.getId() == null && filters.getRequestStartDate() == null
        && filters.getRequestEndDate() == null)
      throw new BadRequestException(
          "VideoRequestId , requestStartDate or requestEndDate are required for date range search");

    Sort sort = pagination.getSortField() == null ? null
        : Sort.by(Direction.fromString(pagination.getSortDir().getValue()),
            pagination.getSortField());

    PageRequest pageRequest = PageRequest.of(pagination.getPage(), pagination.getPageSize(), sort);

    UserHelper.checkDivisionAccess(filters.getDivisionIds());

    List<Long> divisionAccessList = UserHelper.getUserDivisionIdList();
    if (CollectionUtils.isEmpty(divisionAccessList))
      throw new ResourceForbiddenException(
          "Resource not authorized to user, no division access configured.");
    List<VideoRequest> videoRequestList = new ArrayList<>();
    if (filters.getId() != null) {
      com.thirdeye.vehicle.api.entity.VideoRequest videoRequest =
          videoRequestService.findById(filters.getId());
      if (videoRequest != null) {
        videoRequestList.add(videoRequestMapper.toModelVideoRequest(videoRequest));
      }
    } else {
      boolean viewSystemChecks =
          request.isUserInRole("ADMINISTRATOR") || request.isUserInRole("TROUBLESHOOTER");

      String restrictToEmail = request.isUserInRole("ADMINISTRATOR") ? null : UserHelper.getEmail();

      if (CollectionUtils.isEmpty(filters.getDivisionIds()))
        filters.setDivisionIds(divisionAccessList);

      videoRequestList.addAll(videoRequestService
          .getAll(filters, pageRequest, viewSystemChecks, restrictToEmail).stream()
          .map(p -> videoRequestMapper.toModelVideoRequest(p)).collect(Collectors.toList()));

    }

    return new ResponseEntity<>(videoRequestList, HttpStatus.valueOf(200));
  }

  @Override
  @RolesAllowed({"ADMINISTRATOR", "MANAGER", "COACH", "TROUBLESHOOTER", "VIDEO_REQUEST"})
  public ResponseEntity<VideoRequest> getVideoRequest(Long videorequestId) throws Exception {
    VideoRequest videoRequest =
        videoRequestMapper.toModelVideoRequest(videoRequestService.findById(videorequestId));
    UserHelper.checkDivisionAccess(videoRequest.getVideoRequestInfo().getDivisionId());
    return ResponseEntity.ok(videoRequest);
  }

  @Override
  @RolesAllowed({"ADMINISTRATOR", "MANAGER", "COACH", "TROUBLESHOOTER", "VIDEO_REQUEST",
      "SYSTEM_PARTNER"})
  public ResponseEntity<Response> createVideoRequest(@Valid VideoRequest videoRequest)
      throws Exception {

    validateVehicleIdOrVehicleName(videoRequest);
    Integer tenantId = UserHelper.getUserTenantId();
    if (tenantId == null) {
      log.error("Possible tenant not configured on OAuth client with role SYSTEM_PARTNER");
      throw new ServiceUnavailableException("Service not available, contact admin to configure.");
    }

    //
    // find vehicle according to vehicleId or vehicleName/divisionName
    //
    Vehicle vehicle = null;
    if (ObjectUtils.isEmpty(videoRequest.getVehicleId())) {
      vehicle = vehicleService.getVehicle(tenantId, videoRequest.getDivisionName(),
          videoRequest.getVehicleName());
    } else {
      vehicle = vehicleService.getVehicleDetails(videoRequest.getVehicleId());
    }

    //
    // check the user's access, could be user or client/partner with system/partner role
    //
    User user = null;
    if (this.request.isUserInRole("SYSTEM_PARTNER")) {
      log.info("vehicle id{}: tenant:{} caller: {}", vehicle.getId(), vehicle.getTenantId(),
          tenantId);
      if (!vehicle.getTenantId().equals(tenantId))
        throw new ResourceForbiddenException();
    } else {
      UserHelper.checkDivisionAccess(vehicle.getDivision().getId());
      user = userService.getUserById(UserHelper.getUserId())
          .orElseThrow(() -> new ResourceNotFoundException(User.class, UserHelper.getUserId()));
    }

	  if (CollectionUtils.isEmpty(videoRequest.getCamera())) {
		  throw new BadRequestException("camera cannot be null or empty.");
	  }

    //
    // Create the video request
    //
    if (Objects.isNull(videoRequest.getRequestTimeZone())) {
      videoRequest.setRequestTimeZone(RequestTimeZoneEnum.UTC);
    }

    com.thirdeye.vehicle.api.entity.VideoRequest vr =
        videoRequestMapper.toVideoRequest(videoRequest);
    vr.setVehicleId(vehicle.getId());
    Long newId = videoRequestService.createVideoRequest(vr, user);
    Link link =
        linkTo(methodOn(VideoRequestApiController.class).getVideoRequest(newId)).withSelfRel();
    Response rsp = new Response();
    rsp.setId(newId);
    rsp.setHref(link.getHref());

    //
    // Check if the vehicle is currently not active for proper json response
    //
    CurrentLiveStatus currentLiveStatus =
        vehicle.getCurrentLiveStatus().isEmpty() ? null : vehicle.getCurrentLiveStatus().get(0);
    if (currentLiveStatus == null || currentLiveStatus.getIgnition() == null
        || !currentLiveStatus.getIgnition().equals("11")
        || (new Date()).getTime() - currentLiveStatus.getUpdatedAt().getTime() > 3 * 60 * 1000) {
      rsp.setMessage(VEHICLE_NOT_ACTIVE);
    } else {
      rsp.setMessage(HttpStatus.CREATED.name());
    }

    return new ResponseEntity<>(rsp, HttpStatus.CREATED);

  }

  private void validateVehicleIdOrVehicleName(VideoRequest videoRequest)
      throws BadRequestException {
    if (ObjectUtils.isEmpty(videoRequest.getVehicleId())
        && (ObjectUtils.isEmpty(videoRequest.getVehicleName())
            || ObjectUtils.isEmpty((videoRequest.getDivisionName())))) {
      throw new BadRequestException(
          "If vehicleId is not present, both vehicleName and divisionName must be present");
    }
  }
}
