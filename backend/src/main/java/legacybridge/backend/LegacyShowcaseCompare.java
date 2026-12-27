package legacybridge.backend;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;

/**
 * -PshowcaseCompare: fixed scenes of other mods' drawing (Thaumcraft's mobs and golem, IC2 and GraviSuite armour on the
 * player), to be run before and after a change to shared drawing code and compared by eye. SHOTS=10.
 */
final class LegacyShowcaseCompare {
    private LegacyShowcaseCompare() {}

    private static final BlockPos AT = new BlockPos(3000, 200, 3000);

    private static final List<legacybridge.v1122.net.minecraft.entity.EntityLiving> HELD = new ArrayList<>();
    private static final List<double[]> SPOTS = new ArrayList<>();

    static void tick(Minecraft mc, int t) {
        var server = mc.getSingleplayerServer();
        if (server == null) return;
        var id = mc.player.getUUID();
        java.util.function.BiConsumer<Integer, java.util.function.Consumer<ServerPlayer>> at = (when, what) -> {
            if (t == when) server.execute(() -> {
                var sp = server.getPlayerList().getPlayer(id);
                if (sp != null) try { what.accept(sp); } catch (Throwable ex) { LegacyBridgeMod.LOG.error("showcaseCompare: step {} failed", when, ex); }
            });
        };
        if (t > 300 && t < 840) server.execute(() -> { // their AI and attacks move them: back to their spots each tick
            for (int i = 0; i < HELD.size(); i++) {
                var m = HELD.get(i);
                var p = SPOTS.get(i);
                m.func_70012_b(p[0], p[1], p[2], 0F, 0F);
                m.field_70159_w = m.field_70181_x = m.field_70179_y = 0;
            }
        });
        at.accept(200, sp -> stage(sp));
        for (int g = 0; g < 6; g++) {
            int start = 300 + g * 90, group = g;
            at.accept(start, sp -> mobs(sp, group));
            if (t == start + 70) shot(mc);
        }
        at.accept(860, sp -> { clear(sp); wear(sp, "ic2", "quantum_helmet", "quantum_chestplate", "quantum_leggings", "quantum_boots"); });
        at.accept(1000, sp -> wear(sp, "ic2", "nano_helmet", "nano_chestplate", "nano_leggings", "nano_boots"));
        at.accept(1100, sp -> { var s = item("gravisuite", "gravichestplate"); if (s != null) sp.setItemSlot(EquipmentSlot.CHEST, s); });
        if (t == 900) mc.options.setCameraType(CameraType.THIRD_PERSON_FRONT);
        if (t == 970) shot(mc);
        if (t == 1070) shot(mc);
        if (t == 1180) shot(mc);
        if (t == 1190) mc.options.setCameraType(CameraType.THIRD_PERSON_BACK);
        if (t == 1250) shot(mc);
    }

    private static void shot(Minecraft mc) {
        mc.gui.hud.getChat().clearMessages(false);
        Screenshot.grab(mc, false);
    }

    private static void stage(ServerPlayer sp) {
        var l = sp.level();
        var server = l.getServer();
        server.getCommands().performPrefixedCommand(server.createCommandSourceStack(), "time set noon");
        server.getCommands().performPrefixedCommand(server.createCommandSourceStack(), "weather clear");
        for (var p : BlockPos.betweenClosed(AT.offset(-10, -1, -16), AT.offset(10, 6, 6)))
            l.setBlock(p, p.getY() < AT.getY() ? net.minecraft.world.level.block.Blocks.SMOOTH_STONE.defaultBlockState() : net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(), 2);
        clear(sp);
        sp.getInventory().clearContent();
        sp.getAbilities().flying = true;
        sp.onUpdateAbilities();
        sp.connection.teleport(AT.getX() + 0.5, AT.getY() + 0.5, AT.getZ() + 0.5, 180F, 15F);
    }

    private static void clear(ServerPlayer sp) {
        HELD.clear();
        SPOTS.clear();
        for (var e : sp.level().getEntitiesOfClass(net.minecraft.world.entity.Entity.class, new net.minecraft.world.phys.AABB(AT).inflate(40), e -> !(e instanceof ServerPlayer))) e.discard();
        // and what an earlier group placed (the cultist leader puts banners up)
        for (var p : BlockPos.betweenClosed(AT.offset(-10, 0, -16), AT.offset(10, 6, 6))) if (!sp.level().getBlockState(p).isAir()) sp.level().setBlock(p, net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(), 2);
    }

