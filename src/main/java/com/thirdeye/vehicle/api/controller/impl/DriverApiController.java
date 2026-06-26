/**
 * 
 * Copyright (c) 2021. 3rd Eye. All Rights Reserved.
 */
package com.thirdeye.vehicle.api.controller.impl;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import javax.annotation.security.RolesAllowed;
import javax.validation.Valid;
import javax.validation.constraints.NotNull;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.domain.Sort.Direction;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.util.CollectionUtils;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.context.request.NativeWebRequest;
import com.thirdeye.api.common.controller.UserHelper;
import com.thirdeye.vehicle.api.controller.DriverApi;
import com.thirdeye.vehicle.api.entity.Staff;
import com.thirdeye.vehicle.api.model.DriverFilter;
import com.thirdeye.vehicle.api.model.DriverInfo;
import com.thirdeye.vehicle.api.model.Pagination;
import com.thirdeye.vehicle.api.model.Response;
import com.thirdeye.vehicle.api.service.StaffService;
import com.thirdeye.vehicle.api.util.StaffMapper;
import io.swagger.annotations.Api;
import lombok.extern.java.Log;


@Log
@Controller
@CrossOrigin(origins = "*")
@RequestMapping("/v1")
@Api(value = "Driver", description = "the Driver API", tags = {"Driver",})
public class DriverApiController implements DriverApi {

  @Autowired
  protected final NativeWebRequest request = null;

  @Autowired
  StaffService staffService;

  @Autowired
  StaffMapper staffMapper;

  @Override
  public Optional<NativeWebRequest> getRequest() {

    return Optional.of(request);
  }


  @Override
  @RolesAllowed("USER")
  public ResponseEntity<List<DriverInfo>> getDriverInfos(@NotNull @Valid Pagination pagination,
      @Valid DriverFilter driverFilter) throws Exception {

    UserHelper.checkDivisionAccess(driverFilter.getDivisionIds());
    if (CollectionUtils.isEmpty(driverFilter.getDivisionIds()))
      driverFilter.setDivisionIds(UserHelper.getUserDivisionIdList());

    Sort sort = pagination.getSortField() == null ? Sort.unsorted()
        : Sort.by(Direction.fromString(pagination.getSortDir().getValue()),
            pagination.getSortField());

    PageRequest pageRequest = PageRequest.of(pagination.getPage(), pagination.getPageSize(), sort);
    List<Staff> staffs = staffService.getAllDrivers(driverFilter, pageRequest);
    List<DriverInfo> driverInfos = new ArrayList<>();
    if (!CollectionUtils.isEmpty(staffs)) {
      if (driverFilter.getWithoutVehicle() || driverFilter.getMyDriverOnly()) {
        driverInfos = staffs.stream().map(p -> staffMapper.toModelDriverInfoWithoutVehicle(p))
            .collect(Collectors.toList());
      } else {
        driverInfos =
            staffs.stream().map(p -> staffMapper.toModelDriverInfo(p)).collect(Collectors.toList());
      }
    }
    return new ResponseEntity<>(driverInfos, HttpStatus.valueOf(200));

  }

  @Override
  @RolesAllowed("USER")
  public ResponseEntity<Response> updateDriverInfo(Long driverId, DriverInfo driverInfo) {
    UserHelper.checkDivisionAccess(driverInfo.getDivisionId());
    staffService.updateDriverInfo(driverId, driverInfo);
    return new ResponseEntity<>(HttpStatus.OK);
  }

  @Override
  @RolesAllowed("USER")
  public ResponseEntity<Response> createDriverInfo(DriverInfo driverInfo) {
    UserHelper.checkDivisionAccess(driverInfo.getDivisionId());
    Staff driver = staffService.updateDriverInfo(null, driverInfo);
    Response response = new Response();
    response.setId(driver.getId());
    return new ResponseEntity<>(response, HttpStatus.OK);
  }
}
