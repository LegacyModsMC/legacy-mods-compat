package legacybridge.v1122.net.minecraftforge.items;

public interface IItemHandlerModifiable extends IItemHandler {
    default void setStackInSlot(int p0, legacybridge.v1122.net.minecraft.item.ItemStack p1) {
        legacybridge.facade.Stub.hit("IItemHandlerModifiable.setStackInSlot(ILnet/minecraft/item/ItemStack;)V");
    }
}
