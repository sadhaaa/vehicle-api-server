package com.thirdeye.vehicle.api.repository;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import com.thirdeye.vehicle.api.entity.CurrentLiveStatus;

@Repository
public interface CurrentLiveStatusRepository extends JpaRepository<CurrentLiveStatus, Long> {
  Optional<CurrentLiveStatus> findByVehicleId(Long vehicleId);

  @Query(value="SELECT * FROM current_live_status WHERE vehicleId=:vehicleId AND updatedAt BETWEEN DATE_SUB(NOW(), INTERVAL :maxAgeInMin MINUTE) and NOW()", nativeQuery=true)
  Optional<CurrentLiveStatus> findByVehicleIdAndMaxAge( @Param("vehicleId") long vehicleId, @Param("maxAgeInMin") int maxAgeInMin );
}
