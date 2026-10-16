# ==============================================================================
# Script: run-gc-experiment.ps1
# Purpose: Execute controlled GC workload with unified JVM garbage collection logging.
# ==============================================================================

param(
    [int]$Batches = 400,
    [int]$ChunkKb = 512,
    [int]$RetainPct = 5
)

$ScriptDir = Split-Path -Parent $MyInvocation.MyCommand.Path
$Day10Dir = Split-Path -Parent $ScriptDir
$OutDir = Join-Path $Day10Dir "out"
$LogDir = Join-Path $Day10Dir "results\gc-log"
$LogFile = Join-Path $LogDir "gc.log"

Write-Host "================================================================================" -ForegroundColor Cyan
Write-Host " Running Controlled Garbage Collection Logging Experiment" -ForegroundColor Cyan
Write-Host " Batches: $Batches | Chunk: $ChunkKb KiB | Retention: $RetainPct%" -ForegroundColor Cyan
Write-Host " GC Log File: $LogFile" -ForegroundColor Cyan
Write-Host " Working Directory: $Day10Dir"
Write-Host "================================================================================"

# Step 1: Ensure log directory and build output directory exist
if (-not (Test-Path $LogDir)) {
    New-Item -ItemType Directory -Force -Path $LogDir | Out-Null
}
if (-not (Test-Path $OutDir)) {
    New-Item -ItemType Directory -Force -Path $OutDir | Out-Null
}

# Step 2: Compile source files
Write-Host "`n[1/3] Compiling Java source files..." -ForegroundColor Yellow
$Sources = Get-ChildItem -Path (Join-Path $Day10Dir "src") -Filter "*.java" -Recurse | Select-Object -ExpandProperty FullName
& javac -d $OutDir $Sources

if ($LASTEXITCODE -ne 0) {
    Write-Host "[-] Compilation failed! Aborting." -ForegroundColor Red
    exit 1
}
Write-Host "[+] Compilation successful." -ForegroundColor Green

# Step 3: Launch separate JVM with unified GC logging enabled
$GcLogFlag = "-Xlog:gc*:file=${LogFile}:time,uptime,level,tags"
Write-Host "`n[2/3] Launching JVM with unified logging enabled: $GcLogFlag..." -ForegroundColor Yellow
Write-Host "Command: java -Xms32m -Xmx128m `"$GcLogFlag`" -cp `"$OutDir`" com.technova.memorylab.app.MemoryLabApplication gc $Batches $ChunkKb $RetainPct"
Write-Host "--------------------------------------------------------------------------------"

& java -Xms32m -Xmx128m $GcLogFlag -cp $OutDir com.technova.memorylab.app.MemoryLabApplication gc $Batches $ChunkKb $RetainPct
$code = $LASTEXITCODE

Write-Host "--------------------------------------------------------------------------------"
Write-Host "[3/3] Verifying generated GC log output..." -ForegroundColor Yellow
if (Test-Path $LogFile) {
    $lineCount = (Get-Content $LogFile).Count
    $byteSize = (Get-Item $LogFile).Length
    Write-Host "[+] GC log exists at: $LogFile" -ForegroundColor Green
    Write-Host "    - Total Log Lines : $lineCount"
    Write-Host "    - File Size       : $byteSize bytes"
    Write-Host "`n--- First 15 lines of GC Log ---" -ForegroundColor DarkGray
    Get-Content $LogFile -TotalCount 15 | ForEach-Object { Write-Host $_ -ForegroundColor DarkGray }
    Write-Host "--- End Preview ---`n" -ForegroundColor DarkGray
} else {
    Write-Host "[-] Warning: Expected log file $LogFile was not created!" -ForegroundColor Red
}

if ($code -eq 0) {
    Write-Host "[+] GC logging experiment completed successfully (Exit code: 0)." -ForegroundColor Green
} else {
    Write-Host "[-] GC logging experiment exited with status: $code" -ForegroundColor Red
}
Write-Host "================================================================================" -ForegroundColor Cyan
