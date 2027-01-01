package legacybridge.v1122.net.minecraftforge.event.entity.living;

import java.util.List;
import legacybridge.v1122.net.minecraft.util.DamageSource;

/** Forge's drops event: handlers add to, change and take from the list; what is left in it is dropped. */
@legacybridge.v1122.net.minecraftforge.fml.common.eventhandler.Cancelable
public class LivingDropsEvent extends LivingEvent {
    private DamageSource source;
    private List drops;
    private int lootingLevel;
    private boolean recentlyHit;
    public LivingDropsEvent(legacybridge.v1122.net.minecraft.entity.EntityLivingBase entity, DamageSource source, List drops, int lootingLevel, boolean recentlyHit) {
        super(entity); this.source = source; this.drops = drops; this.lootingLevel = lootingLevel; this.recentlyHit = recentlyHit;
    }
    protected LivingDropsEvent() {}
    public DamageSource getSource() { return source; }
    public List getDrops() { return drops; }
    public int getLootingLevel() { return lootingLevel; }
    public boolean isRecentlyHit() { return recentlyHit; }
}
