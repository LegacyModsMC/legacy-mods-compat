// GENERATED STUB by tools/stubgen from the 1.12.2 API surface used by the target mods.
// Edit freely: stubgen never overwrites an existing file. Unimplemented members call Stub.hit(...).
package legacybridge.v1122.net.minecraft.client.renderer.block.model;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class ItemOverrideList {
    /** NONE */
    public static legacybridge.v1122.net.minecraft.client.renderer.block.model.ItemOverrideList field_188022_a = new ItemOverrideList(java.util.List.of());
    /** shortcut: JSON overrides (predicate-based models) aren't applied; the base model is used */
    public ItemOverrideList(java.util.List overrides) {}
    /** handleItemState: the model itself unless an override list says otherwise (mods subclass this: IC2's fluid cell) */
    public legacybridge.v1122.net.minecraft.client.renderer.block.model.IBakedModel handleItemState(legacybridge.v1122.net.minecraft.client.renderer.block.model.IBakedModel model, legacybridge.v1122.net.minecraft.item.ItemStack stack, legacybridge.v1122.net.minecraft.world.World world, legacybridge.v1122.net.minecraft.entity.EntityLivingBase entity) { return model; }
    protected ItemOverrideList() {}
    // ---- added by tools/stubgen --merge
    public legacybridge.v1122.net.minecraft.util.ResourceLocation func_188021_a(legacybridge.v1122.net.minecraft.item.ItemStack p0, legacybridge.v1122.net.minecraft.world.World p1, legacybridge.v1122.net.minecraft.entity.EntityLivingBase p2) {
        legacybridge.facade.Stub.hit("ItemOverrideList.func_188021_a(Lnet/minecraft/item/ItemStack;Lnet/minecraft/world/World;Lnet/minecraft/entity/EntityLivingBase;)Lnet/minecraft/util/ResourceLocation;");
        return null;
    }
    public com.google.common.collect.ImmutableList getOverrides() {
        legacybridge.facade.Stub.hit("ItemOverrideList.getOverrides()Lcom/google/common/collect/ImmutableList;");
        return null;
    }
}
