/**
 * 
 * Copyright (c) 2020. 3rd Eye. All Rights Reserved.
 */
package com.thirdeye.vehicle.api.controller.impl;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import javax.annotation.security.RolesAllowed;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.domain.Sort.Direction;
import org.springframework.hateoas.Link;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.context.request.NativeWebRequest;
import com.thirdeye.api.common.controller.UserHelper;
import com.thirdeye.vehicle.api.controller.VehiclesApi;
import com.thirdeye.vehicle.api.entity.Vehicle;
import com.thirdeye.vehicle.api.model.LocationFilter;
import com.thirdeye.vehicle.api.model.Pagination;
import com.thirdeye.vehicle.api.model.Response;
import com.thirdeye.vehicle.api.model.VehicleBodyType;
import com.thirdeye.vehicle.api.model.VehicleDetails;
import com.thirdeye.vehicle.api.model.VehicleFilter;
import com.thirdeye.vehicle.api.model.VehicleInfo;
import com.thirdeye.vehicle.api.service.BreadcrumbService;
import com.thirdeye.vehicle.api.service.VehicleBodyTypeService;
import com.thirdeye.vehicle.api.service.VehicleService;
import com.thirdeye.vehicle.api.util.VehicleMapper;
import io.swagger.annotations.Api;
import lombok.extern.java.Log;

@Log
@Controller
@CrossOrigin(origins = "*")
@RequestMapping("/v1")
@Api(value = "Vehicles", description = "the Vehicle API", tags = {"Vehicles",})
public class VehiclesApiController implements VehiclesApi {

  @Autowired
  protected final NativeWebRequest request = null;

  @Autowired
  VehicleService vehicleService;

  @Autowired
  VehicleBodyTypeService vehicleBodyTypeService;

  @Autowired
  BreadcrumbService breadcrumbService;

  @Override
  public Optional<NativeWebRequest> getRequest() {

    return Optional.of(request);
  }

  @Override
  @RolesAllowed("USER")
  public ResponseEntity<List<VehicleInfo>> getVehicleList(Pagination pagination,
      VehicleFilter filters, LocationFilter location) throws Exception {

    Sort sort = pagination.getSortField() == null ? null
        : Sort.by(Direction.fromString(pagination.getSortDir().getValue()),
            pagination.getSortField());
    PageRequest pageRequest = PageRequest.of(pagination.getPage(), pagination.getPageSize(), sort);

    if (!CollectionUtils.isEmpty(filters.getDivisionIds()))
      UserHelper.checkDivisionAccess(filters.getDivisionIds());
    else
      filters.setDivisionIds(UserHelper.getUserDivisionIdList());
    List<Vehicle> vehicles = vehicleService.getAll(filters, location, pageRequest);
    List<VehicleInfo> vehicleInfos = new ArrayList<>();
    if (filters.getVehicleOnly() != null && filters.getVehicleOnly() == Boolean.TRUE) {
      vehicleInfos = vehicles.stream().map(p -> VehicleMapper.MAPPER.toModelVehicleInfo(p))
          .collect(Collectors.toList());
    } else {
      vehicleInfos = vehicles.stream()
          .map(p -> VehicleMapper.MAPPER.toModelVehicleInfo(p, filters.getDriverId()))
          .collect(Collectors.toList());
    }
    return new ResponseEntity<>(vehicleInfos, HttpStatus.valueOf(200));
  }

  /**
   * Return one {@link VehicleInfo} to the client.
   * 
   * @param vehicleId (required) the id of the {@link Vehicle}
   * @return the data for the VehicleInfo
   * @throws Exception
   */
  @Override
  @RolesAllowed("USER")
  public ResponseEntity<VehicleDetails> getVehicleDetails(Long vehicleId) throws Exception {
    Vehicle vehicle = vehicleService.getVehicleDetails(vehicleId);
    UserHelper.checkDivisionAccess(vehicle.getDivision().getId());
    VehicleDetails vehicleDetails = VehicleMapper.MAPPER.toModelVehicleDetails(vehicle);
    return ResponseEntity.ok(vehicleDetails);
  }

  @Override
  @RolesAllowed("USER")
  public ResponseEntity<Response> updateVehicleDetails(Long vehicleId,
      VehicleDetails vehicleDetails) throws Exception {
    vehicleService.updateVehicleDetails(vehicleId, vehicleDetails);

    Link link =
        linkTo(methodOn(VehiclesApiController.class).getVehicleDetails(vehicleId)).withSelfRel();
    Response rsp = new Response();
    rsp.setId(vehicleId);
    rsp.setHref(link.getHref());
    rsp.setMessage(HttpStatus.ACCEPTED.toString());
    return new ResponseEntity<>(rsp, HttpStatus.OK);
  }

  @Override
  @RolesAllowed("USER")
  public ResponseEntity<List<VehicleBodyType>> getBodyTypeList() {
    List<VehicleBodyType> bodyTypeList = vehicleBodyTypeService.getAllBodyType().stream()
        .map(v -> VehicleMapper.MAPPER.toModelVehicleBodyType(v)).collect(Collectors.toList());
    return new ResponseEntity<>(bodyTypeList, HttpStatus.valueOf(200));
  }

}
