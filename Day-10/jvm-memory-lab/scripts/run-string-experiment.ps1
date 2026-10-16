# ==============================================================================
# Script: run-string-experiment.ps1
# Purpose: Execute String += vs StringBuilder benchmark with warmup and verification.
# ==============================================================================

param(
    [int]$Iterations = 20000,
    [int]$Trials = 5
)

$ScriptDir = Split-Path -Parent $MyInvocation.MyCommand.Path
$Day10Dir = Split-Path -Parent $ScriptDir
$OutDir = Join-Path $Day10Dir "out"

Write-Host "================================================================================" -ForegroundColor Cyan
Write-Host " Running String Concatenation vs StringBuilder Benchmark" -ForegroundColor Cyan
Write-Host " Iterations: $Iterations | Trials: $Trials" -ForegroundColor Cyan
Write-Host " Working Directory: $Day10Dir"
Write-Host "================================================================================"

# Step 1: Ensure compiled classes exist
Write-Host "`n[1/2] Compiling Java source files..." -ForegroundColor Yellow
if (-not (Test-Path $OutDir)) {
    New-Item -ItemType Directory -Force -Path $OutDir | Out-Null
}

$Sources = Get-ChildItem -Path (Join-Path $Day10Dir "src") -Filter "*.java" -Recurse | Select-Object -ExpandProperty FullName
& javac -d $OutDir $Sources

if ($LASTEXITCODE -ne 0) {
    Write-Host "[-] Compilation failed! Aborting." -ForegroundColor Red
    exit 1
}
Write-Host "[+] Compilation successful." -ForegroundColor Green

# Step 2: Execute benchmark
Write-Host "`n[2/2] Launching benchmark JVM..." -ForegroundColor Yellow
Write-Host "Command: java -cp `"$OutDir`" com.technova.memorylab.experiment.StringPerformanceExperiment $Iterations $Trials"
Write-Host "--------------------------------------------------------------------------------"

& java -cp $OutDir com.technova.memorylab.experiment.StringPerformanceExperiment $Iterations $Trials
$code = $LASTEXITCODE

Write-Host "--------------------------------------------------------------------------------"
if ($code -eq 0) {
    Write-Host "[+] String performance benchmark completed successfully (Exit code: 0)." -ForegroundColor Green
} else {
    Write-Host "[-] String performance benchmark exited with status: $code" -ForegroundColor Red
}
Write-Host "================================================================================" -ForegroundColor Cyan
