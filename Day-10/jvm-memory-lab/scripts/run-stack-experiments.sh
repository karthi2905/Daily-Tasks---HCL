#!/usr/bin/env bash
# ==============================================================================
# Script: run-stack-experiments.sh
# Purpose: Execute JVM stack overflow experiments across varying -Xss stack sizes.
# Note: Each run MUST execute in a separate JVM process.
# ==============================================================================

set -u

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
DAY10_DIR="$(cd "${SCRIPT_DIR}/.." && pwd)"
OUT_DIR="${DAY10_DIR}/out"

echo "================================================================================"
echo " Running Stack Overflow Experiments across different -Xss configurations"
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

# Step 2: Run separate JVM processes for each stack size
# We evaluate: 256k, 512k, 1m, 2m
STACK_SIZES=("256k" "512k" "1m" "2m")

echo -e "\n[2/2] Launching independent JVMs for each -Xss configuration..."

for XSS in "${STACK_SIZES[@]}"; do
    echo "--------------------------------------------------------------------------------"
    echo ">>> Running with JVM flag: -Xss${XSS}"
    echo "    Command: java -Xss${XSS} -cp \"${OUT_DIR}\" com.technova.memorylab.experiment.StackOverflowExperiment"
    echo "--------------------------------------------------------------------------------"

    java -Xss"${XSS}" -cp "${OUT_DIR}" com.technova.memorylab.experiment.StackOverflowExperiment
    EXIT_CODE=$?

    if [ ${EXIT_CODE} -eq 0 ]; then
        echo "[+] -Xss${XSS} experiment completed normally (Exit code: 0)."
    else
        echo "[-] -Xss${XSS} experiment exited with non-zero status: ${EXIT_CODE}"
    fi
    echo ""
done

echo "================================================================================"
echo " Stack experiments completed."
echo "================================================================================"
