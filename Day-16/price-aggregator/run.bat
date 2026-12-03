@echo off
setlocal
cd /d "%~dp0"

set MODE=%1
if "%MODE%"=="" set MODE=--app

echo ================================================================================
echo   Compiling and Running Day 16: Price Aggregator (ExecutorService ^& CompletableFuture)
echo   Target: %MODE%
echo ================================================================================

if not exist out mkdir out
javac -d out src\com\technova\priceaggregator\exception\*.java src\com\technova\priceaggregator\model\*.java src\com\technova\priceaggregator\service\*.java src\com\technova\priceaggregator\app\*.java
if %ERRORLEVEL% neq 0 (
    echo [ERROR] Direct javac compilation failed!
    exit /b %ERRORLEVEL%
)

if "%MODE%"=="--test" (
    echo Running Maven Unit Tests...
    call mvn test
) else (
    java -cp out com.technova.priceaggregator.app.PriceAggregatorApplication
)

echo.
echo ================================================================================
echo                     EXECUTION COMPLETED
echo ================================================================================
endlocal
