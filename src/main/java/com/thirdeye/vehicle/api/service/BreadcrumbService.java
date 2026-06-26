package com.thirdeye.vehicle.api.service;

import java.util.List;
import com.thirdeye.vehicle.api.entity.Breadcrumb;
import com.thirdeye.vehicle.api.model.LocationFilter;

public interface BreadcrumbService {

  public List<Breadcrumb> getBreadcrumbs(Long vehicles, LocationFilter location);
}
