package legacybridge.v1122.net.minecraft.entity.monster;

public abstract class EntityGolem extends legacybridge.v1122.net.minecraft.entity.EntityCreature implements legacybridge.v1122.net.minecraft.entity.passive.IAnimals {
    /** canDespawn */
    @Override protected boolean func_70692_ba() { return false; }
    public EntityGolem(legacybridge.v1122.net.minecraft.world.World p0) {
        super(p0);
    }
    protected EntityGolem() {}
}
