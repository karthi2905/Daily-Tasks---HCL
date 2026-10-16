# ==============================================================================
# Script: run-all-experiments.ps1
# Purpose: Master PowerShell orchestrator for all Day 10 experiments.
# ==============================================================================

$ScriptDir = Split-Path -Parent $MyInvocation.MyCommand.Path

Write-Host "################################################################################" -ForegroundColor Cyan
Write-Host " Day 10: JVM Memory Lab - Full Automated Experiment Suite" -ForegroundColor Cyan
Write-Host "################################################################################"

# 1. Integer Cache Experiment
Write-Host "`n=== [EXPERIMENT 1/5] Integer Cache Analysis ===" -ForegroundColor Yellow
$Day10Dir = Split-Path -Parent $ScriptDir
$OutDir = Join-Path $Day10Dir "out"
& java -cp $OutDir com.technova.memorylab.experiment.IntegerCacheExperiment

# 2. String Performance Experiment
Write-Host "`n=== [EXPERIMENT 2/5] String += vs StringBuilder Benchmark ===" -ForegroundColor Yellow
& "$ScriptDir\run-string-experiment.ps1" -Iterations 20000 -Trials 5

# 3. Stack Overflow Experiments
Write-Host "`n=== [EXPERIMENT 3/5] Stack Overflow Sizing (-Xss) ===" -ForegroundColor Yellow
& "$ScriptDir\run-stack-experiments.ps1"

# 4. Heap Exhaustion Experiment
Write-Host "`n=== [EXPERIMENT 4/5] Heap Exhaustion (-Xms16m -Xmx64m) ===" -ForegroundColor Yellow
& "$ScriptDir\run-heap-experiment.ps1"

# 5. GC Logging Experiment
Write-Host "`n=== [EXPERIMENT 5/5] Unified GC Logging Workload ===" -ForegroundColor Yellow
& "$ScriptDir\run-gc-experiment.ps1" -Batches 400 -ChunkKb 512 -RetainPct 5

Write-Host "`n################################################################################" -ForegroundColor Cyan
Write-Host " All Day 10 experiments completed successfully." -ForegroundColor Cyan
Write-Host "################################################################################"
