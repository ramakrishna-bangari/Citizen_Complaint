package com.ccms.repository;

import com.ccms.entity.District;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface DistrictRepository extends JpaRepository<District, Long> {

    boolean existsByDistrictName(String districtName);

    List<District> findByActiveTrueOrderByDistrictNameAsc();
}
