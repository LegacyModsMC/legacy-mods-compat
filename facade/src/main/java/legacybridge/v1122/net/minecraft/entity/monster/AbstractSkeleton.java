package legacybridge.v1122.net.minecraft.entity.monster;

public abstract class AbstractSkeleton extends EntityMob implements legacybridge.v1122.net.minecraft.entity.IRangedAttackMob {
    public AbstractSkeleton(legacybridge.v1122.net.minecraft.world.World p0) {
        super(p0);
        func_70105_a(0.6F, 1.99F);
    }
    protected AbstractSkeleton() {}
    /** getCreatureAttribute */
    @Override public legacybridge.v1122.net.minecraft.entity.EnumCreatureAttribute func_70668_bt() { return legacybridge.v1122.net.minecraft.entity.EnumCreatureAttribute.UNDEAD; }
}
