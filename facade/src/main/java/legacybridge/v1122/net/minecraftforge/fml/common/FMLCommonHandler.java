// Started as a GENERATED STUB (tools/stubgen); partly hand-implemented.
package legacybridge.v1122.net.minecraftforge.fml.common;

import legacybridge.facade.backend.Backend;
import legacybridge.v1122.net.minecraftforge.fml.relauncher.Side;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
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
    // ---- added by tools/stubgen --merge
    /** getSavesDirectory: the client's saves folder, or the server's own folder (where its world is), as Forge */
    public java.io.File getSavesDirectory() {
        java.io.File game = legacybridge.facade.backend.Backend.Holder.get().configDir().toAbsolutePath().getParent().toFile();
        return getSide() == legacybridge.v1122.net.minecraftforge.fml.relauncher.Side.CLIENT ? new java.io.File(game, "saves") : game;
    }
    // ---- added by tools/stubgen --merge
    // shortcut: crash-report extras are dropped; add them to the modern crash report if a mod needs them
    public void registerCrashCallable(legacybridge.v1122.net.minecraftforge.fml.common.ICrashCallable p0) { }
    public void firePlayerCraftingEvent(legacybridge.v1122.net.minecraft.entity.player.EntityPlayer p0, legacybridge.v1122.net.minecraft.item.ItemStack p1, legacybridge.v1122.net.minecraft.inventory.IInventory p2) {
        legacybridge.v1122.net.minecraftforge.common.MinecraftForge.EVENT_BUS.post(new legacybridge.v1122.net.minecraftforge.fml.common.gameevent.PlayerEvent.ItemCraftedEvent(p0, p1, p2)); // FML events share Forge's bus in 1.12.2
    }
    public void firePlayerSmeltedEvent(legacybridge.v1122.net.minecraft.entity.player.EntityPlayer p0, legacybridge.v1122.net.minecraft.item.ItemStack p1) {
        legacybridge.facade.Stub.hit("FMLCommonHandler.firePlayerSmeltedEvent(Lnet/minecraft/entity/player/EntityPlayer;Lnet/minecraft/item/ItemStack;)V");
    }
    public legacybridge.v1122.net.minecraft.util.IThreadListener getWorldThread(legacybridge.v1122.net.minecraft.network.INetHandler p0) {
        // the thread that handles packets for this side: the server's for a server-side handler, else the client's (when this is the client); shortcut: a dedicated server has only the first
        if (p0 instanceof legacybridge.v1122.net.minecraft.network.NetHandlerPlayServer || !Backend.Holder.get().isPhysicalClient()) return legacybridge.facade.world.BridgedWorld.server();
        return legacybridge.v1122.net.minecraft.client.Minecraft.func_71410_x();
    }
    // ---- added by tools/stubgen --merge
    public void showGuiScreen(java.lang.Object p0) {
        if (p0 == null || p0 instanceof legacybridge.v1122.net.minecraft.client.gui.GuiScreen) legacybridge.v1122.net.minecraft.client.Minecraft.func_71410_x().func_147108_a((legacybridge.v1122.net.minecraft.client.gui.GuiScreen) p0);
    }
    private final legacybridge.v1122.net.minecraftforge.common.util.CompoundDataFixer dataFixer = new legacybridge.v1122.net.minecraftforge.common.util.CompoundDataFixer();
    public legacybridge.v1122.net.minecraftforge.common.util.CompoundDataFixer getDataFixer() { return dataFixer; }
    // ---- added by tools/stubgen --merge
    public void firePlayerChangedDimensionEvent(legacybridge.v1122.net.minecraft.entity.player.EntityPlayer p0, int p1, int p2) {
        legacybridge.v1122.net.minecraftforge.common.MinecraftForge.EVENT_BUS.post(new legacybridge.v1122.net.minecraftforge.fml.common.gameevent.PlayerEvent.PlayerChangedDimensionEvent(p0, p1, p2));
    }
    public void exitJava(int p0, boolean p1) {
        legacybridge.facade.Stub.hit("FMLCommonHandler.exitJava(IZ)V");
    }
    // ---- added by tools/stubgen --merge
    public org.apache.logging.log4j.Logger getFMLLogger() {
        legacybridge.facade.Stub.hit("FMLCommonHandler.getFMLLogger()Lorg/apache/logging/log4j/Logger;");
        return null;
    }
    // ---- added by tools/stubgen --merge
    /** findContainerFor: by mod id or by the mod's main object */
    public legacybridge.v1122.net.minecraftforge.fml.common.ModContainer findContainerFor(java.lang.Object p0) {
        var all = Loader.instance().getIndexedModList();
        if (p0 instanceof String id) return all.get(id);
        for (var c : all.values()) if (c.getMod() == p0) return c;
        return null;
    }
    // ---- added by tools/stubgen --merge
    public legacybridge.v1122.net.minecraftforge.fml.common.eventhandler.EventBus bus() {
        return legacybridge.v1122.net.minecraftforge.common.MinecraftForge.EVENT_BUS; // 1.12.2: the FML bus was merged into Forge's
    }
    public java.util.List getBrandings(boolean p0) {
        legacybridge.facade.Stub.hit("FMLCommonHandler.getBrandings(Z)Ljava/util/List;");
        return null;
    }
    // ---- added by tools/stubgen --merge
    /** only asked for its handler, to find the client's thread (getWorldThread) */
    private final legacybridge.v1122.net.minecraft.network.NetworkManager legacyBridgeClientNetwork = new legacybridge.v1122.net.minecraft.network.NetworkManager(legacybridge.v1122.net.minecraft.network.EnumPacketDirection.CLIENTBOUND) {};
    public legacybridge.v1122.net.minecraft.network.NetworkManager getClientToServerNetworkManager() {
        return legacyBridgeClientNetwork;
    }
}
