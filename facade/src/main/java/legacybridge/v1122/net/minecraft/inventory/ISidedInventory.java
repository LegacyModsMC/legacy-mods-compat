package legacybridge.v1122.net.minecraft.inventory;

import legacybridge.facade.Stub;
import legacybridge.v1122.net.minecraft.util.EnumFacing;

public interface ISidedInventory extends IInventory {
    default int[] func_180463_a(EnumFacing p0) {
        Stub.hit("ISidedInventory.func_180463_a(Lnet/minecraft/util/EnumFacing;)[I");
        return null;
    }
    default boolean func_180462_a(int p0, legacybridge.v1122.net.minecraft.item.ItemStack p1, EnumFacing p2) {
        Stub.hit("ISidedInventory.func_180462_a(ILnet/minecraft/item/ItemStack;Lnet/minecraft/util/EnumFacing;)Z");
        return false;
    }
    default boolean func_180461_b(int p0, legacybridge.v1122.net.minecraft.item.ItemStack p1, EnumFacing p2) {
        Stub.hit("ISidedInventory.func_180461_b(ILnet/minecraft/item/ItemStack;Lnet/minecraft/util/EnumFacing;)Z");
        return false;
    }
}
