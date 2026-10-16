# ==============================================================================
# Script: run-heap-experiment.ps1
# Purpose: Execute JVM heap exhaustion experiment under restricted -Xms16m -Xmx64m.
# Note: Caught OutOfMemoryError is treated as expected experiment success.
# ==============================================================================

$ScriptDir = Split-Path -Parent $MyInvocation.MyCommand.Path
$Day10Dir = Split-Path -Parent $ScriptDir
$OutDir = Join-Path $Day10Dir "out"

Write-Host "================================================================================" -ForegroundColor Cyan
Write-Host " Running Heap Exhaustion Experiment with restricted -Xms16m -Xmx64m" -ForegroundColor Cyan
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

# Step 2: Run separate JVM process with constrained heap
Write-Host "`n[2/2] Launching dedicated JVM with -Xms16m -Xmx64m..." -ForegroundColor Yellow
Write-Host "Command: java -Xms16m -Xmx64m -cp `"$OutDir`" com.technova.memorylab.experiment.HeapExhaustionExperiment"
Write-Host "--------------------------------------------------------------------------------"

& java -Xms16m -Xmx64m -cp $OutDir com.technova.memorylab.experiment.HeapExhaustionExperiment
$code = $LASTEXITCODE

Write-Host "--------------------------------------------------------------------------------"
if ($code -eq 0) {
    Write-Host "[+] Heap exhaustion test completed with caught OutOfMemoryError (Exit code: 0)." -ForegroundColor Green
} else {
    Write-Host "[-] Heap exhaustion test exited with non-zero status: $code" -ForegroundColor Red
}
Write-Host "================================================================================" -ForegroundColor Cyan
