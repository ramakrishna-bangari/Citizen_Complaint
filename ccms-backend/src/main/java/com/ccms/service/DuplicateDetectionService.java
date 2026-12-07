package com.ccms.service;

import com.ccms.entity.Complaint;
import com.ccms.entity.Department;
import com.ccms.entity.District;

public interface DuplicateDetectionService {

    Complaint findDuplicate(District district, Department department, String problemType, Double latitude, Double longitude, String description);
}
