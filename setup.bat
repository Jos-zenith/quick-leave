@echo off
echo ================================================
echo Leave Management System - Setup
echo ================================================
echo.

 echo Checking Maven...
where mvn >nul 2>nul
if %ERRORLEVEL% NEQ 0 (
    echo ERROR: Maven not found! Install it from maven.apache.org
    pause
    exit /b 1
)
echo Maven OK
echo.

echo Checking Java...
where java >nul 2>nul
if %ERRORLEVEL% NEQ 0 (
    echo ERROR: Java not found! Need JDK 17+
    pause
    exit /b 1
)
echo Java OK
java -version
echo.

echo Building project...
call mvn clean install
if %ERRORLEVEL% NEQ 0 (
    echo Build failed!
    pause
    exit /b 1
)
echo Build successful!
echo.

echo ================================================
echo Database Setup (Manual):
echo ================================================
echo 1. Make sure MySQL is running
echo 2. Create database: CREATE DATABASE leave_management_db;
echo 3. Update credentials in src/main/resources/application.properties
echo.
echo 1. Open MySQL Command Line or MySQL Workbench
echo 2. Run the following commands:
echo.
echo    CREATE DATABASE IF NOT EXISTS leave_management_db;
echo    USE leave_management_db;
echo.
echo 3. Or execute the database_setup.sql file:
echo    mysql -u root -p ^< database_setup.sql
echo.
echo 4. Update your MySQL password in:
echo    src\main\resources\application.properties
echo    Change: spring.datasource.password=root
echo    To:     spring.datasource.password=YOUR_PASSWORD
echo.
echo ================================================
echo.
pause

REM Run the application
echo [5/5] Starting the application...
echo.
echo ================================================
echo Application is starting...
echo Please wait for the server to start
echo Once started, open: http://localhost:8080
echo Press Ctrl+C to stop the server
echo ================================================
echo.

call mvn spring-boot:run

pause
