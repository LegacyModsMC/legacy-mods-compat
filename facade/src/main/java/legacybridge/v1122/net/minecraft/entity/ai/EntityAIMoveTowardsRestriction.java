// Started as a GENERATED STUB (tools/stubgen); hand-implemented to 1.12.2 semantics (D21/K26: mob AI).
package legacybridge.v1122.net.minecraft.entity.ai;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class EntityAIMoveTowardsRestriction extends EntityAIBase {
    private final legacybridge.v1122.net.minecraft.entity.EntityCreature creature;
    private final double movementSpeed;
    private double x, y, z;
    public EntityAIMoveTowardsRestriction(legacybridge.v1122.net.minecraft.entity.EntityCreature creature, double speed) { this.creature = creature; movementSpeed = speed; func_75248_a(1); }
    protected EntityAIMoveTowardsRestriction() { this(null, 1.0); }
    @Override public boolean func_75250_a() {
        var home = creature.func_180486_cf();
        if (creature.func_180485_d(new legacybridge.v1122.net.minecraft.util.math.BlockPos(creature))) return false; // isWithinHomeDistanceCurrentPosition
        // shortcut: aim straight at the home block (1.12.2 picks a random point towards it)
        x = home.func_177958_n() + 0.5; y = home.func_177956_o(); z = home.func_177952_p() + 0.5;
        return true;
    }
    @Override public boolean func_75253_b() { return !creature.func_70661_as().func_75500_f(); }
    @Override public void func_75249_e() { creature.func_70661_as().func_75492_a(x, y, z, movementSpeed); }
}
