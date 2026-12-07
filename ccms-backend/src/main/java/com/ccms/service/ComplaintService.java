package com.ccms.service;

import com.ccms.dto.request.CreateComplaintRequest;
import com.ccms.dto.request.RejectComplaintRequest;
import com.ccms.dto.request.UpdateComplaintStatusRequest;
import com.ccms.dto.response.ComplaintResponse;
import com.ccms.dto.response.ComplaintStatusHistoryResponse;
import org.springframework.data.domain.Page;

import java.util.List;

public interface ComplaintService {

    ComplaintResponse createComplaint(CreateComplaintRequest request);

    List<ComplaintResponse> getMyComplaints();

    List<ComplaintResponse> getAllComplaints();

    Page<ComplaintResponse> getComplaints(int page, int size, String status, String priority);

    ComplaintResponse getComplaintById(Long complaintId);

    ComplaintResponse updateComplaintStatus(Long complaintId, UpdateComplaintStatusRequest request);

    ComplaintResponse rejectComplaint(Long complaintId, RejectComplaintRequest request);

    List<ComplaintStatusHistoryResponse> getComplaintHistory(Long complaintId);

    List<ComplaintResponse> getOfficerComplaints();

    Page<ComplaintResponse> getOfficerComplaints(int page, int size, String status, String priority);

    ComplaintResponse getOfficerComplaint(Long complaintId);

    ComplaintResponse updateOfficerComplaintStatus(Long complaintId, UpdateComplaintStatusRequest request);

    ComplaintResponse rejectOfficerComplaint(Long complaintId, RejectComplaintRequest request);
}
