package com.thirdeye.vehicle.api.service.impl;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.thirdeye.api.common.exception.ResourceNotFoundException;
import com.thirdeye.vehicle.api.model.DriverFilter;
import com.thirdeye.vehicle.api.model.DriverInfo;
import com.thirdeye.vehicle.api.entity.Staff;
import com.thirdeye.vehicle.api.service.StaffService;

import java.util.stream.Collectors;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.keycloak.KeycloakPrincipal;
import org.keycloak.KeycloakSecurityContext;
import org.keycloak.representations.AccessToken;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.context.jdbc.Sql;

import java.util.List;
@SpringBootTest
@Sql(
        scripts = {"/test-schema.sql", "/test-data.sql"},
        executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD
)
class StaffServiceImplTest {

    private static final Long DIVISION_MAIN     = 10L;
    private static final Long DIVISION_SECOND   = 20L;
    private static final Long DIVISION_BLOCKED  = 99L;

    private static final Long ARJUN_ID   = 1L;
    private static final Long PRIYA_ID   = 2L;
    private static final Long RAVI_ID    = 3L;
    private static final Long SURESH_ID  = 4L; // TERMINATED

    @Autowired
    private StaffService staffService;

    @BeforeEach
    void setupSecurityContext() {
        AccessToken token = new AccessToken();
        token.getOtherClaims().put("divisionAccessList", "10,20,99");
        token.getOtherClaims().put("userId", "1");

        KeycloakSecurityContext keycloakCtx = mock(KeycloakSecurityContext.class);
        when(keycloakCtx.getToken()).thenReturn(token);

        KeycloakPrincipal principal = mock(KeycloakPrincipal.class);
        when(principal.getKeycloakSecurityContext()).thenReturn(keycloakCtx);

        Authentication auth = mock(Authentication.class);
        when(auth.getPrincipal()).thenReturn(principal);

        SecurityContext ctx = mock(SecurityContext.class);
        when(ctx.getAuthentication()).thenReturn(auth);
        SecurityContextHolder.setContext(ctx);
    }

    @AfterEach
    void clearSecurityContext() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void shouldReturnActiveDriversForDivisionMain() {
        DriverFilter filter = new DriverFilter();
        filter.setDivisionIds(List.of(DIVISION_MAIN));
        filter.setIncludeTerminated(false);

        List<Staff> drivers = staffService.getAllDrivers(filter, PageRequest.of(0, 50));

        assertNotNull(drivers);
        assertEquals(2, drivers.size(), "Expected Arjun and Ravi only");

        List<Long> ids = drivers.stream().map(Staff::getId).collect(Collectors.toList());
        assertTrue(ids.contains(ARJUN_ID));
        assertTrue(ids.contains(RAVI_ID));
    }

    @Test
    void shouldFilterDriversByFirstName() {
        DriverFilter filter = new DriverFilter();
        filter.setDivisionIds(List.of(DIVISION_MAIN, DIVISION_SECOND));
        filter.setFirstName("arju");

        List<Staff> drivers = staffService.getAllDrivers(filter, PageRequest.of(0, 50));

        assertEquals(1, drivers.size());
        assertEquals(ARJUN_ID, drivers.get(0).getId());
    }

    @Test
    void shouldFilterDriversByEmployeeId() {
        DriverFilter filter = new DriverFilter();
        filter.setDivisionIds(List.of(DIVISION_MAIN));
        filter.setEmployeeId("003");

        List<Staff> drivers = staffService.getAllDrivers(filter, PageRequest.of(0, 50));

        assertEquals(1, drivers.size());
        assertEquals(RAVI_ID, drivers.get(0).getId());
    }

    @Test
    void shouldExcludeTerminatedDriversByDefault() {
        DriverFilter filter = new DriverFilter();
        filter.setDivisionIds(List.of(DIVISION_MAIN));
        filter.setIncludeTerminated(false);

        List<Staff> drivers = staffService.getAllDrivers(filter, PageRequest.of(0, 50));

        boolean containsSuresh = drivers.stream().anyMatch(s -> SURESH_ID.equals(s.getId()));
        assertFalse(containsSuresh, "Suresh must not appear when includeTerminated=false");
    }
    // 5. Include TERMINATED drivers when flag is true
    @Test
    void shouldIncludeTerminatedDriversWhenFlagTrue() {
        DriverFilter filter = new DriverFilter();
        filter.setDivisionIds(List.of(DIVISION_MAIN));
        filter.setIncludeTerminated(true);

        List<Staff> drivers = staffService.getAllDrivers(filter, PageRequest.of(0, 50));

        boolean containsSuresh = drivers.stream().anyMatch(s -> SURESH_ID.equals(s.getId()));
        assertTrue(containsSuresh, "Suresh must appear when includeTerminated=true");
    }

    // 6. Lookup by specific driverId
    @Test
    void shouldReturnSingleDriverWhenIdSpecified() {
        DriverFilter filter = new DriverFilter();
        filter.setDriverId(ARJUN_ID);

        List<Staff> drivers = staffService.getAllDrivers(filter, PageRequest.of(0, 10));

        assertEquals(1, drivers.size());
        assertEquals(ARJUN_ID, drivers.get(0).getId());
        assertEquals("Arjun", drivers.get(0).getFirstName());
    }

    // 7. Unknown division returns empty list
    @Test
    void shouldReturnEmptyListForUnknownDivision() {
        DriverFilter filter = new DriverFilter();
        filter.setDivisionIds(List.of(9999L));

        List<Staff> drivers = staffService.getAllDrivers(filter, PageRequest.of(0, 10));

        assertNotNull(drivers);
        assertTrue(drivers.isEmpty(), "No drivers should be found for non-existent division");
    }

    // 8. Create a new driver (driverId = null)
    @Test
    void shouldCreateNewDriverSuccessfully() {
        DriverInfo info = new DriverInfo();
        info.setFirstName("Zara");
        info.setLastName("Test");
        info.setDivisionId(DIVISION_MAIN);
        info.setEmployeeId("EMP-NEW");

        Staff saved = staffService.updateDriverInfo(null, info);

        assertNotNull(saved);
        assertNotNull(saved.getId(), "New driver must have an auto-generated id");
        assertEquals("Zara", saved.getFirstName());
        assertEquals("Test", saved.getLastName());
    }

    // 9. Update an existing driver
    @Test
    void shouldUpdateExistingDriverLastName() {
        DriverInfo info = new DriverInfo();
        info.setId(ARJUN_ID);
        info.setFirstName("Arjun");
        info.setLastName("Updated");
        info.setDivisionId(DIVISION_MAIN);
        info.setEmployeeId("EMP-001");

        Staff updated = staffService.updateDriverInfo(ARJUN_ID, info);

        assertNotNull(updated);
        assertEquals(ARJUN_ID, updated.getId());
        assertEquals("Updated", updated.getLastName());
    }

    // 10. Throw exception for unknown driverId
    @Test
    void shouldThrowNotFoundExceptionForUnknownDriverId() {
        DriverInfo info = new DriverInfo();
        info.setFirstName("Ghost");
        info.setLastName("Driver");
        info.setDivisionId(DIVISION_MAIN);

        assertThrows(ResourceNotFoundException.class,
                () -> staffService.updateDriverInfo(9999L, info),
                "Expected ResourceNotFoundException for driverId=9999");
    }

    // … continue with tests 5–10 in the same style …
}
