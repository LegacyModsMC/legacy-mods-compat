package legacybridge.backend;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.neoforged.neoforge.server.ServerLifecycleHooks;

/**
 * Forge 1.12.2 network channels over one modern payload, legacybridge:channel = channel name + bytes (D20).
 * The receiving side hands the bytes to that channel's 1.12.2 listeners, on the main thread.
 */
final class LegacyNetwork {
    private LegacyNetwork() {}

    record Payload(String channel, byte[] data) implements CustomPacketPayload {
        static final Type<Payload> TYPE = new Type<>(Identifier.fromNamespaceAndPath("legacybridge", "channel"));
        static final StreamCodec<RegistryFriendlyByteBuf, Payload> CODEC = StreamCodec.composite(
                ByteBufCodecs.STRING_UTF8, Payload::channel, ByteBufCodecs.BYTE_ARRAY, Payload::data, Payload::new);
        @Override public Type<Payload> type() { return TYPE; }
    }

    static void register(RegisterPayloadHandlersEvent e) {
        e.registrar("1").optional().playBidirectional(Payload.TYPE, Payload.CODEC, LegacyNetwork::fromClient, LegacyNetwork::fromServer)
                .configurationToClient(Ids.TYPE, Ids.CODEC, (ids, context) -> ids.use());
    }

    /** The server's numeric ids of blocks, items and the rest, sent before a client joins: 1.12.2 mods send stacks and states by number. */
    record Ids(java.util.Map<String, java.util.List<String>> names) implements CustomPacketPayload {
        static final Type<Ids> TYPE = new Type<>(Identifier.fromNamespaceAndPath("legacybridge", "ids"));
        static final StreamCodec<net.minecraft.network.FriendlyByteBuf, Ids> CODEC = StreamCodec.composite(
                ByteBufCodecs.map(java.util.HashMap::new, ByteBufCodecs.STRING_UTF8, ByteBufCodecs.STRING_UTF8.apply(ByteBufCodecs.list())), Ids::names, Ids::new);
        @Override public Type<Ids> type() { return TYPE; }

        private static java.util.List<legacybridge.facade.registry.LegacyRegistry<?>> registries() {
            var all = legacybridge.v1122.net.minecraftforge.fml.common.registry.ForgeRegistries.inEventOrder();
            all.removeIf(r -> r == legacybridge.v1122.net.minecraftforge.fml.common.registry.ForgeRegistries.RECIPES); // thousands, never sent by number
            return all;
        }
        static Ids ours() {
            var names = new java.util.HashMap<String, java.util.List<String>>();
            for (var r : registries()) names.put(r.registryName(), r.idNames());
            return new Ids(names);
        }
        void use() {
            int all = 0;
            for (var r : registries()) {
                var theirs = names.get(r.registryName());
                int moved = theirs == null ? 0 : r.useIds(theirs);
                if (moved > 0) LegacyBridgeMod.LOG.info("{}: {} numeric ids changed to the world's", r.registryName(), moved);
                all += moved;
            }
            if (all > 0) legacybridge.v1122.net.minecraftforge.oredict.OreDictionary.rebakeMap(); // it looks items up by number
        }

        static java.nio.file.Path file(net.minecraft.server.MinecraftServer server) {
            return server.getWorldPath(net.minecraft.world.level.storage.LevelResource.ROOT).resolve("data").resolve("legacybridge").resolve("ids.json");
        }
        /** Before the levels load: the world's own numbers (mods save them: a Logistics Pipes pipe is one), then the mods new to it, saved again. */
        static void ofWorld(net.minecraft.server.MinecraftServer server) {
            var file = file(server);
            var gson = new com.google.gson.Gson();
            try {
                if (java.nio.file.Files.exists(file)) {
                    try {
                        new Ids(gson.fromJson(java.nio.file.Files.readString(file), new com.google.gson.reflect.TypeToken<java.util.Map<String, java.util.List<String>>>() {}.getType())).use();
                    } catch (RuntimeException | java.nio.charset.CharacterCodingException e) {
                        LegacyBridgeMod.LOG.error("{} can't be read; kept as ids.json.broken. Things mods saved by number may be wrong", file, e);
                        java.nio.file.Files.move(file, file.resolveSibling("ids.json.broken"), java.nio.file.StandardCopyOption.REPLACE_EXISTING);
                    }
                }
                java.nio.file.Files.createDirectories(file.getParent());
                var tmp = file.resolveSibling("ids.json.tmp");
                java.nio.file.Files.writeString(tmp, gson.toJson(ours().names()));
                java.nio.file.Files.move(tmp, file, java.nio.file.StandardCopyOption.REPLACE_EXISTING, java.nio.file.StandardCopyOption.ATOMIC_MOVE);
            } catch (java.io.IOException e) { LegacyBridgeMod.LOG.error("The world's numeric ids could not be kept in {}", file, e); }
        }
    }

