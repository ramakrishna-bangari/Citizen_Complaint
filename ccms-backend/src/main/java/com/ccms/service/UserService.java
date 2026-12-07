package com.ccms.service;

import com.ccms.dto.request.UpdateProfileRequest;
import com.ccms.dto.response.UserResponse;
import com.ccms.dto.request.ChangePasswordRequest;

public interface UserService {

    UserResponse getProfile();
    UserResponse updateProfile(UpdateProfileRequest request);
    void changePassword(ChangePasswordRequest request);

}
