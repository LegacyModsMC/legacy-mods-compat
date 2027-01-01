package legacybridge.backend;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeSet;

import legacybridge.v1122.net.minecraft.entity.EntityLiving;
import legacybridge.v1122.net.minecraft.nbt.NBTTagCompound;
import legacybridge.v1122.net.minecraftforge.fml.common.registry.EntityRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Blocks;
import java.util.Set;
import legacybridge.v1122.net.minecraft.world.World;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;

/**
 * Smoke: every mob of every mod, each alone in a closed pen (full of water for the ones that breathe it) until the end of the run.
 * Required of all: it appears, ticks without an error, and comes back from a save the same. Reported by name: who never moved, who shrugged off
 * a hit, who was gone early (a boss or a stationary plant may; a new mod's whole cast on a list means a gap in the bridge).
 */
final class LegacySmokeMobs {
    private LegacySmokeMobs() {}

    static final Map<String, Object> RESULT = new LinkedHashMap<>();
    private static final int WIDE = 13, HIGH = 9, ROW = 12;
    private static final class Mob {
        String name; EntityLiving legacy; Entity modern; net.minecraft.world.phys.Vec3 from; double moved;
    }
    private static final List<Mob> MOBS = new ArrayList<>();
    private static final TreeSet<String> SPAWN = new TreeSet<>(), SAVE = new TreeSet<>();
    private static List<EntityRegistry.Registration> kinds = List.of();
    private static ServerLevel level;
    private static BlockPos base;

    static void start(ServerLevel l) {
        level = l;
        base = new BlockPos(-6000, l.getMaxY() - 40, 0);
        kinds = EntityRegistry.legacyBridgeRegistered().stream().filter(r -> EntityLiving.class.isAssignableFrom(r.type()) && !java.lang.reflect.Modifier.isAbstract(r.type().getModifiers())).toList();
        for (int cx = 0; cx <= ROW * WIDE >> 4; cx++) for (int cz = 0; cz <= (kinds.size() / ROW + 1) * WIDE >> 4; cz++) l.setChunkForced((base.getX() >> 4) + cx, (base.getZ() >> 4) + cz, true);
    }

    private static BlockPos pen(int i) { return base.offset(i % ROW * WIDE, 0, i / ROW * WIDE); }

    static void tick() {
        if (MOBS.isEmpty() && SPAWN.isEmpty()) {
            if (kinds.isEmpty() || !level.isPositionEntityTicking(base) || !level.isPositionEntityTicking(pen(kinds.size() - 1)) || !level.isPositionEntityTicking(pen(ROW - 1).offset(WIDE, 0, 0))) return;
            var all = new net.minecraft.world.phys.AABB(base).expandTowards(ROW * WIDE, HIGH, (kinds.size() / ROW + 1) * WIDE).inflate(8);
            level.getEntities((Entity) null, all, e -> !(e instanceof net.minecraft.world.entity.player.Player)).forEach(Entity::discard);
            for (int i = 0; i < kinds.size(); i++) put(kinds.get(i), pen(i));
        }
        for (var m : MOBS) if (!m.modern.isRemoved()) m.moved = Math.max(m.moved, m.modern.position().distanceTo(m.from));
    }

