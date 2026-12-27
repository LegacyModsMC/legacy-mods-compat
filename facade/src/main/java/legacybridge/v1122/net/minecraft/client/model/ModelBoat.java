package legacybridge.v1122.net.minecraft.client.model;

import legacybridge.v1122.net.minecraft.client.renderer.GlStateManager;
import legacybridge.v1122.net.minecraft.entity.item.EntityBoat;
import legacybridge.v1122.net.minecraft.util.math.MathHelper;

/**
 * 1.12.2's boat model (128x64 texture): bottom, four sides and two paddles that swing with the rowing time.
 * shortcut: no second pass (IMultipassModel's water mask), so water shows inside the hull; add with that pass.
 */
@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class ModelBoat extends ModelBase {
    public ModelRenderer[] field_78103_a = new ModelRenderer[5]; // boatSides
    public ModelRenderer[] field_187057_b = new ModelRenderer[2]; // paddles
    public ModelRenderer field_187058_c;                           // noWater

    public ModelBoat() {
        field_78103_a[0] = new ModelRenderer(this, 0, 0).func_78787_b(128, 64);
        field_78103_a[1] = new ModelRenderer(this, 0, 19).func_78787_b(128, 64);
        field_78103_a[2] = new ModelRenderer(this, 0, 27).func_78787_b(128, 64);
        field_78103_a[3] = new ModelRenderer(this, 0, 35).func_78787_b(128, 64);
        field_78103_a[4] = new ModelRenderer(this, 0, 43).func_78787_b(128, 64);
        field_78103_a[0].func_78790_a(-14.0F, -9.0F, -3.0F, 28, 16, 3, 0.0F);
        field_78103_a[0].func_78793_a(0.0F, 3.0F, 1.0F);
        field_78103_a[1].func_78790_a(-13.0F, -7.0F, -1.0F, 18, 6, 2, 0.0F);
        field_78103_a[1].func_78793_a(-15.0F, 4.0F, 4.0F);
        field_78103_a[2].func_78790_a(-8.0F, -7.0F, -1.0F, 16, 6, 2, 0.0F);
        field_78103_a[2].func_78793_a(15.0F, 4.0F, 0.0F);
        field_78103_a[3].func_78790_a(-14.0F, -7.0F, -1.0F, 28, 6, 2, 0.0F);
        field_78103_a[3].func_78793_a(0.0F, 4.0F, -9.0F);
        field_78103_a[4].func_78790_a(-14.0F, -7.0F, -1.0F, 28, 6, 2, 0.0F);
        field_78103_a[4].func_78793_a(0.0F, 4.0F, 9.0F);
        field_78103_a[0].field_78795_f = (float) (Math.PI / 2);
        field_78103_a[1].field_78796_g = (float) (Math.PI * 3.0 / 2.0);
        field_78103_a[2].field_78796_g = (float) (Math.PI / 2);
        field_78103_a[3].field_78796_g = (float) Math.PI;
        field_187057_b[0] = func_187056_a(true);
        field_187057_b[0].func_78793_a(3.0F, -5.0F, 9.0F);
        field_187057_b[1] = func_187056_a(false);
        field_187057_b[1].func_78793_a(3.0F, -5.0F, -9.0F);
        field_187057_b[1].field_78796_g = (float) Math.PI;
        field_187057_b[0].field_78808_h = (float) (Math.PI / 16);
        field_187057_b[1].field_78808_h = (float) (Math.PI / 16);
        field_187058_c = new ModelRenderer(this, 0, 0).func_78787_b(128, 64);
        field_187058_c.func_78790_a(-14.0F, -9.0F, -3.0F, 28, 16, 3, 0.0F);
        field_187058_c.func_78793_a(0.0F, -3.0F, 1.0F);
        field_187058_c.field_78795_f = (float) (Math.PI / 2);
    }

    @Override
    public void func_78088_a(legacybridge.v1122.net.minecraft.entity.Entity entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch, float scale) {
        GlStateManager.func_179114_b(90.0F, 0.0F, 1.0F, 0.0F);
        func_78087_a(limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch, scale, entity);
        for (int i = 0; i < 5; i++) field_78103_a[i].func_78785_a(scale);
        func_187055_a((EntityBoat) entity, 0, scale, limbSwing);
        func_187055_a((EntityBoat) entity, 1, scale, limbSwing);
    }

    /** makePaddle */
    protected ModelRenderer func_187056_a(boolean left) {
        ModelRenderer r = new ModelRenderer(this, 62, left ? 0 : 20).func_78787_b(128, 64);
        r.func_78789_a(-1.0F, 0.0F, -5.0F, 2, 2, 18);
        r.func_78789_a(left ? -1.001F : 0.001F, -3.0F, 8.0F, 1, 6, 7);
        return r;
    }

    /** renderPaddle */
    protected void func_187055_a(EntityBoat boat, int side, float scale, float partialTicks) {
        float t = boat.func_184448_a(side, partialTicks);
        ModelRenderer r = field_187057_b[side];
        r.field_78795_f = (float) MathHelper.func_151238_b(-Math.PI / 3, -Math.PI / 12, (MathHelper.func_76126_a(-t) + 1.0F) / 2.0F);
        r.field_78796_g = (float) MathHelper.func_151238_b(-Math.PI / 4, Math.PI / 4, (MathHelper.func_76126_a(-t + 1.0F) + 1.0F) / 2.0F);
        if (side == 1) r.field_78796_g = (float) Math.PI - r.field_78796_g;
        r.func_78785_a(scale);
    }
}
