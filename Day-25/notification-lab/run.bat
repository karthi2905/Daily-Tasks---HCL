@echo off
setlocal
cd /d "%~dp0"

set MODE=%1
if "%MODE%"=="" set MODE=--app

echo ================================================================================
echo   Day 25: Notification Lab (Spring DI, @Primary, @Qualifier, Lifecycle ^& Scope)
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
