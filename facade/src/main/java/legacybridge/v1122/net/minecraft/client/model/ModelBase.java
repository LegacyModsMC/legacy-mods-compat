// GENERATED STUB by tools/stubgen from the 1.12.2 API surface used by the target mods.
// Edit freely: stubgen never overwrites an existing file. Unimplemented members call Stub.hit(...).
package legacybridge.v1122.net.minecraft.client.model;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public abstract class ModelBase {
    public int field_78090_t = 64; // textureWidth
    public int field_78089_u = 32; // textureHeight
    public java.util.List<legacybridge.v1122.net.minecraft.client.model.ModelRenderer> field_78092_r = new java.util.ArrayList<>(); // boxList
    public float field_78095_p;   // swingProgress
    public boolean field_78091_s = true; // isChild
    public ModelBase() {}
    /** render: nothing by default (mods override and render their parts) */
    public void func_78088_a(legacybridge.v1122.net.minecraft.entity.Entity entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch, float scale) {}
    /** setLivingAnimations: nothing by default */
    public void func_78086_a(legacybridge.v1122.net.minecraft.entity.EntityLivingBase entity, float limbSwing, float limbSwingAmount, float partialTicks) {}
    /** setRotationAngles: nothing by default */
    public void func_78087_a(float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch, float scale, legacybridge.v1122.net.minecraft.entity.Entity entity) {}
    // ---- added by tools/stubgen --merge
    public boolean field_78093_q; // isRiding
    /** setModelAttributes: swing progress, riding and child from another model, as 1.12.2 */
    public void func_178686_a(legacybridge.v1122.net.minecraft.client.model.ModelBase model) {
        field_78095_p = model.field_78095_p;
        field_78093_q = model.field_78093_q;
        field_78091_s = model.field_78091_s;
    }
    // ---- added by tools/stubgen --merge
    /** copyModelAngles: the rotation of one part onto another */
    public static void func_178685_a(legacybridge.v1122.net.minecraft.client.model.ModelRenderer from, legacybridge.v1122.net.minecraft.client.model.ModelRenderer to) {
        to.field_78795_f = from.field_78795_f; to.field_78796_g = from.field_78796_g; to.field_78808_h = from.field_78808_h;
        to.field_78800_c = from.field_78800_c; to.field_78797_d = from.field_78797_d; to.field_78798_e = from.field_78798_e;
    }
    // ---- added by tools/stubgen --merge
    private final java.util.Map<String, TextureOffset> modelTextureMap = new java.util.HashMap<>();
    /** getTextureOffset */
    public TextureOffset func_78084_a(java.lang.String name) { return modelTextureMap.get(name); }
    /** setTextureOffset */
    protected void func_78085_a(java.lang.String name, int u, int v) { modelTextureMap.put(name, new TextureOffset(u, v)); }
}
