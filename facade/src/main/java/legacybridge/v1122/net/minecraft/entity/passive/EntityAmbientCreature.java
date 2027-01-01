package legacybridge.v1122.net.minecraft.entity.passive;

public abstract class EntityAmbientCreature extends legacybridge.v1122.net.minecraft.entity.EntityLiving implements IAnimals {
    public EntityAmbientCreature(legacybridge.v1122.net.minecraft.world.World p0) {
        super(p0);
    }
    protected EntityAmbientCreature() {}
    /** canBeLeashedTo: never */
    @Override public boolean func_184652_a(legacybridge.v1122.net.minecraft.entity.player.EntityPlayer p0) { return false; }
}
