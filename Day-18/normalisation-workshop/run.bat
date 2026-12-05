@echo off
setlocal
cd /d "%~dp0"

set MODE=%1
if "%MODE%"=="" set MODE=--app

echo ================================================================================
echo   Day 18: Normalisation Workshop (3NF SQL ^& H2 Verification)
echo   Target: %MODE%
echo ================================================================================

if "%MODE%"=="--test" (
    echo Running Maven Unit Tests...
    call mvn test
) else (
    call mvn -q compile exec:java
)

echo.
echo ================================================================================
echo                     EXECUTION COMPLETED
echo ================================================================================
endlocal
