@echo off
REM ==============================================================================
REM Day 10: JVM Memory Lab - Windows Batch Launcher
REM ==============================================================================

setlocal enabledelayedexpansion

set "DAY10_DIR=%~dp0"
set "OUT_DIR=%DAY10_DIR%out"
set "LOG_DIR=%DAY10_DIR%results\gc-log"

echo ================================================================================
echo  Day 10: JVM Memory Lab [Stack, Heap, GC, Strings ^& Integer Cache]
echo ================================================================================

if not exist "%OUT_DIR%" mkdir "%OUT_DIR%"
if not exist "%LOG_DIR%" mkdir "%LOG_DIR%"

echo [1/2] Compiling Java classes...
javac -d "%OUT_DIR%" "%DAY10_DIR%src\com\technova\memorylab\experiment\*.java" "%DAY10_DIR%src\com\technova\memorylab\app\*.java"
if %ERRORLEVEL% neq 0 (
    echo [-] Compilation failed!
    exit /b %ERRORLEVEL%
)
echo [+] Compilation successful.

if "%~1"=="" (
    echo.
    echo Running Safe Demonstration Suite [No deliberate crashes]...
    java -cp "%OUT_DIR%" com.technova.memorylab.app.MemoryLabApplication
    goto :end
)

if "%~1"=="all" (
    echo.
    echo Running Full Test Suite via PowerShell...
    powershell -ExecutionPolicy Bypass -File "%DAY10_DIR%scripts\run-all-experiments.ps1"
    goto :end
)

if "%~1"=="stack" (
    powershell -ExecutionPolicy Bypass -File "%DAY10_DIR%scripts\run-stack-experiments.ps1"
    goto :end
)

if "%~1"=="heap" (
    powershell -ExecutionPolicy Bypass -File "%DAY10_DIR%scripts\run-heap-experiment.ps1"
    goto :end
)

if "%~1"=="strings" (
    powershell -ExecutionPolicy Bypass -File "%DAY10_DIR%scripts\run-string-experiment.ps1" -Iterations 20000 -Trials 5
    goto :end
)

if "%~1"=="gc" (
    powershell -ExecutionPolicy Bypass -File "%DAY10_DIR%scripts\run-gc-experiment.ps1"
    goto :end
)

if "%~1"=="integer-cache" (
    java -cp "%OUT_DIR%" com.technova.memorylab.experiment.IntegerCacheExperiment
    goto :end
)

echo.
echo Unknown option: %1
echo Usage: run.bat [all | stack | heap | strings | gc | integer-cache]
exit /b 1

:end
echo.
echo ================================================================================
echo  Execution finished.
echo ================================================================================
endlocal
