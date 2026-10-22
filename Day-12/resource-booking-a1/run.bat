@echo off
setlocal
cd /d "%~dp0"

set MODE=%1
if "%MODE%"=="" set MODE=--app

echo ================================================================================
echo   Compiling and Running Day 12: A1 Core Java Practical (BookMg System)
echo   Target: %MODE%
echo ================================================================================

if not exist out mkdir out
javac -d out src\com\technova\booking\model\*.java src\com\technova\booking\exception\*.java src\com\technova\booking\repository\*.java src\com\technova\booking\service\*.java src\com\technova\booking\app\*.java
if %ERRORLEVEL% neq 0 (
    echo [ERROR] Direct javac compilation failed!
    exit /b %ERRORLEVEL%
)

if "%MODE%"=="--test" (
    echo Running Maven Unit Tests...
    call mvn test
) else (
    java -cp out com.technova.booking.app.BookingApplication
)

echo.
echo ================================================================================
echo                     EXECUTION COMPLETED
echo ================================================================================
endlocal
