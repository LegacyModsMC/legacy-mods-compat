package legacybridge.v1122.net.minecraft.client.renderer.tileentity;

import legacybridge.v1122.net.minecraft.client.renderer.GlStateManager;

/**
 * 1.12.2's chest renderer (mods' chests that look like vanilla ones, the Aether's mimic chest): turned by metadata, the lid
 * swinging. shortcut: always a single chest, and on the game's own newer chest textures (their lid faces sit a little differently).
 */
@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class TileEntityChestRenderer extends legacybridge.v1122.net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer {
    private final legacybridge.v1122.net.minecraft.client.model.ModelChest model = new legacybridge.v1122.net.minecraft.client.model.ModelChest();

    public void func_192841_a(legacybridge.v1122.net.minecraft.tileentity.TileEntityChest tile, double x, double y, double z, float partialTicks, int destroyStage, float alpha) {
        int meta = tile.func_145831_w() == null ? 0 : tile.func_145832_p();
        java.util.Calendar now = java.util.Calendar.getInstance();
        boolean christmas = now.get(java.util.Calendar.MONTH) == java.util.Calendar.DECEMBER && now.get(java.util.Calendar.DAY_OF_MONTH) >= 24 && now.get(java.util.Calendar.DAY_OF_MONTH) <= 26;
        func_147499_a(new legacybridge.v1122.net.minecraft.util.ResourceLocation("textures/entity/chest/" + (christmas ? "christmas" : "normal") + ".png"));
        GlStateManager.func_179094_E();
        GlStateManager.func_179137_b(x, y + 1.0, z + 1.0);
        GlStateManager.func_179152_a(1F, -1F, -1F);
        GlStateManager.func_179109_b(0.5F, 0.5F, 0.5F);
        GlStateManager.func_179114_b(meta == 2 ? 180F : meta == 4 ? 90F : meta == 5 ? -90F : 0F, 0F, 1F, 0F);
        GlStateManager.func_179109_b(-0.5F, -0.5F, -0.5F);
        float open = 1F - (tile.field_145986_n + (tile.field_145989_m - tile.field_145986_n) * partialTicks);
        model.field_78234_a.field_78795_f = -((1F - open * open * open) * (float) (Math.PI / 2));
        model.func_78231_a();
        GlStateManager.func_179121_F();
    }
}
