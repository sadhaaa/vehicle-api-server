package com.thirdeye.vehicle.api.repository;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import com.thirdeye.vehicle.api.entity.User;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {

  Optional<User> findFirstByTenantIdAndEmail( Integer tenantId, String email );

}
