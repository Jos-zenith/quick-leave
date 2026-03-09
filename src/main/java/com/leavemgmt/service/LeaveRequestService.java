package com.leavemgmt.service;

import com.leavemgmt.model.LeaveRequest;
import com.leavemgmt.repository.LeaveRequestRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

// Business logic for leave requests
@Service
public class LeaveRequestService {
    
    @Autowired
    private LeaveRequestRepository leaveRequestRepository;
    
    public LeaveRequest createLeaveRequest(LeaveRequest leaveRequest) {
        // basic date validation
        if (leaveRequest.getFromDate().isAfter(leaveRequest.getToDate())) {
            throw new IllegalArgumentException("From Date cannot be after To Date");
        }
        
        leaveRequest.setStatus("Pending");
        leaveRequest.setAppliedDateTime(LocalDateTime.now());
        
        return leaveRequestRepository.save(leaveRequest);
    }
    
    // get all leaves, sorted by recent first
    public List<LeaveRequest> getAllLeaveRequests() {
        return leaveRequestRepository.findAllByOrderByAppliedDateTimeDesc();
    }
    
    public Optional<LeaveRequest> getLeaveRequestById(@NonNull Long leaveId) {
        return leaveRequestRepository.findById(leaveId);
    }
    
    public List<LeaveRequest> getLeaveRequestsByStatus(String status) {
        return leaveRequestRepository.findByStatus(status);
    }
    
    public List<LeaveRequest> getLeaveRequestsByEmployeeId(String employeeId) {
        return leaveRequestRepository.findByEmployeeId(employeeId);
    }
    
    public LeaveRequest updateLeaveRequest(@NonNull Long leaveId, LeaveRequest updatedRequest) {
        Optional<LeaveRequest> existingRequest = leaveRequestRepository.findById(leaveId);
        
        if (existingRequest.isEmpty()) {
            throw new IllegalArgumentException("Leave request not found with ID: " + leaveId);
        }
        
        LeaveRequest leave = existingRequest.get();
        
        // can only update pending requests
        if (!"Pending".equals(leave.getStatus())) {
            throw new IllegalArgumentException("Cannot update leave request with status: " + leave.getStatus());
        }
        
        if (updatedRequest.getFromDate().isAfter(updatedRequest.getToDate())) {
            throw new IllegalArgumentException("From Date cannot be after To Date");
        }
        
        // update all the fields
        leave.setEmployeeId(updatedRequest.getEmployeeId());
        leave.setEmployeeName(updatedRequest.getEmployeeName());
        leave.setLeaveType(updatedRequest.getLeaveType());
        leave.setFromDate(updatedRequest.getFromDate());
        leave.setToDate(updatedRequest.getToDate());
        leave.setReason(updatedRequest.getReason());
        
        return leaveRequestRepository.save(leave);
    }
    
    // approve/reject leaves
    public LeaveRequest updateLeaveStatus(@NonNull Long leaveId, String status) {
        Optional<LeaveRequest> existingRequest = leaveRequestRepository.findById(leaveId);
        
        if (existingRequest.isEmpty()) {
            throw new IllegalArgumentException("Leave request not found with ID: " + leaveId);
        }
        
        if (!"Approved".equals(status) && !"Rejected".equals(status)) {
            throw new IllegalArgumentException("Status must be either 'Approved' or 'Rejected'");
        }
        
        LeaveRequest leave = existingRequest.get();
        leave.setStatus(status);
        
        return leaveRequestRepository.save(leave);
    }
    
    public void deleteLeaveRequest(@NonNull Long leaveId) {
        if (!leaveRequestRepository.existsById(leaveId)) {
            throw new IllegalArgumentException("Leave request not found with ID: " + leaveId);
        }
        leaveRequestRepository.deleteById(leaveId);
    }
}
