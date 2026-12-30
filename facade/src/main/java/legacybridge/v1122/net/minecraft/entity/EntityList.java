// Started as a GENERATED STUB (tools/stubgen); lookups hand-implemented to 1.12.2 over vanilla's table
// (resources legacybridge/entities-1.12.2.tsv, generated from the client jar) and the mods' EntityRegistry registrations.
package legacybridge.v1122.net.minecraft.entity;

import legacybridge.v1122.net.minecraft.util.ResourceLocation;
import legacybridge.v1122.net.minecraftforge.fml.common.registry.EntityRegistry;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class EntityList {
    private static final Map<Class, ResourceLocation> VANILLA_KEYS = new HashMap<>();
    private static final Map<ResourceLocation, Class> VANILLA_CLASSES = new HashMap<>();
    private static final Map<ResourceLocation, String> VANILLA_OLD_NAMES = new HashMap<>();

    static {
        try (var r = new BufferedReader(new InputStreamReader(
                EntityList.class.getResourceAsStream("/legacybridge/entities-1.12.2.tsv"), StandardCharsets.UTF_8))) {
            for (String line; (line = r.readLine()) != null; ) {
                if (line.startsWith("#") || line.isBlank()) continue;
                String[] c = line.split("\t");
                ResourceLocation key = new ResourceLocation(c[1]);
                VANILLA_OLD_NAMES.put(key, c[3]);
                try {
                    Class cls = Class.forName("legacybridge.v1122." + c[2].replace('/', '.'), false, EntityList.class.getClassLoader());
                    VANILLA_KEYS.put(cls, key);
                    VANILLA_CLASSES.put(key, cls);
                } catch (ClassNotFoundException notInFacade) { /* no mod uses that entity class yet */ }
            }
        } catch (Exception e) {
            throw new IllegalStateException("Legacy Mods Compat: vanilla 1.12.2 entity table missing from the facade jar", e);
        }
    }

    public EntityList() {}

    /** getKey(Class): the entity's registry name, vanilla or mod; null if unknown (players, as 1.12.2). */
    public static ResourceLocation func_191306_a(Class cls) {
        ResourceLocation k = VANILLA_KEYS.get(cls);
        if (k != null) return k;
        for (EntityRegistry.Registration r : EntityRegistry.legacyBridgeRegistered()) if (r.type() == cls) return r.id();
        return null;
    }

    /** getKey(Entity) */
    public static ResourceLocation func_191301_a(Entity e) {
        ResourceLocation k = e == null ? null : func_191306_a(e.getClass());
        if (k != null || e == null) return k;
        String newer = legacybridge.facade.backend.Backend.Holder.get().creatureId(e); // one 1.12.2 never had
        return newer == null ? null : new ResourceLocation(newer);
    }

    public static String legacyBridgeOldName(ResourceLocation id) { return VANILLA_OLD_NAMES.get(id); }

    /** getEntityString: vanilla's old name ("VillagerGolem"), "modid.name" for a mod entity, null if unknown. */
    public static String func_75621_b(Entity e) {
        if (e == null) return null;
        ResourceLocation k = VANILLA_KEYS.get(e.getClass());
        if (k != null) return VANILLA_OLD_NAMES.get(k);
        for (EntityRegistry.Registration r : EntityRegistry.legacyBridgeRegistered())
            if (r.type() == e.getClass()) return r.id().func_110624_b() + "." + r.name();
        return null;
    }

    /** getClassFromName: the class registered under that name ("minecraft:pig", "pig", "tconstruct:blueslime"). */
    public static Class func_192839_a(String name) {
        ResourceLocation key = new ResourceLocation(name);
        Class c = VANILLA_CLASSES.get(key);
        if (c != null) return c;
        for (EntityRegistry.Registration r : EntityRegistry.legacyBridgeRegistered()) if (r.id().equals(key)) return r.type();
        return null;
    }

    /** createEntityFromNBT: made by its "id" and filled from the tag; null for an unknown id or data its own code fails on */
    public static Entity func_75615_a(legacybridge.v1122.net.minecraft.nbt.NBTTagCompound nbt, legacybridge.v1122.net.minecraft.world.World world) {
        String id = nbt.func_74779_i("id");
        Entity e = func_188429_b(new ResourceLocation(id), world);
        if (e == null) { legacybridge.v1122.net.minecraftforge.fml.common.FMLLog.log.warn("Skipping Entity with id {}", id); return null; }
        try { e.func_70020_e(nbt); return e; }
        catch (Exception x) { legacybridge.v1122.net.minecraftforge.fml.common.FMLLog.log.error("An Entity {}({}) has thrown an exception during loading, its state cannot be restored. Report this to the mod author", id, e.getClass().getName(), x); return null; }
    }
    // ---- added by tools/stubgen --merge
    /** createEntityByIDFromName: a new entity of the class registered under that id (Chickens' spawn egg), null if unknown. */
    public static legacybridge.v1122.net.minecraft.entity.Entity func_188429_b(legacybridge.v1122.net.minecraft.util.ResourceLocation id, legacybridge.v1122.net.minecraft.world.World world) {
        Class c = func_192839_a(id.toString());
        if (c == null) return legacybridge.facade.backend.Backend.Holder.get().newerCreature(id.toString(), world);
        try { return (Entity) c.getConstructor(legacybridge.v1122.net.minecraft.world.World.class).newInstance(world); }
        catch (ReflectiveOperationException e) { return legacyBridgeStandIn(id.toString(), world); }
    }
    // ---- added by tools/stubgen --merge
    /** A bare vanilla entity of that 1.12.2 id, for a mod to look at only: no AI, not in the world's lists. Null if there is no such class here. */
    public static Entity legacyBridgeStandIn(String id, legacybridge.v1122.net.minecraft.world.World world) {
        Class c = VANILLA_CLASSES.get(new ResourceLocation(id));
        if (c == null) return null;
        try {
            var k = c.getDeclaredConstructor(); // most of these classes have no world constructor
            k.setAccessible(true);
            Entity e = (Entity) k.newInstance();
            e.field_70170_p = world;
            e.func_70088_a(); // its data's defaults: a mob that bumps into a spider asks whether it climbs
            return e;
        } catch (ReflectiveOperationException e) { return null; }
    }
    /** getEntityNameList: every vanilla and mod entity id. */
    public static java.util.Set func_180124_b() {
        java.util.Set<ResourceLocation> out = new java.util.LinkedHashSet<>(VANILLA_CLASSES.keySet());
        for (EntityRegistry.Registration r : EntityRegistry.legacyBridgeRegistered()) out.add(r.id());
        return out;
    }
    // ---- added by tools/stubgen --merge
    /** newEntity */
    public static legacybridge.v1122.net.minecraft.entity.Entity func_191304_a(java.lang.Class p0, legacybridge.v1122.net.minecraft.world.World p1) {
        if (p0 == null) return null;
        try { return (Entity) p0.getConstructor(legacybridge.v1122.net.minecraft.world.World.class).newInstance(p1); }
        catch (ReflectiveOperationException e) { return null; }
    }
    public static class EntityEggInfo {
        public legacybridge.v1122.net.minecraft.util.ResourceLocation field_75613_a; // spawnedID, then the two colours
        public int field_75611_b;
        public int field_75612_c;
        public EntityEggInfo(legacybridge.v1122.net.minecraft.util.ResourceLocation p0, int p1, int p2) {
            field_75613_a = p0; field_75611_b = p1; field_75612_c = p2;
        }
        protected EntityEggInfo() {}
    }
    /** ENTITY_EGGS: entity id to its spawn egg's colours, vanilla's and the mods' (EntityRegistry adds those) */
    public static java.util.Map field_75627_a = new java.util.LinkedHashMap();
    static {
        try (var r = new BufferedReader(new InputStreamReader(EntityList.class.getResourceAsStream("/legacybridge/eggs-1.12.2.tsv"), StandardCharsets.UTF_8))) {
            for (String line; (line = r.readLine()) != null; ) {
                if (line.startsWith("#")) continue;
                String[] c = line.split("\t");
                var id = new ResourceLocation(c[0]);
                field_75627_a.put(id, new EntityEggInfo(id, Integer.parseInt(c[1]), Integer.parseInt(c[2])));
            }
        } catch (java.io.IOException e) { throw new java.io.UncheckedIOException(e); }
    }
    // ---- added by tools/stubgen --merge
    /** getTranslationName: the old name, as in entity.<name>.name */
    public static java.lang.String func_191302_a(legacybridge.v1122.net.minecraft.util.ResourceLocation p0) { if (VANILLA_CLASSES.containsKey(p0)) return VANILLA_OLD_NAMES.get(p0); for (EntityRegistry.Registration r : EntityRegistry.legacyBridgeRegistered()) if (r.id().equals(p0)) return p0.func_110624_b() + "." + r.name(); return null; }
    public static java.lang.Class getClass(legacybridge.v1122.net.minecraft.util.ResourceLocation p0) { return func_192839_a(p0.toString()); }
}
