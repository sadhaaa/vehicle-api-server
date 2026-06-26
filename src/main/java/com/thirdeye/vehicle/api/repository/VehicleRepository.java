package com.thirdeye.vehicle.api.repository;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import org.springframework.data.domain.Example;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.PagingAndSortingRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import com.thirdeye.vehicle.api.entity.Vehicle;

@Repository
public interface VehicleRepository
    extends PagingAndSortingRepository<Vehicle, Long>, JpaSpecificationExecutor<Vehicle>, ExtendedVehicleRepository {
  List<Vehicle> findAll(Example filter);

  Page<Vehicle> findAllByIdIn(Set<Long> vehicleIds, Pageable pagination);

  Page<Vehicle> findAll(Example filter, Pageable pagination);

  @Query("select v from Vehicle v where v.divisionId=:divisionId and v.name=:vehicleName and v.status = 1")
  Optional<Vehicle> findByName(@Param("divisionId") Long divisionId,
      @Param("vehicleName") String vehicleName);

  @Query("select v from Vehicle v where v.id=:id and v.status = 1")
  Optional<Vehicle> findActiveVehicleById(@Param("id") Long id);
}
