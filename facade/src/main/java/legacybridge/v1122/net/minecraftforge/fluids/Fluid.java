// Started as a GENERATED STUB (tools/stubgen); hand-implemented to Forge 1.12.2 semantics (pure data).
package legacybridge.v1122.net.minecraftforge.fluids;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class Fluid {
    protected final String fluidName;
    protected String unlocalizedName;
    protected final legacybridge.v1122.net.minecraft.util.ResourceLocation still, flowing;
    public static final int BUCKET_VOLUME = 1000;
    protected int luminosity = 0, density = 1000, temperature = 300, viscosity = 1000, color = 0xFFFFFFFF;
    protected boolean isGaseous;
    protected legacybridge.v1122.net.minecraft.block.Block block;

    public Fluid(String fluidName, legacybridge.v1122.net.minecraft.util.ResourceLocation still, legacybridge.v1122.net.minecraft.util.ResourceLocation flowing) {
        this.fluidName = fluidName.toLowerCase(java.util.Locale.ENGLISH);
        this.unlocalizedName = fluidName;
        this.still = still;
        this.flowing = flowing;
    }
    public Fluid setUnlocalizedName(String s) { unlocalizedName = s; return this; }
    /** As Forge: the first block wins; a different second block is ignored with a warning. */
    public Fluid setBlock(legacybridge.v1122.net.minecraft.block.Block b) {
        if (block == null || block == b) block = b;
        else org.apache.logging.log4j.LogManager.getLogger("LegacyBridge").warn("A mod has attempted to assign Block {} to the Fluid '{}' but this Fluid has already been linked to the Block {}.", b, fluidName, block);
        return this;
    }
    public Fluid setLuminosity(int v) { luminosity = v; return this; }
    public Fluid setDensity(int v) { density = v; return this; }
    public Fluid setTemperature(int v) { temperature = v; return this; }
    public Fluid setViscosity(int v) { viscosity = v; return this; }
    public Fluid setGaseous(boolean v) { isGaseous = v; return this; }
    public Fluid setColor(int v) { color = v; return this; }
    public final String getName() { return fluidName; }
    public final legacybridge.v1122.net.minecraft.block.Block getBlock() { return block; }
    public final boolean canBePlacedInWorld() { return block != null; }
    public String getLocalizedName(FluidStack stack) {
        String s = getUnlocalizedName();
        return s == null ? "" : legacybridge.v1122.net.minecraft.util.text.translation.I18n.func_74838_a(s);
    }
    public String getUnlocalizedName() { return "fluid." + unlocalizedName; }
    public final int getLuminosity() { return luminosity; }
    public final int getDensity() { return density; }
    public final int getTemperature() { return temperature; }
    public final int getViscosity() { return viscosity; }
    public final boolean isGaseous() { return isGaseous; }
    public int getColor() { return color; }
    public int getColor(FluidStack stack) { return getColor(); }
    public legacybridge.v1122.net.minecraft.util.ResourceLocation getStill() { return still; }
    public legacybridge.v1122.net.minecraft.util.ResourceLocation getStill(FluidStack stack) { return getStill(); }
    public legacybridge.v1122.net.minecraft.util.ResourceLocation getFlowing() { return flowing; }
    // ---- added by tools/stubgen --merge
    public int getLuminosity(legacybridge.v1122.net.minecraftforge.fluids.FluidStack p0) { return getLuminosity(); }
    public boolean isGaseous(legacybridge.v1122.net.minecraftforge.fluids.FluidStack p0) { return isGaseous(); }
    public legacybridge.v1122.net.minecraft.util.SoundEvent getFillSound(legacybridge.v1122.net.minecraftforge.fluids.FluidStack p0) { return fillSound != null ? fillSound : legacybridge.v1122.net.minecraft.init.SoundEvents.field_187630_M; }
    public legacybridge.v1122.net.minecraft.util.SoundEvent getEmptySound(legacybridge.v1122.net.minecraftforge.fluids.FluidStack p0) { return emptySound != null ? emptySound : legacybridge.v1122.net.minecraft.init.SoundEvents.field_187624_K; }
    public int getDensity(legacybridge.v1122.net.minecraft.world.World p0, legacybridge.v1122.net.minecraft.util.math.BlockPos p1) { return getDensity(); }
    // ---- added by tools/stubgen --merge
    protected legacybridge.v1122.net.minecraft.item.EnumRarity rarity = legacybridge.v1122.net.minecraft.item.EnumRarity.COMMON;
    public Fluid setRarity(legacybridge.v1122.net.minecraft.item.EnumRarity p0) { rarity = p0; return this; }
    public legacybridge.v1122.net.minecraft.item.EnumRarity getRarity() { return rarity; }
    public legacybridge.v1122.net.minecraft.item.EnumRarity getRarity(legacybridge.v1122.net.minecraftforge.fluids.FluidStack p0) { return getRarity(); }
    public int getTemperature(legacybridge.v1122.net.minecraftforge.fluids.FluidStack p0) { return getTemperature(); }
    public legacybridge.v1122.net.minecraft.util.ResourceLocation getFlowing(legacybridge.v1122.net.minecraftforge.fluids.FluidStack p0) { return getFlowing(); }
    // ---- added by tools/stubgen --merge
    public legacybridge.v1122.net.minecraft.util.SoundEvent getFillSound(legacybridge.v1122.net.minecraft.world.World p0, legacybridge.v1122.net.minecraft.util.math.BlockPos p1) { return getFillSound((legacybridge.v1122.net.minecraftforge.fluids.FluidStack) null); }
    // ---- added by tools/stubgen --merge
    public legacybridge.v1122.net.minecraftforge.fluids.Fluid setFillSound(legacybridge.v1122.net.minecraft.util.SoundEvent p0) { fillSound = p0; return this; }
    private legacybridge.v1122.net.minecraft.util.SoundEvent fillSound, emptySound; // null: a water bucket's
    public legacybridge.v1122.net.minecraftforge.fluids.Fluid setEmptySound(legacybridge.v1122.net.minecraft.util.SoundEvent p0) { emptySound = p0; return this; }
    // ---- added by tools/stubgen --merge
    public int getColor(legacybridge.v1122.net.minecraft.world.World p0, legacybridge.v1122.net.minecraft.util.math.BlockPos p1) {
        legacybridge.facade.Stub.hit("Fluid.getColor(Lnet/minecraft/world/World;Lnet/minecraft/util/math/BlockPos;)I");
        return 0;
    }
}
