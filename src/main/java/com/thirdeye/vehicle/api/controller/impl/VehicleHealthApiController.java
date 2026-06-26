/**
 * 
 * Copyright (c) 2021. 3rd Eye. All Rights Reserved.
 */
package com.thirdeye.vehicle.api.controller.impl;

import java.util.Optional;
import javax.annotation.security.RolesAllowed;
import javax.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.context.request.NativeWebRequest;
import com.thirdeye.vehicle.api.controller.VehicleHealthApi;
import com.thirdeye.vehicle.api.model.HealthNotification;
import com.thirdeye.vehicle.api.service.VehicleHealthService;
import io.swagger.annotations.Api;
import lombok.extern.java.Log;

@Log
@Controller
@CrossOrigin(origins = "*")
@RequestMapping("/v1")
@Validated
@Api(value = "VehicleHealth", description = "the VehicleHealth API", tags = {"VehicleHealth",})
public class VehicleHealthApiController implements VehicleHealthApi {

  @Autowired
  VehicleHealthService vehicleHealthService;;

  @Autowired
  protected final NativeWebRequest request = null;

  @Override
  public Optional<NativeWebRequest> getRequest() {
    return Optional.of(request);
  }



  @Override
  @RolesAllowed({"SYSTEM_PARTNER"})
  public ResponseEntity<Void> createHealthNotification(@Valid HealthNotification healthNotification) throws Exception {

    vehicleHealthService.saveVehicleHealtNotification(healthNotification);
    return new ResponseEntity<>(HttpStatus.CREATED);

  }


}
