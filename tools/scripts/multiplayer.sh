#!/bin/bash
# Multiplayer test: a dedicated server (backend/run-mp, online-mode=false, port $MP_PORT) and a real game client
# (backend/run-client, on the X display) that joins it; LegacyMultiplayerTest drives both sides. Exits 1 on any failed check.
# -Pparts=combat,projecte plays only those parts (base chickens buildcraft projecte portalgun combat jei aether aetherMachines aetherBoss aetherLords aetherPlayer labels mocreatures openblocks mystcraft bones logistics): for trying a fix, never the merge check.
# Extra arguments go to Gradle (-PlegacyDir=legacy-classic runs the IC2 Classic set with its minimal check set, D21).
# Screenshots and both reports are copied to $MP_OUT (default build/script-logs/mp). Needs an X display (e.g. xvfb-run).
cd "$(dirname "$0")/../.." || exit 1
PARTS=; for a in "$@"; do case "$a" in -Pparts=*) PARTS=${a#-Pparts=};; esac; done
for p in ${PARTS//,/ }; do case " base chickens buildcraft projecte portalgun combat jei aether aetherMachines aetherBoss aetherLords aetherPlayer labels mocreatures openblocks mystcraft bones logistics " in *" $p "*) ;; *) echo "multiplayer: no part called '$p'"; exit 2;; esac; done
[ -n "$PARTS" ] && [[ "$*" == *classic* ]] && { echo "multiplayer: the IC2 Classic set has no parts"; exit 2; }
. tools/scripts/mem_guard.sh
S=build/script-logs; mkdir -p $S
PORT=${MP_PORT:-25599}; OUT=${MP_OUT:-$S/mp}
SR=backend/run-mp/legacybridge-mp-server.json; CR=backend/run-client/legacybridge-mp-client.json
SL=backend/run-mp/logs/latest.log; CL=backend/run-client/logs/latest.log
GAME="fml.modFolders=legacybridge%%$PWD/" # this checkout's game JVMs only (another checkout may be running a game too)
stop() { # both game JVMs (found by their dev-launch classpath) and this checkout's gradle wrappers
  for p in $(pgrep -f "$GAME"); do pkill -P $p zenity; kill $p; done # zenity: a failed start's error box, waiting for a click nobody can give
  for p in $(pgrep -f "gradle-wrapper.jar :backend:run(MpServer|ClientMp)"); do [ "$(readlink /proc/$p/cwd)" = "$PWD" ] && kill $p; done
  for i in $(seq 1 120); do pgrep -f "$GAME" >/dev/null || break; sleep 1; done
  for p in $(pgrep -f "$GAME"); do kill -9 $p; done
}
stop
mkdir -p backend/run-mp
[ -f backend/run-mp/server.properties ] || printf "online-mode=false\nserver-port=%s\nwhite-list=false\n" $PORT > backend/run-mp/server.properties
sed -i "s/^online-mode=.*/online-mode=false/; s/^server-port=.*/server-port=$PORT/; s/^spawn-protection=.*/spawn-protection=0/; s/^white-list=.*/white-list=false/; s/^enforce-secure-profile=.*/enforce-secure-profile=false/; s/^allow-flight=.*/allow-flight=false/" backend/run-mp/server.properties
echo "eula=true" > backend/run-mp/eula.txt
rm -rf $SR $CR $SL $CL backend/run-client/screenshots "$OUT"; mkdir -p "$OUT"
(./gradlew :backend:runMpServer "$@" > $S/mp-server.log 2>&1 &)
# The client takes two minutes to load, the server half a minute: start it as soon as the server runs, not when it is ready.
# In a new world the server is slower and the client waits for it. The server's Gradle run has put the client's mods in place too (-x).
READY="Done ("; [ -d backend/run-mp/world ] && [[ "$*" != *classic* ]] && READY="."
for i in $(seq 1 600); do sleep 1
  [ -f $SL ] && grep -q "$READY" $SL && break
  grep -qi "build failed" $S/mp-server.log && break
done
if ! grep -q "$READY" $SL 2>/dev/null; then echo "server did not start"; tail -5 $S/mp-server.log; stop; exit 1; fi
(./gradlew :backend:runClientMp -x :backend:prepareSmokeMods -PmpPort=$PORT "$@" > $S/mp-client.log 2>&1 &)
for i in $(seq 1 ${MP_LIMIT:-2400}); do sleep 1 # MP_LIMIT: more seconds on a busy machine; both reports written, or a side died (all parts with the Aether take over 10 minutes)
  [ -f $SR ] && [ -f $CR ] && break
  [ -f $CR ] && grep -q '"disconnected"' $CR && break
  grep -qi "build failed" $S/mp-client.log $S/mp-server.log && break
  [ -f $CL ] && grep -qE "Minecraft Crash|Caught error loading resourcepacks|FATAL.*Preparing crash report" $CL && { echo "client died loading:"; grep -m1 "FATAL" $CL | cut -c1-300; grep -m1 -A25 "Caught error loading resourcepacks" $CL | grep "Caused by" | cut -c1-300; break; } # the second sits on the loading screen for ever
done
# the client closes itself when its report is written: 40 s to be gone, mods' leftover threads or not
CLIENT=$(for p in $(pgrep -f "$GAME"); do [ "$(readlink /proc/$p/cwd)" = "$PWD/backend/run-client" ] && echo $p; done | head -1)
[ -n "$CLIENT" ] && ! timeout 40 tail --pid=$CLIENT -f /dev/null && export LEFT=1
sleep 2
stop
cp backend/run-client/screenshots/*.png $SR $CR "$OUT"/ 2>/dev/null
for f in $CL $SL; do echo "== $f: legacy errors"; grep -E "Error executing legacy scheduled task|\[ic2.Network\].*(fail|rror)|legacy packet on .* failed|failed to tick|Exception in|Disconnect|lost connection" $f | sort | uniq -c | sort -rn | head -8; done
# the checks: each one ok or the reason
python3 -I - "$SR" "$CR" "$SL" "$PARTS" <<'EOF'
import json, re, sys
def load(p):
    try: return json.load(open(p))
    except Exception as e: return {"missing": str(e)}
s, c = load(sys.argv[1]), load(sys.argv[2])
checks = {}
if s.get("classic"): # the IC2 Classic set: join, machines (with the client's looks), the macerator's window
    checks["join"] = "ok" if c.get("joined") == "remote server" and "disconnected" not in c and c.get("stillConnected") and s.get("playerConnected") else f"joined={c.get('joined')} disconnected={c.get('disconnected')} stillConnected={c.get('stillConnected')} server={s.get('playerConnected')}"
    sm, cm = s.get("machines") or {}, c.get("machines") or {}
    checks["machines"] = "ok" if sm and all(cm.get(k) == v and "facing=" in v for k, v in sm.items()) and "active=true" in sm.get("macerator", "") else f"server {sm} client {cm}"  # active reaches the client on IC2 Classic's own packets
    checks["progress"] = "ok" if float(c.get("windowProgress") or 0) > 0 else f"client macerator progress={c.get('windowProgress')}"
    checks["window"] = "ok" if c.get("window") == "LegacyScreen" and c.get("windowLegacyGui") else f"click {c.get('maceratorClick')} window={c.get('window')} gui={c.get('windowLegacyGui')}"
    jei = c.get("jei") or {} # the crafting bridge and Classic's own machine categories (its JEI plugin)
    checks["jei"] = "ok" if jei.get("crafting (legacy)", 0) > 0 and jei.get("macerator", 0) > 0 else f"jei={jei}"
    errs = {k: v for d in (s, c) for k, v in d.items() if k.startswith("error@") or k == "missing"}
    if errs: checks["errors"] = str(errs)[:400]
    for k, v in checks.items(): print(f"MP {k}: {v}")
    sys.exit(0 if all(v == "ok" for v in checks.values()) else 1)
checks["join"] = "ok" if c.get("joined") == "remote server" and "disconnected" not in c and c.get("stillConnected") and s.get("playerConnected") else f"joined={c.get('joined')} disconnected={c.get('disconnected')} stillConnected={c.get('stillConnected')} server={s.get('playerConnected')}"
sm, cm = s.get("machines") or {}, c.get("machines") or {}
checks["machines"] = "ok" if sm and all(cm.get(k) == v and "facing=" in v for k, v in sm.items()) and all(c.get("looks", {}).values()) else f"server {sm} client {cm} looks {c.get('looks')}"
checks["window"] = "ok" if c.get("window") == "LegacyScreen" and c.get("windowLegacyGui") else f"window={c.get('window')} gui={c.get('windowLegacyGui')}"
checks["windowButton"] = "ok" if s.get("redstoneModeBefore") is not None and s.get("redstoneModeAfter") not in (None, s.get("redstoneModeBefore")) else f"redstoneMode {s.get('redstoneModeBefore')} -> {s.get('redstoneModeAfter')}"
checks["reportZip"] = "ok" if s.get("reportZip") == c.get("reportZip") == "ok" else f"server {s.get('reportZip')} client {c.get('reportZip')}"
checks["dynamite"] = "ok" if any(k.startswith("dynamite") for k in c) else "no dynamite seen by the client"
checks["boat"] = "ok" if s.get("boatRiddenByPlayer") and (s.get("boatMoved") or 0) > 2 and "boat" in str(c.get("ridingAfterClick")).lower() and c.get("ridingAfterSneak") == "null" else f"server ridden={s.get('boatRiddenByPlayer')} moved={s.get('boatMoved')} client riding={c.get('ridingAfterClick')} after sneak={c.get('ridingAfterSneak')} rowed={c.get('boatRowedOnClient')} placed={s.get('boatPlaced')} ice={s.get('boatPoolIce')}"
checks["treetapSound"] = "ok" if any("Treetap" in f for f in c.get("soundsPlayed") or []) else f"click={c.get('treetapClick')} played={c.get('soundsPlayed')} rubber {s.get('rubberBeforeTap')} -> {s.get('rubberAfterTap')}"
checks["wrenchSound"] = "ok" if any("Tools/wrench" in f for f in c.get("soundsPlayed") or []) else f"click={c.get('wrenchClick')} macerator after={s.get('maceratorAfterWrench')} played={c.get('soundsPlayed')}"
checks["chainsawSound"] = "ok" if any("Chainsaw" in f for f in c.get("soundsPlayed") or []) else f"played={c.get('soundsPlayed')}"
checks["loopingSound"] = "ok" if c.get("loopPlaying") is True and c.get("loopAfterStop") is False else f"playing {c.get('loopPlaying')} after stop {c.get('loopAfterStop')}"
failed = {m: {p: r for p, r in st.items() if r != "ok"} for m, st in (c.get("legacyMods") or {}).items()} # a mod that loads on the server only
failed = {m: r for m, r in failed.items() if r}
checks["clientModsLoad"] = "ok" if c.get("legacyMods") and not failed else f"{str(failed)[:400]}"
unmade = sum("Missing block model: legacybridge:" in line for line in open(sys.argv[3].replace("mp-server", "mp-client"), errors="replace")) # a look the bridge names but didn't write, or whose own model has a bad name
checks["itemPicturesAfterReload"] = "ok" if c.get("iconlessAfterReload") == {} else f"{c.get('iconlessAfterReload')}"
checks["itemPictures"] = "ok" if c.get("iconless") == {} else f"items without a picture: {c.get('iconless')}"
checks["modelsMade"] = "ok" if not unmade else f"{unmade} generated block models missing (corner stairs, joined glass): see mp-client.log"
checks["drillSound"] = "ok" if any("Tools/Drill/Drill" in f for f in c.get("soundsPlayed") or []) else f"drill {c.get('drillStart')}..{c.get('drillLast')} played={c.get('soundsPlayed')}"
checks["placeSound"] = "ok" if all(c.get("placeSounds_"+n) == ["minecraft:block.stone.place"] for n in ("stone","relay_mk1","collector_mk1")) else f"stone={c.get('placeSounds_stone')} relay={c.get('placeSounds_relay_mk1')} collector={c.get('placeSounds_collector_mk1')}"
if s.get("drillModeBefore") is not None: # GraviSuite loaded
    checks["drillModeKey"] = "ok" if s.get("drillModeBefore") == "NORMAL" and s.get("drillModeAfter") not in (None, "NORMAL") else f"key {c.get('modeKey')} use {c.get('drillUse')} mode {s.get('drillModeBefore')} -> {s.get('drillModeAfter')}"
    checks["drillTooltip"] = "ok" if any("Mode: " in l for l in c.get("drillTooltip") or []) else f"drill tooltip {c.get('drillTooltip')}"
    checks["graviFlight"] = "ok" if "isFlyActive:1b" in str(s.get("graviAfterFlyKey")) and (c.get("graviRise") or 0) > 2 else f"fly key {c.get('flyKey')} chest after {s.get('graviAfterFlyKey')} rise {c.get('graviRise')}"
    checks["graviHud"] = "ok" if any("%" in t for t in c.get("graviHud") or []) else f"HUD texts drawn: {c.get('graviHud')}"
    checks["graviHover"] = "ok" if "hoverMode:1b" in str(c.get("graviHover")) and any("over" in t for t in c.get("graviHudHover") or []) else f"hover nbt {c.get('graviHover')} hud {c.get('graviHudHover')}"
    checks["graviToolSound"] = "ok" if any("toolChange" in f for f in c.get("soundsPlayedGs") or []) and "toolMode" in str(s.get("toolNbt")) else f"use {c.get('toolUse')} tool nbt {s.get('toolNbt')} played {c.get('soundsPlayedGs')}"
if s.get("benchPlaced"): # Thaumcraft + Baubles loaded: their own client windows
    checks["thaumcraftWindow"] = "ok" if str(c.get("benchWindow")).endswith("GuiArcaneWorkbench") else f"click {c.get('benchClick')} window {c.get('benchWindow')}"
    checks["baublesWindow"] = "ok" if str(c.get("baublesWindow")).endswith("GuiPlayerExpanded") else f"key {c.get('baublesKey')} window {c.get('baublesWindow')}"
if s.get("solarPlaced"): # CompactSolars loaded
    checks["solarWindow"] = "ok" if str(c.get("solarWindow")).endswith("GUISolar sun true") else f"click {c.get('solarClick')} window {c.get('solarWindow')}"
if s.get("tablePlaced"): # ProjectE loaded: the table has no tile entity, its window still opens on the client
    checks["tableWindow"] = "ok" if str(c.get("tableWindow")).endswith("GUITransmutation") else f"click {c.get('tableClick')} window {c.get('tableWindow')}"
    checks["tableTyping"] = "ok" if str(c.get("tableTyping")).startswith("ok") else f"typing {c.get('tableTyping')}"
    checks["tableKnowledge"] = "ok" if str(c.get("tableKnowledge")).startswith("ok") else f"taught {s.get('knowledgeTaught')} server diamond id {s.get('serverDiamondId')} client {c.get('tableKnowledge')}"
if s.get("tabletGiven"): # the item's window (hand sent by openGui), not a block's
    checks["tabletWindow"] = "ok" if str(c.get("tabletWindow")).endswith("GUITransmutation") else f"click {c.get('tabletClick')} window {c.get('tabletWindow')}"
    checks["tabletClosesOnE"] = c.get("tabletClosesOnE") or "not reached"
if s.get("enderFrequency"): # EnderStorage loaded: the chest's frequency crossed over its ES channel, and its window shows the server's contents
    checks["enderStorage"] = "ok" if c.get("enderClientFrequency") == s.get("enderFrequency") and c.get("enderSlot3") == "minecraft:diamondx7" and "Gui" in str(c.get("enderWindow")) else f"server freq {s.get('enderFrequency')} client freq {c.get('enderClientFrequency')} click {c.get('enderClick')} window {c.get('enderWindow')} slot3 {c.get('enderSlot3')}"
if s.get("chickenCatcher") is not None: # Chickens + Roost loaded: the client right-clicks a chicken (catcher, analyzer) and works a Roost window by clicks
    checks["chickenCatcher"] = "ok" if s.get("catcherGone") and (s.get("catcherItems") or 0) >= 1 else f"click {c.get('catcherClick')} gone {s.get('catcherGone')} items {s.get('catcherItems')} ({s.get('chickenCatcher')})"
    checks["chickenAnalyzer"] = "ok" if s.get("analysed") else f"click {c.get('analyzerClick')} analysed {s.get('analysed')} ({s.get('chickenAnalyzer')})"
    checks["roostWindowClicks"] = "ok" if "roost:chicken" in str(s.get("roostAfterClicks")) else f"window {c.get('roostWindow')} click {c.get('roostClick')} slots {c.get('roostSlots')} first {c.get('roostFirstSlot')} server roost: {s.get('roostAfterClicks')}"
    checks["roostProgress"] = "ok" if float(str(c.get("roostProgress")).replace("None", "0") or 0) > 0 else f"client progress {c.get('roostProgress')} server {s.get('roostHalfway')} slots {c.get('roostSlotsSeen')}"
    checks["roostTake"] = "ok" if (s.get("takenIron") or 0) > (s.get("ironBefore") or 0) else f"client slots {c.get('roostSlotsSeen')} after take {c.get('roostSlotsAfterTake')} server {s.get('roostAfterTake')}"
    checks["breedSeeds"] = "ok" if str(s.get("breedInLove", "")).startswith("seeds used 2,") else f"clicks {c.get('breedClick-1')} {c.get('breedClick1')} spawn {s.get('breedSpawn')} server {s.get('breedInLove')}"
    checks["breedInLove"] = "ok" if str(s.get("breedInLove", "")).endswith("true/true") else f"server {s.get('breedInLove')}"
    checks["breedBaby"] = "ok" if "chickens:whitechicken" in str(s.get("breedBaby")) else f"no baby chicken ({s.get('breedBaby')})"
    checks["breedLegs"] = "ok" if (c.get("legsSwung") or 0) > 9 * (c.get("legsStill") or 0) else f"ticks a walking animal's legs swung {c.get('legsSwung')}, stood still {c.get('legsStill')}"
if s.get("stateSent"): # World.setEntityState: the server's one-byte signals reached the client's own copies (a hurt chicken; Thaumcraft's bore told it digs)
    checks["entityStates"] = "ok" if c.get("stateHurt") and (s.get("stateSpawn") is None or str(c.get("stateBore")).endswith("true")) else f"sent {s.get('stateSent')} spawn {s.get('stateSpawn')} client hurt {c.get('stateHurt')} bore {c.get('stateBore')}"
if s.get("bcMarkerConnected") is not None: # BuildCraft by the client: a quarry placed on linked Land Marks drops them (lasers gone), the wrench turns an engine
    checks["bcQuarryMarkers"] = "ok" if s.get("bcMarkersLeft") == [] and str(c.get("bcClientMarkers")) in ("[]", "{}") else f"link {c.get('bcMarkerClick')} max {s.get('bcMarkerConnected')} place {c.get('bcQuarryPlace')} quarry {s.get('bcQuarry')} left {s.get('bcMarkersLeft')} client cache {c.get('bcClientMarkers')}"
    checks["bcWrench"] = "ok" if s.get("bcEngineBefore") != s.get("bcEngineAfter") and c.get("bcEngineClient") == s.get("bcEngineAfter") else f"click {c.get('bcWrenchClick')} server {s.get('bcEngineBefore')} -> {s.get('bcEngineAfter')} client {c.get('bcEngineClient')}"
if s.get("peGiven"): # ProjectE by the client: Gem of Eternal Density sneak/plain right-click, gem armour fall
    checks["densitySneak"] = "ok" if "Active:1b" in str(s.get("densityAfterSneak")) else f"sneak at use {s.get('densitySneakAtUse')} click {c.get('densitySneakClick')} nbt {s.get('densityAfterSneak')}"
    checks["densityWindow"] = "ok" if str(c.get("densityWindow")).endswith("GUIEternalDensity") else f"click {c.get('densityClick')} window {c.get('densityWindow')}"
    ar = c.get("armourTooltip") or []
    checks["armourToggleKey"] = "ok" if "StepAssist" not in str(s.get("armourBefore")) and "StepAssist:0b" in str(s.get("armourOn")) and "StepAssist:1b" in str(s.get("armourOff")) and (s.get("armourStepOff") or 0) >= 1.0 else f"presses {c.get('armourPresses')} before {s.get('armourBefore')} after 1st {s.get('armourOn')} after 2nd {s.get('armourOff')} step {s.get('armourStepOn')}/{s.get('armourStepOff')}"  # ProjectE: the first press on boots without the tag writes StepAssist=false (shown DISABLED), the second true
    if "hungryChest" in s: checks["hungryChestOpens"] = "ok" if str(s.get("hungryChest")) == "true LegacyMenu slots 63" else f"opened: {s.get('hungryChest')}"  # Thaumcraft's hungry chest: displayGUIChest opens vanilla's 27+36 slot window
    if c.get("tcRenderShapes"): checks["tcTesrBlocksInvisible"] = "ok" if "bellows INVISIBLE" in c["tcRenderShapes"] and "hungry_chest INVISIBLE" in c["tcRenderShapes"] else f"render shapes {c.get('tcRenderShapes')}"
    if "travellerFrom" in s: checks["travellerBootsStep"] = "ok" if (c.get("travellerStep") or 0) >= 1.0 else f"step height {c.get('travellerStep')}, walked {c.get('travellerWalked')} ticks"  # Thaumcraft: charged Traveller boots raise the client step height to 1 while the player walks forward
    checks["armourHint"] = "ok" if any("Step Assist" in l and "pe.key" not in l and "pe.gem" not in l and (c.get("armourKey") or "?") in l for l in ar) else f"key {c.get('armourKey')} tooltip {ar}"
    bar = {k[10:]: v for k, v in c.items() if k.startswith("armourBar_")} # special armour's points, by the boots worn
    checks["armourBar"] = "ok" if bar.get("item.pe_gem_armor_0", 0) >= 20 and 3 < bar.get("quantum_boots", 0) < 20 and bar.get("air", 0) == 0 else f"points shown {bar}"
    checks["gemBootsFov"] = "ok" if abs((c.get("gemFovMin") or 0) - 1.1) < 0.05 and abs((c.get("gemFovMax") or 9) - 1.1) < 0.05 else f"zoom {c.get('gemFovMin')}..{c.get('gemFovMax')}, want 1.1"
    checks["torchPlaced"] = "ok" if str(s.get("torchStanding")).endswith("interdiction_torch 5") and str(s.get("torchWall")).endswith("interdiction_torch 4") else f"standing {s.get('torchStanding')} wall {s.get('torchWall')}"
    landed = lambda n, h: s.get(n + "End") is not None and s[n + "End"] < 205 and s.get(n + "From", 0) > 200 + h - 2
    checks["gemArmourFall"] = "ok" if landed("gemFull", 60) and s.get("gemFullMinHealth") == 20.0 and s.get("gemFullFallDistance", 99) < 1 and landed("gemBoots", 40) and s.get("gemBootsMinHealth") == 20.0 and s.get("gemBootsFallDistance", 99) < 1 and (s.get("bareMinHealth") or 20) < 20 else f"full set {s.get('gemFullFrom')}->{s.get('gemFullEnd')} min health {s.get('gemFullMinHealth')}; boots {s.get('gemBootsFrom')}->{s.get('gemBootsEnd')} min {s.get('gemBootsMinHealth')}; fall distance left {s.get('gemFullFallDistance')}/{s.get('gemBootsFallDistance')}; no armour min {s.get('bareMinHealth')} (must be under 20)"
    checks["quantumFall"] = "ok" if landed("quantum", 15) and s.get("quantumMinHealth") == 20.0 and s.get("quantumFallCharge", 1e7) < 1e7 else f"{s.get('quantumFrom')}->{s.get('quantumEnd')} min health {s.get('quantumMinHealth')} charge {s.get('quantumFallCharge')} (fall sounds heard: {c.get('quantumSounds')})"
if s.get("pgGiven"): # Portal Gun: the client's mouse buttons fire it (iChunUtil polls Mouse.isButtonDown), a portal on each wall, paired
    checks["portalSeeThrough"] = "ok" if (c.get("pgViews") or 0) >= 1 else f"views drawn {c.get('pgViews')} (want >= 1 facing a paired portal; screenshot shows the gold block through the orange ring)"
    ve = [int(n) for n in str(c.get("pgViewEntities") or "0 0").split()]
    checks["portalViewEntities"] = "ok" if ve[0] >= 2 and ve[1] >= 1 else f"entities and block entities drawn through the portal: {c.get('pgViewEntities')} (want >= 2 and >= 1: the player, the cow, the chest)"
    sent = str(s.get("pgSentX", "")).split()
    seen = str(c.get("pgSentClient", ""))
    checks["portalVanilla"] = "ok" if len(sent) == 6 and float(sent[1]) > 7 and float(sent[3]) > 7 and sent[5] == "3" and "cow 1" in seen and "item 1" in seen else f"server {s.get('pgSentX')} client {seen} (both must be by the orange portal, x > 7)"
    checks["portalGunWalk"] = "ok" if float(c.get("pgWalkFrom") or 99) < 4 and c.get("pgWalk") and float(s.get("pgWalkServer", 0)) > 7 else f"from {c.get('pgWalkFrom')} client {c.get('pgWalk')} ended {c.get('pgWalkEnd')} server x {s.get('pgWalkServer')} (walking west into the blue portal must come out by the orange one, x > 7)"
    checks["portalGunSounds"] = "ok" if all(n in str(c.get("pgSounds")) for n in ("fire", "portal_open", "portal_enter")) else f"heard {c.get('pgSounds')}"
    if "pgKept" in s: checks["portalsKept"] = "ok" if s["pgKept"] is True else f"last run's portals after the reload: {s.get('pgKeptPortals')}, not paired"
    zi, zo = [str(c.get(k) or "0/0").split("/") for k in ("pgZoomIn", "pgZoomOut")]
    ze = str(c.get("pgZoomEnd") or "true 0").split() # zoom switched off, but a tick passed without a frame: the mod restores the fov only in a frame of one certain tick
    slow = ze[0] == "false" and int(ze[1]) > 0
    checks["portalGunZoom"] = "ok" if 0 < float(zi[0]) < float(zi[1]) * 0.2 and (float(zo[0]) == 0 or slow) else f"zoom flag and ticks without a frame {ze}, fov override/option zoomed {c.get('pgZoomIn')} after {c.get('pgZoomOut')} (want ~10% of the option, then 0)"
    checks["portalGunIndicator"] = "ok" if "ffffffff" not in str(c.get("pgIndicator")) and "true/true" in str(c.get("pgIndicator")) else f"indicator {c.get('pgIndicator')} (want both colours and both portals placed)"
    checks["portalGunFire"] = "ok" if s.get("pgPaired") is True else f"presses {c.get('pgPress0')} / {c.get('pgPress1')} portals {s.get('pgPortals')} paired {s.get('pgPaired')}"
if "fightCrawler" in s: # a real client's fight: its hit with a mod's sword lands and wears it; a mod's mob finds and bites the player
    w = str(s.get("fightWear", "0 0")).split()
    checks["fightHit"] = "ok" if (s.get("fightZombie") or 20) < 17 and int(w[-1]) > int(w[0]) else f"click {c.get('fightClick')} zombie health {s.get('fightZombie')} wear {w}"
    checks["fightBitten"] = "ok" if (s.get("fightHealth") or 20) < 20 and (c.get("fightSeen") or 20) < 20 else f"server health {s.get('fightHealth')} client {c.get('fightSeen')} crawler's target {s.get('fightTarget')}"
if "fightSlime" in s: # Tinkers' blue slime, size 2 (a box of 1.02), hurts by touch: 2 damage
    checks["fightSlime"] = "ok" if (s.get("fightSlimeHealth") or 20) < 20 and (c.get("fightSlimeSeenHealth") or 20) < 20 and c.get("fightSlimeSeen") == "2 1.02" else f"spawned {s.get('fightSlime')} server health {s.get('fightSlimeHealth')} at {s.get('fightSlimeTick')} slime from the player {s.get('fightSlimePath')} client health {c.get('fightSlimeSeenHealth')} size and width {c.get('fightSlimeSeen')} (want 2 1.02)"
if "machineEnd" in s or "machineServerenchanter" in s: # the Aether's machines by a real client, its set bonus and Sun Altar
    fields = lambda k: str(c.get("machineSeen" + k, "")).split()
    windows = {"enchanter": "GuiEnchanter", "freezer": "GuiFreezer", "incubator": "GuiIncubator"}
    bad = [f"{k}: window {c.get('machineWindow' + k)} server {s.get('machineServer' + k)} client {c.get('machineSeen' + k)}" for k, w in windows.items()
           if not (str(c.get("machineWindow" + k)).endswith(w) and fields(k) and fields(k)[0].isdigit() and int(fields(k)[0]) > 0 and int(fields(k)[-1]) > 0)]
    checks["aetherMachineWindows"] = "ok" if not bad else "; ".join(bad)
    end = str(s.get("machineEnd"))
    checks["aetherMachineOutputs"] = "ok" if all(w in end for w in ("freezer [empty, ", "aercloudx1]", "moas 1", "pickaxe taken true")) else end
    checks["aetherMachineGravitite"] = "ok" if 0.5 < (c.get("machinePlainJump") or 0) < 2 and (c.get("machineSetJump") or 0) > 3 and (s.get("machineFallHealth") or 0) >= 20 else f"gloves {s.get('machineGloves')} jump plain {c.get('machinePlainJump')} with the set {c.get('machineSetJump')} health after {s.get('machineFallHealth')}"
    a, b = s.get("machineSunBefore"), s.get("machineSunAfter")
    checks["aetherMachineSunAltar"] = "ok" if a is not None and b is not None and 17500 < b < 19500 and not 17500 < a < 19500 else f"screen {c.get('machineSunScreen')} time {a} -> {b}"
if "machinePig_valkyrie_pickaxe" in s: # reach, set bonuses and the bed, in the same part
    def n(d, k): v = d.get(k); return float(v) if v is not None else -1.0
    pig = [n(s, "machinePig_" + k) for k in ("valkyrie_pickaxe", "iron_pickaxe", "valkyrie_lance")]
    gone = [s.get("machineBlockGone_" + k) for k in ("valkyrie_pickaxe", "iron_pickaxe")]
    checks["aetherMachineReach"] = "ok" if 0 <= pig[0] < 10 and pig[1] == 10 and 0 <= pig[2] < 10 and gone == [True, False] else f"pig health pickaxe/iron/lance {pig}, block gone {gone}, aim {[c.get('machineReachAim' + str(k)) for k in range(3)]}"
    o = [n(s, "machineObsidianLoss0"), n(s, "machineObsidianLoss1")]
    checks["aetherMachineObsidianSet"] = "ok" if o == [8, 4] else f"damage from 8 without/with {o}"
    fire = [n(s, "machineFireLoss0"), n(s, "machineFireLoss1"), n(s, "machineFireTicks0"), n(s, "machineFireTicks1")]
    lava = [n(c, "machineLavaWalk0"), n(c, "machineLavaWalk1")]
    checks["aetherMachinePhoenixSet"] = "ok" if fire[0] > 0 and fire[1] == 0 and fire[2] > 0 and fire[3] <= 0 and lava[1] > lava[0] + 0.3 and n(s, "machinePhoenixBootsWet") > 0 else f"fire loss {fire[:2]} ticks {fire[2:]} lava walk {lava} boots wear in water {s.get('machinePhoenixBootsWet')}"
    water = [n(c, "machineWaterWalk0"), n(c, "machineWaterWalk1")]
    checks["aetherMachineNeptuneSet"] = "ok" if water[1] > water[0] + 0.5 > 0.5 else f"water walk without/with {water}, channel all water {s.get('machineWaterClear0')} {s.get('machineWaterClear1')}"
    up = [n(c, "machineFlight0"), n(c, "machineFlight1")]
    fall = [n(s, "machineValkyrieFallLoss0"), n(s, "machineValkyrieFallLoss1")]
    checks["aetherMachineValkyrieSet"] = "ok" if 0 < up[0] < 2 and up[1] > 4 and fall[0] > 0 and fall[1] == 0 else f"rose {up}, fall damage {fall}"
    checks["aetherMachineBed"] = "ok" if s.get("machineBedSleeping") is True and c.get("machineBedClientSleeping") is True and c.get("machineBedClientAwake") is True and str(s.get("machineBedMorning")).startswith("true") and str(s.get("machineBedMorning")).endswith("spawn true") else f"asleep server {s.get('machineBedSleeping')} client {c.get('machineBedClientSleeping')}, after {s.get('machineBedMorning')}"
if "labelLeft" in s: # drawn on what is looked at: a jar's aspect through goggles, ProjectE's preview, an item's aspects in its tooltip
    checks["labelJar"] = "ok" if s["labelLeft"] == "0" and "37" in (c.get("labelJar") or []) else f"left over {s['labelLeft']}, words on the jar {c.get('labelJar')}"
    checks["labelPreview"] = "ok" if (c.get("labelPreview") or 0) >= 6 else f"quads over the cobblestone {c.get('labelPreview')}"
    checks["labelTooltip"] = "ok" if re.search(r"\d", str(c.get("labelTooltip"))) else f"amounts in the tooltip {c.get('labelTooltip')}"
    checks["labelHopper"] = "ok" if c.get("labelHopper") == "GuiWoodenHopper 37 slots, first at 80 with 3" else f"Tinkers' wooden hopper window: {c.get('labelHopper')}"
    hung = c.get("labelSpawned") or []
    checks["labelSpawnData"] = "ok" if any(h.startswith("ARDITE south Diamond Sword") for h in hung) and any(h.startswith("CLEAR south Golden Apple") for h in hung) and any(h.startswith("arrow showcase,") for h in hung) and all("1 items" in h for h in hung) else f"frames and arrow as the client has them: {hung}"
placed = {k: v for k, v in s.items() if k.startswith("labelCrumbs_")}
if placed: # pipes, chests and machines make their own crumbs when hit and broken
    # not asked of the chest when hit (its renderer draws it, and the game then makes none) nor of IC2's generator when broken (as in 1.12.2, only its cables and the like)
    want = {"enderstorage:ender_storage": (0, 1), "ic2:te": (1, 0)}
    few = {i: c.get("labelCrumbs_" + b) for i, b in placed.items() if any(g < w for g, w in zip(c.get("labelCrumbs_" + b) or (-1, -1), want.get(b, (1, 1))))}
    checks["labelCrumbs"] = "ok" if not few else f"own crumbs [hit, broken] by item: {few} of {placed}"
if s.get("labelFogIn"): # IC2's coolant, over the player's eyes, has a fog of its own
    checks["labelFluidFog"] = "ok" if c.get("labelFogBefore") == 0 and (c.get("labelFog") or 0) > 0 else f"fog density in {s['labelFogIn']}: {c.get('labelFog')}, before {c.get('labelFogBefore')}"
if c.get("labelDressed"): # what mobs hold and wear, their arm swings, and armour with a shape of its own
    d = c["labelDressed"]
    suited = lambda mob, texture: texture in str(d.get(mob))
    checks["labelDressed"] = "ok" if suited("EntityCultistKnight", "cultist_plate_armor") and not str(d.get("EntityCultistKnight")).endswith("items 0") and suited("EntityCultistCleric", "cultist_robe_armor") and str(d.get("EntityPech")).endswith("items 1") and suited("EntityMindSpider", "spider.png") and suited("EntityMindSpider", "spider_eyes.png") else f"drawn on the client: {d}"
    checks["labelSwings"] = "ok" if c.get("labelSwing") == "EntityCultistKnight" else f"arms seen swinging: {c.get('labelSwing')}"
    own = c.get("labelArmour") or {}
    checks["labelArmourShapes"] = "ok" if len(own) >= 3 and all(own.values()) else f"armour in the mods' own models: {own}, no such items: {s.get('labelNoArmour')}"
if "jeiBenchOpened" in s: # JEI's "+" pressed while JEI's own screen covers the mod's window
    checks["jeiPlus"] = "ok" if "Recipes" in str(c.get("jeiScreen")) and c.get("jeiTransfer") == "null" and s.get("jeiPlanksInGrid") == 2 else f"window {c.get('jeiWindow')} then {c.get('jeiScreen')}, + gave {c.get('jeiTransfer')}, planks in the grid {s.get('jeiPlanksInGrid')}"
if "jeiStonePlanks" in s: # JEI's "+" in ProjectE's philosopher's stone window (a slot-range transfer handler)
    checks["jeiStone"] = "ok" if c.get("jeiStoneTransfer") == "null" and s.get("jeiStonePlanks") == 2 else f"window {s.get('jeiStoneWindow')}, + gave {c.get('jeiStoneTransfer')}, planks in the grid {s.get('jeiStonePlanks')}"
if c.get("jeiCounts") and "tconstruct.smeltery" in c["jeiCounts"]: # Tinkers' plugin used to stop halfway: its categories were empty
    empty = [k for k in ("tconstruct.smeltery", "tconstruct.alloy", "tconstruct.casting_table", "tconstruct.dryingrack") if not c["jeiCounts"].get(k)]
    checks["jeiTinkers"] = "ok" if not empty else f"no recipes in {empty}"
if "bossDungeon" in s: # the Aether's bosses by a real client, in a dungeon its generator made
    checks["bossSlider"] = "ok" if s.get("bossHit") and s.get("bossOpened") else f"slider {s.get('bossSlider')} hit {s.get('bossHit')}"
    checks["bossBar"] = "ok" if c.get("bossBar") and c.get("bossBarShot") else f"client focused boss {c.get('bossBar')}"
    checks["bossKey"] = "ok" if s.get("bossKey") else f"keys {s.get('bossKey')}"
    checks["bossQueen"] = "ok" if s.get("bossQueen") == "ready true, medals left 0" else f"server {s.get('bossQueen')} client dialogue {c.get('bossDialogue')}"
    checks["bossChest"] = "ok" if s.get("bossChest") == "window true, keys left 0" and c.get("bossChestWindow") else f"server {s.get('bossChest')} client window {c.get('bossChestWindow')}"
    checks["bossDespawn"] = "ok" if s.get("bossDespawn") == "gone [EntityZephyr EntityAechorPlant] kept [near named EntityChickensChicken EntityMoa EntityPhyg]" and s.get("bossNameTag") == "Breezy, tags left 0" else f"{s.get('bossDespawn')} name tag {s.get('bossNameTag')}"
    mobs = {k.split(" ", 1)[1]: v for k, v in s.items() if k.startswith("bossMob ")} # each hostile mob does something to a real player
    checks["bossMobs"] = "ok" if len(mobs) == 7 and not any(str(v).startswith("nothing") for v in mobs.values()) else f"{mobs}"
if "lordQueenThere" in s or "lordQueen" in s: # the Aether's Queen and Sun Spirit beaten by a real client in their generated temples
    blind = sorted({line.split(" failed (logged once)")[0].split(".")[-1] for line in open(sys.argv[3].replace("mp-server", "mp-client"), errors="replace") if "legacy entity renderer com.gildedgames" in line})
    checks["lordDrawn"] = "ok" if not blind else f"invisible, their renderer threw: {blind}"
    checks["lordPictures"] = "ok" if all(c.get(k) for k in ("lordSliderShot", "lordQueenShot", "lordSpiritShot")) else f"slider {c.get('lordSliderShot')} queen {c.get('lordQueenShot')} spirit {c.get('lordSpiritShot')}"
    checks["lordQueen"] = "ok" if str(s.get("lordQueen", "")).startswith("beaten") and s.get("lordQueenOpened") and str(s.get("lordQueen", "")).endswith("silver keys 1") and s.get("lordQueenHit") and c.get("lordQueenBar") else f"{s.get('lordQueen')} hit {s.get('lordQueenHit')} bar {c.get('lordQueenBar')} dialogue {c.get('bossDialogue')}"
    sky = [c.get("lordSkyBefore"), c.get("lordSkyAfter"), c.get("lordSkyLater")]
    checks["lordSpirit"] = "ok" if "gold keys 1, eternal day false" in str(s.get("lordSpirit", "")) and s.get("lordSpiritOpened") and c.get("lordSpiritBar") and None not in sky and sky[0] != sky[1] != sky[2] else f"{s.get('lordSpirit')} talked {s.get('lordSpiritTalked')} ice hits {c.get('lordIceHits')} bar {c.get('lordSpiritBar')} sky {sky}"
if "aetherIn" in s: # its mobs move by themselves near a player: the Zephyr flies, some animal wanders
    went = {k: [float(x.split()[0]) for x in v.split(", ")] for k, v in (s.get("aetherMoved") or {}).items()}
    checks["aetherMobsMove"] = "ok" if max(went.get("zephyr", [0])) > 2 and sum(d > 1 for k, v in went.items() if k != "zephyr" for d in v) >= 2 else f"{s.get('aetherMoved')}"
    seen = c.get("aetherSeenMoved") or {} # and on the player's own screen
    checks["aetherMobsSeenMoving"] = "ok" if all(seen.get(k, 0) > 1 for k, v in went.items() if any(float(x) > 3 for x in v)) and len(seen) > 1 else f"screen {seen} server {s.get('aetherMoved')}"
if "aetherPortalBuilt" in s: # the Aether: its portal sends a real player in and back (D22 teleporting)
    checks["aetherPortal"] = "ok" if s.get("aetherIn") and str(s.get("aetherBack", "")).split(" ")[0].isdigit() and c.get("aetherClient") else f"portal {s.get('aetherPortalBuilt')} in {s.get('aetherIn')} portal there {s.get('aetherPortalThere')} shape {s.get('aetherPortalShape')} trace {s.get('aetherTrace')} step in {s.get('aetherStepIn')} back {s.get('aetherBack')} client saw {c.get('aetherClient')}"
    checks["aetherMob"] = "ok" if "renderer none" not in str(c.get("aetherMobSeen", "renderer none")) else f"server {s.get('aetherMob')} client {c.get('aetherMobSeen')}"
    if not str(s.get("aetherSaved", "")).startswith("first run"): checks["aetherSaved"] = "ok" if str(s.get("aetherSaved", "")).startswith("ok") else f"after restart: {s.get('aetherSaved')}"
    checks["aetherEvents"] = "ok" if s.get("aetherEvents") == "0>4 4>0 0>4 4>0" else f"dimension changes told to mods: {s.get('aetherEvents')} (want each trip once: 0>4 4>0 0>4 4>0)"
    checks["aetherFall"] = "ok" if str(s.get("aetherFall", "")).split(" ")[0].isdigit() else f"start {s.get('aetherFallStart')} fall {s.get('aetherFall')} trace {s.get('aetherFallTrace')}"
if "apMaxBefore" in s: # the Aether's player side: accessories by key and click, a life shard, riding a Phyg, a parachute, death
    ride, jump = s.get("apRode") or 0, s.get("apJumped") or 0
    checks["apKey"] = "ok" if c.get("apKeyScreen") == "GuiAccessories" and c.get("apKeyClosed") == "none" else f"key {c.get('apKey')} gave {c.get('apKeyScreen')}, again {c.get('apKeyClosed')}"
    checks["apButton"] = "ok" if c.get("apButtonScreen") == "GuiAccessories" else f"inventory {c.get('apInventory')} button gave {c.get('apButtonScreen')}"
    checks["apEquip"] = "ok" if "0=aether_legacy:zanite_pendant" in str(s.get("apWorn")) and "0=aether_legacy:zanite_pendant" in str(c.get("apClientWorn")) else f"server {s.get('apWorn')} client {c.get('apClientWorn')}"
    checks["apShard"] = "ok" if s.get("apMaxAfter") == (s.get("apMaxBefore") or 0) + 2 and c.get("apClientMax") == s.get("apMaxAfter") else f"max health {s.get('apMaxBefore')} to {s.get('apMaxAfter')}, client {c.get('apClientMax')}"
    checks["apMount"] = "ok" if s.get("apRiding") == "ok" and s.get("apDismounted") == "ok" else f"server {s.get('apRiding')} client {c.get('apClientRiding')} dismount {s.get('apDismounted')}"
    checks["apMountAdvancement"] = "ok" if s.get("apMountAdvancement") == "done" else str(s.get("apMountAdvancement"))
    checks["apRide"] = "ok" if ride > 3 and jump > 0.6 else f"moved {ride} blocks, rose {jump}"
    landed = str(s.get("apLanded", "0")).split()  # a free fall of 70 blocks lands about tick 457, under the parachute well after 520; it wears once per opening (a packet late can open it again), not every tick
    checks["apParachute"] = "ok" if int(landed[0]) > 520 and landed[-1] in ("0", "1", "2", "3") and (c.get("apClientParachutes") or 0) >= 1 and f"health {s.get('apMaxAfter')}/" in str(s.get("apLanded")) else f"landed {s.get('apLanded')}"
    checks["apDeath"] = "ok" if "zanite_pendant" in str(s.get("apDropped")) and str(s.get("apAfterDeath")) == f"shards 1 max {s.get('apMaxAfter')}" else f"before {s.get('apBeforeDeath')} dropped {s.get('apDropped')} after {s.get('apAfterDeath')}"
    for k, name in (("apMoa", "Moa"), ("apCow", "Cow")):
        rose, rebounds = c.get(k + "Rose") or 0, c.get(k + "Rebounds") or 0
        checks[k] = "ok" if s.get(k + "Riding") == "ok" and rose > 2 and (k == "apCow" or rebounds >= 2) and s.get(k + "Down") == "ok" and c.get(k + "ClientDown") == "ok" else f"{name}: on {s.get(k + 'Riding')} ({c.get(k + 'Client')}), rose {rose}, jumps in the air {rebounds}, off {s.get(k + 'Down')} client {c.get(k + 'ClientDown')}"
    # a free fall takes 32 ticks from 30 blocks (up to -1.5 a tick there), 19 from 12, 14 from 8
    checks["apBunnyFall"] = "ok" if s.get("apFallBunny") == "ok" and (s.get("apBunnyFall") or 0) >= 38 and s.get("apBunnyFallHealth") == "ok" and (s.get("apPuffFall") or 0) >= 45 and s.get("apPuffFallHealth") == "ok" else f"carried {s.get('apFallBunny')}, 30 blocks in {s.get('apBunnyFall')} ticks health {s.get('apBunnyFallHealth')} fastest {c.get('apBunnySpeed')}, holding jump 8 blocks in {s.get('apPuffFall')} health {s.get('apPuffFallHealth')} fastest {c.get('apPuffSpeed')}"
    checks["apCapeFall"] = "ok" if (s.get("apCapeFall") or 0) >= 40 and (c.get("apCapeSpeed") or -9) > -0.35 and s.get("apCapeFallHealth") == "ok" else f"valkyrie cape: 12 blocks in {s.get('apCapeFall')} ticks, fastest {c.get('apCapeSpeed')}, health {s.get('apCapeFallHealth')}"
    checks["apCapeStep"] = "ok" if (c.get("apStep") or 0) >= 1 else f"agility cape step {c.get('apStep')}"
    checks["apCreativeButton"] = "ok" if c.get("apCreativeButton") == "GuiAccessories" and c.get("apCreativeInventory") == "open" and c.get("apCreativeOtherClick") == "CreativeModeInventoryScreen" else f"inventory tab gave {c.get('apCreativeButton')}, another tab {c.get('apCreativeOtherClick')}"
    checks["apParachuteDrawn"] = "ok" if (c.get("apClientParachutes") or 0) >= 1 else f"parachutes on the client: {c.get('apClientParachutes')}"
    checks["apLoreText"] = "ok" if (c.get("apLoreFound") or 0) > 150 and c.get("apLoreMissing") == "" and c.get("apLoreSlot") == "golden_parachute" and c.get("apLoreSeen") is True else f"{c.get('apLoreFound')} items have lore, none for: {c.get('apLoreMissing')}; in the book's slot {c.get('apLoreSlot')}, book sees it {c.get('apLoreSeen')}"
    checks["apEnter"] = "ok" if all(w in str(s.get("apEntered")) for w in ("done in", "golden_parachute", "lore_book")) else str(s.get("apEntered"))
    checks["apLoreBook"] = "ok" if "Lore" in str(c.get("apBookScreen")) else f"screen {c.get('apBookScreen')} at {c.get('apBookAt')}"
    checks["apBunny"] = "ok" if s.get("apBunny") == "ok" and s.get("apBunnyDown") == "ok" and c.get("apClientBunny") == "[aerbunny]" and c.get("apClientBunnyDown") == 0 else f"server {s.get('apBunny')} then {s.get('apBunnyDown')}, client carried {c.get('apClientBunny')} then {c.get('apClientBunnyDown')}"
if "mocStart" in s: # Mo' Creatures: tame, name, chest, ride, pet amulet, lead
    checks["mocTame"] = "ok" if s.get("mocTamed") == "true, medallions left 0" else f"{s['mocStart']}, tamed {s.get('mocTamed')}, click {c.get('mocTameClick')}"
    checks["mocNamingWindow"] = "ok" if c.get("mocNaming") == "MoCGUIEntityNamer" else f"window {c.get('mocNaming')}"
    checks["mocNamingClosed"] = "ok" if c.get("mocNaming") == "MoCGUIEntityNamer" and c.get("mocNamingAfter") == "none" else f"after Enter {c.get('mocNamingAfter')}"
    checks["mocName"] = "ok" if s.get("mocName") == "Leo" else f"name on the server {s.get('mocName')!r}"
    checks["mocChestWindow"] = "ok" if str(c.get("mocChestWindow")).endswith("GuiChest 18 slots") else f"window {c.get('mocChestWindow')}, click {c.get('mocChestClick')}"
    checks["mocChestKeeps"] = "ok" if s.get("mocChest") == "3 minecraft:diamond, 0 with the player, window closed" else f"server {s.get('mocChest')}, client {c.get('mocChestClient')}"
    checks["mocMount"] = "ok" if s.get("mocRiding") == "ok" and c.get("mocClientRiding") not in (None, "null") else f"server {s.get('mocRiding')} client {c.get('mocClientRiding')} click {c.get('mocMountClick')}"
    checks["mocSteer"] = "ok" if (s.get("mocMoved") or 0) > 2 else f"moved {s.get('mocMoved')} blocks"
    checks["mocDismount"] = "ok" if s.get("mocRiding") == "ok" and s.get("mocDown") == "ok" else str(s.get("mocDown"))
    checks["mocAmuletCatch"] = "ok" if s.get("mocCaught") == "0 lions, 0 empty, 1 full" else f"{s.get('mocCaught')}, click {c.get('mocCatchClick')}"
    checks["mocAmuletRelease"] = "ok" if s.get("mocCaught") == "0 lions, 0 empty, 1 full" and s.get("mocReleased") == "1 lions, 1 empty, 0 full" else f"{s.get('mocReleased')}, click {c.get('mocReleaseClick')}"
    checks["mocLead"] = "ok" if s.get("mocLead") == "ok, leads left 0" and c.get("mocLeadClient") == "ok" else f"server {s.get('mocLead')} client {c.get('mocLeadClient')} click {c.get('mocLeadClick')}"
    checks["mocLeadPull"] = "ok" if s.get("mocLead", "").startswith("ok") and 0 < (s.get("mocLeadPull") or 0) < 7.5 else f"{s.get('mocLeadPull')} blocks away, 9 at first"
    checks["mocLeadOff"] = "ok" if s.get("mocLead", "").startswith("ok") and s.get("mocLeadOff") == "ok, leads 1" else f"{s.get('mocLeadOff')}, click {c.get('mocLeadOffClick')}"
    checks["mocLair"] = "ok" if str(s.get("mocLair")).startswith("legacybridge:wyvern_lair on minecraft:quartz") and str(c.get("mocLairClient")) == "legacybridge:wyvern_lair, window none" else f"server {s.get('mocLair')}, client {c.get('mocLairClient')}, click {c.get('mocStaff520')}"
    checks["mocHome"] = "ok" if str(s.get("mocLair")).startswith("legacybridge:wyvern") and re.fullmatch(r"minecraft:overworld, [0-3] blocks from where it left, staff wear 2", str(s.get("mocHome"))) else f"{s.get('mocHome')}, click {c.get('mocStaff660')}"
checks["worldsReleased"] = "ok" if c.get("legacyWorlds") == 1 else f"the client holds {c.get('legacyWorlds')} legacy worlds, one level is loaded"
checks["packRescan"] = "ok" if c.get("packRescan") == "kept" else f"assets {c.get('packRescan')} in {c.get('packRescanMs')} ms"
checks["tooltipEU"] = "ok" if any(" EU" in l for l in c.get("batteryTooltip") or []) else f"battery tooltip {c.get('batteryTooltip')}"
rt = str(c.get("renderTick")).split()
checks["renderClock"] = "ok" if c.get("renderTickStale", 99) <= 1 else f"{c.get('renderTickStale')} frames drawn with another frame's partial tick; {c.get('renderTick')}"
checks["renderTick"] = "ok" if len(rt) >= 7 and rt[0].split("/")[0] != "0" and rt[0].split("/")[1] != "0" and abs(float(rt[2]) - float(rt[6].split("/")[0])) < 0.01 and abs(float(rt[4]) - float(rt[6].split("/")[1])) < 1e-3 else f"renderTick {c.get('renderTick')} (want START/END counts > 0, fov and mouse = the real options)"
checks["jetpack"] = "ok" if (c.get("jetpackRise") or 0) > 2 else f"rise {c.get('jetpackRise')} chest {c.get('jetpackChest')}"
jei = c.get("jei") or {}
checks["jei"] = "ok" if jei.get("macerator", 0) > 0 and jei.get("crafting (legacy)", 0) > 0 else f"jei={jei}"
if c.get("jeiCopper"): checks["jeiHidesDuplicates"] = "ok" if "minecraft:copper_ingot" in c["jeiCopper"] and "ic2:ingot" not in c["jeiCopper"] and "ic2:dust" in c["jeiCopper"] else f"JEI shows copper {c.get('jeiCopper')}" # UniDict: only the main ingot is listed; the only dust stays
if s.get("quarry") and "skipped" not in str((s.get("quarry") or {}).get("note", "")): # BuildCraft loaded: its own JEI plugin's categories (distiller, assembly table, ...)
    bc = {k: v for k, v in jei.items() if k.startswith("buildcraft")}
    checks["buildcraftJei"] = "ok" if len([v for v in bc.values() if v > 0]) >= 2 else f"buildcraft categories {bc}"
sq, cq = s.get("quarry") or {}, c.get("quarry") or {}
skipped = "skipped" in str(sq.get("note", ""))
checks["quarry"] = "ok" if sq.get("status") == "ok" and (skipped or (cq.get("frames", 0) > 0 and cq.get("currentTask") not in (None, "null") and cq.get("drillPos") not in (None, "null"))) else f"server {str(sq)[:200]} client {cq}"
if any(k.startswith("ob:") for k in s): # OpenBlocks: the server and the client each say ok
    for n in "window_vacuum_hopper window_block_placer window_item_dropper window_auto_anvil window_auto_enchantment_table window_xp_bottler window_paint_mixer window_sprinkler window_projector window_donation_station window_drawing_table window_big_button xpDrain healer elevatorUp elevatorDown graveMade graveItemsBack bagSleeps bagWakes gliderFlies craneMagnet craneGrabs cannonShoots xpShower".split():
        a, b = s.get("ob:" + n), c.get("ob:" + n)
        ok = a == b == "ok"
        checks["ob" + n[0].upper() + n[1:]] = "ok" if ok else f"server {a}, client {b}"
if any(k.startswith("bones:") for k in s): # the ChickenBones set, the same way
    for n in "itemPlaced itemFilter itemSetting itemsMove fluidsMove gridPlaced gridTakenBack gridCrafts loaderPlaced loaderRadius loaderShape spotPlaced loaderReleases wirelessPlaced frequencies unlit leverLights leverOff jammerPlaced remoteFrequency remoteLights remoteOff snifferWindow triangulatorWindow triangulatorIcon sawCuts coversPlaced breakOne glowingPart mapLand rejoinParts rejoinFilter rejoinFrequencyWindow spotReleases".split():
        a, b = s.get("bones:" + n), c.get("bones:" + n)
        if n in ("snifferWindow", "triangulatorWindow", "triangulatorIcon", "rejoinFilter", "rejoinFrequencyWindow"): a = "ok" # a window: the client's own
        checks["bones" + n[0].upper() + n[1:]] = "ok" if a == b == "ok" else f"server {a}, client {b}"
if any(k.startswith("lp:") for k in s): # Logistics Pipes: what the server saw, and what the client's windows showed
    for n in "placed powered moduleIn upgradeIn filterSet sideTaken supplierSet extracted supplied ordered received crafted remoteOrdered rejoinSettings supplierTaken rejoinSupplied rejoinOrdered brokeBack".split():
        checks["lp" + n[0].upper() + n[1:]] = "ok" if s.get("lp:" + n) == "ok" else f"server {s.get('lp:' + n)}; steps {c.get('lpSteps')}"
    for n in "turned sidePicked filterShown supplierShown recipeImported arrived rejoinFilter rejoinSupplier brokeGot".split():
        checks["lpSees" + n[0].upper() + n[1:]] = "ok" if c.get("lp:" + n) == "ok" else f"client {c.get('lp:' + n)}; steps {c.get('lpSteps')}"
    checks["lpSteps"] = "ok" if str(c.get("lpSteps")).endswith("skipped []") else f"{c.get('lpSteps')}"
stopped = [line.split("legacy tile entity ")[-1][:160] for line in open(sys.argv[3], errors="replace") if "failed to tick; it stops" in line]
if stopped: checks["machinesKeepRunning"] = str(stopped) # it stops for good
import os
checks["clientExits"] = "ok" if not os.environ.get("LEFT") else "the closed game was still running after 40 s"
if s.get("mystStarted"): # Mystcraft by the client: the binder's window, a void Age by its book, home by a linking book
    book = str(s.get("mystBook"))
    checks["mystBook"] = "ok" if 'DisplayName:"Trip"' in book and "terrainvoid" in book and "Generate Platform" in book else f"binder click {c.get('mystBinderClick')} steps {c.get('mystSteps')} book {s.get('mystBook')}"
    # stone: the block the mod puts under an arrival in mid-air; cobblestone: the platform its generator lays there, sometimes a moment later
    checks["mystArrive"] = "ok" if re.fullmatch("on minecraft:(cobble)?stone, void true, health full", str(s.get("mystArrived"))) and re.fullmatch("on minecraft:(cobble)?stone, alive true", str(c.get("mystClientArrived"))) and not s.get("mystDied") else f"server {s.get('mystArrived')} client {c.get('mystClientArrived')} died {s.get('mystDied')} steps {c.get('mystSteps')}"
    checks["mystShift"] = "ok" if c.get("mystShift") else f"a shift-click left no book in the bag; steps {c.get('mystSteps')}"
    checks["mystTerrain"] = "ok" if s.get("mystTerrain") == "[mystcraft:terrainvoid]" else f"{s.get('mystTerrain')}"
    checks["mystUnstable"] = "ok" if s.get("mystUnstable") and c.get("mystClientUnstable") and not s.get("mystDied") else f"score {s.get('mystScore')} server {s.get('mystUnstable')} client {c.get('mystClientUnstable')} died {s.get('mystDied')} steps {c.get('mystSteps')}"
    checks["mystReturn"] = "ok" if str(s.get("mystBack")) == "minecraft:overworld home" and c.get("mystClientBack") == "minecraft:overworld" else f"server {s.get('mystBack')} client {c.get('mystClientBack')} steps {c.get('mystSteps')}"
errs = {k: v for d in (s, c) for k, v in d.items() if k.startswith("error@") or k == "missing"}
if errs: checks["errors"] = str(errs)[:400]
if sys.argv[4]: # some parts only: judge theirs, and name what was left out
    PART = {"chicken": "chickens", "roost": "chickens", "breed": "chickens", "entityStates": "chickens", "bc": "buildcraft", "density": "projecte", "armour": "projecte", "hungryChest": "projecte",
            "tcTesr": "projecte", "traveller": "projecte", "gem": "projecte", "torch": "projecte", "quantum": "projecte", "portal": "portalgun", "fight": "combat", "jeiPlus": "jei", "jeiStone": "jei", "jeiTinkers": "jei", "aetherMachine": "aetherMachines", "aether": "aether", "boss": "aetherBoss", "lord": "aetherLords", "ap": "aetherPlayer", "label": "labels", "moc": "mocreatures", "ob": "openblocks", "myst": "mystcraft", "bones": "bones", "lp": "logistics"}
    ALWAYS = {"join", "worldsReleased", "packRescan", "clientModsLoad", "itemPictures", "itemPicturesAfterReload", "clientExits", "errors", "machinesKeepRunning"}
    part = lambda k: next((p for start, p in PART.items() if k.startswith(start)), "base")
    chosen = sys.argv[4].split(",")
    out = [k for k in checks if k not in ALWAYS and part(k) not in chosen]
    checks = {k: v for k, v in checks.items() if k not in out}
    checks.update({f"part {p}": "none of its checks ran" for p in chosen if not any(part(k) == p for k in checks if k not in ALWAYS)})
    print(f"PARTIAL RUN ({sys.argv[4]}): not the merge check. Not judged: {' '.join(out) or 'nothing'}")
for k, v in checks.items(): print(f"MP {k}: {v}")
json.dump(checks, open(sys.argv[2].rsplit('/', 1)[0] + "/../run-mp/legacybridge-mp-checks.json", "w"), indent=1)
sys.exit(0 if all(v == "ok" for v in checks.values()) else 1)
EOF
r=$?; echo "multiplayer: exit $r; screenshots and reports in $OUT"; ls "$OUT"; exit $r
