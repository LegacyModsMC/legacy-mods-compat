// 1.12.2 ProjectileImpactEvent, posted by the bridge (LegacyInteract).
package legacybridge.v1122.net.minecraftforge.event.entity;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
@legacybridge.v1122.net.minecraftforge.fml.common.eventhandler.Cancelable
public class ProjectileImpactEvent extends legacybridge.v1122.net.minecraftforge.event.entity.EntityEvent {
    private legacybridge.v1122.net.minecraft.util.math.RayTraceResult ray;
    public ProjectileImpactEvent(legacybridge.v1122.net.minecraft.entity.Entity entity, legacybridge.v1122.net.minecraft.util.math.RayTraceResult ray) {
        super(entity);
        this.ray = ray;
    }
    protected ProjectileImpactEvent() {}
    public legacybridge.v1122.net.minecraft.util.math.RayTraceResult getRayTraceResult() { return ray; }
}
