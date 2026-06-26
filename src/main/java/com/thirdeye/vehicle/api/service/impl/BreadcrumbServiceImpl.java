package com.thirdeye.vehicle.api.service.impl;

import java.util.Date;
import java.util.List;
import java.util.concurrent.TimeUnit;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import com.thirdeye.api.common.exception.ResourceNotFoundException;
import com.thirdeye.vehicle.api.entity.Breadcrumb;
import com.thirdeye.vehicle.api.entity.BreadcrumbPK_;
import com.thirdeye.vehicle.api.entity.Breadcrumb_;
import com.thirdeye.vehicle.api.model.LocationFilter;
import com.thirdeye.vehicle.api.repository.BreadcrumbRepository;
import com.thirdeye.vehicle.api.service.BreadcrumbService;

@Service
@Transactional
public class BreadcrumbServiceImpl implements BreadcrumbService {

  @Autowired
  private BreadcrumbRepository breadcrumbRepo;

  @Override
  public List<Breadcrumb> getBreadcrumbs(Long vehicleId, LocationFilter location) {
    List<Breadcrumb> breadcrumbList = getBreadcrumbList(vehicleId, location);
    if (CollectionUtils.isEmpty(breadcrumbList)) {
      throw new ResourceNotFoundException(Breadcrumb.class, "filters for vehicleId", vehicleId);
    }
    return breadcrumbList;
  }

  private List<Breadcrumb> getBreadcrumbList(Long vehicleId, LocationFilter location) {

    Long endTime =
        (location.getEndTime() == null || location.getEndTime().equals(0L)) ? (new Date()).getTime()
            : location.getEndTime();
    Long startTime =
        location.getStartTime() == null ? endTime - TimeUnit.MILLISECONDS.convert(1, TimeUnit.DAYS)
            : location.getStartTime();
    Specification<Breadcrumb> vehicleIdSpecification =
        (r, q, b) -> b.equal(r.get(Breadcrumb_.id).get(BreadcrumbPK_.vehicleId), vehicleId);
    Specification<Breadcrumb> timeSpecification =
        (r, q, b) -> b.between(r.get(Breadcrumb_.readingTime), startTime, endTime);

    Specification<Breadcrumb> spec =
        Specification.where(timeSpecification).and(vehicleIdSpecification);
    // Comment below code since we are not using location to filter the breadcrumbs
    /*
     * if (location.getLatitude() != null && location.getLongitude() != null) { Circle filterCircle
     * = SpatialContext.GEO.getShapeFactory().circle(location.getLongitude(),
     * location.getLatitude(), DistanceUtils.dist2Degrees(location.getRadius(),
     * DistanceUtils.EARTH_MEAN_RADIUS_MI)); Rectangle filterRec = filterCircle.getBoundingBox();
     * Specification<Breadcrumb> lngSpecification = (r, q, b) -> b
     * .between(r.get(Breadcrumb_.longitude), filterRec.getMinX(), filterRec.getMaxX());
     * Specification<Breadcrumb> latSpecification = (r, q, b) -> b
     * .between(r.get(Breadcrumb_.latitude), filterRec.getMinY(), filterRec.getMaxY()); spec =
     * spec.and(latSpecification).and(lngSpecification); }
     */

    return breadcrumbRepo.findAll(spec, Sort.by("readingTime").ascending());
  }
}
