package com.thirdeye.vehicle.api.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import com.thirdeye.vehicle.api.entity.CollectionStop;

public interface CollectionStopRepository extends JpaRepository<CollectionStop, Long> {

  public List<CollectionStop> findByStopIdAndTenantIdAndDivisionId(String stopId, Long tenantId,
      Long divisionId);

}
