package com.thirdeye.vehicle.api.service.impl;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import javax.persistence.NonUniqueResultException;
import javax.persistence.criteria.CriteriaBuilder;
import javax.persistence.criteria.CriteriaQuery;
import javax.persistence.criteria.Root;
import javax.persistence.criteria.Subquery;
import org.locationtech.spatial4j.context.SpatialContext;
import org.locationtech.spatial4j.distance.DistanceUtils;
import org.locationtech.spatial4j.shape.Circle;
import org.locationtech.spatial4j.shape.Rectangle;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.IncorrectResultSizeDataAccessException;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;
import com.thirdeye.api.common.controller.UserHelper;
import com.thirdeye.api.common.exception.BadRequestException;
import com.thirdeye.api.common.exception.ResourceNotFoundException;
import com.thirdeye.vehicle.api.entity.Breadcrumb;
import com.thirdeye.vehicle.api.entity.Breadcrumb_;
import com.thirdeye.vehicle.api.entity.CurrentLiveStatus;
import com.thirdeye.vehicle.api.entity.CurrentLiveStatus_;
import com.thirdeye.vehicle.api.entity.Division;
import com.thirdeye.vehicle.api.entity.LiveCommand;
import com.thirdeye.vehicle.api.entity.Staff;
import com.thirdeye.vehicle.api.entity.Vehicle;
import com.thirdeye.vehicle.api.entity.VehicleBodyType;
import com.thirdeye.vehicle.api.entity.VehicleComment;
import com.thirdeye.vehicle.api.entity.VehicleDriver;
import com.thirdeye.vehicle.api.entity.VehicleDriver_;
import com.thirdeye.vehicle.api.entity.Vehicle_;
import com.thirdeye.vehicle.api.model.LocationFilter;
import com.thirdeye.vehicle.api.model.VehicleDetails;
import com.thirdeye.vehicle.api.model.VehicleFilter;
import com.thirdeye.vehicle.api.repository.BreadcrumbRepository;
import com.thirdeye.vehicle.api.repository.DivisionRepository;
import com.thirdeye.vehicle.api.repository.LiveCommandRepository;
import com.thirdeye.vehicle.api.repository.StaffRepository;
import com.thirdeye.vehicle.api.repository.VehicleBodyTypeRepository;
import com.thirdeye.vehicle.api.repository.VehicleCommentRepository;
import com.thirdeye.vehicle.api.repository.VehicleDriverRepository;
import com.thirdeye.vehicle.api.repository.VehicleRepository;
import com.thirdeye.vehicle.api.service.VehicleService;
import com.thirdeye.vehicle.api.util.VehicleAudit;
import com.thirdeye.vehicle.api.util.VehicleMapper;

@Service
@Transactional
public class VehicleServiceImpl implements VehicleService {

  @Autowired
  VehicleRepository vehicleRepo;

  @Autowired
  BreadcrumbRepository breadcrumRepo;

  @Autowired
  DivisionRepository divisionRepo;

  @Autowired
  VehicleDriverRepository vehicleDriverRepo;

  @Autowired
  StaffRepository staffRepo;

  @Autowired
  VehicleBodyTypeRepository vehicleBodyTypeRepo;

  @Autowired
  VehicleMapper vehicleMapper;

  @Autowired
  VehicleCommentRepository vehicleCommentRepo;

  @Autowired
  LiveCommandRepository liveCommandRepo;

  @Override
  public List<Vehicle> getAll(VehicleFilter vehicleFilter, LocationFilter locationFilter,
      PageRequest pageRequest) {
    if (locationFilter.getLatitude() != null && locationFilter.getLongitude() != null) {

      if (locationFilter.getRadius() == null)
        locationFilter.setRadius(1.0); // default 1 mile

      return vehicleRepo.findAll(getSpecVehicle(vehicleFilter, locationFilter), pageRequest)
          .getContent();
    }

    return vehicleRepo.findAll(getSpecVehicle(vehicleFilter, null), pageRequest).getContent();

  }


