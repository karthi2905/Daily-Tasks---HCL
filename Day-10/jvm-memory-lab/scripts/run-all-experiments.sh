#!/usr/bin/env bash
# ==============================================================================
# Script: run-all-experiments.sh
# Purpose: Master script to orchestrate all Day 10 JVM memory experiments.
# ==============================================================================

set -u

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"

echo "################################################################################"
echo " Day 10: JVM Memory Lab — Full Automated Experiment Suite"
echo "################################################################################"

# 1. Integer Cache Experiment
echo -e "\n=== [EXPERIMENT 1/4] Integer Cache Analysis ==="
"${SCRIPT_DIR}/../out" >/dev/null 2>&1 || true
java -cp "${SCRIPT_DIR}/../out" com.technova.memorylab.experiment.IntegerCacheExperiment

# 2. String Performance Experiment
echo -e "\n=== [EXPERIMENT 2/4] String += vs StringBuilder Benchmark ==="
bash "${SCRIPT_DIR}/run-string-experiment.sh" 20000 5

# 3. Stack Overflow Experiments
echo -e "\n=== [EXPERIMENT 3/4] Stack Overflow Sizing (-Xss) ==="
bash "${SCRIPT_DIR}/run-stack-experiments.sh"

# 4. Heap Exhaustion Experiment
echo -e "\n=== [EXPERIMENT 4/4] Heap Exhaustion (-Xms16m -Xmx64m) ==="
bash "${SCRIPT_DIR}/run-heap-experiment.sh"

# 5. GC Logging Experiment
echo -e "\n=== [EXPERIMENT 5/5] Unified GC Logging Workload ==="
bash "${SCRIPT_DIR}/run-gc-experiment.sh" 400 512 5

echo "################################################################################"
echo " All Day 10 experiments completed successfully."
echo "################################################################################"
