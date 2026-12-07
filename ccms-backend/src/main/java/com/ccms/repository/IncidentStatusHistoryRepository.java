package com.ccms.repository;

import com.ccms.entity.Incident;
import com.ccms.entity.IncidentStatusHistory;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface IncidentStatusHistoryRepository extends JpaRepository<IncidentStatusHistory, Long> {

    List<IncidentStatusHistory> findByIncidentOrderByChangedAtDesc(Incident incident);
}
