package legacybridge.v1122.net.minecraftforge.fml.common.gameevent;

import legacybridge.v1122.net.minecraft.entity.player.EntityPlayer;
import legacybridge.v1122.net.minecraft.item.ItemStack;

public class PlayerEvent extends legacybridge.v1122.net.minecraftforge.fml.common.eventhandler.Event {
    public EntityPlayer player;
    protected PlayerEvent() {}

    public static class PlayerLoggedInEvent extends PlayerEvent {
        protected PlayerLoggedInEvent() {}
        public PlayerLoggedInEvent(EntityPlayer player) { this.player = player; }
    }

    public static class PlayerLoggedOutEvent extends PlayerEvent {
        protected PlayerLoggedOutEvent() {}
        public PlayerLoggedOutEvent(EntityPlayer player) { this.player = player; }
    }
    public static class ItemCraftedEvent extends PlayerEvent {
        public ItemStack crafting;
        public legacybridge.v1122.net.minecraft.inventory.IInventory craftMatrix;
        protected ItemCraftedEvent() {}
        public ItemCraftedEvent(EntityPlayer player, ItemStack crafting, legacybridge.v1122.net.minecraft.inventory.IInventory craftMatrix) {
            this.player = player; this.crafting = crafting; this.craftMatrix = craftMatrix;
        }
    }
    public static class PlayerChangedDimensionEvent extends PlayerEvent {
        public final int fromDim;
        public final int toDim;
        protected PlayerChangedDimensionEvent() { fromDim = 0; toDim = 0; }
        public PlayerChangedDimensionEvent(EntityPlayer player, int fromDim, int toDim) { this.player = player; this.fromDim = fromDim; this.toDim = toDim; }
    }
    public static class PlayerRespawnEvent extends PlayerEvent {
        private boolean endConquered;
        protected PlayerRespawnEvent() {}
        public PlayerRespawnEvent(EntityPlayer player, boolean endConquered) { this.player = player; this.endConquered = endConquered; }
        public boolean isEndConquered() { return endConquered; }
    }
    public static class ItemSmeltedEvent extends PlayerEvent {
        public ItemStack smelting;
        protected ItemSmeltedEvent() {}
    }
}
