// Started as a GENERATED STUB (tools/stubgen); partly hand-implemented.
package legacybridge.v1122.net.minecraftforge.fml.common;

import legacybridge.facade.backend.Backend;
import legacybridge.v1122.net.minecraftforge.fml.relauncher.Side;
import java.io.File;
import legacybridge.v1122.net.minecraft.network.NetworkManager;
import legacybridge.v1122.net.minecraftforge.common.MinecraftForge;
import legacybridge.v1122.net.minecraftforge.common.util.CompoundDataFixer;

public class FMLCommonHandler {
    private static final FMLCommonHandler INSTANCE = new FMLCommonHandler();

    public static FMLCommonHandler instance() {
        return INSTANCE;
    }

    /** Physical side, as in 1.12.2: CLIENT whenever the game window exists (even on the integrated server thread). */
    /** getModName: the loaders, which mods look through for server software such as Cauldron */
    public String getModName() { return "fml,forge"; }
    public Side getSide() {
        return Backend.Holder.get().isPhysicalClient() ? Side.CLIENT : Side.SERVER;
    }

    /** Logical side of the calling thread, as in 1.12.2: SERVER on the server thread, otherwise CLIENT. */
    public Side getEffectiveSide() {
        Backend b = Backend.Holder.get();
        if (!b.isPhysicalClient()) return Side.SERVER;
        return b.isServerThread() ? Side.SERVER : Side.CLIENT;
    }

    public legacybridge.v1122.net.minecraft.server.MinecraftServer getMinecraftServerInstance() {
        return legacybridge.facade.world.BridgedWorld.server();
    }

    protected FMLCommonHandler() {}
    /** getSavesDirectory: the client's saves folder, or the server's own folder (where its world is), as Forge */
    public File getSavesDirectory() {
        File game = Backend.Holder.get().configDir().toAbsolutePath().getParent().toFile();
        return getSide() == Side.CLIENT ? new File(game, "saves") : game;
    }
    // shortcut: crash-report extras are dropped; add them to the modern crash report if a mod needs them
    public void registerCrashCallable(ICrashCallable p0) { }
    public void firePlayerCraftingEvent(legacybridge.v1122.net.minecraft.entity.player.EntityPlayer p0, legacybridge.v1122.net.minecraft.item.ItemStack p1, legacybridge.v1122.net.minecraft.inventory.IInventory p2) {
        MinecraftForge.EVENT_BUS.post(new legacybridge.v1122.net.minecraftforge.fml.common.gameevent.PlayerEvent.ItemCraftedEvent(p0, p1, p2)); // FML events share Forge's bus in 1.12.2
    }
    public legacybridge.v1122.net.minecraft.util.IThreadListener getWorldThread(legacybridge.v1122.net.minecraft.network.INetHandler p0) {
        // the thread that handles packets for this side: the server's for a server-side handler, else the client's (when this is the client); shortcut: a dedicated server has only the first
        if (p0 instanceof legacybridge.v1122.net.minecraft.network.NetHandlerPlayServer || !Backend.Holder.get().isPhysicalClient()) return legacybridge.facade.world.BridgedWorld.server();
        return legacybridge.v1122.net.minecraft.client.Minecraft.func_71410_x();
    }
    public void showGuiScreen(Object p0) {
        if (p0 == null || p0 instanceof legacybridge.v1122.net.minecraft.client.gui.GuiScreen) legacybridge.v1122.net.minecraft.client.Minecraft.func_71410_x().func_147108_a((legacybridge.v1122.net.minecraft.client.gui.GuiScreen) p0);
    }
    private final CompoundDataFixer dataFixer = new CompoundDataFixer();
    public CompoundDataFixer getDataFixer() { return dataFixer; }
    public void firePlayerChangedDimensionEvent(legacybridge.v1122.net.minecraft.entity.player.EntityPlayer p0, int p1, int p2) {
        MinecraftForge.EVENT_BUS.post(new legacybridge.v1122.net.minecraftforge.fml.common.gameevent.PlayerEvent.PlayerChangedDimensionEvent(p0, p1, p2));
    }
    /** findContainerFor: by mod id or by the mod's main object */
    public ModContainer findContainerFor(Object p0) {
        var all = Loader.instance().getIndexedModList();
        if (p0 instanceof String id) return all.get(id);
        for (var c : all.values()) if (c.getMod() == p0) return c;
        return null;
    }
    public legacybridge.v1122.net.minecraftforge.fml.common.eventhandler.EventBus bus() {
        return MinecraftForge.EVENT_BUS; // 1.12.2: the FML bus was merged into Forge's
    }
    /** only asked for its handler, to find the client's thread (getWorldThread) */
    private final NetworkManager legacyBridgeClientNetwork = new NetworkManager(legacybridge.v1122.net.minecraft.network.EnumPacketDirection.CLIENTBOUND) {};
    public NetworkManager getClientToServerNetworkManager() {
        return legacyBridgeClientNetwork;
    }
}
