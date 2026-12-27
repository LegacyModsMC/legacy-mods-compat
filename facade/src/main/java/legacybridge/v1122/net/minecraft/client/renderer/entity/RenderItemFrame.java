// Started as a GENERATED STUB (tools/stubgen); what a mod's own frame renderer (Tinkers') asks of 1.12.2's: the framed item. The game draws its own frames itself.
package legacybridge.v1122.net.minecraft.client.renderer.entity;

import legacybridge.v1122.net.minecraft.client.renderer.GlStateManager;
import legacybridge.v1122.net.minecraft.entity.item.EntityItemFrame;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class RenderItemFrame extends legacybridge.v1122.net.minecraft.client.renderer.entity.Render {
    private legacybridge.v1122.net.minecraft.client.renderer.RenderItem field_177074_h; // itemRenderer
    protected RenderItemFrame() {}
    public RenderItemFrame(RenderManager manager, legacybridge.v1122.net.minecraft.client.renderer.RenderItem items) { super(manager); field_177074_h = items; }

    /** doRender */
    public void func_76986_a(EntityItemFrame frame, double x, double y, double z, float yaw, float partialTicks) {
        legacybridge.facade.Stub.hit("RenderItemFrame.func_76986_a(Lnet/minecraft/entity/item/EntityItemFrame;DDDFF)V");
    }
    /** renderItem. shortcut: a map shows as an item, and RenderItemInFrameEvent isn't posted */
    public void func_82402_b(EntityItemFrame frame) {
        var stack = frame.func_82335_i();
        if (stack.func_190926_b()) return;
        GlStateManager.func_179094_E();
        GlStateManager.func_179114_b(frame.func_82333_j() * 360.0F / 8.0F, 0.0F, 0.0F, 1.0F);
        GlStateManager.func_179152_a(0.5F, 0.5F, 0.5F);
        field_177074_h.func_181564_a(stack, legacybridge.v1122.net.minecraft.client.renderer.block.model.ItemCameraTransforms.TransformType.FIXED);
        GlStateManager.func_179121_F();
    }
    /** renderName. shortcut: a named item's name isn't shown */
    protected void func_177067_a(EntityItemFrame frame, double x, double y, double z) {}
}
