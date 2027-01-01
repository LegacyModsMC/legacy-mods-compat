package legacybridge.v1122.net.minecraft.entity.item;

public class EntityFallingBlock extends legacybridge.v1122.net.minecraft.entity.Entity {
    public EntityFallingBlock(legacybridge.v1122.net.minecraft.world.World p0) {
        super(p0);
    }
    protected EntityFallingBlock() {}
    /** canBeCollidedWith */
    @Override public boolean func_70067_L() { return !field_70128_L; }
    public int field_145812_b;
}
