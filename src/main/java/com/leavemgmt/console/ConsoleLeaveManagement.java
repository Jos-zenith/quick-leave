package com.leavemgmt.console;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.*;
import java.util.stream.Collectors;

// Console version of the leave management system
// Just a simple demo using ArrayLists and HashMaps
public class ConsoleLeaveManagement {
    
    // storing data in memory
    private static ArrayList<Leave> leaveList = new ArrayList<>();
    private static HashMap<Long, Leave> leaveMap = new HashMap<>();
    private static long leaveIdCounter = 1;
    private static Scanner scanner = new Scanner(System.in);
    
    public static void main(String[] args) {
        System.out.println("========================================");
        System.out.println("  LEAVE MANAGEMENT SYSTEM - CONSOLE");
        System.out.println("========================================\n");
        
        boolean running = true;
        
        while (running) {
            displayMenu();
            int choice = getIntInput("Enter your choice: ");
            
            switch (choice) {
                case 1:
                    applyForLeave();
                    break;
                case 2:
                    viewAllLeaves();
                    break;
                case 3:
                    viewLeaveById();
                    break;
                case 4:
                    updateLeaveRequest();
                    break;
                case 5:
                    deleteLeaveRequest();
                    break;
                case 6:
                    filterByStatus();
                    break;
                case 7:
                    approveOrRejectLeave();
                    break;
                case 8:
                    running = false;
                    System.out.println("\nThank you for using Leave Management System!");
                    break;
                default:
                    System.out.println("\n❌ Invalid choice! Please try again.\n");
            }
        }
        
        scanner.close();
    }
    
    // Display menu
    private static void displayMenu() {
        System.out.println("========================================");
        System.out.println("              MAIN MENU");
        System.out.println("========================================");
        System.out.println("1. Apply for Leave");
        System.out.println("2. View All Leave Requests");
        System.out.println("3. View Leave Request by ID");
        System.out.println("4. Update Leave Request");
        System.out.println("5. Delete Leave Request");
        System.out.println("6. Filter Leaves by Status");
        System.out.println("7. Approve/Reject Leave");
        System.out.println("8. Exit");
        System.out.println("========================================");
    }
    
    // 1. Apply for Leave
    private static void applyForLeave() {
        System.out.println("\n--- APPLY FOR LEAVE ---\n");
        
        System.out.print("Employee ID: ");
        String empId = scanner.nextLine().trim();
        
        System.out.print("Employee Name: ");
        String empName = scanner.nextLine().trim();
        
        System.out.println("\nLeave Types: 1.Casual  2.Sick  3.Paid");
        int typeChoice = getIntInput("Select Leave Type (1-3): ");
        String leaveType = getLeaveType(typeChoice);
        
        LocalDate fromDate = getDateInput("From Date (dd-MM-yyyy): ");
        LocalDate toDate = getDateInput("To Date (dd-MM-yyyy): ");
        
        // Validate dates
        if (fromDate.isAfter(toDate)) {
            System.out.println("\n❌ Error: From Date cannot be after To Date!\n");
            return;
        }
        
        System.out.print("Reason: ");
        String reason = scanner.nextLine().trim();
        
        // Create leave object
        Leave leave = new Leave(
            leaveIdCounter++,
            empId,
            empName,
            leaveType,
            fromDate,
            toDate,
            reason,
            "Pending",
            LocalDateTime.now()
        );
        
        leaveList.add(leave);
        leaveMap.put(leave.getLeaveId(), leave);
        
        System.out.println("\n✅ Leave request submitted successfully!");
        System.out.println("Leave ID: " + leave.getLeaveId());
        System.out.println();
    }
    
    // 2. View All Leaves
    private static void viewAllLeaves() {
        System.out.println("\n--- ALL LEAVE REQUESTS ---\n");
        
        if (leaveList.isEmpty()) {
            System.out.println("No leave requests found.\n");
            return;
        }
        
        displayLeaveTable(leaveList);
    }
    
    // 3. View Leave by ID
    private static void viewLeaveById() {
        System.out.println("\n--- VIEW LEAVE BY ID ---\n");
        
        long leaveId = getIntInput("Enter Leave ID: ");
        
        if (leaveMap.containsKey(leaveId)) {
            Leave leave = leaveMap.get(leaveId);
            displayLeaveDetails(leave);
        } else {
            System.out.println("\n❌ Leave request not found!\n");
        }
    }
    
