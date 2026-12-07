package com.ccms.controller;

import com.ccms.dto.request.ChangePasswordRequest;
import com.ccms.dto.request.CreateComplaintRequest;
import com.ccms.dto.request.UpdateProfileRequest;
import com.ccms.dto.response.ComplaintResponse;
import com.ccms.dto.response.ComplaintStatusHistoryResponse;
import com.ccms.dto.response.UserResponse;
import com.ccms.service.ComplaintService;
import com.ccms.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/citizen")
@RequiredArgsConstructor
public class CitizenController {

    private final ComplaintService complaintService;
    private final UserService userService;

    @GetMapping("/profile")
    public ResponseEntity<UserResponse> getProfile() {

        return ResponseEntity.ok(userService.getProfile());
    }

    @PutMapping("/profile")
    public ResponseEntity<UserResponse> updateProfile(@Valid @RequestBody UpdateProfileRequest request) {

        return ResponseEntity.ok(userService.updateProfile(request));
    }

    @PutMapping("/password")
    public ResponseEntity<Void> changePassword(@Valid @RequestBody ChangePasswordRequest request) {

        userService.changePassword(request);

        return ResponseEntity.noContent().build();
    }

    @PostMapping("/complaints")
    public ResponseEntity<ComplaintResponse> createComplaint(@Valid @RequestBody CreateComplaintRequest request) {

        ComplaintResponse response = complaintService.createComplaint(request);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/complaints")
    public ResponseEntity<List<ComplaintResponse>> getMyComplaints() {

        return ResponseEntity.ok(complaintService.getMyComplaints());
    }

    @GetMapping("/complaints/{complaintId}")
    public ResponseEntity<ComplaintResponse> getComplaint(@PathVariable Long complaintId) {

        return ResponseEntity.ok(complaintService.getComplaintById(complaintId));
    }

    @GetMapping("/complaints/{complaintId}/history")
    public ResponseEntity<List<ComplaintStatusHistoryResponse>> getComplaintHistory(@PathVariable Long complaintId) {

        return ResponseEntity.ok(complaintService.getComplaintHistory(complaintId));
    }
}
