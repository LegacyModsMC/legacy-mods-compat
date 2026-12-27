package legacybridge.v1122.net.minecraftforge.event.entity;

/** Forge's join-world event: posted for players joining a server world (backend LegacyJoinWorld); BuildCraft sends saved markers, Baubles/Thaumcraft sync player data. */
@SuppressWarnings({"all", "unchecked", "rawtypes"})
@legacybridge.v1122.net.minecraftforge.fml.common.eventhandler.Cancelable
public class EntityJoinWorldEvent extends legacybridge.v1122.net.minecraftforge.event.entity.EntityEvent {
    private final legacybridge.v1122.net.minecraft.world.World world;
    public EntityJoinWorldEvent(legacybridge.v1122.net.minecraft.entity.Entity entity, legacybridge.v1122.net.minecraft.world.World world) { super(entity); this.world = world; }
    protected EntityJoinWorldEvent() { this(null, null); }
    public legacybridge.v1122.net.minecraft.world.World getWorld() { return world; }
}
