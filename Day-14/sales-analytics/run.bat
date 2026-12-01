@echo off
setlocal
cd /d "%~dp0"

set MODE=%1
if "%MODE%"=="" set MODE=--app

echo ================================================================================
echo   Compiling and Running Day 14: Sales Analytics (Streams ^& Parallel Benchmark)
echo   Target: %MODE%
echo ================================================================================

if not exist out mkdir out
javac -d out src\com\technova\salesanalytics\model\*.java src\com\technova\salesanalytics\util\*.java src\com\technova\salesanalytics\service\*.java src\com\technova\salesanalytics\app\*.java
if %ERRORLEVEL% neq 0 (
    echo [ERROR] Direct javac compilation failed!
    exit /b %ERRORLEVEL%
)

if "%MODE%"=="--test" (
    echo Running Maven Unit Tests...
    call mvn test
) else (
    java -cp out com.technova.salesanalytics.app.SalesAnalyticsApplication
)

echo.
echo ================================================================================
echo                     EXECUTION COMPLETED
echo ================================================================================
endlocal
