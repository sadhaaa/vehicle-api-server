package com.thirdeye.vehicle.api.repository;

import java.util.List;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;
import com.thirdeye.vehicle.api.entity.Breadcrumb;
import com.thirdeye.vehicle.api.entity.BreadcrumbPK;

@Repository
public interface BreadcrumbRepository
    extends JpaRepository<Breadcrumb, BreadcrumbPK>, JpaSpecificationExecutor<Breadcrumb> {
  List<Breadcrumb> findAll(Specification<Breadcrumb> specification);
}
