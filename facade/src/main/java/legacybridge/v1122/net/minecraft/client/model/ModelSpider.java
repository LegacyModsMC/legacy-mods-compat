// Hand-written to 1.12.2.
package legacybridge.v1122.net.minecraft.client.model;

import legacybridge.v1122.net.minecraft.entity.Entity;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class ModelSpider extends ModelBase {
    public ModelRenderer field_78209_a = part(32, 4, -4, -4, -8, 8, 8, 8, 0, -3);  // spiderHead
    public ModelRenderer field_78207_b = part(0, 0, -3, -3, -3, 6, 6, 6, 0, 0);    // spiderNeck
    public ModelRenderer field_78208_c = part(0, 12, -5, -4, -6, 10, 8, 12, 0, 9); // spiderBody
    public ModelRenderer field_78205_d = leg(true, 2), field_78206_e = leg(false, 2), field_78203_f = leg(true, 1), field_78204_g = leg(false, 1), // spiderLeg1..8, back to front
            field_78212_h = leg(true, 0), field_78213_i = leg(false, 0), field_78210_j = leg(true, -1), field_78211_k = leg(false, -1);

    public ModelSpider() {}
    private ModelRenderer part(int u, int v, float x, float y, float z, int w, int h, int d, float px, float pz) {
        var r = new ModelRenderer(this, u, v);
        r.func_78790_a(x, y, z, w, h, d, 0.0F);
        r.func_78793_a(px, 15.0F, pz);
        return r;
    }
    private ModelRenderer leg(boolean right, float z) { return part(18, 0, right ? -15 : -1, -1, -1, 16, 2, 2, right ? -4 : 4, z); }

    /** render */
    @Override public void func_78088_a(Entity e, float limbSwing, float limbSwingAmount, float age, float headYaw, float headPitch, float scale) {
        func_78087_a(limbSwing, limbSwingAmount, age, headYaw, headPitch, scale, e);
        for (var r : new ModelRenderer[] {field_78209_a, field_78207_b, field_78208_c, field_78205_d, field_78206_e, field_78203_f, field_78204_g, field_78212_h, field_78213_i, field_78210_j, field_78211_k}) r.func_78785_a(scale);
    }

    /** setRotationAngles */
    @Override public void func_78087_a(float limbSwing, float limbSwingAmount, float age, float headYaw, float headPitch, float scale, Entity e) {
        field_78209_a.field_78796_g = headYaw * 0.017453292F;
        field_78209_a.field_78795_f = headPitch * 0.017453292F;
        final float quarter = (float) Math.PI / 4F, inner = 0.58119464F, eighth = quarter / 2F;
        var pairs = new ModelRenderer[][] {{field_78205_d, field_78206_e}, {field_78203_f, field_78204_g}, {field_78212_h, field_78213_i}, {field_78210_j, field_78211_k}};
        float[] roll = {quarter, inner, inner, quarter}, spread = {quarter, eighth, -eighth, -quarter}, phase = {0F, (float) Math.PI, (float) Math.PI / 2F, (float) Math.PI * 1.5F};
        for (int i = 0; i < 4; i++) {
            float sway = -((float) Math.cos(limbSwing * 0.6662F * 2.0F + phase[i]) * 0.4F) * limbSwingAmount, lift = Math.abs((float) Math.sin(limbSwing * 0.6662F + phase[i]) * 0.4F) * limbSwingAmount;
            pairs[i][0].field_78796_g = spread[i] + sway; pairs[i][1].field_78796_g = -spread[i] - sway;
            pairs[i][0].field_78808_h = -roll[i] + lift; pairs[i][1].field_78808_h = roll[i] - lift;
        }
    }
}
