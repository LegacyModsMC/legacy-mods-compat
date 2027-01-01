package legacybridge.v1122.net.minecraft.entity.item;

public class EntityEnderCrystal extends legacybridge.v1122.net.minecraft.entity.Entity {
    public EntityEnderCrystal(legacybridge.v1122.net.minecraft.world.World p0) {
        super(p0);
        func_70105_a(2.0F, 2.0F);
    }
    protected EntityEnderCrystal() {}
    /** canBeCollidedWith */
    @Override public boolean func_70067_L() { return !field_70128_L; }
}
