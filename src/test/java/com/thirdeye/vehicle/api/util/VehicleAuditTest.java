package com.thirdeye.vehicle.api.util;

import static org.junit.jupiter.api.Assertions.assertTrue;
import java.util.Date;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import com.thirdeye.vehicle.api.entity.Vehicle;
import com.thirdeye.vehicle.api.entity.Vehicle.LineOfBusiness;
import com.thirdeye.vehicle.api.entity.Vehicle.Status;
import com.thirdeye.vehicle.api.repository.DivisionRepository;

@SpringBootTest
public class VehicleAuditTest {

  @Autowired
  DivisionRepository divisionRepo;

  // @Test
  public void testFindDifferences() {
    Vehicle oldVehicle = new Vehicle();
    oldVehicle.setId(1L);

    Vehicle newVehicle = new Vehicle();
    newVehicle.setId(1L);
    newVehicle.setTenantId(0);
    newVehicle.setName("BigBlue");
    newVehicle.setLineOfBusiness(LineOfBusiness.RESIDENTIAL);
    newVehicle.setType("TypeTest");
    newVehicle.setMake("MakeTest");
    newVehicle.setModel("ModelTest");
    newVehicle.setVin("Test5678901234567");
    newVehicle.setUnitSerialNumber("10987654321BOOM");
    newVehicle.setMacAddress("MAC1");
    newVehicle.setInServiceSince(new Date());
    newVehicle.setInService(true);
    newVehicle.setLastMaintenanceDate(new Date());
    newVehicle.setDecommissionedOn(new Date());
    newVehicle.setStatus(Status.ACTIVE);
    newVehicle.setSdCardSize(16);
    newVehicle.setCable("Cable Test");
    newVehicle.setCamera2Installed(Vehicle.Label.DRIVER.getValue());
    newVehicle.setCcmEnvironment(true);
    newVehicle.setChassisYear("2020");
    newVehicle.setOriginalDivisionId(160L);

    VehicleAudit vehicleAudit = new VehicleAudit(divisionRepo);
    boolean hasChanges = vehicleAudit.findDifferences(oldVehicle, newVehicle);
    assertTrue(hasChanges);
    List<String> list = vehicleAudit.getModifiedFields();
    assertNameAndValue("Company", "3rd Eye", list);
    assertNameAndValue("Name", "BigBlue", list);
    assertNameAndValue("Line of Business", "RESIDENTIAL", list);
    assertNameAndValue("Type", "TypeTest", list);
    assertNameAndValue("Make", "MakeTest", list);
    assertNameAndValue("Model", "ModelTest", list);
    assertNameAndValue("VIN", "Test5678901234567", list);
    assertNameAndValue("S/N", "10987654321BOOM", list);
    assertNameAndValue("MAC", "MAC1", list);
    assertNameAndDate("In Service Date", list);
    assertNameAndValue("In Service", "Y", list);
    assertNameAndDate("Last Maintenance Date", list);
    assertNameAndDate("Decommission Date", list);
    assertNameAndValue("Status", "ACTIVE", list);
    assertNameAndDate("Upgrade Date", list);
    assertNameAndValue("Sd Card Size", "16", list);
    assertNameAndValue("Cable", "Cable Test", list);
    assertNameAndValue("Camera 2 Installed", "DRIVER", list);
    assertNameAndValue("CCM Environment", "Y", list);
    assertNameAndValue("Chassis Year", "2020", list);
    assertNameAndValue("Original Division", "Z-Austin Test (Richard Buteau)", list);
  }

  private void assertNameAndValue(String name, String value, List<String> list) {
    String actual = getNameAndValue(name, list);
    assertTrue(actual.contains(value), name + " should contain " + value);
  }

  private void assertNameAndDate(String name, List<String> list) {
    String actual = getNameAndValue(name, list);
    assertTrue(actual.matches(".*\\d{2}:\\d{2}:\\d{2}.*"), name + " should contain a date string");
  }

  private String getNameAndValue(String name, List<String> list) {
    return list.stream().filter(x -> x.startsWith(name)).findFirst()
        .orElseThrow(() -> new RuntimeException(name + " not found"));
  }
}
