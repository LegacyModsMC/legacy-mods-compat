// Hand-written to 1.12.2 (Thaumcraft's mind spider).
package legacybridge.v1122.net.minecraft.client.renderer.entity;

import legacybridge.v1122.net.minecraft.client.model.ModelSpider;
import legacybridge.v1122.net.minecraft.entity.EntityLivingBase;
import legacybridge.v1122.net.minecraft.util.ResourceLocation;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class RenderSpider extends RenderLiving {
    private static final ResourceLocation field_110891_a = new ResourceLocation("textures/entity/spider/spider.png");
    public RenderSpider(RenderManager manager) {
        super(manager, new ModelSpider(), 1.0F);
        func_177094_a(new legacybridge.v1122.net.minecraft.client.renderer.entity.layers.LayerSpiderEyes(this));
    }
    protected RenderSpider() {}
    /** getDeathMaxRotation: it ends up on its back */
    @Override protected float func_77037_a(EntityLivingBase e) { return 180.0F; }
    @Override protected ResourceLocation func_110775_a(legacybridge.v1122.net.minecraft.entity.Entity e) { return field_110891_a; }
}
