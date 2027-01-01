package legacybridge.v1122.net.minecraftforge.event.entity.living;

import legacybridge.v1122.net.minecraft.item.ItemStack;

/** Forge 1.12.2: using an item over time. shortcut: only Finish exists, no target mod listens to Start, Tick or Stop. */
public class LivingEntityUseItemEvent extends LivingEvent {
    private ItemStack item;
    private int duration;
    protected LivingEntityUseItemEvent() {}
    protected LivingEntityUseItemEvent(legacybridge.v1122.net.minecraft.entity.EntityLivingBase entity, ItemStack item, int duration) { super(entity); this.item = item; this.duration = duration; }
    public ItemStack getItem() { return item; }
    public int getDuration() { return duration; }
    public void setDuration(int duration) { this.duration = duration; }

    public static class Finish extends LivingEntityUseItemEvent {
        private ItemStack result;
        protected Finish() {}
        public Finish(legacybridge.v1122.net.minecraft.entity.EntityLivingBase entity, ItemStack item, int duration, ItemStack result) { super(entity, item, duration); this.result = result; }
        public ItemStack getResultStack() { return result; }
        public void setResultStack(ItemStack result) { this.result = result; }
    }
}
