-- ============================================================
-- H2 test schema for vehicle-api-server
-- ============================================================

CREATE TABLE IF NOT EXISTS division (
    id          BIGINT       NOT NULL AUTO_INCREMENT,
    name        VARCHAR(100) DEFAULT NULL,
    tenantId    INT          DEFAULT NULL,
    deleted     BOOLEAN      DEFAULT FALSE,
    parentId    BIGINT       DEFAULT NULL,
    PRIMARY KEY (id)
    );

CREATE TABLE IF NOT EXISTS staff (
    id              BIGINT       NOT NULL AUTO_INCREMENT,
    firstName       VARCHAR(50)  DEFAULT NULL,
    lastName        VARCHAR(50)  DEFAULT NULL,
    employeeId      VARCHAR(50)  DEFAULT NULL,
    email           VARCHAR(80)  DEFAULT NULL,
    phone           VARCHAR(30)  DEFAULT NULL,
    jobTitle        VARCHAR(50)  DEFAULT NULL,
    status          INT          DEFAULT 1,   -- 0=TERMINATED, 1=ACTIVE
    divisionId      BIGINT       DEFAULT NULL,
    tenantId        INT          DEFAULT NULL,
    coachId         BIGINT       DEFAULT NULL,
    PRIMARY KEY (id)
    );

CREATE TABLE IF NOT EXISTS vehicle (
    id               BIGINT       NOT NULL AUTO_INCREMENT,
    name             VARCHAR(100) DEFAULT NULL,
    tenantId         INT          DEFAULT NULL,
    divisionId       BIGINT       DEFAULT NULL,
    status           INT          DEFAULT 1,
    macAddress       VARCHAR(30)  DEFAULT NULL,
    vin              VARCHAR(30)  DEFAULT NULL,
    unitSerialNumber VARCHAR(30)  DEFAULT NULL,
    PRIMARY KEY (id)
    );

CREATE TABLE IF NOT EXISTS vehicle_driver (
    id                  BIGINT  NOT NULL AUTO_INCREMENT,
    vehicleId           BIGINT  DEFAULT NULL,
    driverId            BIGINT  DEFAULT NULL,
    shiftStartMinutes   INT     DEFAULT NULL,
    shiftEndMinutes     INT     DEFAULT NULL,
    PRIMARY KEY (id)
    );

-- Extra tables
CREATE TABLE IF NOT EXISTS maintenance (
    id          BIGINT       NOT NULL AUTO_INCREMENT,
    vehicleId   BIGINT       NOT NULL,
    description VARCHAR(200) DEFAULT NULL,
    performedOn DATE         DEFAULT NULL,
    PRIMARY KEY (id)
    );

CREATE TABLE IF NOT EXISTS route (
    id          BIGINT       NOT NULL AUTO_INCREMENT,
    name        VARCHAR(100) DEFAULT NULL,
    startPoint  VARCHAR(100) DEFAULT NULL,
    endPoint    VARCHAR(100) DEFAULT NULL,
    divisionId  BIGINT       DEFAULT NULL,
    PRIMARY KEY (id)
    );

