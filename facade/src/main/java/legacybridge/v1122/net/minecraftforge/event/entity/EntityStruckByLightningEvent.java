package legacybridge.v1122.net.minecraftforge.event.entity;

@legacybridge.v1122.net.minecraftforge.fml.common.eventhandler.Cancelable
public class EntityStruckByLightningEvent extends EntityEvent {
    public EntityStruckByLightningEvent(legacybridge.v1122.net.minecraft.entity.Entity entity) { super(entity); }
    protected EntityStruckByLightningEvent() {}
}
