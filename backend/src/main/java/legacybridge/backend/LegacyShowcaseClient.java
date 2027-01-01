package legacybridge.backend;

import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import java.util.List;
import java.util.TreeMap;
import legacybridge.v1122.net.minecraft.item.ItemBlock;
import legacybridge.v1122.net.minecraft.nbt.NBTTagCompound;
import legacybridge.v1122.net.minecraft.world.World;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

/**
 * Dev aid, client half of LegacyShowcase: once in the world, save two of the game's own screenshots
 * (like F2) into the game directory's screenshots/: the showcase ring, then the "Legacy: ic2" creative tab.
 */
final class LegacyShowcaseClient {
    private LegacyShowcaseClient() {}
    private static int ticks;
    private static Class<?> waitingAt;

    private static double jetpackFrom;
    private static BlockPos boatPool;
    private static LegacyBridgeEntity showBoat;
    private static Vec3 boatFrom;
    private static BlockPos jeiWorkbench;

    private static List<String> tour;
    private static int tourAt = -1, tourShots;
    private static Vec3 tourStart;

    /** -PshowcaseTour=Tinkers:8,Bones:6: several topics in one launch, each "name:its pictures" as if -Pshowcase<name>=true were given; on to the next once those are saved, or after 3 minutes. */
    private static void tour(Minecraft mc) {
        if (tour == null) tour = java.util.Arrays.stream(System.getProperty("legacybridge.showcaseTour", "").split(",")).filter(s -> !s.isBlank()).toList();
        if (tourAt >= tour.size() || (tourAt < 0 && tour.isEmpty())) return;
        String[] saved = new java.io.File(mc.gameDirectory, "screenshots").list();
        int shots = saved == null ? 0 : saved.length;
        if (tourAt >= 0) {
            var now = tour.get(tourAt).split(":");
            if (shots - tourShots < Integer.parseInt(now[1]) && ticks < 3600) return;
            LegacyBridgeMod.LOG.info("showcase tour: {} saved {} of {} pictures", now[0], shots - tourShots, now[1]);
            System.setProperty("legacybridge.showcase" + now[0], "false");
            mc.player.closeContainer();
            mc.gui.setScreen(null);
            var server = mc.getSingleplayerServer();
            var me = mc.player.getUUID();
            server.execute(() -> { // scenes are built around the player: back to the open ground of the start
                var sp = server.getPlayerList().getPlayer(me);
                if (sp != null) sp.connection.teleport(tourStart.x, tourStart.y, tourStart.z, 180F, 15F);
            });
            ticks = 180; // the world is loaded: no need for the topics' wait before tick 200
        }
        else tourStart = mc.player.position();
        tourShots = shots;
        if (++tourAt < tour.size()) System.setProperty("legacybridge.showcase" + tour.get(tourAt).split(":")[0], "true");
        else LegacyBridgeMod.LOG.info("showcase tour: done");
    }

    private static long newWorldSince, newWorldShot;

    /** -PshowcaseNewWorld=true: a brand-new world made from the title screen, as a player does, for what only shows the first time. */
    private static void newWorld(Minecraft mc, net.minecraft.client.gui.screens.Screen title) {
        newWorldSince = 1;
        var settings = new net.minecraft.world.level.LevelSettings("New World", net.minecraft.world.level.GameType.CREATIVE,
                new net.minecraft.world.level.LevelSettings.DifficultySettings(net.minecraft.world.Difficulty.NORMAL, false, false), true, net.minecraft.world.level.WorldDataConfiguration.DEFAULT);
        mc.createWorldOpenFlows().createFreshLevel("newworld-" + System.currentTimeMillis(), settings, net.minecraft.world.level.levelgen.WorldOptions.defaultWithRandomSeed(),
                net.minecraft.world.level.levelgen.presets.WorldPresets::createNormalWorldDimensions, title);
    }

    private static net.minecraft.client.gui.screens.Screen warned;

    /** NeoForge's list of mods that failed, before the title: a picture of it, then on to the world as a player would (it waits for a click). */
    static void passWarnings(Minecraft mc) {
        if (!(mc.gui.screen() instanceof net.neoforged.neoforge.client.gui.LoadingErrorScreen screen) || mc.gui.overlay() != null) return;
        if (warned != screen) { warned = screen; return; } // drawn once first
        Screenshot.grab(mc, false);
        String go = net.neoforged.fml.i18n.FMLTranslations.parseMessage("fml.button.continue.launch");
        for (var c : screen.children())
            if (c instanceof net.minecraft.client.gui.components.Button b && b.getMessage().getString().equals(go)) { b.onPress(new KeyEvent(0, 0, 0)); return; }
    }