  private Specification<Vehicle> getSpecVehicle(VehicleFilter vehicleFilter,
      LocationFilter locationFilter) {

    Specification<Vehicle> vehicleNameSpec = vehicleFilter.getVehicleName() == null ? null
        : (r, q, b) -> b.like(r.get(Vehicle_.name),
            String.format("%%%s%%", vehicleFilter.getVehicleName()));

    Specification<Vehicle> vehicleIdSpec =
        CollectionUtils.isEmpty(vehicleFilter.getVehicleId()) ? null
            : (r, q, b) -> r.get(Vehicle_.id).in(vehicleFilter.getVehicleId());

    VehicleBodyType vehicleBodyType = vehicleFilter.getBodyType() == null ? null
        : vehicleBodyTypeRepo.findById(vehicleFilter.getBodyType()).orElse(null);
    Specification<Vehicle> bodyTypeSpec = vehicleBodyType == null ? null
        : (r, q, b) -> b.equal(r.get(Vehicle_.bodyType), vehicleBodyType);

    Specification<Vehicle> lineOfBusinessSpec = vehicleFilter.getLineOfBusiness() == null ? null
        : (r, q, b) -> b.equal(r.get(Vehicle_.lineOfBusiness),
            vehicleFilter.getLineOfBusiness().ordinal());

    Specification<Vehicle> statusSpec = vehicleFilter.getStatus() == null ? null
        : (r, q, b) -> b.equal(r.get(Vehicle_.status), vehicleFilter.getStatus().ordinal());

    Specification<Vehicle> divisionNameSpec = vehicleFilter.getDivisionName() == null ? null
        : (r, q, b) -> b.like(r.get(Vehicle_.division).get("name"),
            String.format("%%%s%%", vehicleFilter.getDivisionName()));

    Specification<Vehicle> divisionIdSpec =
        CollectionUtils.isEmpty(vehicleFilter.getDivisionIds()) ? null
            : (r, q, b) -> r.get(Vehicle_.division).in(vehicleFilter.getDivisionIds());


    Specification<Vehicle> vehicleDriverSpec = vehicleFilter.getDriverId() == null ? null
        : (r, q, b) -> r.get(Vehicle_.id).in(getDriverSubquery(vehicleFilter.getDriverId(), q, b));



    Specification<Vehicle> spec = Specification.where(vehicleNameSpec).and(vehicleIdSpec)
        .and(bodyTypeSpec).and(lineOfBusinessSpec).and(statusSpec).and(divisionNameSpec)
        .and(divisionIdSpec).and(vehicleDriverSpec);
    if (locationFilter != null) {
      Specification<Vehicle> vehicleLocationSpec;
      Circle filterCircle = SpatialContext.GEO.getShapeFactory()
          .circle(locationFilter.getLongitude(), locationFilter.getLatitude(), DistanceUtils
              .dist2Degrees(locationFilter.getRadius(), DistanceUtils.EARTH_MEAN_RADIUS_MI));

      Rectangle filterRec = filterCircle.getBoundingBox();
      if (locationFilter.getStartTime() != null && locationFilter.getEndTime() != null) {
        // Search breadcrumb table for playback
        vehicleLocationSpec = (r, q, b) -> r.get(Vehicle_.id)
            .in(getBreadcrumbSubquery(locationFilter, q, b, filterRec));
      } else {
        // Search currentlivestatus table for livestream
        vehicleLocationSpec = (r, q, b) -> r.get(Vehicle_.id)
            .in(getCurrentLiveStatusSubquery(locationFilter, q, b, filterRec));
      }
      spec = spec.and(vehicleLocationSpec);
    }

    return spec;
  }


  /**
   * This method is used to get breadcrumb subquery for input locationFilter
   *
   * @param locationFilter
   * @param q
   * @param b
   * @param filterRec
   * @return
   */
  private Subquery<Breadcrumb> getBreadcrumbSubquery(LocationFilter locationFilter,
      CriteriaQuery<?> q, CriteriaBuilder b, Rectangle filterRec) {

    final Subquery<Breadcrumb> breadcrumbQuery;
    breadcrumbQuery = q.subquery(Breadcrumb.class);
    final Root<Breadcrumb> breadcrumbRoot = breadcrumbQuery.from(Breadcrumb.class);
    breadcrumbQuery.select(breadcrumbRoot.get("id").get("vehicleId")).distinct(true);
    breadcrumbQuery.where(b.and(
        b.between(breadcrumbRoot.get(Breadcrumb_.readingTime), locationFilter.getStartTime(),
            locationFilter.getEndTime()),
        b.between(breadcrumbRoot.get(Breadcrumb_.longitude), filterRec.getMinX(),
            filterRec.getMaxX()),
        b.between(breadcrumbRoot.get(Breadcrumb_.latitude), filterRec.getMinY(),
            filterRec.getMaxY())));

    return breadcrumbQuery;
  }

