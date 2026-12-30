#!/bin/bash
# Run the showcase client until it has saved its two screenshots, then close it.
# Several topics in one launch: -PshowcaseTour=Tinkers:8,Wireless:5 (name:pictures; needs no SHOTS). Pictures come out as <topic's place>-<topic>-<n>.png.
cd "$(dirname "$0")/../.." || exit 1
. tools/scripts/mem_guard.sh
S=build/script-logs; mkdir -p $S
L=backend/run-client/logs/latest.log
rm -rf backend/run-client/screenshots $L
(./gradlew :backend:runClientShowcase "$@" > $S/showcase.log 2>&1 &)
TOUR=$(printf '%s\n' "$@" | sed -n 's/^-PshowcaseTour=//p' | tr , ' ')
[ -n "$TOUR" ] && WAIT=${WAIT:-$((60 + 40 * $(wc -w <<<"$TOUR")))}
for i in $(seq 1 ${WAIT:-72}); do sleep 5 # WAIT: 5 s steps (slow machines: more)
  n=$(ls backend/run-client/screenshots/*.png 2>/dev/null | wc -l); [ -z "$TOUR" ] && [ "$n" -ge "${SHOTS:-2}" ] && break
  if [ -n "$TOUR" ]; then # its lines are read from Gradle's output: the game starts a new latest.log at midnight
    grep -q "showcase tour: done" $S/showcase.log && break
    [ "$n" != "${seen:-0}" ] && { seen=$n; since=$i; }
    if [ $((i - ${since:-0})) -ge $([ "$n" -gt 0 ] && echo 40 || echo 120) ]; then # 200 s without a picture, 10 min without the first: say where the game hangs
      for p in $(pgrep -f "fml.modFolders=legacybridge%%$PWD/"); do for k in 1 2 3; do timeout 40 jstack $p; sleep 2; done > $S/showcase-hang.txt 2>&1; done
      echo "showcase: no new picture, stopping; where the game is: $S/showcase-hang.txt"; grep -o "showcase: waiting at.*" $S/showcase.log | tail -1; grep -m1 -A30 '"Render thread"' $S/showcase-hang.txt; break
    fi
  fi
  [ -f $L ] && grep -qE "Minecraft Crash|FATAL.*Preparing crash report" $L && break
  grep -qi "build failed" $S/showcase.log && break
done
sleep 2
# the game JVM gets its -D settings from an args file, so find it by its dev-launch classpath; also the gradlew wrapper
GAME="fml.modFolders=legacybridge%%$PWD/" # this checkout's game only (another checkout may be running one)
for p in $(pgrep -f "$GAME"); do pkill -P $p zenity; kill $p; done # zenity: a failed start's error box, waiting for a click nobody can give
for p in $(pgrep -f "gradle-wrapper.jar :backend:runClientShowcase"); do [ "$(readlink /proc/$p/cwd)" = "$PWD" ] && kill $p; done
for i in $(seq 1 30); do pgrep -f "$GAME" >/dev/null || break; sleep 1; done # wait until it has exited (it holds the world lock)
if [ -n "$TOUR" ]; then # name them after their topics, by what the game said each one saved
  mapfile -t P < <(ls backend/run-client/screenshots/*.png 2>/dev/null); k=0; o=0
  while read -r t c; do o=$((o+1)); for j in $(seq 1 "$c"); do mv "${P[k]}" "backend/run-client/screenshots/$o-$t-$j.png"; k=$((k+1)); done
  done < <(sed -nE 's/.*showcase tour: (\w+) saved ([0-9]+) of.*/\1 \2/p' $S/showcase.log)
  grep -o "showcase tour: .*" $S/showcase.log
fi
echo "after $((i*5))s:"; ls backend/run-client/screenshots/ 2>/dev/null; grep -E "Minecraft Crash|FATAL" $L | head -2; grep "BUILD FAILED" $S/showcase.log
