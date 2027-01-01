package legacybridge.v1122.net.minecraft.client.renderer.block.model;

import legacybridge.v1122.org.lwjgl.util.vector.Vector3f;

public class ItemTransformVec3f implements legacybridge.v1122.net.minecraftforge.common.model.IModelState {
    public Vector3f field_178364_b;
    public Vector3f field_178365_c;
    public Vector3f field_178363_d;
    // Vanilla 1.12.2: rotation, translation, scale; DEFAULT is identity (0, 0, 1).
    public static final ItemTransformVec3f field_178366_a = new ItemTransformVec3f(
            new Vector3f(0, 0, 0),
            new Vector3f(0, 0, 0),
            new Vector3f(1, 1, 1));
    public ItemTransformVec3f(Vector3f p0, Vector3f p1, Vector3f p2) {
        field_178364_b = p0; field_178365_c = p1; field_178363_d = p2;
    }
    protected ItemTransformVec3f() {}
}
