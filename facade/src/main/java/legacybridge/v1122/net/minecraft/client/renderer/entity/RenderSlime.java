// Started as a GENERATED STUB (tools/stubgen); hand-implemented to 1.12.2 (constants read from the client jar).
package legacybridge.v1122.net.minecraft.client.renderer.entity;

import legacybridge.v1122.net.minecraft.client.renderer.GlStateManager;
import legacybridge.v1122.net.minecraft.entity.EntityLiving;
import legacybridge.v1122.net.minecraft.entity.EntityLivingBase;
import legacybridge.v1122.net.minecraft.entity.monster.EntitySlime;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class RenderSlime extends RenderLiving {
    private static final legacybridge.v1122.net.minecraft.util.ResourceLocation field_110897_a =
            new legacybridge.v1122.net.minecraft.util.ResourceLocation("textures/entity/slime/slime.png"); // SLIME_TEXTURES

    public RenderSlime(RenderManager manager) {
        super(manager, new legacybridge.v1122.net.minecraft.client.model.ModelSlime(16), 0.25F);
        func_177094_a(new legacybridge.v1122.net.minecraft.client.renderer.entity.layers.LayerSlimeGel(this));
    }
    protected RenderSlime() {}

    // doRender as 1.12.2's RenderSlime (a RenderLiving<EntitySlime>) compiles: the EntitySlime overload, reached through javac's bridge.
    @Override public void func_76986_a(EntityLiving e, double x, double y, double z, float yaw, float partialTicks) {
        if (e instanceof EntitySlime s) func_76986_a(s, x, y, z, yaw, partialTicks);
        else super.func_76986_a(e, x, y, z, yaw, partialTicks);
    }
    /** doRender: the shadow grows with the slime */
    public void func_76986_a(EntitySlime e, double x, double y, double z, float yaw, float partialTicks) {
        field_76989_e = 0.25F * (float) e.func_70809_q();
        super.func_76986_a((EntityLiving) e, x, y, z, yaw, partialTicks);
    }

    @Override protected void func_77041_b(EntityLivingBase e, float partialTicks) {
        if (e instanceof EntitySlime s) func_77041_b(s, partialTicks);
    }
    /** preRenderCallback: size and squish */
    protected void func_77041_b(EntitySlime e, float partialTicks) {
        GlStateManager.func_179152_a(0.999F, 0.999F, 0.999F);
        float size = (float) e.func_70809_q();
        float squish = (e.field_70812_c + (e.field_70811_b - e.field_70812_c) * partialTicks) / (size * 0.5F + 1.0F);
        float f = 1.0F / (squish + 1.0F);
        GlStateManager.func_179152_a(f * size, 1.0F / f * size, f * size);
    }

    @Override protected legacybridge.v1122.net.minecraft.util.ResourceLocation func_110775_a(legacybridge.v1122.net.minecraft.entity.Entity e) {
        return e instanceof EntitySlime s ? func_110775_a(s) : null;
    }
    /** getEntityTexture */
    protected legacybridge.v1122.net.minecraft.util.ResourceLocation func_110775_a(EntitySlime e) { return field_110897_a; }
}
