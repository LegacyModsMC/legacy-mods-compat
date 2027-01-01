package legacybridge.v1122.net.minecraft.client.renderer.block.model;

import com.google.common.collect.ImmutableList;

public class ItemOverrideList {
    /** NONE */
    public static ItemOverrideList field_188022_a = new ItemOverrideList(java.util.List.of());
    /** shortcut: JSON overrides (predicate-based models) aren't applied to a mod-made model unless it asks (applyOverride) */
    public ItemOverrideList(java.util.List overrides) { this.overrides = ImmutableList.copyOf(overrides).reverse(); } // the last that matches wins
    private ImmutableList overrides = ImmutableList.of();
    /** handleItemState: the model itself unless an override list says otherwise (mods subclass this: IC2's fluid cell) */
    public IBakedModel handleItemState(IBakedModel model, legacybridge.v1122.net.minecraft.item.ItemStack stack, legacybridge.v1122.net.minecraft.world.World world, legacybridge.v1122.net.minecraft.entity.EntityLivingBase entity) { return model; }
    protected ItemOverrideList() {}
    /** applyOverride: the model of the first one that matches, or null */
    public legacybridge.v1122.net.minecraft.util.ResourceLocation func_188021_a(legacybridge.v1122.net.minecraft.item.ItemStack p0, legacybridge.v1122.net.minecraft.world.World p1, legacybridge.v1122.net.minecraft.entity.EntityLivingBase p2) { for (Object o : overrides) if (((ItemOverride) o).func_188027_a(p0, p1, p2)) return ((ItemOverride) o).func_188026_a();
        return null; }
    public ImmutableList getOverrides() { return overrides; }
}
