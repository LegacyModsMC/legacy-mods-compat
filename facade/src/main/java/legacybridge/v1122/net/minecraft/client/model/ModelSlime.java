// Started as a GENERATED STUB (tools/stubgen); hand-implemented to 1.12.2 (boxes read from the client jar).
package legacybridge.v1122.net.minecraft.client.model;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class ModelSlime extends ModelBase {
    public ModelRenderer field_78200_a; // slimeBodies
    public ModelRenderer field_78198_b; // slimeRightEye
    public ModelRenderer field_78199_c; // slimeLeftEye
    public ModelRenderer field_78197_d; // slimeMouth

    /** size > 0: the inner body with eyes and mouth (texture row size); 0: the outer gel */
    public ModelSlime(int size) {
        if (size > 0) {
            field_78200_a = new ModelRenderer(this, 0, size);
            field_78200_a.func_78789_a(-3.0F, 17.0F, -3.0F, 6, 6, 6);
            field_78198_b = new ModelRenderer(this, 32, 0);
            field_78198_b.func_78789_a(-3.25F, 18.0F, -3.5F, 2, 2, 2);
            field_78199_c = new ModelRenderer(this, 32, 4);
            field_78199_c.func_78789_a(1.25F, 18.0F, -3.5F, 2, 2, 2);
            field_78197_d = new ModelRenderer(this, 32, 8);
            field_78197_d.func_78789_a(0.0F, 21.0F, -3.5F, 1, 1, 1);
        } else {
            field_78200_a = new ModelRenderer(this, 0, size);
            field_78200_a.func_78789_a(-4.0F, 16.0F, -4.0F, 8, 8, 8);
        }
    }

    protected ModelSlime() {}

    /** render */
    @Override public void func_78088_a(legacybridge.v1122.net.minecraft.entity.Entity e, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch, float scale) {
        func_78087_a(limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch, scale, e);
        legacybridge.v1122.net.minecraft.client.renderer.GlStateManager.func_179109_b(0.0F, 0.001F, 0.0F);
        field_78200_a.func_78785_a(scale);
        if (field_78198_b != null) {
            field_78198_b.func_78785_a(scale);
            field_78199_c.func_78785_a(scale);
            field_78197_d.func_78785_a(scale);
        }
    }
}
