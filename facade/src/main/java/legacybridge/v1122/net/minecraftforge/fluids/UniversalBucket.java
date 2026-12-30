package legacybridge.v1122.net.minecraftforge.fluids;

/**
 * Forge 1.12.2's universal filled bucket (forge:bucketfilled), registered when a mod called
 * FluidRegistry.enableUniversalBucket (BuildCraft does): one item for every bucket fluid, the fluid in the stack's NBT
 * as a FluidStack ({FluidName, Amount}). Crafting leaves an empty bucket; FluidBucketWrapper fills and empties it.
 * shortcut: right-clicking does not place the fluid in the world; add it with fluid placement (FluidUtil.tryPlaceFluid).
 */
@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class UniversalBucket extends legacybridge.v1122.net.minecraft.item.Item {
    public static final int CAPACITY = 1000;
    private static UniversalBucket instance;

    public UniversalBucket() {
        func_77625_d(1); // setMaxStackSize
        func_77655_b("forge.bucketFilled"); // setUnlocalizedName
        func_77637_a(legacybridge.v1122.net.minecraft.creativetab.CreativeTabs.field_78026_f); // MISC
        setRegistryName(new legacybridge.v1122.net.minecraft.util.ResourceLocation("forge", "bucketfilled"));
    }

    /** The registered universal bucket, or null when no mod enabled it. */
    public static UniversalBucket instance() { return instance; }

    /** Forge registered it with the item registry event, before the mods' handlers, when enabled. */
    public static void registerIfEnabled(legacybridge.v1122.net.minecraftforge.registries.IForgeRegistry items) {
        if (!FluidRegistry.isUniversalBucketEnabled() || instance != null) return;
        instance = new UniversalBucket();
        items.register(instance);
        // Forge's client drew it with its dynamic bucket model; here the vanilla bucket. shortcut: no fluid overlay; add one (a tinted layer) if buckets look alike in use
        legacybridge.v1122.net.minecraftforge.client.model.ModelLoader.setCustomModelResourceLocation(instance, 0,
                new legacybridge.v1122.net.minecraft.client.renderer.block.model.ModelResourceLocation("minecraft:bucket", "inventory"));
    }

    public int getCapacity() { return CAPACITY; }

    /** The fluid in a filled stack, or null. */
    public FluidStack getFluid(legacybridge.v1122.net.minecraft.item.ItemStack container) {
        return container == null || container.func_77978_p() == null ? null : FluidStack.loadFluidStackFromNBT(container.func_77978_p());
    }

    /** A bucket of that fluid (1000 mB). */
    public static legacybridge.v1122.net.minecraft.item.ItemStack filled(Fluid fluid) {
        var stack = new legacybridge.v1122.net.minecraft.item.ItemStack(instance);
        var tag = new legacybridge.v1122.net.minecraft.nbt.NBTTagCompound();
        new FluidStack(fluid, CAPACITY).writeToNBT(tag);
        stack.func_77982_d(tag); // setTagCompound
        return stack;
    }

    /** An empty vanilla bucket. */
    public static legacybridge.v1122.net.minecraft.item.ItemStack emptyBucketStack() { return emptyBucket(); }

    static legacybridge.v1122.net.minecraft.item.ItemStack emptyBucket() {
        Object bucket = legacybridge.v1122.net.minecraftforge.fml.common.registry.ForgeRegistries.ITEMS.getValue(new legacybridge.v1122.net.minecraft.util.ResourceLocation("minecraft:bucket"));
        return bucket == null ? legacybridge.v1122.net.minecraft.item.ItemStack.field_190927_a : new legacybridge.v1122.net.minecraft.item.ItemStack((legacybridge.v1122.net.minecraft.item.Item) bucket);
    }

    /** getItemStackDisplayName: "<fluid> Bucket", as Forge's en_US */
    @Override public String func_77653_i(legacybridge.v1122.net.minecraft.item.ItemStack stack) {
        FluidStack f = getFluid(stack);
        return f == null ? "Bucket" : f.getLocalizedName() + " Bucket";
    }

    /** getSubItems: a bucket of every bucket fluid except those with their own vanilla bucket */
    @Override public void func_150895_a(legacybridge.v1122.net.minecraft.creativetab.CreativeTabs tab, legacybridge.v1122.net.minecraft.util.NonNullList items) {
        if (!func_194125_a(tab)) return;
        for (Fluid f : FluidRegistry.getBucketFluids())
            if (f != FluidRegistry.WATER && f != FluidRegistry.LAVA && !f.getName().equals("milk")) items.add(filled(f));
    }

    @Override public boolean hasContainerItem(legacybridge.v1122.net.minecraft.item.ItemStack s) { return true; }
    @Override public legacybridge.v1122.net.minecraft.item.ItemStack getContainerItem(legacybridge.v1122.net.minecraft.item.ItemStack s) { return emptyBucket(); }

    @Override public legacybridge.v1122.net.minecraftforge.common.capabilities.ICapabilityProvider initCapabilities(legacybridge.v1122.net.minecraft.item.ItemStack stack, legacybridge.v1122.net.minecraft.nbt.NBTTagCompound nbt) {
        return new legacybridge.v1122.net.minecraftforge.fluids.capability.wrappers.FluidBucketWrapper(stack);
    }
    // ---- added by tools/stubgen --merge
    public static legacybridge.v1122.net.minecraft.item.ItemStack getFilledBucket(UniversalBucket item, Fluid fluid) { return filled(fluid); }
}
