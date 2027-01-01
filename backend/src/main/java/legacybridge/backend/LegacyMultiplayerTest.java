package legacybridge.backend;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;

import java.util.LinkedHashMap;
import java.util.Map;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;
import legacybridge.facade.Stub;
import legacybridge.v1122.net.minecraft.client.audio.SoundHandler;
import legacybridge.v1122.net.minecraft.item.Item;
import legacybridge.v1122.net.minecraft.item.ItemBlock;
import legacybridge.v1122.net.minecraft.nbt.NBTTagCompound;
import legacybridge.v1122.net.minecraft.util.ResourceLocation;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.fml.ModList;

/**
 * Multiplayer test (-Dlegacybridge.mpTest=true, tools/scripts/multiplayer.sh): a dedicated server builds a scene for the first
 * player who joins (IC2 machines, a water pool), throws IC2 dynamite and places an IC2 boat; a real client ({@link Client}) joins,
 * looks at what reached it, opens the BatBox window by a right-click and clicks across it, boards and rows the boat with its keys,
 * and asks JEI for IC2's recipes. Each side writes its own report (legacybridge-mp-server.json / -client.json in its game
 * directory); the script compares them. Both sides keep the server's schedule: the server counts its ticks since the player
 * joined; the client starts its clock when the server's tick-40 action-bar message arrives (it may join seconds after the
 * server counts the player in) and then reads the world's game time, which the server keeps in sync, so a client that
 * drops ticks still keeps time (each client step runs once, at or after its time).
 */
final class LegacyMultiplayerTest {
    private LegacyMultiplayerTest() {}

    /** The scene, in open sky near spawn. */
    static final BlockPos BASE = new BlockPos(0, 200, 0);
    /** Sent on the action bar at server tick 40; the client's schedule counts from its arrival. */
    static final String SYNC = "legacybridge-mp: tick 40";
    /** Every 10 ticks after that, with the server's tick: while the server stands still the client's schedule waits too. */
    static final String BEAT = "legacybridge-mp: beat ";
    /** The client's clock, sent back as the language in its settings (vanilla's own packet, 16 letters at most): the server waits for a client that falls behind. */
    static final String ACK = "mp-tick ";
    static final BlockPos GENERATOR = BASE.offset(2, 0, -3), BATBOX = BASE.offset(3, 0, -3), MACERATOR = BASE.offset(4, 0, -3);
    static final BlockPos POOL = BASE.offset(-30, 0, -8);
    static final BlockPos RUBBER = BASE.offset(3, 0, -1); // a wet resin spot facing the player, for the treetap
    static final BlockPos DRILL_FLOOR = BASE.offset(0, -1, 2); // a floor stone the client mines with IC2's drill (its break sound)
    /** The quarry setup's first generator, clear of the machines and the pool (its compact stone mass spans x 39..56, z -6..6); the quarry is 4 east. */
    static final BlockPos SOLAR = BASE.offset(6, 0, -3); // a CompactSolars LV array in the open, at noon
    static final BlockPos TABLE = BASE.offset(5, 0, -3); // ProjectE's transmutation table (a block without a tile entity)
    static final BlockPos BENCH = BASE.offset(1, 0, -3); // Thaumcraft's arcane workbench (its client GUI half)
    static final BlockPos ENDER = BASE.offset(-2, 0, -3); // an EnderStorage chest (its ES channel and shared contents)
    static final BlockPos QUARRY_GEN = BASE.offset(40, 0, 0);
    static final String[] MACHINES = {"generator", "batbox", "macerator"};
    static final BlockPos[] MACHINE_POS = {GENERATOR, BATBOX, MACERATOR};

    static final Identifier[] PLACE_ITEMS = {Identifier.withDefaultNamespace("stone"), Identifier.fromNamespaceAndPath("projecte", "relay_mk1"), Identifier.fromNamespaceAndPath("projecte", "collector_mk1")};


    /** Where each part starts, the same on both sides; a part whose mod is missing takes no time. */
    static int baseEnd, bcAt, peAt, pgAt, cbAt, jeAt, aeAt, maAt, abAt, alAt, apAt, lbAt, moAt, obAt, msAt, cbnAt, lpAt, endAt;
    private static LegacyMpTimeline timeline;
    static LegacyMpTimeline timeline() {
        if (timeline != null) return timeline;
        baseEnd = graviSuite() ? 640 : 575;
        bcAt = baseEnd + (chickens() ? 320 : 0); // BuildCraft by the client, after the chickens
        peAt = bcAt + (LegacyMpBuildCraft.loaded() ? LegacyMpBuildCraft.LENGTH : 0); // ProjectE by the client
        pgAt = peAt + (LegacyMpProjectE.loaded() ? LegacyMpProjectE.LENGTH : 0); // Portal Gun fired by the client
        cbAt = pgAt + (LegacyMpPortalGun.loaded() ? LegacyMpPortalGun.LENGTH : 0); // a fight
        jeAt = cbAt + (LegacyMpCombat.loaded() ? LegacyMpCombat.LENGTH : 0); // JEI's "+"
        aeAt = jeAt + (LegacyMpJei.loaded() ? LegacyMpJei.LENGTH : 0); // the Aether's portal, both ways
        maAt = aeAt + (LegacyMpAether.loaded() ? LegacyMpAether.LENGTH : 0); // then its machines
        abAt = maAt + (LegacyMpAetherMachines.loaded() ? LegacyMpAetherMachines.LENGTH : 0); // its bosses
        alAt = abAt + (LegacyMpAetherBoss.loaded() ? LegacyMpAetherBoss.LENGTH : 0); // its three lords
        apAt = alAt + (LegacyMpAetherLords.loaded() ? LegacyMpAetherLords.LENGTH : 0); // its accessories and mounts
        lbAt = apAt + (LegacyMpAetherPlayer.loaded() ? LegacyMpAetherPlayer.LENGTH : 0); // labels on what is looked at
        moAt = lbAt + (LegacyMpLabels.loaded() ? LegacyMpLabels.LENGTH : 0); // Mo' Creatures' pets
        obAt = moAt + (LegacyMpMoCreatures.loaded() ? LegacyMpMoCreatures.LENGTH : 0); // OpenBlocks
        msAt = obAt + (LegacyMpOpenBlocks.loaded() ? LegacyMpOpenBlocks.LENGTH : 0); // Mystcraft's books
        cbnAt = msAt + (LegacyMpMystcraft.loaded() ? LegacyMpMystcraft.LENGTH : 0); // ChickenBones
        lpAt = cbnAt + (LegacyMpBones.loaded() ? LegacyMpBones.LENGTH : 0); // Logistics Pipes
        endAt = lpAt + (LegacyMpLogistics.loaded() ? LegacyMpLogistics.LENGTH : 0);
        return timeline = new LegacyMpTimeline(LegacyMpTimeline.PARTS).part("base", 0, baseEnd, endAt).part("chickens", baseEnd, bcAt - baseEnd, endAt)
                .part("buildcraft", bcAt, peAt - bcAt, endAt).part("projecte", peAt, pgAt - peAt, endAt).part("portalgun", pgAt, cbAt - pgAt, endAt)
                .part("combat", cbAt, jeAt - cbAt, endAt).part("jei", jeAt, aeAt - jeAt, endAt).part("aether", aeAt, maAt - aeAt, endAt).part("aetherMachines", maAt, abAt - maAt, endAt)
                .part("aetherBoss", abAt, alAt - abAt, endAt)
                .part("aetherLords", alAt, apAt - alAt, endAt)
                .part("aetherPlayer", apAt, lbAt - apAt, endAt)
                .part("labels", lbAt, moAt - lbAt, endAt)
                .part("mocreatures", moAt, obAt - moAt, endAt)
                .part("openblocks", obAt, msAt - obAt, endAt)
                .part("mystcraft", msAt, cbnAt - msAt, endAt)
                .part("bones", cbnAt, lpAt - cbnAt, endAt)
                .part("logistics", lpAt, endAt - lpAt, endAt);
    }

    // ---- server (dedicated) ----
    private static java.util.UUID player;
    private static boolean away;
    private static int played, ticks; // ticks: the schedule's, which jumps over parts left out
    private static final Map<String, Object> SERVER = new LinkedHashMap<>();
    private static Object batbox;
    private static LegacyBridgeEntity boat;
    private static boolean drilling;
    private static Vec3 boatFrom;
    private static boolean riderSeen;

    static void onLogin(net.minecraft.world.entity.player.Player p) {
        if (player != null || !(p instanceof ServerPlayer)) return;
        player = p.getUUID();
        SERVER.put("player", p.getName().getString());
        LegacyBridgeMod.LOG.info("MP: {} joined", p.getName().getString());
        // nights fall during a long run: a wandering creeper killed the player at the start of a part and failed all of it
        var bus = net.neoforged.neoforge.common.NeoForge.EVENT_BUS;
        bus.addListener(net.neoforged.neoforge.event.entity.living.FinalizeSpawnEvent.class, e -> {
            if (switch (e.getSpawnType()) { case NATURAL, CHUNK_GENERATION, REINFORCEMENT, PATROL, JOCKEY -> true; default -> false; } && stray(e.getEntity())) e.setSpawnCancelled(true);
        });
        bus.addListener(net.neoforged.neoforge.event.entity.EntityJoinLevelEvent.class, e -> { if (e.loadedFromDisk() && stray(e.getEntity())) e.setCanceled(true); });
        legacybridge.v1122.net.minecraftforge.common.MinecraftForge.EVENT_BUS.register(new NoModSpawns()); // CustomMobSpawner's trocks walk into other mods' checks
        // the world is kept: a run cut short can leave the player in mid-air, and a slow join there gets it kicked for floating
        if (p.level() instanceof ServerLevel l) {
            var strays = new ArrayList<Entity>(); // in the chunks loaded before the player
            for (var e : l.getAllEntities()) if (stray(e) || e instanceof LegacyBridgeEntity b && b.legacy() instanceof legacybridge.v1122.net.minecraft.entity.EntityLiving) strays.add(e);
            strays.forEach(Entity::discard);
            if (l.getBlockState(BASE).isAir()) l.setBlock(BASE, Blocks.STONE.defaultBlockState(), 2);
            ((ServerPlayer) p).connection.teleport(BASE.getX() + 0.5, BASE.getY() + 1, BASE.getZ() + 0.5, 0F, 0F);
        }
    }

    public static final class NoModSpawns {
        @legacybridge.v1122.net.minecraftforge.fml.common.eventhandler.SubscribeEvent
        public void onSpawn(legacybridge.v1122.net.minecraftforge.event.entity.living.LivingSpawnEvent.CheckSpawn e) { e.setResult(legacybridge.v1122.net.minecraftforge.fml.common.eventhandler.Event.Result.DENY); }
    }

    private static boolean stray(Entity e) { return (e instanceof net.minecraft.world.entity.monster.Monster || e instanceof LegacyBridgeEntity b && b.legacy() instanceof legacybridge.v1122.net.minecraft.entity.monster.IMob) && e.level().dimension() == net.minecraft.world.level.Level.OVERWORLD; }

    private static long waitFrom, lastTick, calmFrom;
    /** A new world: the land in the player's view is made and the server has kept time for 5 s (or 3 minutes have gone by: then the checks say what is wrong). */
    private static boolean settled(ServerPlayer sp) {
        long now = System.nanoTime();
        if (waitFrom == 0) waitFrom = lastTick = calmFrom = now;
        boolean[] made = {true};
        sp.getChunkTrackingView().forEach(c -> made[0] &= sp.level().getChunkSource().getChunkNow(c.x(), c.z()) != null);
        if (!made[0] || now - lastTick > 250_000_000L) calmFrom = now;
        lastTick = now;
        boolean calm = now - calmFrom >= 5_000_000_000L;
        if (!calm && now - waitFrom < 180_000_000_000L) return false;
        if (SERVER.putIfAbsent("settledAfterSeconds", (now - waitFrom) / 1_000_000_000L) == null) LegacyBridgeMod.LOG.info("MP: world settled={} after {} s", calm, SERVER.get("settledAfterSeconds"));
        return true;
    }

