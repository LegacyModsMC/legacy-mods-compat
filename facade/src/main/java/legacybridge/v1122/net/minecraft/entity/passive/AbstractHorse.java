package legacybridge.v1122.net.minecraft.entity.passive;

public abstract class AbstractHorse extends EntityAnimal implements legacybridge.v1122.net.minecraft.inventory.IInventoryChangedListener, legacybridge.v1122.net.minecraft.entity.IJumpingMount {
    public AbstractHorse(legacybridge.v1122.net.minecraft.world.World p0) {
        super(p0);
        func_70105_a(1.39648F, 1.6F);
    }
    protected AbstractHorse() {}
}
