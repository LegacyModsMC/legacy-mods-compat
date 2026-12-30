# Sourced by smoke.sh, multiplayer.sh and showcase.sh from the repo root. A machine that runs out of memory during a run kills other programs.
# Refuses to start below MEM_START_MB; stops this checkout's run below MEM_STOP_MB.
# A Gradle process of the run's own: a shared one belongs to the agent whose build started it and is killed when that agent ends,
# taking another checkout's game with it (2026-12-29).
export GRADLE_OPTS="$GRADLE_OPTS -Dorg.gradle.daemon=false"
mem_mb() { awk '/^MemAvailable:/ {print int($2/1024)}' /proc/meminfo; }
MEM_START_MB=${MEM_START_MB:-6000}; MEM_STOP_MB=${MEM_STOP_MB:-1200}
# the run that just let go of the build lock may still be handing its memory back
for _ in $(seq 12); do [ "$(mem_mb)" -ge "$MEM_START_MB" ] && break; sleep 5; done
if [ "$(mem_mb)" -lt "$MEM_START_MB" ]; then
  echo "memory guard: NOT STARTED, $(mem_mb) MB available, $MEM_START_MB needed. Biggest users (MB):"
  ps -eo rss,user,comm --sort=-rss | awk 'NR>1 && NR<7 {print "  " int($1/1024), $2, $3}'
  exit 75
fi
mem_kill() { # this checkout's game JVMs and gradle wrappers only
  for p in $(pgrep -f "fml.modFolders=legacybridge%%$PWD/"); do kill "$1" $p 2>/dev/null; done
  for p in $(pgrep -f "gradle-wrapper.jar :backend:"); do [ "$(readlink /proc/$p/cwd)" = "$PWD" ] && kill "$1" $p 2>/dev/null; done
}
( low=0
  while kill -0 $$ 2>/dev/null; do # ends with the script that sourced it
    if [ "$(mem_mb)" -lt "$MEM_STOP_MB" ]; then low=$((low+1)); else low=0; fi
    if [ $low -ge 2 ]; then # two readings in a row: not a blip
      echo "memory guard: STOPPED THE RUN, $(mem_mb) MB available (limit $MEM_STOP_MB). The result is invalid, not a failed check."
      kill $$ # the script first, so it can't start another game
      mem_kill -TERM; sleep 15; mem_kill -KILL # a game in mid-test ignores TERM
      exit
    fi
    sleep 5
  done ) &
