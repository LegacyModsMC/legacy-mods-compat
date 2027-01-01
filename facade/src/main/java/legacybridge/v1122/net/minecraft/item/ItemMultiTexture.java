package legacybridge.v1122.net.minecraft.item;

import legacybridge.v1122.net.minecraft.block.Block;

public class ItemMultiTexture extends ItemBlock {
    public ItemMultiTexture(Block p0, Block p1, String[] p2) {
        super(p0); // 1.12.2 also keeps p1/p2 for per-meta names; names come from the bridged lang files instead
    }
    protected ItemMultiTexture() {}
    /** getMetadata, as 1.12.2: the item damage is the block metadata */
    @Override public int func_77647_b(int damage) { return damage; }
    private Mapper names;
    public ItemMultiTexture(Block p0, Block p1, Mapper names) {
        super(p0);
        this.names = names;
        func_77627_a(true); // setHasSubtypes
    }
    /** getUnlocalizedName: the block's, then the variant's own */
    @Override public String func_77667_c(ItemStack stack) { return names == null ? super.func_77667_c(stack) : super.func_77667_c(stack) + "." + names.apply(stack); }
    public interface Mapper { String apply(ItemStack stack); }
}
