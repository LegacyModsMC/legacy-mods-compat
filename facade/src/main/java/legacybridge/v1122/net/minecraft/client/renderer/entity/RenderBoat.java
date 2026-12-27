// Started as a GENERATED STUB (tools/stubgen); now 1.12.2's RenderBoat (D20 note "boats and riding").
package legacybridge.v1122.net.minecraft.client.renderer.entity;

import legacybridge.v1122.net.minecraft.client.renderer.GlStateManager;
import legacybridge.v1122.net.minecraft.entity.item.EntityBoat;
import legacybridge.v1122.net.minecraft.util.ResourceLocation;

/** 1.12.2's boat renderer: ModelBoat turned to the boat's yaw, wobbling after a hit, with the texture of its wood (mods override getEntityTexture). */
@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class RenderBoat extends Render {
    private static final ResourceLocation[] field_110782_f = {
            new ResourceLocation("textures/entity/boat/boat_oak.png"), new ResourceLocation("textures/entity/boat/boat_spruce.png"),
            new ResourceLocation("textures/entity/boat/boat_birch.png"), new ResourceLocation("textures/entity/boat/boat_jungle.png"),
            new ResourceLocation("textures/entity/boat/boat_acacia.png"), new ResourceLocation("textures/entity/boat/boat_darkoak.png")};
    protected legacybridge.v1122.net.minecraft.client.model.ModelBase field_76998_a = new legacybridge.v1122.net.minecraft.client.model.ModelBoat(); // modelBoat

    public RenderBoat(RenderManager manager) {
        super(manager);
        field_76989_e = 0.5F;
    }

    @Override public void func_76986_a(legacybridge.v1122.net.minecraft.entity.Entity e, double x, double y, double z, float yaw, float partialTicks) {
        EntityBoat boat = (EntityBoat) e;
        GlStateManager.func_179094_E();
        func_188309_a(x, y, z);
        func_188311_a(boat, yaw, partialTicks);
        func_180548_c(boat);
        field_76998_a.func_78088_a(boat, partialTicks, 0.0F, -0.1F, 0.0F, 0.0F, 0.0625F);
        GlStateManager.func_179121_F();
        super.func_76986_a(e, x, y, z, yaw, partialTicks);
    }

    /** setupRotation: yaw, the hit wobble, and the model's upside-down axes */
    public void func_188311_a(EntityBoat boat, float yaw, float partialTicks) {
        GlStateManager.func_179114_b(180.0F - yaw, 0.0F, 1.0F, 0.0F);
        float hit = boat.func_70268_h() - partialTicks, damage = Math.max(0.0F, boat.func_70271_g() - partialTicks);
        if (hit > 0.0F) GlStateManager.func_179114_b(legacybridge.v1122.net.minecraft.util.math.MathHelper.func_76126_a(hit) * hit * damage / 10.0F * boat.func_70267_i(), 1.0F, 0.0F, 0.0F);
        GlStateManager.func_179152_a(-1.0F, -1.0F, 1.0F);
    }

    /** setupTranslation */
    public void func_188309_a(double x, double y, double z) { GlStateManager.func_179109_b((float) x, (float) y + 0.375F, (float) z); }

    protected ResourceLocation func_110775_a(EntityBoat boat) { return field_110782_f[boat.func_184453_r().ordinal()]; }
    @Override protected ResourceLocation func_110775_a(legacybridge.v1122.net.minecraft.entity.Entity e) { return func_110775_a((EntityBoat) e); }

    protected RenderBoat() {}
}
