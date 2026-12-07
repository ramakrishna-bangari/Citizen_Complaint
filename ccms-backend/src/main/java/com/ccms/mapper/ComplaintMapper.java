package com.ccms.mapper;

import com.ccms.dto.response.ComplaintResponse;
import com.ccms.entity.Complaint;
import com.ccms.entity.StaffProfile;
import com.ccms.entity.User;

public final class ComplaintMapper {

    private ComplaintMapper() {
    }

    public static ComplaintResponse toComplaintResponse(Complaint complaint) {

        if (complaint == null) {
            return null;
        }

        User citizen = complaint.getUser();

        String citizenName = null;
        String citizenEmail = null;
        String citizenPhone = null;

        if (citizen != null) {
            citizenName = buildFullName(citizen.getFirstName(), citizen.getLastName());
            citizenEmail = citizen.getEmail();
            citizenPhone = citizen.getPhone();
        }

        User assignedOfficer = complaint.getAssignedOfficer();
        if (assignedOfficer == null && complaint.getIncident() != null) {
            assignedOfficer = complaint.getIncident().getAssignedOfficer();
        }

        String assignedOfficerName = null;
        String assignedOfficerEmployeeId = null;

        if (assignedOfficer != null) {
            assignedOfficerName = buildFullName(assignedOfficer.getFirstName(), assignedOfficer.getLastName());

            StaffProfile staffProfile = assignedOfficer.getStaffProfile();

            if (staffProfile != null) {

                assignedOfficerEmployeeId = staffProfile.getEmployeeId();
            }
        }

        String department = null;
        if (complaint.getDepartment() != null) {
            department = complaint.getDepartment().getDepartmentName();
        }

        if (department == null && complaint.getIncident() != null && complaint.getIncident().getDepartment() != null) {

            department = complaint.getIncident().getDepartment().getDepartmentName();
        }

        String district = null;

        if (complaint.getDistrict() != null) {

            district = complaint.getDistrict().getDistrictName();
        }

        if (district == null && complaint.getIncident() != null && complaint.getIncident().getDistrict() != null) {

            district = complaint.getIncident().getDistrict().getDistrictName();
        }

        String rejectionReason = null;

        if (complaint.getRejectionReason() != null) {

            rejectionReason = complaint.getRejectionReason().name();
        }

        String rejectedBy = null;

        if (complaint.getRejectedBy() != null) {

            rejectedBy = buildFullName(complaint.getRejectedBy().getFirstName(), complaint.getRejectedBy().getLastName());
        }

        Long incidentId = null;

        if (complaint.getIncident() != null) {

            incidentId = complaint.getIncident().getId();
        }

        return ComplaintResponse.builder()

                .id(complaint.getId())

                .title(complaint.getTitle())

                .description(complaint.getDescription())

                .location(complaint.getLocation())

                .latitude(complaint.getLatitude())

                .longitude(complaint.getLongitude())

                .imageUrl(complaint.getImageUrl())

                .status(complaint.getStatus())

                .priority(complaint.getPriority())

                .problemType(complaint.getProblemType())

                .citizenName(citizenName)

                .citizenEmail(citizenEmail)

                .citizenPhone(citizenPhone)

                .department(department)

                .district(district)

                .assignedOfficer(assignedOfficerName)

                .assignedOfficerEmployeeId(assignedOfficerEmployeeId)

                .incidentId(incidentId)

                .rejectionReason(rejectionReason)

                .rejectionNote(complaint.getRejectionNote())

                .rejectedBy(rejectedBy)

                .rejectedAt(complaint.getRejectedAt())

                .createdAt(complaint.getCreatedAt())

                .updatedAt(complaint.getUpdatedAt())

                .build();
    }

    private static String buildFullName(String firstName, String lastName) {

        String first = firstName == null ? "" : firstName.trim();

        String last = lastName == null ? "" : lastName.trim();

        if (first.isEmpty()) {

            return last.isEmpty() ? null : last;
        }

        if (last.isEmpty()) {

            return first;
        }

        return first + " " + last;
    }
}
