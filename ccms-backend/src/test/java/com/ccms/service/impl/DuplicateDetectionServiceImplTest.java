package com.ccms.service.impl;

import com.ccms.entity.Complaint;
import com.ccms.entity.Department;
import com.ccms.entity.District;
import com.ccms.entity.Incident;
import com.ccms.repository.ComplaintRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DuplicateDetectionServiceImplTest {

    @Mock
    private ComplaintRepository complaintRepository;

    @InjectMocks
    private DuplicateDetectionServiceImpl duplicateDetectionService;

    private District district;
    private Department department;
    private Incident activeIncident;

    @BeforeEach
    void setUp() {
        district = District.builder().id(1L).districtName("Warangal").active(true).build();
        department = Department.builder().id(1L).departmentName("ENGINEERING").active(true).build();
        activeIncident = Incident.builder().id(10L).status("OPEN").build();
    }

    @Test
    void findDuplicate_matchesNearbyActiveComplaintWithSimilarDescription() {
        Complaint existing = Complaint.builder()
                .id(1L)
                .problemType("POTHOLE")
                .status("ASSIGNED")
                .latitude(17.9689)
                .longitude(79.5941)
                .description("Huge pothole blocking traffic near Kazipet main road")
                .incident(activeIncident)
                .build();

        when(complaintRepository.findByDistrictAndDepartment(district, department)).thenReturn(List.of(existing));

        Complaint match = duplicateDetectionService.findDuplicate(
                district,
                department,
                "POTHOLE",
                17.9695,
                79.5945,
                "Huge pothole blocking traffic near Kazipet road"
        );

        assertNotNull(match);
        assertEquals(1L, match.getId());
    }

    @Test
    void findDuplicate_returnsNullWhenOutsideProblemRadius() {
        Complaint farComplaint = Complaint.builder()
                .id(2L)
                .problemType("POTHOLE")
                .status("ASSIGNED")
                .latitude(18.1000)
                .longitude(79.7000)
                .description("Huge pothole blocking traffic near Kazipet main road")
                .incident(activeIncident)
                .build();

        when(complaintRepository.findByDistrictAndDepartment(district, department)).thenReturn(List.of(farComplaint));

        Complaint match = duplicateDetectionService.findDuplicate(
                district,
                department,
                "POTHOLE",
                17.9689,
                79.5941,
                "Huge pothole blocking traffic near Kazipet main road"
        );

        assertNull(match);
    }

    @Test
    void findDuplicate_skipsRejectedAndResolvedComplaints() {
        Incident resolvedIncident = Incident.builder().id(11L).status("RESOLVED").build();

        Complaint rejected = Complaint.builder()
                .id(3L).problemType("POTHOLE").status("REJECTED")
                .latitude(17.9689).longitude(79.5941)
                .description("Huge pothole blocking traffic near Kazipet main road")
                .incident(null).build();

        Complaint resolved = Complaint.builder()
                .id(4L).problemType("POTHOLE").status("RESOLVED")
                .latitude(17.9689).longitude(79.5941)
                .description("Huge pothole blocking traffic near Kazipet main road")
                .incident(resolvedIncident).build();

        Complaint complaintWithResolvedIncident = Complaint.builder()
                .id(5L).problemType("POTHOLE").status("ASSIGNED")
                .latitude(17.9689).longitude(79.5941)
                .description("Huge pothole blocking traffic near Kazipet main road")
                .incident(resolvedIncident).build();

        when(complaintRepository.findByDistrictAndDepartment(district, department))
                .thenReturn(List.of(rejected, resolved, complaintWithResolvedIncident));

        Complaint match = duplicateDetectionService.findDuplicate(
                district,
                department,
                "POTHOLE",
                17.9689,
                79.5941,
                "Huge pothole blocking traffic near Kazipet main road"
        );

        assertNull(match);
    }
}
