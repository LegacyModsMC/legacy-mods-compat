package legacybridge.backend;

import java.util.List;
import legacybridge.v1122.net.minecraft.entity.EnumCreatureType;
import legacybridge.v1122.net.minecraftforge.fml.common.registry.EntityRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.levelgen.Heightmap;

/**
 * Natural spawning of 1.12.2 mod mobs (K26): the wishes mods recorded with {@code EntityRegistry.addSpawn}.
 * shortcut: our own small spawner, not the modern NaturalSpawner (that needs a Mob type, a placement and biome JSON per mob).
 * Every 2 s, for each player, one attempt at a random spot 24-64 blocks away on the surface: pick a spawn entry whose biomes
 * include that biome (by id), or one of the mod mobs on a mod biome's own spawn lists (vanilla mobs on them are in its biome file), a group of min..max, capped at 8 of a class near the player.
 * Like 1.12's WorldEntitySpawner it calls onInitialSpawn (func_180482_a) per mob, sharing the group data.
 * Monsters need light 7 or less and a non-peaceful world, creatures light 9 or more. No caves or mob-type placement rules.
 */
final class LegacySpawner {
    private LegacySpawner() {}

    static void tick(ServerLevel level) {
        if (level.getGameTime() % 40 != 0 || !LegacyWorlds.get(level).func_82736_K().legacyBridgeSpawns()) return; // a mod does all spawning itself
        var spawns = EntityRegistry.legacyBridgeSpawns();
        for (var p : level.players()) attempt(level, p.blockPosition(), spawns, true, 24, 64);
    }

    /** The biome's vanilla monsters: a mod's monster shares the night with them, as 1.12.2 (Thaumcraft's angry zombies: 10 in 525). */
    private static List<Object> vanillaMonsters(ServerLevel level, BlockPos pos) {
        var b = LegacyWorlds.get(level).func_180494_b(new legacybridge.v1122.net.minecraft.util.math.BlockPos(pos.getX(), pos.getY(), pos.getZ()));
        var out = new java.util.ArrayList<Object>();
        for (Object o : b.func_76747_a(EnumCreatureType.MONSTER)) {
            var e = (legacybridge.v1122.net.minecraft.world.biome.Biome.SpawnListEntry) o;
            if (LegacyBridgeEntity.typeOf(e.field_76300_b) == null) out.add(e);
        }
        return out;
    }

    /** Smoke runs only: the mod mobs on each biome's lists before the world loads, for the checks. A spawner mod empties the lists to spawn by itself. */
    private static final java.util.Map<legacybridge.v1122.net.minecraft.world.biome.Biome, List<EntityRegistry.Spawn>> MADE = new java.util.HashMap<>();
    static void remember() { for (Object o : legacybridge.v1122.net.minecraft.world.biome.Biome.field_185377_q) { var b = (legacybridge.v1122.net.minecraft.world.biome.Biome) o; MADE.put(b, own(b, List.of())); } }
    /** Has a spawner mod taken this biome's own mobs? */
    static boolean emptied(legacybridge.v1122.net.minecraft.world.biome.Biome b) {
        return !MADE.getOrDefault(b, List.of()).isEmpty() && java.util.Arrays.stream(EnumCreatureType.values()).allMatch(k -> b.func_76747_a(k).isEmpty());
    }

    /** The mod mobs on the biome's own lists: a mod biome's (Thaumcraft's Magical Forest: Pech, Wisp) or put on a vanilla biome's directly. */
    private static List<EntityRegistry.Spawn> own(legacybridge.v1122.net.minecraft.world.biome.Biome b, List<EntityRegistry.Spawn> added) {
        var out = new java.util.ArrayList<EntityRegistry.Spawn>();
        for (var kind : EnumCreatureType.values()) for (Object o : b.func_76747_a(kind)) {
            var e = (legacybridge.v1122.net.minecraft.world.biome.Biome.SpawnListEntry) o;
            // an addSpawn for the same mob and biome replaces the list entry, as 1.12.2
            if (LegacyBridgeEntity.typeOf(e.field_76300_b) != null && added.stream().noneMatch(s -> s.type() == e.field_76300_b && s.kind() == kind && s.biomes().contains(b))) out.add(new EntityRegistry.Spawn(e.field_76300_b, e.field_76292_a, e.field_76301_c, e.field_76299_d, kind, List.of(b)));
        }
        if (out.isEmpty()) out.addAll(MADE.getOrDefault(b, List.of()));
        return out;
    }