    /** The zip /legacymods report has just written: "ok", or what is wrong with it. */
    private static String reportZip(String player) {
        try (var zip = new java.util.zip.ZipFile(net.neoforged.fml.loading.FMLPaths.GAMEDIR.get().resolve(LegacyReport.FILE).toFile())) {
            if (System.currentTimeMillis() - zip.getEntry("mods.txt").getTime() > 60_000) return "an old file";
            String all = "";
            for (var e : java.util.Collections.list(zip.entries())) all += new String(zip.getInputStream(e).readAllBytes(), java.nio.charset.StandardCharsets.UTF_8);
            if (!all.contains("ic2 ") || !all.contains("legacy mod ic2: preInit ok")) return "no mod list or no log";
            var name = java.util.regex.Pattern.compile("\\b" + player + "\\b"); // no ".*" around it: quadratic on the log's longest lines, the client stood still for a minute
            for (String line : all.split("\n"))
                if (line.contains(System.getProperty("user.home")) || line.contains("127.0.0.1") || name.matcher(line).find()) return "private: " + line;
            return "ok";
        } catch (java.io.IOException | RuntimeException e) { return e.toString(); }
    }

    private static long nextAt, ackedAt; // System.nanoTime
    private static int acked, waited;

    /**
     * Whether the schedule goes on this tick: never faster than real time (after a stall the server runs up to 40 ticks at once, and the client's
     * steps fell together or came too late), and not while the client is over 6 ticks behind, unless it says nothing new for 10 seconds.
     */
    private static boolean inStep(ServerPlayer sp) {
        long now = System.nanoTime();
        String said = sp.clientInformation().language(); // the client's clock: Client.tick
        int at = said.startsWith(ACK) ? Integer.parseInt(said.substring(ACK.length())) : acked;
        if (at != acked) { acked = at; ackedAt = now; }
        if (now < nextAt || said.startsWith(ACK) && played - acked > 6 && now - ackedAt < 10_000_000_000L) { SERVER.put("ticksWaited", ++waited); return false; }
        nextAt = Math.max(nextAt + 50_000_000L, now - 50_000_000L);
        return true;
    }

