// Started as a GENERATED STUB (tools/stubgen); hand-implemented to 1.12.2 (boxes and animation as the vanilla client has them).
package legacybridge.v1122.net.minecraft.client.model;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class ModelChicken extends legacybridge.v1122.net.minecraft.client.model.ModelBase {
    public ModelRenderer field_78142_a, field_78136_b, field_78137_c, field_78134_d, field_78135_e, field_78132_f, field_78133_g, field_78139_h; // head, body, rightLeg, leftLeg, rightWing, leftWing, bill, chin

    private ModelRenderer part(int u, int v, float x, float y, float z, int w, int h, int d, float px, float py, float pz) {
        var r = new ModelRenderer(this, u, v);
        r.func_78789_a(x, y, z, w, h, d);
        r.func_78793_a(px, py, pz);
        return r;
    }

    public ModelChicken() {
        field_78142_a = part(0, 0, -2, -6, -2, 4, 6, 3, 0, 15, -4);
        field_78133_g = part(14, 0, -2, -4, -4, 4, 2, 2, 0, 15, -4);
        field_78139_h = part(14, 4, -1, -2, -3, 2, 2, 2, 0, 15, -4);
        field_78136_b = part(0, 9, -3, -4, -3, 6, 8, 6, 0, 16, 0);
        field_78137_c = part(26, 0, -1, 0, -3, 3, 5, 3, -2, 19, 1);
        field_78134_d = part(26, 0, -1, 0, -3, 3, 5, 3, 1, 19, 1);
        field_78135_e = part(24, 13, 0, 0, -3, 1, 4, 6, -4, 13, 0);
        field_78132_f = part(24, 13, -1, 0, -3, 1, 4, 6, 4, 13, 0);
    }

    /** render: a baby has a big head on a half-size body */
    @Override public void func_78088_a(legacybridge.v1122.net.minecraft.entity.Entity e, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch, float scale) {
        func_78087_a(limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch, scale, e);
        if (field_78091_s) {
            legacybridge.v1122.net.minecraft.client.renderer.GlStateManager.func_179094_E();
            legacybridge.v1122.net.minecraft.client.renderer.GlStateManager.func_179109_b(0.0F, 5.0F * scale, 2.0F * scale);
            field_78142_a.func_78785_a(scale); field_78133_g.func_78785_a(scale); field_78139_h.func_78785_a(scale);
            legacybridge.v1122.net.minecraft.client.renderer.GlStateManager.func_179121_F();
            legacybridge.v1122.net.minecraft.client.renderer.GlStateManager.func_179094_E();
            legacybridge.v1122.net.minecraft.client.renderer.GlStateManager.func_179152_a(0.5F, 0.5F, 0.5F);
            legacybridge.v1122.net.minecraft.client.renderer.GlStateManager.func_179109_b(0.0F, 24.0F * scale, 0.0F);
            field_78136_b.func_78785_a(scale); field_78137_c.func_78785_a(scale); field_78134_d.func_78785_a(scale); field_78135_e.func_78785_a(scale); field_78132_f.func_78785_a(scale);
            legacybridge.v1122.net.minecraft.client.renderer.GlStateManager.func_179121_F();
        } else {
            field_78142_a.func_78785_a(scale); field_78133_g.func_78785_a(scale); field_78139_h.func_78785_a(scale);
            field_78136_b.func_78785_a(scale); field_78137_c.func_78785_a(scale); field_78134_d.func_78785_a(scale); field_78135_e.func_78785_a(scale); field_78132_f.func_78785_a(scale);
        }
    }

    /** setRotationAngles */
    @Override public void func_78087_a(float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch, float scale, legacybridge.v1122.net.minecraft.entity.Entity e) {
        field_78142_a.field_78795_f = headPitch * 0.017453292F;
        field_78142_a.field_78796_g = netHeadYaw * 0.017453292F;
        field_78133_g.field_78795_f = field_78142_a.field_78795_f; field_78133_g.field_78796_g = field_78142_a.field_78796_g;
        field_78139_h.field_78795_f = field_78142_a.field_78795_f; field_78139_h.field_78796_g = field_78142_a.field_78796_g;
        field_78136_b.field_78795_f = (float) Math.PI / 2F;
        field_78137_c.field_78795_f = (float) Math.cos(limbSwing * 0.6662F) * 1.4F * limbSwingAmount;
        field_78134_d.field_78795_f = (float) Math.cos(limbSwing * 0.6662F + (float) Math.PI) * 1.4F * limbSwingAmount;
        field_78135_e.field_78808_h = ageInTicks;
        field_78132_f.field_78808_h = -ageInTicks;
    }
}
