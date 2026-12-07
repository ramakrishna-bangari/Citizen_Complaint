package com.ccms.repository;

import com.ccms.entity.Incident;
import com.ccms.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface IncidentRepository extends JpaRepository<Incident, Long> {

    @Override
    @EntityGraph(attributePaths = {"department", "district", "assignedOfficer"})
    List<Incident> findAll();

    @Override
    @EntityGraph(attributePaths = {"department", "district", "assignedOfficer"})
    Page<Incident> findAll(Pageable pageable);

    @EntityGraph(attributePaths = {"department", "district", "assignedOfficer"})
    List<Incident> findByStatus(String status);

    long countByStatus(String status);

    long countByAssignedOfficerIsNull();

    @EntityGraph(attributePaths = {"department", "district", "assignedOfficer"})
    List<Incident> findByAssignedOfficer(User officer);

    @EntityGraph(attributePaths = {"department", "district", "assignedOfficer"})
    Page<Incident> findByAssignedOfficer(User officer, Pageable pageable);

    @EntityGraph(attributePaths = {"department", "district", "assignedOfficer"})
    Page<Incident> findByAssignedOfficerAndStatus(User officer, String status, Pageable pageable);

    long countByAssignedOfficerAndStatus(User officer, String status);

    @EntityGraph(attributePaths = {"department", "district", "assignedOfficer"})
    Page<Incident> findByStatus(String status, Pageable pageable);

    @EntityGraph(attributePaths = {"department", "district", "assignedOfficer"})
    Page<Incident> findByDepartmentId(Long departmentId, Pageable pageable);

    @EntityGraph(attributePaths = {"department", "district", "assignedOfficer"})
    Page<Incident> findByDistrictId(Long districtId, Pageable pageable);

    @EntityGraph(attributePaths = {"department", "district", "assignedOfficer"})
    Page<Incident> findByDepartmentIdAndDistrictId(Long departmentId, Long districtId, Pageable pageable);

    @EntityGraph(attributePaths = {"department", "district", "assignedOfficer"})
    Page<Incident> findByStatusAndDepartmentId(String status, Long departmentId, Pageable pageable);

    @EntityGraph(attributePaths = {"department", "district", "assignedOfficer"})
    Page<Incident> findByStatusAndDistrictId(String status, Long districtId, Pageable pageable);

    @EntityGraph(attributePaths = {"department", "district", "assignedOfficer"})
    Page<Incident> findByStatusAndDepartmentIdAndDistrictId(String status, Long departmentId, Long districtId, Pageable pageable);

    @Query("""
            SELECT i.department.departmentName, COUNT(i) FROM Incident i
            GROUP BY i.department.departmentName
            """)
    List<Object[]> countIncidentsByDepartment();

    @Query("""
            SELECT i.district.districtName, COUNT(i)
            FROM Incident i
            GROUP BY i.district.districtName
            """)
    List<Object[]> countIncidentsByDistrict();
}
