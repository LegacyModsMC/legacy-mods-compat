package legacybridge.v1122.net.minecraftforge.event.entity.living;

/** Forge 1.12.2: using an item over time. shortcut: only Finish exists, no target mod listens to Start, Tick or Stop. */
@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class LivingEntityUseItemEvent extends LivingEvent {
    private legacybridge.v1122.net.minecraft.item.ItemStack item;
    private int duration;
    protected LivingEntityUseItemEvent() {}
    protected LivingEntityUseItemEvent(legacybridge.v1122.net.minecraft.entity.EntityLivingBase entity, legacybridge.v1122.net.minecraft.item.ItemStack item, int duration) { super(entity); this.item = item; this.duration = duration; }
    public legacybridge.v1122.net.minecraft.item.ItemStack getItem() { return item; }
    public int getDuration() { return duration; }
    public void setDuration(int duration) { this.duration = duration; }

    public static class Finish extends LivingEntityUseItemEvent {
        private legacybridge.v1122.net.minecraft.item.ItemStack result;
        protected Finish() {}
        public Finish(legacybridge.v1122.net.minecraft.entity.EntityLivingBase entity, legacybridge.v1122.net.minecraft.item.ItemStack item, int duration, legacybridge.v1122.net.minecraft.item.ItemStack result) { super(entity, item, duration); this.result = result; }
        public legacybridge.v1122.net.minecraft.item.ItemStack getResultStack() { return result; }
        public void setResultStack(legacybridge.v1122.net.minecraft.item.ItemStack result) { this.result = result; }
    }
}
