// The 1.12.2 player model: the biped on a 64x64 skin, with its outer (wear) layers and cape.
package legacybridge.v1122.net.minecraft.client.model;

import legacybridge.v1122.net.minecraft.entity.Entity;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class ModelPlayer extends ModelBiped {
    public ModelRenderer field_178734_a, field_178732_b, field_178733_c, field_178731_d, field_178730_v; // left/right arm, left/right leg, body wear
    private ModelRenderer cape;

    protected ModelPlayer() { this(0F, false); }
    public ModelPlayer(float size, boolean slim) {
        super(size, 0F, 64, 64);
        cape = new ModelRenderer(this, 0, 0);
        cape.func_78787_b(64, 32);
        cape.func_78790_a(-5, 0, -1, 10, 16, 1, size);
        int w = slim ? 3 : 4;
        float armY = slim ? 2.5F : 2F;
        field_178724_i = part(32, 48, -1, -2, -2, w, 12, 4, size, 5F, armY);
        if (slim) field_178723_h = part(40, 16, -2, -2, -2, 3, 12, 4, size, -5F, armY);
        field_178722_k = part(16, 48, -2, 0, -2, 4, 12, 4, size, 1.9F, 12F);
        field_178734_a = part(48, 48, -1, -2, -2, w, 12, 4, size + 0.25F, 5F, armY);
        field_178732_b = part(40, 32, slim ? -2 : -3, -2, -2, w, 12, 4, size + 0.25F, -5F, armY);
        field_178733_c = part(0, 48, -2, 0, -2, 4, 12, 4, size + 0.25F, 1.9F, 12F);
        field_178731_d = part(0, 32, -2, 0, -2, 4, 12, 4, size + 0.25F, -1.9F, 12F);
        field_178730_v = part(16, 32, -4, 0, -2, 8, 12, 4, size + 0.25F, 0F, 0F);
    }

    @Override public void func_78088_a(Entity entity, float limbSwing, float limbSwingAmount, float age, float headYaw, float headPitch, float scale) {
        super.func_78088_a(entity, limbSwing, limbSwingAmount, age, headYaw, headPitch, scale);
        for (ModelRenderer r : new ModelRenderer[] {field_178733_c, field_178731_d, field_178734_a, field_178732_b, field_178730_v}) r.func_78785_a(scale);
    }

    @Override public void func_78087_a(float limbSwing, float limbSwingAmount, float age, float headYaw, float headPitch, float scale, Entity entity) {
        super.func_78087_a(limbSwing, limbSwingAmount, age, headYaw, headPitch, scale, entity);
        func_178685_a(field_178722_k, field_178733_c);
        func_178685_a(field_178721_j, field_178731_d);
        func_178685_a(field_178724_i, field_178734_a);
        func_178685_a(field_178723_h, field_178732_b);
        func_178685_a(field_78115_e, field_178730_v);
    }

    @Override public void func_178719_a(boolean visible) {
        super.func_178719_a(visible);
        for (ModelRenderer r : new ModelRenderer[] {field_178734_a, field_178732_b, field_178733_c, field_178731_d, field_178730_v, cape}) r.field_78806_j = visible;
    }

    /** renderCape */
    public void func_178728_c(float scale) { cape.func_78785_a(scale); }
}
