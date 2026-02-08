@echo off
REM ============================================================================
REM Start Script for all WebX Microservices (Windows)
REM ============================================================================
REM This script starts all services of the WebX application in parallel.
REM Each service is started in a separate window.
REM
REM Services and their ports:
REM - webX:                    Port 8080 (Web App / CLI)
REM - api-gateway:             Port 8081 (Spring Cloud Gateway)
REM - error-handling-service:  Port 8091
REM - google-auth-service:     Port 8082
REM - user-management-service: Port 8083
REM - grade-calculation:       Port 8084
REM - tenant-service:          Port 8085
REM - grade-capture-service:   Port 8086
REM ============================================================================

echo ======================================
echo   Starting all WebX Microservices
echo ======================================
echo.

REM Create log directory if it doesn't exist
if not exist logs mkdir logs

REM Save current directory
set ROOT_DIR=%CD%

echo Starting services in directory: %ROOT_DIR%
echo.

REM 1. WebX (Web App / CLI) - Port 8080
echo [webX] Starting service...
start "webX - Port 8080" cmd /k "cd /d %ROOT_DIR%\webX && mvnw.cmd spring-boot:run -DskipTests"

REM Short pause between starts
timeout /t 2 /nobreak > nul

REM 2. API Gateway - Port 8081
echo [api-gateway] Starting service...
start "API Gateway - Port 8081" cmd /k "cd /d %ROOT_DIR%\api-gateway && mvnw.cmd spring-boot:run -DskipTests"

REM Short pause between starts
timeout /t 2 /nobreak > nul

REM 3. Error Handling Service - Port 8091
echo [error-handling-service] Starting service...
start "Error Handling Service - Port 8091" cmd /k "cd /d %ROOT_DIR%\error-handling-service && mvnw.cmd spring-boot:run -DskipTests"

REM Short pause between starts
timeout /t 2 /nobreak > nul

REM 4. Google Auth Service - Port 8082
echo [google-auth-service] Starting service...
start "Google Auth Service - Port 8082" cmd /k "cd /d %ROOT_DIR%\google-auth-service && mvnw.cmd spring-boot:run -DskipTests"

REM Short pause between starts
timeout /t 2 /nobreak > nul

REM 5. User Management Service - Port 8083
echo [user-management-service] Starting service...
start "User Management Service - Port 8083" cmd /k "cd /d %ROOT_DIR%\user-service\user-management-service && mvnw.cmd spring-boot:run -DskipTests"

REM Short pause between starts
timeout /t 2 /nobreak > nul

REM 6. Grade Calculation Service - Port 8084
echo [grade-calculation] Starting service...
start "Grade Calculation Service - Port 8084" cmd /k "cd /d %ROOT_DIR%\grade-calculation && mvnw.cmd spring-boot:run -DskipTests"

REM Short pause between starts
timeout /t 2 /nobreak > nul

REM 7. Tenant Service - Port 8085
echo [tenant-service] Starting service...
start "Tenant Service - Port 8085" cmd /k "cd /d %ROOT_DIR%\tenant-service && mvnw.cmd spring-boot:run -DskipTests"

REM Short pause between starts
timeout /t 2 /nobreak > nul

REM 7. Grade Capture Service - Port 8086
echo [grade-capture-service] Starting service...
start "Grade Capture Service - Port 8086" cmd /k "cd /d %ROOT_DIR%\grade-capture-service && mvnw.cmd spring-boot:run -DskipTests"

echo.
echo ======================================
echo   All services have been started!
echo ======================================
echo.
echo Each service is running in its own window.
echo Close the windows to stop the services.
echo.
echo Service URLs:
echo   - webX:                    http://localhost:8080
echo   - api-gateway:             http://localhost:8081
echo   - error-handling-service:  http://localhost:8091
echo   - google-auth-service:     http://localhost:8082
echo   - user-management-service: http://localhost:8083
echo   - grade-calculation:       http://localhost:8084
echo   - tenant-service:          http://localhost:8085
echo   - grade-capture-service:   http://localhost:8086
echo.
pause