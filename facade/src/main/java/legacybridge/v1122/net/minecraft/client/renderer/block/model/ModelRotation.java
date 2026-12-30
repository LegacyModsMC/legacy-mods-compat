// Started as a GENERATED STUB (tools/stubgen); 1.12.2's block model rotations (x then y, in quarter turns).
package legacybridge.v1122.net.minecraft.client.renderer.block.model;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public enum ModelRotation implements legacybridge.v1122.net.minecraftforge.common.model.IModelState, legacybridge.v1122.net.minecraftforge.common.model.ITransformation {
    X0_Y0, X0_Y90, X0_Y180, X0_Y270, X90_Y0, X90_Y90, X90_Y180, X90_Y270, X180_Y0, X180_Y90, X180_Y180, X180_Y270, X270_Y0, X270_Y90, X270_Y180, X270_Y270;

    /** quarter turns around x and around y */
    public int legacyBridgeQuartersX() { return ordinal() / 4; }
    public int legacyBridgeQuartersY() { return ordinal() % 4; }

    /** getModelRotation: the rotation for those degrees (multiples of 90); X0_Y0 for any other */
    public static legacybridge.v1122.net.minecraft.client.renderer.block.model.ModelRotation func_177524_a(int x, int y) {
        int qx = Math.floorMod(x, 360), qy = Math.floorMod(y, 360);
        if (qx % 90 != 0 || qy % 90 != 0) return X0_Y0;
        return values()[qx / 90 * 4 + qy / 90];
    }
    /** As 1.12.2: rotate by -x degrees around X, then -y around Y. */
    public javax.vecmath.Matrix4f getMatrix() {
        var m = new javax.vecmath.Matrix4f(); m.setIdentity();
        var r = new javax.vecmath.Matrix4f();
        r.rotX((float) Math.toRadians(-90 * legacyBridgeQuartersX())); m.mul(r);
        r.rotY((float) Math.toRadians(-90 * legacyBridgeQuartersY())); m.mul(r);
        return m;
    }
    public legacybridge.v1122.net.minecraft.util.EnumFacing rotate(legacybridge.v1122.net.minecraft.util.EnumFacing f) {
        for (int i = 0; i < legacyBridgeQuartersX(); i++) f = f.func_176732_a(legacybridge.v1122.net.minecraft.util.EnumFacing.Axis.X);
        if (f.func_176740_k() != legacybridge.v1122.net.minecraft.util.EnumFacing.Axis.Y)
            for (int i = 0; i < legacyBridgeQuartersY(); i++) f = f.func_176732_a(legacybridge.v1122.net.minecraft.util.EnumFacing.Axis.Y);
        return f;
    }
    /** rotateVertex: where a face's vertex index moves to */
    public int func_177520_a(legacybridge.v1122.net.minecraft.util.EnumFacing facing, int vertexIndex) {
        int i = vertexIndex;
        if (facing.func_176740_k() == legacybridge.v1122.net.minecraft.util.EnumFacing.Axis.X) i = (i + legacyBridgeQuartersX()) % 4;
        var f = facing;
        for (int j = 0; j < legacyBridgeQuartersX(); j++) f = f.func_176732_a(legacybridge.v1122.net.minecraft.util.EnumFacing.Axis.X);
        if (f.func_176740_k() == legacybridge.v1122.net.minecraft.util.EnumFacing.Axis.Y) i = (i + legacyBridgeQuartersY()) % 4;
        return i;
    }
    // ---- added by tools/stubgen --merge
    public legacybridge.v1122.org.lwjgl.util.vector.Matrix4f func_177525_a() {
        legacybridge.facade.Stub.hit("ModelRotation.func_177525_a()Lorg/lwjgl/util/vector/Matrix4f;");
        return null;
    }
}
