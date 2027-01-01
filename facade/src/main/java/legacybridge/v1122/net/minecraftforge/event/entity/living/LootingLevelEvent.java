// 1.12.2 LootingLevelEvent, posted by ForgeHooks.getLootingLevel.
package legacybridge.v1122.net.minecraftforge.event.entity.living;

import legacybridge.v1122.net.minecraft.util.DamageSource;

/** How much looting a kill counts as; handlers raise it (Tinkers' luck on a thrown tool). */
public class LootingLevelEvent extends LivingEvent {
    private DamageSource source;
    private int lootingLevel;
    public LootingLevelEvent(legacybridge.v1122.net.minecraft.entity.EntityLivingBase entity, DamageSource source, int lootingLevel) { super(entity); this.source = source; this.lootingLevel = lootingLevel; }
    public DamageSource getDamageSource() { return source; }
    public int getLootingLevel() { return lootingLevel; }
    public void setLootingLevel(int level) { lootingLevel = level; }
    protected LootingLevelEvent() {}
}
