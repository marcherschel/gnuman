#!/usr/bin/env bash
# Starts the standalone game and fails if it doesn't keep running or logs an exception.
set -uo pipefail
cd "$(dirname "$0")/../build/standalone"

for app in image/Gnuman/bin/Gnuman image/Gnuman/Gnuman.exe image/Gnuman.app/Contents/MacOS/Gnuman; do
    [ -f "$app" ] && break
done

"$app" > smoke-test.log 2>&1 &
pid=$!
sleep 25
alive=true
kill -0 "$pid" 2>/dev/null || alive=false
kill "$pid" 2>/dev/null
cat smoke-test.log

if [ "$alive" = false ]; then
    # Native crashes leave a report, on macOS it takes a moment to appear.
    sleep 10
    cat hs_err_pid*.log "$HOME"/Library/Logs/DiagnosticReports/Gnuman*.ips 2>/dev/null
    echo "The game exited early."
    exit 1
fi
if grep -q "Exception" smoke-test.log; then echo "The game logged an exception."; exit 1; fi
echo "The game started and kept running."
