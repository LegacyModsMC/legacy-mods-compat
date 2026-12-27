package legacybridge.v1122.net.minecraft.client.renderer.color;

/** 1.12.2's item tint handlers, registered by the mods (D20). shortcut: not yet asked by the modern renderer; drawing (D20 step 2) hooks them into modern item tinting. */
@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class ItemColors {
    private final java.util.Map<legacybridge.v1122.net.minecraft.item.Item, IItemColor> handlers = new java.util.IdentityHashMap<>();

    public ItemColors() {}

    /** Whether a mod registered a handler for it (the bridge asks it from modern tinting). */
    public boolean legacyBridgeHas(legacybridge.v1122.net.minecraft.item.Item item) { return handlers.containsKey(item) || item instanceof legacybridge.v1122.net.minecraft.item.ItemMonsterPlacer; }

    /** registerItemColorHandler for blocks' items */
    public void func_186731_a(IItemColor handler, legacybridge.v1122.net.minecraft.block.Block[] blocks) {
        for (var b : blocks) handlers.put(legacybridge.v1122.net.minecraft.item.Item.func_150898_a(b), handler);
    }

    /** registerItemColorHandler */
    public void func_186730_a(IItemColor handler, legacybridge.v1122.net.minecraft.item.Item[] items) {
        for (var i : items) handlers.put(i, handler);
    }

    /** colorMultiplier: the item's handler for this tint index, -1 (no tint) without one. */
    public int func_186728_a(legacybridge.v1122.net.minecraft.item.ItemStack stack, int tintIndex) {
        if (stack.func_77973_b() instanceof legacybridge.v1122.net.minecraft.item.ItemMonsterPlacer egg) return egg.legacyBridgeColour(stack, tintIndex);
        IItemColor h = handlers.get(stack.func_77973_b());
        return h == null ? -1 : h.func_186726_a(stack, tintIndex);
    }
}
