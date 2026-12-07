package com.ccms.repository;

import com.ccms.entity.Complaint;
import com.ccms.entity.ComplaintStatusHistory;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ComplaintStatusHistoryRepository extends JpaRepository<ComplaintStatusHistory, Long> {
    List<ComplaintStatusHistory> findByComplaintOrderByUpdatedAtAsc(Complaint complaint);

}
