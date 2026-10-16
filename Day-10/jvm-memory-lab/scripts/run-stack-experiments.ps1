# ==============================================================================
# Script: run-stack-experiments.ps1
# Purpose: Execute JVM stack overflow experiments across varying -Xss stack sizes.
# Note: Each run MUST execute in a separate JVM process.
# ==============================================================================

$ScriptDir = Split-Path -Parent $MyInvocation.MyCommand.Path
$Day10Dir = Split-Path -Parent $ScriptDir
$OutDir = Join-Path $Day10Dir "out"

Write-Host "================================================================================" -ForegroundColor Cyan
Write-Host " Running Stack Overflow Experiments across different -Xss configurations" -ForegroundColor Cyan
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

# Step 2: Run separate JVM processes for each stack size
$StackSizes = @("256k", "512k", "1m", "2m")

Write-Host "`n[2/2] Launching independent JVMs for each -Xss configuration..." -ForegroundColor Yellow

foreach ($xss in $StackSizes) {
    Write-Host "--------------------------------------------------------------------------------"
    Write-Host ">>> Running with JVM flag: -Xss$xss" -ForegroundColor Cyan
    Write-Host "    Command: java -Xss$xss -cp `"$OutDir`" com.technova.memorylab.experiment.StackOverflowExperiment"

    & java "-Xss$xss" -cp $OutDir com.technova.memorylab.experiment.StackOverflowExperiment
    $code = $LASTEXITCODE

    if ($code -eq 0) {
        Write-Host "[+] -Xss$xss experiment completed normally (Exit code: 0)." -ForegroundColor Green
    } else {
        Write-Host "[-] -Xss$xss experiment exited with code: $code" -ForegroundColor Red
    }
}

Write-Host "================================================================================" -ForegroundColor Cyan
Write-Host " Stack experiments completed." -ForegroundColor Cyan
Write-Host "================================================================================"
