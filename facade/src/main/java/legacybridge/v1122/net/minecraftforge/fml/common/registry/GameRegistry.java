// Started as a GENERATED STUB by tools/stubgen from the 1.12.2 API surface used by the target mods.
package legacybridge.v1122.net.minecraftforge.fml.common.registry;

import java.util.List;
import java.util.Map;
import java.util.Random;
import legacybridge.v1122.net.minecraft.item.Item;
import legacybridge.v1122.net.minecraft.item.ItemStack;
import legacybridge.v1122.net.minecraft.tileentity.TileEntity;
import legacybridge.v1122.net.minecraft.util.ResourceLocation;
import legacybridge.v1122.net.minecraftforge.event.terraingen.PopulateChunkEvent;
import legacybridge.v1122.net.minecraftforge.registries.IForgeRegistry;
import org.apache.logging.log4j.LogManager;

public class GameRegistry {
    private static final List<Map.Entry<legacybridge.v1122.net.minecraftforge.fml.common.IWorldGenerator, Integer>> WORLD_GENERATORS = new java.util.concurrent.CopyOnWriteArrayList<>();

    /** true on a thread inside legacyBridgeGenerate: World.getHeight then answers 1.12.2's 256 */
    public static final ThreadLocal<Boolean> GENERATING = ThreadLocal.withInitial(() -> false);

    /** registerWorldGenerator: run, lightest weight first, for every newly generated chunk (D18). */
    public static void registerWorldGenerator(legacybridge.v1122.net.minecraftforge.fml.common.IWorldGenerator gen, int weight) {
        WORLD_GENERATORS.add(Map.entry(gen, weight));
        WORLD_GENERATORS.sort(Map.Entry.comparingByValue());
    }

    /** As 1.12.2 GameRegistry.generateWorld: one Random per chunk, seeded from the world seed and chunk coordinates. Failures are logged. */
    public static void legacyBridgeGenerate(int cx, int cz, legacybridge.v1122.net.minecraft.world.World world, long worldSeed, legacybridge.v1122.net.minecraft.world.chunk.IChunkProvider provider) {
        GENERATING.set(true);
        try { generateChunk(cx, cz, world, worldSeed, provider); } finally { GENERATING.set(false); }
    }
    private static void generateChunk(int cx, int cz, legacybridge.v1122.net.minecraft.world.World world, long worldSeed, legacybridge.v1122.net.minecraft.world.chunk.IChunkProvider provider) {
        Random rand = new Random(worldSeed);
        long xSeed = rand.nextLong() >> 2 + 1L, zSeed = rand.nextLong() >> 2 + 1L;
        long chunkSeed = (xSeed * cx + zSeed * cz) ^ worldSeed;
        // Forge's order: PopulateChunkEvent.Pre (BuildCraft's oil generator listens), the world generators, then Post; both on the main EVENT_BUS (ForgeEventFactory.onChunkPopulate), not TERRAIN_GEN_BUS
        var pre = new PopulateChunkEvent.Pre();
        PopulateChunkEvent.legacyBridgeFill(pre, world, new Random(chunkSeed), cx, cz);
        try { legacybridge.v1122.net.minecraftforge.common.MinecraftForge.EVENT_BUS.post(pre); }
        catch (RuntimeException | LinkageError ex) { LogManager.getLogger("LegacyBridge").error("legacy PopulateChunkEvent.Pre failed in chunk {},{}", cx, cz, ex); }
        var corner = new legacybridge.v1122.net.minecraft.util.math.BlockPos(cx * 16, 0, cz * 16);
        var biome = world.func_180494_b(world.func_175645_m(corner.func_177982_a(16, 0, 16)));
        var own = world instanceof legacybridge.facade.world.BridgedWorld bw ? bw.legacyBridgeChunkGenerator() : null;
        if (own != null) { // a mod dimension: its generator populates (and decorates its biomes itself), as 1.12.2's Chunk.populate (D22)
            var lock = ((legacybridge.facade.world.BridgedWorld) world).legacyBridgeGeneratorLock;
            lock.lock();
            try { own.func_185931_b(cx, cz); }
            catch (RuntimeException | LinkageError ex) { LogManager.getLogger("LegacyBridge").error("legacy chunk generator failed to populate chunk {},{}", cx, cz, ex); }
            finally { lock.unlock(); }
        } else if (!(biome instanceof legacybridge.v1122.net.minecraft.world.biome.BridgedBiome)) { // a mod's own biome plants its trees and flowers; modern ones did so already
            rand.setSeed(chunkSeed);
            try { biome.func_180624_a(world, rand, corner); }
            catch (RuntimeException | LinkageError ex) { LogManager.getLogger("LegacyBridge").error("legacy biome {} failed to decorate chunk {},{}", biome.getRegistryName(), cx, cz, ex); }
        }
        // mods add their own animals to new chunks on this event; the overworld's generator asked it, a mod's asks for itself
        if (own == null && world.field_73011_w.getDimension() == 0) legacybridge.v1122.net.minecraftforge.event.terraingen.TerrainGen.populate(null, world, new Random(chunkSeed), cx, cz, false,
                PopulateChunkEvent.Populate.EventType.ANIMALS);
        for (var e : WORLD_GENERATORS) {
            rand.setSeed(chunkSeed);
            try {
                e.getKey().generate(rand, cx, cz, world, null, provider);
            } catch (RuntimeException | LinkageError ex) {
                LogManager.getLogger("LegacyBridge").error("legacy world generator {} failed in chunk {},{}", e.getKey(), cx, cz, ex);
            }
        }
        var post = new PopulateChunkEvent.Post();
        PopulateChunkEvent.legacyBridgeFill(post, world, new Random(chunkSeed), cx, cz);
        try { legacybridge.v1122.net.minecraftforge.common.MinecraftForge.EVENT_BUS.post(post); }
        catch (RuntimeException | LinkageError ex) { LogManager.getLogger("LegacyBridge").error("legacy PopulateChunkEvent.Post failed in chunk {},{}", cx, cz, ex); }
    }

