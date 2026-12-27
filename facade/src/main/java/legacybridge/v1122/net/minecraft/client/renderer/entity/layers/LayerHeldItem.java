// Hand-written to 1.12.2: what a two-armed mob holds.
package legacybridge.v1122.net.minecraft.client.renderer.entity.layers;

import legacybridge.v1122.net.minecraft.client.Minecraft;
import legacybridge.v1122.net.minecraft.client.model.ModelBiped;
import legacybridge.v1122.net.minecraft.client.renderer.GlStateManager;
import legacybridge.v1122.net.minecraft.client.renderer.block.model.ItemCameraTransforms.TransformType;
import legacybridge.v1122.net.minecraft.client.renderer.entity.RenderLivingBase;
import legacybridge.v1122.net.minecraft.entity.EntityLivingBase;
import legacybridge.v1122.net.minecraft.item.ItemStack;
import legacybridge.v1122.net.minecraft.util.EnumHandSide;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class LayerHeldItem implements LayerRenderer {
    public RenderLivingBase field_177206_a; // livingEntityRenderer
    public LayerHeldItem(RenderLivingBase renderer) { field_177206_a = renderer; }
    protected LayerHeldItem() {}

    /** doRenderLayer */
    @Override public void func_177141_a(EntityLivingBase e, float limbSwing, float limbSwingAmount, float partialTicks, float ageInTicks, float netHeadYaw, float headPitch, float scale) {
        boolean rightHanded = e.func_184591_cq() == EnumHandSide.RIGHT;
        ItemStack left = rightHanded ? e.func_184592_cb() : e.func_184614_ca(), right = rightHanded ? e.func_184614_ca() : e.func_184592_cb();
        if (left.func_190926_b() && right.func_190926_b()) return;
        GlStateManager.func_179094_E();
        if (field_177206_a.func_177087_b().field_78091_s) { // a child's
            GlStateManager.func_179109_b(0.0F, 0.75F, 0.0F);
            GlStateManager.func_179152_a(0.5F, 0.5F, 0.5F);
        }
        held(e, right, TransformType.THIRD_PERSON_RIGHT_HAND, EnumHandSide.RIGHT);
        held(e, left, TransformType.THIRD_PERSON_LEFT_HAND, EnumHandSide.LEFT);
        GlStateManager.func_179121_F();
    }

    private void held(EntityLivingBase e, ItemStack stack, TransformType transform, EnumHandSide side) {
        if (stack.func_190926_b()) return;
        GlStateManager.func_179094_E();
        if (e.func_70093_af()) GlStateManager.func_179109_b(0.0F, 0.2F, 0.0F);
        func_191361_a(side);
        GlStateManager.func_179114_b(-90.0F, 1.0F, 0.0F, 0.0F);
        GlStateManager.func_179114_b(180.0F, 0.0F, 1.0F, 0.0F);
        boolean left = side == EnumHandSide.LEFT;
        GlStateManager.func_179109_b((left ? -1 : 1) / 16.0F, 0.125F, -0.625F);
        Minecraft.func_71410_x().func_175597_ag().func_187462_a(e, stack, transform, left);
        GlStateManager.func_179121_F();
    }

    /** translateToHand */
    protected void func_191361_a(EnumHandSide side) { ((ModelBiped) field_177206_a.func_177087_b()).func_187073_a(0.0625F, side); }
    /** shouldCombineTextures */
    @Override public boolean func_177142_b() { return false; }
}
