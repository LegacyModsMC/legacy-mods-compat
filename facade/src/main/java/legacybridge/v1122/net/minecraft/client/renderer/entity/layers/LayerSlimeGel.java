// Hand-written to 1.12.2: the slime's outer gel, drawn over the inner body.
package legacybridge.v1122.net.minecraft.client.renderer.entity.layers;

import legacybridge.v1122.net.minecraft.client.model.ModelBase;
import legacybridge.v1122.net.minecraft.client.model.ModelSlime;
import legacybridge.v1122.net.minecraft.client.renderer.GlStateManager;
import legacybridge.v1122.net.minecraft.client.renderer.entity.RenderSlime;
import legacybridge.v1122.net.minecraft.entity.EntityLivingBase;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class LayerSlimeGel implements LayerRenderer {
    private final RenderSlime field_177161_a; // slimeRenderer
    private final ModelBase field_177160_b = new ModelSlime(0); // slimeModel

    public LayerSlimeGel(RenderSlime renderer) { field_177161_a = renderer; }

    /** doRenderLayer. shortcut: the bridge draws entities opaque, so the gel isn't see-through */
    @Override public void func_177141_a(EntityLivingBase e, float limbSwing, float limbSwingAmount, float partialTicks, float ageInTicks, float netHeadYaw, float headPitch, float scale) {
        if (e.func_82150_aj()) return;
        GlStateManager.func_179131_c(1.0F, 1.0F, 1.0F, 1.0F);
        GlStateManager.func_179108_z();
        GlStateManager.func_179147_l();
        GlStateManager.func_179112_b(770, 771); // SRC_ALPHA, ONE_MINUS_SRC_ALPHA
        field_177160_b.func_178686_a(field_177161_a.func_177087_b());
        field_177160_b.func_78088_a(e, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch, scale);
        GlStateManager.func_179084_k();
        GlStateManager.func_179133_A();
    }

    /** shouldCombineTextures */
    @Override public boolean func_177142_b() { return true; }
}
