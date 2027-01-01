package legacybridge.v1122.net.minecraft.client.renderer;

public class ActiveRenderInfo {
    // rotationX, rotationXZ, rotationZ, rotationYZ, rotationXY: how a particle's quad turns to face the camera
    private static float x, xz, z, yz, xy;
    public static float func_178808_b() { return x; }
    public static float func_178809_c() { return xz; }
    public static float func_178803_d() { return z; }
    public static float func_178805_e() { return yz; }
    public static float func_178807_f() { return xy; }
    /** 1.12.2's updateRenderInfo, from the real camera's angles each frame (a front view's are already turned round). */
    public static void legacyBridgeCamera(float yaw, float pitch) {
        double y = Math.toRadians(yaw), p = Math.toRadians(pitch);
        x = (float) Math.cos(y);
        z = (float) Math.sin(y);
        yz = -z * (float) Math.sin(p);
        xy = x * (float) Math.sin(p);
        xz = (float) Math.cos(p);
    }
    /** position: the camera (set by whoever draws); end-portal style effects read it */
    public static legacybridge.v1122.net.minecraft.util.math.Vec3d field_178811_e = new legacybridge.v1122.net.minecraft.util.math.Vec3d(0, 0, 0);
    public ActiveRenderInfo() {}
}
