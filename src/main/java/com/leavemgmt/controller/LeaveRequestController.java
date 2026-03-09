package com.leavemgmt.controller;

import com.leavemgmt.model.LeaveRequest;
import com.leavemgmt.service.LeaveRequestService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.lang.NonNull;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

// Main REST endpoints for leave management
@RestController
@RequestMapping("/api/leaves")
@CrossOrigin(origins = "*")  // for now allowing all origins
public class LeaveRequestController {
    
    @Autowired
    private LeaveRequestService leaveRequestService;
    
    // create new leave request
    @PostMapping
    public ResponseEntity<?> createLeaveRequest(@Valid @RequestBody LeaveRequest leaveRequest) {
        try {
            LeaveRequest savedLeave = leaveRequestService.createLeaveRequest(leaveRequest);
            return ResponseEntity.status(HttpStatus.CREATED).body(savedLeave);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(createErrorResponse(e.getMessage()));
        } catch (Exception e) {
            // TODO: add proper logging here
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(createErrorResponse("Failed to create leave request"));
        }
    }
    
    @GetMapping
    public ResponseEntity<List<LeaveRequest>> getAllLeaveRequests() {
        List<LeaveRequest> leaves = leaveRequestService.getAllLeaveRequests();
        return ResponseEntity.ok(leaves);
    }
    
    // get single leave by id
    @GetMapping("/{id}")
    public ResponseEntity<?> getLeaveRequestById(@PathVariable @NonNull Long id) {
        Optional<LeaveRequest> leave = leaveRequestService.getLeaveRequestById(id);
        if (leave.isPresent()) {
            return ResponseEntity.ok(leave.get());
        } else {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(createErrorResponse("Leave request not found with ID: " + id));
        }
    }
    
    // filter by status - useful for dashboard
    @GetMapping("/status/{status}")
    public ResponseEntity<List<LeaveRequest>> getLeaveRequestsByStatus(@PathVariable String status) {
        List<LeaveRequest> leaves = leaveRequestService.getLeaveRequestsByStatus(status);
        return ResponseEntity.ok(leaves);
    }
    
    @GetMapping("/employee/{employeeId}")
    public ResponseEntity<List<LeaveRequest>> getLeaveRequestsByEmployeeId(@PathVariable String employeeId) {
        List<LeaveRequest> leaves = leaveRequestService.getLeaveRequestsByEmployeeId(employeeId);
        return ResponseEntity.ok(leaves);
    }
    
    @PutMapping("/{id}")
    public ResponseEntity<?> updateLeaveRequest(@PathVariable @NonNull Long id, 
                                                @Valid @RequestBody LeaveRequest leaveRequest) {
        try {
            LeaveRequest updatedLeave = leaveRequestService.updateLeaveRequest(id, leaveRequest);
            return ResponseEntity.ok(updatedLeave);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(createErrorResponse(e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(createErrorResponse("Failed to update leave request"));
        }
    }
    
    /**
     * Approve or Reject a leave request
     * PATCH /api/leaves/{id}/status
     */
    @PatchMapping("/{id}/status")
    public ResponseEntity<?> updateLeaveStatus(@PathVariable @NonNull Long id, 
                                               @RequestBody Map<String, String> statusUpdate) {
        try {
            String status = statusUpdate.get("status");
            if (status == null || status.trim().isEmpty()) {
                return ResponseEntity.badRequest().body(createErrorResponse("Status is required"));
            }
            LeaveRequest updatedLeave = leaveRequestService.updateLeaveStatus(id, status);
            return ResponseEntity.ok(updatedLeave);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(createErrorResponse(e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(createErrorResponse("Failed to update leave status"));
        }
    }
    
    // delete leave request
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteLeaveRequest(@PathVariable @NonNull Long id) {
        try {
            leaveRequestService.deleteLeaveRequest(id);
            Map<String, String> response = new HashMap<>();
            response.put("message", "Leave request deleted successfully");
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(createErrorResponse(e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(createErrorResponse("Failed to delete leave request"));
        }
    }
    
    // utility to create error responses
    private Map<String, String> createErrorResponse(String message) {
        Map<String, String> error = new HashMap<>();
        error.put("error", message);
        return error;
    }
}
