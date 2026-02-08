@echo off
REM WebX CLI Starter Script
REM Startet die WebX Command Line Interface im CLI-only Modus

echo ======================================
echo   Starting WebX CLI (German UI)
echo ======================================
echo.

REM Navigate to webX directory
cd /d "%~dp0webX"

REM Check if JAR exists
if not exist "target\webX-0.0.1-SNAPSHOT.jar" (
    echo JAR file not found. Building project...
    echo.
    call mvnw.cmd clean package -DskipTests -q
    echo.
    if not exist "target\webX-0.0.1-SNAPSHOT.jar" (
        echo Build failed. Please check the build output.
        pause
        exit /b 1
    )
    echo Build successful!
    echo.
)

echo Starting WebX CLI...
echo.
echo Main Menu Options:
echo   1 - Benutzerverwaltung (User Management)
echo   2 - Programme ^& Tenants (Program ^& Tenant Management)
echo   3 - Notenverwaltung (Grade Management)
echo   4 - Authentifizierung (Authentication)
echo   5 - Service-Status (Service Status)
echo   0 - Beenden (Exit)
echo.
echo ======================================
echo.

REM Start CLI
java -jar target\webX-0.0.1-SNAPSHOT.jar --webx.cli=true

pause
