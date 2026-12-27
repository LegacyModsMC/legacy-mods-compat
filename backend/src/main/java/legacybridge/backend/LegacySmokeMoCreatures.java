package legacybridge.backend;

import java.lang.reflect.Field;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.TreeMap;
import legacybridge.v1122.net.minecraft.entity.EntityLiving;
import legacybridge.v1122.net.minecraftforge.fml.common.registry.EntityRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.Heightmap;

/**
 * Mo' Creatures and its spawner (CustomMobSpawner), by reflection: the spawner knows the biomes and lets mobs out around a player, the
 * Wyvern Lair has its land and its portal, and a fed animal is a pet that goes into an amulet and comes out the same. Skipped (ok) without them.
 */
final class LegacySmokeMoCreatures {
    private LegacySmokeMoCreatures() {}

    static final Map<String, Object> RESULT = new LinkedHashMap<>();
    private static final int AT = 5000; // x and z of the overworld checks, far from the other sections
    private static ServerLevel level;
    private static ClassLoader cl;
    private static net.neoforged.neoforge.common.util.FakePlayer player;

    private interface Check { String run() throws Exception; }

    private static void step(String name, Check c) {
        String why;
        try { why = c.run(); }
        catch (Exception | LinkageError t) {
            Throwable cause = t instanceof java.lang.reflect.InvocationTargetException i ? i.getCause() : t;
            LegacyBridgeMod.LOG.error("SMOKE mocreatures: {} failed", name, cause);
            why = String.valueOf(cause);
        }
        if (why == null) return;
        RESULT.put(name + "Failed", why);
        RESULT.putIfAbsent("status", name + " failed");
    }

    static void run(ServerLevel l) {
        var any = EntityRegistry.legacyBridgeRegistered().stream().filter(r -> r.id().toString().startsWith("mocreatures:")).findFirst().orElse(null);
        if (any == null) { RESULT.put("status", "ok"); RESULT.put("note", "skipped: Mo' Creatures not loaded"); return; }
        level = l;
        cl = any.type().getClassLoader();
        player = net.neoforged.neoforge.common.util.FakePlayerFactory.get(l, new com.mojang.authlib.GameProfile(java.util.UUID.fromString("1e9ac4b0-0b0a-4b0a-9b0a-0b0a0b0a1001"), "[LegacyBridgePets]"));
        int c = AT >> 4, r = 4;
        for (int x = c - r; x <= c + r; x++) for (int z = c - r; z <= c + r; z++) { l.setChunkForced(x, z, true); l.getChunk(x, z); }
        // a chunk forced this tick can't hold entities until the level has ticked: searches (breeding, mates) would find nothing
        for (int i = 0; i < 500 && !l.isPositionEntityTicking(new BlockPos(AT, 200, AT)); i++) {
            l.tick(() -> true);
            while (l.getChunkSource().pollTask()) {}
            try { Thread.sleep(10); } catch (InterruptedException e) { break; }
        }
        try {
            if (legacybridge.v1122.net.minecraftforge.fml.common.Loader.isModLoaded("customspawner")) {
                step("biomes", LegacySmokeMoCreatures::biomes);
                step("naturalSpawns", LegacySmokeMoCreatures::naturalSpawns);
            }
            step("wyvernLair", LegacySmokeMoCreatures::wyvernLair);
            step("paths", LegacySmokeMoCreatures::paths);
            step("pet", LegacySmokeMoCreatures::pet);
            step("eggHatch", LegacySmokeMoCreatures::eggHatch);
            step("breeding", LegacySmokeMoCreatures::breeding);
            step("elephantChest", LegacySmokeMoCreatures::elephantChest);
            step("leadOnFence", LegacySmokeMoCreatures::leadOnFence);
            step("kittyBedAndLitterBox", LegacySmokeMoCreatures::furniture);
            step("commands", LegacySmokeMoCreatures::commands);
            step("recipes", LegacySmokeMoCreatures::recipes);
            step("gear", LegacySmokeMoCreatures::gear);
            step("specialWeapons", LegacySmokeMoCreatures::specialWeapons);
        } finally {
            LegacyMenus.player(player).leave();
            for (int x = c - r; x <= c + r; x++) for (int z = c - r; z <= c + r; z++) l.setChunkForced(x, z, false);
        }
        RESULT.putIfAbsent("status", "ok");
    }

