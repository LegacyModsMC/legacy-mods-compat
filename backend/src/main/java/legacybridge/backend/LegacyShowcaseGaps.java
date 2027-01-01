package legacybridge.backend;

import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.GameType;

/**
 * Dev aid (-PshowcaseGaps=true, SHOTS=18 WAIT=200): the things only a real screen can show. Tinkers' hammer outline and cracks,
 * golden-apple hearts in Mantle's bar, the thaumometer on a sheep and a fox, goggles in a Baubles slot, a mod's toast,
 * Thaumcraft's lamps and bellows, a breaking vis crystal, a hopping slime, a lightning bolt.
 */
final class LegacyShowcaseGaps {
    private LegacyShowcaseGaps() {}
    private static BlockPos at;
    private static final boolean DRILL = "drill".equals(System.getProperty("legacybridge.showcaseGaps"));
    private static int drilled;
    private static final boolean LOOKS = "looks".equals(System.getProperty("legacybridge.showcaseGaps"));

    /** -PshowcaseGaps=looks SHOTS=1: blocks drawn by their neighbours: a Tinkers' stair square facing in, one facing out, a glass wall. */
    private static void looks(Minecraft mc, int t, java.util.function.BiConsumer<Integer, java.util.function.Consumer<ServerPlayer>> on) {
        on.accept(260, sp -> {
            var l = sp.level();
            for (BlockPos p : BlockPos.betweenClosed(at.offset(-6, 0, -10), at.offset(6, 5, 4))) l.setBlock(p, Blocks.AIR.defaultBlockState(), 3);
            for (int x = -1; x <= 1; x++) for (int z = -1; z <= 1; z++) {
                if (x == 0 && z == 0) continue;
                int in = z > 0 ? 3 : z < 0 ? 2 : x < 0 ? 0 : 1; // 1.12.2's stair metadata: east, west, south, north
                l.setBlock(at.offset(x - 3, 0, z - 3), meta("firewood_stairs", in), 3);
                l.setBlock(at.offset(x + 3, 0, z - 3), meta("dried_clay_stairs", in ^ 1), 3);
            }
            for (int x = -1; x <= 1; x++) for (int y = 0; y <= 2; y++) l.setBlock(at.offset(x, y, -7), meta("clear_glass", 0), 3);
            sp.getInventory().clearContent();
            sp.setGameMode(GameType.SPECTATOR);
            sp.connection.teleport(at.getX() + 0.5, at.getY() + 2.5, at.getZ() + 2.5, 180F, 30F);
        });
        if (t == 380) Screenshot.grab(mc, false);
    }
    private static net.minecraft.world.level.block.state.BlockState meta(String name, int meta) {
        var b = (LegacyBridgeBlock) BuiltInRegistries.BLOCK.getValue(Identifier.fromNamespaceAndPath("tconstruct", name));
        return b.defaultBlockState().setValue(b.meta(), meta);
    }

    private static ItemStack drill() {
        try { return LegacySmokeGraviSuite.withMode(LegacySmokeGraviSuite.charged("advanceddrill", 100000), "saveDrillMode", "DrillMode", "BIG_HOLES"); }
        catch (ReflectiveOperationException e) { LegacyBridgeMod.LOG.error("showcase gaps: drill", e); return null; }
    }
    private static net.minecraft.world.entity.Entity mob;

