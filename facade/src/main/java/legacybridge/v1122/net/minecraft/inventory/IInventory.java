// GENERATED STUB by tools/stubgen from the 1.12.2 API surface used by the target mods.
// Edit freely: stubgen never overwrites an existing file. Unimplemented members call Stub.hit(...).
package legacybridge.v1122.net.minecraft.inventory;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public interface IInventory extends legacybridge.v1122.net.minecraft.world.IWorldNameable {
    default int func_70302_i_() {
        legacybridge.facade.Stub.hit("IInventory.func_70302_i_()I");
        return 0;
    }
    default boolean func_191420_l() {
        legacybridge.facade.Stub.hit("IInventory.func_191420_l()Z");
        return false;
    }
    default legacybridge.v1122.net.minecraft.item.ItemStack func_70301_a(int p0) {
        legacybridge.facade.Stub.hit("IInventory.func_70301_a(I)Lnet/minecraft/item/ItemStack;");
        return null;
    }
    default legacybridge.v1122.net.minecraft.item.ItemStack func_70298_a(int p0, int p1) {
        legacybridge.facade.Stub.hit("IInventory.func_70298_a(II)Lnet/minecraft/item/ItemStack;");
        return null;
    }
    default legacybridge.v1122.net.minecraft.item.ItemStack func_70304_b(int p0) {
        legacybridge.facade.Stub.hit("IInventory.func_70304_b(I)Lnet/minecraft/item/ItemStack;");
        return null;
    }
    default void func_70299_a(int p0, legacybridge.v1122.net.minecraft.item.ItemStack p1) {
        legacybridge.facade.Stub.hit("IInventory.func_70299_a(ILnet/minecraft/item/ItemStack;)V");
    }
    default int func_70297_j_() {
        legacybridge.facade.Stub.hit("IInventory.func_70297_j_()I");
        return 0;
    }
    default void func_70296_d() {
        legacybridge.facade.Stub.hit("IInventory.func_70296_d()V");
    }
    default boolean func_70300_a(legacybridge.v1122.net.minecraft.entity.player.EntityPlayer p0) {
        legacybridge.facade.Stub.hit("IInventory.func_70300_a(Lnet/minecraft/entity/player/EntityPlayer;)Z");
        return false;
    }
    default void func_174889_b(legacybridge.v1122.net.minecraft.entity.player.EntityPlayer p0) {
        legacybridge.facade.Stub.hit("IInventory.func_174889_b(Lnet/minecraft/entity/player/EntityPlayer;)V");
    }
    default void func_174886_c(legacybridge.v1122.net.minecraft.entity.player.EntityPlayer p0) {
        legacybridge.facade.Stub.hit("IInventory.func_174886_c(Lnet/minecraft/entity/player/EntityPlayer;)V");
    }
    default boolean func_94041_b(int p0, legacybridge.v1122.net.minecraft.item.ItemStack p1) {
        return true; // isItemValidForSlot: vanilla's inventories take anything unless they say otherwise
    }
    default int func_174887_a_(int p0) {
        legacybridge.facade.Stub.hit("IInventory.func_174887_a_(I)I");
        return 0;
    }
    default void func_174885_b(int p0, int p1) {
        legacybridge.facade.Stub.hit("IInventory.func_174885_b(II)V");
    }
    default int func_174890_g() {
        legacybridge.facade.Stub.hit("IInventory.func_174890_g()I");
        return 0;
    }
    default void func_174888_l() {
        legacybridge.facade.Stub.hit("IInventory.func_174888_l()V");
    }
}
