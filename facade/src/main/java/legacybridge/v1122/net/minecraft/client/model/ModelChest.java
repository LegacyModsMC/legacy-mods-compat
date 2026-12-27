package legacybridge.v1122.net.minecraft.client.model;

/** 1.12.2's chest model: lid, knob and body. */
@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class ModelChest extends legacybridge.v1122.net.minecraft.client.model.ModelBase {
    public legacybridge.v1122.net.minecraft.client.model.ModelRenderer field_78234_a; // chestLid
    public legacybridge.v1122.net.minecraft.client.model.ModelRenderer field_78232_b; // chestBelow
    public legacybridge.v1122.net.minecraft.client.model.ModelRenderer field_78233_c; // chestKnob
    public ModelChest() {
        field_78090_t = 64;
        field_78089_u = 64;
        field_78234_a = new ModelRenderer(this, 0, 0);
        field_78234_a.func_78790_a(0F, -5F, -14F, 14, 5, 14, 0F);
        field_78234_a.func_78793_a(1F, 7F, 15F);
        field_78233_c = new ModelRenderer(this, 0, 0);
        field_78233_c.func_78790_a(-1F, -2F, -15F, 2, 4, 1, 0F);
        field_78233_c.func_78793_a(8F, 7F, 15F);
        field_78232_b = new ModelRenderer(this, 0, 19);
        field_78232_b.func_78790_a(0F, 0F, 0F, 14, 10, 14, 0F);
        field_78232_b.func_78793_a(1F, 6F, 1F);
    }
    /** renderAll */
    public void func_78231_a() {
        field_78233_c.field_78795_f = field_78234_a.field_78795_f;
        field_78234_a.func_78785_a(0.0625F);
        field_78233_c.func_78785_a(0.0625F);
        field_78232_b.func_78785_a(0.0625F);
    }
}
