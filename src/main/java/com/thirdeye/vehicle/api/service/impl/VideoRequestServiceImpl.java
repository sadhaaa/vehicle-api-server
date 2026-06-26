package com.thirdeye.vehicle.api.service.impl;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.TimeZone;
import javax.persistence.criteria.CriteriaBuilder;
import javax.persistence.criteria.CriteriaQuery;
import javax.persistence.criteria.Root;
import javax.persistence.criteria.Subquery;
import org.apache.commons.lang3.EnumUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import org.springframework.util.ObjectUtils;
import org.springframework.util.StringUtils;
import com.thirdeye.api.common.controller.UserHelper;
import com.thirdeye.api.common.exception.BadRequestException;
import com.thirdeye.api.common.exception.ConflictException;
import com.thirdeye.api.common.exception.ResourceNotFoundException;
import com.thirdeye.api.common.util.DateMapper;
import com.thirdeye.vehicle.api.entity.CollectionStop;
import com.thirdeye.vehicle.api.entity.CurrentLiveStatus;
import com.thirdeye.vehicle.api.entity.Division;
import com.thirdeye.vehicle.api.entity.LiveCommand;
import com.thirdeye.vehicle.api.entity.User;
import com.thirdeye.vehicle.api.entity.Vehicle;
import com.thirdeye.vehicle.api.entity.Vehicle_;
import com.thirdeye.vehicle.api.entity.VideoRequest;
import com.thirdeye.vehicle.api.entity.VideoRequest_;
import com.thirdeye.vehicle.api.model.VideoRequestFilter;
import com.thirdeye.vehicle.api.pojo.TenantConfig;
import com.thirdeye.vehicle.api.repository.CollectionStopRepository;
import com.thirdeye.vehicle.api.repository.CurrentLiveStatusRepository;
import com.thirdeye.vehicle.api.repository.DivisionRepository;
import com.thirdeye.vehicle.api.repository.LiveCommandRepository;
import com.thirdeye.vehicle.api.repository.UserRepository;
import com.thirdeye.vehicle.api.repository.VehicleRepository;
import com.thirdeye.vehicle.api.repository.VideoRequestRepository;
import com.thirdeye.vehicle.api.service.TenantSettingsService;
import com.thirdeye.vehicle.api.service.VideoRequestService;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@Transactional
public class VideoRequestServiceImpl implements VideoRequestService {

  @Value("${videoRequest.enableDuplicateCheck:true}")
  Boolean enableDuplicateCheck;

  @Value("${videoRequest.softwareVersionSupported:4690000}")
  Long softwareVersionSupported;

  @Autowired
  VideoRequestRepository videoRequestRepo;

  @Autowired
  VehicleRepository vehicleRepo;

  @Autowired
  LiveCommandRepository liveCommandRepo;

  @Autowired
  UserRepository userRepo;

  @Autowired
  DivisionRepository divisionRepo;

  @Autowired
  CurrentLiveStatusRepository currentLiveStatusRepo;

  @Autowired
  CollectionStopRepository stopRepo;

  @Autowired
  TenantSettingsService tenantSettingsService;

  @Autowired
  private DateMapper dateMapper;

  @Override
  public List<VideoRequest> getAll(VideoRequestFilter filters, PageRequest pageRequest,
      boolean viewSystemChecks, String restrictedEmail) {
    return videoRequestRepo
        .findAll(getSpecVideoRequest(filters, viewSystemChecks, restrictedEmail), pageRequest)
        .getContent();
  }

  @Override
  public VideoRequest findById(Long videorequestId) {

    return videoRequestRepo.findById(videorequestId)
        .orElseThrow(() -> new ResourceNotFoundException(VideoRequest.class, videorequestId));

  }

