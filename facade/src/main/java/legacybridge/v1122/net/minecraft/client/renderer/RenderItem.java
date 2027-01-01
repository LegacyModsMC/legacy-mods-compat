package legacybridge.v1122.net.minecraft.client.renderer;

import legacybridge.facade.client.LegacyRender;
import legacybridge.v1122.net.minecraft.client.renderer.block.model.IBakedModel;
import legacybridge.v1122.net.minecraft.client.renderer.texture.TextureManager;
import legacybridge.v1122.net.minecraft.entity.EntityLivingBase;
import legacybridge.v1122.net.minecraft.item.ItemStack;

public class RenderItem implements legacybridge.v1122.net.minecraft.client.resources.IResourceManagerReloadListener {
    /** getItemModelMesher */
    public ItemModelMesher func_175037_a() { return ItemModelMesher.LEGACY_BRIDGE; }
    public static final RenderItem LEGACY_BRIDGE = new RenderItem();
    /** renderItemIntoGUI */
    public void func_175042_a(ItemStack s, int x, int y) { var d = LegacyRender.draw(); if (d != null && s != null && !s.func_190926_b()) d.item(s, x, y); }
    /** renderItemAndEffectIntoGUI */
    public void func_180450_b(ItemStack s, int x, int y) { func_175042_a(s, x, y); }
    /** renderItemOverlayIntoGUI */
    public void func_180453_a(legacybridge.v1122.net.minecraft.client.gui.FontRenderer f, ItemStack s, int x, int y, String text) { var d = LegacyRender.draw(); if (d != null && s != null && !s.func_190926_b()) d.itemDecorations(s, x, y, text); }
    protected RenderItem() {}
    /** renderItem(stack, transform): in the world (an entity or tile entity renderer), the item's model at the current matrix (D20 note "mod entities") */
    public void func_181564_a(ItemStack s, legacybridge.v1122.net.minecraft.client.renderer.block.model.ItemCameraTransforms.TransformType t) {
        if (s == null || s.func_190926_b()) return;
        var d = LegacyRender.draw();
        if (d == null || legacybridge.facade.client.LegacyWorldRender.active()) { legacybridge.facade.client.LegacyWorldRender.item(s, t == null ? "NONE" : t.name()); return; }
        // in a window (Logistics Pipes' request list): 1.12.2's item is one unit big, centred and y up, the caller having scaled by 16, -16
        d.push(); d.scale(1 / 16F, -1 / 16F); d.item(s, -8, -8); d.pop();
    }
    /** renderItem(stack, model): the stack's own model, whatever model is passed (Tinkers' casting table and smeltery pass the one of func_184393_a) */
    public void func_180454_a(ItemStack p0, IBakedModel p1) {
        if (p1 == null || !p1.func_188618_c()) { func_181564_a(p0, null); return; }
        var own = p0.func_77973_b().legacyBridgeItemRenderer; // isBuiltInRenderer: the item's own renderer draws, nothing without one
        if (own == null) return;
        GlStateManager.func_179094_E();
        GlStateManager.func_179109_b(-0.5F, -0.5F, -0.5F);
        own.func_192838_a(p0, 1F);
        GlStateManager.func_179121_F();
    }
    public void func_184391_a(EntityLivingBase e, ItemStack s, int x, int y) { func_175042_a(s, x, y); }
    /** renderItemOverlays */
    public void func_175030_a(legacybridge.v1122.net.minecraft.client.gui.FontRenderer f, ItemStack s, int x, int y) { func_180453_a(f, s, x, y, null); }
    public float field_77023_b;
    public IBakedModel func_184393_a(ItemStack p0, legacybridge.v1122.net.minecraft.world.World p1, EntityLivingBase p2) {
        return ITEM_MODEL; // getItemModelWithOverrides, never null in 1.12.2
    }
    /** shortcut: one flat stand-in for every stack (renderItem draws the stack's own model); give the real model when a mod reads its quads */
    private static final IBakedModel ITEM_MODEL = new IBakedModel() {
        @Override public boolean func_177556_c() { return false; } // isGui3d
    };
    public void func_191962_a(ItemStack p0, int p1, int p2, IBakedModel p3) {
        func_175042_a(p0, p1, p2); // renderItemModelIntoGUI: the stack's own model, as func_180454_a
    }
    public RenderItem(TextureManager p0, legacybridge.v1122.net.minecraft.client.renderer.block.model.ModelManager p1, legacybridge.v1122.net.minecraft.client.renderer.color.ItemColors p2) { field_175057_n = p0; field_184395_f = p2; } // the mesher stays the bridge's (CodeChickenLib's CCRenderItem subclasses this)
    public void func_184392_a(ItemStack p0, EntityLivingBase p1, legacybridge.v1122.net.minecraft.client.renderer.block.model.ItemCameraTransforms.TransformType p2, boolean p3) {
        func_181564_a(p0, p2); // renderItem, held by someone
    }
    public ItemModelMesher field_175059_m = ItemModelMesher.LEGACY_BRIDGE; // itemModelMesher
    public TextureManager field_175057_n = TextureManager.LEGACY_BRIDGE; // textureManager
    public legacybridge.v1122.net.minecraft.client.renderer.color.ItemColors field_184395_f;
    public void func_191961_a(IBakedModel p0, ItemStack p1) {
        // renderModel(model, stack): the model's quads at the current matrix, in the item's colours
        var buffer = Tessellator.func_178181_a().func_178180_c();
        buffer.func_181668_a(7, legacybridge.v1122.net.minecraft.client.renderer.vertex.DefaultVertexFormats.field_176599_b);
        for (int side = 0; side <= 6; side++)
            for (Object o : p0.func_188616_a(null, side == 6 ? null : legacybridge.v1122.net.minecraft.util.EnumFacing.values()[side], 0L)) {
                var q = (legacybridge.v1122.net.minecraft.client.renderer.block.model.BakedQuad) o;
                int tint = q.func_178212_b() ? legacybridge.v1122.net.minecraft.client.Minecraft.func_71410_x().getItemColors().func_186728_a(p1, q.func_178211_c()) : -1;
                buffer.legacyBridgeQuad(q, 0, 0, 0, 0xFF000000 | tint, -1);
            }
        Tessellator.func_178181_a().func_78381_a();
    }
}
