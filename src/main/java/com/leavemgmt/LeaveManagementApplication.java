package com.leavemgmt;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class LeaveManagementApplication {
    
    public static void main(String[] args) {
        SpringApplication.run(LeaveManagementApplication.class, args);
        
        System.out.println("\n===========================================");
        System.out.println("Leave Management System Started Successfully");
        System.out.println("Access the application at: http://localhost:8080");
        System.out.println("===========================================\n");
    }
}
