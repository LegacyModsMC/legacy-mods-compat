package legacybridge.v1122.mezz.jei.startup;

/** JEI 4.x's proxy: a packet to the server goes through the bridge's network (recipe transfers). */
public class ProxyCommon {
    public void sendPacketToServer(legacybridge.v1122.mezz.jei.network.packets.PacketJei packet) {
        if (packet instanceof legacybridge.v1122.mezz.jei.network.packets.PacketRecipeTransfer t) legacybridge.facade.backend.Backend.Holder.get().jeiRecipeTransfer(t);
    }
}
