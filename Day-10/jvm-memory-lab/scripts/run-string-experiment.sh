#!/usr/bin/env bash
# ==============================================================================
# Script: run-string-experiment.sh
# Purpose: Execute String += vs StringBuilder benchmark with warmup and verification.
# ==============================================================================

set -u

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
DAY10_DIR="$(cd "${SCRIPT_DIR}/.." && pwd)"
OUT_DIR="${DAY10_DIR}/out"

ITERATIONS=${1:-20000}
TRIALS=${2:-5}

echo "================================================================================"
echo " Running String Concatenation vs StringBuilder Benchmark"
echo " Iterations: ${ITERATIONS} | Trials: ${TRIALS}"
echo " Working Directory: ${DAY10_DIR}"
echo "================================================================================"

# Step 1: Ensure compiled classes exist
echo "[1/2] Compiling Java source files..."
mkdir -p "${OUT_DIR}"
javac -d "${OUT_DIR}" \
  "${DAY10_DIR}/src/com/technova/memorylab/experiment/"*.java \
  "${DAY10_DIR}/src/com/technova/memorylab/app/"*.java

if [ $? -ne 0 ]; then
    echo "[-] Compilation failed! Aborting."
    exit 1
fi
echo "[+] Compilation successful."

# Step 2: Execute benchmark
echo -e "\n[2/2] Launching benchmark JVM..."
echo "Command: java -cp \"${OUT_DIR}\" com.technova.memorylab.experiment.StringPerformanceExperiment ${ITERATIONS} ${TRIALS}"
echo "--------------------------------------------------------------------------------"

java -cp "${OUT_DIR}" com.technova.memorylab.experiment.StringPerformanceExperiment "${ITERATIONS}" "${TRIALS}"
EXIT_CODE=$?

echo "--------------------------------------------------------------------------------"
if [ ${EXIT_CODE} -eq 0 ]; then
    echo "[+] String performance benchmark completed successfully (Exit code: 0)."
else
    echo "[-] String performance benchmark exited with status: ${EXIT_CODE}"
fi
echo "================================================================================"
