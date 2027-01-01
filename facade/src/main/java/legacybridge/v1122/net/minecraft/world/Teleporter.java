package legacybridge.v1122.net.minecraft.world;

import legacybridge.v1122.net.minecraft.entity.Entity;

public class Teleporter implements legacybridge.v1122.net.minecraftforge.common.util.ITeleporter {
    public WorldServer field_85192_a; // world
    public java.util.Random field_77187_a; // random
    public Teleporter(WorldServer p0) {
        field_85192_a = p0;
        field_77187_a = new java.util.Random(p0 == null ? 0L : p0.func_72905_C());
    }
    /** Forge 1.12.2's placeEntity: placeInPortal (mods override that). */
    @Override public void placeEntity(World world, Entity entity, float yaw) { func_180266_a(entity, yaw); }
    @Override public boolean isVanilla() { return getClass() == Teleporter.class; }
    /** placeInPortal: an existing portal, else a new one (1.12.2). shortcut: placeInExistingPortal/makePortal are still stubs here (no vanilla nether portals); mods override them. */
    public void func_180266_a(Entity p0, float p1) {
        if (!func_180620_b(p0, p1)) { func_85188_a(p0); func_180620_b(p0, p1); }
    }
    public boolean func_180620_b(Entity p0, float p1) {
        legacybridge.facade.Stub.hit("Teleporter.func_180620_b(Lnet/minecraft/entity/Entity;F)Z");
        return false;
    }
    public boolean func_85188_a(Entity p0) {
        legacybridge.facade.Stub.hit("Teleporter.func_85188_a(Lnet/minecraft/entity/Entity;)Z");
        return false;
    }
    protected Teleporter() {}
}
