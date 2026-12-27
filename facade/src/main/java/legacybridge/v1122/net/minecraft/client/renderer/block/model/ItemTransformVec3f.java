// GENERATED STUB by tools/stubgen from the 1.12.2 API surface used by the target mods.
// Edit freely: stubgen never overwrites an existing file. Unimplemented members call Stub.hit(...).
package legacybridge.v1122.net.minecraft.client.renderer.block.model;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class ItemTransformVec3f implements legacybridge.v1122.net.minecraftforge.common.model.IModelState {
    public legacybridge.v1122.org.lwjgl.util.vector.Vector3f field_178364_b;
    public legacybridge.v1122.org.lwjgl.util.vector.Vector3f field_178365_c;
    public legacybridge.v1122.org.lwjgl.util.vector.Vector3f field_178363_d;
    // Vanilla 1.12.2: rotation, translation, scale; DEFAULT is identity (0, 0, 1).
    public static final ItemTransformVec3f field_178366_a = new ItemTransformVec3f(
            new legacybridge.v1122.org.lwjgl.util.vector.Vector3f(0, 0, 0),
            new legacybridge.v1122.org.lwjgl.util.vector.Vector3f(0, 0, 0),
            new legacybridge.v1122.org.lwjgl.util.vector.Vector3f(1, 1, 1));
    public ItemTransformVec3f(legacybridge.v1122.org.lwjgl.util.vector.Vector3f p0, legacybridge.v1122.org.lwjgl.util.vector.Vector3f p1, legacybridge.v1122.org.lwjgl.util.vector.Vector3f p2) {
        field_178364_b = p0; field_178365_c = p1; field_178363_d = p2;
    }
    protected ItemTransformVec3f() {}
}
