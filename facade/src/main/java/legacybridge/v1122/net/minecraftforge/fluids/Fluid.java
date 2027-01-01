// Started as a GENERATED STUB (tools/stubgen); hand-implemented to Forge 1.12.2 semantics (pure data).
package legacybridge.v1122.net.minecraftforge.fluids;

import legacybridge.v1122.net.minecraft.block.Block;
import legacybridge.v1122.net.minecraft.item.EnumRarity;
import legacybridge.v1122.net.minecraft.util.ResourceLocation;
import legacybridge.v1122.net.minecraft.util.SoundEvent;

public class Fluid {
    protected final String fluidName;
    protected String unlocalizedName;
    protected final ResourceLocation still, flowing;
    public static final int BUCKET_VOLUME = 1000;
    protected int luminosity = 0, density = 1000, temperature = 300, viscosity = 1000, color = 0xFFFFFFFF;
    protected boolean isGaseous;
    protected Block block;

    public Fluid(String fluidName, ResourceLocation still, ResourceLocation flowing) {
        this.fluidName = fluidName.toLowerCase(java.util.Locale.ENGLISH);
        this.unlocalizedName = fluidName;
        this.still = still;
        this.flowing = flowing;
    }
    public Fluid setUnlocalizedName(String s) { unlocalizedName = s; return this; }
    /** As Forge: the first block wins; a different second block is ignored with a warning. */
    public Fluid setBlock(Block b) {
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
    public final Block getBlock() { return block; }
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
    public ResourceLocation getStill() { return still; }
    public ResourceLocation getStill(FluidStack stack) { return getStill(); }
    public ResourceLocation getFlowing() { return flowing; }
    public int getLuminosity(FluidStack p0) { return getLuminosity(); }
    public boolean isGaseous(FluidStack p0) { return isGaseous(); }
    public SoundEvent getFillSound(FluidStack p0) { return fillSound != null ? fillSound : legacybridge.v1122.net.minecraft.init.SoundEvents.field_187630_M; }
    public SoundEvent getEmptySound(FluidStack p0) { return emptySound != null ? emptySound : legacybridge.v1122.net.minecraft.init.SoundEvents.field_187624_K; }
    public int getDensity(legacybridge.v1122.net.minecraft.world.World p0, legacybridge.v1122.net.minecraft.util.math.BlockPos p1) { return getDensity(); }
    protected EnumRarity rarity = EnumRarity.COMMON;
    public Fluid setRarity(EnumRarity p0) { rarity = p0; return this; }
    public EnumRarity getRarity() { return rarity; }
    public EnumRarity getRarity(FluidStack p0) { return getRarity(); }
    public int getTemperature(FluidStack p0) { return getTemperature(); }
    public ResourceLocation getFlowing(FluidStack p0) { return getFlowing(); }
    public SoundEvent getFillSound(legacybridge.v1122.net.minecraft.world.World p0, legacybridge.v1122.net.minecraft.util.math.BlockPos p1) { return getFillSound((FluidStack) null); }
    public Fluid setFillSound(SoundEvent p0) { fillSound = p0; return this; }
    private SoundEvent fillSound, emptySound; // null: a water bucket's
    public Fluid setEmptySound(SoundEvent p0) { emptySound = p0; return this; }
}
