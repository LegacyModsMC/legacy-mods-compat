package legacybridge.v1122.net.minecraft.entity;

/** shortcut: the server's entity tracker sends nothing (modern tracking does it); packets mods push through it (ProjectE's swing animation) are dropped, translate them if a mod needs one seen by other players. */
@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class EntityTracker {
    public static final EntityTracker INSTANCE = new EntityTracker();
    public void func_151247_a(legacybridge.v1122.net.minecraft.entity.Entity p0, legacybridge.v1122.net.minecraft.network.Packet p1) { }
    public void func_151248_b(legacybridge.v1122.net.minecraft.entity.Entity p0, legacybridge.v1122.net.minecraft.network.Packet p1) { }
    protected EntityTracker() {}
    // ---- added by tools/stubgen --merge
    public java.util.Set getTrackingPlayers(legacybridge.v1122.net.minecraft.entity.Entity p0) {
        // the other players who see it (Baubles sends them what it wears). shortcut: all within 128 blocks, not the server's own tracking list
        java.util.Set<Object> out = new java.util.HashSet<>(p0.field_70170_p.func_72872_a(legacybridge.v1122.net.minecraft.entity.player.EntityPlayer.class, p0.func_174813_aQ().func_186662_g(128)));
        out.remove(p0);
        return out;
    }
}
