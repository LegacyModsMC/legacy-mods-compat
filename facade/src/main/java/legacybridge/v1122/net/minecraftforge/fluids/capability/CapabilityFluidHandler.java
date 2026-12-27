package legacybridge.v1122.net.minecraftforge.fluids.capability;

/** Forge's fluid capabilities, registered with the capability manager as Forge did (so @CapabilityInject and mods' lookups find them). */
@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class CapabilityFluidHandler {
    private static final legacybridge.v1122.net.minecraftforge.common.capabilities.CapabilityManager M = legacybridge.v1122.net.minecraftforge.common.capabilities.CapabilityManager.INSTANCE;
    /** Forge's storage: a FluidTank saves itself */
    public static legacybridge.v1122.net.minecraftforge.common.capabilities.Capability FLUID_HANDLER_CAPABILITY = M.legacyBridgeBuiltIn(IFluidHandler.class,
            new legacybridge.v1122.net.minecraftforge.common.capabilities.Capability.IStorage<IFluidHandler>() {
                public legacybridge.v1122.net.minecraft.nbt.NBTBase writeNBT(legacybridge.v1122.net.minecraftforge.common.capabilities.Capability<IFluidHandler> c, IFluidHandler h, legacybridge.v1122.net.minecraft.util.EnumFacing side) {
                    return h instanceof legacybridge.v1122.net.minecraftforge.fluids.FluidTank t ? t.writeToNBT(new legacybridge.v1122.net.minecraft.nbt.NBTTagCompound()) : new legacybridge.v1122.net.minecraft.nbt.NBTTagCompound();
                }
                public void readNBT(legacybridge.v1122.net.minecraftforge.common.capabilities.Capability<IFluidHandler> c, IFluidHandler h, legacybridge.v1122.net.minecraft.util.EnumFacing side, legacybridge.v1122.net.minecraft.nbt.NBTBase nbt) {
                    if (h instanceof legacybridge.v1122.net.minecraftforge.fluids.FluidTank t && nbt instanceof legacybridge.v1122.net.minecraft.nbt.NBTTagCompound tag) t.readFromNBT(tag);
                }
            }, () -> new legacybridge.v1122.net.minecraftforge.fluids.FluidTank(1000));
    /** shortcut: no default instance or storage for item fluid handlers (Forge's was a bucket stack); add if a mod asks for one. */
    public static legacybridge.v1122.net.minecraftforge.common.capabilities.Capability FLUID_HANDLER_ITEM_CAPABILITY = M.legacyBridgeBuiltIn(IFluidHandlerItem.class,
            new legacybridge.v1122.net.minecraftforge.common.capabilities.Capability.IStorage<IFluidHandlerItem>() {
                public legacybridge.v1122.net.minecraft.nbt.NBTBase writeNBT(legacybridge.v1122.net.minecraftforge.common.capabilities.Capability<IFluidHandlerItem> c, IFluidHandlerItem h, legacybridge.v1122.net.minecraft.util.EnumFacing side) { return new legacybridge.v1122.net.minecraft.nbt.NBTTagCompound(); }
                public void readNBT(legacybridge.v1122.net.minecraftforge.common.capabilities.Capability<IFluidHandlerItem> c, IFluidHandlerItem h, legacybridge.v1122.net.minecraft.util.EnumFacing side, legacybridge.v1122.net.minecraft.nbt.NBTBase nbt) {}
            }, () -> null);
    protected CapabilityFluidHandler() {}
}
