package legacybridge.v1122.net.minecraft.client.model;

import legacybridge.v1122.net.minecraft.client.renderer.GlStateManager;
import legacybridge.v1122.net.minecraft.entity.Entity;

/** 1.12.2's four-legged model: head, body and legs (the Aether's Sheepuff and Flying Cow build on it). */
@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class ModelQuadruped extends ModelBase {
    public ModelRenderer field_78150_a, field_78148_b, field_78149_c, field_78146_d, field_78147_e, field_78144_f; // head, body, legs 1-4
    public float field_78145_g = 8F, field_78151_h = 4F; // child y and z offsets
    protected ModelQuadruped() { this(12, 0F); }
    public ModelQuadruped(int height, float size) {
        field_78150_a = new ModelRenderer(this, 0, 0);
        field_78150_a.func_78790_a(-4F, -4F, -8F, 8, 8, 8, size);
        field_78150_a.func_78793_a(0F, 18 - height, -6F);
        field_78148_b = new ModelRenderer(this, 28, 8);
        field_78148_b.func_78790_a(-5F, -10F, -7F, 10, 16, 8, size);
        field_78148_b.func_78793_a(0F, 17 - height, 2F);
        field_78149_c = leg(height, size, -3F, 7F);
        field_78146_d = leg(height, size, 3F, 7F);
        field_78147_e = leg(height, size, -3F, -5F);
        field_78144_f = leg(height, size, 3F, -5F);
    }
    private ModelRenderer leg(int height, float size, float x, float z) {
        ModelRenderer r = new ModelRenderer(this, 0, 16);
        r.func_78790_a(-2F, 0F, -2F, 4, height, 4, size);
        r.func_78793_a(x, 24 - height, z);
        return r;
    }
    @Override public void func_78088_a(Entity entity, float limbSwing, float limbSwingAmount, float age, float headYaw, float headPitch, float scale) {
        func_78087_a(limbSwing, limbSwingAmount, age, headYaw, headPitch, scale, entity);
        if (field_78091_s) { // child
            GlStateManager.func_179094_E();
            GlStateManager.func_179109_b(0F, field_78145_g * scale, field_78151_h * scale);
            field_78150_a.func_78785_a(scale);
            GlStateManager.func_179121_F();
            GlStateManager.func_179094_E();
            GlStateManager.func_179152_a(0.5F, 0.5F, 0.5F);
            GlStateManager.func_179109_b(0F, 24F * scale, 0F);
        } else field_78150_a.func_78785_a(scale);
        field_78148_b.func_78785_a(scale);
        field_78149_c.func_78785_a(scale);
        field_78146_d.func_78785_a(scale);
        field_78147_e.func_78785_a(scale);
        field_78144_f.func_78785_a(scale);
        if (field_78091_s) GlStateManager.func_179121_F();
    }
    @Override public void func_78087_a(float limbSwing, float limbSwingAmount, float age, float headYaw, float headPitch, float scale, Entity entity) {
        field_78150_a.field_78795_f = headPitch * 0.017453292F;
        field_78150_a.field_78796_g = headYaw * 0.017453292F;
        field_78148_b.field_78795_f = (float) Math.PI / 2F;
        float a = (float) Math.cos(limbSwing * 0.6662F) * 1.4F * limbSwingAmount;
        float b = (float) Math.cos(limbSwing * 0.6662F + (float) Math.PI) * 1.4F * limbSwingAmount;
        field_78149_c.field_78795_f = a;
        field_78146_d.field_78795_f = b;
        field_78147_e.field_78795_f = b;
        field_78144_f.field_78795_f = a;
    }
}
