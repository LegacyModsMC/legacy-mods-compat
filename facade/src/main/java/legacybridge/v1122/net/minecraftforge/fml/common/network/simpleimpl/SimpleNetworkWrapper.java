// GENERATED STUB by tools/stubgen from the 1.12.2 API surface used by the target mods.
// Edit freely: stubgen never overwrites an existing file. Unimplemented members call Stub.hit(...).
package legacybridge.v1122.net.minecraftforge.fml.common.network.simpleimpl;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class SimpleNetworkWrapper {
    // 1.12.2's SimpleNetworkWrapper on the bridge's channel transport (D20 network): a message is its
    // discriminator byte followed by what its toBytes wrote; the handler registered for that side gets it
    private final legacybridge.v1122.net.minecraftforge.fml.common.network.FMLEventChannel channel;
    private final java.util.Map<Integer, Class> types = new java.util.concurrent.ConcurrentHashMap<>();
    private final java.util.Map<Class, Integer> ids = new java.util.concurrent.ConcurrentHashMap<>();
    private final java.util.Map<String, legacybridge.v1122.net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler> handlers = new java.util.concurrent.ConcurrentHashMap<>(); // "id/SIDE"

    public SimpleNetworkWrapper(legacybridge.v1122.net.minecraftforge.fml.common.network.FMLEventChannel channel) {
        this.channel = channel;
        channel.legacyBridgeRaw = this::receive;
    }
    protected SimpleNetworkWrapper() { this.channel = null; }

    /** registerMessage: messages of that class, with that number, are handled on that side by the handler */
    public void registerMessage(legacybridge.v1122.net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler handler, java.lang.Class type, int id, legacybridge.v1122.net.minecraftforge.fml.relauncher.Side side) {
        types.put(id & 255, type);
        ids.put(type, id & 255);
        handlers.put((id & 255) + "/" + side, handler);
        handlers.put(type.getName() + "/" + side, handler); // Forge picks the handler by message class and side, not by number: Mantle registers one class twice (client id n, server id n+1) and the server sends n+1
    }
    /** registerMessage with the handler's class (made with its no-argument constructor) */
    public void registerMessage(java.lang.Class handlerClass, java.lang.Class type, int id, legacybridge.v1122.net.minecraftforge.fml.relauncher.Side side) {
        try {
            var c = handlerClass.getDeclaredConstructor();
            c.setAccessible(true);
            registerMessage((legacybridge.v1122.net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler) c.newInstance(), type, id, side);
        } catch (ReflectiveOperationException e) {
            throw new RuntimeException("can't make message handler " + handlerClass.getName(), e);
        }
    }

    public byte[] encode(legacybridge.v1122.net.minecraftforge.fml.common.network.simpleimpl.IMessage message) {
        Integer id = ids.get(message.getClass());
        if (id == null) throw new IllegalArgumentException("message type not registered on " + channel.channelName() + ": " + message.getClass().getName());
        var buf = io.netty.buffer.Unpooled.buffer();
        buf.writeByte(id);
        message.toBytes(buf);
        byte[] out = new byte[buf.readableBytes()];
        buf.readBytes(out);
        return out;
    }

    public void receive(byte[] data, legacybridge.v1122.net.minecraft.entity.player.EntityPlayerMP sender) {
        var buf = io.netty.buffer.Unpooled.wrappedBuffer(data);
        int id = buf.readUnsignedByte();
        var side = sender == null ? legacybridge.v1122.net.minecraftforge.fml.relauncher.Side.CLIENT : legacybridge.v1122.net.minecraftforge.fml.relauncher.Side.SERVER;
        Class type = types.get(id);
        var handler = handlers.get(id + "/" + side);
        if (handler == null && type != null) handler = handlers.get(type.getName() + "/" + side);
        if (handler == null || type == null) {
            org.apache.logging.log4j.LogManager.getLogger("LegacyBridge").warn("{}: no {} handler for message {}", channel.channelName(), side, id);
            return;
        }
        legacybridge.v1122.net.minecraftforge.fml.common.network.simpleimpl.IMessage message;
        try {
            var c = type.getDeclaredConstructor();
            c.setAccessible(true);
            message = (legacybridge.v1122.net.minecraftforge.fml.common.network.simpleimpl.IMessage) c.newInstance();
        } catch (ReflectiveOperationException e) {
            throw new RuntimeException("can't make message " + type.getName(), e);
        }
        message.fromBytes(buf);
        var reply = handler.onMessage(message, new legacybridge.v1122.net.minecraftforge.fml.common.network.simpleimpl.MessageContext(sender, side));
        if (reply != null) {
            if (sender == null) sendToServer(reply);
            else sendTo(reply, sender);
        }
    }

    private legacybridge.facade.backend.Backend b() { return legacybridge.facade.backend.Backend.Holder.get(); }
    /** getPacketFrom: the message as a vanilla packet (mods that hand it to a network manager themselves) */
    public legacybridge.v1122.net.minecraft.network.Packet func_150754_a(legacybridge.v1122.net.minecraftforge.fml.common.network.simpleimpl.IMessage message) { return null; }
    public void sendToAll(legacybridge.v1122.net.minecraftforge.fml.common.network.simpleimpl.IMessage message) { b().sendToClients(channel.channelName(), encode(message), null); }
    public void sendTo(legacybridge.v1122.net.minecraftforge.fml.common.network.simpleimpl.IMessage message, legacybridge.v1122.net.minecraft.entity.player.EntityPlayerMP player) {
        if (player instanceof legacybridge.facade.world.BridgedPlayer bp) b().sendToClients(channel.channelName(), encode(message), bp.legacyBridgeId());
    }
    public void sendToAllAround(legacybridge.v1122.net.minecraftforge.fml.common.network.simpleimpl.IMessage message, legacybridge.v1122.net.minecraftforge.fml.common.network.NetworkRegistry.TargetPoint p) { b().sendToClientsNear(channel.channelName(), encode(message), p.dimension, p.x, p.y, p.z, p.range); }
    public void sendToDimension(legacybridge.v1122.net.minecraftforge.fml.common.network.simpleimpl.IMessage message, int dimension) { b().sendToClientsNear(channel.channelName(), encode(message), dimension, 0, 0, 0, -1); }
    public void sendToServer(legacybridge.v1122.net.minecraftforge.fml.common.network.simpleimpl.IMessage message) { b().sendToServer(channel.channelName(), encode(message)); }
    // ---- added by tools/stubgen --merge
    public SimpleNetworkWrapper(java.lang.String name) { this(legacybridge.v1122.net.minecraftforge.fml.common.network.NetworkRegistry.INSTANCE.newEventDrivenChannel(name)); }
}
