package com.thirdeye.vehicle.api.controller.impl;

import java.util.Optional;
import javax.annotation.security.RolesAllowed;
import javax.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.context.request.NativeWebRequest;
import com.thirdeye.api.common.controller.UserHelper;
import com.thirdeye.api.common.exception.ResourceForbiddenException;
import com.thirdeye.vehicle.api.controller.LiveStreamApi;
import com.thirdeye.vehicle.api.entity.User;
import com.thirdeye.vehicle.api.entity.Vehicle;
import com.thirdeye.vehicle.api.model.LiveStream;
import com.thirdeye.vehicle.api.repository.UserRepository;
import com.thirdeye.vehicle.api.service.LiveStreamService;
import com.thirdeye.vehicle.api.service.VehicleService;
import io.swagger.annotations.Api;
import lombok.extern.java.Log;



@Log
@Controller
@CrossOrigin(origins = "*")
@RequestMapping("/v1")
@Api(value = "LiveStream", description = "the LiveStream API", tags = {"LiveStream",})
public class LiveStreamController implements LiveStreamApi {

  @Autowired
  protected final NativeWebRequest request = null;

  @Autowired
  LiveStreamService liveStreamService;

  @Autowired
  UserRepository userRepo;

  @Autowired
  VehicleService vehicleService;

  @Override
  public Optional<NativeWebRequest> getRequest() {
    return Optional.of(request);
  }


  @Override
  @RolesAllowed("LIVE_STREAMING")
  public ResponseEntity<LiveStream> createLivestream(@Valid LiveStream liveStreamReq) throws Exception {

	   User user = userRepo.getOne(UserHelper.getUserId());
	    Vehicle vehicle = vehicleService.getVehicleDetails(liveStreamReq.getVehicleId());
	    if(!vehicle.getDivision().getLiveStreaming()) {
	    	throw new ResourceForbiddenException(
	    	          "This division is not enabled for Live Streaming.  Contact your administrator to enable.");   
	    	
	    }
	    	UserHelper.checkDivisionAccess( vehicle.getDivision().getId() );
	    	
	    	LiveStream liveStreamRsp = liveStreamService.createStream(liveStreamReq, user);
	    	return new ResponseEntity<>(liveStreamRsp, HttpStatus.valueOf(200));

  }

  @Override
  @RolesAllowed("USER")
  public ResponseEntity<Void> deleteLivestream(Long liveStreamId) throws Exception {
    liveStreamService.closeStream(liveStreamId, UserHelper.getUserId());
    return new ResponseEntity<>(HttpStatus.OK);
  }


  @Override
  @RolesAllowed("USER")
  public ResponseEntity<Void> updateLivestream(Long liveStreamId) throws Exception {
    liveStreamService.keepStreamActive(liveStreamId, UserHelper.getUserId());
    return new ResponseEntity<>(HttpStatus.OK);
  }



}
