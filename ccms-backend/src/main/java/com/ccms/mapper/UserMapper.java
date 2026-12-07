package com.ccms.mapper;

import com.ccms.dto.response.StaffProfileResponse;
import com.ccms.dto.response.UserResponse;
import com.ccms.entity.StaffProfile;
import com.ccms.entity.User;

public final class UserMapper {

    private UserMapper() {
    }

    public static UserResponse toUserResponse(User user) {

        if (user == null) {
            return null;
        }

        String roleName = null;
        if (user.getRole() != null) {
            roleName = user.getRole().getRoleName();

            if (roleName != null) {
                roleName = roleName.trim();

                if (roleName.startsWith("ROLE_")) {
                    roleName = roleName.substring(5);
                }
                roleName = roleName.toUpperCase();
            }
        }

        StaffProfileResponse staffProfileResponse = null;

        StaffProfile staffProfile = user.getStaffProfile();

        if (staffProfile != null) {
            staffProfileResponse = StaffProfileResponse.builder().employeeId(staffProfile.getEmployeeId()).department(staffProfile.getDepartment() != null ? staffProfile.getDepartment().getDepartmentName() : null).district(staffProfile.getDistrict() != null ? staffProfile.getDistrict().getDistrictName() : null).active(staffProfile.getActive()).build();
        }

        return UserResponse.builder().id(user.getId()).firstName(user.getFirstName()).lastName(user.getLastName()).email(user.getEmail()).phone(user.getPhone()).address(user.getAddress()).role(roleName).isActive(user.getIsActive()).staffProfile(staffProfileResponse).build();
    }
}
