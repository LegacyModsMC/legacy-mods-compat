package legacybridge.v1122.net.minecraftforge.fluids.capability;

import legacybridge.v1122.net.minecraft.nbt.NBTBase;
import legacybridge.v1122.net.minecraft.nbt.NBTTagCompound;
import legacybridge.v1122.net.minecraft.util.EnumFacing;
import legacybridge.v1122.net.minecraftforge.common.capabilities.Capability;
import legacybridge.v1122.net.minecraftforge.fluids.FluidTank;

/** Forge's fluid capabilities, registered with the capability manager as Forge did (so @CapabilityInject and mods' lookups find them). */
public class CapabilityFluidHandler {
    private static final legacybridge.v1122.net.minecraftforge.common.capabilities.CapabilityManager M = legacybridge.v1122.net.minecraftforge.common.capabilities.CapabilityManager.INSTANCE;
    /** Forge's storage: a FluidTank saves itself */
    public static Capability FLUID_HANDLER_CAPABILITY = M.legacyBridgeBuiltIn(IFluidHandler.class,
            new Capability.IStorage<IFluidHandler>() {
                public NBTBase writeNBT(Capability<IFluidHandler> c, IFluidHandler h, EnumFacing side) {
                    return h instanceof FluidTank t ? t.writeToNBT(new NBTTagCompound()) : new NBTTagCompound();
                }
                public void readNBT(Capability<IFluidHandler> c, IFluidHandler h, EnumFacing side, NBTBase nbt) {
                    if (h instanceof FluidTank t && nbt instanceof NBTTagCompound tag) t.readFromNBT(tag);
                }
            }, () -> new FluidTank(1000));
    /** shortcut: no default instance or storage for item fluid handlers (Forge's was a bucket stack); add if a mod asks for one. */
    public static Capability FLUID_HANDLER_ITEM_CAPABILITY = M.legacyBridgeBuiltIn(IFluidHandlerItem.class,
            new Capability.IStorage<IFluidHandlerItem>() {
                public NBTBase writeNBT(Capability<IFluidHandlerItem> c, IFluidHandlerItem h, EnumFacing side) { return new NBTTagCompound(); }
                public void readNBT(Capability<IFluidHandlerItem> c, IFluidHandlerItem h, EnumFacing side, NBTBase nbt) {}
            }, () -> null);
    protected CapabilityFluidHandler() {}
}