  @Override
  public Long createVideoRequest(VideoRequest newVideoRequest, User user) {

    Vehicle vehicle = vehicleRepo.findById(newVideoRequest.getVehicleId()).orElseThrow(
        () -> new ResourceNotFoundException(Vehicle.class, newVideoRequest.getVehicleId()));

    Division tenantDiv = divisionRepo.findByTenantIdAndParentIdIsNull(vehicle.getTenantId())
        .orElseThrow(() -> new ResourceNotFoundException(Division.class, vehicle.getTenantId()));

    validateVideosAvailableOnVehicle(vehicle.getId(), newVideoRequest);

    //
    // If no user, this is a SYSTEM_PARTER making the API call. The callbackUrl
    // is required. If not present, attempt to fetch it from the tenant config.
    //
    if (user == null && !StringUtils.hasLength(newVideoRequest.getCallbackUrl())) {
      TenantConfig tenantConfig = tenantSettingsService.getTenantConfig(tenantDiv.getTenantId());
      newVideoRequest.setCallbackUrl(tenantConfig.getVideoRequestCallbackUrl());
      if (!StringUtils.hasLength(newVideoRequest.getCallbackUrl())) {
        throw new BadRequestException("No callbackUrl provided, no global callbackUrl configured.");
      }
    }

    // Check if stopId is valid
    if (!ObjectUtils.isEmpty(newVideoRequest.getStopId())
        && !validateStopId(newVideoRequest.getStopId(), tenantDiv.getTenantId().longValue(),
            vehicle.getDivisionId())) {
      throw new BadRequestException("No valid stop found for stopId " + newVideoRequest.getStopId()
          + " ,divisionId " + vehicle.getDivisionId());
    }

    //
    // Check if video request already exist.
    //
    if (enableDuplicateCheck) {
      List<VideoRequest> dupVR =
          videoRequestRepo.findDuplicateVideoRequest(newVideoRequest.getVehicleId(),
              newVideoRequest.getRequestDate(), newVideoRequest.getRequestTimeStart(),
              newVideoRequest.getRequestTimeZone(), newVideoRequest.getRequestDuration(),
              newVideoRequest.getCamera(), newVideoRequest.getCallbackUrl());
      if (!CollectionUtils.isEmpty(dupVR)) {
        throw new ConflictException(String.format("Duplicate request, referenceId:%s, id:%d",
            dupVR.get(0).getReferenceId(), dupVR.get(0).getId()));
      }
    }

    newVideoRequest.setDivisionId(vehicle.getDivision().getId());
    newVideoRequest.setCreatedAt(new Date());
    newVideoRequest.setStatusChangedTime(new Date());
    newVideoRequest.setUserId(user == null ? null : user.getId());
    newVideoRequest.setSendResultsToFirstName(user == null ? null : user.getFirstName());
    newVideoRequest.setSendResultsToLastName(user == null ? null : user.getLastName());
    newVideoRequest.setTenantId(tenantDiv.getTenantId());
    newVideoRequest.setTenantName(tenantDiv.getName());
    newVideoRequest.setStatus(VideoRequest.Status.OPEN);
    newVideoRequest.setRestrictedByUserId(
        newVideoRequest.getRestrictedVideo() ? UserHelper.getUserId() : null);
    newVideoRequest.setConfirmedTimeStart(newVideoRequest.getRequestTimeStart());
    newVideoRequest.setConfirmedDuration(newVideoRequest.getRequestDuration());
    newVideoRequest.setFromMapMarker(true);
    videoRequestRepo.save(newVideoRequest);

    LiveCommand liveCmd = new LiveCommand();
    liveCmd.setCmd("video_request");
    liveCmd.setCmdParam(newVideoRequest.getId(), newVideoRequest.getCamera());
    liveCmd.setCmdOption(constructEpochStr(newVideoRequest.getRequestDate(),
        newVideoRequest.getRequestTimeStart(), newVideoRequest.getRequestDuration(),
        newVideoRequest.getRequestTimeZone().getTimeZoneId()));
    liveCmd.setVehicleId(newVideoRequest.getVehicleId());
    liveCommandRepo.save(liveCmd);

    newVideoRequest.setAutoPullStatus(VideoRequest.AutoPullStatus.PENDING);
    newVideoRequest.setLiveCommandId(liveCmd.getId());
    videoRequestRepo.save(newVideoRequest);

    return newVideoRequest.getId();
  }


  private void validateVideosAvailableOnVehicle(Long vehicleId, VideoRequest newVideoRequest) {
    // if no current live status found, we will allow any video request date
    Optional<CurrentLiveStatus> cls = currentLiveStatusRepo.findByVehicleId(vehicleId);
    if (cls.isEmpty() || cls.get().getOldestMediaAvailable() == null)
      return;

    if (Integer.parseInt(cls.get().getSoftwareVersion()) < softwareVersionSupported) {
      throw new BadRequestException("This vehicle's firmware does not support video requests.");
    }

    // format dates for comparison
    DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MM/dd/yyyy h:mm[:ss] a");
    String requestDateAndTime = String.format("%1$tm/%1$td/%1$tY %2$s",
        newVideoRequest.getRequestDate(), newVideoRequest.getRequestTimeStart());
    ZonedDateTime requestZdt = LocalDateTime.parse(requestDateAndTime, formatter)
        .atZone(ZoneId.of(newVideoRequest.getRequestTimeZone().getTimeZoneId()));
    Instant instant = Instant.ofEpochSecond(cls.get().getOldestMediaAvailable());
    ZonedDateTime oldestZdt =
        instant.atZone(ZoneId.of(newVideoRequest.getRequestTimeZone().getTimeZoneId()));

    // check video request date in range of videos available on vehicle
    if (oldestZdt.isAfter(requestZdt)) {
      String formattedDate = oldestZdt.format(formatter);
      throw new BadRequestException(
          String.format("No videos before %s are available on this vehicle", formattedDate));
    }
  }

