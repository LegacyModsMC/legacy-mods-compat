// GENERATED STUB by tools/stubgen from the 1.12.2 API surface used by the target mods.
// Edit freely: stubgen never overwrites an existing file. Unimplemented members call Stub.hit(...).
package legacybridge.v1122.net.minecraft.client.renderer.entity;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public abstract class RenderLiving<T> extends legacybridge.v1122.net.minecraft.client.renderer.entity.RenderLivingBase<T> {
    protected boolean func_177070_b(legacybridge.v1122.net.minecraft.entity.EntityLiving p0) {
        legacybridge.facade.Stub.hit("RenderLiving.func_177070_b(Lnet/minecraft/entity/EntityLiving;)Z");
        return false;
    }
    protected boolean func_177070_b(legacybridge.v1122.net.minecraft.entity.EntityLivingBase p0) {
        legacybridge.facade.Stub.hit("RenderLiving.func_177070_b(Lnet/minecraft/entity/EntityLivingBase;)Z");
        return false;
    }
    protected RenderLiving() {}
    public RenderLiving(RenderManager manager, legacybridge.v1122.net.minecraft.client.model.ModelBase model, float shadowSize) { super(manager, model, shadowSize); } // shortcut: no leash drawing
    // doRender as 1.12.2's generic RenderLiving<T extends EntityLiving> compiles: the EntityLiving overload, reached from the EntityLivingBase one (javac's bridge).
    @Override public void func_76986_a(legacybridge.v1122.net.minecraft.entity.EntityLivingBase e, double x, double y, double z, float yaw, float partialTicks) {
        if (e instanceof legacybridge.v1122.net.minecraft.entity.EntityLiving t) func_76986_a(t, x, y, z, yaw, partialTicks);
        else super.func_76986_a(e, x, y, z, yaw, partialTicks);
    }
    public void func_76986_a(legacybridge.v1122.net.minecraft.entity.EntityLiving e, double x, double y, double z, float yaw, float partialTicks) {
        super.func_76986_a((legacybridge.v1122.net.minecraft.entity.EntityLivingBase) e, x, y, z, yaw, partialTicks);
    }
    // ---- added by tools/stubgen --merge
    protected void func_110827_b(legacybridge.v1122.net.minecraft.entity.EntityLiving p0, double p1, double p2, double p3, float p4, float p5) {
        legacybridge.facade.Stub.hit("RenderLiving.func_110827_b(Lnet/minecraft/entity/EntityLiving;DDDFF)V");
    }
}
