-- ============================================================
-- Test seed data for extended schema
-- ============================================================

-- ============================================================
-- Seed data for H2 integration tests
-- ============================================================

DELETE FROM maintenance;
DELETE FROM vehicle_driver;
DELETE FROM staff;
DELETE FROM vehicle;
DELETE FROM division;
DELETE FROM route;

-- Divisions
INSERT INTO division (id, name, tenantId, parentId) VALUES
(10, 'Main Division', 1, NULL),
(20, 'Second Division', 1, 10),
(99, 'Blocked Division', 2, NULL);

-- Vehicles
INSERT INTO vehicle (id, name, tenantId, divisionId, status, macAddress, vin, unitSerialNumber) VALUES
(100, 'Truck-100', 1, 10, 1, 'AA:BB:CC:DD:EE:01', 'VIN100000000000001', 'SN100'),
(200, 'Truck-200', 1, 20, 1, 'AA:BB:CC:DD:EE:02', 'VIN200000000000002', 'SN200');

-- Staff
INSERT INTO staff (id, firstName, lastName, employeeId, email, status, divisionId, tenantId, coachId) VALUES
(1, 'Arjun', 'Smith', 'EMP-001', 'alice@test.com', 1, 10, 1, NULL),
(2, 'Priya',   'Jones', 'EMP-002', 'bob@test.com',   1, 20, 1, NULL),
(3, 'Ravi', 'White', 'EMP-003', 'carol@test.com', 1, 10, 1, 1),
(4, 'Suresh',  'Brown', 'EMP-004', 'dave@test.com',  0, 10, 1, NULL),
(5, 'Bal',   'Black', 'EMP-005', 'eve@test.com',   1, 99, 2, NULL);

-- Vehicle-driver assignments
INSERT INTO vehicle_driver (id, vehicleId, driverId, shiftStartMinutes, shiftEndMinutes) VALUES
    (1, 100, 1, 360, 1080);

-- Maintenance
INSERT INTO maintenance (id, vehicleId, description, performedOn) VALUES
    (1, 100, 'Oil change', '2026-06-01'),
    (2, 200, 'Brake inspection', '2026-06-10');

-- Routes
INSERT INTO route (id, name, startPoint, endPoint, divisionId) VALUES
    (1, 'Route A', 'Warehouse', 'City Center', 10),
    (2, 'Route B', 'Depot', 'Airport', 20);



