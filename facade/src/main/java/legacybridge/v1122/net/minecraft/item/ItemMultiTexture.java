// GENERATED STUB by tools/stubgen from the 1.12.2 API surface used by the target mods.
// Edit freely: stubgen never overwrites an existing file. Unimplemented members call Stub.hit(...).
package legacybridge.v1122.net.minecraft.item;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class ItemMultiTexture extends legacybridge.v1122.net.minecraft.item.ItemBlock {
    public ItemMultiTexture(legacybridge.v1122.net.minecraft.block.Block p0, legacybridge.v1122.net.minecraft.block.Block p1, java.lang.String[] p2) {
        super(p0); // 1.12.2 also keeps p1/p2 for per-meta names; names come from the bridged lang files instead
    }
    protected ItemMultiTexture() {}
    /** getMetadata, as 1.12.2: the item damage is the block metadata */
    @Override public int func_77647_b(int damage) { return damage; }
    private Mapper names;
    public ItemMultiTexture(legacybridge.v1122.net.minecraft.block.Block p0, legacybridge.v1122.net.minecraft.block.Block p1, Mapper names) {
        super(p0);
        this.names = names;
        func_77627_a(true); // setHasSubtypes
    }
    /** getUnlocalizedName: the block's, then the variant's own */
    @Override public java.lang.String func_77667_c(legacybridge.v1122.net.minecraft.item.ItemStack stack) { return names == null ? super.func_77667_c(stack) : super.func_77667_c(stack) + "." + names.apply(stack); }
    public interface Mapper { java.lang.String apply(legacybridge.v1122.net.minecraft.item.ItemStack stack); }
}
