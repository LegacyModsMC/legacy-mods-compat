// Started as a GENERATED STUB (tools/stubgen); hand-implemented to Forge 1.12.2 semantics (pure data).
package legacybridge.v1122.net.minecraftforge.fluids;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public abstract class FluidRegistry {
    private static final java.util.Map<String, Fluid> fluids = new java.util.LinkedHashMap<>();
    private static final java.util.Set<Fluid> bucketFluids = new java.util.LinkedHashSet<>();

    public static final Fluid WATER = new Fluid("water", new legacybridge.v1122.net.minecraft.util.ResourceLocation("blocks/water_still"), new legacybridge.v1122.net.minecraft.util.ResourceLocation("blocks/water_flow")) {
        @Override public String getLocalizedName(FluidStack stack) { return legacybridge.v1122.net.minecraft.util.text.translation.I18n.func_74838_a("tile.water.name"); }
        @Override public int getColor() { return 0xFF3F76E4; } // the water texture is grey, tinted per biome; this is vanilla's default water colour
    }.setBlock(legacybridge.v1122.net.minecraft.init.Blocks.field_150355_j).setUnlocalizedName(legacybridge.v1122.net.minecraft.init.Blocks.field_150355_j.func_149739_a());
    public static final Fluid LAVA = new Fluid("lava", new legacybridge.v1122.net.minecraft.util.ResourceLocation("blocks/lava_still"), new legacybridge.v1122.net.minecraft.util.ResourceLocation("blocks/lava_flow")) {
        @Override public String getLocalizedName(FluidStack stack) { return legacybridge.v1122.net.minecraft.util.text.translation.I18n.func_74838_a("tile.lava.name"); }
    }.setBlock(legacybridge.v1122.net.minecraft.init.Blocks.field_150353_l).setLuminosity(15).setDensity(3000).setViscosity(6000).setTemperature(1300).setUnlocalizedName(legacybridge.v1122.net.minecraft.init.Blocks.field_150353_l.func_149739_a());

    static { registerFluid(WATER); registerFluid(LAVA); }

    // shortcut: no numeric fluid ids and no FluidRegisterEvent; add them when a mod needs them.
    /** False if a fluid with that name is already registered (the first one stays), as Forge. */
    public static synchronized boolean registerFluid(Fluid fluid) {
        if (fluids.containsKey(fluid.getName())) return false;
        fluids.put(fluid.getName(), fluid);
        return true;
    }
    public static synchronized boolean isFluidRegistered(Fluid fluid) { return fluid != null && fluids.get(fluid.getName()) == fluid; }
    public static synchronized boolean isFluidRegistered(String name) { return fluids.containsKey(name); }
    public static synchronized Fluid getFluid(String name) { return fluids.get(name); }
    public static synchronized String getFluidName(Fluid fluid) {
        for (java.util.Map.Entry<String, Fluid> e : fluids.entrySet()) if (e.getValue() == fluid) return e.getKey();
        return null;
    }
    public static String getFluidName(FluidStack stack) { return getFluidName(stack.getFluid()); }
    public static synchronized java.util.Map getRegisteredFluids() { return java.util.Map.copyOf(fluids); }
    public static synchronized boolean addBucketForFluid(Fluid fluid) {
        if (fluid == null) return false;
        if (!isFluidRegistered(fluid)) registerFluid(fluid);
        return bucketFluids.add(fluid);
    }
    public static synchronized java.util.Set<Fluid> getBucketFluids() { return java.util.Set.copyOf(bucketFluids); }
    private static boolean universalBucketEnabled;
    /** Forge: only effective before preInit (call it from the mod's static init); later calls are logged and ignored. */
    public static void enableUniversalBucket() {
        if (legacybridge.v1122.net.minecraftforge.fml.common.Loader.instance().hasReachedState(legacybridge.v1122.net.minecraftforge.fml.common.LoaderState.PREINITIALIZATION))
            org.apache.logging.log4j.LogManager.getLogger("LegacyBridge").error("Trying to activate the universal filled bucket too late. Call it statically in your Mods class.");
        else universalBucketEnabled = true;
    }
    // shortcut: the universal bucket item itself (forge:bucketfilled) isn't provided yet; add with bucket items in game.
    public static boolean isUniversalBucketEnabled() { return universalBucketEnabled; }
    protected FluidRegistry() {}
    // ---- added by tools/stubgen --merge
    /** lookupFluidForBlock, as Forge 1.12.2: the registered fluid whose block it is (flowing water/lava count as water/lava) */
    public static synchronized Fluid lookupFluidForBlock(legacybridge.v1122.net.minecraft.block.Block block) {
        if (block == null) return null;
        if (block == legacybridge.v1122.net.minecraft.init.Blocks.field_150358_i) block = legacybridge.v1122.net.minecraft.init.Blocks.field_150355_j;
        if (block == legacybridge.v1122.net.minecraft.init.Blocks.field_150356_k) block = legacybridge.v1122.net.minecraft.init.Blocks.field_150353_l;
        for (Fluid f : fluids.values()) if (f.getBlock() == block) return f;
        return null;
    }
    public static java.lang.String getDefaultFluidName(legacybridge.v1122.net.minecraftforge.fluids.Fluid p0) {
        legacybridge.facade.Stub.hit("FluidRegistry.getDefaultFluidName(Lnet/minecraftforge/fluids/Fluid;)Ljava/lang/String;");
        return null;
    }
    /** the fluid registered under its name */
    public static boolean isFluidDefault(legacybridge.v1122.net.minecraftforge.fluids.Fluid p0) { return p0 != null && getFluid(p0.getName()) == p0; }
    // ---- added by tools/stubgen --merge
    public static legacybridge.v1122.net.minecraftforge.fluids.FluidStack getFluidStack(java.lang.String p0, int p1) {
        Fluid f = getFluid(p0);
        return f == null ? null : new FluidStack(f, p1);
    }
    /** Fluid -> id, numbered in registration order from 1 as Forge did (water 1, lava 2); ids are per run, never saved */
    public static synchronized java.util.Map getRegisteredFluidIDs() {
        var out = new java.util.LinkedHashMap<Fluid, Integer>();
        int id = 0;
        for (Fluid f : fluids.values()) out.put(f, ++id);
        return java.util.Collections.unmodifiableMap(out);
    }
    public static synchronized int getMaxID() { return fluids.size(); }
}
