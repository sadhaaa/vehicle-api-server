package com.thirdeye.vehicle.api.service;

import java.util.List;
import org.springframework.data.domain.PageRequest;
import com.thirdeye.vehicle.api.entity.Vehicle;
import com.thirdeye.vehicle.api.model.LocationFilter;
import com.thirdeye.vehicle.api.model.VehicleDetails;
import com.thirdeye.vehicle.api.model.VehicleFilter;

public interface VehicleService {
  public List<Vehicle> getAll(VehicleFilter vehicleFilter, LocationFilter locationFilter,
      PageRequest pageRequest);

  /**
   * This method will use the vehicleId to get the vehicle details.
   * 
   * @param vehicleId
   * @return
   */
  public Vehicle getVehicleDetails(Long vehicleId);

  /**
   * This method will use the vehicleName and divisionName to get the vehicle details.
   * 
   * @param tenantId
   * @param divisionName
   * @param vehicleName
   * @return
   */
  public Vehicle getVehicle(Integer tenantId, String divisionName, String vehicleName);

  /**
   * This method will be used to update the vehicle details
   *
   * @param vehicleId
   * @param vehicleChange
   */
  public void updateVehicleDetails(Long vehicleId, VehicleDetails vehicleDetails);
}
