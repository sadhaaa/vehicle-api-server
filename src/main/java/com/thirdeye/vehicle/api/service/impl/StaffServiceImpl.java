/**
 *
 * Copyright (c) 2021. 3rd Eye. All Rights Reserved.
 */
package com.thirdeye.vehicle.api.service.impl;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import javax.persistence.criteria.CriteriaBuilder;
import javax.persistence.criteria.CriteriaQuery;
import javax.persistence.criteria.Root;
import javax.persistence.criteria.Subquery;
import javax.transaction.Transactional;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import com.thirdeye.api.common.controller.UserHelper;
import com.thirdeye.api.common.exception.ResourceNotFoundException;
import com.thirdeye.vehicle.api.entity.Division;
import com.thirdeye.vehicle.api.entity.Staff;
import com.thirdeye.vehicle.api.entity.Staff_;
import com.thirdeye.vehicle.api.entity.Vehicle;
import com.thirdeye.vehicle.api.entity.VehicleDriver;
import com.thirdeye.vehicle.api.model.DriverFilter;
import com.thirdeye.vehicle.api.model.DriverInfo;
import com.thirdeye.vehicle.api.repository.DivisionRepository;
import com.thirdeye.vehicle.api.repository.StaffRepository;
import com.thirdeye.vehicle.api.repository.VehicleDriverRepository;
import com.thirdeye.vehicle.api.repository.VehicleRepository;
import com.thirdeye.vehicle.api.service.StaffService;
import com.thirdeye.vehicle.api.util.StaffMapper;

@Service
@Transactional
public class StaffServiceImpl implements StaffService {

  @Autowired
  StaffRepository staffRepo;

  @Autowired
  StaffMapper staffMapper;

  @Autowired
  VehicleDriverRepository vehicleDriverRepo;

  @Autowired
  DivisionRepository divisionRepo;

  @Autowired
  VehicleRepository vehicleRepo;

  @Override
  public List<Staff> getAllDrivers(DriverFilter driverfilter, PageRequest pageRequest) {
    if (Objects.nonNull(driverfilter.getDriverId())) {
      List<Staff> drivers = List.of(staffRepo.findById(driverfilter.getDriverId()).orElse(null));
      if (drivers != null) {
        drivers.stream().forEach(d -> {
          UserHelper.checkDivisionAccess(d.getDivisionId());
        });
      }
      return drivers;
    } else {
      return staffRepo.findAll(getSpecDriver(driverfilter), pageRequest).getContent();
    }
  }



  private Specification<Staff> getSpecDriver(DriverFilter driverFilter) {
    Specification<Staff> staffFirstNameSpec = driverFilter.getFirstName() == null ? null
        : (r, q, b) -> b.like(r.get(Staff_.firstName),
            String.format("%%%s%%", driverFilter.getFirstName()));

    Specification<Staff> staffLastNameSpec = driverFilter.getLastName() == null ? null
        : (r, q, b) -> b.like(r.get(Staff_.lastName),
            String.format("%%%s%%", driverFilter.getLastName()));

    Specification<Staff> staffCoachSpec = driverFilter.getCoachId() == null ? null
        : (r, q, b) -> b.equal(r.get(Staff_.coachId), driverFilter.getCoachId());

    Specification<Staff> divisionInSpec = driverFilter.getDivisionIds() == null ? null
        : (r, q, b) -> r.get(Staff_.divisionId).in(driverFilter.getDivisionIds());

    Specification<Staff> staffEmpIdSpec = driverFilter.getEmployeeId() == null ? null
        : (r, q, b) -> b.like(r.get(Staff_.employeeId),
            String.format("%%%s%%", driverFilter.getEmployeeId()));

    Specification<Staff> spec = Specification.where(staffFirstNameSpec).and(staffLastNameSpec)
        .and(staffCoachSpec).and(divisionInSpec).and(staffEmpIdSpec);

    if (driverFilter.getStatus() != null) {
      Specification<Staff> statusSpec = driverFilter.getStatus() == null ? null
          : (r, q, b) -> b.equal(r.get(Staff_.status), driverFilter.getStatus().ordinal());
      spec = spec.and(statusSpec);
    } else {
      Specification<Staff> statusSpec = driverFilter.getIncludeTerminated() ? null
          : (r, q, b) -> b.equal(r.get(Staff_.status), Staff.Status.ACTIVE);
      spec = spec.and(statusSpec);
    }

    if (driverFilter.getVehicleId() != null) {
      Specification<Staff> vehicleSpec =
          (r, q, b) -> r.get(Staff_.id).in(getVehicleDriver(driverFilter.getVehicleId(), q, b));
      spec = spec.and(vehicleSpec);
    }
    if (driverFilter.getMyDriverOnly()) {
      Specification<Staff> coachSpec =
          (r, q, b) -> b.equal(r.get(Staff_.coachId), UserHelper.getUserId());
      spec = spec.and(coachSpec);
    }

    return spec;
  }

