package legacybridge.v1122.net.minecraft.client.model;

public abstract class ModelBase {
    public int field_78090_t = 64; // textureWidth
    public int field_78089_u = 32; // textureHeight
    public java.util.List<ModelRenderer> field_78092_r = new java.util.ArrayList<>(); // boxList
    public float field_78095_p;   // swingProgress
    public boolean field_78091_s = true; // isChild
    public ModelBase() {}
    /** render: nothing by default (mods override and render their parts) */
    public void func_78088_a(legacybridge.v1122.net.minecraft.entity.Entity entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch, float scale) {}
    /** setLivingAnimations: nothing by default */
    public void func_78086_a(legacybridge.v1122.net.minecraft.entity.EntityLivingBase entity, float limbSwing, float limbSwingAmount, float partialTicks) {}
    /** setRotationAngles: nothing by default */
    public void func_78087_a(float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch, float scale, legacybridge.v1122.net.minecraft.entity.Entity entity) {}
    public boolean field_78093_q; // isRiding
    /** setModelAttributes: swing progress, riding and child from another model, as 1.12.2 */
    public void func_178686_a(ModelBase model) {
        field_78095_p = model.field_78095_p;
        field_78093_q = model.field_78093_q;
        field_78091_s = model.field_78091_s;
    }
    /** copyModelAngles: the rotation of one part onto another */
    public static void func_178685_a(ModelRenderer from, ModelRenderer to) {
        to.field_78795_f = from.field_78795_f; to.field_78796_g = from.field_78796_g; to.field_78808_h = from.field_78808_h;
        to.field_78800_c = from.field_78800_c; to.field_78797_d = from.field_78797_d; to.field_78798_e = from.field_78798_e;
    }
    private final java.util.Map<String, TextureOffset> modelTextureMap = new java.util.HashMap<>();
    /** getTextureOffset */
    public TextureOffset func_78084_a(String name) { return modelTextureMap.get(name); }
    /** setTextureOffset */
    protected void func_78085_a(String name, int u, int v) { modelTextureMap.put(name, new TextureOffset(u, v)); }
}
