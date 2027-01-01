#!/bin/bash
# The merge check: unit tests, the whole smoke test, the whole multiplayer test twice in a row, and both tests once with IC2 Classic, all clean. Usage: gate.sh <name>
# A failure does not stop it: smoke and one multiplayer run always finish, so one round shows every problem there is to fix.
# (The second multiplayer run only counts after a clean first one, so it is left out once something failed.)
# Takes the shared build lock for each step. Results: build/script-logs/gate-<name>/. New behaviour: try it first with smoke.sh -Psections= / multiplayer.sh -Pparts=.
cd "$(dirname "$0")/../.." || exit 1
[ -n "$1" ] || { echo "usage: gate.sh <name>"; exit 2; }
T=$(git config --get legacybridge.tmp || echo /tmp/legacybridge-$UID) # shared by every run on this machine: the build lock and the display's files
O=$PWD/build/script-logs/gate-$1; mkdir -p "$O"; bad=0
export LIBGL_ALWAYS_SOFTWARE=1 SDL_VIDEO_FORCE_EGL=1 ALSOFT_DRIVERS=null XDG_RUNTIME_DIR=$T/xdg WAYLAND_DISPLAY=
mkdir -p "$XDG_RUNTIME_DIR"
step() { # <name> <command...>
  local n=$1 r t=$SECONDS; shift
  flock "$T/lb-build.lock" nice -n ${NICE:-19} "$@" > "$O/$n.txt" 2>&1; r=$?
  if grep -E "^memory guard:" "$O/$n.txt"; then echo "gate: NO RESULT, not enough memory"; exit 75; fi
  if [ $r = 0 ]; then echo "$n: ok ($((SECONDS - t)) s)"; else
    echo "$n: FAILED ($((SECONDS - t)) s)"; bad=1
    grep -E "error:|FAILED|^  - |^MP .*: |server did not start" "$O/$n.txt" | grep -vE "^MP [^:]*: ok$" | cut -c1-700 | head -40
  fi
  # mod code the bridge caught and carried on without: a tree, a mob or its movement is missing, whatever the checks say
  local logs=; case $n in smoke*) logs=backend/run-smoke/logs/latest.log;; mp*) logs="backend/run-mp/logs/latest.log backend/run-client/logs/latest.log";; esac
  if [ -n "$logs" ] && grep -hoE "(legacy world generator|legacy biome|natural spawn of|legacy entity) .* failed( to (tick|decorate)| in chunk|$)" $logs | sed -E 's/@[0-9a-f]+|\[id=.*\]//g' | sort | uniq -c | grep .; then
    echo "$n: FAILED, mod errors in the log (above)"; bad=1
  fi
}
# a real player against the clock: ahead of other checkouts' compiles (19)
mp() { NICE=5 step "$1" env MP_OUT="$O/$1" xvfb-run -a -s "-screen 0 1280x720x24" tools/scripts/multiplayer.sh "${@:2}"; }
step unit ./gradlew --no-daemon test
step smoke tools/scripts/smoke.sh
step smoke-classic tools/scripts/smoke.sh -PlegacyDir=legacy-classic
mp mp-classic -PlegacyDir=legacy-classic
mp mp1
[ $bad = 0 ] && mp mp2
[ $bad = 0 ] && echo "gate: CLEAN at $(git rev-parse --short HEAD)" || echo "gate: FAILED"
exit $bad
