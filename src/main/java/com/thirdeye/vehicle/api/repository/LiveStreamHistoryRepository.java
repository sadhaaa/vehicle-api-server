package com.thirdeye.vehicle.api.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import com.thirdeye.vehicle.api.entity.LiveStreamHistory;

@Repository
public interface LiveStreamHistoryRepository extends JpaRepository<LiveStreamHistory, Long> {

  @Modifying(clearAutomatically = true)
  @Query("Update LiveStreamHistory SET lastUpdated = now() where id=:liveStreamId and userId=:userId and endedAt is null" )
  int touchLiveStreamOfUser(@Param("liveStreamId") long liveStreamId, @Param("userId") long userId);

  @Modifying(clearAutomatically = true)
  @Query("Update LiveStreamHistory SET endedAt = now() where id=:liveStreamId and userId=:userId and endedAt is null")
  int closeLiveStreamOfUser(@Param("liveStreamId") long liveStreamId, @Param("userId") long userId);

  @Query("Select count(*) FROM LiveStreamHistory WHERE user.tenantId=:tenantId AND isAdminUser=false AND endedAt is null")
  int getNumOfActiveSessionsForTenant( @Param("tenantId") int tenantId );

  @Query("Select count(*) FROM LiveStreamHistory WHERE vehicleId = :vehicleId AND endedAt is null")
  int getNumOfActiveSessionsForVehicle( @Param("vehicleId") long vehicleId );

  @Query(value="Select liveStreamAllowed FROM tenant_settings where tenantId=:tenantId", nativeQuery=true)
  int getNumOfAllowedSessionsForTenant( @Param("tenantId") int tenantId );
}
