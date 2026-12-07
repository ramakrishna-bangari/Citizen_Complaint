package com.ccms.service.impl;

import com.ccms.dto.request.CreateDepartmentRequest;
import com.ccms.dto.request.UpdateDepartmentRequest;
import com.ccms.dto.response.DepartmentResponse;
import com.ccms.entity.Department;
import com.ccms.exception.InvalidRequestException;
import com.ccms.exception.ResourceNotFoundException;
import com.ccms.repository.DepartmentRepository;
import com.ccms.service.DepartmentService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class DepartmentServiceImpl implements DepartmentService {

    private final DepartmentRepository departmentRepository;

    @Override
    public DepartmentResponse createDepartment(CreateDepartmentRequest request) {

        String departmentName = request.getDepartmentName().trim();

        if (departmentRepository.existsByDepartmentNameIgnoreCase(departmentName)) {
            throw new InvalidRequestException("Department already exists.");
        }

        Department department = Department.builder().departmentName(departmentName).description(request.getDescription() == null ? null : request.getDescription().trim()).active(true).build();

        Department saved = departmentRepository.save(department);

        return toResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public List<DepartmentResponse> getAllDepartments() {

        return departmentRepository.findAllByOrderByDepartmentNameAsc().stream().map(this::toResponse).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<DepartmentResponse> getActiveDepartments() {

        return departmentRepository.findByActiveTrueOrderByDepartmentNameAsc().stream().map(this::toResponse).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public DepartmentResponse getDepartmentById(Long departmentId) {

        Department department = departmentRepository.findById(departmentId).orElseThrow(() -> new ResourceNotFoundException("Department not found."));

        return toResponse(department);
    }

    @Override
    public DepartmentResponse updateDepartment(Long departmentId, UpdateDepartmentRequest request) {

        Department department = departmentRepository.findById(departmentId).orElseThrow(() -> new ResourceNotFoundException("Department not found."));

        String newName = request.getDepartmentName().trim();

        boolean nameChanged = !department.getDepartmentName().equalsIgnoreCase(newName);

        if (nameChanged && departmentRepository.existsByDepartmentNameIgnoreCaseAndIdNot(newName, departmentId)) {
            throw new InvalidRequestException("Another department already uses this name.");
        }

        department.setDepartmentName(newName);

        department.setDescription(request.getDescription() == null ? null : request.getDescription().trim());

        Department updated = departmentRepository.save(department);

        return toResponse(updated);
    }

    private DepartmentResponse toResponse(Department department) {

        return DepartmentResponse.builder().id(department.getId()).departmentName(department.getDepartmentName()).description(department.getDescription()).createdAt(department.getCreatedAt()).updatedAt(department.getUpdatedAt()).build();
    }
}