    /** Sends {@link Ids} while a client connects. Not to the player of this very game: one set of registries. */
    record SendIds(net.minecraft.network.protocol.configuration.ServerConfigurationPacketListener listener) implements net.neoforged.neoforge.network.configuration.ICustomConfigurationTask {
        static final Type TYPE = new Type(Identifier.fromNamespaceAndPath("legacybridge", "ids"));
        @Override public void run(java.util.function.Consumer<CustomPacketPayload> sender) {
            if (!listener.getConnection().isMemoryConnection() && listener.hasChannel(Ids.TYPE)) sender.accept(Ids.ours());
            listener.finishCurrentTask(TYPE);
        }
        @Override public Type type() { return TYPE; }
    }

    private static legacybridge.v1122.net.minecraftforge.fml.common.network.FMLEventChannel channel(Payload p) {
        var ch = legacybridge.v1122.net.minecraftforge.fml.common.network.NetworkRegistry.INSTANCE.channels().get(p.channel());
        if (ch == null) LegacyBridgeMod.LOG.debug("legacy packet for unknown channel {}", p.channel());
        return ch;
    }

    /** A JEI 4 recipe transfer (the bridge's own channel name; legacy channels can't contain '|'). */
    static final String JEI_TRANSFER = "legacybridge|jei_transfer";

    static byte[] encode(legacybridge.v1122.mezz.jei.network.packets.PacketRecipeTransfer t) {
        var bytes = new java.io.ByteArrayOutputStream();
        try (var out = new java.io.DataOutputStream(bytes)) {
            out.writeInt(t.recipeMap.size());
            for (var e : t.recipeMap.entrySet()) { out.writeInt(e.getKey()); out.writeInt(e.getValue()); }
            for (var list : java.util.List.of(t.craftingSlots, t.inventorySlots)) { out.writeInt(list.size()); for (int i : list) out.writeInt(i); }
            out.writeBoolean(t.maxTransfer);
            out.writeBoolean(t.requireCompleteSets);
        } catch (java.io.IOException e) { throw new java.io.UncheckedIOException(e); }
        return bytes.toByteArray();
    }

    static legacybridge.v1122.mezz.jei.network.packets.PacketRecipeTransfer decode(byte[] data) throws java.io.IOException {
        try (var in = new java.io.DataInputStream(new java.io.ByteArrayInputStream(data))) {
            int n = in.readInt();
            if (n < 0 || n > 256) throw new java.io.IOException("bad recipe map size " + n);
            var map = new java.util.HashMap<Integer, Integer>();
            for (int i = 0; i < n; i++) map.put(in.readInt(), in.readInt());
            var lists = new java.util.ArrayList<java.util.List<Integer>>();
            for (int l = 0; l < 2; l++) {
                int m = in.readInt();
                if (m < 0 || m > 512) throw new java.io.IOException("bad slot list size " + m);
                var list = new java.util.ArrayList<Integer>();
                for (int i = 0; i < m; i++) list.add(in.readInt());
                lists.add(list);
            }
            return new legacybridge.v1122.mezz.jei.network.packets.PacketRecipeTransfer(map, lists.get(0), lists.get(1), in.readBoolean(), in.readBoolean());
        }
    }

