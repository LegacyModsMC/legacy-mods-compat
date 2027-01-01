// Started as a GENERATED STUB (tools/stubgen); hand-implemented to 1.12.2 semantics (pure data).
package legacybridge.v1122.net.minecraft.block.properties;

import legacybridge.facade.Stub;

/** A block-state property. Generic as in 1.12.2 so erased signatures (and javac bridges) match. */
public interface IProperty<T extends Comparable<T>> {
    /** getName */
    default String func_177701_a() {
        Stub.hit("IProperty.func_177701_a()Ljava/lang/String;");
        return null;
    }
    /** getAllowedValues */
    default java.util.Collection<T> func_177700_c() {
        Stub.hit("IProperty.func_177700_c()Ljava/util/Collection;");
        return null;
    }
    /** getValueClass */
    default Class<T> func_177699_b() {
        Stub.hit("IProperty.func_177699_b()Ljava/lang/Class;");
        return null;
    }
    /** parseValue */
    default com.google.common.base.Optional<T> func_185929_b(String p0) {
        Stub.hit("IProperty.func_185929_b(Ljava/lang/String;)Lcom/google/common/base/Optional;");
        return null;
    }
    /** getName(value) */
    default String func_177702_a(T p0) {
        Stub.hit("IProperty.func_177702_a(Ljava/lang/Comparable;)Ljava/lang/String;");
        return null;
    }
}
