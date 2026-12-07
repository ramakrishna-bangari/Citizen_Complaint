package com.ccms.service.impl;

import com.ccms.dto.request.UpdateIncidentStatusRequest;
import com.ccms.dto.response.IncidentResponse;
import com.ccms.entity.*;
import com.ccms.repository.*;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class IncidentServiceImplTest {

    @Mock
    private IncidentRepository incidentRepository;
    @Mock
    private IncidentStatusHistoryRepository incidentStatusHistoryRepository;
    @Mock
    private ComplaintRepository complaintRepository;
    @Mock
    private ComplaintStatusHistoryRepository complaintStatusHistoryRepository;
    @Mock
    private StaffProfileRepository staffProfileRepository;
    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private IncidentServiceImpl incidentService;

    private Department department;
    private District district;
    private User officer;
    private StaffProfile officerProfile;

    @BeforeEach
    void setUp() {
        Role officerRole = Role.builder().id(2L).roleName("OFFICER").build();
        department = Department.builder().id(1L).departmentName("WATER_SUPPLY").active(true).build();
        district = District.builder().id(1L).districtName("Warangal").active(true).build();
        officer = User.builder().id(25L).firstName("Meena").lastName("Rao").email("meena@example.com").phone("9876543219").role(officerRole).isActive(true).build();
        officerProfile = StaffProfile.builder().id(5L).user(officer).employeeId("EMP-101").department(department).district(district).active(true).build();
    }

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void autoAssignIncident_assignsMatchingActiveOfficerAndUpdatesComplaints() {
        Incident incident = Incident.builder().id(10L).department(department).district(district).status("OPEN").build();
        Complaint linkedComplaint = Complaint.builder().id(50L).incident(incident).status("PENDING").build();

        when(staffProfileRepository.findByDepartmentAndDistrictAndActiveTrue(department, district)).thenReturn(List.of(officerProfile));
        when(incidentRepository.save(any(Incident.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(complaintRepository.findByIncident(incident)).thenReturn(List.of(linkedComplaint));
        when(complaintRepository.save(any(Complaint.class))).thenAnswer(invocation -> invocation.getArgument(0));

        incidentService.autoAssignIncident(incident);

        assertEquals("ASSIGNED", incident.getStatus());
        assertEquals(officer, incident.getAssignedOfficer());
        assertEquals("ASSIGNED", linkedComplaint.getStatus());
        assertEquals(officer, linkedComplaint.getAssignedOfficer());
        verify(incidentStatusHistoryRepository, times(1)).save(any(IncidentStatusHistory.class));
        verify(complaintStatusHistoryRepository, times(1)).save(any(ComplaintStatusHistory.class));
    }

    @Test
    void autoAssignIncident_leavesIncidentOpenWhenNoOfficerMatches() {
        Incident incident = Incident.builder().id(11L).department(department).district(district).status("OPEN").build();

        when(staffProfileRepository.findByDepartmentAndDistrictAndActiveTrue(department, district)).thenReturn(List.of());
        when(incidentRepository.save(any(Incident.class))).thenAnswer(invocation -> invocation.getArgument(0));

        incidentService.autoAssignIncident(incident);

        assertEquals("OPEN", incident.getStatus());
        assertNull(incident.getAssignedOfficer());
        verify(incidentStatusHistoryRepository, never()).save(any());
    }

    @Test
    void updateIncidentStatus_propagatesToActiveComplaintsAndSkipsRejectedOnes() {
        UsernamePasswordAuthenticationToken auth = new UsernamePasswordAuthenticationToken(officer, null, officer.getAuthorities());
        SecurityContextHolder.getContext().setAuthentication(auth);

        Incident incident = Incident.builder().id(12L).department(department).district(district).assignedOfficer(officer).status("ASSIGNED").build();
        Complaint activeComplaint = Complaint.builder().id(60L).incident(incident).status("ASSIGNED").build();
        Complaint rejectedComplaint = Complaint.builder().id(61L).incident(incident).status("REJECTED").build();

        when(userRepository.findById(officer.getId())).thenReturn(Optional.of(officer));
        when(incidentRepository.findById(12L)).thenReturn(Optional.of(incident));
        when(incidentRepository.save(any(Incident.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(complaintRepository.findByIncident(incident)).thenReturn(List.of(activeComplaint, rejectedComplaint));
        when(complaintRepository.save(any(Complaint.class))).thenAnswer(invocation -> invocation.getArgument(0));

        UpdateIncidentStatusRequest request = new UpdateIncidentStatusRequest();
        request.setStatus("RESOLVED");

        IncidentResponse response = incidentService.updateIncidentStatus(12L, request);

        assertEquals("RESOLVED", response.getStatus());
        assertEquals("RESOLVED", activeComplaint.getStatus());
        assertEquals("REJECTED", rejectedComplaint.getStatus());
        verify(complaintStatusHistoryRepository, times(1)).save(any(ComplaintStatusHistory.class));
    }
}
