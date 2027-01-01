package legacybridge.v1122.net.minecraftforge.event;

import legacybridge.v1122.net.minecraft.item.ItemStack;

/** Forge's anvil event; cancelling it means the anvil makes nothing. shortcut: a handler can't set its own output here (no mod does), add it when one needs it */
@legacybridge.v1122.net.minecraftforge.fml.common.eventhandler.Cancelable
public class AnvilUpdateEvent extends legacybridge.v1122.net.minecraftforge.fml.common.eventhandler.Event {
    private ItemStack left, right;
    public AnvilUpdateEvent(ItemStack left, ItemStack right) { this.left = left; this.right = right; }
    protected AnvilUpdateEvent() {}
    public ItemStack getLeft() { return left; }
    public ItemStack getRight() { return right; }
    private ItemStack output = ItemStack.field_190927_a;
    private int cost, materialCost;
    /** As a mod's own anvil posts it (OpenModsLib's, behind OpenBlocks' auto anvil): a handler fills the output, or leaves it empty. */
    public AnvilUpdateEvent(ItemStack left, ItemStack right, String name, int cost) { this(left, right); this.cost = cost; }
    public ItemStack getOutput() { return output; }
    public void setOutput(ItemStack stack) { output = stack; }
    public int getCost() { return cost; }
    public void setCost(int levels) { cost = levels; }
    public int getMaterialCost() { return materialCost; }
    public void setMaterialCost(int items) { materialCost = items; }
}
