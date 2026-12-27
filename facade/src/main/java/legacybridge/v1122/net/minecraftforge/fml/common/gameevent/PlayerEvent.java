// GENERATED STUB by tools/stubgen from the 1.12.2 API surface used by the target mods.
// Edit freely: stubgen never overwrites an existing file. Unimplemented members call Stub.hit(...).
package legacybridge.v1122.net.minecraftforge.fml.common.gameevent;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class PlayerEvent extends legacybridge.v1122.net.minecraftforge.fml.common.eventhandler.Event {
    public legacybridge.v1122.net.minecraft.entity.player.EntityPlayer player;
    protected PlayerEvent() {}

    public static class PlayerLoggedInEvent extends legacybridge.v1122.net.minecraftforge.fml.common.gameevent.PlayerEvent {
        protected PlayerLoggedInEvent() {}
        public PlayerLoggedInEvent(legacybridge.v1122.net.minecraft.entity.player.EntityPlayer player) { this.player = player; }
    }

    public static class PlayerLoggedOutEvent extends legacybridge.v1122.net.minecraftforge.fml.common.gameevent.PlayerEvent {
        protected PlayerLoggedOutEvent() {}
        public PlayerLoggedOutEvent(legacybridge.v1122.net.minecraft.entity.player.EntityPlayer player) { this.player = player; }
    }
    // ---- added by tools/stubgen --merge
    public static class ItemCraftedEvent extends legacybridge.v1122.net.minecraftforge.fml.common.gameevent.PlayerEvent {
        public legacybridge.v1122.net.minecraft.item.ItemStack crafting;
        public legacybridge.v1122.net.minecraft.inventory.IInventory craftMatrix;
        protected ItemCraftedEvent() {}
        public ItemCraftedEvent(legacybridge.v1122.net.minecraft.entity.player.EntityPlayer player, legacybridge.v1122.net.minecraft.item.ItemStack crafting, legacybridge.v1122.net.minecraft.inventory.IInventory craftMatrix) {
            this.player = player; this.crafting = crafting; this.craftMatrix = craftMatrix;
        }
    }
    // ---- added by tools/stubgen --merge
    public static class PlayerChangedDimensionEvent extends legacybridge.v1122.net.minecraftforge.fml.common.gameevent.PlayerEvent {
        public final int fromDim;
        public final int toDim;
        protected PlayerChangedDimensionEvent() { fromDim = 0; toDim = 0; }
        public PlayerChangedDimensionEvent(legacybridge.v1122.net.minecraft.entity.player.EntityPlayer player, int fromDim, int toDim) { this.player = player; this.fromDim = fromDim; this.toDim = toDim; }
    }
    public static class PlayerRespawnEvent extends legacybridge.v1122.net.minecraftforge.fml.common.gameevent.PlayerEvent {
        private boolean endConquered;
        protected PlayerRespawnEvent() {}
        public PlayerRespawnEvent(legacybridge.v1122.net.minecraft.entity.player.EntityPlayer player, boolean endConquered) { this.player = player; this.endConquered = endConquered; }
        public boolean isEndConquered() { return endConquered; }
    }
    // ---- added by tools/stubgen --merge
    public static class ItemSmeltedEvent extends legacybridge.v1122.net.minecraftforge.fml.common.gameevent.PlayerEvent {
        public legacybridge.v1122.net.minecraft.item.ItemStack smelting;
        protected ItemSmeltedEvent() {}
    }
}