    private static Class<?> cls(String name) throws ClassNotFoundException { return Class.forName(name, true, cl); }
    private static Class<?> mob(String name) throws ClassNotFoundException { return cls("drzhark.mocreatures.entity." + name); }
    private static Object call(Object on, String name, Object... args) throws ReflectiveOperationException {
        for (var m : (on instanceof Class<?> k ? k : on.getClass()).getMethods()) if (m.getName().equals(name) && m.getParameterCount() == args.length && !m.isBridge()) return m.invoke(on instanceof Class<?> ? null : on, args);
        throw new NoSuchMethodException(on + "." + name);
    }
    private static Object field(Object on, String name) throws ReflectiveOperationException { return (on instanceof Class<?> k ? k : on.getClass()).getField(name).get(on instanceof Class<?> ? null : on); }
    private static Object environment(Object world) throws ReflectiveOperationException {
        return ((Map<?, ?>) field(cls("drzhark.customspawner.CustomSpawner"), "environmentMap")).get(((legacybridge.v1122.net.minecraft.world.World) world).field_73011_w.getClass());
    }
    private static EntityLiving make(Class<?> type, legacybridge.v1122.net.minecraft.world.World world, BlockPos at) throws ReflectiveOperationException {
        var e = (EntityLiving) type.getConstructor(legacybridge.v1122.net.minecraft.world.World.class).newInstance(world);
        e.func_70012_b(at.getX() + 0.5, at.getY(), at.getZ() + 0.5, 0F, 0F);
        return e;
    }
    private static BlockPos top(ServerLevel l, int x, int z) { return new BlockPos(x, l.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z), z); }

    /** The spawner's settings for the overworld name biomes for these mobs. */
    private static String biomes() throws Exception {
        var env = environment(LegacyWorlds.get(level));
        if (env == null) return "the spawner has no settings for the overworld";
        var known = (Map<?, ?>) field(env, "classToEntityMapping");
        var out = new TreeMap<String, Object>();
        String none = "";
        for (String name : new String[] {"passive.MoCEntityBunny", "passive.MoCEntityGoat", "passive.MoCEntityTurkey", "monster.MoCEntityWWolf", "monster.MoCEntityGreenOgre"}) {
            var type = mob(name);
            var data = known.get(type);
            int n = data == null || call(data, "getSpawnBiomes") == null ? 0 : ((java.util.List<?>) call(data, "getSpawnBiomes")).size();
            out.put(type.getSimpleName(), n);
            if (n == 0) none += type.getSimpleName() + " ";
        }
        RESULT.put("biomes", ((Map<?, ?>) field(env, "biomeMap")).size() + " known; each mob's " + out);
        return none.isEmpty() ? null : "no spawn biomes for " + none;
    }

    /** A fish and a bird, each in a glass box with a wall across it, find the gap at its far end (their mods' own path finders, asked by the bridge's). */
    private static String paths() throws Exception {
        var out = new TreeMap<String, Object>();
        for (String name : new String[] {"aquatic.MoCEntityCod", "passive.MoCEntityBird"}) {
            boolean fish = name.startsWith("aquatic");
            var box = new BlockPos(AT, 250, AT + (fish ? 0 : 16));
            for (int x = 0; x <= 14; x++) for (int y = 0; y <= 6; y++) for (int z = 0; z <= 9; z++) {
                boolean glass = x == 0 || y == 0 || z == 0 || x == 14 || y == 6 || z == 9 || x == 7 && z < 6;
                level.setBlock(box.offset(x, y, z), (glass ? Blocks.GLASS : fish ? Blocks.WATER : Blocks.AIR).defaultBlockState(), 2 | 16);
            }
            var mob = make(mob(name), LegacyWorlds.get(level), box.offset(3, 3, 2));
            mob.func_110163_bv(); // enablePersistence
            mob.field_70170_p.func_72838_d(mob);
            var modern = LegacyTeleport.modern(mob);
            var goal = new net.minecraft.world.phys.Vec3(box.getX() + 11.5, box.getY() + 3, box.getZ() + 2.5);
            int t = 0, points = 0;
            double near = 99;
            for (; t < 600 && near > 1.6; t++) {
                if (!fish) call(mob, "setIsFlying", true);
                var nav = mob.func_70661_as();
                if (nav.func_75500_f() || t % 40 == 0) nav.func_75492_a(goal.x, goal.y, goal.z, 1.5); // its own wandering may have taken over
                if (t == 5 && nav.func_75505_d() != null) points = nav.func_75505_d().func_75874_d();
                modern.tick();
                near = Math.min(near, modern.position().distanceTo(goal));
            }
            modern.discard();
            out.put(mob.getClass().getSimpleName(), "path of " + points + " points, " + String.format("%.1f", near) + " blocks off after " + t + " ticks");
            if (near > 1.6) { RESULT.put("paths", out); return mob.getClass().getSimpleName() + " never got round the wall"; }
        }
        RESULT.put("paths", out);
        return null;
    }

    /** The mod's own spawner, run around a player until something comes out. */
    private static String naturalSpawns() throws Exception {
        var at = top(level, AT + 8, AT + 8);
        player.snapTo(at.getX(), at.getY(), at.getZ(), 0F, 0F);
        LegacyMenus.player(player); // puts it in the legacy world's player list
        var world = LegacyWorlds.get(level);
        var kinds = new TreeMap<String, Integer>();
        var spawner = field(cls("drzhark.customspawner.CustomSpawner"), "INSTANCE");
        int rounds = 0;
        for (; rounds < 200 && kinds.isEmpty(); rounds++)
            for (var type : ((Map<?, ?>) field(environment(world), "entitySpawnTypes")).values()) {
                NeoForgeWorldAccess.LAST_SPAWNED = null;
                call(spawner, "doCustomSpawning", world, type, call(type, "getMobSpawnRange"));
                if (NeoForgeWorldAccess.LAST_SPAWNED != null) kinds.merge(BuiltInRegistries.ENTITY_TYPE.getKey(NeoForgeWorldAccess.LAST_SPAWNED.getType()).toString(), 1, Integer::sum); // the entity lookup lags a tick
            }
        RESULT.put("naturalSpawns", kinds + " after " + rounds + " rounds in " + world.func_180494_b(new legacybridge.v1122.net.minecraft.util.math.BlockPos(at.getX(), at.getY(), at.getZ())) + ", difficulty " + level.getDifficulty());
        return kinds.isEmpty() ? "the mod's spawner let nothing out" : null;
    }

    /** Its own dimension around 0,0, where the staff arrives: land, plants, the portal, and a wyvern may appear. */
    private static String wyvernLair() throws Exception {
        var lair = LegacyDimensions.level((Integer) field(cls("drzhark.mocreatures.MoCreatures"), "WyvernLairDimensionID"));
        if (lair == null) return "no level for it";
        LegacyWorldGen.populateNow(lair, new ChunkPos(0, 0));
        var counts = new TreeMap<String, Integer>();
        int portal = 0;
        for (int x = -16; x < 32; x++) for (int z = -16; z < 32; z++) for (int y = 1; y < 128; y++) {
            var state = lair.getBlockState(new BlockPos(x, y, z));
            if (state.isAir()) continue;
            counts.merge(BuiltInRegistries.BLOCK.getKey(state.getBlock()).toString(), 1, Integer::sum);
            if (x >= -3 && x < 3 && z >= -3 && z < 3 && BuiltInRegistries.BLOCK.getKey(state.getBlock()).getPath().contains("quartz")) portal++;
        }
        var column = new StringBuilder(); // the portal wants a surface at 0,0 between y 56 and 71
        for (int y = 127; y > 40; y--) if (lair.isEmptyBlock(new BlockPos(0, y + 1, 0)) != lair.isEmptyBlock(new BlockPos(0, y, 0))) column.append(y).append(' ').append(BuiltInRegistries.BLOCK.getKey(lair.getBlockState(new BlockPos(0, y, 0)).getBlock()).getPath()).append(", ");
        var world = LegacyWorlds.get(lair);
        var wyvern = mob("passive.MoCEntityWyvern");
        int may = 0;
        BlockPos spot = null;
        var dark = net.minecraft.world.level.Level.class.getDeclaredField("skyDarken"); // animals want the light: noon, until the lair's next tick
        dark.setAccessible(true);
        dark.setInt(lair, 0);
        for (int i = 0; i < 400; i++) {
            var at = top(lair, -16 + lair.getRandom().nextInt(48), -16 + lair.getRandom().nextInt(48));
            if (at.getY() > lair.getMinY() && make(wyvern, world, at).func_70601_bi()) { may++; spot = at; }
        }
        boolean came = false;
        if (spot != null) {
            var one = make(wyvern, world, spot);
            came = world.func_72838_d(one);
            if (LegacyTeleport.modern(one) != null) LegacyTeleport.modern(one).discard();
        }
        int logs = counts.entrySet().stream().filter(e -> e.getKey().contains("log")).mapToInt(Map.Entry::getValue).sum();
        RESULT.put("wyvernLair", "portal blocks " + portal + ", column at 0,0 [" + column + "], tree trunk blocks " + logs + ", a wyvern may spawn at " + may + " of 400 spots, one came " + came + "; blocks " + counts);
        return counts.size() < 3 ? "no land around 0,0" : portal < 40 ? "no portal at 0,0" : !came ? "no wyvern can spawn" : null;
    }

    /** A turkey fed melon seeds is tame; the amulet takes it and gives the same one back, and one amulet is all there ever is. */
    private static String pet() throws Exception {
        var at = new BlockPos(AT, 200, AT);
        for (int x = -4; x <= 4; x++) for (int z = -4; z <= 4; z++) level.setBlock(at.offset(x, -1, z), Blocks.SMOOTH_STONE.defaultBlockState(), 2);
        player.getInventory().clearContent();
        player.snapTo(at.getX() + 2.5, at.getY(), at.getZ() + 0.5, 90F, 0F);
        var world = LegacyWorlds.get(level);
        var turkey = make(mob("passive.MoCEntityTurkey"), world, at);
        if (!world.func_72838_d(turkey)) return "no turkey";
        var modern = LegacyTeleport.modern(turkey);
        int fed = 0;
        for (; fed < 10 && !(Boolean) call(turkey, "getIsTamed"); fed++) {
            player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(net.minecraft.world.item.Items.MELON_SEEDS));
            player.interactOn(modern, InteractionHand.MAIN_HAND, modern.position());
        }
        if (!(Boolean) call(turkey, "getIsTamed")) return "still wild after " + fed + " seeds";
        call(turkey, "setPetName", "Gobbler");
        String before = what(turkey);
        player.getInventory().clearContent();
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(BuiltInRegistries.ITEM.getValue(Identifier.fromNamespaceAndPath("mocreatures", "petamulet"))));
        player.interactOn(modern, InteractionHand.MAIN_HAND, modern.position());
        String caught = amulets();
        boolean gone = turkey.field_70128_L;
        if (gone) modern.discard(); // as its next tick would
        // the full one goes where the empty one was if that slot is free, else into another: hold it
        for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
            var stack = player.getInventory().getItem(i);
            if (!BuiltInRegistries.ITEM.getKey(stack.getItem()).getPath().equals("petamuletfull")) continue;
            player.getInventory().setItem(i, ItemStack.EMPTY);
            player.setItemInHand(InteractionHand.MAIN_HAND, stack);
            break;
        }
        NeoForgeWorldAccess.LAST_SPAWNED = null;
        player.gameMode.useItem(player, level, player.getMainHandItem(), InteractionHand.MAIN_HAND);
        var out = NeoForgeWorldAccess.LAST_SPAWNED;
        String after = out == null || out.legacy() == null ? "nothing" : what(out.legacy()), left = amulets();
        if (out != null) out.discard();
        player.getInventory().clearContent();
        RESULT.put("pet", "tame after " + fed + " seeds; " + before + "; caught: " + caught + ", gone " + gone + "; released: " + after + ", " + left);
        if (!gone || !caught.equals("{petamuletfull=1}")) return "the amulet did not take it, or not once: " + caught;
        return !after.equals(before) ? "another pet came out: " + after : left.equals("{petamulet=1}") ? null : "after the release: " + left;
    }

    /** A stone floor in the air, emptied of what an earlier check left, the player standing on it. */
    private static BlockPos arena() {
        var at = new BlockPos(AT, 200, AT);
        for (int x = -6; x <= 6; x++) for (int z = -6; z <= 6; z++) {
            level.setBlock(at.offset(x, -1, z), Blocks.SMOOTH_STONE.defaultBlockState(), 2);
            level.setBlock(at.offset(x, 0, z), Blocks.AIR.defaultBlockState(), 2);
        }
        level.getEntities((net.minecraft.world.entity.Entity) null, new net.minecraft.world.phys.AABB(at).inflate(16), e -> !(e instanceof net.minecraft.world.entity.player.Player)).forEach(net.minecraft.world.entity.Entity::discard);
        player.getInventory().clearContent();
        player.setShiftKeyDown(false);
        player.snapTo(at.getX() + 2.5, at.getY(), at.getZ() + 0.5, 90F, 0F);
        player.setOnGround(true);
        LegacyMenus.player(player).field_70122_E = true; // no tick copies onGround for a fake player
        return at;
    }

    private static Field hidden(Object on, String name) throws NoSuchFieldException {
        for (Class<?> k = on.getClass(); k != null; k = k.getSuperclass()) try { var f = k.getDeclaredField(name); f.setAccessible(true); return f; } catch (NoSuchFieldException e) {}
        throw new NoSuchFieldException(name);
    }

    private static ItemStack item(Object legacyItem, int meta) {
        return LegacyStacks.toModern(new legacybridge.v1122.net.minecraft.item.ItemStack((legacybridge.v1122.net.minecraft.item.Item) legacyItem, 1, meta));
    }
    private static ItemStack item(String path) { return new ItemStack(BuiltInRegistries.ITEM.getValue(Identifier.fromNamespaceAndPath("mocreatures", path))); }
    private static Object items(String name) throws ReflectiveOperationException { return field(cls("drzhark.mocreatures.init.MoCItems"), name); }

    /** The item used in the air; what it put into the world, or null. */
    private static LegacyBridgeEntity use(ItemStack stack) {
        player.setItemInHand(InteractionHand.MAIN_HAND, stack);
        NeoForgeWorldAccess.LAST_SPAWNED = null;
        player.gameMode.useItem(player, level, player.getMainHandItem(), InteractionHand.MAIN_HAND);
        return NeoForgeWorldAccess.LAST_SPAWNED;
    }

    private static String kind(LegacyBridgeEntity e) { return e == null ? "nothing" : e.legacy().getClass().getSimpleName(); }

    /** Eggs of the mod's egg item: used on the ground they lie there, and their own update hatches them (a fish's in water). */
    private static String eggHatch() throws Exception {
        var out = new TreeMap<Integer, String>();
        var wrong = new StringBuilder();
        var want = Map.of(1, "MoCEntityFishy", 21, "MoCEntitySnake", 31, "MoCEntityOstrich", 41, "MoCEntityPetScorpion");
        for (var e : want.entrySet()) {
            var at = arena();
            int type = e.getKey();
            if (type < 12) for (int x = -6; x <= 6; x++) for (int z = -6; z <= 6; z++) level.setBlock(at.offset(x, 0, z), (Math.abs(x) == 6 || Math.abs(z) == 6 ? Blocks.SMOOTH_STONE : Blocks.WATER).defaultBlockState(), 2);
            var laid = use(item(items("mocegg"), type));
            if (laid == null || !kind(laid).equals("MoCEntityEgg")) { wrong.append(type + ": used, got " + kind(laid) + "; "); continue; }
            var egg = (legacybridge.v1122.net.minecraft.entity.Entity) laid.legacy();
            int is = (Integer) call(egg, "getEggType");
            hidden(egg, "tCounter").setInt(egg, 29);
            NeoForgeWorldAccess.LAST_SPAWNED = null;
            int ticks = 0;
            for (; ticks < 2000 && !egg.field_70128_L; ticks++) {
                egg.func_70107_b(at.getX() + 0.5, at.getY() + (type < 12 ? 0.2 : 0), at.getZ() + 0.5); // hatching hops it up
                egg.func_70071_h_();
            }
            var young = NeoForgeWorldAccess.LAST_SPAWNED;
            out.put(type, kind(young) + " after " + ticks);
            if (is != type || !kind(young).equals(e.getValue())) wrong.append(type + ": egg type " + is + " gave " + kind(young) + "; ");
            laid.discard();
        }
        RESULT.put("eggHatch", out.toString());
        return wrong.isEmpty() ? null : wrong.toString();
    }

    /** Two tame grown horses that ate a pumpkin, one step from the end of the wait: a foal. */
    private static String breeding() throws Exception {
        var at = arena();
        var world = LegacyWorlds.get(level);
        var pair = new EntityLiving[2];
        for (int i = 0; i < 2; i++) {
            var h = pair[i] = make(mob("passive.MoCEntityHorse"), world, at.offset(i, 0, 0));
            call(h, "setType", 1);
            call(h, "setTamed", true);
            call(h, "setAdult", true);
            call(h, "setEdad", 100);
            hidden(h, "eatenpumpkin").setBoolean(h, true);
            if (!world.func_72838_d(h)) return "no horse";
        }
        hidden(pair[0], "gestationtime").setInt(pair[0], 50);
        NeoForgeWorldAccess.LAST_SPAWNED = null;
        int ticks = 0;
        for (; ticks < 3000 && NeoForgeWorldAccess.LAST_SPAWNED == null; ticks++) {
            for (int i = 0; i < 2; i++) pair[i].func_70107_b(at.getX() + 0.5 + i, at.getY(), at.getZ() + 0.5);
            pair[0].func_70636_d();
        }
        var foal = NeoForgeWorldAccess.LAST_SPAWNED;
        String got = foal == null ? "nothing" : kind(foal) + " type " + call(foal.legacy(), "getType") + " adult " + call(foal.legacy(), "getIsAdult") + " tame " + call(foal.legacy(), "getIsTamed");
        RESULT.put("breeding", got + " after " + ticks + " updates");
        for (var h : pair) LegacyTeleport.modern(h).discard();
        if (foal != null) foal.discard();
        return got.equals("MoCEntityHorse type 1 adult false tame true") ? null : "two horses gave " + got;
    }

    /** Written to NBT, through the modern form, read into a fresh one of the same class. */
    private static Object reloaded(Object entity) throws ReflectiveOperationException {
        var old = (legacybridge.v1122.net.minecraft.entity.Entity) entity;
        var saved = old.func_189511_e(new legacybridge.v1122.net.minecraft.nbt.NBTTagCompound());
        var other = (legacybridge.v1122.net.minecraft.entity.Entity) old.getClass().getConstructor(legacybridge.v1122.net.minecraft.world.World.class).newInstance(old.field_70170_p);
        other.func_70020_e((legacybridge.v1122.net.minecraft.nbt.NBTTagCompound) LegacyNbt.toLegacy(LegacyNbt.toModern(saved)));
        return other;
    }

    /** A tame grown elephant takes a harness and a chest; what is put in the chest comes through a save. */
    private static String elephantChest() throws Exception {
        var at = arena();
        var world = LegacyWorlds.get(level);
        var elephant = make(mob("passive.MoCEntityElephant"), world, at);
        call(elephant, "setType", 3); // the mammoth that carries four chests: two of the mod's, two of vanilla's
        call(elephant, "setTamed", true);
        call(elephant, "setAdult", true);
        call(elephant, "setEdad", 100);
        if (!world.func_72838_d(elephant)) return "no elephant";
        var modern = LegacyTeleport.modern(elephant);
        for (String give : new String[] {"elephantharness", "elephantchest", "elephantchest", "", ""}) {
            player.setItemInHand(InteractionHand.MAIN_HAND, give.isEmpty() ? new ItemStack(net.minecraft.world.item.Items.CHEST) : item(give));
            player.interactOn(modern, InteractionHand.MAIN_HAND, modern.position());
        }
        int harness = (Integer) call(elephant, "getArmorType"), storage = (Integer) call(elephant, "getStorage");
        if (harness != 1 || storage != 4) return "harness " + harness + ", chests " + storage;
        player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
        player.setShiftKeyDown(true); // sneak and click opens the chest
        player.interactOn(modern, InteractionHand.MAIN_HAND, modern.position());
        player.setShiftKeyDown(false);
        var chest = (legacybridge.v1122.net.minecraft.inventory.IInventory) field(elephant, "localelephantchest");
        if (chest == null) return "sneak-click made no chest";
        var window = LegacyMenus.player(player).field_71070_bA; // openContainer
        int slots = window.field_75151_b.size() - 36;
        if (slots != 54) return "the four chests' window has " + slots + " slots";
        ((legacybridge.v1122.net.minecraft.inventory.Slot) window.field_75151_b.get(53)).func_75215_d(LegacyStacks.toLegacy(new ItemStack(net.minecraft.world.item.Items.EMERALD, 7))); // putStack: the last chest's last place
        chest.func_70299_a(3, LegacyStacks.toLegacy(new ItemStack(net.minecraft.world.item.Items.DIAMOND, 5)));
        var other = reloaded(elephant);
        var back = (legacybridge.v1122.net.minecraft.inventory.IInventory) field(other, "localelephantchest");
        var last = (legacybridge.v1122.net.minecraft.inventory.IInventory) field(other, "localelephantchest4");
        String got = back == null || last == null ? "no chest" : LegacyStacks.toModern(back.func_70301_a(3)) + ", " + LegacyStacks.toModern(last.func_70301_a(8));
        RESULT.put("elephantChest", "harness " + harness + ", chests " + storage + ", " + chest.func_70302_i_() + " slots; slot 3 after a save " + got + ", chests " + call(other, "getStorage"));
        modern.discard();
        LegacyMenus.player(player).func_71053_j(); // closeScreen
        return got.equals("5 minecraft:diamond, 7 minecraft:emerald") && (Integer) call(other, "getStorage") == 4 ? null : "after a save: " + got;
    }

    /** A lead tied to a fence is still tied after the mob is saved and loaded. */
    private static String leadOnFence() throws Exception {
        var at = arena();
        var post = at.offset(0, 0, 2);
        level.setBlock(post, Blocks.OAK_FENCE.defaultBlockState(), 2);
        var goat = make(mob("passive.MoCEntityGoat"), LegacyWorlds.get(level), at);
        goat.field_70170_p.func_72838_d(goat);
        var modern = (LegacyBridgeEntity) LegacyTeleport.modern(goat);
        modern.setLeashedTo(net.minecraft.world.entity.decoration.LeashFenceKnotEntity.getOrCreateKnot(level, post), true);
        var out = net.minecraft.world.level.storage.TagValueOutput.createWithContext(net.minecraft.util.ProblemReporter.DISCARDING, level.registryAccess());
        if (!modern.save(out)) return "the goat did not save";
        modern.discard();
        var back = net.minecraft.world.entity.EntityType.loadEntityRecursive(out.buildResult(), level, new net.minecraft.world.entity.EntitySpawnRequest(net.minecraft.world.entity.EntitySpawnReason.LOAD, true), e -> e);
        if (back == null || !level.addFreshEntity(back)) return "the goat did not load";
        for (int t = 0; t < 5; t++) back.tick(); // the first ticks find the knot again
        var holder = ((LegacyBridgeEntity) back).getLeashHolder();
        RESULT.put("leadOnFence", "held by " + holder);
        back.discard();
        return holder instanceof net.minecraft.world.entity.decoration.LeashFenceKnotEntity k && k.blockPosition().equals(post) ? null : "after a save: held by " + holder;
    }

    /** The red kitty bed and the litter box stand where used and keep their colour and dirt through a save. */
    private static String furniture() throws Exception {
        arena();
        var bed = use(item(((Object[]) items("kittybed"))[14], 0));
        if (bed == null || !kind(bed).equals("MoCEntityKittyBed")) return "the kitty bed item made " + kind(bed);
        int colour = (Integer) call(bed.legacy(), "getSheetColor"), kept = (Integer) call(reloaded(bed.legacy()), "getSheetColor");
        bed.discard();
        arena();
        var box = use(item(items("litterbox"), 0));
        if (box == null || !kind(box).equals("MoCEntityLitterBox")) return "the litter box item made " + kind(box);
        call(box.legacy(), "setUsedLitter", true);
        boolean used = (Boolean) call(reloaded(box.legacy()), "getUsedLitter");
        box.discard();
        RESULT.put("furniture", "bed colour " + colour + ", after a save " + kept + "; used litter box after a save " + used);
        return colour != 14 || kept != 14 ? "bed colour " + colour + " -> " + kept : used ? null : "the litter box forgot it was used";
    }

    /** The mod's four commands as an operator player types them; /mocspawn puts a horse there. */
    private static String commands() throws Exception {
        arena();
        var server = level.getServer();
        var dispatcher = server.getCommands().getDispatcher();
        var who = new net.minecraft.server.players.NameAndId(player.getGameProfile());
        boolean was = server.getPlayerList().isOp(who);
        if (!was) server.getPlayerList().op(who); // the legacy player's permission is the op list
        var out = new LinkedHashMap<String, String>();
        var wrong = new StringBuilder();
        try {
            var source = player.createCommandSourceStack().withPermission(net.minecraft.server.permissions.LevelBasedPermissionSet.OWNER);
            for (String line : new String[] {"mocreatures", "mocreatures tamedcount " + player.getGameProfile().name(), "mocpets", "moctp 1", "mocspawn horse 1"}) {
                NeoForgeWorldAccess.LAST_SPAWNED = null;
                try { out.put(line, String.valueOf(dispatcher.execute(line, source))); }
                catch (com.mojang.brigadier.exceptions.CommandSyntaxException e) { out.put(line, e.getMessage()); }
                if (!out.get(line).equals("1")) wrong.append("/" + line + ": " + out.get(line) + "; ");
            }
            var made = NeoForgeWorldAccess.LAST_SPAWNED;
            out.put("spawned", made == null ? "nothing" : BuiltInRegistries.ENTITY_TYPE.getKey(made.getType()) + " type " + call(made.legacy(), "getType"));
            if (!out.get("spawned").equals("mocreatures:wildhorse type 1")) wrong.append("/mocspawn horse 1 made " + out.get("spawned"));
            if (made != null) made.discard();
        } finally { if (!was) server.getPlayerList().deop(who); }
        RESULT.put("commands", out.toString());
        return wrong.isEmpty() ? null : wrong.toString();
    }

    /** Every recipe file in the mod's jar is in the recipe registry under its name. */
    private static String recipes() {
        var registry = (legacybridge.facade.registry.LegacyRegistry<?>) legacybridge.v1122.net.minecraftforge.fml.common.registry.ForgeRegistries.RECIPES;
        String dir = "assets/mocreatures/recipes/";
        var files = LegacyContent.jarEntries().values().stream().flatMap(java.util.Set::stream).filter(n -> n.startsWith(dir) && n.endsWith(".json") && !n.substring(dir.length()).startsWith("_")).sorted().toList();
        var missing = files.stream().map(n -> n.substring(dir.length(), n.length() - 5)).filter(n -> !registry.containsKey(new legacybridge.v1122.net.minecraft.util.ResourceLocation("mocreatures", n))).toList();
        RESULT.put("recipes", files.size() + " files, " + (files.size() - missing.size()) + " registered" + (missing.isEmpty() ? "" : ", missing " + missing));
        return files.isEmpty() ? "no recipe files found" : missing.isEmpty() ? null : missing.size() + " recipes missing: " + missing;
    }

    private static double bonus(ItemStack stack, net.minecraft.world.entity.EquipmentSlot slot, net.minecraft.core.Holder<net.minecraft.world.entity.ai.attributes.Attribute> what) {
        double[] sum = {0};
        stack.forEachModifier(slot, (a, m) -> { if (a.equals(what)) sum[0] += m.amount(); });
        return sum[0];
    }

    /** Armour goes on and protects, weapons hit harder than a fist, food feeds, the record plays in a jukebox. */
    private static String gear() throws Exception {
        var at = arena();
        var wrong = new TreeMap<String, String>();
        var counts = new TreeMap<String, Integer>();
        var seen = new TreeMap<String, Object>();
        for (var f : cls("drzhark.mocreatures.init.MoCItems").getFields()) {
            String cls = f.getType().getSimpleName(), name = f.getName();
            var kind = cls.equals("MoCItemArmor") ? "armour" : cls.equals("MoCItemSword") || cls.equals("MoCItemWeapon") ? "weapons"
                    : cls.equals("MoCItemFood") ? "food" : cls.equals("MoCItemRecord") ? "records" : null;
            if (kind == null) continue;
            counts.merge(kind, 1, Integer::sum);
            var stack = item(f.get(null), 0);
            if (stack.isEmpty()) { wrong.put(name, "no modern item"); continue; }
            switch (kind) {
                case "armour" -> {
                    var slot = player.getEquipmentSlotForItem(stack);
                    double armour = bonus(stack, slot, net.minecraft.world.entity.ai.attributes.Attributes.ARMOR);
                    seen.put(name, slot.getName() + " " + armour);
                    if (!slot.isArmor() || armour <= 0) wrong.put(name, "slot " + slot.getName() + ", armour " + armour);
                }
                case "weapons" -> {
                    double hit = bonus(stack, net.minecraft.world.entity.EquipmentSlot.MAINHAND, net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_DAMAGE);
                    seen.put(name, hit);
                    if (hit <= 0) wrong.put(name, "attack damage +" + hit);
                }
                case "food" -> {
                    player.getFoodData().setFoodLevel(2);
                    player.setItemInHand(InteractionHand.MAIN_HAND, stack);
                    var left = stack.finishUsingItem(level, player);
                    int fed = player.getFoodData().getFoodLevel() - 2;
                    seen.put(name, fed);
                    if (fed <= 0) wrong.put(name, "eating gave no food");
                    if (name.equals("turtlesoup") && !left.is(net.minecraft.world.item.Items.BOWL)) wrong.put(name, "left " + left);
                }
                default -> {
                    var box = at.offset(-2, 0, 0);
                    level.setBlock(box, Blocks.JUKEBOX.defaultBlockState(), 3);
                    player.setItemInHand(InteractionHand.MAIN_HAND, stack);
                    player.gameMode.useItemOn(player, level, player.getMainHandItem(), InteractionHand.MAIN_HAND,
                            new net.minecraft.world.phys.BlockHitResult(net.minecraft.world.phys.Vec3.atCenterOf(box), net.minecraft.core.Direction.UP, box, false));
                    boolean in = level.getBlockEntity(box) instanceof net.minecraft.world.level.block.entity.JukeboxBlockEntity j && !j.getTheItem().isEmpty();
                    seen.put(name, "in the jukebox " + in);
                    if (!in) wrong.put(name, "the jukebox did not take it");
                    if (level.getBlockEntity(box) instanceof net.minecraft.world.level.block.entity.JukeboxBlockEntity j) j.popOutTheItem();
                    level.setBlock(box, Blocks.AIR.defaultBlockState(), 3);
                }
            }
        }
        player.getInventory().clearContent();
        RESULT.put("gear", counts + " " + seen + (wrong.isEmpty() ? "" : ", wrong " + wrong));
        return counts.size() < 4 ? "only found " + counts : wrong.isEmpty() ? null : wrong.toString();
    }

    /** Each special blade's effect lands on a pig hit by the player. */
    private static String specialWeapons() throws Exception {
        var at = arena();
        var out = new TreeMap<String, String>();
        var wrong = new StringBuilder();
        var want = Map.of("scorpsworddirt", "poison", "scorpswordfrost", "slowness", "scorpswordnether", "fire", "scorpswordcave", "nausea",
                "scorpstingdirt", "poison", "scorpstingfrost", "slowness", "scorpstingnether", "fire", "scorpstingcave", "nausea");
        var strength = net.minecraft.world.entity.LivingEntity.class.getDeclaredField("attackStrengthTicker");
        strength.setAccessible(true);
        for (var e : want.entrySet()) {
            var pig = net.minecraft.world.entity.EntityTypes.PIG.create(level, net.minecraft.world.entity.EntitySpawnReason.MOB_SUMMONED);
            pig.snapTo(at.getX() + 0.5, at.getY(), at.getZ() + 0.5, 0F, 0F);
            level.addFreshEntity(pig);
            player.setItemInHand(InteractionHand.MAIN_HAND, item(e.getKey()));
            strength.setInt(player, 100);
            player.attack(pig);
            var got = new java.util.TreeSet<String>();
            for (var effect : pig.getActiveEffects()) got.add(BuiltInRegistries.MOB_EFFECT.getKey(effect.getEffect().value()).getPath());
            if (pig.getRemainingFireTicks() > 0) got.add("fire");
            out.put(e.getKey(), got + " health " + pig.getHealth());
            if (!got.contains(e.getValue())) wrong.append(e.getKey() + " gave " + got + " not " + e.getValue() + "; ");
            pig.discard();
        }
        player.getInventory().clearContent();
        RESULT.put("specialWeapons", out.toString());
        return wrong.isEmpty() ? null : wrong.toString();
    }

    private static String what(Object pet) throws ReflectiveOperationException {
        return pet.getClass().getSimpleName() + " " + call(pet, "getPetName") + " type " + call(pet, "getType") + " age " + call(pet, "getEdad") + " adult " + call(pet, "getIsAdult") + " pet " + call(pet, "getOwnerPetId") + " tame " + call(pet, "getIsTamed");
    }

    private static String amulets() {
        var found = new TreeMap<String, Integer>();
        for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
            var stack = player.getInventory().getItem(i);
            String id = BuiltInRegistries.ITEM.getKey(stack.getItem()).getPath();
            if (id.contains("amulet")) found.merge(id, stack.getCount(), Integer::sum);
        }
        return found.toString();
    }
}
