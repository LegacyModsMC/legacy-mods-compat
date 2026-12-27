// GENERATED STUB by tools/stubgen from the 1.12.2 API surface used by the target mods.
// Edit freely: stubgen never overwrites an existing file. Unimplemented members call Stub.hit(...).
package legacybridge.v1122.net.minecraftforge.event.entity.living;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class LivingEvent extends legacybridge.v1122.net.minecraftforge.event.entity.EntityEvent {
    public legacybridge.v1122.net.minecraft.entity.EntityLivingBase getEntityLiving() { return (legacybridge.v1122.net.minecraft.entity.EntityLivingBase) getEntity(); }
    protected LivingEvent() {}
    public LivingEvent(legacybridge.v1122.net.minecraft.entity.EntityLivingBase entity) { super(entity); }
    // ---- added by tools/stubgen --merge
    public static class LivingJumpEvent extends legacybridge.v1122.net.minecraftforge.event.entity.living.LivingEvent {
        protected LivingJumpEvent() {}
        public LivingJumpEvent(legacybridge.v1122.net.minecraft.entity.EntityLivingBase entity) { super(entity); }
    }
    // ---- added by tools/stubgen --merge
    public static class LivingUpdateEvent extends legacybridge.v1122.net.minecraftforge.event.entity.living.LivingEvent {
        protected LivingUpdateEvent() {}
        /** Posted every tick for players (both sides) by the bridge, as 1.12.2's EntityLivingBase.onUpdate did. */
        public LivingUpdateEvent(legacybridge.v1122.net.minecraft.entity.EntityLivingBase entity) { super(entity); }
    }
}
