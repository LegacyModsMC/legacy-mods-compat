// The 1.12.2 humanoid model (Valkyries, gloves and capes on the player): its boxes and poses.
package legacybridge.v1122.net.minecraft.client.model;

import legacybridge.v1122.net.minecraft.entity.Entity;
import legacybridge.v1122.net.minecraft.entity.EntityLivingBase;
import legacybridge.v1122.net.minecraft.util.EnumHandSide;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class ModelBiped extends ModelBase {
    public enum ArmPose { EMPTY, ITEM, BLOCK, BOW_AND_ARROW; }

    public ModelRenderer field_78116_c, field_178720_f, field_78115_e, field_178723_h, field_178724_i, field_178721_j, field_178722_k; // head, headwear, body, arms, legs
    public ArmPose field_187075_l = ArmPose.EMPTY, field_187076_m = ArmPose.EMPTY; // left, right
    public boolean field_78117_n; // isSneak

    public ModelBiped() { this(0F); }
    public ModelBiped(float size) { this(size, 0F, 64, 32); }
    public ModelBiped(float size, float y, int textureWidth, int textureHeight) {
        field_78090_t = textureWidth;
        field_78089_u = textureHeight;
        field_78116_c = part(0, 0, -4, -8, -4, 8, 8, 8, size, 0F, y);
        field_178720_f = part(32, 0, -4, -8, -4, 8, 8, 8, size + 0.5F, 0F, y);
        field_78115_e = part(16, 16, -4, 0, -2, 8, 12, 4, size, 0F, y);
        field_178723_h = part(40, 16, -3, -2, -2, 4, 12, 4, size, -5F, 2F + y);
        field_178724_i = new ModelRenderer(this, 40, 16);
        field_178724_i.field_78809_i = true;
        field_178724_i.func_78790_a(-1, -2, -2, 4, 12, 4, size);
        field_178724_i.func_78793_a(5F, 2F + y, 0F);
        field_178721_j = part(0, 16, -2, 0, -2, 4, 12, 4, size, -1.9F, 12F + y);
        field_178722_k = new ModelRenderer(this, 0, 16);
        field_178722_k.field_78809_i = true;
        field_178722_k.func_78790_a(-2, 0, -2, 4, 12, 4, size);
        field_178722_k.func_78793_a(1.9F, 12F + y, 0F);
    }

    protected ModelRenderer part(int u, int v, float x, float y, float z, int w, int h, int d, float size, float px, float py) {
        ModelRenderer r = new ModelRenderer(this, u, v);
        r.func_78790_a(x, y, z, w, h, d, size);
        r.func_78793_a(px, py, 0F);
        return r;
    }

    /** render */
    @Override public void func_78088_a(Entity entity, float limbSwing, float limbSwingAmount, float age, float headYaw, float headPitch, float scale) {
        func_78087_a(limbSwing, limbSwingAmount, age, headYaw, headPitch, scale, entity);
        legacybridge.v1122.net.minecraft.client.renderer.GlStateManager.func_179094_E();
        if (field_78091_s) { // child: a bigger head on a half-size body
            legacybridge.v1122.net.minecraft.client.renderer.GlStateManager.func_179152_a(0.75F, 0.75F, 0.75F);
            legacybridge.v1122.net.minecraft.client.renderer.GlStateManager.func_179109_b(0F, 16F * scale, 0F);
            field_78116_c.func_78785_a(scale);
            legacybridge.v1122.net.minecraft.client.renderer.GlStateManager.func_179121_F();
            legacybridge.v1122.net.minecraft.client.renderer.GlStateManager.func_179094_E();
            legacybridge.v1122.net.minecraft.client.renderer.GlStateManager.func_179152_a(0.5F, 0.5F, 0.5F);
            legacybridge.v1122.net.minecraft.client.renderer.GlStateManager.func_179109_b(0F, 24F * scale, 0F);
        } else {
            if (field_78117_n) legacybridge.v1122.net.minecraft.client.renderer.GlStateManager.func_179109_b(0F, 0.2F, 0F);
            field_78116_c.func_78785_a(scale);
        }
        field_78115_e.func_78785_a(scale);
        field_178723_h.func_78785_a(scale);
        field_178724_i.func_78785_a(scale);
        field_178721_j.func_78785_a(scale);
        field_178722_k.func_78785_a(scale);
        field_178720_f.func_78785_a(scale);
        legacybridge.v1122.net.minecraft.client.renderer.GlStateManager.func_179121_F();
    }

    /** setRotationAngles */
    @Override public void func_78087_a(float limbSwing, float limbSwingAmount, float age, float headYaw, float headPitch, float scale, Entity entity) {
        final float pi = (float) Math.PI, rad = pi / 180F;
        ModelRenderer head = field_78116_c, body = field_78115_e, ra = field_178723_h, la = field_178724_i, rl = field_178721_j, ll = field_178722_k;
        head.field_78796_g = headYaw * rad;
        head.field_78795_f = headPitch * rad;
        body.field_78796_g = 0F;
        ra.field_78798_e = 0F; ra.field_78800_c = -5F; la.field_78798_e = 0F; la.field_78800_c = 5F;
        ra.field_78795_f = cos(limbSwing * 0.6662F + pi) * limbSwingAmount;
        la.field_78795_f = cos(limbSwing * 0.6662F) * limbSwingAmount;
        ra.field_78808_h = 0F; la.field_78808_h = 0F;
        rl.field_78795_f = cos(limbSwing * 0.6662F) * 1.4F * limbSwingAmount;
        ll.field_78795_f = cos(limbSwing * 0.6662F + pi) * 1.4F * limbSwingAmount;
        rl.field_78796_g = 0F; ll.field_78796_g = 0F; rl.field_78808_h = 0F; ll.field_78808_h = 0F;
        if (field_78093_q) { // riding
            ra.field_78795_f += -pi / 5F; la.field_78795_f += -pi / 5F;
            rl.field_78795_f = -1.4137167F; rl.field_78796_g = pi / 10F; rl.field_78808_h = 0.07853982F;
            ll.field_78795_f = -1.4137167F; ll.field_78796_g = -pi / 10F; ll.field_78808_h = -0.07853982F;
        }
        ra.field_78796_g = 0F; la.field_78796_g = 0F;
        if (field_187075_l == ArmPose.BLOCK) { la.field_78795_f = la.field_78795_f * 0.5F - 0.9424779F; la.field_78796_g = 0.5235988F; }
        if (field_187075_l == ArmPose.ITEM) la.field_78795_f = la.field_78795_f * 0.5F - pi / 10F;
        if (field_187076_m == ArmPose.BLOCK) { ra.field_78795_f = ra.field_78795_f * 0.5F - 0.9424779F; ra.field_78796_g = -0.5235988F; }
        if (field_187076_m == ArmPose.ITEM) ra.field_78795_f = ra.field_78795_f * 0.5F - pi / 10F;
        if (field_78095_p > 0F) { // swinging
            EnumHandSide side = func_187072_a(entity);
            ModelRenderer arm = func_187074_a(side);
            float swing = field_78095_p;
            body.field_78796_g = sin((float) Math.sqrt(swing) * pi * 2F) * 0.2F;
            if (side == EnumHandSide.LEFT) body.field_78796_g *= -1F;
            ra.field_78798_e = sin(body.field_78796_g) * 5F; ra.field_78800_c = -cos(body.field_78796_g) * 5F;
            la.field_78798_e = -sin(body.field_78796_g) * 5F; la.field_78800_c = cos(body.field_78796_g) * 5F;
            ra.field_78796_g += body.field_78796_g; la.field_78796_g += body.field_78796_g; la.field_78795_f += body.field_78796_g;
            float f = 1F - swing;
            f = 1F - f * f * f * f;
            float a = sin(f * pi), b = sin(swing * pi) * -(head.field_78795_f - 0.7F) * 0.75F;
            arm.field_78795_f -= a * 1.2F + b;
            arm.field_78796_g += body.field_78796_g * 2F;
            arm.field_78808_h += sin(swing * pi) * -0.4F;
        }
        if (field_78117_n) {
            body.field_78795_f = 0.5F;
            ra.field_78795_f += 0.4F; la.field_78795_f += 0.4F;
            rl.field_78798_e = 4F; ll.field_78798_e = 4F; rl.field_78797_d = 9F; ll.field_78797_d = 9F;
            head.field_78797_d = 1F;
        } else {
            body.field_78795_f = 0F;
            rl.field_78798_e = 0.1F; ll.field_78798_e = 0.1F; rl.field_78797_d = 12F; ll.field_78797_d = 12F;
            head.field_78797_d = 0F;
        }
        ra.field_78808_h += cos(age * 0.09F) * 0.05F + 0.05F;
        la.field_78808_h -= cos(age * 0.09F) * 0.05F + 0.05F;
        ra.field_78795_f += sin(age * 0.067F) * 0.05F;
        la.field_78795_f -= sin(age * 0.067F) * 0.05F;
        if (field_187076_m == ArmPose.BOW_AND_ARROW || field_187075_l == ArmPose.BOW_AND_ARROW) {
            boolean right = field_187076_m == ArmPose.BOW_AND_ARROW;
            ra.field_78796_g = -0.1F + head.field_78796_g - (right ? 0F : 0.4F);
            la.field_78796_g = 0.1F + head.field_78796_g + (right ? 0.4F : 0F);
            ra.field_78795_f = -pi / 2F + head.field_78795_f;
            la.field_78795_f = -pi / 2F + head.field_78795_f;
        }
        func_178685_a(head, field_178720_f);
    }

    private static float sin(float a) { return (float) Math.sin(a); }
    private static float cos(float a) { return (float) Math.cos(a); }

    /** setModelAttributes */
    @Override public void func_178686_a(ModelBase model) {
        super.func_178686_a(model);
        if (model instanceof ModelBiped b) { field_187075_l = b.field_187075_l; field_187076_m = b.field_187076_m; field_78117_n = b.field_78117_n; }
    }

    /** setVisible */
    public void func_178719_a(boolean visible) {
        for (ModelRenderer r : new ModelRenderer[] {field_78116_c, field_178720_f, field_78115_e, field_178723_h, field_178724_i, field_178721_j, field_178722_k}) r.field_78806_j = visible;
    }

    /** postRenderArm */
    public void func_187073_a(float scale, EnumHandSide side) { func_187074_a(side).func_78794_c(scale); }
    protected ModelRenderer func_187074_a(EnumHandSide side) { return side == EnumHandSide.LEFT ? field_178724_i : field_178723_h; }
    protected EnumHandSide func_187072_a(Entity entity) { return entity instanceof EntityLivingBase l ? l.func_184591_cq() : EnumHandSide.RIGHT; }
}
