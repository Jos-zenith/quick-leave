# Leave Management System

## About This Project
This is a full stack leave management application I built using Java Spring Boot and MySQL for the backend, with HTML/CSS/JavaScript on the frontend. The idea was to create something practical that could actually be used in a real office environment.

## What It Does
- Employees can apply for different types of leave (Casual, Sick, Paid)
- View all submitted leave requests 
- Edit pending requests (before they're approved)
- Delete unwanted requests
- Filter leaves by status
- Managers can approve or reject applications
- Everything updates in real-time without refreshing

## Tech Stack

Backend:
- Java 17
- Spring Boot 3.2.0
- Spring Data JPA
- MySQL
- Maven

Frontend:
- HTML5/CSS3
- Vanilla JavaScript (no frameworks!)
- Fetch API for REST calls

## Project Structure
```
leave-management-system/
├── src/
│   ├── main/
│   │   ├── java/com/leavemgmt/
│   │   │   ├── LeaveManagementApplication.java
│   │   │   ├── model/
│   │   │   ├── repository/
│   │   │   ├── service/
│   │   │   ├── controller/
│   │   │   ├── config/
│   │   │   └── console/
│   │       └── ConsoleLeaveManagement.java
│   │   └── resources/
│   │       ├── application.properties
│   │       └── static/
│   │           ├── index.html
│   │           ├── style.css
│   │           └── app.js
├── pom.xml
└── README.md
```

## Prerequisites
You'll need:
1. JDK 17 or newer
2. Maven 3.6+
3. MySQL 8.0+
4. Any IDE you like (I use VS Code but IntelliJ works great too)

## Installation

### Database Setup

First, create the database in MySQL:
```sql
CREATE DATABASE leave_management_db;
```

Then update `src/main/resources/application.properties` with your MySQL credentials:
```properties
spring.datasource.username=root
spring.datasource.password=your_password  
```

### Running the App

Build it:
```bash
mvn clean install
```

Run it:
```bash
mvn spring-boot:run
```

Then just open http://localhost:8080 in your browser!

## API Endpoints

| Method | Endpoint | What it does |
|--------|----------|-------------|
| POST | `/api/leaves` | Create a new leave request |
| GET | `/api/leaves` | Get all leave requests |
| GET | `/api/leaves/{id}` | Get leave request by ID |
| GET | `/api/leaves/status/{status}` | Filter by status |
| GET | `/api/leaves/employee/{empId}` | Get by employee ID |
| PUT | `/api/leaves/{id}` | Update leave request |
| PATCH | `/api/leaves/{id}/status` | Approve/Reject leave |
| DELETE | `/api/leaves/{id}` | Delete leave request |

## 📝 Database Schema

**Table: leave_requests**
| Column | Type | Constraints |
|--------|------|-------------|
| leave_id | BIGINT | PRIMARY KEY, AUTO_INCREMENT |
| employee_id | VARCHAR(255) | NOT NULL |
| employee_name | VARCHAR(255) | NOT NULL |
| leave_type | VARCHAR(50) | NOT NULL |
| from_date | DATE | NOT NULL |
| to_date | DATE | NOT NULL |
| reason | VARCHAR(500) | |
| status | VARCHAR(20) | NOT NULL, DEFAULT 'Pending' |
| applied_date_time | DATETIME | NOT NULL |

## 🎮 Console Application

A console-based version is also included demonstrating Core Java concepts.

### To Run Console Application:
```bash
# Compile
javac src/main/java/com/leavemgmt/console/ConsoleLeaveManagement.java

# Run
java -cp src/main/java com.leavemgmt.console.ConsoleLeaveManagement
```

## 🧪 Testing the Application

### Using the Web Interface:
1. Navigate to http://localhost:8080
2. Fill out the leave application form
3. Submit the request
4. View all requests in the table below
5. Use filters to view by status
6. Edit pending requests
7. Approve/Reject requests
8. Delete requests

### Using API Testing Tools (Postman/cURL):

**Create Leave Request:**
```bash
curl -X POST http://localhost:8080/api/leaves \
  -H "Content-Type: application/json" \
  -d '{
    "employeeId": "EMP001",
    "employeeName": "John Doe",
    "leaveType": "Casual",
    "fromDate": "2026-03-10",
    "toDate": "2026-03-12",
    "reason": "Personal work"
  }'
```

**Get All Leaves:**
```bash
curl http://localhost:8080/api/leaves
```

## UI Features
- Purple gradient theme (looks pretty clean!)
- Color-coded status badges 
- Responsive design works on mobile
- Toast notifications
- Loading spinner for async stuff

## Validation
Basic validations:
- Required fields must be filled
- From date can't be after To date  
- Can only edit pending leaves
- Status must be Pending/Approved/Rejected

