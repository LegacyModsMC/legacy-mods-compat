package legacybridge.v1122.net.minecraft.client.renderer.entity;

/** 1.12.2's renderer for biped mobs: the given biped model, Steve's skin unless the mod names its own. */
@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class RenderBiped<T> extends legacybridge.v1122.net.minecraft.client.renderer.entity.RenderLiving<T> {
    public RenderBiped(legacybridge.v1122.net.minecraft.client.renderer.entity.RenderManager manager, legacybridge.v1122.net.minecraft.client.model.ModelBiped model, float shadowSize) {
        super(manager, model, shadowSize);
        func_177094_a(new legacybridge.v1122.net.minecraft.client.renderer.entity.layers.LayerHeldItem(this)); // shortcut: no heads or elytra worn (LayerCustomHead, LayerElytra)
    }
    protected legacybridge.v1122.net.minecraft.util.ResourceLocation func_110775_a(legacybridge.v1122.net.minecraft.entity.EntityLiving p0) {
        return new legacybridge.v1122.net.minecraft.util.ResourceLocation("textures/entity/player/wide/steve.png");
    }
    protected RenderBiped() {}
}
