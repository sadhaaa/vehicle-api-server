package com.thirdeye.vehicle.api.repository;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import com.thirdeye.vehicle.api.entity.Division;

@Repository
public interface DivisionRepository extends JpaRepository<Division, Long> {

  Optional<Division> findByTenantIdAndParentIdIsNull(Integer tenantId);

  @Query("SELECT d FROM Division d where d.tenantId = :tenantId and (d.name = :divisionName or d.altName = :divisionName)")
  Optional<Division> findByTenantIdAndDivisionName(Integer tenantId, String divisionName);

}
