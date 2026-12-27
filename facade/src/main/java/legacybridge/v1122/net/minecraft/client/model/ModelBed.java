package legacybridge.v1122.net.minecraft.client.model;

import legacybridge.v1122.net.minecraft.client.renderer.GlStateManager;
import legacybridge.v1122.net.minecraft.entity.Entity;

/** 1.12.2's bed: two 16x16x6 halves and four legs, drawn one half at a time. */
@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class ModelBed extends ModelBase {
    private final ModelRenderer head, foot;
    private final ModelRenderer[] legs = new ModelRenderer[4];
    public ModelBed() {
        field_78090_t = 64;
        field_78089_u = 64;
        head = new ModelRenderer(this, 0, 0);
        head.func_78790_a(0F, 0F, 0F, 16, 16, 6, 0F);
        foot = new ModelRenderer(this, 0, 22);
        foot.func_78790_a(0F, 0F, 0F, 16, 16, 6, 0F);
        float[][] at = {{0F, -16F, 0F}, {0F, 0F, 0.5F}, {-16F, -16F, 1.5F}, {-16F, 0F, 1F}}; // x, z, turn in half turns
        for (int i = 0; i < 4; i++) {
            legs[i] = new ModelRenderer(this, 50, i * 6);
            legs[i].func_78790_a(at[i][0], 6F, at[i][1], 3, 3, 3, 0F);
            legs[i].field_78795_f = (float) Math.PI / 2F;
            legs[i].field_78808_h = at[i][2] * (float) Math.PI;
        }
    }
    public int func_193770_a() { return 51; } // getModelVersion
    /** render */
    public void func_193771_b() {
        head.func_78785_a(0.0625F);
        foot.func_78785_a(0.0625F);
        for (ModelRenderer leg : legs) leg.func_78785_a(0.0625F);
    }
    /** preparePiece */
    public void func_193769_a(boolean headPiece) {
        head.field_78806_j = headPiece;
        foot.field_78806_j = !headPiece;
        for (int i = 0; i < 4; i++) legs[i].field_78806_j = (i % 2 == 1) == headPiece;
    }
}