  /**
   * This method is used to get current live status subquery for input locationFilter
   *
   * @param locationFilter
   * @param q
   * @param b
   * @param filterRec
   * @return
   */
  private Subquery<CurrentLiveStatus> getCurrentLiveStatusSubquery(LocationFilter locationFilter,
      CriteriaQuery<?> q, CriteriaBuilder b, Rectangle filterRec) {

    final Subquery<CurrentLiveStatus> currentLiveStatusQuery;
    currentLiveStatusQuery = q.subquery(CurrentLiveStatus.class);
    final Root<CurrentLiveStatus> currentLiveStatusRoot =
        currentLiveStatusQuery.from(CurrentLiveStatus.class);
    currentLiveStatusQuery.select(currentLiveStatusRoot.get("vehicleId")).distinct(true);
    currentLiveStatusQuery.where(b.and(
        b.between(currentLiveStatusRoot.get(CurrentLiveStatus_.longitude), filterRec.getMinX(),
            filterRec.getMaxX()),
        b.between(currentLiveStatusRoot.get(CurrentLiveStatus_.latitude), filterRec.getMinY(),
            filterRec.getMaxY())));

    return currentLiveStatusQuery;
  }

  private Subquery<VehicleDriver> getDriverSubquery(Long driverId, CriteriaQuery<?> q,
      CriteriaBuilder b) {
    final Subquery<VehicleDriver> driverSubquery = q.subquery(VehicleDriver.class);
    final Root<VehicleDriver> root = driverSubquery.from(VehicleDriver.class);
    driverSubquery.select(root.get("vehicleId")).distinct(true);
    driverSubquery.where(b.equal(root.get(VehicleDriver_.driverId), driverId));
    return driverSubquery;
  }

  @Override
  public Vehicle getVehicleDetails(Long vehicleId) {
    return vehicleRepo.findById(vehicleId)
        .orElseThrow(() -> new ResourceNotFoundException(Vehicle.class, vehicleId));
  }


