package legacybridge.v1122.net.minecraftforge.fml.common.registry;

/**
 * Forge 1.12.2's EntityEntryBuilder. shortcut: build() registers the entity at once through EntityRegistry.registerModEntity
 * (as the mods' own old code did), so the returned entry only names it; spawn lists and eggs are accepted by no method yet.
 */
@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class EntityEntryBuilder {
    private Class cls;
    private legacybridge.v1122.net.minecraft.util.ResourceLocation id;
    private int networkId;
    private String name;
    private int range = 64, frequency = 3;
    private boolean velocity = true;

    public static EntityEntryBuilder create() { return new EntityEntryBuilder(); }
    public EntityEntryBuilder entity(Class cls) { this.cls = cls; return this; }
    public EntityEntryBuilder id(legacybridge.v1122.net.minecraft.util.ResourceLocation id, int networkId) { this.id = id; this.networkId = networkId; return this; }
    public EntityEntryBuilder name(String name) { this.name = name; return this; }
    public EntityEntryBuilder tracker(int range, int frequency, boolean velocity) { this.range = range; this.frequency = frequency; this.velocity = velocity; return this; }
    public EntityEntry build() {
        if (cls == null || id == null || name == null) throw new IllegalStateException("EntityEntryBuilder needs entity, id and name");
        EntityRegistry.registerModEntity(id, cls, name, networkId, null, range, frequency, velocity);
        EntityEntry e = new EntityEntry(cls, name);
        e.setRegistryName(id);
        return e;
    }
    protected EntityEntryBuilder() {}
}