    private static void put(EntityRegistry.Registration r, BlockPos pen) {
        String name = r.id().toString();
        try {
            var world = LegacyWorlds.get(level);
            var m = new Mob();
            m.name = name;
            m.legacy = (EntityLiving) r.type().getConstructor(World.class).newInstance(world);
            boolean wet = m.legacy.func_70648_aU() && !m.legacy.func_70662_br(); // canBreatheUnderwater, and not because it is undead
            for (int x = 0; x < WIDE; x++) for (int z = 0; z < WIDE; z++) for (int y = 0; y < HIGH; y++) {
                boolean shell = x == 0 || z == 0 || x == WIDE - 1 || z == WIDE - 1 || y == 0 || y == HIGH - 1;
                level.setBlock(pen.offset(x, y, z), (shell ? Blocks.BEDROCK : wet ? Blocks.WATER : Blocks.AIR).defaultBlockState(), 2 | 16);
            }
            m.legacy.func_70012_b(pen.getX() + WIDE / 2 + 0.5, pen.getY() + (wet ? 3 : 1), pen.getZ() + WIDE / 2 + 0.5, 0F, 0F);
            m.legacy.func_180482_a(world.func_175649_E(m.legacy.func_180425_c()), null); // onInitialSpawn
            for (var o : m.legacy.getClass().getMethods()) if (o.getName().equals("setOwnerId") && java.util.Arrays.equals(o.getParameterTypes(), new Class<?>[] {java.util.UUID.class}))
                o.invoke(m.legacy, new java.util.UUID(0, 1)); // Thaumcraft's turrets are always placed by someone; the advanced one's targeting reads its owner's id unchecked
            world.func_72838_d(m.legacy);
            m.legacy.func_110163_bv(); // enablePersistence: no player is near
            m.modern = LegacyTeleport.modern(m.legacy);
            if (m.modern == null) { SPAWN.add(name + ": the world refused it"); return; }
            m.from = m.modern.position();
            MOBS.add(m);
        } catch (ReflectiveOperationException | RuntimeException | LinkageError e) {
            var why = e instanceof java.lang.reflect.InvocationTargetException t ? t.getCause() : e;
            LegacyBridgeMod.LOG.error("SMOKE mobs: {} failed to spawn", name, why);
            SPAWN.add(name + ": " + why);
        }
    }

    static void finish() {
        var ticking = new TreeSet<String>();
        var still = new TreeSet<String>();
        var gone = new TreeSet<String>();
        var unhurt = new TreeSet<String>();
        var snappedBack = new TreeSet<String>();
        var dropless = new TreeSet<String>();
        dropping = 0;
        for (var m : MOBS) {
            if (LegacyBridgeEntity.FAILED.contains(m.legacy.getClass().getName() + ":tick")) ticking.add(m.name);
            if (m.modern.isRemoved()) { gone.add(m.name); continue; }
            if (m.moved < 0.3) still.add(m.name);
            reload(m);
            double high = m.modern.getY() + 25; // as /tp does; far, for a manticore flies 1.9 blocks in a tick by itself
            m.modern.teleportTo(m.modern.getX(), high, m.modern.getZ());
            m.modern.tick();
            if (Math.abs(m.modern.getY() - high) > 5) snappedBack.add(m.name + " " + (m.modern.getY() - high));
            if (m.modern.isRemoved()) { gone.add(m.name); continue; }
            drops(m, dropless);
            try {
                float before = m.legacy.func_110143_aJ();
                m.legacy.field_70172_ad = 0; // hurtResistantTime
                m.modern.hurtServer(level, level.damageSources().generic(), 1000F);
                if (m.legacy.func_110143_aJ() >= before && !m.modern.isRemoved()) unhurt.add(m.name);
            } catch (RuntimeException | LinkageError e) {
                LegacyBridgeMod.LOG.error("SMOKE mobs: hitting {} failed", m.name, e);
                ticking.add(m.name + " (hit): " + e);
            }
            m.modern.discard();
        }
        for (int cx = 0; cx <= ROW * WIDE >> 4; cx++) for (int cz = 0; cz <= (kinds.size() / ROW + 1) * WIDE >> 4; cz++) level.setChunkForced((base.getX() >> 4) + cx, (base.getZ() >> 4) + cz, false);
        String eggs = eggs();
        // a type the game never sends the place of stands still on every player's screen (the Aether's, 29 Dec)
        var unsent = EntityRegistry.legacyBridgeRegistered().stream().filter(r -> r.updateFrequency() < Integer.MAX_VALUE && !LegacyBridgeEntity.typeOf(r.type()).hasUpdateInterval()).map(r -> r.id().toString()).toList();
        RESULT.put("unsent", unsent.toString());
        RESULT.put("eggs", eggs);
        RESULT.put("mobs", MOBS.size() + " of " + kinds.size());
        RESULT.put("spawnFailed", SPAWN.toString());
        RESULT.put("tickFailed", ticking.toString());
        RESULT.put("saveFailed", SAVE.toString());
        RESULT.put("teleportFailed", snappedBack.toString());
        RESULT.put("neverMoved", still.toString());
        RESULT.put("goneEarly", gone.toString());
        RESULT.put("unhurt", unhurt.toString());
        RESULT.put("simpleDrops", dropping + " checked, nothing from " + dropless);
        RESULT.put("status", MOBS.isEmpty() ? "no mob was ever placed" : SPAWN.isEmpty() && ticking.isEmpty() && SAVE.isEmpty() && snappedBack.isEmpty() && dropless.isEmpty() && dropping > 0 && unsent.isEmpty() && !eggs.contains("wrong") ? "ok" : "failed");
    }

