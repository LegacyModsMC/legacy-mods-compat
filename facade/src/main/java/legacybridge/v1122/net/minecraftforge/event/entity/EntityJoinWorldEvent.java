package legacybridge.v1122.net.minecraftforge.event.entity;

import legacybridge.v1122.net.minecraft.world.World;

/** Forge's join-world event: posted for players joining a server world (backend LegacyJoinWorld); BuildCraft sends saved markers, Baubles/Thaumcraft sync player data. */
@legacybridge.v1122.net.minecraftforge.fml.common.eventhandler.Cancelable
public class EntityJoinWorldEvent extends EntityEvent {
    private final World world;
    public EntityJoinWorldEvent(legacybridge.v1122.net.minecraft.entity.Entity entity, World world) { super(entity); this.world = world; }
    protected EntityJoinWorldEvent() { this(null, null); }
    public World getWorld() { return world; }
}
