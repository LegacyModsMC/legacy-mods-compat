package legacybridge.v1122.net.minecraftforge.event.entity.living;

/** How many of a mob may appear as one group: with the result ALLOW the size set here counts. */
@legacybridge.v1122.net.minecraftforge.fml.common.eventhandler.Event.HasResult
@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class LivingPackSizeEvent extends legacybridge.v1122.net.minecraftforge.event.entity.living.LivingEvent {
    private int max;
    public LivingPackSizeEvent(legacybridge.v1122.net.minecraft.entity.EntityLivingBase entity) { super(entity); }
    public int getMaxPackSize() { return max; }
    public void setMaxPackSize(int size) { max = size; }
}