    // 4. Update Leave Request
    private static void updateLeaveRequest() {
        System.out.println("\n--- UPDATE LEAVE REQUEST ---\n");
        
        long leaveId = getIntInput("Enter Leave ID to update: ");
        
        if (!leaveMap.containsKey(leaveId)) {
            System.out.println("\n❌ Leave request not found!\n");
            return;
        }
        
        Leave leave = leaveMap.get(leaveId);
        
        if (!"Pending".equals(leave.getStatus())) {
            System.out.println("\n❌ Only pending leave requests can be updated!\n");
            return;
        }
        
        System.out.print("New Employee ID [" + leave.getEmployeeId() + "]: ");
        String empId = scanner.nextLine().trim();
        if (!empId.isEmpty()) leave.setEmployeeId(empId);
        
        System.out.print("New Employee Name [" + leave.getEmployeeName() + "]: ");
        String empName = scanner.nextLine().trim();
        if (!empName.isEmpty()) leave.setEmployeeName(empName);
        
        System.out.println("\nLeave Types: 1.Casual  2.Sick  3.Paid");
        int typeChoice = getIntInput("New Leave Type (1-3) or 0 to skip: ");
        if (typeChoice != 0) {
            leave.setLeaveType(getLeaveType(typeChoice));
        }
        
        System.out.print("Update dates? (yes/no): ");
        String updateDates = scanner.nextLine().trim();
        if ("yes".equalsIgnoreCase(updateDates)) {
            LocalDate fromDate = getDateInput("New From Date (dd-MM-yyyy): ");
            LocalDate toDate = getDateInput("New To Date (dd-MM-yyyy): ");
            
            if (fromDate.isAfter(toDate)) {
                System.out.println("\n❌ Error: From Date cannot be after To Date!\n");
                return;
            }
            
            leave.setFromDate(fromDate);
            leave.setToDate(toDate);
        }
        
        System.out.print("New Reason [" + leave.getReason() + "]: ");
        String reason = scanner.nextLine().trim();
        if (!reason.isEmpty()) leave.setReason(reason);
        
        System.out.println("\n✅ Leave request updated successfully!\n");
    }
    
    // 5. Delete Leave Request
    private static void deleteLeaveRequest() {
        System.out.println("\n--- DELETE LEAVE REQUEST ---\n");
        
        long leaveId = getIntInput("Enter Leave ID to delete: ");
        
        if (!leaveMap.containsKey(leaveId)) {
            System.out.println("\n❌ Leave request not found!\n");
            return;
        }
        
        System.out.print("Are you sure you want to delete? (yes/no): ");
        String confirm = scanner.nextLine().trim();
        
        if ("yes".equalsIgnoreCase(confirm)) {
            Leave leave = leaveMap.remove(leaveId);
            leaveList.remove(leave);
            System.out.println("\n✅ Leave request deleted successfully!\n");
        } else {
            System.out.println("\n❌ Deletion cancelled.\n");
        }
    }
    
    // 6. Filter by Status
    private static void filterByStatus() {
        System.out.println("\n--- FILTER BY STATUS ---\n");
        System.out.println("Status: 1.Pending  2.Approved  3.Rejected");
        int statusChoice = getIntInput("Select Status (1-3): ");
        
        String status = getStatus(statusChoice);
        
        List<Leave> filteredLeaves = leaveList.stream()
            .filter(leave -> status.equals(leave.getStatus()))
            .collect(Collectors.toList());
        
        if (filteredLeaves.isEmpty()) {
            System.out.println("\nNo " + status + " leave requests found.\n");
        } else {
            System.out.println("\n--- " + status.toUpperCase() + " LEAVE REQUESTS ---\n");
            displayLeaveTable(filteredLeaves);
        }
    }
    
    // 7. Approve/Reject Leave
    private static void approveOrRejectLeave() {
        System.out.println("\n--- APPROVE/REJECT LEAVE ---\n");
        
        long leaveId = getIntInput("Enter Leave ID: ");
        
        if (!leaveMap.containsKey(leaveId)) {
            System.out.println("\n❌ Leave request not found!\n");
            return;
        }
        
        Leave leave = leaveMap.get(leaveId);
        
        System.out.println("\nAction: 1.Approve  2.Reject");
        int action = getIntInput("Select Action (1-2): ");
        
        if (action == 1) {
            leave.setStatus("Approved");
            System.out.println("\n✅ Leave request approved successfully!\n");
        } else if (action == 2) {
            leave.setStatus("Rejected");
            System.out.println("\n✅ Leave request rejected successfully!\n");
        } else {
            System.out.println("\n❌ Invalid action!\n");
        }
    }
    
    // Helper Methods
    
