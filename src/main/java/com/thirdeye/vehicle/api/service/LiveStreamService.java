package com.thirdeye.vehicle.api.service;

import com.thirdeye.vehicle.api.entity.User;
import com.thirdeye.vehicle.api.model.LiveStream;

public interface LiveStreamService {
  LiveStream createStream(LiveStream liveStreamReq, User user);
  void keepStreamActive( Long liveStreamId, Long userId );
  void closeStream( Long liveStreamId, Long userId );
}
