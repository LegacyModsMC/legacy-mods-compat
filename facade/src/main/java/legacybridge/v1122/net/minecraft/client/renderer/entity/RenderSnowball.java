// Started as a GENERATED STUB (tools/stubgen); now 1.12.2's RenderSnowball (an item that always faces the camera).
package legacybridge.v1122.net.minecraft.client.renderer.entity;

import legacybridge.v1122.net.minecraft.client.renderer.GlStateManager;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class RenderSnowball<T> extends Render {
    protected legacybridge.v1122.net.minecraft.item.Item field_177084_a;                 // item
    private legacybridge.v1122.net.minecraft.client.renderer.RenderItem field_177083_e;   // itemRenderer
    public RenderSnowball(RenderManager manager, legacybridge.v1122.net.minecraft.item.Item item, legacybridge.v1122.net.minecraft.client.renderer.RenderItem itemRenderer) {
        super(manager);
        field_177084_a = item;
        field_177083_e = itemRenderer;
    }
    /** doRender, as 1.12.2. shortcut: always first-person view (no third-person front flip) */
    @Override public void func_76986_a(legacybridge.v1122.net.minecraft.entity.Entity e, double x, double y, double z, float yaw, float partialTicks) {
        GlStateManager.func_179094_E();
        GlStateManager.func_179109_b((float) x, (float) y, (float) z);
        GlStateManager.func_179114_b(-field_76990_c.field_78735_i, 0F, 1F, 0F);
        GlStateManager.func_179114_b(field_76990_c.field_78732_j, 1F, 0F, 0F);
        GlStateManager.func_179114_b(180F, 0F, 1F, 0F);
        func_110776_a(legacybridge.v1122.net.minecraft.client.renderer.texture.TextureMap.field_110575_b);
        field_177083_e.func_181564_a(func_177082_d(e), legacybridge.v1122.net.minecraft.client.renderer.block.model.ItemCameraTransforms.TransformType.GROUND);
        GlStateManager.func_179121_F();
        super.func_76986_a(e, x, y, z, yaw, partialTicks);
    }
    /** getStackToRender */
    public legacybridge.v1122.net.minecraft.item.ItemStack func_177082_d(legacybridge.v1122.net.minecraft.entity.Entity e) { return new legacybridge.v1122.net.minecraft.item.ItemStack(field_177084_a); }
    @Override protected legacybridge.v1122.net.minecraft.util.ResourceLocation func_110775_a(legacybridge.v1122.net.minecraft.entity.Entity e) { return legacybridge.v1122.net.minecraft.client.renderer.texture.TextureMap.field_110575_b; }
    protected RenderSnowball() {}
}
