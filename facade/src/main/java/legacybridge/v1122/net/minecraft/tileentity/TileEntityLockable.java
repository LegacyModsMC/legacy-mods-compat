// GENERATED STUB by tools/stubgen from the 1.12.2 API surface used by the target mods.
// Edit freely: stubgen never overwrites an existing file. Unimplemented members call Stub.hit(...).
package legacybridge.v1122.net.minecraft.tileentity;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public abstract class TileEntityLockable extends legacybridge.v1122.net.minecraft.tileentity.TileEntity implements legacybridge.v1122.net.minecraft.world.ILockableContainer {
    protected TileEntityLockable() {}
    // ---- added by tools/stubgen --merge
    /** isLocked. shortcut: no lock codes */
    public boolean func_174893_q_() { return false; }
    /** getDisplayName: the name an anvil gave it, or its own */
    @Override public legacybridge.v1122.net.minecraft.util.text.ITextComponent func_145748_c_() {
        return func_145818_k_() ? new legacybridge.v1122.net.minecraft.util.text.TextComponentString(func_70005_c_()) : new legacybridge.v1122.net.minecraft.util.text.TextComponentTranslation(func_70005_c_(), new Object[0]);
    }
    private legacybridge.v1122.net.minecraftforge.items.IItemHandler itemHandler;
    protected legacybridge.v1122.net.minecraftforge.items.IItemHandler createUnSidedHandler() { return new legacybridge.v1122.net.minecraftforge.items.wrapper.InvWrapper(this); }
    /** Forge: any such inventory is an item handler (by side, when it cares about sides) */
    @Override public boolean hasCapability(legacybridge.v1122.net.minecraftforge.common.capabilities.Capability cap, legacybridge.v1122.net.minecraft.util.EnumFacing side) {
        return cap == legacybridge.v1122.net.minecraftforge.items.CapabilityItemHandler.ITEM_HANDLER_CAPABILITY || super.hasCapability(cap, side);
    }
    @Override public Object getCapability(legacybridge.v1122.net.minecraftforge.common.capabilities.Capability cap, legacybridge.v1122.net.minecraft.util.EnumFacing side) {
        if (cap != legacybridge.v1122.net.minecraftforge.items.CapabilityItemHandler.ITEM_HANDLER_CAPABILITY) return super.getCapability(cap, side);
        if (side != null && this instanceof legacybridge.v1122.net.minecraft.inventory.ISidedInventory s) return new legacybridge.v1122.net.minecraftforge.items.wrapper.SidedInvWrapper(s, side);
        return itemHandler == null ? itemHandler = createUnSidedHandler() : itemHandler;
    }
}
