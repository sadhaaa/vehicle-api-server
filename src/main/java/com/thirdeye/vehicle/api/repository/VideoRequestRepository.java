package com.thirdeye.vehicle.api.repository;

import java.util.Date;
import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Example;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.PagingAndSortingRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;


import com.thirdeye.vehicle.api.entity.VideoRequest;

@Repository
public interface VideoRequestRepository
    extends PagingAndSortingRepository<VideoRequest, Long>, JpaSpecificationExecutor<VideoRequest> {
  List<VideoRequest> findAll(Example filter);


  Page<VideoRequest> findAll(Example filter, Pageable pagination);


  @Query("select vr from VideoRequest vr WHERE vr.vehicleId=:vehicleId "
      + " and vr.requestDate=:requestDate and vr.requestTimeStart=:requestStartTime "
      + " and vr.requestTimeZone=:requestTimeZone and vr.requestDuration=:requestDuration "
      + " and vr.camera=:cameraStr and vr.callbackUrl=:callbackUrl")
  List<VideoRequest> findDuplicateVideoRequest(@Param("vehicleId") Long vehicleId,
      @Param("requestDate") Date requestDate, @Param("requestStartTime") String requestStartTime,
      @Param("requestTimeZone") VideoRequest.TimeZone requestTimeZone, @Param("requestDuration") Integer requestDuration,
      @Param("cameraStr") String cameraStr, @Param("callbackUrl") String callbackUrl);
}