  @Override
  public void updateVehicleDetails(Long vehicleId, VehicleDetails vehicleDetails) {
    Vehicle oldVehicle = vehicleRepo.findById(vehicleId)
        .orElseThrow(() -> new ResourceNotFoundException(Vehicle.class, vehicleId));
    vehicleRepo.detachVehicle(oldVehicle);
    Vehicle vehicle = vehicleRepo.findById(vehicleId)
        .orElseThrow(() -> new ResourceNotFoundException(Vehicle.class, vehicleId));

    // if bodyType specified, check if valid
    if (StringUtils.hasLength(vehicleDetails.getInfo().getBodyTypeCode())) {
      vehicleBodyTypeRepo.findById(vehicleDetails.getInfo().getBodyTypeCode())
          .orElseThrow(() -> new ResourceNotFoundException(VehicleBodyType.class,
              vehicleDetails.getInfo().getBodyTypeCode()));
    }

    vehicleMapper.updateVehicleFromVehicleDetails(vehicleDetails, vehicle);
    // Update Division and Driver
    Long newDivisionId = vehicleDetails.getInfo().getDivisionId();
    if (null != newDivisionId && !newDivisionId.equals(vehicle.getDivision().getId())) {
      Division newDivision = divisionRepo.findById(newDivisionId)
          .orElseThrow(() -> new ResourceNotFoundException(Division.class, newDivisionId));
      vehicle.setDivision(newDivision);
    }
    if (null != vehicleDetails.getInfo().getDriverId()) {
      if (vehicleDetails.getInfo().getDriverId() != -1) {
        if (vehicle.getVehicleDrivers().stream()
            .filter(e -> e.getDriverId().equals(vehicleDetails.getInfo().getDriverId())).findFirst()
            .isEmpty()) {
          if (!vehicle.getVehicleDrivers().isEmpty()) {
            vehicleDriverRepo.deleteInBatch(vehicle.getVehicleDrivers());
          }

          VehicleDriver vehicleDriver = new VehicleDriver();
          vehicleDriver.setVehicleId(vehicle.getId());
          Staff staff = staffRepo.findById(vehicleDetails.getInfo().getDriverId())
              .orElseThrow(() -> new BadRequestException(
                  String.format("Invalid driver Id %s", vehicleDetails.getInfo().getDriverId())));
          if (!staff.getTenantId().equals(vehicle.getTenantId())) {
            throw new BadRequestException(String.format("Driver Id %s does not belong to tenant %s",
                vehicleDetails.getInfo().getDriverId(), vehicle.getTenantId()));
          }
          vehicleDriver.setDriverId(vehicleDetails.getInfo().getDriverId());
          vehicleDriver.setShiftStartMinutes(0);
          vehicleDriver.setShiftEndMinutes(1440);
          vehicleDriverRepo.save(vehicleDriver);
          List<VehicleDriver> vehicleDrivers = new ArrayList<>();
          vehicleDrivers.add(vehicleDriver);
          vehicle.setVehicleDrivers(vehicleDrivers);
        }
      } else {
        vehicleDriverRepo.deleteInBatch(vehicle.getVehicleDrivers());
      }
    }

    onVehicleChange(oldVehicle, vehicle);
    vehicleRepo.save(vehicle);
  }


  @Override
  public Vehicle getVehicle(Integer tenantId, String divisionName, String vehicleName) {
    try {
      Division division = divisionRepo.findByTenantIdAndDivisionName(tenantId, divisionName)
          .orElseThrow(() -> new ResourceNotFoundException(Division.class, divisionName));
      return vehicleRepo.findByName(division.getId(), vehicleName)
          .orElseThrow(() -> new ResourceNotFoundException(Vehicle.class, vehicleName));
    } catch (NonUniqueResultException | IncorrectResultSizeDataAccessException e) {
      throw new BadRequestException(
          String.format("Resource Vehicle with name %s returned more than 1 result", vehicleName));
    }
  }

  private void onVehicleChange(Vehicle oldVehicle, Vehicle newVehicle) {
    VehicleAudit vehicleAudit = new VehicleAudit(divisionRepo);
    if (!vehicleAudit.findDifferences(oldVehicle, newVehicle)) {
      return;
    }

    if (newVehicle.getId() != null && oldVehicle != null) {
      LiveCommand liveCommand = new LiveCommand();
      liveCommand.setVehicleId(newVehicle.getId());
      liveCommand.setCmd("vehicle_info");
      liveCommand.setCmdParam("all");
      liveCommand.setCmdOption(null);
      liveCommandRepo.save(liveCommand);

      boolean newInstall = false;
      if (oldVehicle.getMacAddress() == null
          || !oldVehicle.getMacAddress().equalsIgnoreCase(newVehicle.getMacAddress())) {
        newInstall = true;
      }
      if (oldVehicle.getName() == null || (oldVehicle.getName().toUpperCase().startsWith("KIT")
          && !newVehicle.getName().toUpperCase().startsWith("KIT"))) {
        newInstall = true;
      }
      if (newInstall) {
        LiveCommand liveCommand1 = new LiveCommand();
        liveCommand1.setVehicleId(newVehicle.getId());
        liveCommand1.setCmd("reset_subsystem");
        liveCommand1.setCmdParam("all");
        liveCommand1.setCmdOption(null);
        liveCommandRepo.save(liveCommand);
      }
    }

    VehicleComment comment = new VehicleComment();
    comment.setVehicleId(newVehicle.getId());
    comment.setUserId(UserHelper.getUserId());
    comment.setTenantId(newVehicle.getTenantId());
    comment.setCommentTime(new Date());
    comment.setComment(vehicleAudit.getAuditString());
    vehicleCommentRepo.save(comment);
  }

}
