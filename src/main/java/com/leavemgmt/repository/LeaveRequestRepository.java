package com.leavemgmt.repository;

import com.leavemgmt.model.LeaveRequest;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

// Repository for DB operations - Spring Data JPA does the heavy lifting
@Repository
public interface LeaveRequestRepository extends JpaRepository<LeaveRequest, Long> {
    
    List<LeaveRequest> findByStatus(String status);
    
    List<LeaveRequest> findByEmployeeId(String employeeId);
    
    // sort by most recent first
    List<LeaveRequest> findAllByOrderByAppliedDateTimeDesc();
}