  public String constructEpochStr(Date startDate, String timeStart, Integer duration,
      String timeZone) {
    SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyy-MM-dd ");
    String dateString = simpleDateFormat.format(startDate) + timeStart;

    try {
      String dateFormatStr =
          dateString.split(":").length == 3 ? "yyyy-MM-dd h:mm:ss a" : "yyyy-MM-dd h:mm a";
      SimpleDateFormat formatter = new SimpleDateFormat(dateFormatStr, Locale.ENGLISH);
      formatter.setTimeZone(TimeZone.getTimeZone(timeZone));
      Date startDateTime = formatter.parse(dateString);
      return (startDateTime.getTime() / 1000) + "," + ((startDateTime.getTime() / 1000) + duration);
    } catch (ParseException e) {
      throw new RuntimeException("Time parsing " + dateString + " Exception:" + e.getMessage(), e);
    }
  }


  private Specification<VideoRequest> getSpecVideoRequest(VideoRequestFilter filters,
      boolean viewSystemChecks, String restrictedEmail) {

    Specification<VideoRequest> callbackSpec =
        (r, q, b) -> b.isNull(r.get(VideoRequest_.callbackUrl));

    Specification<VideoRequest> divisionInSpec =
        CollectionUtils.isEmpty(filters.getDivisionIds()) ? null
            : (r, q, b) -> r.get(VideoRequest_.divisionId).in(filters.getDivisionIds());

    Specification<VideoRequest> notSystemCheckTypeSpec = viewSystemChecks ? null
        : (r, q, b) -> b.notEqual(r.get(VideoRequest_.incidentType),
            VideoRequest.IncidentType.SYSTEM_CHECK);

    Specification<VideoRequest> includeRestrictedSpec =
        !StringUtils.hasLength(restrictedEmail) ? null
            : (r, q, b) -> b.or(b.isFalse(r.get(VideoRequest_.restrictedVideo)), b.like(
                r.get(VideoRequest_.sendResultsToEmail), String.format("%%%s%%", restrictedEmail)));

    Specification<VideoRequest> videoRequestSpec = filters.getId() == null ? null
        : (r, q, b) -> b.equal(r.get(VideoRequest_.id), filters.getId());

    Specification<VideoRequest> vehicleSpec = filters.getVehicleId() == null ? null
        : (r, q, b) -> b.equal(r.get(VideoRequest_.vehicleId), filters.getVehicleId());

    Specification<VideoRequest> vehicleNameSpec = filters.getVehicleName() == null ? null
        : (r, q, b) -> r.get(VideoRequest_.vehicleId)
            .in(getVehicleNameSubquery(filters.getVehicleName(), q, b));

    Specification<VideoRequest> statusSpec = filters.getStatus() == null ? null
        : (r, q, b) -> b.equal(r.get(VideoRequest_.status),
            EnumUtils.getEnumIgnoreCase(VideoRequest.Status.class, filters.getStatus().toString()));

    Specification<VideoRequest> incidentTypeSpec = filters.getIncidentType() == null ? null
        : (r, q, b) -> b.equal(r.get(VideoRequest_.incidentType), EnumUtils.getEnumIgnoreCase(
            VideoRequest.IncidentType.class, filters.getIncidentType().toString()));

    Specification<VideoRequest> dateSpec = filters.getRequestStartDate() == null ? null
        : (r, q, b) -> b.between(r.get(VideoRequest_.requestDate),
            dateMapper.toDate(filters.getRequestStartDate()),
            dateMapper.toDate(filters.getRequestEndDate()));

    Specification<VideoRequest> spec = Specification.where(callbackSpec).and(divisionInSpec)
        .and(notSystemCheckTypeSpec).and(includeRestrictedSpec).and(videoRequestSpec)
        .and(vehicleSpec).and(vehicleNameSpec).and(statusSpec).and(incidentTypeSpec).and(dateSpec);

    return spec;
  }

  private Subquery<Vehicle> getVehicleNameSubquery(String vehicleName, CriteriaQuery<?> q,
      CriteriaBuilder b) {
    final Subquery<Vehicle> vehicleNameSubquery = q.subquery(Vehicle.class);
    final Root<Vehicle> root = vehicleNameSubquery.from(Vehicle.class);
    vehicleNameSubquery.select(root.get(Vehicle_.ID));
    vehicleNameSubquery
        .where(b.like(root.get(Vehicle_.name), String.format("%%%s%%", vehicleName)));
    return vehicleNameSubquery;
  }

  private boolean validateStopId(String stopId, Long tenantId, Long divisionId) {
    List<CollectionStop> stop =
        stopRepo.findByStopIdAndTenantIdAndDivisionId(stopId, tenantId, divisionId);
    if (CollectionUtils.isEmpty(stop))
      return false;
    return true;
  }
}
