package legacybridge.v1122.net.minecraft.entity.boss;

public class EntityWither extends legacybridge.v1122.net.minecraft.entity.monster.EntityMob implements legacybridge.v1122.net.minecraft.entity.IRangedAttackMob {
    public EntityWither(legacybridge.v1122.net.minecraft.world.World p0) {
        super(p0);
        func_70105_a(0.9F, 3.5F);
        field_70178_ae = true;
    }
    protected EntityWither() {}
    /** getCreatureAttribute */
    @Override public legacybridge.v1122.net.minecraft.entity.EnumCreatureAttribute func_70668_bt() { return legacybridge.v1122.net.minecraft.entity.EnumCreatureAttribute.UNDEAD; }
}