    private static int dropping;
    /** A mob that names one item as its drop, and leaves the dropping to 1.12.2, drops it (nothing did before 30 Dec). */
    private static void drops(Mob m, Set<String> dropless) {
        if (legacybridge.facade.Overrides.has(m.legacy.getClass(), null, "func_70628_a", "func_184610_a", "func_184647_J")) return; // func_184647_J: it has a loot table
        try {
            var drop = legacybridge.v1122.net.minecraft.entity.EntityLivingBase.class.getDeclaredMethod("func_146068_u");
            var few = EntityLiving.class.getDeclaredMethod("func_70628_a", boolean.class, int.class);
            drop.setAccessible(true);
            few.setAccessible(true);
            if (drop.invoke(m.legacy) == null) return;
            dropping++;
            m.legacy.capturedDrops = new ArrayList();
            m.legacy.captureDrops = true;
            for (int i = 0; i < 40; i++) few.invoke(m.legacy, true, 0);
            if (m.legacy.capturedDrops.isEmpty()) dropless.add(m.name);
        } catch (ReflectiveOperationException e) { dropless.add(m.name + ": " + e.getCause()); }
        finally { m.legacy.captureDrops = false; }
    }

    /** Showcase: page n of a mod's mobs, smallest first (eight, in two rows, the back one on a step, facing the camera, AI off), the page before it cleared away. */
    static void showcase(net.minecraft.server.level.ServerPlayer sp, String modId, int page) {
        if (sp == null) return;
        var l = sp.level();
        var world = LegacyWorlds.get(l);
        var cast = new ArrayList<EntityLiving>();
        var ids = new java.util.IdentityHashMap<EntityLiving, Object>();
        for (var r : EntityRegistry.legacyBridgeRegistered()) if (r.id().toString().startsWith(modId + ":") && EntityLiving.class.isAssignableFrom(r.type()) && !java.lang.reflect.Modifier.isAbstract(r.type().getModifiers()))
            try {
                var mob = (EntityLiving) r.type().getConstructor(World.class).newInstance(world);
                cast.add(mob);
                ids.put(mob, r.id());
            } catch (ReflectiveOperationException | RuntimeException | LinkageError e) { LegacyBridgeMod.LOG.error("showcase: {} failed", r.id(), e); }
        cast.sort(java.util.Comparator.comparingDouble(m -> Math.max(m.field_70130_N, m.field_70131_O)));
        var now = cast.subList(Math.min(cast.size(), page * 8), Math.min(cast.size(), page * 8 + 8));
        if (now.isEmpty()) return;
        var last = now.get(now.size() - 1);
        double apart = Math.max(1.2, 1.5 * Math.max(last.field_70130_N, last.field_70131_O));
        int step = (int) Math.max(1, Math.round(apart * 0.6));
        var at = new BlockPos(3000, 200, 3000);
        l.getEntitiesOfClass(LegacyBridgeEntity.class, new net.minecraft.world.phys.AABB(at).inflate(60)).forEach(Entity::discard);
        for (int x = -20; x <= 20; x++) for (int z = -20; z <= 20; z++) for (int y = -1; y < 8; y++) l.setBlock(at.offset(x, y, z), (y < 0 || y < step && z <= -apart / 2 ? Blocks.SMOOTH_STONE : Blocks.AIR).defaultBlockState(), 2);
        sp.setGameMode(net.minecraft.world.level.GameType.CREATIVE);
        sp.getAbilities().flying = true;
        sp.onUpdateAbilities();
        sp.connection.teleport(at.getX() + 0.5, at.getY() + apart * 1.1 + step - 1.6, at.getZ() + 0.5 + apart * 2.5, 180F, 22F);
        world.func_72877_b(6000);
        for (int n = 0; n < now.size(); n++) {
            var mob = now.get(n);
            mob.func_70012_b(at.getX() + 0.5 + (n % 4 - 1.5) * apart, at.getY() + (n < 4 ? 0 : step), at.getZ() + 0.5 - (n < 4 ? 0 : apart * 1.3), 0F, 0F);
            mob.func_180482_a(world.func_175649_E(mob.func_180425_c()), null); // onInitialSpawn
            mob.func_94061_f(true); // setNoAI
            world.func_72838_d(mob);
            LegacyBridgeMod.LOG.info("showcase: page {} {} place {}: {}", page, n < 4 ? "front" : "back", n % 4 + 1, ids.get(mob));
        }
    }

