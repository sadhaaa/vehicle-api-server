package com.thirdeye.vehicle.api.controller.impl;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

import com.thirdeye.vehicle.api.entity.Staff;
import com.thirdeye.vehicle.api.model.DriverFilter;
import com.thirdeye.vehicle.api.model.DriverInfo;
import com.thirdeye.vehicle.api.model.Pagination;
import com.thirdeye.vehicle.api.model.Response;
import com.thirdeye.vehicle.api.service.StaffService;
import com.thirdeye.vehicle.api.util.StaffMapper;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.keycloak.KeycloakPrincipal;
import org.keycloak.KeycloakSecurityContext;
import org.keycloak.representations.AccessToken;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.context.request.NativeWebRequest;

import java.util.Collections;
import java.util.List;

@ExtendWith(MockitoExtension.class)
class DriverApiControllerTest {

    private static final Long ID_ALICE   = 1L;
    private static final Long ID_BOB     = 2L;
    private static final Long DIV_ALPHA  = 10L;
    private static final Long DIV_BETA   = 20L;

    @Mock private StaffService staffService;
    @Mock private StaffMapper  staffMapper;
    @Mock private NativeWebRequest nativeWebRequest;

    @InjectMocks
    private DriverApiController controller;

    private Pagination   pagination;
    private DriverFilter filter;

    @BeforeEach
    void initSecurityContext() {
        AccessToken token = new AccessToken();
        token.getOtherClaims().put("divisionAccessList", "10,20");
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

        pagination = new Pagination();
        pagination.setPage(0);
        pagination.setPageSize(10);

        filter = new DriverFilter();
        filter.setDivisionIds(List.of(DIV_ALPHA));
        filter.setWithoutVehicle(false);
        filter.setMyDriverOnly(false);
    }

    @AfterEach
    void resetSecurityContext() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void getDriverInfosReturnsVehicleInfo() throws Exception {
        Staff alice = buildStaff(ID_ALICE, "Alice", "Smith", DIV_ALPHA, Staff.Status.ACTIVE);
        DriverInfo aliceInfo = buildDriverInfo(ID_ALICE, "Alice", "Smith", DIV_ALPHA, "Truck-100");

        when(staffService.getAllDrivers(any(DriverFilter.class), any(PageRequest.class))).thenReturn(List.of(alice));
        when(staffMapper.toModelDriverInfo(alice)).thenReturn(aliceInfo);

        ResponseEntity<List<DriverInfo>> response = controller.getDriverInfos(pagination, filter);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(1, response.getBody().size());
        assertEquals("Alice", response.getBody().get(0).getFirstName());
        assertEquals("Truck-100", response.getBody().get(0).getVehicleName());
        verify(staffService, times(1)).getAllDrivers(any(), any());
        verify(staffMapper, times(1)).toModelDriverInfo(alice);
        verify(staffMapper, never()).toModelDriverInfoWithoutVehicle(any());
    }

    @Test
    void getDriverInfosUsesWithoutVehicleMapper() throws Exception {
        filter.setWithoutVehicle(true);
        filter.setDivisionIds(List.of(DIV_BETA));

        Staff bob = buildStaff(ID_BOB, "Bob", "Jones", DIV_BETA, Staff.Status.ACTIVE);
        DriverInfo bobInfo = buildDriverInfo(ID_BOB, "Bob", "Jones", DIV_BETA, null);

        when(staffService.getAllDrivers(any(DriverFilter.class), any(PageRequest.class))).thenReturn(List.of(bob));
        when(staffMapper.toModelDriverInfoWithoutVehicle(bob)).thenReturn(bobInfo);

        ResponseEntity<List<DriverInfo>> response = controller.getDriverInfos(pagination, filter);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(1, response.getBody().size());
        verify(staffMapper, times(1)).toModelDriverInfoWithoutVehicle(bob);
        verify(staffMapper, never()).toModelDriverInfo(any());
    }