    private static void displayLeaveTable(List<Leave> leaves) {
        System.out.println(String.format("%-8s %-12s %-18s %-10s %-12s %-12s %-15s %-20s",
            "ID", "Emp ID", "Name", "Type", "From", "To", "Status", "Applied On"));
        System.out.println("=".repeat(120));
        
        for (Leave leave : leaves) {
            System.out.println(String.format("%-8d %-12s %-18s %-10s %-12s %-12s %-15s %-20s",
                leave.getLeaveId(),
                leave.getEmployeeId(),
                truncate(leave.getEmployeeName(), 18),
                leave.getLeaveType(),
                leave.getFromDate(),
                leave.getToDate(),
                leave.getStatus(),
                formatDateTime(leave.getAppliedDateTime())
            ));
        }
        System.out.println();
    }
    
    private static void displayLeaveDetails(Leave leave) {
        System.out.println("\n--- LEAVE DETAILS ---");
        System.out.println("Leave ID        : " + leave.getLeaveId());
        System.out.println("Employee ID     : " + leave.getEmployeeId());
        System.out.println("Employee Name   : " + leave.getEmployeeName());
        System.out.println("Leave Type      : " + leave.getLeaveType());
        System.out.println("From Date       : " + leave.getFromDate());
        System.out.println("To Date         : " + leave.getToDate());
        System.out.println("Reason          : " + leave.getReason());
        System.out.println("Status          : " + leave.getStatus());
        System.out.println("Applied On      : " + formatDateTime(leave.getAppliedDateTime()));
        System.out.println();
    }
    
    private static int getIntInput(String prompt) {
        while (true) {
            try {
                System.out.print(prompt);
                return Integer.parseInt(scanner.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("❌ Invalid input! Please enter a number.");
            }
        }
    }
    
    private static LocalDate getDateInput(String prompt) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd-MM-yyyy");
        while (true) {
            try {
                System.out.print(prompt);
                String dateStr = scanner.nextLine().trim();
                return LocalDate.parse(dateStr, formatter);
            } catch (DateTimeParseException e) {
                System.out.println("❌ Invalid date format! Use dd-MM-yyyy (e.g., 15-03-2026)");
            }
        }
    }
    
    private static String getLeaveType(int choice) {
        switch (choice) {
            case 1: return "Casual";
            case 2: return "Sick";
            case 3: return "Paid";
            default: return "Casual";
        }
    }
    
    private static String getStatus(int choice) {
        switch (choice) {
            case 1: return "Pending";
            case 2: return "Approved";
            case 3: return "Rejected";
            default: return "Pending";
        }
    }
    
    private static String formatDateTime(LocalDateTime dateTime) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm");
        return dateTime.format(formatter);
    }
    
    private static String truncate(String str, int length) {
        return str.length() > length ? str.substring(0, length - 3) + "..." : str;
    }
}

/**
 * Leave class representing a leave request
 * Demonstrates OOP concepts: Encapsulation, Getters/Setters
 */
class Leave {
    private long leaveId;
    private String employeeId;
    private String employeeName;
    private String leaveType;
    private LocalDate fromDate;
    private LocalDate toDate;
    private String reason;
    private String status;
    private LocalDateTime appliedDateTime;
    
    public Leave(long leaveId, String employeeId, String employeeName, String leaveType,
                 LocalDate fromDate, LocalDate toDate, String reason, String status,
                 LocalDateTime appliedDateTime) {
        this.leaveId = leaveId;
        this.employeeId = employeeId;
        this.employeeName = employeeName;
        this.leaveType = leaveType;
        this.fromDate = fromDate;
        this.toDate = toDate;
        this.reason = reason;
        this.status = status;
        this.appliedDateTime = appliedDateTime;
    }
    
    // Getters
    public long getLeaveId() { return leaveId; }
    public String getEmployeeId() { return employeeId; }
    public String getEmployeeName() { return employeeName; }
    public String getLeaveType() { return leaveType; }
    public LocalDate getFromDate() { return fromDate; }
    public LocalDate getToDate() { return toDate; }
    public String getReason() { return reason; }
    public String getStatus() { return status; }
    public LocalDateTime getAppliedDateTime() { return appliedDateTime; }
    
    // Setters
    public void setEmployeeId(String employeeId) { this.employeeId = employeeId; }
    public void setEmployeeName(String employeeName) { this.employeeName = employeeName; }
    public void setLeaveType(String leaveType) { this.leaveType = leaveType; }
    public void setFromDate(LocalDate fromDate) { this.fromDate = fromDate; }
    public void setToDate(LocalDate toDate) { this.toDate = toDate; }
    public void setReason(String reason) { this.reason = reason; }
    public void setStatus(String status) { this.status = status; }
}
