package legacybridge.v1122.net.minecraftforge.items;

import legacybridge.facade.Stub;
import legacybridge.v1122.net.minecraft.item.ItemStack;

public class VanillaDoubleChestItemHandler extends java.lang.ref.WeakReference<legacybridge.v1122.net.minecraft.tileentity.TileEntityChest> implements IItemHandlerModifiable {
    public int getSlots() {
        Stub.hit("VanillaDoubleChestItemHandler.getSlots()I");
        return 0;
    }
    public ItemStack getStackInSlot(int p0) {
        Stub.hit("VanillaDoubleChestItemHandler.getStackInSlot(I)Lnet/minecraft/item/ItemStack;");
        return null;
    }
    public void setStackInSlot(int p0, ItemStack p1) {
        Stub.hit("VanillaDoubleChestItemHandler.setStackInSlot(ILnet/minecraft/item/ItemStack;)V");
    }
    public ItemStack insertItem(int p0, ItemStack p1, boolean p2) {
        Stub.hit("VanillaDoubleChestItemHandler.insertItem(ILnet/minecraft/item/ItemStack;Z)Lnet/minecraft/item/ItemStack;");
        return null;
    }
    public ItemStack extractItem(int p0, int p1, boolean p2) {
        Stub.hit("VanillaDoubleChestItemHandler.extractItem(IIZ)Lnet/minecraft/item/ItemStack;");
        return null;
    }
    public int getSlotLimit(int p0) {
        Stub.hit("VanillaDoubleChestItemHandler.getSlotLimit(I)I");
        return 0;
    }
    public boolean equals(Object p0) {
        Stub.hit("VanillaDoubleChestItemHandler.equals(Ljava/lang/Object;)Z");
        return false;
    }
    protected VanillaDoubleChestItemHandler() { super(null); }
}
