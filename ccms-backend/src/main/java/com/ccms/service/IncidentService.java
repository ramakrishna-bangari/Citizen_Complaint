package com.ccms.service;

import com.ccms.dto.request.AssignIncidentRequest;
import com.ccms.dto.request.UpdateIncidentStatusRequest;
import com.ccms.dto.response.IncidentResponse;
import com.ccms.dto.response.IncidentStatusHistoryResponse;
import com.ccms.entity.Incident;
import org.springframework.data.domain.Page;

import java.util.List;

public interface IncidentService {

    IncidentResponse getIncidentById(Long incidentId);

    List<IncidentResponse> getAllIncidents();

    Page<IncidentResponse> getIncidents(int page, int size, String status, Long departmentId, Long districtId);

    List<IncidentResponse> getOpenIncidents();

    void autoAssignIncident(Incident incident);

    IncidentResponse assignIncident(Long incidentId, AssignIncidentRequest request);

    IncidentResponse updateIncidentStatus(Long incidentId, UpdateIncidentStatusRequest request);

    List<IncidentStatusHistoryResponse> getIncidentHistory(Long incidentId);

    List<IncidentResponse> getOfficerIncidents();

    Page<IncidentResponse> getOfficerIncidents(int page, int size, String status, Long departmentId, Long districtId);

    IncidentResponse getOfficerIncident(Long incidentId);

    IncidentResponse updateOfficerIncidentStatus(Long incidentId, UpdateIncidentStatusRequest request);
}
