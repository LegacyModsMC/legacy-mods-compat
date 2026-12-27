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
}
