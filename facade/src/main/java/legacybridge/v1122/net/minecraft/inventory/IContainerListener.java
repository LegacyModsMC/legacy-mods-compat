package legacybridge.v1122.net.minecraft.inventory;

public interface IContainerListener {
    default void func_71112_a(Container p0, int p1, int p2) {
        legacybridge.facade.Stub.hit("IContainerListener.func_71112_a(Lnet/minecraft/inventory/Container;II)V");
    }
    default void func_175173_a(Container p0, IInventory p1) {
        legacybridge.facade.Stub.hit("IContainerListener.func_175173_a(Lnet/minecraft/inventory/Container;Lnet/minecraft/inventory/IInventory;)V");
    }
}
