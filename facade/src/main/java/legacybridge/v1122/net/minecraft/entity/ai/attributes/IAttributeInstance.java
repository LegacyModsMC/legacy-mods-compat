package legacybridge.v1122.net.minecraft.entity.ai.attributes;

import legacybridge.facade.Stub;

public interface IAttributeInstance {
    default boolean func_180374_a(AttributeModifier p0) {
        Stub.hit("IAttributeInstance.func_180374_a(Lnet/minecraft/entity/ai/attributes/AttributeModifier;)Z");
        return false;
    }
    default void func_111121_a(AttributeModifier p0) {
        Stub.hit("IAttributeInstance.func_111121_a(Lnet/minecraft/entity/ai/attributes/AttributeModifier;)V");
    }
    default void func_111124_b(AttributeModifier p0) {
        Stub.hit("IAttributeInstance.func_111124_b(Lnet/minecraft/entity/ai/attributes/AttributeModifier;)V");
    }
    default double func_111126_e() {
        Stub.hit("IAttributeInstance.func_111126_e()D");
        return 0D;
    }
    /** getAttribute */
    default IAttribute func_111123_a() { Stub.hit("IAttributeInstance.func_111123_a()"); return null; }
    /** getBaseValue */
    default double func_111125_b() { Stub.hit("IAttributeInstance.func_111125_b()"); return 0D; }
    /** setBaseValue */
    default void func_111128_a(double v) { Stub.hit("IAttributeInstance.func_111128_a(D)"); }
    default AttributeModifier func_111127_a(java.util.UUID p0) {
        Stub.hit("IAttributeInstance.func_111127_a(Ljava/util/UUID;)Lnet/minecraft/entity/ai/attributes/AttributeModifier;");
        return null;
    }
}