    @Test
    void getDriverInfosMyDriverOnlyUsesWithoutVehicleMapper() throws Exception {
        filter.setMyDriverOnly(true);

        Staff carol = buildStaff(3L, "Carol", "White", DIV_ALPHA, Staff.Status.ACTIVE);
        DriverInfo carolInfo = buildDriverInfo(3L, "Carol", "White", DIV_ALPHA, null);

        when(staffService.getAllDrivers(any(DriverFilter.class), any(PageRequest.class))).thenReturn(List.of(carol));
        when(staffMapper.toModelDriverInfoWithoutVehicle(carol)).thenReturn(carolInfo);

        ResponseEntity<List<DriverInfo>> response = controller.getDriverInfos(pagination, filter);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(1, response.getBody().size());
        verify(staffMapper, times(1)).toModelDriverInfoWithoutVehicle(carol);
    }

    @Test
    void getDriverInfosEmptyResult() throws Exception {
        when(staffService.getAllDrivers(any(DriverFilter.class), any(PageRequest.class)))
                .thenReturn(Collections.emptyList());

        ResponseEntity<List<DriverInfo>> response = controller.getDriverInfos(pagination, filter);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertTrue(response.getBody().isEmpty());
        verify(staffMapper, never()).toModelDriverInfo(any());
        verify(staffMapper, never()).toModelDriverInfoWithoutVehicle(any());
    }

    @Test
    void getDriverInfosEnrichesEmptyDivisionIds() throws Exception {
        filter.setDivisionIds(Collections.emptyList());

        when(staffService.getAllDrivers(any(DriverFilter.class), any(PageRequest.class)))
                .thenReturn(Collections.emptyList());

        ResponseEntity<List<DriverInfo>> response = controller.getDriverInfos(pagination, filter);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(filter.getDivisionIds());
        assertFalse(filter.getDivisionIds().isEmpty());
    }

    @Test
    void updateDriverInfoReturns200() {
        DriverInfo info = buildDriverInfo(ID_ALICE, "Alice", "Updated", DIV_ALPHA, null);
        Staff updated = buildStaff(ID_ALICE, "Alice", "Updated", DIV_ALPHA, Staff.Status.ACTIVE);
        when(staffService.updateDriverInfo(eq(ID_ALICE), eq(info))).thenReturn(updated);

        ResponseEntity<Response> response = controller.updateDriverInfo(ID_ALICE, info);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        verify(staffService, times(1)).updateDriverInfo(ID_ALICE, info);
    }

    @Test
    void createDriverInfoReturnsNewId() {
        DriverInfo newInfo = buildDriverInfo(null, "New", "Driver", DIV_ALPHA, null);
        Staff persisted = buildStaff(99L, "New", "Driver", DIV_ALPHA, Staff.Status.ACTIVE);
        when(staffService.updateDriverInfo(eq(null), eq(newInfo))).thenReturn(persisted);

        ResponseEntity<Response> response = controller.createDriverInfo(newInfo);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(99L, response.getBody().getId());
        verify(staffService, times(1)).updateDriverInfo(null, newInfo);
    }

    @Test
    void createDriverInfoNullIdFromService() {
        DriverInfo newInfo = buildDriverInfo(null, "Edge", "Case", DIV_ALPHA, null);
        Staff persisted = buildStaff(null, "Edge", "Case", DIV_ALPHA, Staff.Status.ACTIVE);
        when(staffService.updateDriverInfo(eq(null), eq(newInfo))).thenReturn(persisted);

        ResponseEntity<Response> response = controller.createDriverInfo(newInfo);

        assertEquals(HttpStatus.OK, response.getStatusCode());
    }

    // helpers
    private Staff buildStaff(Long id, String first, String last, Long divisionId, Staff.Status status) {
        Staff s = new Staff();
        s.setId(id);
        s.setFirstName(first);
        s.setLastName(last);
        s.setDivisionId(divisionId);
        s.setStatus(status);
        return s;
    }

    private DriverInfo buildDriverInfo(Long id, String first, String last, Long divisionId, String vehicleName) {
        DriverInfo d = new DriverInfo();
        d.setId(id);
        d.setFirstName(first);
        d.setLastName(last);
        d.setDivisionId(divisionId);
        d.setVehicleName(vehicleName);
        return d;
    }
}
