package legacybridge.v1122.net.minecraft.item;

/** 1.12.2's ItemBucketMilk, as Forge gave it a fluid handler (FluidBucketWrapper): IC2's tanks and machines take and fill buckets through it. */
@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class ItemBucketMilk extends legacybridge.v1122.net.minecraft.item.Item {
    public ItemBucketMilk() {}
    @Override public legacybridge.v1122.net.minecraftforge.common.capabilities.ICapabilityProvider initCapabilities(legacybridge.v1122.net.minecraft.item.ItemStack stack, legacybridge.v1122.net.minecraft.nbt.NBTTagCompound nbt) {
        return new legacybridge.v1122.net.minecraftforge.fluids.capability.wrappers.FluidBucketWrapper(stack);
    }
}
