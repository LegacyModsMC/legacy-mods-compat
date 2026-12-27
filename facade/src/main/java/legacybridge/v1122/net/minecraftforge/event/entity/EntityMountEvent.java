// GENERATED STUB by tools/stubgen from the 1.12.2 API surface used by the target mods.
// Edit freely: stubgen never overwrites an existing file. Unimplemented members call Stub.hit(...).
package legacybridge.v1122.net.minecraftforge.event.entity;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class EntityMountEvent extends legacybridge.v1122.net.minecraftforge.event.entity.EntityEvent {
    private legacybridge.v1122.net.minecraft.entity.Entity mounting, mounted;
    public legacybridge.v1122.net.minecraft.entity.Entity getEntityMounting() { return mounting; }
    public legacybridge.v1122.net.minecraft.entity.Entity getEntityBeingMounted() { return mounted; }
    public boolean isMounting() { return true; }
    protected EntityMountEvent() {}
    public EntityMountEvent(legacybridge.v1122.net.minecraft.entity.Entity mounting, legacybridge.v1122.net.minecraft.entity.Entity mounted) { super(mounting); this.mounting = mounting; this.mounted = mounted; }
}
