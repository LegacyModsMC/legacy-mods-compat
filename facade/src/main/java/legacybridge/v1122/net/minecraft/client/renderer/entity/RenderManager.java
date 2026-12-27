// Started as a GENERATED STUB (tools/stubgen); the one 1.12.2 RenderManager entity renderers are built with (D20 note "mod entities").
package legacybridge.v1122.net.minecraft.client.renderer.entity;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class RenderManager {
    /** The client's; Tier 3 sets the camera angles before each legacy renderer runs. */
    public static final RenderManager LEGACY_BRIDGE = new RenderManager();
    public float field_78735_i; // playerViewY (camera yaw)
    public float field_78732_j; // playerViewX (camera pitch)
    protected RenderManager() {}
    // ---- added by tools/stubgen --merge
    public legacybridge.v1122.net.minecraft.client.renderer.texture.TextureManager field_78724_e = legacybridge.v1122.net.minecraft.client.renderer.texture.TextureManager.LEGACY_BRIDGE; // renderEngine
    public void func_188391_a(legacybridge.v1122.net.minecraft.entity.Entity p0, double p1, double p2, double p3, float p4, float p5, boolean p6) {
        legacybridge.facade.Stub.hit("RenderManager.func_188391_a(Lnet/minecraft/entity/Entity;DDDFFZ)V");
    }
    // ---- added by tools/stubgen --merge
    private final java.util.Map<String, RenderPlayer> skinMap = java.util.Map.of("default", new RenderPlayer(false), "slim", new RenderPlayer(true));
    /** shortcut: the two player renderers exist so mods can add layers (ProjectE's Yue); the bridge draws players itself and never runs them, upgrade when a layer must render. */
    public java.util.Map getSkinMap() { return skinMap; }
    public java.util.Map field_178636_l = skinMap; // the field itself (iChunUtil adds player layers through it)
    public boolean func_178634_b() {
        legacybridge.facade.Stub.hit("RenderManager.func_178634_b()Z");
        return false;
    }
    // ---- added by tools/stubgen --merge
    public legacybridge.v1122.net.minecraft.entity.Entity field_78734_h; // renderViewEntity: the local player, set with the camera angles
    public legacybridge.v1122.net.minecraft.client.settings.GameSettings field_78733_k; // options
    // ---- added by tools/stubgen --merge
    /** entityRenderMap: only EntityItem's renderer is there (CodeChickenLib wraps it); the bridge draws other entities through their own renderers. puts of a Render are forwarded to RenderingRegistry (the bridge draws through that). */
    public java.util.Map field_78729_o = new java.util.HashMap<Object, Object>(java.util.Map.<Object, Object>of(legacybridge.v1122.net.minecraft.entity.item.EntityItem.class, new RenderEntityItem())) {
        /** A mod that puts its Render straight into the map (Chickens' ClientProxy.init) registers it with the bridge, as the map's lookup did in 1.12.2. */
        @Override public Object put(Object k, Object v) {
            if (k instanceof Class<?> c && v instanceof Render r && c != legacybridge.v1122.net.minecraft.entity.item.EntityItem.class)
                legacybridge.v1122.net.minecraftforge.fml.client.registry.RenderingRegistry.registerEntityRenderingHandler(c, r);
            return super.put(k, v);
        }
    };
    public double field_78725_b;
    public double field_78726_c;
    public double field_78723_d;
    public void func_178628_a(double p0, double p1, double p2) {
        legacybridge.facade.Stub.hit("RenderManager.func_178628_a(DDD)V");
    }
    public legacybridge.v1122.net.minecraft.client.renderer.entity.Render func_78713_a(legacybridge.v1122.net.minecraft.entity.Entity p0) {
        legacybridge.facade.Stub.hit("RenderManager.func_78713_a(Lnet/minecraft/entity/Entity;)Lnet/minecraft/client/renderer/entity/Render;");
        return null;
    }
    public void func_180597_a(legacybridge.v1122.net.minecraft.world.World p0, legacybridge.v1122.net.minecraft.client.gui.FontRenderer p1, legacybridge.v1122.net.minecraft.entity.Entity p2, legacybridge.v1122.net.minecraft.entity.Entity p3, legacybridge.v1122.net.minecraft.client.settings.GameSettings p4, float p5) {
        legacybridge.facade.Stub.hit("RenderManager.func_180597_a(Lnet/minecraft/world/World;Lnet/minecraft/client/gui/FontRenderer;Lnet/minecraft/entity/Entity;Lnet/minecraft/entity/Entity;Lnet/minecraft/client/settings/GameSettings;F)V");
    }
    public boolean func_188390_b(legacybridge.v1122.net.minecraft.entity.Entity p0) {
        legacybridge.facade.Stub.hit("RenderManager.func_188390_b(Lnet/minecraft/entity/Entity;)Z");
        return false;
    }
    public boolean func_178635_a(legacybridge.v1122.net.minecraft.entity.Entity p0, legacybridge.v1122.net.minecraft.client.renderer.culling.ICamera p1, double p2, double p3, double p4) {
        legacybridge.facade.Stub.hit("RenderManager.func_178635_a(Lnet/minecraft/entity/Entity;Lnet/minecraft/client/renderer/culling/ICamera;DDD)Z");
        return false;
    }
    public void func_188388_a(legacybridge.v1122.net.minecraft.entity.Entity p0, float p1, boolean p2) {
        legacybridge.facade.Stub.hit("RenderManager.func_188388_a(Lnet/minecraft/entity/Entity;FZ)V");
    }
    public void func_188389_a(legacybridge.v1122.net.minecraft.entity.Entity p0, float p1) {
        legacybridge.facade.Stub.hit("RenderManager.func_188389_a(Lnet/minecraft/entity/Entity;F)V");
    }
    public void func_178632_c(boolean p0) {
        legacybridge.facade.Stub.hit("RenderManager.func_178632_c(Z)V");
    }
}
