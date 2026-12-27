#!/bin/bash
# Run the showcase client until it has saved its two screenshots, then close it.
cd "$(dirname "$0")/../.." || exit 1
. tools/scripts/mem_guard.sh
S=build/script-logs; mkdir -p $S
L=backend/run-client/logs/latest.log
rm -rf backend/run-client/screenshots $L
(./gradlew :backend:runClientShowcase "$@" > $S/showcase.log 2>&1 &)
for i in $(seq 1 ${WAIT:-72}); do sleep 5 # WAIT: 5 s steps (slow machines: more)
  n=$(ls backend/run-client/screenshots/*.png 2>/dev/null | wc -l); [ "$n" -ge "${SHOTS:-2}" ] && break
  [ -f $L ] && grep -q -e "Minecraft Crash" $L && break
  grep -q "BUILD FAILED" $S/showcase.log && break
done
sleep 2
# the game JVM gets its -D settings from an args file, so find it by its dev-launch classpath; also the gradlew wrapper
GAME="fml.modFolders=legacybridge%%$PWD/" # this checkout's game only (another checkout may be running one)
for p in $(pgrep -f "$GAME"); do kill $p; done
for p in $(pgrep -f "gradle-wrapper.jar :backend:runClientShowcase"); do [ "$(readlink /proc/$p/cwd)" = "$PWD" ] && kill $p; done
for i in $(seq 1 30); do pgrep -f "$GAME" >/dev/null || break; sleep 1; done # wait until it has exited (it holds the world lock)
echo "after $((i*5))s:"; ls backend/run-client/screenshots/ 2>/dev/null; grep -e "Minecraft Crash" $L | head -2; grep "BUILD FAILED" $S/showcase.log
