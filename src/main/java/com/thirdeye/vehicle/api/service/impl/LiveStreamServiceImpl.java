package com.thirdeye.vehicle.api.service.impl;

import java.util.Date;
import java.util.Optional;
import javax.transaction.Transactional;
import org.apache.commons.lang3.Range;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import com.thirdeye.api.common.exception.BadRequestException;
import com.thirdeye.api.common.exception.ResourceNotFoundException;
import com.thirdeye.vehicle.api.entity.CurrentLiveStatus;
import com.thirdeye.vehicle.api.entity.LiveStreamHistory;
import com.thirdeye.vehicle.api.entity.User;
import com.thirdeye.vehicle.api.model.LiveStream;
import com.thirdeye.vehicle.api.model.VehicleUnit.HardwareVersionEnum;
import com.thirdeye.vehicle.api.repository.CurrentLiveStatusRepository;
import com.thirdeye.vehicle.api.repository.LiveStreamHistoryRepository;
import com.thirdeye.vehicle.api.service.LiveStreamService;

@Service
@Transactional
public class LiveStreamServiceImpl implements LiveStreamService {

  @Autowired
  LiveStreamHistoryRepository liveStreamRepo;

  @Autowired
  CurrentLiveStatusRepository currentLiveStatusRepo;

  @Value("${stream.url}")
  private String streamUrlTemplate;

  @Override
  public LiveStream createStream(LiveStream liveStrm, User user) {

    Boolean isUserAdmin = user.getAdminRole() || user.getSupportRep() || user.getInstallerRole();

    if (!isUserAdmin && (liveStreamRepo.getNumOfActiveSessionsForTenant(user.getTenantId()) >= liveStreamRepo
        .getNumOfAllowedSessionsForTenant(user.getTenantId())))
      throw new BadRequestException("Maximum number of concurrent camera viewings reached for this company.");

    Optional<CurrentLiveStatus> cls = currentLiveStatusRepo.findByVehicleIdAndMaxAge(liveStrm.getVehicleId(), 3 );
    if (cls.isEmpty() )
      throw new BadRequestException(String.format("Vehicle with id %d is not communicating, try again later.", liveStrm.getVehicleId()));

    int maxVehicleSessions = cls.get().getHardwareVersionEnum() == HardwareVersionEnum.V3 ? 2 : 4;
    if (liveStreamRepo.getNumOfActiveSessionsForVehicle(liveStrm.getVehicleId()) >= maxVehicleSessions)
      throw new BadRequestException("Maximum number of concurrent camera viewings reached for this vehicle.");

    LiveStreamHistory lsh = new LiveStreamHistory();
    lsh.setVehicleId(liveStrm.getVehicleId());
    lsh.setCamera(liveStrm.getCamera().getValue());
    lsh.setUserId(user.getId());
    lsh.setStartedAt(new Date());
    lsh.setLastUpdated(new Date());
    lsh.setIsAdminUser(isUserAdmin);
    lsh = liveStreamRepo.save(lsh);

    liveStrm.setId(lsh.getId());
    liveStrm.setMessage(Range.between(-89, 98).contains(cls.get().getCellSigStr()) ? null : "Warning: Signal strength is weak to stream reliably.");

    String streamURL=StringUtils.replace(streamUrlTemplate, "{ipAddress}", cls.get().getIpAddress());
    streamURL=StringUtils.replace(streamURL, "{cameraNum}", Integer.toString(liveStrm.getCamera().getValue()-1)  );
    liveStrm.setUrl( streamURL);

    return liveStrm;
  }

  @Override
  public void keepStreamActive(Long liveStreamId, Long userId) {

    if (liveStreamRepo.touchLiveStreamOfUser(liveStreamId, userId) == 0)
      throw new ResourceNotFoundException(LiveStreamHistory.class, liveStreamId + " for user " + userId);

  }

  @Override
  public void closeStream(Long liveStreamId, Long userId) {

    if (liveStreamRepo.closeLiveStreamOfUser(liveStreamId, userId) == 0)
      throw new ResourceNotFoundException(LiveStreamHistory.class, liveStreamId + " for user " + userId);

  }

}
