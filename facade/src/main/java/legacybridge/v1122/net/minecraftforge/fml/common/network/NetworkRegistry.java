// Started as a GENERATED STUB (tools/stubgen); channel + GUI-handler registration hand-implemented.
package legacybridge.v1122.net.minecraftforge.fml.common.network;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public enum NetworkRegistry {
    INSTANCE;

    private final Map<String, FMLEventChannel> channels = new ConcurrentHashMap<>();
    private final Map<Object, IGuiHandler> guiHandlers = new ConcurrentHashMap<>();

    /** As in 1.12.2: channel names are at most 20 chars and unique; duplicates are an error. */
    public FMLEventChannel newEventDrivenChannel(java.lang.String p0) {
        if (p0 == null || p0.isEmpty() || p0.length() > 20)
            throw new RuntimeException("Channel name is invalid: " + p0);
        FMLEventChannel ch = new FMLEventChannel(p0);
        if (channels.putIfAbsent(p0, ch) != null) throw new RuntimeException("That channel is already registered: " + p0);
        return ch;
    }

    /** 1.12.2 keys GUI handlers by the mod object (the @Mod instance). */
    public void registerGuiHandler(java.lang.Object p0, IGuiHandler p1) {
        // Forge also takes the mod id here (the Aether registers "aether_legacy" and opens with its mod object): the handler is the mod's
        var container = p0 instanceof String ? legacybridge.v1122.net.minecraftforge.fml.common.FMLCommonHandler.instance().findContainerFor(p0) : null;
        Object mod = container != null && container.getMod() != null ? container.getMod() : java.util.Objects.requireNonNull(p0, "mod");
        guiHandlers.put(mod, java.util.Objects.requireNonNull(p1, "handler"));
    }

    // ---- Legacy Mods Compat accessors (used by Tier 3; not part of the 1.12.2 API)

    public Map<String, FMLEventChannel> channels() { return java.util.Collections.unmodifiableMap(channels); }

    public IGuiHandler guiHandlerFor(Object mod) { return guiHandlers.get(guiKey(mod)); }

    /** FML takes the mod's instance or its mod id (the Aether registers by id and opens by instance). */
    private Object guiKey(Object mod) {
        if (guiHandlers.containsKey(mod)) return mod;
        var a = mod.getClass().getAnnotation(legacybridge.v1122.net.minecraftforge.fml.common.Mod.class);
        return a != null && guiHandlers.containsKey(a.modid()) ? a.modid() : mod;
    }

    /** What {@link #guiHandlerOfClass} takes for this mod's window. */
    public String guiName(Object mod) { return name(guiKey(mod)); }

    private static String name(Object key) { return key instanceof String s ? s : key.getClass().getName(); }

    /** The handler registered for the mod object of this class (how a server names a mod's window to its client: both have the same mods; the handler itself may differ, Thaumcraft's is its ClientProxy or ServerProxy), or null. */
    public IGuiHandler guiHandlerOfClass(String className) {
        for (var e : guiHandlers.entrySet()) if (name(e.getKey()).equals(className)) return e.getValue();
        return null;
    }

    /** Tests only. */
    public void resetForTests() { embedded.clear(); channels.clear(); guiHandlers.clear(); }
    // ---- added by tools/stubgen --merge
    /** newSimpleChannel: a channel of numbered messages (SimpleNetworkWrapper) */
    public legacybridge.v1122.net.minecraftforge.fml.common.network.simpleimpl.SimpleNetworkWrapper newSimpleChannel(java.lang.String name) {
        return new legacybridge.v1122.net.minecraftforge.fml.common.network.simpleimpl.SimpleNetworkWrapper(newEventDrivenChannel(name));
    }
    /** A place packets are sent around: players in that dimension within range of the point. */
    public static class TargetPoint {
        public final double x, y, z, range;
        public final int dimension;
        public TargetPoint(int dimension, double x, double y, double z, double range) { this.dimension = dimension; this.x = x; this.y = y; this.z = z; this.range = range; }
        protected TargetPoint() { this(0, 0, 0, 0, 0); }
    }
    // ---- added by tools/stubgen --merge
    public static io.netty.util.AttributeKey NET_HANDLER = io.netty.util.AttributeKey.valueOf("fml:netversion");
    /** 1.12.2 newChannel: one pipeline per side holding the mod's handlers; writes leave through the bridge's channel transport, arriving packets enter the receiving side's pipeline. */
    public java.util.EnumMap newChannel(java.lang.String p0, io.netty.channel.ChannelHandler[] p1) {
        FMLEventChannel transport = newEventDrivenChannel(p0);
        java.util.EnumMap<legacybridge.v1122.net.minecraftforge.fml.relauncher.Side, FMLEmbeddedChannel> out = new java.util.EnumMap<>(legacybridge.v1122.net.minecraftforge.fml.relauncher.Side.class);
        for (var side : legacybridge.v1122.net.minecraftforge.fml.relauncher.Side.values()) { var ch = new FMLEmbeddedChannel(p0, p1); ch.attr(CHANNEL_SOURCE).set(side); ch.attr(FML_CHANNEL).set(p0); out.put(side, ch); }
        transport.legacyBridgeRaw = (data, sender) -> out.get(sender == null ? legacybridge.v1122.net.minecraftforge.fml.relauncher.Side.CLIENT : legacybridge.v1122.net.minecraftforge.fml.relauncher.Side.SERVER).legacyBridgeReceive(data, sender);
        embedded.put(p0, out);
        return out;
    }
    // ---- added by tools/stubgen --merge
    public static io.netty.util.AttributeKey FML_CHANNEL = io.netty.util.AttributeKey.valueOf("fml:channelName");
    public static io.netty.util.AttributeKey CHANNEL_SOURCE = io.netty.util.AttributeKey.valueOf("fml:channelSource"); // the side a channel lives on (CodeChickenLib picks its handler by it)
    private final Map<String, java.util.EnumMap<legacybridge.v1122.net.minecraftforge.fml.relauncher.Side, FMLEmbeddedChannel>> embedded = new ConcurrentHashMap<>();
    /**
     * FML told each raw channel's server side when a client's connection was ready (CodeChickenLib's handshake handlers:
     * ForgeMultipart sends its part types then, without them the client can't read a single part).
     */
    public void legacyBridgeHandshake(legacybridge.v1122.net.minecraft.entity.player.EntityPlayerMP player) {
        for (var sides : embedded.values()) {
            var ch = sides.get(legacybridge.v1122.net.minecraftforge.fml.relauncher.Side.SERVER);
            ch.attr(FMLOutboundHandler.FML_MESSAGETARGETARGS).set(legacybridge.v1122.net.minecraftforge.fml.common.network.handshake.NetworkDispatcher.legacyBridgeFor(player));
            ch.pipeline().fireUserEventTriggered(new NetworkHandshakeEstablished());
            ch.attr(FMLOutboundHandler.FML_MESSAGETARGETARGS).set(null);
        }
    }
    public legacybridge.v1122.net.minecraftforge.fml.common.network.FMLEmbeddedChannel getChannel(java.lang.String p0, legacybridge.v1122.net.minecraftforge.fml.relauncher.Side p1) {
        var m = embedded.get(p0);
        return m == null ? null : m.get(p1);
    }
    public boolean hasChannel(java.lang.String p0, legacybridge.v1122.net.minecraftforge.fml.relauncher.Side p1) { return getChannel(p0, p1) != null; }
}
