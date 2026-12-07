package com.ccms.service;

import com.ccms.dto.request.CreateDepartmentRequest;
import com.ccms.dto.request.UpdateDepartmentRequest;
import com.ccms.dto.response.DepartmentResponse;

import java.util.List;

public interface DepartmentService {

    DepartmentResponse createDepartment(CreateDepartmentRequest request);

    List<DepartmentResponse> getAllDepartments();

    List<DepartmentResponse> getActiveDepartments();

    DepartmentResponse getDepartmentById(Long departmentId);

    DepartmentResponse updateDepartment(Long departmentId, UpdateDepartmentRequest request);
}
