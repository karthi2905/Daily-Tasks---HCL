#!/usr/bin/env bash
# ==============================================================================
# Script: run-heap-experiment.sh
# Purpose: Execute JVM heap exhaustion experiment under restricted -Xms16m -Xmx64m.
# Note: Caught OutOfMemoryError is treated as expected experiment success.
# ==============================================================================

set -u

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
DAY10_DIR="$(cd "${SCRIPT_DIR}/.." && pwd)"
OUT_DIR="${DAY10_DIR}/out"

echo "================================================================================"
echo " Running Heap Exhaustion Experiment with restricted -Xms16m -Xmx64m"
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

# Step 2: Run separate JVM process with constrained heap
echo -e "\n[2/2] Launching dedicated JVM with -Xms16m -Xmx64m..."
echo "Command: java -Xms16m -Xmx64m -cp \"${OUT_DIR}\" com.technova.memorylab.experiment.HeapExhaustionExperiment"
echo "--------------------------------------------------------------------------------"

java -Xms16m -Xmx64m -cp "${OUT_DIR}" com.technova.memorylab.experiment.HeapExhaustionExperiment
EXIT_CODE=$?

echo "--------------------------------------------------------------------------------"
if [ ${EXIT_CODE} -eq 0 ]; then
    echo "[+] Heap exhaustion test completed with caught OutOfMemoryError (Exit code: 0)."
else
    echo "[-] Heap exhaustion test exited with non-zero status: ${EXIT_CODE}"
fi
echo "================================================================================"
