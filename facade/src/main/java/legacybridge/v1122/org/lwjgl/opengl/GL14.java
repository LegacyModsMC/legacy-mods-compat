package legacybridge.v1122.org.lwjgl.opengl;

public class GL14 {
    protected GL14() {}
    public static void glBlendColor(float p0, float p1, float p2, float p3) {
        legacybridge.facade.client.LegacyRender.whiteBlendColor = p0 >= 1 && p1 >= 1 && p2 >= 1;
    }
}
