package legacybridge.v1122.net.minecraft.network.play.client;

public class CPacketPlayerDigging implements legacybridge.v1122.net.minecraft.network.Packet {
    public CPacketPlayerDigging(CPacketPlayerDigging.Action p0, legacybridge.v1122.net.minecraft.util.math.BlockPos p1, legacybridge.v1122.net.minecraft.util.EnumFacing p2) {
        legacybridge.facade.Stub.hit("CPacketPlayerDigging.<init>(Lnet/minecraft/network/play/client/CPacketPlayerDigging$Action;Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/util/EnumFacing;)V");
    }
    public CPacketPlayerDigging() {}

    public enum Action {
        START_DESTROY_BLOCK, ABORT_DESTROY_BLOCK, STOP_DESTROY_BLOCK, DROP_ALL_ITEMS, DROP_ITEM, RELEASE_USE_ITEM, SWAP_HELD_ITEMS;
    }
}
