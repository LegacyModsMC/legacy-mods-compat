package legacybridge.v1122.net.minecraft.client.renderer;

import legacybridge.v1122.net.minecraft.client.gui.MapItemRenderer;

public class EntityRenderer implements legacybridge.v1122.net.minecraft.client.resources.IResourceManagerReloadListener {
    public static boolean field_78517_a;
    public void func_175072_h() {
        legacybridge.facade.client.LegacyWorldRender.lightmapOn(false); // disableLightmap
    }
    public void func_180436_i() {
        legacybridge.facade.client.LegacyWorldRender.lightmapOn(true); // enableLightmap
    }
    protected EntityRenderer() {}
    public legacybridge.v1122.net.minecraft.client.Minecraft field_78531_r;
    public float field_78530_s;
    public ItemRenderer field_78516_c;
    public float field_78491_C;
    public boolean field_78500_U;
    public int field_175079_V;
    public boolean field_175078_W;
    public double field_78503_V;
    public double field_78502_W;
    public double field_78509_X;
    /** fogColorRed, fogColorGreen, fogColorBlue */
    public float field_175080_Q, field_175082_R, field_175081_S;
    public MapItemRenderer mapItemRenderer = new MapItemRenderer();
    /** getMapItemRenderer */
    public MapItemRenderer func_147701_i() { return mapItemRenderer; }
    public static int field_78515_b;
    /** setupOverlayRendering: windows and overlays are drawn that way already */
    public void func_78478_c() {}
}
