package legacybridge.v1122.net.minecraft.client.renderer.entity;

import legacybridge.v1122.net.minecraft.entity.EntityLiving;
import legacybridge.v1122.net.minecraft.entity.EntityLivingBase;

public abstract class RenderLiving<T> extends RenderLivingBase<T> {
    /** canRenderName: only the one looked at */
    protected boolean func_177070_b(EntityLiving p0) { return p0.func_145818_k_() && p0 == field_76990_c.field_147941_i; }
    protected boolean func_177070_b(EntityLivingBase p0) { return p0 instanceof EntityLiving e && func_177070_b(e); }
    protected RenderLiving() {}
    public RenderLiving(RenderManager manager, legacybridge.v1122.net.minecraft.client.model.ModelBase model, float shadowSize) { super(manager, model, shadowSize); } // shortcut: no leash drawing
    // doRender as 1.12.2's generic RenderLiving<T extends EntityLiving> compiles: the EntityLiving overload, reached from the EntityLivingBase one (javac's bridge).
    @Override public void func_76986_a(EntityLivingBase e, double x, double y, double z, float yaw, float partialTicks) {
        if (e instanceof EntityLiving t) func_76986_a(t, x, y, z, yaw, partialTicks);
        else super.func_76986_a(e, x, y, z, yaw, partialTicks);
    }
    public void func_76986_a(EntityLiving e, double x, double y, double z, float yaw, float partialTicks) {
        super.func_76986_a((EntityLivingBase) e, x, y, z, yaw, partialTicks);
    }
}
