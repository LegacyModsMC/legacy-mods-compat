package legacybridge.v1122.net.minecraft.item;

/** 1.12.2's book: a single one can be enchanted. */
public class ItemBook extends Item {
    @Override public boolean func_77616_k(ItemStack stack) { return stack.func_190916_E() == 1; }
    @Override public int func_77619_b() { return 1; }
}
