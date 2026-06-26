/**
 * 
 * Copyright (c) 2020. 3rd Eye. All Rights Reserved.
 */
package com.thirdeye.vehicle.api.controller.impl;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import javax.annotation.security.RolesAllowed;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.context.request.NativeWebRequest;
import com.thirdeye.vehicle.api.controller.BreadcrumbsApi;
import com.thirdeye.vehicle.api.model.LocationFilter;
import com.thirdeye.vehicle.api.model.VehiclePosition;
import com.thirdeye.vehicle.api.service.BreadcrumbService;
import com.thirdeye.vehicle.api.util.VehicleMapper;
import io.swagger.annotations.Api;
import lombok.extern.java.Log;

@Log
@Controller
@CrossOrigin(origins = "*")
@RequestMapping("/v1")
@Api(value = "Breadcrumbs", description = "the Breadcrumbs API", tags = {"Breadcrumbs",})
public class BreadcrumbsApiController implements BreadcrumbsApi {

  @Autowired
  protected final NativeWebRequest request = null;

  @Autowired
  BreadcrumbService breadcrumbService;

  @Override
  public Optional<NativeWebRequest> getRequest() {

    return Optional.of(request);
  }



  @Override
  @RolesAllowed("USER")
  public ResponseEntity<List<VehiclePosition>> getVehicleBreadcrumbs(
      Long vehicleId, LocationFilter location) throws Exception {
    List<VehiclePosition> vehiclePositionList =
        breadcrumbService.getBreadcrumbs(vehicleId, location).stream()
            .map(p -> VehicleMapper.MAPPER.mapVehiclePosition(p)).collect(Collectors.toList());
    return new ResponseEntity<>(vehiclePositionList, HttpStatus.valueOf(200));
  }

}
