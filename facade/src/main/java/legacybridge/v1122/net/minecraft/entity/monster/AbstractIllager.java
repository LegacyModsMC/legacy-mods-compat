package legacybridge.v1122.net.minecraft.entity.monster;

public abstract class AbstractIllager extends EntityMob {
    public AbstractIllager(legacybridge.v1122.net.minecraft.world.World p0) {
        super(p0);
    }
    protected AbstractIllager() {}
    /** getCreatureAttribute */
    @Override public legacybridge.v1122.net.minecraft.entity.EnumCreatureAttribute func_70668_bt() { return legacybridge.v1122.net.minecraft.entity.EnumCreatureAttribute.ILLAGER; }
}
