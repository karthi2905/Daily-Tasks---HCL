@echo off
setlocal
cd /d "%~dp0"

set MODE=%1
if "%MODE%"=="" set MODE=--app

echo ================================================================================
echo   Compiling and Running Day 17: Shape ^& Invoice Lab (Java 21)
echo   Target: %MODE%
echo ================================================================================

if not exist out mkdir out
javac --release 21 -d out src\com\technova\shapeinvoice\model\*.java src\com\technova\shapeinvoice\service\*.java src\com\technova\shapeinvoice\app\*.java
if %ERRORLEVEL% neq 0 (
    echo [ERROR] Direct javac compilation failed!
    exit /b %ERRORLEVEL%
)

if "%MODE%"=="--test" (
    echo Running Maven Unit Tests...
    call mvn test
) else (
    java -cp out com.technova.shapeinvoice.app.ShapeInvoiceApplication
)

echo.
echo ================================================================================
echo                     EXECUTION COMPLETED
echo ================================================================================
endlocal