    /** Every spawn egg on the creative tab, used on a block by a player: its own mob stands there, and it has a name. */
    private static String eggs() {
        var player = net.neoforged.neoforge.common.util.FakePlayerFactory.getMinecraft(level);
        var floor = pen(0);
        var wrong = new TreeSet<String>();
        int n = 0;
        try {
            for (var egg : LegacyContent.subItems(legacybridge.v1122.net.minecraft.init.Items.field_151063_bx)) {
                String id = String.valueOf(legacybridge.v1122.net.minecraft.item.ItemMonsterPlacer.func_190908_h(egg));
                var modern = LegacyStacks.toModern(egg);
                n++;
                if (modern.isEmpty() || modern.getHoverName().getString().contains(":")) { wrong.add(id + " named " + modern.getHoverName().getString()); continue; }
                player.setItemInHand(InteractionHand.MAIN_HAND, modern);
                var hit = new net.minecraft.world.phys.BlockHitResult(net.minecraft.world.phys.Vec3.atCenterOf(floor), net.minecraft.core.Direction.UP, floor.offset(WIDE / 2, 0, WIDE / 2), false);
                NeoForgeWorldAccess.LAST_SPAWNED = null;
                modern.useOn(new net.minecraft.world.item.context.UseOnContext(player, InteractionHand.MAIN_HAND, hit));
                var made = NeoForgeWorldAccess.LAST_SPAWNED;
                if (made == null || !net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.getKey(made.getType()).toString().equals(id)) wrong.add(id + " made " + made);
                if (made != null) made.discard();
            }
        } catch (RuntimeException | LinkageError e) {
            LegacyBridgeMod.LOG.error("SMOKE mobs: eggs failed", e);
            wrong.add(e.toString());
        } finally { player.setItemInHand(InteractionHand.MAIN_HAND, net.minecraft.world.item.ItemStack.EMPTY); }
        if (n == 0 && kinds.stream().anyMatch(r -> r.egg() != null)) wrong.add("none on the tab");
        return n + " eggs" + (wrong.isEmpty() ? "" : ", wrong " + wrong);
    }

    /** The mods' own code: the valkyrie reads its place from the wrong key, the werewolf's setHealth caps its human form at 15. */
    private static final Set<String> OWN_HABIT = Set.of("aether_legacy:valkyrie SafePos", "mocreatures:werewolf Health");

    /** A list (the attributes) says the same in any order. */
    private static String sorted(Object tag) {
        if (!(tag instanceof legacybridge.v1122.net.minecraft.nbt.NBTTagList l)) return String.valueOf(tag).replace("-0.0f", "0.0f");
        var out = new ArrayList<String>();
        for (Object o : l) out.add(o.toString().replace("-0.0f", "0.0f"));
        java.util.Collections.sort(out);
        return out.toString();
    }

    /** Written, read into a fresh one and written again: the mod's own data must be the same (a chunk going to disk and back). */
    private static void reload(Mob m) {
        try {
            var saved = m.legacy.func_189511_e(new NBTTagCompound()); // writeToNBT
            var modern = LegacyNbt.toModern(saved);
            var other = (EntityLiving) m.legacy.getClass().getConstructor(World.class).newInstance(m.legacy.field_70170_p);
            other.func_70020_e((NBTTagCompound) LegacyNbt.toLegacy(modern)); // readFromNBT
            var again = other.func_189511_e(new NBTTagCompound());
            for (Object k : saved.func_150296_c()) if (!sorted(saved.func_74781_a((String) k)).equals(sorted(again.func_74781_a((String) k))) && !OWN_HABIT.contains(m.name + " " + k))
                SAVE.add(m.name + " " + k + " " + saved.func_74781_a((String) k) + " -> " + again.func_74781_a((String) k));
        } catch (ReflectiveOperationException | RuntimeException | LinkageError e) {
            LegacyBridgeMod.LOG.error("SMOKE mobs: saving {} failed", m.name, e);
            SAVE.add(m.name + ": " + e);
        }
    }
}
