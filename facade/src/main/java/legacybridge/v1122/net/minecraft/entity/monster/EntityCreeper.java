package legacybridge.v1122.net.minecraft.entity.monster;

public class EntityCreeper extends EntityMob {
    protected EntityCreeper() {}
    public EntityCreeper(legacybridge.v1122.net.minecraft.world.World world) { super(world); }
    /** POWERED and explosionRadius: private in 1.12.2, but mods reach them by name (OpenBlocks' dummy creepers) */
    private static final legacybridge.v1122.net.minecraft.network.datasync.DataParameter field_184714_b = legacybridge.v1122.net.minecraft.network.datasync.EntityDataManager.func_187226_a(EntityCreeper.class, legacybridge.v1122.net.minecraft.network.datasync.DataSerializers.field_187198_h);
    public int field_82226_g = 3;
    /** getPowered */
    public boolean func_70830_n() { return Boolean.TRUE.equals(func_184212_Q().func_187225_a(field_184714_b)); }
    public void legacyBridgePowered(boolean powered) { func_184212_Q().func_187227_b(field_184714_b, powered); }
    /** writeEntityToNBT: charged, as 1.12.2 (Thaumcraft tells a charged creeper by it) */
    @Override public void func_70014_b(legacybridge.v1122.net.minecraft.nbt.NBTTagCompound nbt) { super.func_70014_b(nbt); if (func_70830_n()) nbt.func_74757_a("powered", true); nbt.func_74774_a("ExplosionRadius", (byte) field_82226_g); }
}