    /** Server: the transfer in the player's open legacy container, with the inventory synced around it. */
    private static void jeiTransfer(ServerPlayer sp, byte[] data) {
        try {
            var t = decode(data);
            var lp = LegacyMenus.player(sp);
            if (lp.field_71070_bA == null || lp.field_71070_bA == lp.field_71069_bz) return; // no legacy window open
            var before = LegacyMenus.syncInventory(sp, lp);
            try {
                t.apply(lp);
                LegacyMenus.applyInventory(sp, lp, before, -1);
            } finally { LegacyMenus.close(lp, before); }
        } catch (java.io.IOException | RuntimeException e) {
            LegacyBridgeMod.LOG.warn("JEI recipe transfer from {} failed", sp.getName().getString(), e);
        }
    }

    /** Server side: from a player's client. */
    private static void fromClient(Payload p, IPayloadContext ctx) {
        if (JEI_TRANSFER.equals(p.channel())) { if (ctx.player() instanceof ServerPlayer sp) jeiTransfer(sp, p.data()); return; }
        var ch = channel(p);
        if (ch == null || !(ctx.player() instanceof ServerPlayer sp)) return;
        LegacyBridgeMod.LOG.debug("legacy packet on {} from {}: {} bytes", p.channel(), sp.getName().getString(), p.data().length);
        try {
            var lp = LegacyMenus.player(sp);
            // what the handler does to held or worn stacks goes back to the real items (Portal Gun's first shot tags the gun with its portal pair)
            LegacyPlayerTick.withWriteBack(sp.level().getServer(), () -> {
                var before = LegacyMenus.syncInventory(sp, lp); // the sender's whole bag may be counted and changed (the Aether's Queen takes ten medals)
                try {
                    ch.legacyBridgeReceive(p.data(), lp);
                    LegacyMenus.applyInventory(sp, lp, before, -1);
                } finally { LegacyMenus.close(lp, before); }
            });
            // a window the handler asked for (Baubles' key press: PacketOpenBaublesInventory calls openGui)
            if (lp.legacyBridgeGui != null) LegacyMenus.openRequested(sp, lp, sp.blockPosition(), null, false);
        } catch (RuntimeException e) { LegacyBridgeMod.LOG.warn("legacy packet on {} from {} failed", p.channel(), sp.getName().getString(), e); }
    }

    /** Client side: from the server. The client's legacy world is Minecraft.world for the handlers. */
    private static void fromServer(Payload p, IPayloadContext ctx) {
        if (legacybridge.facade.world.BridgedPlayer.WINDOW_PROPERTY.equals(p.channel())) { if (p.data().length == 8) LegacyScreen.windowProperty(java.nio.ByteBuffer.wrap(p.data()).getInt(), java.nio.ByteBuffer.wrap(p.data()).getInt(4)); return; }
        if (legacybridge.v1122.net.minecraft.item.ItemMap.LAND.equals(p.channel())) {
            if (LegacyWorlds.get(ctx.player().level()) instanceof legacybridge.v1122.net.minecraft.client.multiplayer.WorldClient w) legacybridge.v1122.net.minecraft.item.ItemMap.legacyBridgeLand(p.data(), w);
            return;
        }
        var ch = channel(p);
        if (ch == null) return;
        var mc = legacybridge.v1122.net.minecraft.client.Minecraft.func_71410_x();
        if (LegacyWorlds.get(ctx.player().level()) instanceof legacybridge.v1122.net.minecraft.client.multiplayer.WorldClient w) {
            mc.field_71441_e = w;
            // the player made at login has no world until the next client tick; BuildCraft drops messages until it does (Land Mark lasers on rejoin)
            if (mc.field_71439_g != null) mc.field_71439_g.field_70170_p = w;
        }
        try { ch.legacyBridgeReceive(p.data(), null); }
        catch (RuntimeException e) { LegacyBridgeMod.LOG.warn("legacy packet on {} from the server failed", p.channel(), e); }
    }

    static void sendToClients(String channel, byte[] data, java.util.UUID player) {
        var server = ServerLifecycleHooks.getCurrentServer();
        if (server == null) return;
        Payload p = new Payload(channel, data);
        if (player == null) PacketDistributor.sendToAllPlayers(p);
        else {
            ServerPlayer sp = server.getPlayerList().getPlayer(player);
            if (sp != null) PacketDistributor.sendToPlayer(sp, p);
        }
    }

