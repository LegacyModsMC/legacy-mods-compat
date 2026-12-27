#!/bin/bash
# Smoke test (all mods incl. BuildCraft + Energy Converters: the quarry section), then: mod status, the machine result, and the first legacy error with its trace.
# -Psections=drops,fixes runs only those sections (their names in the report): for trying a fix, never the merge check.
cd "$(dirname "$0")/../.." || exit 1
. tools/scripts/mem_guard.sh
S=build/script-logs; mkdir -p $S
rm -f backend/run-smoke/legacybridge-smoke.json # a stale report must not pass
# force-loaded chunks left over from earlier runs: sections force their own, and 10976 stale ones made startup take 22 min (17 Dec)
rm -f backend/run-smoke/{,classic-universe/}world/dimensions/minecraft/*/data/minecraft/chunk_tickets.dat
timeout 1700 ./gradlew :backend:smokeTest -q "$@" > $S/smoke.log 2>&1; r=$?; echo "smoke exit $r"
grep -E "error:" $S/smoke.log | head -5
python3 -I -c "
import json;d=json.load(open('backend/run-smoke/legacybridge-smoke.json'))
print({m:('all ok' if all(v=='ok' for v in st.values()) else {k:v[:120] for k,v in st.items() if v!='ok'}) for m,st in d['legacyMods'].items()})
print('machines:', json.dumps(d.get('machines'), indent=1)[:1200])
print('entities:', json.dumps(d.get('entities'), indent=1)[:800])
print('boats:', json.dumps(d.get('boats'), indent=1)[:1500])
print('buildcraft:', json.dumps(d.get('buildcraft'), indent=1)[:1500])
print('reactor:', json.dumps(d.get('reactor'), indent=1)[:1200])"
L=backend/run-smoke/logs/latest.log
grep -m1 -A12 -E "legacy placement of .* failed|failed to tick|SMOKE machines: setup failed" $L | sed 's/TRANSFORMER\/industrialcraft.ex112@2-2.8.222-ex112\///; s/TRANSFORMER\/legacybridge@0.1.0\///; s/~\[.*//' | head -13
# fail when Gradle, any mod's step or any section failed (test_smoke_check.py proves it catches broken reports)
python3 -I tools/scripts/smoke_check.py backend/run-smoke/legacybridge-smoke.json "$r" "$@"; ok=$?
# a machine that crashed stops for good; no section may notice (a quarry did this on 22 Dec)
grep "failed to tick; it stops" $L && { echo "smoke: FAILED, a machine crashed"; exit 1; }
exit $ok