    /** As 1.12.2 TileEntity.register: the key becomes a ResourceLocation (bare keys land in "minecraft"). */
    public static void registerTileEntity(Class p0, String p1) {
        var id = new ResourceLocation(p1);
        var all = TileEntity.field_190562_f;
        synchronized (GameRegistry.class) { // mods load side by side
            var was = all.func_177774_c(p0);
            if (!all.func_148741_d(id)) all.func_82595_a(id, p0);
            if (was != null) all.field_148758_b.put(p0, was); // a class keeps its first name
        }
    }
    /** 1.12.2 (14.23.x) overload taking the id as a ResourceLocation. */
    public static void registerTileEntity(Class p0, ResourceLocation p1) { registerTileEntity(p0, p1.toString()); }
    /** Legacy Mods Compat: the saved "id" of a tile entity class, or null if unregistered. */
    public static String legacyBridgeTileEntityId(Class<?> c) { Object id = TileEntity.field_190562_f.func_177774_c(c); return id == null ? null : id.toString(); }
    /** Legacy Mods Compat: the tile entity class saved under an "id", or null. */
    public static Class<?> legacyBridgeTileEntityClass(String id) { return (Class<?>) TileEntity.field_190562_f.func_82594_a(new ResourceLocation(id)); }
    private static final List<legacybridge.v1122.net.minecraftforge.fml.common.IFuelHandler> FUEL_HANDLERS = new java.util.concurrent.CopyOnWriteArrayList<>();
    public static void registerFuelHandler(legacybridge.v1122.net.minecraftforge.fml.common.IFuelHandler p0) { FUEL_HANDLERS.add(p0); }
    /** getFuelValue: the largest burn time any registered fuel handler gives, as 1.12.2. */
    public static int getFuelValue(ItemStack stack) {
        int v = 0;
        for (var h : FUEL_HANDLERS) v = Math.max(v, h.getBurnTime(stack));
        return v;
    }
    protected GameRegistry() {}
    /**
     * findRegistry: the registry of an element class, as Forge 1.12.2 (BuildCraft's crafting lookup asks for IRecipe's). The recipe one
     * also lists vanilla's recipes, as 1.12.2's did. Null for a class with no registry.
     */
    public static IForgeRegistry findRegistry(Class p0) {
        if (legacybridge.v1122.net.minecraft.item.crafting.IRecipe.class.isAssignableFrom(p0)) return WithVanillaRecipes.INSTANCE;
        for (var r : ForgeRegistries.inEventOrder()) if (r.getRegistrySuperType().isAssignableFrom(p0)) return r;
        if (ForgeRegistries.VILLAGER_PROFESSIONS.getRegistrySuperType().isAssignableFrom(p0)) return ForgeRegistries.VILLAGER_PROFESSIONS;
        return null;
    }
    private static final class WithVanillaRecipes implements IForgeRegistry<legacybridge.v1122.net.minecraft.item.crafting.IRecipe> {
        static final WithVanillaRecipes INSTANCE = new WithVanillaRecipes();
        private final IForgeRegistry base = ForgeRegistries.RECIPES;
        @Override public List getValues() {
            var all = new java.util.ArrayList<Object>(base.getValues());
            all.add(legacybridge.facade.LegacyVanillaRecipe.INSTANCE);
            return all;
        }
        @Override public java.util.Collection getValuesCollection() { return getValues(); }
        @Override public java.util.Iterator iterator() { return getValues().iterator(); }
        @Override public java.util.Set getKeys() { return base.getKeys(); }
        @Override public boolean containsKey(ResourceLocation k) { return base.containsKey(k); }
        @Override public legacybridge.v1122.net.minecraftforge.registries.IForgeRegistryEntry getValue(ResourceLocation k) { return base.getValue(k); }
    }
    @java.lang.annotation.Retention(java.lang.annotation.RetentionPolicy.RUNTIME)
    @java.lang.annotation.Target({java.lang.annotation.ElementType.TYPE, java.lang.annotation.ElementType.FIELD})
    public @interface ObjectHolder {
        String value();
    }
    public static void addSmelting(legacybridge.v1122.net.minecraft.block.Block b, ItemStack out, float xp) { addSmelting(new ItemStack(Item.func_150898_a(b), 1, 32767), out, xp); }
    public static void addSmelting(ItemStack input, ItemStack output, float xp) { legacybridge.v1122.net.minecraft.item.crafting.FurnaceRecipes.func_77602_a().func_151394_a(input, output, xp); }
    /** by registry name; EMPTY when there is no such item */
    public static ItemStack makeItemStack(String p0, int p1, int p2, String p3) {
        var item = (Item) ForgeRegistries.ITEMS.getValue(new ResourceLocation(p0));
        if (item == null) return ItemStack.field_190927_a;
        var stack = new ItemStack(item, p2, p1);
        if (p3 != null && !p3.isEmpty()) try { stack.func_77982_d(legacybridge.v1122.net.minecraft.nbt.JsonToNBT.func_180713_a(p3)); }
        catch (legacybridge.v1122.net.minecraft.nbt.NBTException e) { throw new RuntimeException("Encountered an exception parsing ItemStack NBT string " + p3, e); }
        return stack;
    }
    /** As 1.12.2: an ore-aware shaped recipe registered under name. */
    public static void addShapedRecipe(ResourceLocation name, ResourceLocation group, ItemStack out, Object[] in) {
        ForgeRegistries.RECIPES.register((legacybridge.v1122.net.minecraftforge.registries.IForgeRegistryEntry) new legacybridge.v1122.net.minecraftforge.oredict.ShapedOreRecipe(group, out, in).setRegistryName(name));
    }
    public static void addSmelting(Item in, ItemStack out, float xp) { legacybridge.v1122.net.minecraft.item.crafting.FurnaceRecipes.func_77602_a().func_151396_a(in, out, xp); }
}