    /** To players in a 1.12.2 dimension, within range of a point (range < 0: all of them). */
    static void sendToClientsNear(String channel, byte[] data, int dimension, double x, double y, double z, double range) {
        var server = ServerLifecycleHooks.getCurrentServer();
        if (server == null) return;
        Payload p = new Payload(channel, data);
        for (var level : server.getAllLevels()) {
            if (LegacyWorlds.get(level).field_73011_w.getDimension() != dimension) continue;
            for (var sp : level.players())
                if (range < 0 || sp.distanceToSqr(x, y, z) <= range * range) PacketDistributor.sendToPlayer(sp, p);
        }
    }

    /** Separate class: ClientPacketDistributor exists only in the client. */
    static final class Client {
        /** Forge 1.12.2's ClientTickEvent each client tick (mods run their client work there), with Minecraft.world current. */
        static void tick(boolean start) {
            var level = net.minecraft.client.Minecraft.getInstance().level;
            var mc = legacybridge.v1122.net.minecraft.client.Minecraft.func_71410_x();
            mc.field_71441_e = level != null && LegacyWorlds.get(level) instanceof legacybridge.v1122.net.minecraft.client.multiplayer.WorldClient w ? w : null;
            mc.field_71438_f.field_72769_h = mc.field_71441_e;
            // Minecraft.player: mods read where the player is (IC2 fades its sounds by distance)
            var player = net.minecraft.client.Minecraft.getInstance().player;
            var lp = mc.field_71439_g;
            if (lp != null && player != null) {
                lp.field_70170_p = mc.field_71441_e;
                if (mc.field_71441_e != null && mc.field_71441_e.field_73011_w != null) lp.field_71093_bK = mc.field_71441_e.field_73011_w.getDimension(); // the Aether's Sun Altar and its music ask which world the player is in
                lp.field_70165_t = player.getX(); lp.field_70163_u = player.getY(); lp.field_70161_v = player.getZ();
                lp.field_70177_z = player.getYRot(); lp.field_70125_A = player.getXRot();
                lp.legacyBridgeEyeHeight = player.getEyeHeight();
            }
            legacybridge.v1122.net.minecraftforge.common.ForgeHooks.legacyBridgePost(new legacybridge.v1122.net.minecraftforge.fml.common.gameevent.TickEvent.ClientTickEvent(
                        start ? legacybridge.v1122.net.minecraftforge.fml.common.gameevent.TickEvent.Phase.START : legacybridge.v1122.net.minecraftforge.fml.common.gameevent.TickEvent.Phase.END));
            if (!start) LegacyPlayerLooks.tick(mc.field_71441_e);
            if (!start && level != null) LegacyBridgeBlockEntity.redrawNow(level);
        }

        static void chat(net.minecraft.network.chat.Component message, boolean actionBar) {
            runOnClient(() -> {
                var p = net.minecraft.client.Minecraft.getInstance().player;
                if (p == null) return;
                if (actionBar) p.sendOverlayMessage(message); else p.sendSystemMessage(message);
            });
        }

        static void uiClick() {
            runOnClient(() -> net.minecraft.client.Minecraft.getInstance().getSoundManager().play(net.minecraft.client.resources.sounds.SimpleSoundInstance.forUI(net.minecraft.sounds.SoundEvents.UI_BUTTON_CLICK, 1.0F)));
        }

        static net.minecraft.world.entity.Entity player() { return net.minecraft.client.Minecraft.getInstance().player; }

        static boolean isThread() { return net.minecraft.client.Minecraft.getInstance().isSameThread(); }
        static void runOnClient(Runnable task) {
            var mc = net.minecraft.client.Minecraft.getInstance();
            if (mc.isSameThread()) task.run(); else mc.execute(task);
        }
        static void sendToServer(String channel, byte[] data) { net.neoforged.neoforge.client.network.ClientPacketDistributor.sendToServer(new Payload(channel, data)); }
    }
}
