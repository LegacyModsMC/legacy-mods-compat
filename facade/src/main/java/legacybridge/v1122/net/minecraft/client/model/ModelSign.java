package legacybridge.v1122.net.minecraft.client.model;

/** 1.12.2's standing sign: a board on a stick. */
public class ModelSign extends ModelBase {
    public ModelRenderer field_78166_a, field_78165_b; // signBoard, signStick
    public ModelSign() {
        field_78166_a = new ModelRenderer(this, 0, 0);
        field_78166_a.func_78790_a(-12F, -14F, -1F, 24, 12, 2, 0F);
        field_78165_b = new ModelRenderer(this, 0, 14);
        field_78165_b.func_78790_a(-1F, -2F, -1F, 2, 14, 2, 0F);
    }
    /** renderSign */
    public void func_78164_a() {
        field_78166_a.func_78785_a(0.0625F);
        field_78165_b.func_78785_a(0.0625F);
    }
}
