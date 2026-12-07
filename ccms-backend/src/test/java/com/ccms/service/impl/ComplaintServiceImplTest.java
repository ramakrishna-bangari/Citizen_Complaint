package com.ccms.service.impl;

import com.ccms.ai.GeminiRequest;
import com.ccms.ai.GeminiResponse;
import com.ccms.dto.request.CreateComplaintRequest;
import com.ccms.dto.request.UpdateComplaintStatusRequest;
import com.ccms.dto.response.ComplaintResponse;
import com.ccms.entity.*;
import com.ccms.exception.InvalidRequestException;
import com.ccms.repository.*;
import com.ccms.service.AIService;
import com.ccms.service.DuplicateDetectionService;
import com.ccms.service.IncidentService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ComplaintServiceImplTest {

    @Mock
    private ComplaintRepository complaintRepository;
    @Mock
    private ComplaintStatusHistoryRepository complaintStatusHistoryRepository;
    @Mock
    private DepartmentRepository departmentRepository;
    @Mock
    private DistrictRepository districtRepository;
    @Mock
    private IncidentRepository incidentRepository;
    @Mock
    private UserRepository userRepository;
    @Mock
    private AIService aiService;
    @Mock
    private DuplicateDetectionService duplicateDetectionService;
    @Mock
    private IncidentService incidentService;

    @InjectMocks
    private ComplaintServiceImpl complaintService;

    private User citizen;
    private User otherCitizen;
    private User officer;
    private Department department;
    private District district;

    @BeforeEach
    void setUp() {
        Role citizenRole = Role.builder().id(1L).roleName("CITIZEN").build();
        Role officerRole = Role.builder().id(2L).roleName("OFFICER").build();

        citizen = User.builder().id(10L).firstName("Ravi").lastName("Kumar").email("ravi@example.com").phone("9876543210").role(citizenRole).isActive(true).build();
        otherCitizen = User.builder().id(11L).firstName("Sita").lastName("Devi").email("sita@example.com").phone("9876543211").role(citizenRole).isActive(true).build();
        officer = User.builder().id(20L).firstName("Arjun").lastName("Rao").email("arjun@example.com").phone("9876543212").role(officerRole).isActive(true).build();

        department = Department.builder().id(1L).departmentName("ENGINEERING").active(true).build();
        district = District.builder().id(1L).districtName("Warangal").active(true).build();

        authenticateAs(citizen);
    }

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void createComplaint_createsNewIncidentAndAssignsOfficerWhenAvailable() {
        when(userRepository.findById(citizen.getId())).thenReturn(Optional.of(citizen));
        when(aiService.classifyComplaint(any(GeminiRequest.class))).thenReturn(
                GeminiResponse.builder().valid(true).department("ENGINEERING").problemType("POTHOLE").priority("HIGH").build()
        );
        when(departmentRepository.findByDepartmentNameIgnoreCase("ENGINEERING")).thenReturn(Optional.of(department));
        when(districtRepository.findById(1L)).thenReturn(Optional.of(district));
        when(duplicateDetectionService.findDuplicate(district, department, "POTHOLE", 17.96, 79.59, "Deep pothole near main road")).thenReturn(null);
        when(incidentRepository.save(any(Incident.class))).thenAnswer(invocation -> {
            Incident inc = invocation.getArgument(0);
            inc.setId(100L);
            return inc;
        });
        doAnswer(invocation -> {
            Incident inc = invocation.getArgument(0);
            inc.setAssignedOfficer(officer);
            inc.setStatus("ASSIGNED");
            return null;
        }).when(incidentService).autoAssignIncident(any(Incident.class));
        when(complaintRepository.save(any(Complaint.class))).thenAnswer(invocation -> {
            Complaint saved = invocation.getArgument(0);
            saved.setId(200L);
            return saved;
        });

        CreateComplaintRequest request = CreateComplaintRequest.builder()
                .title("Road Pothole")
                .description("Deep pothole near main road")
                .location("Hanamkonda Main Road")
                .districtId(1L)
                .latitude(17.96)
                .longitude(79.59)
                .build();

        ComplaintResponse response = complaintService.createComplaint(request);

        assertEquals(200L, response.getId());
        assertEquals(100L, response.getIncidentId());
        assertEquals("ASSIGNED", response.getStatus());
        assertEquals("HIGH", response.getPriority());
        assertEquals("ENGINEERING", response.getDepartment());
        assertEquals("Arjun Rao", response.getAssignedOfficer());
        verify(complaintStatusHistoryRepository, times(1)).save(any(ComplaintStatusHistory.class));
    }

    @Test
    void createComplaint_linksToExistingIncidentWhenDuplicateFound() {
        Incident existingIncident = Incident.builder().id(55L).department(department).district(district).assignedOfficer(officer).status("ASSIGNED").build();
        Complaint existingComplaint = Complaint.builder().id(44L).incident(existingIncident).build();

        when(userRepository.findById(citizen.getId())).thenReturn(Optional.of(citizen));
        when(aiService.classifyComplaint(any(GeminiRequest.class))).thenReturn(
                GeminiResponse.builder().valid(true).department("ENGINEERING").problemType("POTHOLE").priority("MEDIUM").build()
        );
        when(departmentRepository.findByDepartmentNameIgnoreCase("ENGINEERING")).thenReturn(Optional.of(department));
        when(districtRepository.findById(1L)).thenReturn(Optional.of(district));
        when(duplicateDetectionService.findDuplicate(district, department, "POTHOLE", 17.96, 79.59, "Same pothole on road")).thenReturn(existingComplaint);
        when(complaintRepository.save(any(Complaint.class))).thenAnswer(invocation -> {
            Complaint saved = invocation.getArgument(0);
            saved.setId(201L);
            return saved;
        });

        CreateComplaintRequest request = CreateComplaintRequest.builder()
                .title("Pothole")
                .description("Same pothole on road")
                .location("Main Road")
                .districtId(1L)
                .latitude(17.96)
                .longitude(79.59)
                .build();

        ComplaintResponse response = complaintService.createComplaint(request);

        assertEquals(55L, response.getIncidentId());
        assertEquals("ASSIGNED", response.getStatus());
        verify(incidentRepository, never()).save(any(Incident.class));
    }

    @Test
    void createComplaint_marksRejectedWhenAiFlagsInvalid() {
        when(userRepository.findById(citizen.getId())).thenReturn(Optional.of(citizen));
        when(aiService.classifyComplaint(any(GeminiRequest.class))).thenReturn(
                GeminiResponse.builder().valid(false).build()
        );
        when(districtRepository.findById(1L)).thenReturn(Optional.of(district));
        when(complaintRepository.save(any(Complaint.class))).thenAnswer(invocation -> {
            Complaint saved = invocation.getArgument(0);
            saved.setId(202L);
            return saved;
        });

        CreateComplaintRequest request = CreateComplaintRequest.builder()
                .title("Test")
                .description("Random invalid message")
                .location("Unknown")
                .districtId(1L)
                .build();

        ComplaintResponse response = complaintService.createComplaint(request);

        assertEquals("REJECTED", response.getStatus());
        assertNull(response.getIncidentId());
        verify(incidentRepository, never()).save(any());
    }

    @Test
    void getComplaintById_deniesCitizenViewingAnotherCitizensComplaint() {
        Complaint othersComplaint = Complaint.builder().id(300L).user(otherCitizen).district(district).build();

        when(userRepository.findById(citizen.getId())).thenReturn(Optional.of(citizen));
        when(complaintRepository.findById(300L)).thenReturn(Optional.of(othersComplaint));

        assertThrows(InvalidRequestException.class, () -> complaintService.getComplaintById(300L));
    }

    @Test
    void updateComplaintStatus_deniesCitizenRole() {
        Complaint ownComplaint = Complaint.builder().id(301L).user(citizen).status("PENDING").build();

        when(userRepository.findById(citizen.getId())).thenReturn(Optional.of(citizen));
        when(complaintRepository.findById(301L)).thenReturn(Optional.of(ownComplaint));

        UpdateComplaintStatusRequest request = new UpdateComplaintStatusRequest();
        request.setStatus("RESOLVED");

        assertThrows(InvalidRequestException.class, () -> complaintService.updateComplaintStatus(301L, request));
    }

    private void authenticateAs(User user) {
        UsernamePasswordAuthenticationToken auth = new UsernamePasswordAuthenticationToken(user, null, user.getAuthorities());
        SecurityContextHolder.getContext().setAuthentication(auth);
    }
}
