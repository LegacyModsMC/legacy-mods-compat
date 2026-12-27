// Hand-written to 1.12.2 semantics (D21: mob AI).
package legacybridge.v1122.net.minecraft.entity.ai;

/** Wander, preferring land. shortcut: wanders like EntityAIWander (the navigator doesn't path through water anyway) */
@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class EntityAIWanderAvoidWater extends EntityAIWander {
    protected final float field_190865_h; // probability
    public EntityAIWanderAvoidWater(legacybridge.v1122.net.minecraft.entity.EntityCreature creature, double speed) { this(creature, speed, 0.001F); }
    public EntityAIWanderAvoidWater(legacybridge.v1122.net.minecraft.entity.EntityCreature creature, double speed, float probability) { super(creature, speed); field_190865_h = probability; }
}
