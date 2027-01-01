package legacybridge.v1122.net.minecraft.client.renderer.block.model;

public class ItemCameraTransforms {
    public static final ItemCameraTransforms field_178357_a = new ItemCameraTransforms(
            ItemTransformVec3f.field_178366_a, ItemTransformVec3f.field_178366_a, ItemTransformVec3f.field_178366_a, ItemTransformVec3f.field_178366_a,
            ItemTransformVec3f.field_178366_a, ItemTransformVec3f.field_178366_a, ItemTransformVec3f.field_178366_a, ItemTransformVec3f.field_178366_a);
    protected ItemCameraTransforms() {}

    public enum TransformType implements legacybridge.v1122.net.minecraftforge.common.model.IModelPart {
        NONE, THIRD_PERSON_LEFT_HAND, THIRD_PERSON_RIGHT_HAND, FIRST_PERSON_LEFT_HAND, FIRST_PERSON_RIGHT_HAND, HEAD, GUI, GROUND, FIXED;
    }
    public ItemTransformVec3f field_188036_k;
    public ItemTransformVec3f field_188037_l;
    public ItemTransformVec3f field_188038_m;
    public ItemTransformVec3f field_188039_n;
    public ItemTransformVec3f field_178353_d;
    public ItemTransformVec3f field_178354_e;
    public ItemTransformVec3f field_181699_o;
    public ItemTransformVec3f field_181700_p;
    public ItemCameraTransforms(ItemTransformVec3f p0, ItemTransformVec3f p1, ItemTransformVec3f p2, ItemTransformVec3f p3, ItemTransformVec3f p4, ItemTransformVec3f p5, ItemTransformVec3f p6, ItemTransformVec3f p7) {
        // shortcut: constructor order assumed thirdLeft, thirdRight, firstLeft, firstRight, head, gui, ground, fixed (SRG k,l,m,n,d,e,o,p); verify against the 1.12.2 jar if a mod's hand looks swapped
        field_188036_k = p0; field_188037_l = p1; field_188038_m = p2; field_188039_n = p3;
        field_178353_d = p4; field_178354_e = p5; field_181699_o = p6; field_181700_p = p7;
    }
    // getTransform(TransformType)
    public ItemTransformVec3f func_181688_b(TransformType t) {
        switch (t) {
            case THIRD_PERSON_LEFT_HAND: return field_188036_k;
            case THIRD_PERSON_RIGHT_HAND: return field_188037_l;
            case FIRST_PERSON_LEFT_HAND: return field_188038_m;
            case FIRST_PERSON_RIGHT_HAND: return field_188039_n;
            case HEAD: return field_178353_d;
            case GUI: return field_178354_e;
            case GROUND: return field_181699_o;
            case FIXED: return field_181700_p;
            default: return ItemTransformVec3f.field_178366_a;
        }
    }
}