    /** One attempt with just these entries (checks), or with the biome's own lists if there are none. */
    static int attempt(ServerLevel level, BlockPos origin, List<EntityRegistry.Spawn> spawns, int minDist, int maxDist) { return attempt(level, origin, spawns, spawns.isEmpty(), minDist, maxDist); }

    /** One attempt around {@code origin}, with these entries and, if asked, the ones on the biome's own lists; returns how many mobs it spawned. */
    static int attempt(ServerLevel level, BlockPos origin, List<EntityRegistry.Spawn> spawns, boolean lists, int minDist, int maxDist) {
        var r = level.getRandom();
        double a = r.nextDouble() * Math.PI * 2, d = minDist + r.nextDouble() * (maxDist - minDist);
        int x = origin.getX() + (int) Math.round(Math.cos(a) * d), z = origin.getZ() + (int) Math.round(Math.sin(a) * d);
        if (!level.hasChunkAt(new BlockPos(x, origin.getY(), z))) return 0;
        var pos = new BlockPos(x, level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z), z);
        if (level.getBlockState(pos.below()).isAir()) return 0; // nothing to stand on (the Aether's void): 1.12.2's ON_GROUND rule
        boolean wet = level.getFluidState(pos.below()).is(net.minecraft.tags.FluidTags.WATER);
        String biome = level.getBiome(pos).unwrapKey().map(k -> k.identifier().toString()).orElse("");
        int light = level.getMaxLocalRawBrightness(pos);
        var world = LegacyWorlds.get(level);
        var fits = new java.util.ArrayList<EntityRegistry.Spawn>();
        int vanilla = 0;
        var here = java.util.stream.Stream.concat(spawns.stream().filter(s -> s.biomes().stream().anyMatch(b -> b != null && b.getRegistryName() != null && b.getRegistryName().toString().equals(biome))), (lists ? own(world.func_180494_b(new legacybridge.v1122.net.minecraft.util.math.BlockPos(pos.getX(), pos.getY(), pos.getZ())), spawns) : List.<EntityRegistry.Spawn>of()).stream())
                .filter(s -> LegacyBridgeEntity.typeOf(s.type()) != null).toList();
        for (var kind : EnumCreatureType.values()) {
            if (wet != (kind == EnumCreatureType.WATER_CREATURE)) continue; // fish in water only, the others not on it
            // Forge's PotentialSpawns: a mod may change the list for this place (Tinkers: only its slimes on a slime island)
            var mine = new java.util.IdentityHashMap<Object, EntityRegistry.Spawn>();
            var list = new java.util.ArrayList<Object>(kind == EnumCreatureType.MONSTER ? vanillaMonsters(level, pos) : List.of());
            for (var s : here) if (s.kind() == kind) { var e = new legacybridge.v1122.net.minecraft.world.biome.Biome.SpawnListEntry(s.type(), s.weight(), s.min(), s.max()); mine.put(e, s); list.add(e); }
            if (legacybridge.v1122.net.minecraftforge.common.ForgeHooks.legacyBridgePost(new legacybridge.v1122.net.minecraftforge.event.world.WorldEvent.PotentialSpawns(world, kind, new legacybridge.v1122.net.minecraft.util.math.BlockPos(pos.getX(), pos.getY(), pos.getZ()), list))) continue;
            if (kind == EnumCreatureType.MONSTER && level.getDifficulty() == net.minecraft.world.Difficulty.PEACEFUL) continue;
            boolean lit = kind == EnumCreatureType.MONSTER ? light <= 7 : kind != EnumCreatureType.CREATURE || light >= 9;
            for (Object o : list) {
                var e = (legacybridge.v1122.net.minecraft.world.biome.Biome.SpawnListEntry) o;
                if (LegacyBridgeEntity.typeOf(e.field_76300_b) == null) { if (kind == EnumCreatureType.MONSTER) vanilla += e.field_76292_a; }
                else if (!mine.containsKey(e)) fits.add(new EntityRegistry.Spawn(e.field_76300_b, e.field_76292_a, e.field_76301_c, e.field_76299_d, kind, List.of())); // added by the handler: its getCanSpawnHere judges the light
                else if (lit) fits.add(mine.get(e));
            }
        }
        int total = fits.stream().mapToInt(s -> Math.max(1, s.weight())).sum();
        if (total == 0) return 0;
        int pick = r.nextInt(total + (fits.stream().anyMatch(s -> s.kind() == EnumCreatureType.MONSTER) ? vanilla : 0));
        if (pick >= total) return 0; // the modern game spawns those
        EntityRegistry.Spawn chosen = fits.get(0);
        for (var s : fits) { pick -= Math.max(1, s.weight()); if (pick < 0) { chosen = s; break; } }
        var box = new net.minecraft.world.phys.AABB(origin).inflate(maxDist * 2.0, 64, maxDist * 2.0);
        var type = LegacyBridgeEntity.typeOf(chosen.type());
        if (type == null || level.getEntities(type, box, e -> true).size() >= 8) return 0;
        legacybridge.v1122.net.minecraft.entity.IEntityLivingData group = null; // 1.12 WorldEntitySpawner: one livingData shared by the whole group
        int n = chosen.min() + r.nextInt(Math.max(1, chosen.max() - chosen.min() + 1)), made = 0;
        for (int i = 0; i < n; i++) {
            try {
                var e = (legacybridge.v1122.net.minecraft.entity.Entity) chosen.type().getConstructor(legacybridge.v1122.net.minecraft.world.World.class).newInstance(world);
                int mx = pos.getX() + r.nextInt(7) - 3, mz = pos.getZ() + r.nextInt(7) - 3;
                if (level.getBlockState(new BlockPos(mx, pos.getY() - 1, mz)).isAir()) continue; // each member needs ground too, as 1.12.2
                e.func_70012_b(mx + 0.5, wet ? pos.getY() - 1 : pos.getY(), mz + 0.5, r.nextFloat() * 360F, 0F);
                if (e instanceof legacybridge.v1122.net.minecraft.entity.EntityLiving l) {
                    var may = legacybridge.v1122.net.minecraftforge.event.ForgeEventFactory.canEntitySpawn(l, world, mx + 0.5F, pos.getY(), mz + 0.5F, false);
                    if (may == legacybridge.v1122.net.minecraftforge.fml.common.eventhandler.Event.Result.DENY || may == legacybridge.v1122.net.minecraftforge.fml.common.eventhandler.Event.Result.DEFAULT && !l.func_70601_bi()) continue; // getCanSpawnHere
                }
                if (e instanceof legacybridge.v1122.net.minecraft.entity.EntityLiving ll) group = ll.func_180482_a(world.func_175649_E(new legacybridge.v1122.net.minecraft.util.math.BlockPos(mx, pos.getY(), mz)), group); // onInitialSpawn: Chickens picks its type here
                if (world.func_72838_d(e)) made++;
            } catch (ReflectiveOperationException | RuntimeException | LinkageError ex) {
                LegacyBridgeMod.LOG.warn("natural spawn of {} failed", chosen.type().getName(), ex instanceof java.lang.reflect.InvocationTargetException ite ? ite.getCause() : ex);
                break;
            }
        }
        return made;
    }
}