    static void onServerTick(net.minecraft.server.MinecraftServer server) {
        if (player == null) return;
        var sp = server.getPlayerList().getPlayer(player);
        if (sp == null) { if (!SERVER.containsKey("left")) SERVER.put("left", ticks); away = ticks > 0; return; }
        if (away && !sp.isShiftKeyDown()) return; // logged out and in again: the client holds sneak once its world is drawn
        away = false;
        // count from when the client has its world loaded, not from the join: a slow software-rendered client can still be
        // on the loading screen for a while, and the steps (window, boat) then ran before it could take part.
        // Not hasClientLoaded(): that turns true after a 60-tick timeout too; the client holds sneak once its screen is gone
        if (ticks == 0 && !(settled(sp) && sp.isShiftKeyDown())) return;
        if (!inStep(sp)) return;
        ticks = LegacySmokeIc2Classic.loaded() ? ++played : timeline().tick(++played);
        if (played == 1) { // no weather in the whole run: snow on the floor stopped a block being placed (29 Dec), rain puts fires out
            server.setWeatherParameters(6000, 0, false, false);
            server.overworld().getGameRules().set(net.minecraft.world.level.gamerules.GameRules.ADVANCE_WEATHER, false, server);
        }
        if (played > 40) sp.sendOverlayMessage(Component.literal(BEAT + played));
        windowLog(SERVER, ticks, sp.containerMenu == sp.inventoryMenu ? "none" : sp.containerMenu.getClass().getSimpleName() + " " + LegacyMenus.player(sp).field_71070_bA.getClass().getSimpleName());
        if (LegacySmokeIc2Classic.loaded()) { classicTick(sp); return; }
        try {
            if (ticks == 40) {
                build(sp);
                if (timeline.on("base")) LegacySmokeBuildCraft.start(sp.level(), QUARRY_GEN, true); // BuildCraft's quarry on IC2 power, as in the smoke test (skipped without BuildCraft)
                sp.sendOverlayMessage(Component.literal(SYNC)); // the client sets its clock by this
            }
            if (ticks > 40) LegacySmokeBuildCraft.tick();
            if (ticks == 122) {
                server.getCommands().performPrefixedCommand(server.createCommandSourceStack(), "legacymods report");
                SERVER.put("reportZip", reportZip(sp.getGameProfile().name()));
            }
            if (ticks == 120) SERVER.put("machines", machineState(sp.level())); // the same tick the client looks

            if (ticks == 240) treetapSetup(sp); // after the window is closed (its menu holds the hand slot) and the dynamite thrown
            // not before the workbench click has arrived: IC2's wrench, used on a block it can't turn, stops that block's window (as in 1.12.2)
            boolean benchOpen = LegacyMenus.player(sp).field_71070_bA.getClass().getSimpleName().contains("ArcaneWorkbench");
            if (ticks >= 280 && (benchOpen || ticks >= 286 || !(sp.level().getBlockState(BENCH).getBlock() instanceof LegacyBridgeBlock)) && SERVER.putIfAbsent("wrenchGiven", ticks) == null) { // a charged electric wrench (after the treetap tap and the workbench click at 278): the client turns the macerator, IC2 plays its sound on the client side of onItemUseFirst
                var wrench = new legacybridge.v1122.net.minecraft.item.ItemStack(((LegacyBridgeItem) BuiltInRegistries.ITEM.getValue(Identifier.fromNamespaceAndPath("ic2", "electric_wrench"))).legacy());
                var nbt = new NBTTagCompound();
                nbt.func_74780_a("charge", 10000);
                wrench.func_77982_d(nbt);
                sp.setItemInHand(InteractionHand.MAIN_HAND, LegacyStacks.toModern(wrench));
            }
            if (ticks == 293) SERVER.put("maceratorAfterWrench", machineState(sp.level()).get("macerator"));
            if (ticks == 294) {
                SERVER.put("rubberAfterTap", String.valueOf(LegacyWorlds.get(sp.level()).func_180495_p(new legacybridge.v1122.net.minecraft.util.math.BlockPos(RUBBER.getX(), RUBBER.getY(), RUBBER.getZ()))));
                var saw = new legacybridge.v1122.net.minecraft.item.ItemStack(((LegacyBridgeItem) BuiltInRegistries.ITEM.getValue(Identifier.fromNamespaceAndPath("ic2", "chainsaw"))).legacy());
                var nbt = new NBTTagCompound();
                nbt.func_74780_a("charge", 10000);
                saw.func_77982_d(nbt);
                sp.setItemInHand(InteractionHand.MAIN_HAND, LegacyStacks.toModern(saw)); // held until the boat replaces it at 300: its idle sound runs on the client
            }
            if (boat != null && sp.getVehicle() == boat) riderSeen = true;
            if (ticks == 200) { // dynamite, thrown south into the open sky (away from the machines)
                sp.setYRot(0F);
                LegacyShowcase.throwThings(sp);
                SERVER.put("dynamiteThrown", ticks);
            }
            if (ticks == 300) placeBoat(sp);
            if (ticks >= 402 && (sp.getVehicle() == null || ticks >= 435) && !drilling) { // off the boat: a charged drill, looking straight down at a floor stone
                drilling = true;
                var drill = new legacybridge.v1122.net.minecraft.item.ItemStack(((LegacyBridgeItem) BuiltInRegistries.ITEM.getValue(Identifier.fromNamespaceAndPath("ic2", "drill"))).legacy());
                var nbt = new NBTTagCompound();
                nbt.func_74780_a("charge", 10000);
                drill.func_77982_d(nbt);
                sp.setItemInHand(InteractionHand.MAIN_HAND, LegacyStacks.toModern(drill));
                sp.connection.teleport(DRILL_FLOOR.getX() + 0.5, DRILL_FLOOR.getY() + 1, DRILL_FLOOR.getZ() + 0.5, 180F, 90F);
            }
            if (ticks == 320 && boat != null) { // next to the boat, so the client can reach it
                sp.connection.teleport(boat.getX(), boat.getY() + 1.2, boat.getZ() + 1.5, 180F, 40F);
                boatFrom = boat.position();
            }
            if (ticks == 440) { // the drill is done: a charged electric jetpack on the chest, not flying (the client holds jump at 455)
                var jet = new legacybridge.v1122.net.minecraft.item.ItemStack(((LegacyBridgeItem) BuiltInRegistries.ITEM.getValue(Identifier.fromNamespaceAndPath("ic2", "jetpack_electric"))).legacy());
                var nbt = new NBTTagCompound();
                nbt.func_74780_a("charge", 30000);
                jet.func_77982_d(nbt);
                sp.setItemSlot(EquipmentSlot.CHEST, LegacyStacks.toModern(jet));
                sp.getAbilities().flying = false;
                sp.onUpdateAbilities();
                sp.connection.teleport(BASE.getX() + 0.5, BASE.getY(), BASE.getZ() + 0.5, 180F, 0F); // back on the floor: the drilled stone left a hole
            }
            if (ticks == 555 && SERVER.containsKey("enderFrequency")) SERVER.put("enderProbe", LegacySmokeEnderStorage.mpProbe(sp.level(), ENDER, sp));
            if (ticks == 460) { LegacySmokeBuildCraft.finish(); SERVER.put("quarry", new LinkedHashMap<>(LegacySmokeBuildCraft.RESULT)); }
            // i136: blocks placed by the client, to hear their place sound (stone, a ProjectE relay, a collector)
            for (int i = 0; i < PLACE_ITEMS.length; i++) if (ticks == 462 + 18 * i)
                sp.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(BuiltInRegistries.ITEM.getValue(PLACE_ITEMS[i])));
            if (graviSuite() && ticks == 520) { // GraviSuite: an advanced drill in normal mode in hand (the client switches its mode at 530), the jetpack off
                sp.setItemSlot(EquipmentSlot.CHEST, ItemStack.EMPTY);
                var drill = LegacySmokeGraviSuite.withMode(LegacySmokeGraviSuite.charged("advanceddrill", 100000), "saveDrillMode", "DrillMode", "NORMAL");
                sp.setItemInHand(InteractionHand.MAIN_HAND, drill);
                SERVER.put("drillModeBefore", drillMode(sp));
                sp.setItemInHand(InteractionHand.OFF_HAND, LegacySmokeGraviSuite.charged("gravitool", 100000)); // its mode change plays GraviSuite's own tool-change sound on the client
                sp.connection.teleport(BASE.getX() + 0.5, BASE.getY(), BASE.getZ() + 0.5, 180F, 0F);
            }
            if (graviSuite() && ticks == 555) { // a charged gravi chestplate, its jetpack off: the client turns it on with GraviSuite's fly key at 560
                SERVER.put("drillModeAfter", drillMode(sp));
                SERVER.put("toolNbt", String.valueOf(LegacyStacks.toLegacy(sp.getOffhandItem()).func_77978_p()));
                sp.setItemInHand(InteractionHand.OFF_HAND, ItemStack.EMPTY);
                sp.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
                sp.setItemSlot(EquipmentSlot.CHEST, LegacySmokeGraviSuite.charged("gravichestplate", 10_000_000));
                sp.connection.teleport(BASE.getX() + 0.5, BASE.getY(), BASE.getZ() + 0.5, 180F, 0F);
            }
            if (graviSuite() && ticks == 580) SERVER.put("graviAfterFlyKey", String.valueOf(LegacyStacks.toLegacy(sp.getItemBySlot(EquipmentSlot.CHEST)).func_77978_p()));
            if (chickens() && timeline.on("chickens")) chickensServer(sp, ticks - baseEnd);
            if (runs("buildcraft", LegacyMpBuildCraft.loaded(), bcAt)) LegacyMpBuildCraft.server(sp, ticks - bcAt, SERVER);
            if (runs("projecte", LegacyMpProjectE.loaded(), peAt)) LegacyMpProjectE.server(sp, ticks - peAt, SERVER);
            if (runs("portalgun", LegacyMpPortalGun.loaded(), pgAt)) LegacyMpPortalGun.server(sp, ticks - pgAt, SERVER);
            if (runs("combat", LegacyMpCombat.loaded(), cbAt)) LegacyMpCombat.server(sp, ticks - cbAt, SERVER);
            if (runs("jei", LegacyMpJei.loaded(), jeAt)) LegacyMpJei.server(sp, ticks - jeAt, SERVER);
            if (runs("aether", LegacyMpAether.loaded(), aeAt)) LegacyMpAether.server(sp, ticks - aeAt, SERVER);
            if (runs("aetherMachines", LegacyMpAetherMachines.loaded(), maAt)) LegacyMpAetherMachines.server(sp, ticks - maAt, SERVER);
            if (runs("aetherBoss", LegacyMpAetherBoss.loaded(), abAt)) LegacyMpAetherBoss.server(sp, ticks - abAt, SERVER);
            if (runs("aetherLords", LegacyMpAetherLords.loaded(), alAt)) LegacyMpAetherLords.server(sp, ticks - alAt, SERVER);
            if (runs("aetherPlayer", LegacyMpAetherPlayer.loaded(), apAt)) LegacyMpAetherPlayer.server(sp, ticks - apAt, SERVER);
            if (runs("labels", LegacyMpLabels.loaded(), lbAt)) LegacyMpLabels.server(sp, ticks - lbAt, SERVER);
            if (runs("mocreatures", LegacyMpMoCreatures.loaded(), moAt)) LegacyMpMoCreatures.server(sp, ticks - moAt, SERVER);
            if (runs("openblocks", LegacyMpOpenBlocks.loaded(), obAt)) LegacyMpOpenBlocks.server(sp, ticks - obAt, SERVER);
            if (runs("mystcraft", LegacyMpMystcraft.loaded(), msAt)) LegacyMpMystcraft.server(sp, ticks - msAt, SERVER);
            if (runs("bones", LegacyMpBones.loaded(), cbnAt)) LegacyMpBones.server(sp, ticks - cbnAt, SERVER);
            if (runs("logistics", LegacyMpLogistics.loaded(), lpAt)) LegacyMpLogistics.server(sp, ticks - lpAt, SERVER);
            if (ticks == endAt) finish(sp);
        } catch (Throwable t) {
            LegacyBridgeMod.LOG.error("MP: server step at tick {} failed", ticks, t);
            SERVER.put("error@" + ticks, t.toString());
        }
    }

    private static boolean runs(String part, boolean loaded, int start) { return loaded && ticks >= start && timeline.on(part); }

    /** The Classic set's minimal scene (D21): a generator with coal beside a macerator with ore, a window for the client to open. */
    static final String[] CLASSIC_MACHINES = {"generator", "macerator"};
    static final BlockPos[] CLASSIC_POS = {BATBOX, MACERATOR}; // the generator beside the macerator (no cable): it powers it

    private static void classicTick(ServerPlayer sp) {
        try {
            if (ticks == 40) {
                ServerLevel l = sp.level();
                var stone = Blocks.STONE.defaultBlockState();
                var air = Blocks.AIR.defaultBlockState();
                for (int dx = -6; dx <= 8; dx++) for (int dz = -6; dz <= 4; dz++) {
                    l.setBlock(BASE.offset(dx, -1, dz), stone, 3);
                    for (int dy = 0; dy < 4; dy++) l.setBlock(BASE.offset(dx, dy, dz), air, 3);
                }
                Object gen = LegacySmokeIc2Classic.place(l, CLASSIC_POS[0], "blockgenerator", 0), mac = LegacySmokeIc2Classic.place(l, MACERATOR, "blockmachinelv", 3);
                LegacySmokeIc2Classic.put(gen, 1, new legacybridge.v1122.net.minecraft.item.ItemStack(legacybridge.v1122.net.minecraft.init.Items.field_151044_h, 8));
                LegacySmokeIc2Classic.put(mac, 0, new legacybridge.v1122.net.minecraft.item.ItemStack(Item.func_150898_a(legacybridge.v1122.net.minecraft.init.Blocks.field_150366_p), 8));
                SERVER.put("classic", true);
                sp.getAbilities().flying = true;
                sp.getAbilities().mayfly = true;
                sp.onUpdateAbilities();
                sp.connection.teleport(BASE.getX() + 3.5, BASE.getY(), BASE.getZ() + 0.5, 180F, 20F);
                sp.sendOverlayMessage(Component.literal(SYNC));
            }
            if (ticks == 120) {
                var out = new LinkedHashMap<String, String>();
                for (int i = 0; i < CLASSIC_MACHINES.length; i++) {
                    var be = sp.level().getBlockEntity(CLASSIC_POS[i]);
                    Object te = be instanceof LegacyBridgeBlockEntity b ? b.legacy() : null;
                    out.put(CLASSIC_MACHINES[i], te == null ? "no tile entity" : te.getClass().getSimpleName() + " facing=" + call(te, "getFacing") + " active=" + call(te, "getActive"));
                }
                SERVER.put("machines", out);
            }
            if (ticks == 190) { // the client leaves at its tick 200
                SERVER.put("playerConnected", sp.connection != null);
                SERVER.put("stubHits", Stub.hits().size());
                write(SERVER, "legacybridge-mp-server.json");
            }
        } catch (Throwable t) {
            LegacyBridgeMod.LOG.error("MP: classic server step at tick {} failed", ticks, t);
            SERVER.put("error@" + ticks, t.toString());
        }
    }

    private static void build(ServerPlayer sp) throws Throwable {
        sp.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY); // the player is kept between runs: an item left in hand (the portal gun) would take the window clicks
        ServerLevel l = sp.level();
        var stone = Blocks.STONE.defaultBlockState();
        var air = Blocks.AIR.defaultBlockState();
        for (var old : l.getEntitiesOfClass(LegacyBridgeEntity.class, new AABB(BASE).inflate(48))) old.discard(); // the world is kept between runs
        for (int dx = -6; dx <= 8; dx++) for (int dz = -6; dz <= 4; dz++) {
            l.setBlock(BASE.offset(dx, -1, dz), stone, 3);
            for (int dy = 0; dy < 4; dy++) l.setBlock(BASE.offset(dx, dy, dz), air, 3);
        }
        for (int dx = -1; dx <= 24; dx++) for (int dz = -1; dz <= 7; dz++) { // the boat pool
            boolean wall = dx < 0 || dx == 24 || dz < 0 || dz == 7;
            l.setBlock(POOL.offset(dx, 0, dz), Blocks.SEA_LANTERN.defaultBlockState(), 3); // lit: the biome is snowy, and ice stops the boat or its item
            l.setBlock(POOL.offset(dx, 1, dz), wall ? stone : Blocks.WATER.defaultBlockState(), 3);
            for (int dy = 2; dy < 5; dy++) l.setBlock(POOL.offset(dx, dy, dz), air, 3);
        }
        var te = (LegacyBridgeBlockItem) BuiltInRegistries.ITEM.getValue(Identifier.fromNamespaceAndPath("ic2", "te"));
        var ib = (ItemBlock) te.legacy();
        Object gen = LegacySmokeMachines.place(l, GENERATOR, te, ib, LegacySmokeMachines.variant(ib, "ic2.te.generator"));
        batbox = LegacySmokeMachines.place(l, BATBOX, te, ib, LegacySmokeMachines.variant(ib, "ic2.te.batbox"));
        Object mac = LegacySmokeMachines.place(l, MACERATOR, te, ib, LegacySmokeMachines.variant(ib, "ic2.te.macerator"));
        var fuel = LegacySmokeMachines.slot(gen, "fuelSlot");
        fuel.getClass().getMethod("put", legacybridge.v1122.net.minecraft.item.ItemStack.class).invoke(fuel, new legacybridge.v1122.net.minecraft.item.ItemStack(legacybridge.v1122.net.minecraft.init.Items.field_151044_h, 8));
        var copperOre = (Item) legacybridge.v1122.net.minecraftforge.fml.common.registry.ForgeRegistries.ITEMS.getValue(new ResourceLocation("ic2:resource"));
        var input = LegacySmokeMachines.slot(mac, "inputSlot");
        input.getClass().getMethod("put", legacybridge.v1122.net.minecraft.item.ItemStack.class).invoke(input, new legacybridge.v1122.net.minecraft.item.ItemStack(copperOre, 64, 1));
        SERVER.put("redstoneModeBefore", String.valueOf(LegacySmokeMachines.slot(batbox, "redstoneMode")));
        var solar = BuiltInRegistries.ITEM.getOptional(Identifier.fromNamespaceAndPath("compactsolars", "compact_solar_block")).orElse(null);
        if (solar instanceof LegacyBridgeBlockItem si) {
            LegacySmokeMachines.command(sp.level().getServer(), "time set 6000");
            LegacySmokeMachines.command(sp.level().getServer(), "weather clear 6000");
            LegacySmokeMachines.place(l, SOLAR, si, (ItemBlock) si.legacy(), 0);
            SERVER.put("solarPlaced", true);
        }
        var table = BuiltInRegistries.ITEM.getOptional(Identifier.fromNamespaceAndPath("projecte", "transmutation_table")).orElse(null);
        if (table instanceof LegacyBridgeBlockItem ti) {
            LegacySmokeMachines.place(l, TABLE, ti, (ItemBlock) ti.legacy(), 0);
            SERVER.put("tablePlaced", true);
            teachKnowledge(sp, ti);
        }
        var bench = BuiltInRegistries.ITEM.getOptional(Identifier.fromNamespaceAndPath("thaumcraft", "arcane_workbench")).orElse(null);
        if (bench instanceof LegacyBridgeBlockItem bi) {
            LegacySmokeMachines.place(l, BENCH, bi, (ItemBlock) bi.legacy(), 0);
            SERVER.put("benchPlaced", true);
        }
        if (BuiltInRegistries.ITEM.getOptional(Identifier.fromNamespaceAndPath("enderstorage", "ender_storage")).isPresent())
            SERVER.put("enderFrequency", LegacySmokeEnderStorage.mpChest(l, ENDER, sp));
        sp.getAbilities().flying = true;
        sp.getAbilities().mayfly = true;
        sp.onUpdateAbilities();
        sp.connection.teleport(BASE.getX() + 3.5, BASE.getY(), BASE.getZ() + 0.5, 180F, 20F); // facing north, at the machines
        SERVER.put("built", ticks);
    }

    /** A wet rubber wood spot facing south (the player) and a treetap in hand: the client taps it soon after. */
    private static void treetapSetup(ServerPlayer sp) {
        var rubber = (legacybridge.v1122.net.minecraft.block.Block) legacybridge.v1122.net.minecraftforge.fml.common.registry.ForgeRegistries.BLOCKS.getValue(new ResourceLocation("ic2:rubber_wood"));
        for (Object st : rubber.func_176194_O().func_177619_a())
            if (st.toString().contains("wet_south"))
                LegacyWorlds.get(sp.level()).func_175656_a(new legacybridge.v1122.net.minecraft.util.math.BlockPos(RUBBER.getX(), RUBBER.getY(), RUBBER.getZ()), (legacybridge.v1122.net.minecraft.block.state.IBlockState) st);
        SERVER.put("rubberBeforeTap", sp.level().getBlockState(RUBBER).toString());
        sp.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(BuiltInRegistries.ITEM.getValue(Identifier.fromNamespaceAndPath("ic2", "treetap"))));
        // ProjectE's transmutation tablet in the off hand: its window is asked for by the item (openGui with the hand), the client half needs that hand
        var tablet = BuiltInRegistries.ITEM.getOptional(Identifier.fromNamespaceAndPath("projecte", "item.pe_transmutation_tablet")).orElse(null);
        if (tablet != null) { sp.setItemInHand(InteractionHand.OFF_HAND, new ItemStack(tablet)); SERVER.put("tabletGiven", true); }
    }

    /** Every window this side opened or closed, with its tick: tells a window that never came from one that was closed again. */
    private static void windowLog(Map<String, Object> report, int tick, String now) {
        @SuppressWarnings("unchecked") var log = (List<String>) report.computeIfAbsent("windows", k -> new ArrayList<String>());
        if (log.isEmpty() || !log.getLast().endsWith("@ " + now)) log.add(tick + "@ " + now);
    }

    /** The server's view of the machines, for the client to compare with: legacy class, facing, active. */
    static Map<String, String> machineState(net.minecraft.world.level.Level level) {
        var out = new LinkedHashMap<String, String>();
        for (int i = 0; i < MACHINES.length; i++) {
            var be = level.getBlockEntity(MACHINE_POS[i]);
            Object te = be instanceof LegacyBridgeBlockEntity b ? b.legacy() : null;
            out.put(MACHINES[i], te == null ? "no tile entity (block " + level.getBlockState(MACHINE_POS[i]) + ")" : te.getClass().getSimpleName() + " facing=" + call(te, "getFacing") + " active=" + call(te, "getActive"));
        }
        return out;
    }

    private static Object call(Object o, String name) {
        try { var m = LegacyMenus.method(o, name); return m == null ? "?" : m.invoke(o); }
        catch (ReflectiveOperationException e) { return e.toString(); }
    }

    private static void placeBoat(ServerPlayer sp) {
        var l = sp.level();
        // the world is kept between runs: anything left on the pool (an old boat, floating drops) would block the placement ray (1.12.2's boat item refuses then)
        var cleared = new java.util.TreeSet<String>();
        for (var e : l.getEntities((Entity) null, new AABB(POOL).inflate(40, 6, 40), e -> !(e instanceof net.minecraft.world.entity.player.Player)))
            { cleared.add(BuiltInRegistries.ENTITY_TYPE.getKey(e.getType()).getPath()); e.discard(); }
        SERVER.put("boatPoolCleared", cleared.toString());
        int ice = 0;
        for (var p : BlockPos.betweenClosed(POOL.offset(0, 1, 0), POOL.offset(23, 1, 6))) if (!l.getBlockState(p).is(Blocks.WATER)) ice++;
        SERVER.put("boatPoolIce", ice);
        sp.connection.teleport(POOL.getX() + 20.5, POOL.getY() + 2, POOL.getZ() + 7.5, 180F, 35F); // on the south wall, looking north over the water
        sp.setXRot(35F);
        var item = LegacyStacks.toLegacy(new ItemStack(BuiltInRegistries.ITEM.getValue(Identifier.fromNamespaceAndPath("ic2", "boat"))));
        item.func_77964_b(1); // rubber
        sp.setItemInHand(InteractionHand.MAIN_HAND, LegacyStacks.toModern(item));
        var used = sp.getMainHandItem().use(l, sp, InteractionHand.MAIN_HAND);
        sp.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
        boat = NeoForgeWorldAccess.LAST_SPAWNED;
        SERVER.put("boatPlaced", used + " " + boat);
    }

    static boolean graviSuite() { return BuiltInRegistries.ITEM.containsKey(Identifier.fromNamespaceAndPath("gravisuite", "advanceddrill")); }

    /** The held advanced drill's mode, read by GraviSuite's own code. */
    private static String drillMode(ServerPlayer sp) {
        try {
            var held = sp.getMainHandItem();
            Class<?> c = ((LegacyBridgeItem) held.getItem()).legacy().getClass();
            return String.valueOf(c.getMethod("readDrillMode", legacybridge.v1122.net.minecraft.item.ItemStack.class).invoke(null, LegacyStacks.toLegacy(held)));
        } catch (ReflectiveOperationException | RuntimeException e) { return "error " + e; }
    }

    static boolean thaumcraft() { return BuiltInRegistries.ITEM.containsKey(Identifier.fromNamespaceAndPath("thaumcraft", "thaumometer")); }
    static boolean chickens() { return BuiltInRegistries.ITEM.containsKey(Identifier.fromNamespaceAndPath("roost", "catcher")); }
    static final BlockPos CHICKEN_ROOST = BASE.offset(-4, 0, -1), CHICKEN_AT = BASE.offset(3, 0, 1), BREED_A = BASE.offset(-1, 0, 2), BREED_B = BASE.offset(1, 0, 2);

    /** Chickens + Roost, t ticks after the other checks: catcher and analyzer right-clicked on a chicken by the client, then a Roost window worked by clicks. */
    private static void chickensServer(ServerPlayer sp, int t) throws Throwable {
        if (t == 0) {
            sp.setItemSlot(EquipmentSlot.CHEST, ItemStack.EMPTY);
            sp.connection.teleport(BASE.getX() + 0.5, BASE.getY(), BASE.getZ() + 0.5, 180F, 0F);
            LegacySmokeChickens.mpScene(sp, CHICKEN_ROOST);
            SERVER.put("chickenCatcher", String.valueOf(LegacySmokeChickens.mpChicken(sp, CHICKEN_AT, "catcher")));
        }
        if (t == 40) {
            SERVER.put("catcherGone", LegacySmokeChickens.mpChickenGone());
            LegacySmokeChickens.mpPickUp(sp, CHICKEN_AT);
            SERVER.put("catcherItems", LegacySmokeChickens.mpCount(sp, "roost", "chicken"));
            SERVER.put("chickenAnalyzer", String.valueOf(LegacySmokeChickens.mpChicken(sp, CHICKEN_AT, "analyzer")));
        }
        if (t == 70) { SERVER.put("analysed", LegacySmokeChickens.mpChickenAnalysed()); LegacySmokeChickens.mpSeeds(sp); sp.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY); }
        if (t == 90) SERVER.put("roostHalfway", LegacySmokeChickens.mpRoostHalfway()); // the chicken is in (client clicked at 85)
        if (t == 100) { SERVER.put("ironBefore", LegacySmokeChickens.mpCount(sp, "minecraft", "iron_ingot")); SERVER.put("roostAfterClicks", LegacySmokeChickens.mpRoostState(true)); } // the client has put the chicken in
        if (t == 135) SERVER.put("roostAfterTake", LegacySmokeChickens.mpRoostState(false) + "| player iron " + LegacySmokeChickens.mpCount(sp, "minecraft", "iron_ingot"));
        if (t == 136) SERVER.put("takenIron", LegacySmokeChickens.mpCount(sp, "minecraft", "iron_ingot"));
        if (t == 145) SERVER.put("breedSpawn", String.valueOf(LegacySmokeChickens.mpBreedSpawn(sp, BREED_A, BREED_B))); // client feeds both at 150
        if (t > 145 && t < 310) LegacySmokeChickens.mpBreedInLine();
        if (t == 175) SERVER.put("breedInLove", LegacySmokeChickens.mpBreedInLove(sp));
        if (t == 310) { SERVER.put("breedBaby", LegacySmokeChickens.mpBreedBaby(sp)); if (thaumcraft()) SERVER.put("stateSpawn", String.valueOf(LegacySmokeThaumcraft.mpStateSpawn(sp.level(), CHICKEN_AT))); }
        if (t > 310) LegacySmokeChickens.mpWalk(); // the client counts whether its legs swing
        if (t == 319) SERVER.put("stateSent", LegacySmokeChickens.mpHurtParent() + (thaumcraft() ? LegacySmokeThaumcraft.mpStateSend() : "")); // the client copies must show it: hurt chicken, digging bore
    }

    private static void finish(ServerPlayer sp) {
        try {
            SERVER.put("redstoneModeAfter", String.valueOf(LegacySmokeMachines.slot(batbox, "redstoneMode")));
        } catch (ReflectiveOperationException e) { SERVER.put("redstoneModeAfter", e.toString()); }
        SERVER.put("boatRiddenByPlayer", riderSeen);
        SERVER.put("boatMoved", boat == null || boatFrom == null ? -1 : boat.position().distanceTo(boatFrom));
        SERVER.put("playerConnected", sp.connection != null);
        SERVER.put("stubHits", Stub.hits().size());
        write(SERVER, "legacybridge-mp-server.json");
    }

    static void write(Map<String, Object> report, String file) {
        try {
            Files.writeString(java.nio.file.Path.of(file), new com.google.gson.GsonBuilder().setPrettyPrinting().create().toJson(report));
            LegacyBridgeMod.LOG.info("MP: report {}: {}", file, report);
        } catch (java.io.IOException e) { LegacyBridgeMod.LOG.error("MP: could not write {}", file, e); }
    }

    /** Client only: the joining client's half. */
    static final class Client {
        private static int ticks, clientTicks, clock, next; // clock: ticks before the timeline leaves parts out; next: the first tick no client tick has covered yet
        private static boolean started;
        private static int heard = 40; // the server's tick in its last BEAT: this client's clock follows it, never ahead of it
        private static int keyFrom = -1, flyFrom = -1;
        private static double jetFrom = 1e6; // never set: the rise comes out negative and the check fails
        private static final java.util.Set<Integer> reached = new java.util.HashSet<>();
        private static boolean done, leaving;

        /** The client is about to log out and join again: its clock is set afresh by the server's next BEAT. */
        static void leaving() { leaving = true; started = false; }

        /** The server's tick-40 message arrived: the schedule's clock starts here (40 ticks in). */
        static void chat(net.neoforged.neoforge.client.event.ClientChatReceivedEvent.System e) {
            var mc = Minecraft.getInstance();
            String said = e.getMessage().getString();
            if (mc.level != null && SYNC.equals(said)) started = true;
            if (!said.startsWith(BEAT) && !said.equals(SYNC)) REPORT.put("lastChat", said);
            if (said.startsWith(BEAT)) { heard = Integer.parseInt(said.substring(BEAT.length())); e.setCanceled(true); }
            if (leaving && mc.level != null && said.startsWith(BEAT)) {
                leaving = false;
                started = true;
                KeyMapping.set(mc.options.keyShift.getKey(), false);
            }
        }

        /** True once, the first client tick at or after that server time. */
        private static boolean at(int when) { return ticks >= when && !timeline().skips(when) && reached.add(when); }
        /** Runs a mod's part for each of its ticks since the last client tick, each once and in order: the synced clock skips and repeats ticks. */
        private static void part(int start, int length, Part part) throws Throwable {
            if (timeline().skips(start)) return;
            for (int t = Math.max(next, start); t <= ticks && t < start + length; t++) part.run(t - start);
        }
        private interface Part { void run(int t) throws Throwable; }
        /** Once, at the first tick from {@code when} that {@code ok} holds, or at {@code until} anyway: a slow client can still be on the loading screen at a fixed tick. */
        private static boolean ready(int when, int until, boolean ok) { return ticks >= when && !timeline().skips(when) && (ok || ticks >= until) && reached.add(when); }
        private static final Map<String, Object> REPORT = new LinkedHashMap<>();
        /** A legacy mod's RenderTickEvent listener: sees START and END each frame, and GameSettings fov/mouse as the real options. */
        public static final class RenderTickProbe {
            static volatile StringBuilder trace; // tick:partial=fov of every frame, while a test wants it
            static volatile int starts, ends, undrawn, lastTick, stale; static volatile float fov, mouse, part; // undrawn: client ticks that passed without a frame
            @legacybridge.v1122.net.minecraftforge.fml.common.eventhandler.SubscribeEvent
            public void onRender(legacybridge.v1122.net.minecraftforge.fml.common.gameevent.TickEvent.RenderTickEvent e) {
                if (e.phase == legacybridge.v1122.net.minecraftforge.fml.common.gameevent.TickEvent.Phase.START) {
                    starts++;
                    part = e.renderTickTime;
                    undrawn += Math.max(0, clientTicks - lastTick - 1);
                    lastTick = clientTicks;
                    var gs = legacybridge.v1122.net.minecraft.client.Minecraft.func_71410_x().field_71474_y;
                    fov = gs.field_74334_X; mouse = gs.field_74341_c;
                    if (trace != null && trace.length() < 4000) trace.append(clientTicks).append(':').append(e.renderTickTime).append('=').append(fov).append(' ');
                } else { ends++; if (part != e.renderTickTime) stale++; } // drawn with another frame's partial tick
            }
        }
        private static java.util.Set<Integer> dynamiteSeen = new java.util.HashSet<>();
        private static LegacyBridgeEntity boat;
        private static int toastShot;
        private static int hurtShot = -1;
        private static legacybridge.v1122.net.minecraft.client.audio.PositionedSoundRecord loop;
        private static Vec3 boatFrom;

        static void tick(net.neoforged.neoforge.client.event.ClientTickEvent.Post e) {
            var mc = Minecraft.getInstance();
            if (done) return;
            if (mc.gui.screen() instanceof net.minecraft.client.gui.screens.DisconnectedScreen d) {
                REPORT.put("disconnected", d.getTitle().getString() + ": " + d.getNarrationMessage().getString());
                finish(mc);
                return;
            }
            LegacyShowcaseClient.passWarnings(mc);
            if (mc.player == null || mc.level == null) return;
            // the world is kept between runs: a player who died in an earlier run comes back dead; respawn (a death during the run still fails the later checks)
            if (mc.gui.screen() instanceof net.minecraft.client.gui.screens.DeathScreen) { mc.player.respawn(); mc.gui.setScreen(null); }
            if (!REPORT.containsKey("joined")) REPORT.put("joined", mc.getConnection() != null && mc.getSingleplayerServer() == null ? "remote server" : "not remote");
            // until the server's tick-40 message: the client may join seconds after the server counts the player in. Sneak tells the server "loaded"
            if (!started) { KeyMapping.set(mc.options.keyShift.getKey(), mc.gui.screen() == null); return; }
            if (clientTicks == 0) KeyMapping.set(mc.options.keyShift.getKey(), false);
            clientTicks++;
            ticks = clock = Math.max(clock, Math.max(Math.min(heard, clock + 2), heard - 20)); // after a slow frame two steps a tick, not all at once: "sneak" and "use" fell in one tick, a walk of 7 ticks took none
            var i = mc.options.buildPlayerInformation();
            mc.getConnection().send(new net.minecraft.network.protocol.common.ServerboundClientInformationPacket(new net.minecraft.server.level.ClientInformation(ACK + clock,
                    i.viewDistance(), i.chatVisibility(), i.chatColors(), i.modelCustomisation(), i.mainHand(), i.textFilteringEnabled(), i.allowsListing(), i.particleStatus())));
            if (!LegacySmokeIc2Classic.loaded()) ticks = timeline().tick(ticks);
            windowLog(REPORT, ticks, mc.gui.screen() == null ? "none" : mc.gui.screen() instanceof LegacyScreen ls ? ls.legacyGuiName() : mc.gui.screen().getClass().getSimpleName());
            try { step(mc); }
            catch (Throwable t) {
                LegacyBridgeMod.LOG.error("MP: client step at tick {} failed", ticks, t);
                REPORT.put("error@" + ticks, t.toString());
            }
            next = Math.max(next, ticks + 1); // after a failed step too, or it would run again for ever
        }

        /** The Classic set's client half: the machines as the client has them, the macerator's window opened by a right-click. */
        private static void classicStep(Minecraft mc) {
            if (at(120)) {
                var out = new LinkedHashMap<String, String>();
                var looks = new LinkedHashMap<String, String>();
                for (int i = 0; i < CLASSIC_MACHINES.length; i++) {
                    var be = mc.level.getBlockEntity(CLASSIC_POS[i]);
                    Object te = be instanceof LegacyBridgeBlockEntity b ? b.legacy() : null;
                    out.put(CLASSIC_MACHINES[i], te == null ? "no tile entity" : te.getClass().getSimpleName() + " facing=" + call(te, "getFacing") + " active=" + call(te, "getActive"));
                    looks.put(CLASSIC_MACHINES[i], be instanceof LegacyBridgeBlockEntity b ? b.look() : null);
                }
                REPORT.put("machines", out);
                REPORT.put("looks", looks);
                shot(mc);
            }
            if (ready(130, 150, mc.gui.screen() == null)) {
                var hit = new BlockHitResult(Vec3.atCenterOf(MACERATOR).add(0, 0, 0.5), Direction.SOUTH, MACERATOR, false);
                REPORT.put("maceratorClick", String.valueOf(mc.gameMode.useItemOn(mc.player, InteractionHand.MAIN_HAND, hit)));
            }
            if (ready(165, 182, mc.gui.screen() instanceof LegacyScreen)) {
                var s = mc.gui.screen();
                REPORT.put("window", s == null ? null : s.getClass().getSimpleName());
                REPORT.put("windowLegacyGui", s instanceof LegacyScreen ls ? ls.legacyGuiName() : null);
                // what IC2 Classic's own packets (newChannel) told the client: the gui field "progress" while the window is open
                Object te = mc.level.getBlockEntity(MACERATOR) instanceof LegacyBridgeBlockEntity b ? b.legacy() : null;
                REPORT.put("windowProgress", te == null ? null : String.valueOf(call(te, "getProgress")));
                shot(mc);
            }
            if (at(185) && mc.player.containerMenu != mc.player.inventoryMenu) mc.player.closeContainer();
            if (at(190) && ModList.get().isLoaded("jei")) REPORT.put("jei", LegacyJeiPlugin.recipeCounts()); // Classic's JEI plugin and the crafting bridge
            if (at(200)) { REPORT.put("stillConnected", mc.getConnection() != null && mc.player != null); finish(mc); }
        }

        private static void step(Minecraft mc) throws Throwable {
            if (LegacySmokeIc2Classic.loaded()) { classicStep(mc); return; }
            if (at(120)) { // the machines the server placed at tick 40, with what IC2's own packets said about them
                REPORT.put("machines", machineState(mc.level));
                var looks = new LinkedHashMap<String, String>();
                for (int i = 0; i < MACHINES.length; i++)
                    looks.put(MACHINES[i], mc.level.getBlockEntity(MACHINE_POS[i]) instanceof LegacyBridgeBlockEntity b ? b.look() : null);
                REPORT.put("looks", looks);
                shot(mc);
            }
            if (at(122)) {
                mc.player.connection.sendCommand("legacymods report"); // the client's own command, not the server's
                REPORT.put("reportZip", reportZip(mc.getUser().getName()));
            }
            if (ready(130, 150, mc.gui.screen() == null)) { // right-click the BatBox: the server opens its window
                var hit = new BlockHitResult(Vec3.atCenterOf(BATBOX).add(0, 0, 0.5), Direction.SOUTH, BATBOX, false);
                REPORT.put("batboxClick", String.valueOf(mc.gameMode.useItemOn(mc.player, InteractionHand.MAIN_HAND, hit)));
            }
            if (ready(160, 182, mc.gui.screen() instanceof LegacyScreen)) {
                var s = mc.gui.screen();
                REPORT.put("window", s == null ? null : s.getClass().getSimpleName());
                REPORT.put("windowLegacyGui", s instanceof LegacyScreen ls ? ls.legacyGuiName() : null);
                shot(mc);
            }
            if (ready(170, 183, mc.gui.screen() instanceof LegacyScreen) && mc.gui.screen() instanceof LegacyScreen ls) ls.showcaseClickButtons(); // IC2's redstone mode button
            if (at(185)) { shot(mc); if (mc.player.containerMenu != mc.player.inventoryMenu) mc.player.closeContainer(); }
            // CompactSolars' window: the sun icon and "8 EU/t" come from the server's window property (theSunIsVisible) reaching this client's tile
            if (at(190) && mc.level.getBlockEntity(SOLAR) instanceof LegacyBridgeBlockEntity) {
                var hit = new BlockHitResult(Vec3.atCenterOf(SOLAR).add(0, 0, 0.5), Direction.SOUTH, SOLAR, false);
                REPORT.put("solarClick", String.valueOf(mc.gameMode.useItemOn(mc.player, InteractionHand.MAIN_HAND, hit)));
            }
            if (at(220) && REPORT.containsKey("solarClick")) {
                var s = mc.gui.screen();
                Object sun = null;
                if (s instanceof LegacyScreen ls && ls.legacyGui() != null) try {
                    Object container = LegacySmokeMachines.slot(ls.legacyGui(), "container"), tile = LegacySmokeMachines.slot(container, "tile");
                    sun = LegacySmokeMachines.slot(tile, "theSunIsVisible");
                } catch (ReflectiveOperationException ex) { sun = ex.toString(); }
                REPORT.put("solarWindow", (s instanceof LegacyScreen ls ? ls.legacyGuiName() : String.valueOf(s)) + " sun " + sun);
                shot(mc);
                if (mc.player.containerMenu != mc.player.inventoryMenu) mc.player.closeContainer();
            }
            // ProjectE's transmutation table has no tile entity: its window opens from the block's own onActivated, the screen is the mod's GUITransmutation
            if (at(240) && mc.level.getBlockState(TABLE).getBlock() instanceof LegacyBridgeBlock) {
                var hit = new BlockHitResult(Vec3.atCenterOf(TABLE).add(0, 0, 0.5), Direction.SOUTH, TABLE, false);
                REPORT.put("tableClick", String.valueOf(mc.gameMode.useItemOn(mc.player, InteractionHand.MAIN_HAND, hit)));
            }
            if (at(270) && REPORT.containsKey("tableClick")) {
                var s = mc.gui.screen();
                REPORT.put("tableWindow", s instanceof LegacyScreen ls ? ls.legacyGuiName() : String.valueOf(s));
                if (s instanceof LegacyScreen ls && ls.legacyGui() != null) REPORT.put("tableKnowledge", LegacyMpProjectE.knowledgeCheck(ls)); // before typing: the typed "xe" filters the list
                if (s instanceof LegacyScreen ls && ls.legacyGui() != null) REPORT.put("tableTyping", ls.typingCheck("textBoxFilter"));
                shot(mc);
                if (s instanceof LegacyScreen ls && ls.legacyGui() != null) LegacyMpProjectE.searchFor(ls, "diamond");
            }
            if (ticks > 270 && ticks < 284 && mc.gui.screen() instanceof LegacyScreen ls && mc.player.containerMenu instanceof LegacyMenu m && ls.legacyContainer != null && REPORT.get("tableTyping") instanceof String typed) {
                var diamond = net.minecraft.world.item.Items.DIAMOND;
                if (at(272)) { // each click is the game's own, so the client's half and the server's both run
                    String offered = LegacyMpProjectE.offered(m, ls.legacyContainer);
                    int slot = LegacyMpProjectE.tableSlot(m, ls.legacyContainer, "SlotOutput", diamond);
                    if (slot >= 0) mc.gameMode.handleContainerInput(m.containerId, slot, 0, ContainerInput.PICKUP, mc.player);
                    boolean only = offered.contains("diamond") && java.util.Arrays.stream(offered.replaceAll("[\\[\\] ]", "").split(",")).allMatch(n -> n.contains("diamond"));
                    REPORT.put("tableTyping", (only && slot >= 0 ? typed : "FAIL " + typed) + "; searched diamond: offered " + offered);
                }
                else if (at(275)) { // by now the server has had its say about what is on the cursor
                    boolean got = m.getCarried().is(diamond);
                    REPORT.put("tableTyping", (got ? typed : "FAIL " + typed) + "; taken " + m.getCarried());
                    int burn = LegacyMpProjectE.tableSlot(m, ls.legacyContainer, "SlotConsume", null);
                    if (got && burn >= 0) mc.gameMode.handleContainerInput(m.containerId, burn, 0, ContainerInput.PICKUP, mc.player);
                }
                else if (at(277)) {
                    REPORT.put("tableTyping", (m.getCarried().isEmpty() ? typed : "FAIL " + typed) + "; burned, cursor now " + m.getCarried());
                    mc.player.closeContainer();
                }
            }
            if (at(284) && REPORT.get("tableTyping") instanceof String typed && !typed.contains("burned")) { // whatever the table did, the next part starts without its window
                REPORT.put("tableTyping", "FAIL not finished: " + typed);
                if (mc.gui.screen() instanceof LegacyScreen ls && ls.legacyGuiName().endsWith("GUITransmutation")) mc.player.closeContainer();
            }
            // Thaumcraft's arcane workbench: its own GuiArcaneWorkbench opens on the client (the window, not the vis)
            if (ready(278, 286, mc.gui.screen() == null) && mc.level.getBlockState(BENCH).getBlock() instanceof LegacyBridgeBlock) {
                var hit = new BlockHitResult(Vec3.atCenterOf(BENCH).add(0, 0, 0.5), Direction.SOUTH, BENCH, false);
                REPORT.put("benchClick", ticks + " " + String.valueOf(mc.gameMode.useItemOn(mc.player, InteractionHand.MAIN_HAND, hit)));
            }
            // Baubles' key press sends PacketOpenBaublesInventory; the server opens ContainerPlayerExpanded, the client shows the mod's GuiPlayerExpanded
            if (ready(288, 298, mc.gui.screen() instanceof LegacyScreen) && REPORT.containsKey("benchClick")) {
                var s = mc.gui.screen();
                REPORT.put("benchWindow", s instanceof LegacyScreen ls ? ls.legacyGuiName() : String.valueOf(s));
                shot(mc);
                if (mc.player.containerMenu != mc.player.inventoryMenu) mc.player.closeContainer();
                var ring = BuiltInRegistries.ITEM.getOptional(Identifier.fromNamespaceAndPath("baubles", "ring")).orElse(null);
                if (ring instanceof LegacyBridgeItem ri) try {
                    ClassLoader cl = ri.legacy().getClass().getClassLoader();
                    // press the real key: Baubles polls it in its client player tick and only sends when inGameHasFocus is set
                    var kb = (legacybridge.v1122.net.minecraft.client.settings.KeyBinding) Class.forName("baubles.client.ClientProxy", true, cl).getField("KEY_BAUBLES").get(null);
                    var km = (KeyMapping) kb.legacyBridgeHandle;
                    KeyMapping.click(km.getKey());
                    REPORT.put("baublesKey", "pressed " + km.getKey().getName());
                } catch (ReflectiveOperationException ex) { REPORT.put("baublesKey", ex.toString()); }
            }
            if (ready(300, 312, mc.gui.screen() instanceof LegacyScreen) && REPORT.containsKey("baublesKey")) {
                var s = mc.gui.screen();
                REPORT.put("baublesWindow", s instanceof LegacyScreen ls ? ls.legacyGuiName() : String.valueOf(s));
                shot(mc);
                if (mc.player.containerMenu != mc.player.inventoryMenu) mc.player.closeContainer();
            }
            // use the tablet once it is in the off hand (the treetap tap is done): the window must open with the mod's own client half
            if (ticks >= 300 && ticks < 325 && mc.gui.screen() == null && (!REPORT.containsKey("baublesKey") || REPORT.containsKey("baublesWindow")) && !REPORT.containsKey("tabletClick") && REPORT.containsKey("treetapClick") && BuiltInRegistries.ITEM.getKey(mc.player.getOffhandItem().getItem()).getPath().equals("item.pe_transmutation_tablet"))
                REPORT.put("tabletClick", ticks + " " + mc.gameMode.useItem(mc.player, InteractionHand.OFF_HAND));
            if (REPORT.get("tabletClick") instanceof String tc && !REPORT.containsKey("tabletWindow") && ticks >= Integer.parseInt(tc.split(" ")[0]) + 20) {
                var s = mc.gui.screen();
                REPORT.put("tabletWindow", s instanceof LegacyScreen ls ? ls.legacyGuiName() : String.valueOf(s));
                shot(mc);
                if (s instanceof LegacyScreen ls && ls.legacyGui() != null) REPORT.put("tabletClosesOnE", ls.closesOnE("textBoxFilter"));
                if (mc.player.containerMenu != mc.player.inventoryMenu) mc.player.closeContainer();
            }
            // tap the resin spot once the treetap has reached this client's hand (whenever that is: a slow client's clock drifts): IC2 plays its sound on the client side of onItemUse
            if (ticks >= 200 && ticks < 330 && !REPORT.containsKey("treetapClick") && BuiltInRegistries.ITEM.getKey(mc.player.getMainHandItem().getItem()).getPath().equals("treetap")) {
                var hit = new BlockHitResult(Vec3.atCenterOf(RUBBER).add(0, 0, 0.5), Direction.SOUTH, RUBBER, false);
                REPORT.put("treetapClick", mc.player.getMainHandItem() + " " + mc.gameMode.useItemOn(mc.player, InteractionHand.MAIN_HAND, hit));
            }
            // turn the macerator with the electric wrench once it is in hand (clicked on its east face, which it doesn't face)
            if (ticks >= 280 && ticks < 293 && !REPORT.containsKey("wrenchClick") && BuiltInRegistries.ITEM.getKey(mc.player.getMainHandItem().getItem()).getPath().equals("electric_wrench")) {
                var hit = new BlockHitResult(Vec3.atCenterOf(MACERATOR).add(0.5, 0, 0), Direction.EAST, MACERATOR, false);
                REPORT.put("wrenchClick", ticks + " " + mc.gameMode.useItemOn(mc.player, InteractionHand.MAIN_HAND, hit));
            }
            // mine the floor stone with the drill once it is in hand: IC2 swaps the block's break sound for its own (Forge's PlaySoundEvent)
            if (ticks >= 405 && ticks < 500 && !mc.level.getBlockState(DRILL_FLOOR).isAir() && BuiltInRegistries.ITEM.getKey(mc.player.getMainHandItem().getItem()).getPath().equals("drill")) {
                mc.player.setXRot(90F);
                mc.gameMode.continueDestroyBlock(DRILL_FLOOR, Direction.UP);
                REPORT.putIfAbsent("drillStart", ticks);
                REPORT.put("drillLast", ticks + " " + mc.level.getBlockState(DRILL_FLOOR));
            }
            // i136: place each block the server puts in the hand against the floor, and record what the sound engine was asked to play
            for (int i = 0; i < PLACE_ITEMS.length; i++) {
                String name = PLACE_ITEMS[i].getPath();
                if (ticks >= 460 && ticks < 640 && !REPORT.containsKey("place_" + name) && BuiltInRegistries.ITEM.getKey(mc.player.getMainHandItem().getItem()).equals(PLACE_ITEMS[i])) {
                    var floor = BASE.offset(-3 - i, -1, -2);
                    var hit = new BlockHitResult(Vec3.atCenterOf(floor).add(0, 0.5, 0), Direction.UP, floor, false);
                    LegacySounds.SEEN.clear();
                    REPORT.put("place_" + name, mc.gameMode.useItemOn(mc.player, InteractionHand.MAIN_HAND, hit) + " placed " + mc.level.getBlockState(floor.above()).getBlock());
                    REPORT.put("placeSounds_" + name, LegacySounds.SEEN.stream().filter(x -> x.contains(".place")).toList());
                    REPORT.put("placeTick_" + name, ticks);
                }
                if (REPORT.get("placeTick_" + name) instanceof Integer t && ticks == t + 12) REPORT.put("placeSoundsLater_" + name, LegacySounds.SEEN.stream().filter(x -> x.contains(".place")).toList());
            }
            if (at(462)) { // a mod's own looping sound object plays until the mod stops it (Portal Gun's portal hum)
                loop = new legacybridge.v1122.net.minecraft.client.audio.PositionedSoundRecord(new legacybridge.v1122.net.minecraft.util.SoundEvent(new ResourceLocation("minecraft:block.beacon.ambient")),
                        legacybridge.v1122.net.minecraft.util.SoundCategory.BLOCKS, 1F, 1F, true, 0, legacybridge.v1122.net.minecraft.client.audio.ISound.AttenuationType.LINEAR, (float) mc.player.getX(), (float) mc.player.getY(), (float) mc.player.getZ());
                SoundHandler.LEGACY_BRIDGE.func_147682_a(loop);
            }
            if (at(480)) {
                REPORT.put("loopPlaying", SoundHandler.LEGACY_BRIDGE.func_147692_c(loop));
                SoundHandler.LEGACY_BRIDGE.func_147683_b(loop);
            }
            if (at(490)) REPORT.put("loopAfterStop", SoundHandler.LEGACY_BRIDGE.func_147692_c(loop));
            if (at(515)) REPORT.put("soundsPlayed", List.copyOf(LegacySounds.LOGGED));
            if (ticks >= 200 && ticks <= 280) {
                for (var ent : mc.level.entitiesForRendering())
                    if (ent instanceof LegacyBridgeEntity b && BuiltInRegistries.ENTITY_TYPE.getKey(b.getType()).getPath().contains("dynamite") && dynamiteSeen.add(b.getId()))
                        REPORT.put("dynamite" + b.getId(), "tick " + ticks + " at " + b.position() + " legacy " + b.legacy());
                if (at(212)) shot(mc);
            }
            // board the boat once the server's teleport has put this player next to it (this client's clock runs ahead of the
            // server's by its join delay, so a fixed tick could click from the old place, out of reach); retried while not riding
            if (ticks >= 330 && ticks < 375 && mc.player.getVehicle() == null && at(330 + (ticks - 330) / 2 * 2)) {
                for (var ent : mc.level.entitiesForRendering())
                    if (ent instanceof LegacyBridgeEntity b && BuiltInRegistries.ENTITY_TYPE.getKey(b.getType()).getPath().contains("boat")
                            && (boat == null || b.distanceTo(mc.player) < boat.distanceTo(mc.player))) boat = b;
                REPORT.put("boatSeen", boat == null ? null : BuiltInRegistries.ENTITY_TYPE.getKey(boat.getType()) + " at " + boat.position() + " legacy " + boat.legacy());
                if (boat != null && boat.distanceTo(mc.player) < 3) REPORT.put("boatInteract", String.valueOf(mc.gameMode.interact(mc.player, boat,
                        new EntityHitResult(boat, boat.position()), InteractionHand.MAIN_HAND)));
            }
            // row once aboard (forward held before boarding would walk the player away from the boat)
            if (ticks >= 330 && ticks < 375 && mc.player.getVehicle() != null && !REPORT.containsKey("ridingAfterClick")) { // not reached.add(340): a boarding retry at 340 uses that up
                REPORT.put("ridingAfterClick", String.valueOf(mc.player.getVehicle()));
                REPORT.put("boardedAt", ticks);
                boatFrom = boat == null ? null : boat.position();
                mc.options.setCameraType(net.minecraft.client.CameraType.THIRD_PERSON_BACK);
                KeyMapping.set(mc.options.keyUp.getKey(), true);
            }
            if (at(380)) {
                REPORT.putIfAbsent("ridingAfterClick", String.valueOf(mc.player.getVehicle()));
                KeyMapping.set(mc.options.keyUp.getKey(), false);
                REPORT.put("boatRowedOnClient", boat == null || boatFrom == null ? -1 : boat.position().distanceTo(boatFrom));
                shot(mc);
            }
            if (at(385)) KeyMapping.set(mc.options.keyShift.getKey(), true);
            if (ticks >= 391 && (mc.player.getVehicle() == null || ticks >= 435) && reached.add(391)) KeyMapping.set(mc.options.keyShift.getKey(), false); // held until out: a short press reaches a stuttering server as down and up in one tick
            if (ticks >= 400 && (mc.player.getVehicle() == null || ticks >= 435) && reached.add(400)) { REPORT.put("ridingAfterSneak", String.valueOf(mc.player.getVehicle())); mc.options.setCameraType(net.minecraft.client.CameraType.FIRST_PERSON); }
            if (reached.contains(400) && at(410) && ModList.get().isLoaded("jei")) {
                REPORT.put("jei", LegacyJeiPlugin.recipeCounts());
                if (ModList.get().isLoaded("unidict")) REPORT.put("jeiCopper", LegacyJeiPlugin.shown("ingotCopper") + " " + LegacyJeiPlugin.shown("dustCopper"));
                REPORT.put("jeiMaceratorShown", LegacyJeiPlugin.showCategories(List.of("macerator")));
            }
            if (at(445)) REPORT.put("quarry", quarrySeen(mc)); // what BuildCraft's own packets told this client about the quarry
            if (at(446)) REPORT.put("batteryTooltip", tooltip(mc, new ItemStack(BuiltInRegistries.ITEM.getValue(Identifier.fromNamespaceAndPath("ic2", "re_battery"))))); // IC2's EU line comes from its ItemTooltipEvent handler
            if (at(450)) { shot(mc); if (mc.gui.screen() != null) mc.gui.setScreen(null); }
            if (at(455)) { // one block per tick number: a second at(455) never runs
                legacybridge.v1122.net.minecraftforge.common.MinecraftForge.EVENT_BUS.register(new RenderTickProbe());
                jetFrom = mc.player.getY();
                KeyMapping.set(mc.options.keyJump.getKey(), true);
            }
            if (at(485)) { // jump held 30 ticks with IC2's jetpack on: a plain jump peaks at 1.25 blocks
                KeyMapping.set(mc.options.keyJump.getKey(), false);
                REPORT.put("jetpackRise", mc.player.getY() - jetFrom);
                REPORT.put("renderTickStale", RenderTickProbe.stale);
                REPORT.put("renderTick", RenderTickProbe.starts + "/" + RenderTickProbe.ends + " fov " + RenderTickProbe.fov + " mouse " + RenderTickProbe.mouse + " real " + mc.options.fov().get() + "/" + mc.options.sensitivity().get().floatValue());
                REPORT.put("jetpackChest", String.valueOf(mc.player.getItemBySlot(EquipmentSlot.CHEST)));
            }
            boolean gs = graviSuite();
            // GraviSuite, each step once its item has reached this client (the client's clock runs ahead of the server's by its join delay);
            // keys are held for real client ticks: a slow client skips server ticks, and IC2 sends its key state once per client tick.
            // IC2's mode-switch key held while right-clicking the advanced drill switches its mode (the server's keyboard state comes from the client's key packets)
            var hand = BuiltInRegistries.ITEM.getKey(mc.player.getMainHandItem().getItem()).toString();
            if (gs && ticks >= 510 && keyFrom < 0 && !REPORT.containsKey("modeKey") && hand.equals("gravisuite:advanceddrill")) { REPORT.put("drillTooltip", tooltip(mc, mc.player.getMainHandItem())); REPORT.put("modeKey", hold(mc, "mode switch", true)); keyFrom = clientTicks; }
            if (keyFrom >= 0 && clientTicks - keyFrom == 5) REPORT.put("toolUse", String.valueOf(mc.gameMode.useItem(mc.player, InteractionHand.OFF_HAND)));
            if (keyFrom >= 0 && clientTicks - keyFrom == 4) REPORT.put("drillUse", String.valueOf(mc.gameMode.useItem(mc.player, InteractionHand.MAIN_HAND)));
            if (keyFrom >= 0 && clientTicks - keyFrom == 8) { hold(mc, "mode switch", false); keyFrom = Integer.MIN_VALUE; }
            // the gravi chestplate: its fly key (pressed for 3 client ticks, as a real press) turns the jetpack on, then jump held 30 ticks lifts the player
            var chest = BuiltInRegistries.ITEM.getKey(mc.player.getItemBySlot(EquipmentSlot.CHEST).getItem()).toString();
            if (gs && ticks >= 510 && flyFrom < 0 && !REPORT.containsKey("flyKey") && chest.equals("gravisuite:gravichestplate")) { REPORT.put("flyKey", hold(mc, "gravi fly", true)); flyFrom = clientTicks; }
            if (flyFrom >= 0 && clientTicks - flyFrom == 3) hold(mc, "gravi fly", false);
            if (flyFrom >= 0 && clientTicks - flyFrom == 10) { jetFrom = mc.player.getY(); KeyMapping.set(mc.options.keyJump.getKey(), true); }
            if (flyFrom >= 0 && clientTicks - flyFrom == 40) {
                KeyMapping.set(mc.options.keyJump.getKey(), false);
                REPORT.put("graviRise", mc.player.getY() - jetFrom);
                // GraviSuite's HUD (its RenderTickEvent listener) drew its energy % and jetpack lines through the legacy font
                REPORT.put("graviHud", List.copyOf(LegacyGuiDraw.RECENT_TEXT));
            }
            // hover: IC2's JetpackLogic switches it with jump + IC2's mode-switch key while the jetpack is on (GraviSuite has no other flight mode)
            if (flyFrom >= 0 && clientTicks - flyFrom == 45) { hold(mc, "mode switch", true); KeyMapping.set(mc.options.keyJump.getKey(), true); }
            if (flyFrom >= 0 && clientTicks - flyFrom == 52) { hold(mc, "mode switch", false); KeyMapping.set(mc.options.keyJump.getKey(), false); }
            if (flyFrom >= 0 && clientTicks - flyFrom == 60) {
                REPORT.put("graviHover", String.valueOf(LegacyStacks.toLegacy(mc.player.getItemBySlot(EquipmentSlot.CHEST)).func_77978_p()));
                REPORT.put("soundsPlayedGs", List.copyOf(LegacySounds.LOGGED));
                REPORT.put("graviHudHover", List.copyOf(LegacyGuiDraw.RECENT_TEXT));
                flyFrom = Integer.MIN_VALUE;
            }
            // EnderStorage: right-click the chest; its frequency reached the client by the mod's ES packet and the window shows the shared contents
            if (ticks >= 515 && ticks <= 560 && mc.level.getBlockState(ENDER).getBlock() instanceof LegacyBridgeBlock) { // held every tick: the server's copy of the look arrives late on a slow client
                if (ticks < 530 && mc.player.containerMenu != mc.player.inventoryMenu) mc.player.closeContainer();
                var to = Vec3.atCenterOf(ENDER).subtract(mc.player.getEyePosition()); // the mod ray-traces the chest from the player's eyes: look at it
                mc.player.setYRot((float) Math.toDegrees(Math.atan2(-to.x, to.z)));
                mc.player.setXRot((float) -Math.toDegrees(Math.atan2(to.y, Math.hypot(to.x, to.z))));
                REPORT.put("enderAimed", true);
            }
            if (at(540) && REPORT.containsKey("enderAimed")) {
                var hit = new BlockHitResult(Vec3.atCenterOf(ENDER).add(0, 0, 0.5), Direction.SOUTH, ENDER, false);
                REPORT.put("enderClick", String.valueOf(mc.gameMode.useItemOn(mc.player, InteractionHand.MAIN_HAND, hit)));
                try { REPORT.put("enderClientFrequency", String.valueOf(LegacySmokeMachines.slot(((LegacyBridgeBlockEntity) mc.level.getBlockEntity(ENDER)).legacy(), "frequency"))); }
                catch (ReflectiveOperationException | RuntimeException ex) { REPORT.put("enderClientFrequency", "error " + ex); }
            }
            if (at(570) && REPORT.containsKey("enderClick")) {
                var s = mc.gui.screen();
                REPORT.put("enderWindow", s instanceof LegacyScreen ls ? ls.legacyGuiName() : String.valueOf(s));
                var slot3 = mc.player.containerMenu.slots.size() > 3 ? mc.player.containerMenu.getSlot(3).getItem() : ItemStack.EMPTY;
                REPORT.put("enderPending", String.valueOf(legacybridge.v1122.net.minecraft.client.Minecraft.legacyBridgePending));
                REPORT.put("enderSlot3", BuiltInRegistries.ITEM.getKey(slot3.getItem()) + "x" + slot3.getCount());
                shot(mc);
                if (mc.player.containerMenu != mc.player.inventoryMenu) mc.player.closeContainer();
            }
            if (ticks >= baseEnd) for (var ent : mc.level.entitiesForRendering()) if (ent instanceof LegacyBridgeEntity b && b.legacy() != null) { // World.setEntityState's byte on the client's own copies
                if (b.legacy() instanceof legacybridge.v1122.net.minecraft.entity.passive.EntityAnimal a && a.field_70737_aN > 0) {
                    if (!REPORT.containsKey("stateHurt")) { mc.player.lookAt(net.minecraft.commands.arguments.EntityAnchorArgument.Anchor.EYES, b.position().add(0, 0.3, 0)); hurtShot = ticks + 2; }
                    REPORT.put("stateHurt", a.getClass().getSimpleName()); // hurtShot: it is drawn red
                }
                if (b.legacy() instanceof legacybridge.v1122.net.minecraft.entity.passive.EntityAnimal a && a.field_70737_aN == 0 && Math.hypot(b.getX() - b.xo, b.getZ() - b.zo) > 0.03) // walking: do its legs swing?
                    REPORT.merge(a.field_70721_aZ > 0.02F ? "legsSwung" : "legsStill", 1, (x, y) -> (Integer) x + (Integer) y);
                if (b.legacy().getClass().getSimpleName().equals("EntityArcaneBore") && LegacySmokeThaumcraft.mpDigging(b.legacy())) {
                    if (!REPORT.containsKey("stateBore")) toastShot = ticks + 20;
                    if (!REPORT.containsKey("stateBore")) legacybridge.v1122.net.minecraft.client.Minecraft.func_71410_x().func_193033_an().func_192988_a(LegacySmokeThaumcraft.mpToast());
                    REPORT.put("stateBore", "digging, getEntityByID finds it " + (LegacyWorlds.get(mc.level).func_73045_a(b.getId()) == b.legacy()));
                }
            }
            if (ticks == toastShot) shot(mc); // the research toast, top right
            if (ticks == hurtShot) shot(mc);
            if (chickens()) for (int x : new int[] {20, 50, 75, 85, 98, 120, 140, 150}) if (at(baseEnd + x)) chickensStep(mc, x);
            if (LegacyMpBuildCraft.loaded()) part(bcAt, LegacyMpBuildCraft.LENGTH, t -> LegacyMpBuildCraft.client(mc, t, REPORT));
            if (LegacyMpProjectE.loaded()) part(peAt, LegacyMpProjectE.LENGTH, t -> LegacyMpProjectE.Client.client(mc, t, REPORT));
            if (LegacyMpPortalGun.loaded()) part(pgAt, LegacyMpPortalGun.LENGTH, t -> LegacyMpPortalGun.Client.client(mc, t, clientTicks, REPORT));
            if (LegacyMpPortalGun.loaded() && at(pgAt + LegacyMpPortalGun.WAIT + 130)) shot(mc); // facing the orange portal
            if (LegacyMpCombat.loaded()) part(cbAt, LegacyMpCombat.LENGTH, t -> LegacyMpCombat.Client.client(mc, t, REPORT));
            if (LegacyMpJei.loaded()) part(jeAt, LegacyMpJei.LENGTH, t -> LegacyMpJei.Client.client(mc, t, REPORT));
            if (LegacyMpAether.loaded()) part(aeAt, LegacyMpAether.LENGTH, t -> LegacyMpAether.Client.client(mc, t, REPORT));
            if (LegacyMpAetherMachines.loaded()) part(maAt, LegacyMpAetherMachines.LENGTH, t -> LegacyMpAetherMachines.Client.client(mc, t, REPORT));
            if (LegacyMpAetherBoss.loaded()) part(abAt, LegacyMpAetherBoss.LENGTH, t -> LegacyMpAetherBoss.Client.client(mc, t, REPORT));
            if (LegacyMpAetherLords.loaded()) part(alAt, LegacyMpAetherLords.LENGTH, t -> LegacyMpAetherLords.Client.client(mc, t, REPORT));
            if (LegacyMpAetherPlayer.loaded()) part(apAt, LegacyMpAetherPlayer.LENGTH, t -> LegacyMpAetherPlayer.Client.client(mc, t, REPORT));
            if (LegacyMpLabels.loaded()) part(lbAt, LegacyMpLabels.LENGTH, t -> LegacyMpLabels.Client.client(mc, t, REPORT));
            if (LegacyMpMoCreatures.loaded()) part(moAt, LegacyMpMoCreatures.LENGTH, t -> LegacyMpMoCreatures.Client.client(mc, t, REPORT));
            if (LegacyMpOpenBlocks.loaded()) part(obAt, LegacyMpOpenBlocks.LENGTH, t -> LegacyMpOpenBlocks.Client.client(mc, t, REPORT));
            if (LegacyMpMystcraft.loaded()) part(msAt, LegacyMpMystcraft.LENGTH, t -> LegacyMpMystcraft.Client.client(mc, t, REPORT));
            if (LegacyMpBones.loaded()) part(cbnAt, LegacyMpBones.LENGTH, t -> LegacyMpBones.Client.client(mc, t, REPORT));
            if (LegacyMpLogistics.loaded()) part(lpAt, LegacyMpLogistics.LENGTH, t -> LegacyMpLogistics.Client.client(mc, t, REPORT));
            if (endAt > baseEnd ? at(endAt - 5) : gs ? REPORT.containsKey("graviHover") || at(700) : at(585)) { REPORT.put("stillConnected", mc.getConnection() != null && mc.player != null); memoryAndPacks(mc); }
        }

        /** Legacy worlds of levels this client has left are gone; a rescan of the resource packs (the pack screen, a language change) doesn't make the assets again. */
        private static void memoryAndPacks(Minecraft mc) throws java.io.IOException {
            REPORT.put("legacyMods", LegacyStatus.snapshot());
            REPORT.put("legacyWorlds", LegacyWorlds.count());
            REPORT.put("iconless", LegacyIconCheck.run(mc));
            var marker = net.neoforged.fml.loading.FMLPaths.GAMEDIR.get().resolve("legacybridge").resolve("generated-assets").resolve("mp-marker");
            Files.writeString(marker, "");
            long from = System.nanoTime();
            mc.getResourcePackRepository().reload();
            REPORT.put("packRescanMs", (System.nanoTime() - from) / 1_000_000);
            REPORT.put("packRescan", Files.deleteIfExists(marker) ? "kept" : "made again");
            done = true;
            mc.reloadResourcePacks().whenCompleteAsync((r, e) -> { // as a language change or a new resource pack does: every picture must still be there
                if (e != null) REPORT.put("iconlessAfterReload", e.toString());
                else try { REPORT.put("iconlessAfterReload", LegacyIconCheck.run(mc)); } catch (RuntimeException x) { REPORT.put("iconlessAfterReload", x.toString()); }
                finish(mc);
            }, mc);
        }

        /** The stack's tooltip lines as the inventory screen would show them. */
        private static List<String> tooltip(Minecraft mc, ItemStack stack) {
            return stack.getTooltipLines(net.minecraft.world.item.Item.TooltipContext.of(mc.level), mc.player, net.minecraft.world.item.TooltipFlag.NORMAL).stream().map(Component::getString).toList();
        }

        /** Press or release the first key binding whose name has that word (a legacy mod's own key: IC2's mode switch, GraviSuite's fly key); its name, or null. */
        private static String hold(Minecraft mc, String word, boolean down) {
            for (var k : mc.options.keyMappings)
                if (k.getName().toLowerCase(java.util.Locale.ROOT).contains(word)) { KeyMapping.set(k.getKey(), down); return k.getName() + " (" + k.getKey() + ")"; }
            return null;
        }

        /** The quarry as this client has it: its frame blocks, and its client tile entity's task and drill (set only from the server's packets). */
        private static Map<String, Object> quarrySeen(Minecraft mc) {
            Map<String, Object> out = new LinkedHashMap<>();
            var q = QUARRY_GEN.east(4);
            int frames = 0;
            for (var p : BlockPos.betweenClosed(q.offset(0, 0, -6), q.offset(12, 5, 6)))
                if (BuiltInRegistries.BLOCK.getKey(mc.level.getBlockState(p).getBlock()).getPath().equals("frame")) frames++;
            out.put("frames", frames);
            Object te = mc.level.getBlockEntity(q) instanceof LegacyBridgeBlockEntity be ? be.legacy() : null;
            out.put("tile", String.valueOf(te));
            if (te != null) for (String f : new String[] {"currentTask", "drillPos"})
                try { out.put(f, String.valueOf(te.getClass().getField(f).get(te))); } catch (ReflectiveOperationException e) { out.put(f, "no field: " + e); }
            return out;
        }

        static void shot(Minecraft mc) {
            mc.gui.hud.getChat().clearMessages(false);
            net.minecraft.client.Screenshot.grab(mc, false);
            REPORT.put("screenshot@" + ticks, true);
        }


        /** Chickens + Roost: the client right-clicks the chicken (catcher, then analyzer) and works the roost's window with clicks. */
        private static void chickensStep(Minecraft mc, int t) {
            var player = mc.player;
            if (t == 20 || t == 50) { // the server put the catcher, then the analyzer, in the hand and a chicken within reach
                for (var e : mc.level.getEntities((Entity) null, new AABB(CHICKEN_AT).inflate(3, 2, 3), x -> x instanceof LegacyBridgeEntity))
                    { REPORT.put(t == 20 ? "catcherClick" : "analyzerClick", String.valueOf(mc.gameMode.interact(player, e, new EntityHitResult(e), InteractionHand.MAIN_HAND)) + " on " + e.getClass().getSimpleName()); break; }
            }
            if (t == 150) for (var at : new BlockPos[] {BREED_A, BREED_B}) // feed both parents the seeds in hand
                for (var e : mc.level.getEntities((Entity) null, new AABB(at).inflate(0.4, 1, 0.4), x -> x instanceof LegacyBridgeEntity))
                    { REPORT.put("breedClick" + at.getX(), String.valueOf(mc.gameMode.interact(player, e, new EntityHitResult(e), InteractionHand.MAIN_HAND))); break; }
            if (t == 75) { // the roost, right-clicked from the east
                var hit = new BlockHitResult(Vec3.atCenterOf(CHICKEN_ROOST).add(0.5, 0, 0), Direction.EAST, CHICKEN_ROOST, false);
                REPORT.put("roostClick", String.valueOf(mc.gameMode.useItemOn(player, InteractionHand.MAIN_HAND, hit)));
            }
            if (t == 85) { // the window is open: pick the chicken item up, drop it in the roost's chicken slot (its other 4 slots are output only)
                var menu = player.containerMenu;
                var s = mc.gui.screen();
                REPORT.put("roostWindow", s == null ? null : s.getClass().getSimpleName());
                REPORT.put("roostSlots", menu.slots.size());
                int own = -1;
                for (int i = 0; i < menu.slots.size(); i++) if (menu.slots.get(i).container != player.getInventory()) { own = i; break; }
                REPORT.put("roostFirstSlot", own);
                if (own >= 0) for (String[] put : new String[][] {{"roost:chicken", "0"}}) {
                    int from = -1;
                    for (int i = 0; i < menu.slots.size(); i++) if (menu.slots.get(i).container == player.getInventory() && BuiltInRegistries.ITEM.getKey(menu.slots.get(i).getItem().getItem()).toString().equals(put[0])) { from = i; break; }
                    REPORT.put("click_" + put[0], from);
                    if (from < 0) continue;
                    mc.gameMode.handleContainerInput(menu.containerId, from, 0, ContainerInput.PICKUP, player);
                    mc.gameMode.handleContainerInput(menu.containerId, own + Integer.parseInt(put[1]), 0, ContainerInput.PICKUP, player);
                }
            }
            if (t == 98) { // the server set the timer halfway at 90 (before the drop at 100 resets it): the progress bar as the client's window got it
                Object te = mc.level.getBlockEntity(CHICKEN_ROOST) instanceof LegacyBridgeBlockEntity b ? b.legacy() : null;
                try { REPORT.put("roostProgress", te == null ? "no tile" : String.valueOf(call(te, "getProgress"))); } catch (RuntimeException ex) { REPORT.put("roostProgress", ex.toString()); }
            }
            if (t == 120) { // the server made the drop due at 100: the output as the client sees it
                var menu = player.containerMenu;
                var seen = new ArrayList<String>();
                for (int i = 0; i < menu.slots.size(); i++) if (menu.slots.get(i).container != player.getInventory() && !menu.slots.get(i).getItem().isEmpty()) seen.add(i + "=" + BuiltInRegistries.ITEM.getKey(menu.slots.get(i).getItem().getItem()) + "x" + menu.slots.get(i).getItem().getCount());
                REPORT.put("roostSlotsSeen", seen.toString());
                shot(mc);
                for (int i = 0; i < menu.slots.size(); i++) // take the output: shift-click every non-player slot holding iron
                    if (menu.slots.get(i).container != player.getInventory() && BuiltInRegistries.ITEM.getKey(menu.slots.get(i).getItem().getItem()).getPath().equals("iron_ingot"))
                        mc.gameMode.handleContainerInput(menu.containerId, i, 0, ContainerInput.QUICK_MOVE, player);
            }
            if (t == 140) { REPORT.put("roostSlotsAfterTake", String.valueOf(player.containerMenu.slots.stream().filter(sl -> sl.container != player.getInventory() && !sl.getItem().isEmpty()).count())); player.closeContainer(); }
        }

        private static void finish(Minecraft mc) {
            done = true;
            REPORT.put("ticks", ticks);
            REPORT.put("clientTicks", clientTicks); // fewer than ticks: the client dropped ticks (a slow frame rate)
            REPORT.put("stubHits", Stub.hits().size());
            write(REPORT, "legacybridge-mp-client.json");
            mc.stop(); // multiplayer.sh sees whether the game really ends
        }
    }

    /** ProjectE: the player knows a few dozen items (diamond among them) and has 387,943 EMC, synced to the client as at login, so the table's list is full. */
    private static void teachKnowledge(ServerPlayer sp, LegacyBridgeBlockItem table) {
        try {
            ClassLoader cl = table.legacy().getClass().getClassLoader();
            Object proxy = Class.forName("moze_intel.projecte.api.ProjectEAPI", true, cl).getMethod("getTransmutationProxy").invoke(null);
            Object provider = Class.forName("moze_intel.projecte.api.proxy.ITransmutationProxy", true, cl).getMethod("getKnowledgeProviderFor", java.util.UUID.class).invoke(proxy, sp.getUUID());
            Class<?> pc = Class.forName("moze_intel.projecte.api.capabilities.IKnowledgeProvider", true, cl);
            var add = pc.getMethod("addKnowledge", legacybridge.v1122.net.minecraft.item.ItemStack.class);
            int n = 0;
            for (String id : new String[] {"diamond", "iron_ingot", "gold_ingot", "coal", "redstone", "lapis_lazuli", "emerald", "quartz", "glowstone_dust", "gunpowder", "string", "bone", "flint", "clay_ball", "brick", "stick", "paper", "sugar", "leather", "feather",
                    "cobblestone", "stone", "dirt", "sand", "gravel", "glass", "obsidian", "netherrack", "ender_pearl", "blaze_rod", "slime_ball", "snowball", "apple", "wheat", "bread", "oak_log", "oak_planks", "iron_block", "gold_block", "diamond_block"}) {
                var stack = LegacyStacks.toLegacy(new ItemStack(BuiltInRegistries.ITEM.getValue(Identifier.withDefaultNamespace(id))));
                if (stack != null && !stack.func_190926_b() && (Boolean) add.invoke(provider, stack)) n++;
            }
            pc.getMethod("setEmc", long.class).invoke(provider, 387943L);
            pc.getMethod("sync", legacybridge.v1122.net.minecraft.entity.player.EntityPlayerMP.class).invoke(provider, LegacyMenus.player(sp));
            SERVER.put("knowledgeTaught", n);
            SERVER.put("serverDiamondId", Item.func_150891_b(LegacyStacks.toLegacy(new ItemStack(net.minecraft.world.item.Items.DIAMOND)).func_77973_b())); // compare with the client's (tableKnowledge)
        } catch (ReflectiveOperationException | RuntimeException e) {
            Throwable c = e instanceof java.lang.reflect.InvocationTargetException ite && ite.getCause() != null ? ite.getCause() : e;
            LegacyBridgeMod.LOG.error("MP: teachKnowledge failed", c);
            SERVER.put("knowledgeTaught", "error " + c);
        }
    }
}
