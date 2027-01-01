package legacybridge.v1122.net.minecraftforge.event.entity.living;

import legacybridge.v1122.net.minecraft.entity.EntityLivingBase;

public class LivingEvent extends legacybridge.v1122.net.minecraftforge.event.entity.EntityEvent {
    public EntityLivingBase getEntityLiving() { return (EntityLivingBase) getEntity(); }
    protected LivingEvent() {}
    public LivingEvent(EntityLivingBase entity) { super(entity); }
    public static class LivingJumpEvent extends LivingEvent {
        protected LivingJumpEvent() {}
        public LivingJumpEvent(EntityLivingBase entity) { super(entity); }
    }
    public static class LivingUpdateEvent extends LivingEvent {
        protected LivingUpdateEvent() {}
        /** Posted every tick for players (both sides) by the bridge, as 1.12.2's EntityLivingBase.onUpdate did. */
        public LivingUpdateEvent(EntityLivingBase entity) { super(entity); }
    }
}
