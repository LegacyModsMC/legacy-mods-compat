// Hand-written to 1.12.2: a spider's eyes, which glow in the dark.
package legacybridge.v1122.net.minecraft.client.renderer.entity.layers;

import legacybridge.v1122.net.minecraft.client.renderer.GlStateManager;
import legacybridge.v1122.net.minecraft.client.renderer.entity.RenderSpider;
import legacybridge.v1122.net.minecraft.entity.EntityLivingBase;
import legacybridge.v1122.net.minecraft.util.ResourceLocation;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class LayerSpiderEyes implements LayerRenderer {
    private static final ResourceLocation field_177150_a = new ResourceLocation("textures/entity/spider/spider_eyes.png"); // where the game keeps it now
    private RenderSpider field_177149_b;
    public LayerSpiderEyes(RenderSpider renderer) { field_177149_b = renderer; }
    protected LayerSpiderEyes() {}

    /** doRenderLayer */
    @Override public void func_177141_a(EntityLivingBase e, float limbSwing, float limbSwingAmount, float partialTicks, float ageInTicks, float netHeadYaw, float headPitch, float scale) {
        field_177149_b.func_110776_a(field_177150_a);
        GlStateManager.func_179147_l();
        GlStateManager.func_179112_b(1, 1); // ONE, ONE
        GlStateManager.func_179131_c(1.0F, 1.0F, 1.0F, 1.0F);
        field_177149_b.func_177087_b().func_78088_a(e, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch, scale);
        GlStateManager.func_179112_b(770, 771);
        GlStateManager.func_179084_k();
    }
    /** shouldCombineTextures */
    @Override public boolean func_177142_b() { return false; }
}
