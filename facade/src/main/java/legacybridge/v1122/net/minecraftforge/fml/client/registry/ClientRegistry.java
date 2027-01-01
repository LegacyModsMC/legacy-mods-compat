package legacybridge.v1122.net.minecraftforge.fml.client.registry;

public class ClientRegistry {
    /** bindTileEntitySpecialRenderer: the renderer that draws that tile entity class (D20 TESRs) */
    public static void bindTileEntitySpecialRenderer(Class c, legacybridge.v1122.net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer r) {
        var d = legacybridge.v1122.net.minecraft.client.renderer.tileentity.TileEntityRendererDispatcher.field_147556_a;
        d.field_147559_m.put(c, r);
        r.func_147497_a(d);
    }
    /** registerKeyBinding: it appears in the game's controls screen and reports its key */
    public static void registerKeyBinding(legacybridge.v1122.net.minecraft.client.settings.KeyBinding k) {
        if (k.legacyBridgeHandle == null) k.legacyBridgeHandle = legacybridge.facade.backend.Backend.Holder.get().keyBinding(k.func_151464_g(), k.func_151469_h(), k.func_151466_e());
    }
    protected ClientRegistry() {}
}
