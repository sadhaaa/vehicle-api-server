package com.thirdeye.vehicle.api.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import com.thirdeye.vehicle.api.entity.LiveCommand;
import com.thirdeye.vehicle.api.entity.Staff;

@Repository
public interface LiveCommandRepository extends JpaRepository<LiveCommand, Long> {
}
