package legacybridge.v1122.net.minecraft.client.multiplayer;

/** 1.12.2's client world: here the bridged copy of the client's level (D20), so Minecraft.world and instanceof checks hold. */
@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class WorldClient extends legacybridge.facade.world.BridgedWorld {
    public WorldClient(legacybridge.facade.backend.Backend.WorldAccess access) { super(access); }
    // ---- added by tools/stubgen --merge
    // ---- added by tools/stubgen --merge
    // ---- added by tools/stubgen --merge
    /** addEntityToWorld: one only this client has, under the id the mod's own packet gave */
    public void func_73027_a(int id, legacybridge.v1122.net.minecraft.entity.Entity e) { e.func_145769_d(id); func_72838_d(e); }
    /** removeEntityFromWorld */
    public legacybridge.v1122.net.minecraft.entity.Entity func_73028_b(int id) {
        var e = func_73045_a(id);
        if (e != null) e.func_70106_y();
        return e;
    }
    // ---- added by tools/stubgen --merge
    public void func_72882_A() {
        legacybridge.facade.Stub.hit("WorldClient.func_72882_A()V");
    }
}
