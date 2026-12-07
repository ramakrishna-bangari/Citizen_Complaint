package com.ccms.service;

import com.ccms.dto.request.CreateOfficerRequest;
import com.ccms.dto.request.UpdateOfficerRequest;
import com.ccms.dto.response.UserResponse;

import java.util.List;

public interface AdminService {

    List<UserResponse> getOfficers();

    UserResponse getOfficerById(Long officerId);

    UserResponse createOfficer(CreateOfficerRequest request);

    UserResponse updateOfficer(Long officerId, UpdateOfficerRequest request);
}