  /**
   * Create subquery for getting driver id by vehicleId
   *
   * @param vehicleId
   * @param q
   * @param b
   * @return
   */
  private Subquery<VehicleDriver> getVehicleDriver(Long vehicleId, CriteriaQuery<?> q,
      CriteriaBuilder b) {
    final Subquery<VehicleDriver> subquery = q.subquery(VehicleDriver.class);
    final Root<VehicleDriver> vehicleDriverRoot = subquery.from(VehicleDriver.class);
    subquery.select(vehicleDriverRoot.get("driverId")).distinct(true);
    subquery.where(b.equal(vehicleDriverRoot.get("vehicleId"), vehicleId));
    return subquery;

  }



  @Override
  public Staff updateDriverInfo(Long driverId, DriverInfo driverInfo) {
    Staff driver;
    if (driverId == null) {
      driver = new Staff();
    } else {
      driver = staffRepo.findById(driverId)
          .orElseThrow(() -> new ResourceNotFoundException(Staff.class, driverId));
    }

    staffMapper.mapToStaffEntity(driver, driverInfo);

    /* Get tenantId from database */
    Division division = divisionRepo.findById(driverInfo.getDivisionId()).orElseThrow(
        () -> new ResourceNotFoundException(Division.class, driverInfo.getDivisionId()));
    driver.setTenantId(division.getTenantId());


    /*
     * There are two conditions to watch out for here. 1) Driver is being terminated. 2) Driver is
     * being assigned to a vehicle
     *
     * For this method, if the user changes the driver to have no vehicles as default, then the
     * driver should be removed from all vehicles. If the user sets a single a vehicle for the
     * driver, then that vehicle is appended to the list of vehicles. Old BWA has the ability to set
     * a driver to multiple vehicles while Eye-Site does not.
     */
    if (driverInfo.getVehicleId() != null && !driver.getStatus().equals(Staff.Status.TERMINATED)) {
      /*
       * Do not add the driver to the same vehicle twice. This check cannot be put on the if
       * statement above as the entire list of vehicles would be removed which is not what we want
       * in this situation.
       */
      if (driver.getVehicleDrivers() == null || driver.getVehicleDrivers().stream()
          .filter(e -> e.getVehicleId().equals(driverInfo.getVehicleId())).findFirst().isEmpty()) {
        // Clear existing driver for the selected vehicle
        Vehicle vehicle = vehicleRepo.findById(driverInfo.getVehicleId()).orElseThrow(
            () -> new ResourceNotFoundException(Vehicle.class, driverInfo.getVehicleId()));
        if (CollectionUtils.isNotEmpty(vehicle.getVehicleDrivers())) {
          vehicleDriverRepo.deleteInBatch(vehicle.getVehicleDrivers());
        }
        VehicleDriver vehicleDriver = new VehicleDriver();
        vehicleDriver.setVehicleId(driverInfo.getVehicleId());
        vehicleDriver.setDriverId(driver.getId());
        vehicleDriver.setShiftStartMinutes(0);
        vehicleDriver.setShiftEndMinutes(1440);

        vehicleDriver = vehicleDriverRepo.save(vehicleDriver);

        List<VehicleDriver> list =
            driver.getVehicleDrivers() != null ? driver.getVehicleDrivers() : new ArrayList<>();
        list.add(vehicleDriver);

        driver.setVehicleDrivers(list);
      }
    } else {
      if (CollectionUtils.isNotEmpty(driver.getVehicleDrivers())) {
        vehicleDriverRepo.deleteInBatch(driver.getVehicleDrivers());
      }
    }

    driver = staffRepo.save(driver);

    return driver;
  }
}
