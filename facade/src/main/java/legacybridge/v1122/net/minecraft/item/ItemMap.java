// GENERATED STUB by tools/stubgen from the 1.12.2 API surface used by the target mods.
// Edit freely: stubgen never overwrites an existing file. Unimplemented members call Stub.hit(...).
package legacybridge.v1122.net.minecraft.item;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class ItemMap extends legacybridge.v1122.net.minecraft.item.ItemMapBase {
    protected ItemMap() { func_77627_a(true); }
    /** getMapData: the stack's, made new around the spawn point when there is none (server) */
    public legacybridge.v1122.net.minecraft.world.storage.MapData func_77873_a(legacybridge.v1122.net.minecraft.item.ItemStack stack, legacybridge.v1122.net.minecraft.world.World world) {
        String name = "map_" + stack.func_77960_j();
        var data = (legacybridge.v1122.net.minecraft.world.storage.MapData) world.func_72943_a(legacybridge.v1122.net.minecraft.world.storage.MapData.class, name);
        if (data != null || world.field_72995_K) return data;
        stack.func_77964_b(world.func_72841_b("map"));
        data = new legacybridge.v1122.net.minecraft.world.storage.MapData("map_" + stack.func_77960_j());
        data.field_76197_d = 3;
        data.func_176054_a(world.func_175694_M().func_177958_n(), world.func_175694_M().func_177952_p(), data.field_76197_d);
        data.field_76200_c = world.field_73011_w.getDimension();
        data.func_76185_a();
        world.func_72823_a(data.field_76190_i, data);
        return data;
    }
    /** The bridge's own channel for a map's land (legacy channel names can't contain '|'). */
    public static final String LAND = "legacybridge|map_land";
    /** onUpdate: held, the land around the holder is painted on it, and sent to them when it changed (and now and then: they may have joined since). */
    @Override public void func_77663_a(legacybridge.v1122.net.minecraft.item.ItemStack stack, legacybridge.v1122.net.minecraft.world.World world, legacybridge.v1122.net.minecraft.entity.Entity holder, int slot, boolean selected) {
        if (world.field_72995_K || !selected || !(holder instanceof legacybridge.facade.world.BridgedPlayer p)) return;
        var data = func_77873_a(stack, world);
        if (data == null || data.field_76200_c != p.field_71093_bK) return;
        var backend = legacybridge.facade.backend.Backend.Holder.get();
        boolean changed = backend.paintMap(p.legacyBridgeId(), data.field_76190_i, data.field_76201_a, data.field_76199_b, data.field_76197_d, data.field_76198_e);
        if (changed) data.func_76185_a(); // markDirty
        if (changed ? world.func_82737_E() % 10 != 0 : world.func_82737_E() % 40 != 0) return;
        byte[] name = data.field_76190_i.getBytes(java.nio.charset.StandardCharsets.UTF_8);
        backend.sendToClients(LAND, java.nio.ByteBuffer.allocate(1 + name.length + data.field_76198_e.length).put((byte) name.length).put(name).put(data.field_76198_e).array(), p.legacyBridgeId());
    }
    /** The client's side of the above. */
    public static void legacyBridgeLand(byte[] packet, legacybridge.v1122.net.minecraft.world.World world) {
        if (packet.length < 1 + (packet[0] & 255) + 16384) return;
        String name = new String(packet, 1, packet[0] & 255, java.nio.charset.StandardCharsets.UTF_8);
        var data = (legacybridge.v1122.net.minecraft.world.storage.MapData) world.func_72943_a(legacybridge.v1122.net.minecraft.world.storage.MapData.class, name);
        if (data == null) world.func_72823_a(name, data = new legacybridge.v1122.net.minecraft.world.storage.MapData(name));
        System.arraycopy(packet, 1 + (packet[0] & 255), data.field_76198_e, 0, 16384);
    }
    /** createMapDataPacket: none, see MapData */
    public legacybridge.v1122.net.minecraft.network.Packet func_150911_c(legacybridge.v1122.net.minecraft.item.ItemStack stack, legacybridge.v1122.net.minecraft.world.World world, legacybridge.v1122.net.minecraft.entity.player.EntityPlayer player) { return null; }
}