    static void tick(ClientTickEvent.Post e) {
        Minecraft mc = Minecraft.getInstance();
        passWarnings(mc);
        if (mc.player == null || mc.level == null) { // a question before the world opens has nobody to answer it: name it
            var s = mc.gui.screen();
            if (Boolean.getBoolean("legacybridge.showcaseNewWorld") && newWorldSince == 0 && s instanceof net.minecraft.client.gui.screens.TitleScreen) { newWorld(mc, s); return; }
            if (s != null && s.getClass() != waitingAt) LegacyBridgeMod.LOG.info("showcase: waiting at {} \"{}\"", (waitingAt = s.getClass()).getName(), s.getTitle().getString());
            return;
        }
        ticks++;
        if (Boolean.getBoolean("legacybridge.showcaseNewWorld")) { // four pictures a second for the first half minute
            long now = System.currentTimeMillis();
            if (newWorldSince <= 1) newWorldSince = now;
            if (now - newWorldSince < 30000 && now - newWorldShot >= 250) { newWorldShot = now; Screenshot.grab(mc, false); }
            return;
        }
        tour(mc);
        if (!"false".equals(System.getProperty("legacybridge.showcaseGaps", "false"))) { LegacyShowcaseGaps.tick(mc, ticks); return; }
        if (Boolean.getBoolean("legacybridge.showcaseAether")) { LegacyShowcaseAether.tick(mc, ticks); return; }
        if (!System.getProperty("legacybridge.showcaseMobLife", "").isEmpty()) { LegacyShowcaseMobLife.tick(mc, ticks); return; }
        if (Boolean.getBoolean("legacybridge.showcaseCompare")) { LegacyShowcaseCompare.tick(mc, ticks); return; }
        if (!"false".equals(System.getProperty("legacybridge.showcaseMystcraft", "false"))) { LegacyShowcaseMystcraft.tick(mc, ticks); return; }
        if (ticks == 200) {
            Screenshot.grab(mc, false);
            // which bridged block states render as the missing model, and what stands in the north wall
            var set = mc.getModelManager().getBlockStateModelSet();
            java.util.Map<String, Integer> missing = new TreeMap<>();
            for (var b : LegacyRegistration.blocks().values())
                for (var st : b.getStateDefinition().getPossibleStates())
                    if (set.get(st) == set.missingModel()) missing.merge(BuiltInRegistries.BLOCK.getKey(b).toString(), 1, Integer::sum);
            LegacyBridgeMod.LOG.info("showcase: states drawn as missing model: {}", missing);
            // break/hit particles drawn pink/black (i121): the particle texture each bridged state's model gives
            java.util.Map<String, Integer> pinkParticles = new TreeMap<>();
            for (var b : LegacyRegistration.blocks().values())
                for (var st : b.getStateDefinition().getPossibleStates()) {
                    var m = set.get(st).particleMaterial();
                    if (m == null || m.sprite() == null || m.sprite().contents().name().equals(net.minecraft.client.renderer.texture.MissingTextureAtlasSprite.getLocation()))
                        pinkParticles.merge(BuiltInRegistries.BLOCK.getKey(b).toString(), 1, Integer::sum);
                }
            LegacyBridgeMod.LOG.info("showcase: states with missing particle texture: {}", pinkParticles);
            var p = mc.player.blockPosition();
            StringBuilder wall = new StringBuilder();
            for (int dx = -4; dx <= 4; dx += 2) {
                var st = mc.level.getBlockState(p.offset(dx, 0, -4));
                wall.append(st).append(set.get(st) == set.missingModel() ? " (MISSING) " : " ").append("; ");
            }
            LegacyBridgeMod.LOG.info("showcase: north wall: {}", wall);
        }
        if (Boolean.getBoolean("legacybridge.showcaseJei") && net.neoforged.fml.ModList.get().isLoaded("jei")) { // JEI's recipe for the generator
            if (ticks == 240) LegacyBridgeMod.LOG.info("showcase: JEI opened: {}", LegacyJeiPlugin.showRecipesFor(
                    LegacyContent.stack(BuiltInRegistries.ITEM.getValue(Identifier.fromNamespaceAndPath("ic2", "te")), 3)));
            if (ticks == 300) Screenshot.grab(mc, false);
            // IC2's own JEI plugin's macerator category (its @JEIPlugin, bridged)
            if (ticks == 320) LegacyBridgeMod.LOG.info("showcase: JEI legacy category macerator opened: {}", LegacyJeiPlugin.showCategories(List.of("macerator")));
            if (ticks == 380) Screenshot.grab(mc, false);
            // a category with fluid slots (-PshowcaseJeiFluids=<legacy uid>; the uids are logged)
            if (ticks == 400) LegacyBridgeMod.LOG.info("showcase: JEI legacy categories {}, {} opened: {}", LegacyJeiPlugin.uids(), System.getProperty("legacybridge.showcaseJeiFluids", "fluid_canner"),
                    LegacyJeiPlugin.showCategories(List.of(System.getProperty("legacybridge.showcaseJeiFluids", "fluid_canner"))));
            if (ticks == 460) Screenshot.grab(mc, false);
        if (Boolean.getBoolean("legacybridge.showcaseJei") && ticks == 500 && mc.getSingleplayerServer() != null) { // JEI's "+": IC2's industrial workbench, sticks from planks
            var server = mc.getSingleplayerServer();
            var id = mc.player.getUUID();
            server.execute(() -> {
                var sp = server.getPlayerList().getPlayer(id);
                if (sp == null) return;
                var at = sp.blockPosition().offset(2, 0, 0);
                var te = (LegacyBridgeBlockItem) BuiltInRegistries.ITEM.getValue(Identifier.fromNamespaceAndPath("ic2", "te"));
                var ib = (ItemBlock) te.legacy();
                LegacySmokeMachines.place(sp.level(), at, te, ib, LegacySmokeMachines.variant(ib, "ic2.te.industrial_workbench"));
                sp.getInventory().clearContent();
                sp.getInventory().setItem(5, new ItemStack(Items.OAK_PLANKS, 4));
                jeiWorkbench = at;
                LegacyBridgeMod.LOG.info("showcase: workbench window opened: {}", LegacyMenus.open(sp, at, Direction.UP, Vec3.atCenterOf(at)));
            });
        }
        if (Boolean.getBoolean("legacybridge.showcaseJei") && ticks == 540) {
            var planks = List.of(new ItemStack(Items.OAK_PLANKS));
            var none = List.<ItemStack>of();
            LegacyBridgeMod.LOG.info("showcase: JEI + on the workbench: {}", LegacyJeiPlugin.showcaseCraftingTransfer(List.of(planks, none, none, planks, none, none, none, none, none),
                    new ItemStack(Items.STICK, 4)));
        }
        if (Boolean.getBoolean("legacybridge.showcaseJei") && ticks == 580 && mc.getSingleplayerServer() != null) {
            var server = mc.getSingleplayerServer();
            var id = mc.player.getUUID();
            server.execute(() -> {
                var sp = server.getPlayerList().getPlayer(id);
                var c = sp == null ? null : LegacyMenus.player(sp).field_71070_bA;
                var sb = new StringBuilder();
                if (c != null) for (int i = 0; i < c.field_75151_b.size(); i++) if (!c.func_75139_a(i).func_75211_c().func_190926_b()) sb.append(i).append('=').append(c.func_75139_a(i).func_75211_c()).append(' ');
                LegacyBridgeMod.LOG.info("showcase: workbench slots after +: {} | player slot 5: {}", sb, sp == null ? null : sp.getInventory().getItem(5));
            });
            Screenshot.grab(mc, false);
        }
            return;
        }
        if (Boolean.getBoolean("legacybridge.showcaseItnt")) { // IC2's primed ITNT and nuke through RenderExplosiveBlock (renderBlockBrightness)
            var server = mc.getSingleplayerServer();
            var id = mc.player.getUUID();
            if (ticks == 220 && server != null) server.execute(() -> {
                var sp = server.getPlayerList().getPlayer(id);
                if (sp == null) return;
                var l = sp.level();
                var at = (LegacyShowcase.center() != null ? LegacyShowcase.center() : sp.blockPosition()).atY(200).offset(28, 0, -8); // y 200: the ring's centre is already high
                for (var old : l.getEntitiesOfClass(LegacyBridgeEntity.class, new AABB(at).inflate(10))) old.discard();
                for (int dx = -3; dx <= 5; dx++) for (int dz = -5; dz <= 3; dz++) l.setBlock(at.offset(dx, -1, dz), Blocks.STONE.defaultBlockState(), 3);
                sp.getAbilities().flying = true;
                sp.onUpdateAbilities();
                sp.connection.teleport(at.getX() + 1.5, at.getY(), at.getZ() + 4.5, 180F, 20F);
                try {
                    var loader = LegacyRegistration.blocks().values().iterator().next().getClass().getClassLoader();
                    var world = LegacyWorlds.get(l);
                    for (String[] e2 : new String[][] {{"ic2.core.block.EntityItnt", "0"}, {"ic2.core.block.EntityNuke", "3"}}) {
                        Class<?> c = null;
                        for (var li : BuiltInRegistries.ITEM) if (li instanceof LegacyBridgeItem b && b.legacy().getClass().getName().startsWith("ic2.")) { try { c = Class.forName(e2[0], true, b.legacy().getClass().getClassLoader()); break; } catch (ClassNotFoundException ignored) {} }
                        if (c == null) { LegacyBridgeMod.LOG.info("showcase: {} not found", e2[0]); continue; }
                        var ent = (legacybridge.v1122.net.minecraft.entity.Entity) (e2[0].endsWith("Nuke") ? c.getConstructor(World.class, double.class, double.class, double.class, float.class, int.class).newInstance(world, at.getX() + Integer.parseInt(e2[1]) + 0.5, at.getY() + 0.0, at.getZ() + 0.5, 0F, 0) : c.getConstructor(World.class, double.class, double.class, double.class).newInstance(world, at.getX() + Integer.parseInt(e2[1]) + 0.5, at.getY() + 0.0, at.getZ() + 0.5));
                        c.getField("fuse").setInt(ent, 100000); // stays primed
                        LegacyBridgeMod.LOG.info("showcase: {} spawned: {}", e2[0], world.func_72838_d(ent));
                    }
                } catch (ReflectiveOperationException ex) { LegacyBridgeMod.LOG.error("showcase: explosives failed", ex); }
            });
            if (ticks == 330 || ticks == 335) {
                // IC2 flashes when fuse/5 is even, brightness (1 - fuse/100) * 0.8: the server's 100000 would be invisible, so the client copies get 42 (flash) then 47 (none), mid-band so a tick before the shot keeps the phase
                for (var en : mc.level.entitiesForRendering()) if (en instanceof LegacyBridgeEntity b && b.legacy() != null && b.legacy().getClass().getName().startsWith("ic2.core.block.Entity"))
                    try { b.legacy().getClass().getField("fuse").setInt(b.legacy(), ticks == 330 ? 42 : 47); LegacyBridgeMod.LOG.info("showcase: client {} fuse set to {}", b.legacy().getClass().getSimpleName(), ticks == 330 ? 42 : 47); } catch (ReflectiveOperationException ex) { LegacyBridgeMod.LOG.info("showcase: fuse not set: {}", ex.toString()); }
                mc.gui.hud.getChat().clearMessages(false);
                Screenshot.grab(mc, false);
            }
            return;
        }
        String blocks = System.getProperty("legacybridge.showcaseBlocks", "");
        if (!blocks.isEmpty()) { LegacyShowcaseBlocks.tick(mc, ticks, blocks); return; }
        String cast = System.getProperty("legacybridge.showcaseMobs", ""); // a mod id: every living mob of it, eight to a picture, standing still
        if (!cast.isEmpty()) {
            var server = mc.getSingleplayerServer();
            var id = mc.player.getUUID();
            int page = Math.max(0, (ticks - 220) / 100 - 1), step = (ticks - 220) % 100; // the first page is set twice: its chunks load meanwhile
            if (ticks >= 220 && step == 0 && server != null) server.execute(() -> LegacySmokeMobs.showcase(server.getPlayerList().getPlayer(id), cast, page));
            if (ticks >= 220 && step == 80 && ticks > 320) { mc.gui.setScreen(null); if (!mc.gui.hud.isHidden()) mc.gui.hud.toggle(); mc.gui.hud.getChat().clearMessages(false); Screenshot.grab(mc, false); }
            return;
        }
        if (Boolean.getBoolean("legacybridge.showcaseMob")) { // a legacy mob (Tinkers' blue slime) drawn through RenderLivingBase and the mod's RenderTinkerSlime
            var server = mc.getSingleplayerServer();
            var id = mc.player.getUUID();
            if (ticks == 220 && server != null) server.execute(() -> {
                var sp = server.getPlayerList().getPlayer(id);
                var tinkers = BuiltInRegistries.ITEM.getOptional(Identifier.fromNamespaceAndPath("tconstruct", "pickaxe")).orElse(null);
                if (sp == null || !(tinkers instanceof LegacyBridgeItem li)) { LegacyBridgeMod.LOG.info("showcase: mob skipped (Tinkers' Construct not loaded)"); return; }
                var l = sp.level();
                var at = (LegacyShowcase.center() != null ? LegacyShowcase.center() : sp.blockPosition()).above(80).offset(20, 0, -8); // open sky, clear of the other builds
                for (var old : l.getEntitiesOfClass(LegacyBridgeEntity.class, new AABB(at).inflate(10))) old.discard(); // slimes of earlier runs (the world is kept)
                for (int dx = -3; dx <= 3; dx++) for (int dz = -5; dz <= 3; dz++) l.setBlock(at.offset(dx, -1, dz), Blocks.STONE.defaultBlockState(), 3);
                sp.getAbilities().flying = true;
                sp.onUpdateAbilities();
                sp.connection.teleport(at.getX() + 0.5, at.getY(), at.getZ() + 3.5, 180F, 20F); // south of the slime, looking north at it
                try {
                    Class<?> c = Class.forName("slimeknights.tconstruct.world.entity.EntityBlueSlime", true, li.legacy().getClass().getClassLoader());
                    var slime = (legacybridge.v1122.net.minecraft.entity.Entity) c.getConstructor(World.class).newInstance(LegacyWorlds.get(l));
                    slime.func_70012_b(at.getX() + 0.5, at.getY(), at.getZ() + 0.5, 0F, 0F); // facing south, toward the camera
                    LegacyBridgeMod.LOG.info("showcase: blue slime spawned: {}", LegacyWorlds.get(l).func_72838_d(slime));
                } catch (ReflectiveOperationException ex) { LegacyBridgeMod.LOG.error("showcase: blue slime failed", ex); }
            });
            if (ticks == 270 || ticks == 300 || ticks == 330) { mc.gui.hud.getChat().clearMessages(false); Screenshot.grab(mc, false); }
            return;
        }
        if (Boolean.getBoolean("legacybridge.showcaseChickens")) { // Chickens: one chicken per type (own texture), a roost with its chicken, then each Roost/Chickens window
            var server = mc.getSingleplayerServer();
            var id = mc.player.getUUID();
            if (ticks == 220 && server != null) server.execute(() -> LegacySmokeChickens.showcaseScene(server.getPlayerList().getPlayer(id)));
            if (ticks == 300 || ticks == 330) { mc.gui.hud.getChat().clearMessages(false); Screenshot.grab(mc, false); } // the chickens
            if (ticks == 340 && server != null) server.execute(() -> LegacySmokeChickens.showcaseTurn(server.getPlayerList().getPlayer(id)));
            if (ticks == 380) { mc.gui.hud.getChat().clearMessages(false); Screenshot.grab(mc, false); } // the roost
            for (int w = 0; w < 4; w++) { // roost, breeder, collector, henhouse windows
                final int which = w;
                if (ticks == 400 + w * 60 && server != null) server.execute(() -> LegacySmokeChickens.showcaseWindow(server.getPlayerList().getPlayer(id), which));
                if (ticks == 440 + w * 60) { mc.gui.hud.getChat().clearMessages(false); LegacyBridgeMod.LOG.info("showcase: client window {} slot 0 {} slot 1 {} (menu {})", which, mc.player.containerMenu.getSlot(0).getItem(), mc.player.containerMenu.getSlot(1).getItem(), mc.player.containerMenu.getClass().getSimpleName()); Screenshot.grab(mc, false); }
            }
            return;
        }
        if (Boolean.getBoolean("legacybridge.showcaseLogisticsPipes")) { // Logistics Pipes: a network, then the windows of four of its blocks
            var server = mc.getSingleplayerServer();
            var id = mc.player.getUUID();
            if (ticks == 220 && server != null) server.execute(() -> LegacySmokeLogisticsPipes.showcaseScene(server.getPlayerList().getPlayer(id)));
            if (ticks == 420) { mc.gui.hud.getChat().clearMessages(false); Screenshot.grab(mc, false); }
            for (int w = 0; w < 4; w++) {
                final int which = w;
                if (ticks == 440 + w * 80 && server != null) server.execute(() -> LegacySmokeLogisticsPipes.showcaseWindow(server.getPlayerList().getPlayer(id), which));
                if (ticks == 500 + w * 80) { mc.gui.hud.getChat().clearMessages(false); LegacyBridgeMod.LOG.info("showcase: logistics client screen {} = {}", which, mc.gui.screen()); Screenshot.grab(mc, false); }
            }
            if (server != null) logisticsByHand(mc, server, id);
            return;
        }
        if (Boolean.getBoolean("legacybridge.showcaseWireless")) { // Wireless Redstone and Forge Multipart: devices, cut pieces, items, the transmitter's window
            var server = mc.getSingleplayerServer();
            var id = mc.player.getUUID();
            if (ticks == 200 && server != null) server.execute(() -> LegacySmokeWireless.showcaseGround(server.getPlayerList().getPlayer(id)));
            if (ticks == 220 && server != null) server.execute(() -> LegacySmokeWireless.showcaseScene(server.getPlayerList().getPlayer(id)));
            if (ticks == 700) { mc.gui.hud.getChat().clearMessages(false); Screenshot.grab(mc, false); }
            for (int w = 0; w < 3; w++) {
                final int which = w;
                if (ticks == 720 + w * 80 && server != null) server.execute(() -> LegacySmokeWireless.showcaseTurn(server.getPlayerList().getPlayer(id), which));
                if (w == 2 && ticks == 920 && mc.hitResult instanceof BlockHitResult hit) mc.gameMode.useItemOn(mc.player, InteractionHand.MAIN_HAND, hit); // the mod opens this window on the client
                if (ticks == 780 + w * 80) { mc.gui.hud.getChat().clearMessages(false); Screenshot.grab(mc, false); }
            }
            return;
        }
        if (Boolean.getBoolean("legacybridge.showcaseBones")) { // Translocators and ChickenChunks: at work, then right-click each for its window
            var server = mc.getSingleplayerServer();
            var id = mc.player.getUUID();
            if (ticks == 200 && server != null) server.execute(() -> LegacySmokeChickenBones.showcaseGround(server.getPlayerList().getPlayer(id)));
            if (ticks == 220 && server != null) server.execute(() -> LegacySmokeChickenBones.showcaseScene(server.getPlayerList().getPlayer(id)));
            if (ticks == 420) { mc.gui.hud.getChat().clearMessages(false); Screenshot.grab(mc, false); }
            for (int w = 0; w < 4; w++) {
                final int which = w;
                if (ticks == 440 + w * 80 && server != null) server.execute(() -> LegacySmokeChickenBones.showcaseTurn(server.getPlayerList().getPlayer(id), which));
                if (w > 0 && ticks == 470 + w * 80 && mc.hitResult instanceof BlockHitResult hit) {
                    LegacyBridgeMod.LOG.info("showcase: right-click {} at {}", mc.level.getBlockState(hit.getBlockPos()), hit.getLocation());
                    mc.gameMode.useItemOn(mc.player, InteractionHand.MAIN_HAND, hit);
                }
                if (ticks == 500 + w * 80) { mc.gui.hud.getChat().clearMessages(false); Screenshot.grab(mc, false); mc.player.closeContainer(); }
            }
            return;
        }
        if (Boolean.getBoolean("legacybridge.showcaseHatchery")) { // Hatchery: its birds, nest, pen and machines, close-ups, then each window
            var server = mc.getSingleplayerServer();
            var id = mc.player.getUUID();
            if (ticks == 220 && server != null) server.execute(() -> LegacySmokeHatchery.showcaseScene(server.getPlayerList().getPlayer(id)));
            if (ticks == 700) { mc.gui.hud.getChat().clearMessages(false); Screenshot.grab(mc, false); }
            for (int w = 0; w < 8; w++) { // two close-ups, then the windows
                final int which = w;
                if (ticks == 720 + w * 80 && server != null) server.execute(() -> LegacySmokeHatchery.showcaseTurn(server.getPlayerList().getPlayer(id), which));
                if (ticks == 780 + w * 80) { mc.gui.hud.getChat().clearMessages(false); Screenshot.grab(mc, false); }
            }
            return;
        }
        String home = System.getenv("SHOWCASE_HOME"); // "x,y,z": put the player there first (the saved player position drifts after a scene that moves it far)
        if (home != null && ticks == 210 && mc.getSingleplayerServer() != null) {
            var server = mc.getSingleplayerServer();
            var pid = mc.player.getUUID();
            var c = home.split(",");
            server.execute(() -> { var sp = server.getPlayerList().getPlayer(pid); if (sp != null) sp.connection.teleport(Double.parseDouble(c[0]), Double.parseDouble(c[1]), Double.parseDouble(c[2]), 0F, 0F); });
        }
        String wanted = System.getProperty("legacybridge.showcaseBiome", ""); // a biome id: find it in land this world has not generated yet, hover over it, two shots
        if (!wanted.isEmpty()) {
            var server = mc.getSingleplayerServer();
            var pid = mc.player.getUUID();
            if (ticks == 220 && server != null) server.execute(() -> {
                var sp = server.getPlayerList().getPlayer(pid);
                var level = server.overworld();
                var key = net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.BIOME, Identifier.parse(wanted));
                var found = level.findClosestBiome3d(h -> h.is(key), new BlockPos(20000, 64, 20000), 12800, 64, 64);
                LegacyBridgeMod.LOG.info("showcase: {} found at {}; the overworld lists it {}", wanted, found == null ? null : found.getFirst(), level.getChunkSource().getGenerator().getBiomeSource().possibleBiomes().stream().anyMatch(h -> h.is(key)));
                if (found == null || sp == null) return;
                var at = found.getFirst();
                level.getChunk(at.getX() >> 4, at.getZ() >> 4);
                int top = level.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, at.getX(), at.getZ());
                sp.setGameMode(net.minecraft.world.level.GameType.CREATIVE);
                sp.getAbilities().flying = true;
                sp.onUpdateAbilities();
                sp.connection.teleport(at.getX() + 0.5, top + 22, at.getZ() + 0.5, 225F, 35F);
            });
            if (ticks == 1100 || ticks == 1200) { mc.gui.setScreen(null); mc.gui.hud.getChat().clearMessages(false); Screenshot.grab(mc, false); }
            if (ticks == 1100) { // which mod blocks are in view (a pink one in the picture is on this list)
                var seen = new TreeMap<String, String>();
                for (var b : BlockPos.betweenClosed(mc.player.blockPosition().offset(-40, -40, -40), mc.player.blockPosition().offset(40, 10, 40))) {
                    var st = mc.level.getBlockState(b);
                    if (st.getBlock() instanceof LegacyBridgeBlock) seen.putIfAbsent(st.toString(), b.toShortString());
                }
                LegacyBridgeMod.LOG.info("showcase: mod blocks near {}: {}", mc.player.blockPosition().toShortString(), seen);
            }
            if (ticks == 1110 && server != null) server.execute(() -> { var sp = server.getPlayerList().getPlayer(pid); if (sp != null) sp.connection.teleport(sp.getX(), sp.getY() - 16, sp.getZ(), 45F, 35F); });
            return;
        }
        if (Boolean.getBoolean("legacybridge.showcaseTinkers")) { // Tinkers: smeltery scene, tanks, tool tables; windows and a broken tool, each shot after its step
            var server = mc.getSingleplayerServer();
            var pid = mc.player.getUUID();
            // tick -> step (server side); shots at the ticks below
            String[][] steps = {{"300", "scene"}, {"540", "south"}, {"640", "smeltery"}, {"740", "close"}, {"760", "station"}, {"860", "close"}, {"880", "builder"}, {"980", "close"}, {"1000", "broken"}, {"1100", "station"}, {"1280", "close"}, {"1300", "home"}};
            for (var st : steps) if (ticks == Integer.parseInt(st[0]) && server != null) server.execute(() -> {
                var sp = server.getPlayerList().getPlayer(pid);
                if (sp == null) return;
                if (st[1].equals("scene")) LegacySmokeTinkers.showcase(server.overworld(), sp); else LegacySmokeTinkers.showcaseStep(server.overworld(), sp, st[1]);
            });
            if (ticks == 520 || ticks == 620 || ticks == 720 || ticks == 840 || ticks == 960 || ticks == 1080 || ticks == 1180) {
                if (ticks == 520 || ticks == 620 || ticks == 1080) mc.gui.hud.getChat().clearMessages(false);
                Screenshot.grab(mc, false);
            }
            return;
        }
        if (Boolean.getBoolean("legacybridge.showcaseEnder")) { // EnderStorage: a chest and a tank on a stone floor, the pouch in the hand, shot from the front
            var server = mc.getSingleplayerServer();
            var pid = mc.player.getUUID();
            if (ticks == 300 && server != null) server.execute(() -> {
                var sp = server.getPlayerList().getPlayer(pid);
                if (sp != null) LegacySmokeEnderStorage.showcase(server.overworld(), sp);
            });
            if (ticks == 380 || ticks == 420 || ticks == 460) { mc.gui.hud.getChat().clearMessages(false); Screenshot.grab(mc, false); }
            return;
        }
        String hold = System.getProperty("legacybridge.showcaseHold", ""); // "id|key" also sets the legacy NBT boolean key (IC2 nano saber: ic2:nano_saber|active)
        if (!hold.isEmpty()) { // items in the first-person hand: ids comma-separated, set at 230 + 40i, shot at 260 + 40i
            var ids = hold.split(",");
            var server = mc.getSingleplayerServer();
            var pid = mc.player.getUUID();
            for (int i = 0; i < ids.length; i++) {
                final String itemId = ids[i];
                if (ticks == 230 + 40 * i && server != null) server.execute(() -> {
                    var sp = server.getPlayerList().getPlayer(pid);
                    if (sp != null && itemId.endsWith("|worn")) sp.setItemSlot(EquipmentSlot.CHEST, holdStack(itemId)); // "id|worn": on the chest, charged (holdStack also sets a harmless "worn" tag), for HUDs that read worn armour
                    else if (sp != null) sp.setItemInHand(InteractionHand.MAIN_HAND, holdStack(itemId));
                });
                if (ticks == 260 + 40 * i) { mc.gui.hud.getChat().clearMessages(false); Screenshot.grab(mc, false); }
            }
            return;
        }
        if (Boolean.getBoolean("legacybridge.showcaseBoat")) { // D20 boats and riding: IC2's rubber boat placed by its item, boarded, rowed by this client's keys, left with sneak
            var server = mc.getSingleplayerServer();
            var id = mc.player.getUUID();
            if (ticks == 220 && server != null) server.execute(() -> {
                var sp = server.getPlayerList().getPlayer(id);
                if (sp == null) return;
                var l = sp.level();
                boatPool = (LegacyShowcase.center() != null ? LegacyShowcase.center() : sp.blockPosition()).above(80).offset(-20, 0, -8); // open sky, clear of the other showcase builds
                for (var old : l.getEntitiesOfClass(LegacyBridgeEntity.class, new AABB(boatPool).inflate(30))) old.discard(); // boats of earlier runs (the world is kept)
                var stone = Blocks.STONE.defaultBlockState();
                for (int dx = -1; dx <= 24; dx++) for (int dz = -1; dz <= 7; dz++) {
                    boolean wall = dx < 0 || dx == 24 || dz < 0 || dz == 7;
                    l.setBlock(boatPool.offset(dx, 0, dz), stone, 3);
                    l.setBlock(boatPool.offset(dx, 1, dz), wall ? stone : Blocks.WATER.defaultBlockState(), 3);
                }
                sp.getAbilities().flying = true;
                sp.onUpdateAbilities();
                sp.connection.teleport(boatPool.getX() + 20.5, boatPool.getY() + 2, boatPool.getZ() + 7.5, 180F, 45F); // on the south wall, looking north over the water (IC2 turns the boat to face west)
                sp.setXRot(35F); // the water a few blocks out: IC2 refuses a boat that would touch the wall
                var item = LegacyStacks.toLegacy(new ItemStack(BuiltInRegistries.ITEM.getValue(Identifier.fromNamespaceAndPath("ic2", "boat"))));
                item.func_77964_b(1); // rubber
                sp.setItemInHand(InteractionHand.MAIN_HAND, LegacyStacks.toModern(item));
                LegacyBridgeMod.LOG.info("showcase: boat item used: {}, boat {}", sp.getMainHandItem().use(l, sp, InteractionHand.MAIN_HAND), NeoForgeWorldAccess.LAST_SPAWNED);
                sp.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
                sp.setXRot(30F);
                showBoat = NeoForgeWorldAccess.LAST_SPAWNED;
            });
            if (ticks == 250) { mc.gui.hud.getChat().clearMessages(false); Screenshot.grab(mc, false); } // the boat on the water, drawn by IC2's RenderIC2Boat
            if (ticks == 255 && server != null) server.execute(() -> {
                var sp = server.getPlayerList().getPlayer(id);
                if (sp == null || showBoat == null) return;
                LegacyBridgeMod.LOG.info("showcase: boat right-clicked: {}, riding {}", showBoat.interact(sp, InteractionHand.MAIN_HAND, showBoat.position()), sp.getVehicle());
                boatFrom = showBoat.position();
            });
            if (ticks == 265) { mc.options.setCameraType(net.minecraft.client.CameraType.THIRD_PERSON_BACK); KeyMapping.set(mc.options.keyUp.getKey(), true); }
            if (ticks == 305) {
                KeyMapping.set(mc.options.keyUp.getKey(), false);
                Screenshot.grab(mc, false); // rowed forward by this client's keys, in third person
                var v = mc.player.getVehicle();
                LegacyBridgeMod.LOG.info("showcase: boat after 40 ticks of forward: client vehicle {} at {} (legacy {})", v, v == null ? null : v.position(), v instanceof LegacyBridgeEntity b ? b.legacy() : null);
                if (server != null) server.execute(() -> LegacyBridgeMod.LOG.info("showcase: server boat moved {} blocks, from {} to {}", boatFrom == null || showBoat == null ? null : showBoat.position().distanceTo(boatFrom), boatFrom, showBoat == null ? null : showBoat.position()));
            }
            if (ticks == 310) KeyMapping.set(mc.options.keyShift.getKey(), true);
            if (ticks == 316) KeyMapping.set(mc.options.keyShift.getKey(), false);
            if (ticks == 325) {
                LegacyBridgeMod.LOG.info("showcase: after sneaking the player rides {}", mc.player.getVehicle());
                Screenshot.grab(mc, false);
                mc.options.setCameraType(net.minecraft.client.CameraType.FIRST_PERSON);
            }
            return;
        }
        boolean windows = Boolean.getBoolean("legacybridge.showcaseWindow"); // the machines' IC2 windows instead of the creative tab
        // SHOWCASE_ITEM=modid:item: the player right-clicks that item (an item window such as ProjectEX's Arcane Tablet), shot 60 ticks later (ticks 420/480, after the IC2 windows)
        String useItem = System.getenv("SHOWCASE_ITEM");
        if (useItem != null && (ticks == 420 || ticks == 480)) {
            var server = mc.getSingleplayerServer();
            var id = mc.player.getUUID();
            if (ticks == 480) { LegacyBridgeMod.LOG.info("showcase: screen after using {}: {}", useItem, mc.gui.screen()); Screenshot.grab(mc, false); }
            else if (server != null) server.execute(() -> {
                var sp = server.getPlayerList().getPlayer(id);
                var stack = new ItemStack(BuiltInRegistries.ITEM.getValue(Identifier.parse(useItem)));
                if (System.getenv("SHOWCASE_DROP") != null) { // picked up off the ground, as a player gets it (mods unlock things then), not used by the server
                    sp.getInventory().clearContent();
                    var drop = new net.minecraft.world.entity.item.ItemEntity(sp.level(), sp.getX(), sp.getY(), sp.getZ(), stack);
                    drop.setNoPickUpDelay();
                    sp.level().addFreshEntity(drop);
                    return;
                }
                sp.setItemInHand(InteractionHand.MAIN_HAND, stack);
                LegacyBridgeMod.LOG.info("showcase: used {}: {}", useItem, stack.use(sp.level(), sp, InteractionHand.MAIN_HAND));
            });
        }
        if (useItem != null && ticks == 440 && mc.gui.screen() instanceof CreativeModeInventoryScreen) { // nothing opened: an item whose window opens on the client (Thaumonomicon)
            mc.gui.setScreen(null);
            LegacyBridgeMod.LOG.info("showcase: client used {}: {}", useItem, mc.gameMode.useItem(mc.player, InteractionHand.MAIN_HAND));
        }
        // SHOWCASE_CLICK="x,y" (GUI coordinates): click that spot of the item's screen (a research entry), shot; then Escape (back to the book), shot
        String click = System.getenv("SHOWCASE_CLICK");
        if (useItem != null && click != null && mc.gui.screen() != null) {
            if (ticks == 490) try { // the book picks the entry under the pointer while drawing: move the game's idea of it there
                String[] c = click.split(",");
                for (int i = 0; i < 2; i++) {
                    var f = net.minecraft.client.MouseHandler.class.getDeclaredField(i == 0 ? "xpos" : "ypos");
                    f.setAccessible(true);
                    f.setDouble(mc.mouseHandler, Double.parseDouble(c[i]) * mc.getWindow().getGuiScale());
                }
            } catch (ReflectiveOperationException ex) { LegacyBridgeMod.LOG.warn("showcase: can't move the pointer: {}", ex.toString()); }
            if (ticks == 500) {
                String[] c = click.split(",");
                var at = new net.minecraft.client.input.MouseButtonEvent(Double.parseDouble(c[0]), Double.parseDouble(c[1]), new net.minecraft.client.input.MouseButtonInfo(com.mojang.blaze3d.platform.InputConstants.MOUSE_BUTTON_LEFT, 0));
                mc.gui.screen().mouseClicked(at, false);
                mc.gui.screen().mouseReleased(at);
            }
            if (ticks == 560 || ticks == 640) {
                LegacyBridgeMod.LOG.info("showcase: screen {}", mc.gui.screen() instanceof LegacyPlainScreen ps ? ps.legacyGuiName() : mc.gui.screen());
                Screenshot.grab(mc, false);
            }
            if (ticks == 580) mc.gui.screen().keyPressed(new KeyEvent(41, 0, 0));
        }
        if (windows && (ticks == 240 || ticks == 340)) {
            var server = mc.getSingleplayerServer();
            var id = mc.player.getUUID();
            var pos = ticks == 240 ? LegacySmokeMachines.maceratorPos : LegacySmokeMachines.generatorPos;
            if (server != null && pos != null) server.execute(() -> {
                var sp = server.getPlayerList().getPlayer(id);
                LegacyBridgeMod.LOG.info("showcase: window at {} opened: {}", pos, sp != null && LegacyMenus.open(sp, pos, Direction.UP, Vec3.atCenterOf(pos)));
            });
        }
        if (windows && ticks == 200) Screenshot.grab(mc, false); // the machines in the world, before their windows open
        if (windows && ticks == 380 && mc.gui.screen() instanceof LegacyScreen s) s.showcaseClickButtons(); // the BatBox's redstone mode button (K17)
        if (windows && ticks == 400) Screenshot.grab(mc, false);
        if (windows && ticks == 410 && mc.gui.screen() instanceof LegacyScreen s) { // the inventory key: unused by the window, so it closes it (K17 check)
            var key = new KeyEvent(com.mojang.blaze3d.platform.InputConstants.KEY_E, 0, 0);
            LegacyBridgeMod.LOG.info("showcase: E pressed: {} {}", s.keyPressed(key), s.charTyped(new net.minecraft.client.input.CharacterEvent('e')));
        }
        if (windows && ticks == 440 && LegacySmokeNetwork.renderersAt != null) { // look at the blocks drawn by 1.12.2 renderers, from the south-east
            var server = mc.getSingleplayerServer();
            var id = mc.player.getUUID();
            var at = LegacySmokeNetwork.renderersAt;
            if (server != null) server.execute(() -> {
                var sp = server.getPlayerList().getPlayer(id);
                if (sp != null) sp.connection.teleport(at.getX() + 3.5, at.getY() + 2.5, at.getZ() + 5.5, 180F, 20F);
            });
        }
        if (windows && ticks == 500) Screenshot.grab(mc, false);
        if (windows && LegacySmokeNetwork.renderersAt != null && (ticks == 505 || ticks == 515)) { // mod entities: stand clear, then throw IC2 dynamite and fire a mining laser into view
            var server = mc.getSingleplayerServer();
            var id = mc.player.getUUID();
            var at = LegacySmokeNetwork.renderersAt;
            boolean teleport = ticks == 505;
            if (server != null) server.execute(() -> {
                var sp = server.getPlayerList().getPlayer(id);
                if (sp == null) return;
                if (teleport) { // above the ring, hovering: open sky ahead
                    sp.connection.teleport(at.getX() + 0.5, at.getY() + 14, at.getZ() + 8.5, 180F, 5F);
                    sp.getAbilities().flying = true;
                    sp.onUpdateAbilities();
                }
                else LegacyShowcase.throwThings(sp);
            });
        }
        if (windows && ticks == 512) mc.gui.hud.getChat().clearMessages(false); // no chat over the flight
        if (windows && (ticks == 518 || ticks == 530)) { // the dynamite and laser shot in flight
            Screenshot.grab(mc, false);
            for (var ent : mc.level.entitiesForRendering())
                if (ent instanceof LegacyBridgeEntity b) LegacyBridgeMod.LOG.info("showcase: client entity {} at {} (legacy {})", BuiltInRegistries.ENTITY_TYPE.getKey(b.getType()), b.position(), b.legacy());
        }
        if (windows && ticks == 540 && mc.getSingleplayerServer() != null) { // D20 player motion: a charged electric jetpack, not flying, jump held
            var server = mc.getSingleplayerServer();
            var id = mc.player.getUUID();
            server.execute(() -> {
                var sp = server.getPlayerList().getPlayer(id);
                if (sp == null) return;
                var item = BuiltInRegistries.ITEM.getValue(Identifier.fromNamespaceAndPath("ic2", "jetpack_electric"));
                var l = LegacyStacks.toLegacy(new ItemStack(item));
                var nbt = new NBTTagCompound();
                nbt.func_74780_a("charge", 30000);
                l.func_77982_d(nbt);
                sp.setItemSlot(EquipmentSlot.CHEST, LegacyStacks.toModern(l));
                sp.getAbilities().flying = false;
                sp.onUpdateAbilities();
            });
        }
        if (windows && ticks == 545) { jetpackFrom = mc.player.getY(); KeyMapping.set(mc.options.keyJump.getKey(), true); }
        if (windows && ticks == 585) {
            KeyMapping.set(mc.options.keyJump.getKey(), false);
            Screenshot.grab(mc, false);
            LegacyBridgeMod.LOG.info("showcase: jetpack, jump held 40 ticks: height {} -> {} (rise {}), chest {}", jetpackFrom, mc.player.getY(), mc.player.getY() - jetpackFrom, mc.player.getItemBySlot(EquipmentSlot.CHEST));
        }
        if (windows && ticks == 600 && mc.getSingleplayerServer() != null) { // GraviSuite: a charged gravi chestplate; its fly key turns the jetpack on
            var server = mc.getSingleplayerServer();
            var id = mc.player.getUUID();
            server.execute(() -> {
                var sp = server.getPlayerList().getPlayer(id);
                if (sp == null) return;
                var l = LegacyStacks.toLegacy(new ItemStack(BuiltInRegistries.ITEM.getValue(Identifier.fromNamespaceAndPath("gravisuite", "gravichestplate"))));
                var nbt = new NBTTagCompound();
                nbt.func_74780_a("charge", 10_000_000);
                l.func_77982_d(nbt);
                sp.setItemSlot(EquipmentSlot.CHEST, LegacyStacks.toModern(l));
            });
        }
        if (windows && (ticks == 685 || ticks == 688)) { // the fly key again: the jetpack turns off
            for (var k : mc.options.keyMappings)
                if (k.getName().toLowerCase(java.util.Locale.ROOT).contains("fly")) KeyMapping.set(k.getKey(), ticks == 685);
        }
        if (windows && ticks == 705) {
            var server = mc.getSingleplayerServer();
            var sp = server == null ? null : server.getPlayerList().getPlayer(mc.player.getUUID());
            LegacyBridgeMod.LOG.info("showcase: gravi chestplate after the second press: {}", sp == null ? null : LegacyStacks.toLegacy(sp.getItemBySlot(EquipmentSlot.CHEST)).func_77978_p());
            Screenshot.grab(mc, false);
        }
        if (windows && (ticks == 605 || ticks == 608)) {
            for (var k : mc.options.keyMappings)
                if (k.getName().toLowerCase(java.util.Locale.ROOT).contains("fly")) {
                    KeyMapping.set(k.getKey(), ticks == 605);
                    if (ticks == 605) LegacyBridgeMod.LOG.info("showcase: pressing {} ({})", k.getName(), k.getKey());
                }
        }
        if (windows && ticks == 610) { // diagnosis: what IC2's keyboards (client and server) think is held
            var server = mc.getSingleplayerServer();
            var id = mc.player.getUUID();
            try {
                var ic2 = Class.forName("ic2.core.IC2", false, LegacyShowcaseClient.class.getClassLoader().getParent() == null ? LegacyShowcaseClient.class.getClassLoader() : Thread.currentThread().getContextClassLoader());
                Object kb = ic2.getField("keyboard").get(null);
                var gk = Class.forName("com.chocohead.gravisuite.GraviKeys", false, ic2.getClassLoader());
                var isFly = gk.getMethod("isFlyKeyDown", legacybridge.v1122.net.minecraft.entity.player.EntityPlayer.class);
                var client = legacybridge.v1122.net.minecraft.client.Minecraft.func_71410_x().field_71439_g;
                LegacyBridgeMod.LOG.info("showcase: keyboard {} client fly {}", kb.getClass().getName(), isFly.invoke(null, client));
                if (server != null) server.execute(() -> {
                    try {
                        var sp = server.getPlayerList().getPlayer(id);
                        LegacyBridgeMod.LOG.info("showcase: server fly {}, chest {}, failures {}", isFly.invoke(null, LegacyMenus.player(sp)), LegacyStacks.toLegacy(sp.getItemBySlot(EquipmentSlot.CHEST)).func_77978_p(), LegacyBridgeItem.FAILURES);
                    }
                    catch (ReflectiveOperationException ex) { LegacyBridgeMod.LOG.info("showcase: server fly check failed", ex); }
                });
            } catch (ReflectiveOperationException ex) { LegacyBridgeMod.LOG.info("showcase: keyboard check failed", ex); }
        }
        if (windows && ticks == 630) {
            var server = mc.getSingleplayerServer();
            var sp = server == null ? null : server.getPlayerList().getPlayer(mc.player.getUUID());
            var chest = sp == null ? null : LegacyStacks.toLegacy(sp.getItemBySlot(EquipmentSlot.CHEST));
            LegacyBridgeMod.LOG.info("showcase: gravi chestplate after the fly key: {}", chest == null ? null : chest.func_77978_p());
            jetpackFrom = mc.player.getY();
            KeyMapping.set(mc.options.keyJump.getKey(), true);
        }
        if (windows && ticks == 670) {
            KeyMapping.set(mc.options.keyJump.getKey(), false);
            Screenshot.grab(mc, false);
            LegacyBridgeMod.LOG.info("showcase: gravi chestplate, jump held 40 ticks: rise {}", mc.player.getY() - jetpackFrom);
        }
        if ("keep".equals(System.getProperty("legacybridge.showcaseMarkers")) && ticks == 450) { // what the client got from the server's join sync: linked Land Marks there to draw lasers for
            try {
                var cl = BuiltInRegistries.BLOCK.getValue(Identifier.fromNamespaceAndPath("buildcraftcore", "marker_volume")).getClass().getClassLoader();
                var cache = Class.forName("buildcraft.core.marker.VolumeCache", true, cl).getField("INSTANCE").get(null);
                var sub = cache.getClass().getMethod("getSubCache", World.class).invoke(cache, legacybridge.v1122.net.minecraft.client.Minecraft.func_71410_x().field_71441_e);
                var all = (List<?>) sub.getClass().getMethod("getAllMarkers").invoke(sub);
                var get = sub.getClass().getMethod("getConnection", legacybridge.v1122.net.minecraft.util.math.BlockPos.class);
                int linked = 0;
                for (var pos : all) if (get.invoke(sub, pos) != null) linked++;
                LegacyBridgeMod.LOG.info("showcase: client land marks {} linked {}", all.size(), linked);
                var ssub = cache.getClass().getMethod("getSubCache", World.class).invoke(cache, LegacyWorlds.get(mc.getSingleplayerServer().overworld()));
                var sall = (List<?>) ssub.getClass().getMethod("getAllMarkers").invoke(ssub);
                int slinked = 0;
                for (var pos : sall) if (get.invoke(ssub, pos) != null) slinked++;
                LegacyBridgeMod.LOG.info("showcase: server land marks {} linked {}", sall.size(), slinked);
            } catch (ReflectiveOperationException | RuntimeException ex) {
                LegacyBridgeMod.LOG.error("showcase: client land mark check failed", ex);
            }
        }
        if (Boolean.getBoolean("legacybridge.showcaseBc") && (ticks == 400 || ticks == 450 || ticks == 470) && mc.getSingleplayerServer() != null) { // a row of BuildCraft blocks, placed once, then shot
            var server = mc.getSingleplayerServer();
            var id = mc.player.getUUID();
            if (ticks == 400) mc.gui.setScreen(null);
            if (ticks == 400) server.execute(() -> {
                var sp = server.getPlayerList().getPlayer(id);
                if (sp == null) return;
                boolean keepMarkers = "keep".equals(System.getProperty("legacybridge.showcaseMarkers")); // -PshowcaseMarkers=keep: last run's saved, linked markers, untouched (lasers must come back on rejoin)
                var base = (Boolean.getBoolean("legacybridge.showcaseMarkers") || keepMarkers || Boolean.getBoolean("legacybridge.showcasePipes")) ? new BlockPos(sp.blockPosition().getX(), 250, sp.blockPosition().getZ() - 6) : new BlockPos(sp.blockPosition().getX(), Math.min(sp.blockPosition().getY() + 40, 250), sp.blockPosition().getZ() - 6); // open air above the showcase world, on a stone platform (the markers' one at a fixed height: the player may be flying high)
                int i = 0;
                var row = new java.util.LinkedHashMap<String, List<Integer>>(); // "id" or "id@meta" (buildcraftcore:engine@3, the creative engine)
                for (String entry : System.getProperty("legacybridge.showcaseRow", "").split(",")) if (!entry.isEmpty())
                    row.computeIfAbsent(entry.split("@")[0], k -> new java.util.ArrayList<>()).add(entry.contains("@") ? Integer.parseInt(entry.split("@")[1]) : 0);
                if (!row.isEmpty()) for (var p : BlockPos.betweenClosed(base.offset(-16, -1, -4), base.offset(14, 5, 8))) // the world persists: earlier runs' blocks and fluids hid the row
                    server.overworld().setBlock(p, Blocks.AIR.defaultBlockState(), 2);
                for (var b : BuiltInRegistries.BLOCK) for (int meta : row.isEmpty() ? List.of(0) : row.getOrDefault(BuiltInRegistries.BLOCK.getKey(b).toString(), List.of())) {
                    var key = BuiltInRegistries.BLOCK.getKey(b);
                    if (!(row.isEmpty() ? key.getNamespace().startsWith("buildcraft") : row.containsKey(key.toString())) || i >= 12) continue;
                    server.overworld().setBlockAndUpdate(base.offset((i - 6) * 2, -1, 0), Blocks.STONE.defaultBlockState());
                    var at = base.offset((i - 6) * 2, 0, 0);
                    // as a player places it (its tile entity made the legacy way), else the plain block
                    if (b.asItem() instanceof LegacyBridgeBlockItem bi && bi.legacy() instanceof ItemBlock ib) {
                        Object te = LegacySmokeMachines.place(server.overworld(), at, bi, ib, meta);
                        if (Boolean.getBoolean("legacybridge.showcaseFill") && te instanceof legacybridge.v1122.net.minecraftforge.fluids.capability.IFluidHandler fh) // -PshowcaseFill=true: tanks in the row get water (Thaumcraft crucible, spa)
                            LegacyBridgeMod.LOG.info("showcase: filled {} with {} mB water", key, fh.fill(new legacybridge.v1122.net.minecraftforge.fluids.FluidStack(legacybridge.v1122.net.minecraftforge.fluids.FluidRegistry.WATER, 1000), true));
                    } else server.overworld().setBlockAndUpdate(at, b.defaultBlockState());
                    LegacyBridgeMod.LOG.info("showcase: bc row {} {}", i, BuiltInRegistries.BLOCK.getKey(b));
                    i++;
                }
                if (Boolean.getBoolean("legacybridge.showcasePipes")) { // a row of BuildCraft pipes (item, fluid, power, Redstone Flux) on a stone floor, each pair side by side
                    String[] names = {"pipeItemWood", "pipeFluidWood", "pipePowerWood", "pipeRfWood", "pipeItemStone", "pipeItemGold", "pipeFluidIron", "pipePowerGold", "pipeRfGold", "pipeItemDiamond", "pipeRfDiamond", "pipeItemQuartz"};
                    var cl = BuiltInRegistries.BLOCK.getValue(Identifier.fromNamespaceAndPath("buildcrafttransport", "pipe_holder")).getClass().getClassLoader();
                    int n = 0;
                    for (int k = 0; k < names.length; k++) {
                        server.overworld().setBlockAndUpdate(base.offset(k - 6, -1, 0), Blocks.STONE.defaultBlockState());
                        try {
                            var legacy = (legacybridge.v1122.net.minecraft.item.Item) Class.forName("buildcraft.transport.BCTransportItems", true, cl).getField(names[k]).get(null);
                            var item = (LegacyBridgeBlockItem) LegacyRegistration.modernItem(legacy);
                            LegacySmokeMachines.place(server.overworld(), base.offset(k - 6, 0, 0), item, (ItemBlock) legacy, 0, sp);
                            n++;
                        } catch (ReflectiveOperationException | RuntimeException ex) { LegacyBridgeMod.LOG.info("showcase: pipe {} not placed: {}", names[k], ex.toString()); }
                    }
                    LegacyBridgeMod.LOG.info("showcase: {} pipes placed", n);
                }
                if (Boolean.getBoolean("legacybridge.showcaseOpen") && i > 0) { // -PshowcaseOpen=true: right-click the row's last block, so the shots show its window (Thaumcraft spa)
                    var last = base.offset((i - 7) * 2, 0, 0);
                    LegacyBridgeMod.LOG.info("showcase: opened {} {}", last, LegacyMenus.open(sp, last, Direction.UP, Vec3.atCenterOf(last)));
                }
                if (keepMarkers) LegacyBridgeMod.LOG.info("showcase: land marks kept from the last run at {}", base.offset(0, 0, 4));
                if (Boolean.getBoolean("legacybridge.showcaseMarkers")) { // 4 Land Marks in a square on a stone floor, connected by a real right-click (as in the play test)
                    var m = base.offset(0, 0, 4);
                    LegacyBridgeMod.LOG.info("showcase: land marks at {} player at {} loaded {}", m, sp.blockPosition(), server.overworld().hasChunkAt(m));
                    var item = (LegacyBridgeBlockItem) BuiltInRegistries.ITEM.getValue(Identifier.fromNamespaceAndPath("buildcraftcore", "marker_volume"));
                    for (int dx = -1; dx <= 6; dx++) for (int dz = -1; dz <= 6; dz++) server.overworld().setBlockAndUpdate(m.offset(dx, -1, dz), Blocks.STONE.defaultBlockState());
                    for (var o : new int[][] {{0, 0}, {5, 0}, {0, 5}, {5, 5}}) server.overworld().removeBlock(m.offset(o[0], 0, o[1]), false); // a fresh set: markers from an earlier run of this world stay connected
                    for (var o : new int[][] {{0, 0}, {5, 0}, {0, 5}, {5, 5}}) LegacySmokeMachines.place(server.overworld(), m.offset(o[0], 0, o[1]), item, (ItemBlock) item.legacy(), 0, sp);
                    LegacyBridgeMod.LOG.info("showcase: land mark right-click {}", LegacyMenus.open(sp, m, Direction.UP, Vec3.atCenterOf(m)));
                }
                String[] c = System.getProperty("legacybridge.showcaseCamera", "").split(","); // -PshowcaseCamera=dx,dy,dz,yaw,pitch: from the row's middle
                if (c.length == 5) sp.connection.teleport(base.getX() - 8.5 + Double.parseDouble(c[0]), base.getY() + Double.parseDouble(c[1]), base.getZ() + 0.5 + Double.parseDouble(c[2]), Float.parseFloat(c[3]), Float.parseFloat(c[4]));
                else sp.connection.teleport(base.getX() + 0.5, base.getY() + 3, base.getZ() + 12.5, 180F, 15F);
                sp.getAbilities().flying = true;
                sp.onUpdateAbilities();
            });
            else {
                if (ticks == 450 && Boolean.getBoolean("legacybridge.showcaseFill")) // what the drawing code reads: the client copy's tank
                    for (var p : BlockPos.betweenClosed(mc.player.blockPosition().offset(-12, -6, -12), mc.player.blockPosition().offset(12, 2, 4)))
                        if (mc.level.getBlockEntity(p) instanceof LegacyBridgeBlockEntity be && be.legacy() instanceof legacybridge.v1122.net.minecraftforge.fluids.capability.IFluidHandler fh) {
                            var c = fh.getTankProperties()[0].getContents();
                            LegacyBridgeMod.LOG.info("showcase: client tank at {} {} holds {} mB", p, be.legacy().getClass().getSimpleName(), c == null ? 0 : c.amount);
                        }
                Screenshot.grab(mc, false);
            }
        }
        if (Boolean.getBoolean("legacybridge.showcaseHud") && ticks == 400 && mc.getSingleplayerServer() != null) { // a ProjectE player with EMC: ProjectEX's "EMC: ..." line in the overlay's Text event
            var server = mc.getSingleplayerServer();
            var id = mc.player.getUUID();
            mc.gui.setScreen(null);
            server.execute(() -> {
                var sp = server.getPlayerList().getPlayer(id);
                if (sp == null) return;
                try {
                    var cl = BuiltInRegistries.BLOCK.getValue(Identifier.fromNamespaceAndPath("projecte", "transmutation_table")).getClass().getClassLoader();
                    var cap = Class.forName("moze_intel.projecte.api.ProjectEAPI", true, cl).getField("KNOWLEDGE_CAPABILITY").get(null);
                    var lp = LegacyMenus.player(sp);
                    var provider = lp.getCapability((legacybridge.v1122.net.minecraftforge.common.capabilities.Capability) cap, null);
                    var api = Class.forName("moze_intel.projecte.api.capabilities.IKnowledgeProvider", true, cl);
                    for (var m : api.getMethods()) if (m.getName().equals("setEmc")) m.invoke(provider, m.getParameterTypes()[0] == long.class ? (Object) 123456789L : (Object) 123456789D);
                    api.getMethod("sync", Class.forName("legacybridge.v1122.net.minecraft.entity.player.EntityPlayerMP", true, cl)).invoke(provider, lp);
                    LegacyBridgeMod.LOG.info("showcase: hud EMC set");
                } catch (ReflectiveOperationException | RuntimeException ex) { LegacyBridgeMod.LOG.error("showcase: hud EMC failed", ex); }
            });
        }
        if (Boolean.getBoolean("legacybridge.showcaseHud") && (ticks == 520 || ticks == 540)) Screenshot.grab(mc, false);
        if (Boolean.getBoolean("legacybridge.showcaseQuarry") && (ticks == 400 || ticks == 700 || ticks == 760 || ticks == 820) && mc.getSingleplayerServer() != null) { // the smoke world's quarry (LegacySmokeBuildCraft), seen from the south-east
            var server = mc.getSingleplayerServer();
            var id = mc.player.getUUID();
            if (ticks == 400) {
                mc.gui.setScreen(null);
                server.execute(() -> {
                    var sp = server.getPlayerList().getPlayer(id);
                    if (sp == null) return;
                    // -PshowcaseCamera=x,y,z,yaw,pitch picks the spot; default: above the pit's south edge, looking down at the drill
                    String[] c = System.getProperty("legacybridge.showcaseCamera", "").split(",");
                    if (c.length == 5) sp.connection.teleport(Double.parseDouble(c[0]), Double.parseDouble(c[1]), Double.parseDouble(c[2]), Float.parseFloat(c[3]), Float.parseFloat(c[4]));
                    else sp.connection.teleport(610.5, sp.level().getMaxY() - 80 + 9, 609.5, 180F, 50F);
                    sp.getAbilities().flying = true;
                    sp.onUpdateAbilities();
                });
            } else Screenshot.grab(mc, false);
        }
        if (windows && ticks == 720 && LegacySmokeNetwork.modelRowAt != null && mc.getSingleplayerServer() != null) { // the model row, from the south
            var server = mc.getSingleplayerServer();
            var id = mc.player.getUUID();
            var at = LegacySmokeNetwork.modelRowAt;
            server.execute(() -> {
                var sp = server.getPlayerList().getPlayer(id);
                if (sp == null) return;
                sp.setItemSlot(EquipmentSlot.CHEST, ItemStack.EMPTY);
                // items drawn by IC2's own model code, in the hotbar: an empty and a water fluid cell, the obscurator, a fuel rod
                var cell = BuiltInRegistries.ITEM.getValue(Identifier.fromNamespaceAndPath("ic2", "fluid_cell"));
                var water = LegacyStacks.toLegacy(new ItemStack(cell));
                var nbt = new NBTTagCompound();
                var fluid = new NBTTagCompound();
                fluid.func_74778_a("FluidName", "water");
                fluid.func_74768_a("Amount", 1000);
                nbt.func_74782_a("Fluid", fluid);
                water.func_77982_d(nbt);
                sp.getInventory().setItem(0, new ItemStack(cell));
                sp.getInventory().setItem(1, LegacyStacks.toModern(water));
                sp.getInventory().setItem(2, new ItemStack(BuiltInRegistries.ITEM.getValue(Identifier.fromNamespaceAndPath("ic2", "obscurator"))));
                sp.getInventory().setItem(3, new ItemStack(BuiltInRegistries.ITEM.getValue(Identifier.fromNamespaceAndPath("ic2", "uranium_fuel_rod"))));
                var booze = BuiltInRegistries.ITEM.getValue(Identifier.fromNamespaceAndPath("ic2", "booze_mug"));
                var boozeMesh = legacybridge.v1122.net.minecraftforge.client.model.ModelLoader.legacyBridgeMeshes().get(((LegacyBridgeItem) booze).legacy());
                for (int m = 1; boozeMesh != null && m < 32768; m++) // a real brew: the first metadata the mug's mesh names a model for
                    if (boozeMesh.func_178113_a(new legacybridge.v1122.net.minecraft.item.ItemStack(((LegacyBridgeItem) booze).legacy(), 1, m)) != null) { sp.getInventory().setItem(4, LegacyContent.stack(booze, m)); break; }
                sp.getInventory().setSelectedSlot(8);
                sp.getAbilities().flying = true;
                sp.onUpdateAbilities();
                sp.connection.teleport(at.getX() + 3.5, at.getY() + 1.8, at.getZ() + 4.5, 180F, 30F);
            });
            mc.gui.hud.getChat().clearMessages(false);
        }
        if (windows && ticks == 740) {
            Screenshot.grab(mc, false);
            for (int dx = 0; dx < 8; dx++) {
                var p = LegacySmokeNetwork.modelRowAt.east(dx);
                var be = mc.level.getBlockEntity(p);
                LegacyBridgeMod.LOG.info("showcase: model row {} {} below {} be {} look {} legacy {}", dx, mc.level.getBlockState(p), mc.level.getBlockState(p.below()).getBlock(), be == null ? null : be.getClass().getSimpleName(),
                        be instanceof LegacyBridgeBlockEntity b ? b.look() : null, be instanceof LegacyBridgeBlockEntity b ? b.legacy() : null);
            }
        }
        if (windows && ticks == 760 && LegacySmokeNetwork.modelRowAt != null && mc.getSingleplayerServer() != null) { // a running nuclear reactor's window
            var server = mc.getSingleplayerServer();
            var id = mc.player.getUUID();
            var at = LegacySmokeNetwork.modelRowAt.offset(2, 0, 3);
            server.execute(() -> {
                var sp = server.getPlayerList().getPlayer(id);
                if (sp == null) return;
                try {
                    var te = (LegacyBridgeBlockItem) BuiltInRegistries.ITEM.getValue(Identifier.fromNamespaceAndPath("ic2", "te"));
                    var ib = (ItemBlock) te.legacy();
                    var reactor = LegacySmokeMachines.place(sp.level(), at, te, ib, LegacySmokeMachines.variant(ib, "ic2.te.nuclear_reactor"));
                    LegacySmokeReactor.put(reactor, 0, 0, "uranium_fuel_rod");
                    LegacySmokeReactor.put(reactor, 1, 0, "heat_vent");
                    LegacySmokeReactor.put(reactor, 2, 2, "heat_exchanger");
                    sp.level().setBlock(at.above(), Blocks.REDSTONE_BLOCK.defaultBlockState(), 3);
                } catch (ReflectiveOperationException | RuntimeException ex) { LegacyBridgeMod.LOG.error("showcase: reactor failed", ex); }
            });
        }
        if (windows && ticks == 800 && LegacySmokeNetwork.modelRowAt != null && mc.getSingleplayerServer() != null) {
            var server = mc.getSingleplayerServer();
            var id = mc.player.getUUID();
            var at = LegacySmokeNetwork.modelRowAt.offset(2, 0, 3);
            server.execute(() -> {
                var sp = server.getPlayerList().getPlayer(id);
                LegacyBridgeMod.LOG.info("showcase: reactor window opened: {}", sp != null && LegacyMenus.open(sp, at, Direction.UP, Vec3.atCenterOf(at)));
            });
        }
        if (windows && ticks == 840) Screenshot.grab(mc, false);
        if (windows && ticks == 200) { // keys (D20 input): the jump key held reaches legacy code through GameSettings
            var gs = legacybridge.v1122.net.minecraft.client.Minecraft.func_71410_x().field_71474_y;
            boolean before = legacybridge.v1122.net.minecraft.client.settings.GameSettings.func_100015_a(gs.field_74314_A);
            KeyMapping.set(mc.options.keyJump.getKey(), true);
            boolean held = legacybridge.v1122.net.minecraft.client.settings.GameSettings.func_100015_a(gs.field_74314_A);
            KeyMapping.set(mc.options.keyJump.getKey(), false);
            LegacyBridgeMod.LOG.info("showcase: legacy jump key down before {}, while held {}, code {}", before, held, gs.field_74314_A.func_151463_i());
        }
        if (windows && ticks == 420) LegacyBridgeMod.LOG.info("showcase: window after E: {}", (Object) (mc.gui.screen() == null ? null : mc.gui.screen().getClass().getSimpleName()));
        if (windows) { if (ticks == 300) Screenshot.grab(mc, false); return; }
        if (ticks == 240) {
            var tab = BuiltInRegistries.CREATIVE_MODE_TAB.getValue(Identifier.fromNamespaceAndPath("legacybridge", System.getProperty("legacybridge.showcaseTab", "ic2")));
            try {
                var f = CreativeModeInventoryScreen.class.getDeclaredField("selectedTab");
                f.setAccessible(true);
                if (tab != null) f.set(null, tab);
            } catch (ReflectiveOperationException ex) {
                LegacyBridgeMod.LOG.warn("showcase: can't preselect the creative tab: {}", ex.toString());
            }
            mc.setScreenAndShow(new CreativeModeInventoryScreen(mc.player, mc.level.enabledFeatures(), false));
        }
        if (ticks == 300) {
            Screenshot.grab(mc, false);
            var ic2tab = BuiltInRegistries.CREATIVE_MODE_TAB.getValue(Identifier.fromNamespaceAndPath("legacybridge", "ic2"));
            if (ic2tab != null) { int n = 0; for (var st : ic2tab.getDisplayItems()) if (n++ < 50) LegacyBridgeMod.LOG.info("showcase: ic2 tab {} {} {}", n - 1, st, st.getComponentsPatch()); }
            LegacyBridgeMod.LOG.info("showcase: screen at 300 ticks: {}", (Object) (mc.gui.screen() == null ? null : mc.gui.screen().getClass().getName()));
        }
    }

    private static ItemStack holdStack(String spec) {
        String[] p = spec.split("\\|");
        if (p[0].startsWith("tconstruct:")) { var t = LegacySmokeTinkers.showcaseStack(p[0]); if (t != null) return t; } // parts and tools need their materials
        var stack = new ItemStack(BuiltInRegistries.ITEM.getValue(Identifier.parse(p[0])));
        if (p.length < 2) return stack;
        var legacy = LegacyStacks.toLegacy(stack);
        var tag = new NBTTagCompound();
        tag.func_74757_a(p[1], true);
        tag.func_74780_a("charge", 1e6); // IC2 switches an uncharged tool back off
        legacy.func_77982_d(tag);
        return LegacyStacks.toModern(legacy);
    }

    /** The player's own right-clicks (the client's, as a mouse does): place a pipe on a chest, open it, set a supplier item, reopen. */
    private static void logisticsByHand(Minecraft mc, net.minecraft.client.server.IntegratedServer server, java.util.UUID id) {
        if (ticks == 780) { mc.gui.setScreen(null); mc.player.closeContainer(); }
        for (int step = 0; step < 3; step++) {
            final int s = step;
            int start = step == 0 ? 800 : step == 1 ? 860 : 1000;
            if (ticks == start) server.execute(() -> LegacySmokeLogisticsPipes.showcaseByHand(server.getPlayerList().getPlayer(id), s));
            if (ticks == start + 20) {
                var chest = LegacySmokeLogisticsPipes.handChest();
                var target = s == 0 ? chest.south().below() : chest.south(); // the floor first (a chest clicked without sneaking opens)
                var face = Direction.UP;
                var at = Vec3.atCenterOf(target).add(0, s == 0 ? 0.5 : 0.25, 0);
                var result = mc.gameMode.useItemOn(mc.player, InteractionHand.MAIN_HAND, new BlockHitResult(at, face, target, false));
                LegacyBridgeMod.LOG.info("showcase: by hand: click {} -> {}", s, result);
            }
        }
        // in the first window: pick up the dirt, click the first of the window's own slots, put the dirt back
        if (ticks == 920 || ticks == 930 || ticks == 940) {
            var menu = mc.player.containerMenu;
            int dirt = -1, own = -1;
            for (var slot : menu.slots) {
                if (slot.container == mc.player.getInventory()) { if (dirt < 0 && slot.getItem().is(Items.DIRT)) dirt = slot.index; }
                else if (own < 0) own = slot.index;
            }
            int click = ticks == 930 ? own : ticks == 920 ? dirt : lastDirtSlot;
            if (ticks == 920) lastDirtSlot = dirt;
            if (click >= 0) mc.gameMode.handleContainerInput(menu.containerId, click, 0, net.minecraft.world.inventory.ContainerInput.PICKUP, mc.player);
        }
        if (ticks == 840 || ticks == 970 || ticks == 1060) {
            server.execute(() -> LegacySmokeLogisticsPipes.showcaseByHandReport(server.getPlayerList().getPlayer(id)));
            mc.gui.hud.getChat().clearMessages(false);
            LegacyBridgeMod.LOG.info("showcase: by hand: client screen {}", mc.gui.screen());
            Screenshot.grab(mc, false);
        }
        if (ticks == 990) mc.player.closeContainer();
    }

    private static int lastDirtSlot = -1;
}
