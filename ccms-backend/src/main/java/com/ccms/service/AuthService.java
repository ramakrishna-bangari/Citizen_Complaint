package com.ccms.service;

import com.ccms.dto.request.*;
import com.ccms.dto.response.AuthResult;
import com.ccms.dto.response.UserResponse;
import com.ccms.entity.User;

public interface AuthService {

    AuthResult register(RegisterRequest request);

    AuthResult login(LoginRequest request);

    void sendOtp(String phone);

    AuthResult verifyOtp(VerifyOtpRequest request);

    void changePassword(User user, ChangePasswordRequest request);

    AuthResult refreshToken(String refreshToken);

    void forgotPassword(String identifier);

    void resetPassword(ResetPasswordRequest request);

    UserResponse updateProfile(User user, UpdateProfileRequest request);
}