    /** Six of Thaumcraft's living entities (by id, sorted), standing still in two rows in front of the player. */
    private static void mobs(ServerPlayer sp, int group) {
        clear(sp);
        var world = LegacyWorlds.get(sp.level());
        List<String> ids = new ArrayList<>();
        for (Object o : legacybridge.v1122.net.minecraft.entity.EntityList.func_180124_b()) if (o.toString().startsWith("thaumcraft:") && !o.toString().contains("portal")) ids.add(o.toString());
        java.util.Collections.sort(ids);
        List<legacybridge.v1122.net.minecraft.entity.EntityLiving> mobs = new ArrayList<>();
        for (String name : ids) {
            var e = legacybridge.v1122.net.minecraft.entity.EntityList.func_188429_b(new legacybridge.v1122.net.minecraft.util.ResourceLocation(name), world);
            if (e instanceof legacybridge.v1122.net.minecraft.entity.EntityLiving m) mobs.add(m);
        }
        if (group == 0) LegacyBridgeMod.LOG.info("showcaseCompare: {} Thaumcraft mobs: {}", mobs.size(), ids);
        for (int i = 0; i < 6 && group * 6 + i < mobs.size(); i++) {
            var m = mobs.get(group * 6 + i);
            try {
                if (m.getClass().getName().endsWith("EntityThaumcraftGolem")) golem(m);
                m.func_94061_f(true);
                double[] spot = {AT.getX() + 0.5 + (i % 3 - 1) * 2.8, AT.getY(), AT.getZ() + (i < 3 ? -4.5 : -8.5)};
                m.func_70012_b(spot[0], spot[1], spot[2], 0F, 0F);
                HELD.add(m);
                SPOTS.add(spot);
                LegacyBridgeMod.LOG.info("showcaseCompare: group {} slot {} {} spawned {}", group, i, m.getClass().getSimpleName(), world.func_72838_d(m));
            } catch (Throwable ex) { LegacyBridgeMod.LOG.error("showcaseCompare: {} failed", m.getClass().getSimpleName(), ex); }
        }
    }

    /** As ItemGolemPlacer: parts, owner flag and valid spawn (an unplaced golem removes itself). */
    private static void golem(Object e) throws Exception {
        var cl = e.getClass().getClassLoader();
        Object props = cl.loadClass("thaumcraft.common.golems.GolemProperties").getConstructor().newInstance();
        call(props, "setMaterial", ((Object[]) call(cl.loadClass("thaumcraft.api.golems.parts.GolemMaterial"), "getMaterials"))[0]);
        call(props, "setHead", ((Object[]) call(cl.loadClass("thaumcraft.api.golems.parts.GolemHead"), "getHeads"))[0]);
        call(props, "setArms", ((Object[]) call(cl.loadClass("thaumcraft.api.golems.parts.GolemArm"), "getArms"))[0]);
        call(e, "setProperties", props);
        call(e, "setValidSpawn");
        call(e, "setOwned", true);
    }

    private static Object call(Object target, String name, Object... args) throws Exception {
        Class<?> c = target instanceof Class<?> k ? k : target.getClass();
        for (var m : c.getMethods())
            if (m.getName().equals(name) && m.getParameterCount() == args.length) return m.invoke(target instanceof Class<?> ? null : target, args);
        throw new NoSuchMethodException(name);
    }

    private static ItemStack item(String ns, String path) {
        var i = BuiltInRegistries.ITEM.getOptional(Identifier.fromNamespaceAndPath(ns, path)).orElse(null);
        if (i == null) { LegacyBridgeMod.LOG.warn("showcaseCompare: no item {}:{}", ns, path); return null; }
        return LegacyContent.stack(i, 0);
    }

    private static void wear(ServerPlayer sp, String ns, String... paths) {
        var slots = new EquipmentSlot[] {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
        for (int i = 0; i < 4; i++) { var s = item(ns, paths[i]); if (s != null) sp.setItemSlot(slots[i], s); }
    }
}
