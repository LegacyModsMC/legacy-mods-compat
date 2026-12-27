package legacybridge.v1122.net.minecraftforge.items;

/** Forge's item handler capability, registered with the capability manager as Forge did. */
@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class CapabilityItemHandler {
    /** Forge's storage: the non-empty slots as a list of stacks with their "Slot". shortcut: no default instance (Forge's ItemStackHandler isn't in the facade yet). */
    public static legacybridge.v1122.net.minecraftforge.common.capabilities.Capability ITEM_HANDLER_CAPABILITY = legacybridge.v1122.net.minecraftforge.common.capabilities.CapabilityManager.INSTANCE.legacyBridgeBuiltIn(IItemHandler.class,
            new legacybridge.v1122.net.minecraftforge.common.capabilities.Capability.IStorage<IItemHandler>() {
                public legacybridge.v1122.net.minecraft.nbt.NBTBase writeNBT(legacybridge.v1122.net.minecraftforge.common.capabilities.Capability<IItemHandler> c, IItemHandler h, legacybridge.v1122.net.minecraft.util.EnumFacing side) {
                    var list = new legacybridge.v1122.net.minecraft.nbt.NBTTagList();
                    for (int i = 0; i < h.getSlots(); i++) {
                        var s = h.getStackInSlot(i);
                        if (s == null || s.func_190926_b()) continue;
                        var tag = new legacybridge.v1122.net.minecraft.nbt.NBTTagCompound();
                        tag.func_74768_a("Slot", i);
                        s.func_77955_b(tag);
                        list.func_74742_a(tag);
                    }
                    return list;
                }
                public void readNBT(legacybridge.v1122.net.minecraftforge.common.capabilities.Capability<IItemHandler> c, IItemHandler h, legacybridge.v1122.net.minecraft.util.EnumFacing side, legacybridge.v1122.net.minecraft.nbt.NBTBase nbt) {
                    if (!(h instanceof IItemHandlerModifiable m) || !(nbt instanceof legacybridge.v1122.net.minecraft.nbt.NBTTagList list)) return;
                    for (int i = 0; i < m.getSlots(); i++) m.setStackInSlot(i, legacybridge.v1122.net.minecraft.item.ItemStack.field_190927_a);
                    for (int i = 0; i < list.func_74745_c(); i++) {
                        var tag = list.func_150305_b(i);
                        int slot = tag.func_74762_e("Slot");
                        if (slot >= 0 && slot < m.getSlots()) m.setStackInSlot(slot, new legacybridge.v1122.net.minecraft.item.ItemStack(tag));
                    }
                }
            }, () -> null);
    protected CapabilityItemHandler() {}
}
