package legacybridge.v1122.net.minecraft.entity.item;

public abstract class EntityMinecartContainer extends EntityMinecart implements legacybridge.v1122.net.minecraft.world.ILockableContainer, legacybridge.v1122.net.minecraft.world.storage.loot.ILootContainer {
    public legacybridge.v1122.net.minecraft.item.ItemStack func_70301_a(int p0) {
        legacybridge.facade.Stub.hit("EntityMinecartContainer.func_70301_a(I)Lnet/minecraft/item/ItemStack;");
        return null;
    }
    public void func_70299_a(int p0, legacybridge.v1122.net.minecraft.item.ItemStack p1) {
        legacybridge.facade.Stub.hit("EntityMinecartContainer.func_70299_a(ILnet/minecraft/item/ItemStack;)V");
    }
    public EntityMinecartContainer(legacybridge.v1122.net.minecraft.world.World p0) {
        super(p0);
    }
    protected EntityMinecartContainer() {}
}
