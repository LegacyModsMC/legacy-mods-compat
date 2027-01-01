// 1.12.2 ProjectileImpactEvent, posted by the bridge (LegacyInteract).
package legacybridge.v1122.net.minecraftforge.event.entity;

import legacybridge.v1122.net.minecraft.util.math.RayTraceResult;

@legacybridge.v1122.net.minecraftforge.fml.common.eventhandler.Cancelable
public class ProjectileImpactEvent extends EntityEvent {
    private RayTraceResult ray;
    public ProjectileImpactEvent(legacybridge.v1122.net.minecraft.entity.Entity entity, RayTraceResult ray) {
        super(entity);
        this.ray = ray;
    }
    protected ProjectileImpactEvent() {}
    public RayTraceResult getRayTraceResult() { return ray; }
}
