package com.leavemgmt.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;
import java.time.LocalDateTime;

// Leave request entity - maps to DB table
@Entity
@Table(name = "leave_requests")
public class LeaveRequest {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long leaveId;
    
    @NotBlank(message = "Employee ID is required")
    @Column(nullable = false)
    private String employeeId;
    
    @NotBlank(message = "Employee Name is required")
    @Column(nullable = false)
    private String employeeName;
    
    @NotBlank(message = "Leave Type is required")
    @Column(nullable = false)
    private String leaveType; // Casual, Sick, Paid
    
    @NotNull(message = "From Date is required")
    @Column(nullable = false)
    private LocalDate fromDate;
    
    @NotNull(message = "To Date is required")
    @Column(nullable = false)
    private LocalDate toDate;
    
    @Column(length = 500)
    private String reason;
    
    @Column(nullable = false)
    private String status = "Pending"; // Pending, Approved, Rejected
    
    @Column(nullable = false)
    private LocalDateTime appliedDateTime;
    
    // constructors
    public LeaveRequest() {
        this.appliedDateTime = LocalDateTime.now();
        this.status = "Pending";
    }
    
    public LeaveRequest(String employeeId, String employeeName, String leaveType, 
                       LocalDate fromDate, LocalDate toDate, String reason) {
        this.employeeId = employeeId;
        this.employeeName = employeeName;
        this.leaveType = leaveType;
        this.fromDate = fromDate;
        this.toDate = toDate;
        this.reason = reason;
        this.status = "Pending";
        this.appliedDateTime = LocalDateTime.now();
    }
    
    // getters & setters
    public Long getLeaveId() {
        return leaveId;
    }
    
    public void setLeaveId(Long leaveId) {
        this.leaveId = leaveId;
    }
    
    public String getEmployeeId() {
        return employeeId;
    }
    
    public void setEmployeeId(String employeeId) {
        this.employeeId = employeeId;
    }
    
    public String getEmployeeName() {
        return employeeName;
    }
    
    public void setEmployeeName(String employeeName) {
        this.employeeName = employeeName;
    }
    
    public String getLeaveType() {
        return leaveType;
    }
    
    public void setLeaveType(String leaveType) {
        this.leaveType = leaveType;
    }
    
    public LocalDate getFromDate() {
        return fromDate;
    }
    
    public void setFromDate(LocalDate fromDate) {
        this.fromDate = fromDate;
    }
    
    public LocalDate getToDate() {
        return toDate;
    }
    
    public void setToDate(LocalDate toDate) {
        this.toDate = toDate;
    }
    
    public String getReason() {
        return reason;
    }
    
    public void setReason(String reason) {
        this.reason = reason;
    }
    
    public String getStatus() {
        return status;
    }
    
    public void setStatus(String status) {
        this.status = status;
    }
    
    public LocalDateTime getAppliedDateTime() {
        return appliedDateTime;
    }
    
    public void setAppliedDateTime(LocalDateTime appliedDateTime) {
        this.appliedDateTime = appliedDateTime;
    }
    
    @Override
    public String toString() {
        return "LeaveRequest{" +
                "leaveId=" + leaveId +
                ", employeeId='" + employeeId + '\'' +
                ", employeeName='" + employeeName + '\'' +
                ", leaveType='" + leaveType + '\'' +
                ", fromDate=" + fromDate +
                ", toDate=" + toDate +
                ", reason='" + reason + '\'' +
                ", status='" + status + '\'' +
                ", appliedDateTime=" + appliedDateTime +
                '}';
    }
}
