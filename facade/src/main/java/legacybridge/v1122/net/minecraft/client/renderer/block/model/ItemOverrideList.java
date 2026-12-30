// GENERATED STUB by tools/stubgen from the 1.12.2 API surface used by the target mods.
// Edit freely: stubgen never overwrites an existing file. Unimplemented members call Stub.hit(...).
package legacybridge.v1122.net.minecraft.client.renderer.block.model;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class ItemOverrideList {
    /** NONE */
    public static legacybridge.v1122.net.minecraft.client.renderer.block.model.ItemOverrideList field_188022_a = new ItemOverrideList(java.util.List.of());
    /** shortcut: JSON overrides (predicate-based models) aren't applied to a mod-made model unless it asks (applyOverride) */
    public ItemOverrideList(java.util.List overrides) { this.overrides = com.google.common.collect.ImmutableList.copyOf(overrides).reverse(); } // the last that matches wins
    private com.google.common.collect.ImmutableList overrides = com.google.common.collect.ImmutableList.of();
    /** handleItemState: the model itself unless an override list says otherwise (mods subclass this: IC2's fluid cell) */
    public legacybridge.v1122.net.minecraft.client.renderer.block.model.IBakedModel handleItemState(legacybridge.v1122.net.minecraft.client.renderer.block.model.IBakedModel model, legacybridge.v1122.net.minecraft.item.ItemStack stack, legacybridge.v1122.net.minecraft.world.World world, legacybridge.v1122.net.minecraft.entity.EntityLivingBase entity) { return model; }
    protected ItemOverrideList() {}
    // ---- added by tools/stubgen --merge
    /** applyOverride: the model of the first one that matches, or null */
    public legacybridge.v1122.net.minecraft.util.ResourceLocation func_188021_a(legacybridge.v1122.net.minecraft.item.ItemStack p0, legacybridge.v1122.net.minecraft.world.World p1, legacybridge.v1122.net.minecraft.entity.EntityLivingBase p2) { for (Object o : overrides) if (((ItemOverride) o).func_188027_a(p0, p1, p2)) return ((ItemOverride) o).func_188026_a();
        return null; }
    public com.google.common.collect.ImmutableList getOverrides() { return overrides; }
}
