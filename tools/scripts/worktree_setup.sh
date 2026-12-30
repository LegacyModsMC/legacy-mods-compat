#!/bin/bash
# Makes a fresh git worktree able to run smoke, multiplayer and showcase: links the mod jars, copies the run folders' settings and test worlds
# from the main checkout. Run once, inside the worktree, while no game runs in the main checkout (take the build lock).
cd "$(dirname "$0")/../.." || exit 1
MAIN=$(dirname "$(git rev-parse --path-format=absolute --git-common-dir)")
[ "$MAIN" = "$PWD" ] && { echo "this is the main checkout: nothing to do"; exit 1; }
for j in "$MAIN"/*.jar; do ln -sfn "$j" .; done
for f in run-smoke/server.properties run-mp/server.properties run-mp/eula.txt run-client/options.txt run-client/config/fml.toml; do
  [ -e "backend/$f" ] || { mkdir -p "backend/$(dirname $f)"; cp "$MAIN/backend/$f" "backend/$f" || exit 1; }
done
for w in run-smoke/world run-mp/world run-client/saves/showcase; do
  [ -e "backend/$w" ] || { mkdir -p "backend/$(dirname $w)"; cp -r "$MAIN/backend/$w" "backend/$w" || exit 1; }
done
# the smoke world's counters of land already used: without them a run meets dungeons an earlier one emptied (28 Dec)
for f in "$MAIN"/backend/run-smoke/legacybridge/smoke-*.txt; do
  t="backend/run-smoke/legacybridge/$(basename "$f")"
  [ ! -e "$f" ] || [ -e "$t" ] || { mkdir -p "$(dirname "$t")"; cp "$f" "$t" || exit 1; }
done
echo "ready: $(ls *.jar | wc -l) jars linked, settings and worlds copied"
