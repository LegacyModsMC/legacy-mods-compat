package legacybridge.v1122.net.minecraft.block.state;

import legacybridge.facade.Stub;
import legacybridge.v1122.net.minecraft.block.properties.IProperty;

public interface IBlockState extends IBlockBehaviors, IBlockProperties {
    default java.util.Collection func_177227_a() {
        Stub.hit("IBlockState.func_177227_a()Ljava/util/Collection;");
        return null;
    }
    default Comparable func_177229_b(IProperty p0) {
        Stub.hit("IBlockState.func_177229_b(Lnet/minecraft/block/properties/IProperty;)Ljava/lang/Comparable;");
        return null;
    }
    default IBlockState func_177226_a(IProperty p0, Comparable p1) {
        Stub.hit("IBlockState.func_177226_a(Lnet/minecraft/block/properties/IProperty;Ljava/lang/Comparable;)Lnet/minecraft/block/state/IBlockState;");
        return this;
    }
    default com.google.common.collect.ImmutableMap func_177228_b() {
        Stub.hit("IBlockState.func_177228_b()Lcom/google/common/collect/ImmutableMap;");
        return null;
    }
    default legacybridge.v1122.net.minecraft.block.Block func_177230_c() {
        Stub.hit("IBlockState.func_177230_c()Lnet/minecraft/block/Block;");
        return null;
    }
    default <T extends Comparable<T>> IBlockState func_177231_a(IProperty<T> p0) {
        Stub.hit("IBlockState.func_177231_a(Lnet/minecraft/block/properties/IProperty;)Lnet/minecraft/block/state/IBlockState;");
        return this;
    }
}
