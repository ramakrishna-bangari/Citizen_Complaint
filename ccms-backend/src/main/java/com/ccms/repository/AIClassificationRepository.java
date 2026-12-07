package com.ccms.repository;

import com.ccms.entity.AIClassification;
import com.ccms.entity.Complaint;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface AIClassificationRepository extends JpaRepository<AIClassification, Long> {
    Optional<AIClassification> findByComplaint(Complaint complaint);

}
