// GENERATED STUB by tools/stubgen from the 1.12.2 API surface used by the target mods.
// Edit freely: stubgen never overwrites an existing file. Unimplemented members call Stub.hit(...).
package legacybridge.v1122.net.minecraft.network.play.client;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class CPacketPlayerDigging implements legacybridge.v1122.net.minecraft.network.Packet {
    public CPacketPlayerDigging(legacybridge.v1122.net.minecraft.network.play.client.CPacketPlayerDigging.Action p0, legacybridge.v1122.net.minecraft.util.math.BlockPos p1, legacybridge.v1122.net.minecraft.util.EnumFacing p2) {
        legacybridge.facade.Stub.hit("CPacketPlayerDigging.<init>(Lnet/minecraft/network/play/client/CPacketPlayerDigging$Action;Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/util/EnumFacing;)V");
    }
    protected CPacketPlayerDigging() {}

    public enum Action {
        START_DESTROY_BLOCK, ABORT_DESTROY_BLOCK, STOP_DESTROY_BLOCK, DROP_ALL_ITEMS, DROP_ITEM, RELEASE_USE_ITEM, SWAP_HELD_ITEMS;
    }
}
