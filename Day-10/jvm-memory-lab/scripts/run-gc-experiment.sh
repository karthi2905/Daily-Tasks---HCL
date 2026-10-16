#!/usr/bin/env bash
# ==============================================================================
# Script: run-gc-experiment.sh
# Purpose: Execute controlled GC workload with unified JVM garbage collection logging.
# ==============================================================================

set -u

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
DAY10_DIR="$(cd "${SCRIPT_DIR}/.." && pwd)"
OUT_DIR="${DAY10_DIR}/out"
LOG_DIR="${DAY10_DIR}/results/gc-log"
LOG_FILE="${LOG_DIR}/gc.log"

BATCHES=${1:-400}
CHUNK_KB=${2:-512}
RETAIN_PCT=${3:-5}

echo "================================================================================"
echo " Running Controlled Garbage Collection Logging Experiment"
echo " Batches: ${BATCHES} | Chunk: ${CHUNK_KB} KiB | Retention: ${RETAIN_PCT}%"
echo " GC Log File: ${LOG_FILE}"
echo " Working Directory: ${DAY10_DIR}"
echo "================================================================================"

# Step 1: Ensure log directory and build output directory exist
mkdir -p "${LOG_DIR}"
mkdir -p "${OUT_DIR}"

# Step 2: Compile source files
echo "[1/3] Compiling Java source files..."
javac -d "${OUT_DIR}" \
  "${DAY10_DIR}/src/com/technova/memorylab/experiment/"*.java \
  "${DAY10_DIR}/src/com/technova/memorylab/app/"*.java

if [ $? -ne 0 ]; then
    echo "[-] Compilation failed! Aborting."
    exit 1
fi
echo "[+] Compilation successful."

# Step 3: Launch separate JVM with unified GC logging enabled (Java 9+)
# For Java 8 and older, equivalent flags would be: -XX:+PrintGCDetails -XX:+PrintGCTimeStamps -Xloggc:<file>
echo -e "\n[2/3] Launching JVM with unified logging enabled: -Xlog:gc*:file=${LOG_FILE}:time,uptime,level,tags..."
echo "Command: java -Xms32m -Xmx128m \"-Xlog:gc*:file=${LOG_FILE}:time,uptime,level,tags\" -cp \"${OUT_DIR}\" com.technova.memorylab.app.MemoryLabApplication gc ${BATCHES} ${CHUNK_KB} ${RETAIN_PCT}"
echo "--------------------------------------------------------------------------------"

java -Xms32m -Xmx128m \
  "-Xlog:gc*:file=${LOG_FILE}:time,uptime,level,tags" \
  -cp "${OUT_DIR}" \
  com.technova.memorylab.app.MemoryLabApplication gc "${BATCHES}" "${CHUNK_KB}" "${RETAIN_PCT}"
EXIT_CODE=$?

echo "--------------------------------------------------------------------------------"
echo "[3/3] Verifying generated GC log output..."
if [ -f "${LOG_FILE}" ]; then
    LINE_COUNT=$(wc -l < "${LOG_FILE}")
    BYTE_SIZE=$(wc -c < "${LOG_FILE}")
    echo "[+] GC log exists at: ${LOG_FILE}"
    echo "    - Total Log Lines : ${LINE_COUNT}"
    echo "    - File Size       : ${BYTE_SIZE} bytes"
    echo -e "\n--- First 15 lines of GC Log ---"
    head -n 15 "${LOG_FILE}"
    echo -e "--- End Preview ---\n"
else
    echo "[-] Warning: Expected log file ${LOG_FILE} was not created!"
fi

if [ ${EXIT_CODE} -eq 0 ]; then
    echo "[+] GC logging experiment completed successfully (Exit code: 0)."
else
    echo "[-] GC logging experiment exited with status: ${EXIT_CODE}"
fi
echo "================================================================================"
