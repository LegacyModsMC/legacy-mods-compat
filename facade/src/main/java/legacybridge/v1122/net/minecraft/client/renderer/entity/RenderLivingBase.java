// Started as a GENERATED STUB (tools/stubgen); doRender hand-implemented to 1.12.2 (constants read from the client jar).
// Drawing goes through LegacyWorldRender like any legacy entity: the model's boxes become quads.
package legacybridge.v1122.net.minecraft.client.renderer.entity;

import legacybridge.v1122.net.minecraft.client.model.ModelBase;
import legacybridge.v1122.net.minecraft.client.renderer.GlStateManager;
import legacybridge.v1122.net.minecraft.client.renderer.entity.layers.LayerRenderer;
import legacybridge.v1122.net.minecraft.entity.Entity;
import legacybridge.v1122.net.minecraft.entity.EntityLivingBase;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public abstract class RenderLivingBase<T> extends Render {
    public ModelBase field_77045_g;                                // mainModel
    public java.util.List field_177097_h = new java.util.ArrayList(); // layerRenderers

    protected RenderLivingBase() {}
    public RenderLivingBase(RenderManager manager, ModelBase model, float shadowSize) {
        super(manager);
        field_77045_g = model;
        field_76989_e = shadowSize;
    }

    /** addLayer */
    public boolean func_177094_a(LayerRenderer layer) { return field_177097_h.add(layer); }
    /** getMainModel */
    public ModelBase func_177087_b() { return field_77045_g; }

    /** getColorMultiplier (hurt flash). shortcut: no red tint */
    protected int func_77030_a(EntityLivingBase p0, float p1, float p2) { return 0; }

    // doRender as 1.12.2's generic RenderLivingBase<T extends EntityLivingBase> compiles: the EntityLivingBase overload, reached from the Entity one (javac's bridge).
    @Override public void func_76986_a(Entity e, double x, double y, double z, float yaw, float partialTicks) {
        if (e instanceof EntityLivingBase t) func_76986_a(t, x, y, z, yaw, partialTicks);
        else super.func_76986_a(e, x, y, z, yaw, partialTicks);
    }

    /** doRender, as 1.12.2. shortcut: no RenderLivingEvent, outline mode, hurt/brightness overlay or seated riding pose */
    public void func_76986_a(EntityLivingBase e, double x, double y, double z, float yaw, float partialTicks) {
        GlStateManager.func_179094_E();
        GlStateManager.func_179129_p();
        field_77045_g.field_78095_p = func_77040_d(e, partialTicks);
        field_77045_g.field_78093_q = e.func_184218_aH();
        field_77045_g.field_78091_s = e.func_70631_g_();
        try {
            float bodyYaw = func_77034_a(e.field_70760_ar, e.field_70761_aq, partialTicks);
            float headYaw = func_77034_a(e.field_70758_at, e.field_70759_as, partialTicks);
            float netHeadYaw = headYaw - bodyYaw;
            float pitch = e.field_70127_C + (e.field_70125_A - e.field_70127_C) * partialTicks;
            func_77039_a(e, x, y, z);
            float age = func_77044_a(e, partialTicks);
            func_77043_a(e, age, bodyYaw, partialTicks);
            float scale = func_188322_c(e, partialTicks);
            float swingAmount = 0.0F, swing = 0.0F;
            if (!e.func_184218_aH()) {
                swingAmount = e.field_184618_aE + (e.field_70721_aZ - e.field_184618_aE) * partialTicks;
                swing = e.field_184619_aG - e.field_70721_aZ * (1.0F - partialTicks);
                if (e.func_70631_g_()) swing *= 3.0F;
                if (swingAmount > 1.0F) swingAmount = 1.0F;
            }
            GlStateManager.func_179141_d();
            field_77045_g.func_78086_a(e, swing, swingAmount, partialTicks);
            field_77045_g.func_78087_a(swing, swingAmount, age, netHeadYaw, pitch, scale, e);
            func_77036_a(e, swing, swingAmount, age, netHeadYaw, pitch, scale);
            GlStateManager.func_179132_a(true);
            if (!(e instanceof legacybridge.v1122.net.minecraft.entity.player.EntityPlayer p && p.func_175149_v()))
                func_177093_a(e, swing, swingAmount, partialTicks, age, netHeadYaw, pitch, scale);
            GlStateManager.func_179101_C();
        } catch (Exception ex) {
            org.apache.logging.log4j.LogManager.getLogger("LegacyBridge").error("Couldn't render entity", ex);
        }
        GlStateManager.func_179089_o();
        GlStateManager.func_179121_F();
        super.func_76986_a((Entity) e, x, y, z, yaw, partialTicks);
    }

    /** interpolateRotation: the shortest way from prev to current */
    protected float func_77034_a(float prev, float current, float partialTicks) {
        float f = current - prev;
        while (f < -180.0F) f += 360.0F;
        while (f >= 180.0F) f -= 360.0F;
        return prev + partialTicks * f;
    }

    /** renderModel. shortcut: an invisible entity isn't drawn as a see-through ghost to players who could see it */
    protected void func_77036_a(EntityLivingBase e, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch, float scale) {
        if (e.func_82150_aj() || !func_180548_c(e)) return;
        field_77045_g.func_78088_a(e, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch, scale);
    }

    /** renderLivingAt */
    protected void func_77039_a(EntityLivingBase e, double x, double y, double z) { GlStateManager.func_179109_b((float) x, (float) y, (float) z); }
    /** handleRotationFloat: age in ticks */
    protected float func_77044_a(EntityLivingBase e, float partialTicks) { return e.field_70173_aa + partialTicks; }

    /** applyRotations: body yaw, then the death tilt. shortcut: no upside-down "Dinnerbone" name */
    protected void func_77043_a(EntityLivingBase e, float ageInTicks, float rotationYaw, float partialTicks) {
        GlStateManager.func_179114_b(180.0F - rotationYaw, 0.0F, 1.0F, 0.0F);
        if (e.field_70725_aQ > 0) {
            float f = ((float) e.field_70725_aQ + partialTicks - 1.0F) / 20.0F * 1.6F;
            f = (float) Math.sqrt(f);
            if (f > 1.0F) f = 1.0F;
            GlStateManager.func_179114_b(f * func_77037_a(e), 0.0F, 0.0F, 1.0F);
        }
    }

    /** prepareScale: flip into model space and size it; returns the model's 1/16 scale */
    public float func_188322_c(EntityLivingBase e, float partialTicks) {
        GlStateManager.func_179091_B();
        GlStateManager.func_179152_a(-1.0F, -1.0F, 1.0F);
        func_77041_b(e, partialTicks);
        GlStateManager.func_179109_b(0.0F, -1.501F, 0.0F);
        return 0.0625F;
    }

    /** preRenderCallback: nothing by default */
    protected void func_77041_b(EntityLivingBase e, float partialTicks) {}
    /** getSwingProgress */
    protected float func_77040_d(EntityLivingBase e, float partialTicks) { return e.func_70678_g(partialTicks); }
    /** getDeathMaxRotation */
    protected float func_77037_a(EntityLivingBase e) { return 90.0F; }

    /** renderLayers. shortcut: no per-layer brightness */
    protected void func_177093_a(EntityLivingBase e, float limbSwing, float limbSwingAmount, float partialTicks, float ageInTicks, float netHeadYaw, float headPitch, float scale) {
        for (Object o : field_177097_h)
            ((LayerRenderer) o).func_177141_a(e, limbSwing, limbSwingAmount, partialTicks, ageInTicks, netHeadYaw, headPitch, scale);
    }
    // ---- added by tools/stubgen --merge
    public boolean field_188323_j;
    protected boolean func_177088_c(legacybridge.v1122.net.minecraft.entity.EntityLivingBase p0) {
        legacybridge.facade.Stub.hit("RenderLivingBase.func_177088_c(Lnet/minecraft/entity/EntityLivingBase;)Z");
        return false;
    }
    protected void func_180565_e() {
        legacybridge.facade.Stub.hit("RenderLivingBase.func_180565_e()V");
    }
    protected boolean func_177090_c(legacybridge.v1122.net.minecraft.entity.EntityLivingBase p0, float p1) {
        legacybridge.facade.Stub.hit("RenderLivingBase.func_177090_c(Lnet/minecraft/entity/EntityLivingBase;F)Z");
        return false;
    }
    protected void func_177091_f() {
        legacybridge.facade.Stub.hit("RenderLivingBase.func_177091_f()V");
    }
    public void func_177067_a(legacybridge.v1122.net.minecraft.entity.EntityLivingBase p0, double p1, double p2, double p3) {
        legacybridge.facade.Stub.hit("RenderLivingBase.func_177067_a(Lnet/minecraft/entity/EntityLivingBase;DDD)V");
    }
}
