package com.thirdeye.vehicle.api.service;

import java.util.List;
import org.springframework.data.domain.PageRequest;
import com.thirdeye.vehicle.api.entity.User;
import com.thirdeye.vehicle.api.entity.VideoRequest;
import com.thirdeye.vehicle.api.model.VideoRequestFilter;

public interface VideoRequestService {

  public List<VideoRequest> getAll( VideoRequestFilter filters, PageRequest pageRequest, boolean viewSystemChecks, String restrictedEmail);

  public VideoRequest findById(Long videorequestId);
  
  public Long createVideoRequest( VideoRequest newVideoRequest, User user);

}
