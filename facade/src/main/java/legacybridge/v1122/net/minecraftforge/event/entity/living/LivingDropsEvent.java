package legacybridge.v1122.net.minecraftforge.event.entity.living;

/** Forge's drops event: handlers add to, change and take from the list; what is left in it is dropped. */
@SuppressWarnings({"all", "unchecked", "rawtypes"})
@legacybridge.v1122.net.minecraftforge.fml.common.eventhandler.Cancelable
public class LivingDropsEvent extends legacybridge.v1122.net.minecraftforge.event.entity.living.LivingEvent {
    private legacybridge.v1122.net.minecraft.util.DamageSource source;
    private java.util.List drops;
    private int lootingLevel;
    private boolean recentlyHit;
    public LivingDropsEvent(legacybridge.v1122.net.minecraft.entity.EntityLivingBase entity, legacybridge.v1122.net.minecraft.util.DamageSource source, java.util.List drops, int lootingLevel, boolean recentlyHit) {
        super(entity); this.source = source; this.drops = drops; this.lootingLevel = lootingLevel; this.recentlyHit = recentlyHit;
    }
    protected LivingDropsEvent() {}
    public legacybridge.v1122.net.minecraft.util.DamageSource getSource() { return source; }
    public java.util.List getDrops() { return drops; }
    public int getLootingLevel() { return lootingLevel; }
    public boolean isRecentlyHit() { return recentlyHit; }
}