    static void tick(Minecraft mc, int t) {
        var server = mc.getSingleplayerServer();
        if (server == null) return;
        var id = mc.player.getUUID();
        mc.gui.hud.getChat().clearMessages(true); // the screenshot messages hide the second heart row
        java.util.function.BiConsumer<Integer, java.util.function.Consumer<ServerPlayer>> on = (when, act) -> {
            if (t == when) server.execute(() -> {
                var sp = server.getPlayerList().getPlayer(id);
                try { if (sp != null) act.accept(sp); }
                catch (RuntimeException | LinkageError e) { LegacyBridgeMod.LOG.error("showcase gaps: step at {} failed", when, e); }
            });
        };
        on.accept(220, sp -> { // a stone floor high up, a 3x3 wall two blocks north, a hammer in hand
            var l = sp.level();
            at = (LegacyShowcase.center() != null ? LegacyShowcase.center() : sp.blockPosition()).atY(220).offset(60, 0, 0);
            for (var old : l.getEntities(sp, new net.minecraft.world.phys.AABB(at).inflate(16))) old.discard();
            for (BlockPos p : BlockPos.betweenClosed(at.offset(-6, -1, -10), at.offset(6, 5, 4)))
                l.setBlock(p, (p.getY() < at.getY() ? Blocks.STONE : Blocks.AIR).defaultBlockState(), 3);
            for (BlockPos p : BlockPos.betweenClosed(at.offset(-1, 0, -2), at.offset(1, 2, -2))) l.setBlock(p, (DRILL ? Blocks.QUARTZ_BLOCK : Blocks.STONE).defaultBlockState(), 3);
            sp.setGameMode(GameType.SURVIVAL);
            sp.getInventory().clearContent();
            sp.removeAllEffects();
            if (DRILL) sp.addEffect(new MobEffectInstance(MobEffects.MINING_FATIGUE, 20000, 2)); // it is through at once otherwise
            sp.getInventory().setSelectedSlot(0);
            var hammer = DRILL ? drill() : LegacySmokeTinkers.showcaseStack("tconstruct:hammer");
            if (hammer != null) sp.getInventory().setItem(0, hammer);
            sp.connection.teleport(at.getX() + 0.5, at.getY(), at.getZ() + 0.5, 180F, 0F);
        });
        if (LOOKS) { looks(mc, t, on); return; }
        if (t == 320) Screenshot.grab(mc, false); // 1: outline around all nine
        if (t >= 330 && t <= 360) { // hold the left button: the client only mines with a grabbed mouse
            if (t == 330) try {
                var f = net.minecraft.client.MouseHandler.class.getDeclaredField("mouseGrabbed");
                f.setAccessible(true);
                f.setBoolean(mc.mouseHandler, true);
            } catch (ReflectiveOperationException e) { LegacyBridgeMod.LOG.error("showcase gaps: mouse", e); }
            net.minecraft.client.KeyMapping.set(mc.options.keyAttack.getKey(), t < 360);
            if (t % 5 == 0) LegacyBridgeMod.LOG.info("showcase gaps: mining {} stage {}", mc.gameMode.isDestroying(), mc.gameMode.getDestroyStage());
            if (t == 342 || DRILL && t == 356) Screenshot.grab(mc, false); // 2: cracks on the extra blocks
        }
        if (DRILL) { // -PshowcaseGaps=drill SHOTS=6: only Gravitation Suite's drill: outline, cracks, the bits of all nine
            if (t > 360 && t < 700) {
                boolean gone = mc.level.getBlockState(at.offset(1, 2, -2)).isAir();
                net.minecraft.client.KeyMapping.set(mc.options.keyAttack.getKey(), !gone);
                if (gone && drilled == 0) { drilled = t; LegacyBridgeMod.LOG.info("showcase gaps: drilled at {}", t); }
                if (drilled > 0 && t - drilled <= 6 && (t - drilled) % 2 == 0) Screenshot.grab(mc, false);
            }
            return;
        }
        on.accept(380, sp -> { // golden-apple hearts
            for (BlockPos p : BlockPos.betweenClosed(at.offset(-1, 0, -2), at.offset(1, 2, -2))) sp.level().setBlock(p, Blocks.AIR.defaultBlockState(), 3);
            sp.getInventory().clearContent();
            sp.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, 20000, 4));
        });
        if (t == 440) Screenshot.grab(mc, false); // 3: 20 health and 20 golden
        on.accept(450, sp -> {
            sp.getInventory().setItem(0, new ItemStack(BuiltInRegistries.ITEM.getValue(Identifier.fromNamespaceAndPath("thaumcraft", "thaumometer"))));
            spawn(sp, net.minecraft.world.entity.EntityTypes.SHEEP); // one the world hasn't scanned yet sparkles
        });
        if (t == 496) { Screenshot.grab(mc, false); log(mc); } // the sparkle, before anything is scanned
        if (t == 500 || t == 620) mc.gameMode.useItem(mc.player, InteractionHand.MAIN_HAND);
        if (t == 503 || t == 512 || t == 623 || t == 632) { Screenshot.grab(mc, false); log(mc); } // runes on the sheep, then the fox
        on.accept(560, sp -> spawn(sp, net.minecraft.world.entity.EntityTypes.FOX));
        on.accept(636, sp -> { // and on a block, looking down at the floor: the runes by themselves
            if (mob != null) mob.discard();
            sp.connection.teleport(at.getX() + 0.5, at.getY(), at.getZ() + 0.5, 180F, 40F);
        });
        if (t == 644) mc.gameMode.useItem(mc.player, InteractionHand.MAIN_HAND);
        if (t == 650) { Screenshot.grab(mc, false); log(mc); }
        on.accept(660, sp -> { // goggles in the Baubles head slot, seen from the front
            if (mob != null) mob.discard();
            sp.getInventory().clearContent();
            try {
                var cl = BuiltInRegistries.ITEM.getValue(Identifier.fromNamespaceAndPath("thaumcraft", "goggles"));
                var goggles = LegacyStacks.toLegacy(new ItemStack(cl));
                var lp = LegacyMenus.player(sp);
                var thaum = ((LegacyBridgeItem) BuiltInRegistries.ITEM.getValue(Identifier.fromNamespaceAndPath("thaumcraft", "thaumometer"))).legacy().getClass().getClassLoader();
                var api = Class.forName("baubles.api.BaublesApi", true, thaum);
                Object handler = LegacySmokeTools.call(api, "getBaublesHandler", lp);
                LegacySmokeTools.call(handler, "setStackInSlot", 4, goggles);
                LegacyBridgeMod.LOG.info("showcase gaps: bauble head slot {}", LegacySmokeTools.call(handler, "getStackInSlot", 4));
            } catch (Throwable e) { LegacyBridgeMod.LOG.error("showcase gaps: goggles", e); }
        });
        if (t == 670) mc.options.setCameraType(net.minecraft.client.CameraType.THIRD_PERSON_FRONT);
        if (t == 740) { Screenshot.grab(mc, false); LegacyBridgeMod.LOG.info("showcase gaps: player layers drawn {}", LegacyPlayerLooks.DRAWN); } // 6
        if (t == 750) mc.options.setCameraType(net.minecraft.client.CameraType.FIRST_PERSON);
        if (t >= 760 && t <= 800) mc.gui.toastManager().clear(); // the game's own toasts would cover the mod's
        if (t == 765) legacybridge.v1122.net.minecraft.client.Minecraft.func_71410_x().func_193033_an().func_192988_a(LegacySmokeThaumcraft.mpToast());
        if (t == 800) Screenshot.grab(mc, false); // 7
        if (t == 810) Screenshot.grab(mc, false); // 8: spare
        on.accept(820, sp -> {
            sp.setGameMode(GameType.CREATIVE);
            sp.getInventory().clearContent();
            sp.level().setBlock(at.offset(2, -1, -3), Blocks.STONE.defaultBlockState(), 3); // crystals only grow from rock
            String[] row = {"lamp_arcane", "lamp_growth", "lamp_fertility", "bellows", "crystal_aer"};
            for (int i = 0; i < row.length; i++) sp.level().setBlock(at.offset(i - 2, 0, -3), BuiltInRegistries.BLOCK.getValue(Identifier.fromNamespaceAndPath("thaumcraft", row[i])).defaultBlockState(), 3);
            sp.connection.teleport(at.getX() + 0.5, at.getY(), at.getZ() + 0.5, 180F, 25F);
        });
        if (t == 885 || t == 900) { // cracks on the crystal
            var crystal = at.offset(2, 0, -3);
            mc.level.destroyBlockProgress(-7, crystal, t == 885 ? 7 : -1);
            var parts = new java.util.ArrayList<net.minecraft.client.renderer.block.dispatch.BlockStateModelPart>();
            mc.getModelManager().getBlockStateModelSet().get(mc.level.getBlockState(crystal)).collectParts(net.minecraft.client.renderer.block.BlockAndTintGetter.EMPTY, BlockPos.ZERO, mc.level.getBlockState(crystal), net.minecraft.util.RandomSource.create(0), parts);
            LegacyBridgeMod.LOG.info("showcase gaps: crystal cracks {} quads", parts.stream().mapToInt(x -> x.getQuads(null).size()).sum());
        }
        if (t == 880 || t == 895) Screenshot.grab(mc, false); // the bellows at two moments
        if (t == 900) LegacyBridgeMod.LOG.info("showcase gaps: crystal {} broken {}", mc.level.getBlockState(at.offset(2, 0, -3)), mc.gameMode.destroyBlock(at.offset(2, 0, -3)));
        if (t == 903) Screenshot.grab(mc, false); // its bits
        on.accept(910, sp -> {
            for (int i = -2; i <= 2; i++) sp.level().setBlock(at.offset(i, 0, -3), Blocks.AIR.defaultBlockState(), 3);
            var slime = BuiltInRegistries.ENTITY_TYPE.getValue(Identifier.fromNamespaceAndPath("tconstruct", "blueslime")).create(sp.level(), net.minecraft.world.entity.EntitySpawnReason.COMMAND);
            slime.snapTo(at.getX() + 0.5, at.getY(), at.getZ() - 3.5, 0F, 0F);
            sp.level().addFreshEntity(slime);
            mob = slime;
        });
        if (t == 950) Screenshot.grab(mc, false); // the slime
        if (t >= 970 && t <= 985) for (var e : mc.level.entitiesForRendering()) // hurt, held here: a slow client runs the ten red ticks between two frames (that a hit arrives: multiplayer.sh)
            if (e instanceof LegacyBridgeEntity b && b.legacy() instanceof legacybridge.v1122.net.minecraft.entity.EntityLivingBase l) l.field_70737_aN = 10;
        if (t == 985) Screenshot.grab(mc, false); // red while hurt
        on.accept(995, sp -> { if (mob != null) mob.discard(); });
        if (t >= 1010 && t <= 1030) try { // a wisp's zap, across the view; a new one each tick: it is short
            var fx = Class.forName("thaumcraft.client.fx.FXDispatcher", true, ((LegacyBridgeItem) BuiltInRegistries.ITEM.getValue(Identifier.fromNamespaceAndPath("thaumcraft", "thaumometer"))).legacy().getClass().getClassLoader());
            double y = at.getY() + 0.8, z = at.getZ() - 2.5;
            LegacySmokeTools.call(fx.getField("INSTANCE").get(null), "arcBolt", at.getX() - 1.5, y, z, at.getX() + 2.5, y + 0.4, z, 0.4F, 0.6F, 1F, 0.6F);
        } catch (ReflectiveOperationException e) { LegacyBridgeMod.LOG.error("showcase gaps: bolt", e); }
        if (t == 1030) { Screenshot.grab(mc, false); LegacyBridgeMod.LOG.info("showcase gaps: bolt quads {}", LegacyParticles.Client.shapeQuads); }
    }

    private static void spawn(ServerPlayer sp, net.minecraft.world.entity.EntityType<? extends net.minecraft.world.entity.Mob> type) {
        if (mob != null) mob.discard();
        var m = type.create(sp.level(), net.minecraft.world.entity.EntitySpawnReason.COMMAND);
        m.setNoAi(true);
        m.snapTo(at.getX() + 0.5, at.getY(), at.getZ() - 3.5, 90F, 0F);
        sp.level().addFreshEntity(m);
        mob = m;
        sp.connection.teleport(at.getX() + 0.5, at.getY(), at.getZ() + 0.5, 180F, 20F);
    }

    /** What the thaumometer's aim finds on this side. */
    private static void log(Minecraft mc) {
        var lp = legacybridge.v1122.net.minecraft.client.Minecraft.func_71410_x().field_71439_g;
        var box = new legacybridge.v1122.net.minecraft.util.math.AxisAlignedBB(mc.player.getX() - 8, mc.player.getY() - 2, mc.player.getZ() - 8, mc.player.getX() + 8, mc.player.getY() + 4, mc.player.getZ() + 8);
        try {
            var item = (LegacyBridgeItem) BuiltInRegistries.ITEM.getValue(Identifier.fromNamespaceAndPath("thaumcraft", "thaumometer"));
            var field = Class.forName("thaumcraft.client.fx.ParticleEngine", true, item.legacy().getClass().getClassLoader()).getDeclaredField("particles");
            field.setAccessible(true);
            LegacyBridgeMod.LOG.info("showcase gaps: Thaumcraft particles by layer {}", java.util.Arrays.toString(java.util.Arrays.stream((java.util.Map<?, ?>[]) field.get(null))
                    .mapToInt(m -> m.values().stream().mapToInt(v -> ((java.util.List<?>) v).size()).sum()).toArray()));
        } catch (ReflectiveOperationException e) { LegacyBridgeMod.LOG.error("showcase gaps: particles", e); }
        LegacyBridgeMod.LOG.info("showcase gaps: client sees {}, finds itself by id {}", lp.field_70170_p.func_72839_b(lp, box), lp.field_70170_p.func_73045_a(mc.player.getId()) == lp);
    }
}
