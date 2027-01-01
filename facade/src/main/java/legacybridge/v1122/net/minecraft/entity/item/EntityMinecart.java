package legacybridge.v1122.net.minecraft.entity.item;

import legacybridge.v1122.net.minecraft.item.ItemStack;

public abstract class EntityMinecart extends legacybridge.v1122.net.minecraft.entity.Entity implements legacybridge.v1122.net.minecraft.world.IWorldNameable {
    public EntityMinecart(legacybridge.v1122.net.minecraft.world.World p0) {
        super(p0);
        func_70105_a(0.98F, 0.7F);
    }
    protected EntityMinecart() {}
    /** The item the game's own cart gives, for its stand-in. */
    public ItemStack legacyBridgeItem = ItemStack.field_190927_a;
    public ItemStack getCartItem() { return legacyBridgeItem.func_77946_l(); }
    /** canBeCollidedWith */
    @Override public boolean func_70067_L() { return !field_70128_L; }
    /** canBePushed */
    @Override public boolean func_70104_M() { return true; }
}
