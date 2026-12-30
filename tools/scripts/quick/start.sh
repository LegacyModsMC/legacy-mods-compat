#!/bin/bash
# one start of the game with only the mod jars in build/set-<name>, then what matters from its log: quick/start.sh <name> [smoke sections]
cd "$(dirname "$0")/../../.." || exit 1; S=${1:?which build/set-<name>}
rm -f backend/run-smoke/legacybridge-smoke.json
nice -n 19 flock "$(git config --get legacybridge.tmp || echo /tmp/legacybridge-$UID)/lb-build.lock" tools/scripts/smoke.sh -PlegacyDir=build/set-$S -Psections=${2:-none} > build/$S-smoke.txt 2>&1; echo smoke rc $?
cp backend/run-smoke/logs/latest.log build/$S-latest.log
command grep -m5 "error:" -A3 build/script-logs/smoke.log | cut -c1-250
python3 -I - <<P
import json
try: r=json.load(open('backend/run-smoke/legacybridge-smoke.json'))
except Exception as e: print('no report',e); raise SystemExit
for k in ('legacyMods','stubHits','bridged','${2:-none}'): print(k, json.dumps(r.get(k),indent=0)[:3500])
P
command grep -nE "ERROR|FATAL|WARN.*legacy" build/$S-latest.log | command grep -vE "parseChunk|Couldn't parse" | cut -c1-300 | awk '!s[substr($0,45,130)]++' | head -40
