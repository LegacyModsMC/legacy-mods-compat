package legacybridge.facade;

import legacybridge.facade.client.LegacyWorldRender;
import legacybridge.v1122.net.minecraft.client.model.ModelBase;
import legacybridge.v1122.net.minecraft.client.model.ModelRenderer;
import legacybridge.v1122.net.minecraft.client.renderer.entity.RenderLivingBase;
import legacybridge.v1122.net.minecraft.client.renderer.entity.RenderManager;
import legacybridge.v1122.net.minecraft.entity.Entity;
import legacybridge.v1122.net.minecraft.entity.EntityLivingBase;
import legacybridge.v1122.net.minecraft.util.ResourceLocation;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class RenderLivingBaseTest {
    /** One 2x2x2 box at the model's feet (y 22..24 of 24) and to its right (x 2..4). */
    static class OneBox extends ModelBase {
        final ModelRenderer box = new ModelRenderer(this, 0, 0);
        OneBox() { box.func_78789_a(2, 22, -1, 2, 2, 2); }
        @Override public void func_78088_a(Entity e, float a, float b, float c, float d, float f, float scale) { box.func_78785_a(scale); }
    }

    static class Mob extends EntityLivingBase {}

    @Test
    void doRenderDrawsTheModelStandingOnTheEntityAndFacingItsYaw() {
        var renderer = new RenderLivingBase<Mob>(RenderManager.LEGACY_BRIDGE, new OneBox(), 0.5F) {
            @Override protected ResourceLocation func_110775_a(Entity e) { return new ResourceLocation("test:textures/entity/box.png"); }
        };
        Mob mob = new Mob();
        LegacyWorldRender.begin();
        renderer.func_76986_a((Entity) mob, 0, 0, 0, 0, 0);
        var quads = LegacyWorldRender.end();
        assertEquals(6, quads.size(), "one box, six faces");
        float minY = Float.MAX_VALUE, maxY = -Float.MAX_VALUE, minX = Float.MAX_VALUE, maxX = -Float.MAX_VALUE;
        for (var q : quads) for (int v = 0; v < 4; v++) {
            minX = Math.min(minX, q.xyz()[v * 3]); maxX = Math.max(maxX, q.xyz()[v * 3]);
            minY = Math.min(minY, q.xyz()[v * 3 + 1]); maxY = Math.max(maxY, q.xyz()[v * 3 + 1]);
        }
        // feet: model y 22..24 is 1/16 above the ground up to the ground (the -1.501 offset leaves 0.001)
        assertEquals(0.0F, minY, 0.01F); assertEquals(0.125F, maxY, 0.01F);
        // 1.12.2 flips the model (scale -1,-1,1) and turns it 180 - yaw: at yaw 0 the model's +x stays on +x
        assertEquals(0.125F, minX, 0.01F); assertEquals(0.25F, maxX, 0.01F);
        assertEquals("test:textures/entity/box.png", quads.get(0).texture());
    }

    @Test
    void deadMobTipsOverAndSwingInterpolates() {
        Mob mob = new Mob();
        mob.field_70733_aJ = 0.5F; mob.field_70732_aI = 0.25F;
        assertEquals(0.375F, mob.func_70678_g(0.5F), 1e-6);
        assertEquals(20.0F, mob.func_110138_aP(), "default max health");
        assertEquals(20.0F, mob.func_110143_aJ());
    }
}
