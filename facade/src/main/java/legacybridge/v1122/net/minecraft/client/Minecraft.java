// GENERATED STUB by tools/stubgen from the 1.12.2 API surface used by the target mods.
// Edit freely: stubgen never overwrites an existing file. Unimplemented members call Stub.hit(...).
package legacybridge.v1122.net.minecraft.client;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class Minecraft implements legacybridge.v1122.net.minecraft.util.IThreadListener, legacybridge.v1122.net.minecraft.profiler.ISnooperInfo {
    public legacybridge.v1122.net.minecraft.client.renderer.texture.TextureManager field_71446_o;
    public legacybridge.v1122.net.minecraft.client.multiplayer.PlayerControllerMP field_71442_b = new legacybridge.v1122.net.minecraft.client.multiplayer.PlayerControllerMP() {}; // playerController: iChunUtil calls it every frame with a two-handed item
    public int field_71443_c;
    public int field_71440_d;
    public legacybridge.v1122.net.minecraft.client.multiplayer.WorldClient field_71441_e;
    public legacybridge.v1122.net.minecraft.client.entity.EntityPlayerSP field_71439_g;
    public legacybridge.v1122.net.minecraft.client.particle.ParticleManager field_71452_i = new legacybridge.v1122.net.minecraft.client.particle.ParticleManager() {}; // effectRenderer: iChunUtil portals scan its lists every tick
    public legacybridge.v1122.net.minecraft.client.gui.FontRenderer field_71466_p;
    public legacybridge.v1122.net.minecraft.client.gui.GuiScreen field_71462_r;
    public legacybridge.v1122.net.minecraft.client.gui.GuiIngame field_71456_v = legacybridge.v1122.net.minecraft.client.gui.GuiIngame.LEGACY_BRIDGE; // ingameGUI; its chat doesn't show messages yet (text components are stubs)
    public legacybridge.v1122.net.minecraft.client.settings.GameSettings field_71474_y;
    public java.io.File field_71412_D;
    public boolean field_71415_G;
    public legacybridge.v1122.net.minecraft.profiler.Profiler field_71424_I;
    /** getFramebuffer. shortcut: a stand-in (no size, no stencil); give it the window size when a mod draws into it. */
    public legacybridge.v1122.net.minecraft.client.shader.Framebuffer func_147110_a() { return legacybridge.v1122.net.minecraft.client.shader.Framebuffer.LEGACY_BRIDGE_MAIN; }
    /** displayGuiScreen: null closes the open window; a window with slots waits for the server's menu, any other screen opens here */
    public void func_147108_a(legacybridge.v1122.net.minecraft.client.gui.GuiScreen p0) {
        if (p0 == null) { legacybridge.facade.backend.Backend.Holder.get().closeClientScreen(); return; }
        if (p0 instanceof legacybridge.v1122.net.minecraft.client.gui.inventory.GuiInventory) { legacybridge.facade.backend.Backend.Holder.get().openInventoryScreen(); return; }
        if (p0 instanceof legacybridge.v1122.net.minecraft.client.gui.inventory.GuiContainer) { legacyBridgePending = p0; return; } // a mod's own window (EnderStorage's packet): the server's menu opens next and takes it
        legacybridge.facade.backend.Backend.Holder.get().showClientScreen(p0);
    }
    /** The window a mod asked this client to show with displayGuiScreen, until the bridge's own menu screen picks it up. */
    public static volatile legacybridge.v1122.net.minecraft.client.gui.GuiScreen legacyBridgePending;
    public void func_71364_i() {
        legacybridge.facade.Stub.hit("Minecraft.func_71364_i()V");
    }
    /** isGuiEnabled */
    public static boolean func_71382_s() { return true; }
    /** isAmbientOcclusionEnabled: always, as code that asks shades its own corners */
    public static boolean func_71379_u() { return true; }
    private static Minecraft instance;
    /** getMinecraft: the client's legacy face (D17): textures, fonts and items draw into the window being drawn. */
    public static synchronized legacybridge.v1122.net.minecraft.client.Minecraft func_71410_x() {
        if (instance == null) {
            instance = new Minecraft();
            instance.field_71446_o = legacybridge.v1122.net.minecraft.client.renderer.texture.TextureManager.LEGACY_BRIDGE;
            instance.field_71466_p = legacybridge.v1122.net.minecraft.client.gui.FontRenderer.LEGACY_BRIDGE;
            instance.field_71443_c = 854;
            instance.field_71440_d = 480;
            instance.field_71439_g = legacybridge.v1122.net.minecraft.client.entity.EntityPlayerSP.legacyBridgeCreate();
            instance.field_71474_y = legacybridge.v1122.net.minecraft.client.settings.GameSettings.legacyBridgeCreate();
            var rm = new legacybridge.v1122.net.minecraft.client.resources.SimpleReloadableResourceManager();
            rm.func_110545_a(new legacybridge.facade.client.GameResourcePack());
            instance.field_110451_am = rm;
            instance.field_71424_I = new legacybridge.v1122.net.minecraft.profiler.Profiler(); // mcProfiler
        }
        return instance;
    }
    public legacybridge.v1122.net.minecraft.client.renderer.texture.TextureManager func_110434_K() { return field_71446_o; }
    public legacybridge.v1122.net.minecraft.client.resources.IReloadableResourceManager field_110451_am; // mcResourceManager (mods read the field)
    /** The game's client resources finished (re)loading (D20): language first, then every reload listener, as 1.12.2 did. */
    public synchronized void legacyBridgeResourcesReloaded() {
        // 1.12.2 (re)started its sound system with the resources and told mods (Forge's SoundLoadEvent)
        try { legacybridge.v1122.net.minecraftforge.common.MinecraftForge.EVENT_BUS.post(new legacybridge.v1122.net.minecraftforge.client.event.sound.SoundLoadEvent(legacybridge.v1122.net.minecraft.client.audio.SoundManager.LEGACY_BRIDGE)); }
        catch (RuntimeException e) { org.apache.logging.log4j.LogManager.getLogger("LegacyBridge").error("legacy SoundLoadEvent failed", e); }
        legacybridge.v1122.net.minecraft.client.resources.I18n.legacyBridgeReload();
        ((legacybridge.v1122.net.minecraft.client.resources.SimpleReloadableResourceManager) field_110451_am).legacyBridgeReloaded();
    }

    /** getResourceManager: 1.12.2's resource manager over the game's client resources (D17, D20). */
    public synchronized legacybridge.v1122.net.minecraft.client.resources.IResourceManager func_110442_L() {
        return field_110451_am;
    }
    private final legacybridge.v1122.net.minecraft.client.renderer.texture.TextureMap field_147128_au = new legacybridge.v1122.net.minecraft.client.renderer.texture.TextureMap("textures"); // textureMapBlocks
    /** getTextureMapBlocks */
    public legacybridge.v1122.net.minecraft.client.renderer.texture.TextureMap func_147117_R() { return field_147128_au; }
    /** isGamePaused */
    public boolean func_147113_T() { return legacybridge.facade.backend.Backend.Holder.get().gamePaused(); }
    public legacybridge.v1122.net.minecraft.client.audio.SoundHandler func_147118_V() { return legacybridge.v1122.net.minecraft.client.audio.SoundHandler.LEGACY_BRIDGE; }
    /** addScheduledTask: now when already on that thread (as 1.12.2), else queued for it (D20). */
    public com.google.common.util.concurrent.ListenableFuture func_152344_a(java.lang.Runnable task) {
        // 1.12.2 logged a failing task (Util.runTask); a bare FutureTask would swallow it
        var future = com.google.common.util.concurrent.ListenableFutureTask.create(() -> {
            try { task.run(); }
            catch (RuntimeException | Error e) { org.apache.logging.log4j.LogManager.getLogger("LegacyBridge").fatal("Error executing legacy scheduled task", e); throw e; }
        }, null);
        legacybridge.facade.backend.Backend.Holder.get().runOn(true, future);
        return future;
    }
    /** isCallingFromMinecraftThread */
    public boolean func_152345_ab() { return !legacybridge.facade.backend.Backend.Holder.get().isServerThread(); }
    /** getBlockRendererDispatcher */
    /** the dispatcher field (blockRenderDispatcher): CodeChickenLib swaps in its own, which draws its blocks and defers to this one for the rest */
    public legacybridge.v1122.net.minecraft.client.renderer.BlockRendererDispatcher field_175618_aM = legacybridge.v1122.net.minecraft.client.renderer.BlockRendererDispatcher.LEGACY_BRIDGE;
    public legacybridge.v1122.net.minecraft.client.renderer.BlockRendererDispatcher func_175602_ab() { return field_175618_aM; }
    /** renderItem (CodeChickenLib swaps it by reflection) */
    public legacybridge.v1122.net.minecraft.client.renderer.RenderItem field_175621_X = legacybridge.v1122.net.minecraft.client.renderer.RenderItem.LEGACY_BRIDGE;
    public legacybridge.v1122.net.minecraft.client.renderer.RenderItem func_175599_af() { return field_175621_X; }
    private final legacybridge.v1122.net.minecraft.client.renderer.color.BlockColors field_184127_aH = new legacybridge.v1122.net.minecraft.client.renderer.color.BlockColors(); // blockColors
    /** getBlockColors */
    public legacybridge.v1122.net.minecraft.client.renderer.color.BlockColors func_184125_al() { return field_184127_aH; }
    private final legacybridge.v1122.net.minecraft.client.renderer.color.ItemColors field_184128_aI = new legacybridge.v1122.net.minecraft.client.renderer.color.ItemColors(); // itemColors
    public legacybridge.v1122.net.minecraft.client.renderer.color.ItemColors getItemColors() { return field_184128_aI; }
    protected Minecraft() {}
    // ---- added by tools/stubgen --merge
    public legacybridge.v1122.net.minecraft.client.renderer.EntityRenderer field_71460_t = new legacybridge.v1122.net.minecraft.client.renderer.EntityRenderer() {{ field_78516_c = ITEM_RENDERER; }}; // entityRenderer: mods toggle its lightmap; iChunUtil reads its item renderer
    private static final legacybridge.v1122.net.minecraft.client.renderer.ItemRenderer ITEM_RENDERER = new legacybridge.v1122.net.minecraft.client.renderer.ItemRenderer() {{ field_187469_f = 1F; field_187467_d = legacybridge.v1122.net.minecraft.item.ItemStack.field_190927_a; }}; // fully equipped: 26.3 draws the hand
    public legacybridge.v1122.net.minecraft.util.math.RayTraceResult field_71476_x;
    public boolean func_71356_B() {
        legacybridge.facade.Stub.hit("Minecraft.func_71356_B()Z");
        return false;
    }
    public legacybridge.v1122.net.minecraft.client.resources.ResourcePackRepository func_110438_M() {
        return legacybridge.v1122.net.minecraft.client.resources.ResourcePackRepository.LEGACY_BRIDGE;
    }
    /** getLanguageManager */
    public legacybridge.v1122.net.minecraft.client.resources.LanguageManager func_135016_M() { return legacybridge.v1122.net.minecraft.client.resources.LanguageManager.LEGACY_BRIDGE; }
    public legacybridge.v1122.net.minecraft.client.resources.SkinManager func_152342_ad() {
        legacybridge.facade.Stub.hit("Minecraft.func_152342_ad()Lnet/minecraft/client/resources/SkinManager;");
        return null;
    }
    public legacybridge.v1122.net.minecraft.client.renderer.entity.RenderManager func_175598_ae() {
        return legacybridge.v1122.net.minecraft.client.renderer.entity.RenderManager.LEGACY_BRIDGE;
    }
    public float func_184121_ak() {
        legacybridge.facade.Stub.hit("Minecraft.func_184121_ak()F");
        return 0F;
    }
    /** getToastGui */
    public legacybridge.v1122.net.minecraft.client.gui.toasts.GuiToast func_193033_an() { return legacybridge.v1122.net.minecraft.client.gui.toasts.GuiToast.LEGACY_BRIDGE; }
    // ---- added by tools/stubgen --merge
    public static boolean field_142025_a;
    public legacybridge.v1122.net.minecraft.client.renderer.RenderGlobal field_71438_f = new legacybridge.v1122.net.minecraft.client.renderer.RenderGlobal() {}; // renderGlobal: mods read its world (iChunUtil, every frame)
    public void func_110436_a() {
        legacybridge.facade.Stub.hit("Minecraft.func_110436_a()V");
    }
    /** getConnection: null while no world is open */
    public legacybridge.v1122.net.minecraft.client.network.NetHandlerPlayClient func_147114_u() { return field_71441_e == null ? null : legacybridge.v1122.net.minecraft.client.network.NetHandlerPlayClient.LEGACY_BRIDGE; }
    public static long func_71386_F() {
        return System.currentTimeMillis(); // getSystemTime
    }
    /** getRenderViewEntity: the player (no spectating of other entities here) */
    public legacybridge.v1122.net.minecraft.entity.Entity func_175606_aa() { return field_71439_g; }
    public legacybridge.v1122.net.minecraft.client.renderer.ItemRenderer func_175597_ag() {
        return ITEM_RENDERER;
    }
    // ---- added by tools/stubgen --merge
    /** getSession */
    public legacybridge.v1122.net.minecraft.util.Session func_110432_I() { return legacybridge.v1122.net.minecraft.util.Session.INSTANCE; }
    // ---- added by tools/stubgen --merge
    public legacybridge.v1122.net.minecraft.client.gui.FontRenderer field_71464_q;
    public legacybridge.v1122.net.minecraft.util.MouseHelper field_71417_B;
    public legacybridge.v1122.net.minecraft.client.renderer.block.model.ModelManager field_175617_aL;
    public void func_71381_h() {
        legacybridge.facade.Stub.hit("Minecraft.func_71381_h()V");
    }
    public static int func_175610_ah() {
        legacybridge.facade.Stub.hit("Minecraft.func_175610_ah()I");
        return 0;
    }
    // ---- added by tools/stubgen --merge
    public legacybridge.v1122.net.minecraft.entity.Entity field_147125_j;
    public java.net.Proxy func_110437_J() {
        legacybridge.facade.Stub.hit("Minecraft.func_110437_J()Ljava/net/Proxy;");
        return null;
    }
    // ---- added by tools/stubgen --merge
    public legacybridge.v1122.net.minecraft.client.LoadingScreenRenderer field_71461_s;
    public java.lang.String func_184123_d() {
        legacybridge.facade.Stub.hit("Minecraft.func_184123_d()Ljava/lang/String;");
        return null;
    }
    public legacybridge.v1122.net.minecraft.world.storage.ISaveFormat func_71359_d() {
        legacybridge.facade.Stub.hit("Minecraft.func_71359_d()Lnet/minecraft/world/storage/ISaveFormat;");
        return null;
    }
    public void func_175601_h() {
        legacybridge.facade.Stub.hit("Minecraft.func_175601_h()V");
    }
    public void func_71400_g() {
        legacybridge.facade.Stub.hit("Minecraft.func_71400_g()V");
    }
    public void func_71371_a(java.lang.String p0, java.lang.String p1, legacybridge.v1122.net.minecraft.world.WorldSettings p2) {
        legacybridge.facade.Stub.hit("Minecraft.func_71371_a(Ljava/lang/String;Ljava/lang/String;Lnet/minecraft/world/WorldSettings;)V");
    }
    public boolean func_71355_q() {
        legacybridge.facade.Stub.hit("Minecraft.func_71355_q()Z");
        return false;
    }
    public void func_181537_a(boolean p0) {
        legacybridge.facade.Stub.hit("Minecraft.func_181537_a(Z)V");
    }
    // ---- added by tools/stubgen --merge
    /** isIntegratedServerRunning: this game hosts the world itself */
    public boolean func_71387_A() { return func_71401_C() != null; }
    /** getIntegratedServer. shortcut: null, so a mod treats a single-player world like a server's; upgrade when a mod needs its own world's server on the client */
    public legacybridge.v1122.net.minecraft.server.integrated.IntegratedServer func_71401_C() { return null; }
    /** isFancyGraphicsEnabled */
    public static boolean func_71375_t() { return true; }
    // ---- added by tools/stubgen --merge
    public void func_71403_a(legacybridge.v1122.net.minecraft.client.multiplayer.WorldClient p0) {
        legacybridge.facade.Stub.hit("Minecraft.func_71403_a(Lnet/minecraft/client/multiplayer/WorldClient;)V");
    }
}
