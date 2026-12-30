package legacybridge.v1122.net.minecraft.client.renderer.block.model;

/** 1.12.2's item model override: another model once the item's properties reach these values. */
@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class ItemOverride {
    private final legacybridge.v1122.net.minecraft.util.ResourceLocation field_188028_a; // location
    private final java.util.Map<legacybridge.v1122.net.minecraft.util.ResourceLocation, Float> field_188029_b; // mapResourceValues
    public ItemOverride(legacybridge.v1122.net.minecraft.util.ResourceLocation location, java.util.Map values) { field_188028_a = location; field_188029_b = values; }
    /** getLocation */
    public legacybridge.v1122.net.minecraft.util.ResourceLocation func_188026_a() { return field_188028_a; }
    /** matchesItemStack */
    boolean func_188027_a(legacybridge.v1122.net.minecraft.item.ItemStack stack, legacybridge.v1122.net.minecraft.world.World world, legacybridge.v1122.net.minecraft.entity.EntityLivingBase holder) {
        for (var e : field_188029_b.entrySet()) {
            var getter = stack.func_77973_b().func_185045_a(e.getKey());
            if (getter == null || getter.func_185085_a(stack, world, holder) < e.getValue()) return false;
        }
        return true;
    }
}
