package legacybridge.v1122.net.minecraftforge.event;

/** Forge's anvil event; cancelling it means the anvil makes nothing. shortcut: a handler can't set its own output here (no mod does), add it when one needs it */
@SuppressWarnings({"all", "unchecked", "rawtypes"})
@legacybridge.v1122.net.minecraftforge.fml.common.eventhandler.Cancelable
public class AnvilUpdateEvent extends legacybridge.v1122.net.minecraftforge.fml.common.eventhandler.Event {
    private legacybridge.v1122.net.minecraft.item.ItemStack left, right;
    public AnvilUpdateEvent(legacybridge.v1122.net.minecraft.item.ItemStack left, legacybridge.v1122.net.minecraft.item.ItemStack right) { this.left = left; this.right = right; }
    protected AnvilUpdateEvent() {}
    public legacybridge.v1122.net.minecraft.item.ItemStack getLeft() { return left; }
    public legacybridge.v1122.net.minecraft.item.ItemStack getRight() { return right; }
    // ---- added by tools/stubgen --merge
    private legacybridge.v1122.net.minecraft.item.ItemStack output = legacybridge.v1122.net.minecraft.item.ItemStack.field_190927_a;
    private int cost, materialCost;
    /** As a mod's own anvil posts it (OpenModsLib's, behind OpenBlocks' auto anvil): a handler fills the output, or leaves it empty. */
    public AnvilUpdateEvent(legacybridge.v1122.net.minecraft.item.ItemStack left, legacybridge.v1122.net.minecraft.item.ItemStack right, java.lang.String name, int cost) { this(left, right); this.cost = cost; }
    public legacybridge.v1122.net.minecraft.item.ItemStack getOutput() { return output; }
    public void setOutput(legacybridge.v1122.net.minecraft.item.ItemStack stack) { output = stack; }
    public int getCost() { return cost; }
    public void setCost(int levels) { cost = levels; }
    public int getMaterialCost() { return materialCost; }
    public void setMaterialCost(int items) { materialCost = items; }
}
