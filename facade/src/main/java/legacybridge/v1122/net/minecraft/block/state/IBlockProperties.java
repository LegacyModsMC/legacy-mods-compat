package legacybridge.v1122.net.minecraft.block.state;

import legacybridge.facade.Stub;
import legacybridge.v1122.net.minecraft.util.EnumFacing;
import legacybridge.v1122.net.minecraft.util.math.AxisAlignedBB;
import legacybridge.v1122.net.minecraft.util.math.BlockPos;
import legacybridge.v1122.net.minecraft.world.IBlockAccess;

public interface IBlockProperties {
    default legacybridge.v1122.net.minecraft.block.material.Material func_185904_a() {
        Stub.hit("IBlockProperties.func_185904_a()Lnet/minecraft/block/material/Material;");
        return null;
    }
    default boolean func_185917_h() {
        Stub.hit("IBlockProperties.func_185917_h()Z");
        return false;
    }
    default float func_185887_b(legacybridge.v1122.net.minecraft.world.World p0, BlockPos p1) {
        Stub.hit("IBlockProperties.func_185887_b(Lnet/minecraft/world/World;Lnet/minecraft/util/math/BlockPos;)F");
        return 0F;
    }
    default IBlockState func_185899_b(IBlockAccess p0, BlockPos p1) {
        Stub.hit("IBlockProperties.func_185899_b(Lnet/minecraft/world/IBlockAccess;Lnet/minecraft/util/math/BlockPos;)Lnet/minecraft/block/state/IBlockState;");
        return null;
    }
    default boolean func_185894_c(IBlockAccess p0, BlockPos p1, EnumFacing p2) {
        Stub.hit("IBlockProperties.func_185894_c(Lnet/minecraft/world/IBlockAccess;Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/util/EnumFacing;)Z");
        return false;
    }
    default AxisAlignedBB func_185900_c(IBlockAccess p0, BlockPos p1) {
        Stub.hit("IBlockProperties.func_185900_c(Lnet/minecraft/world/IBlockAccess;Lnet/minecraft/util/math/BlockPos;)Lnet/minecraft/util/math/AxisAlignedBB;");
        return null;
    }
    default boolean doesSideBlockRendering(IBlockAccess p0, BlockPos p1, EnumFacing p2) {
        Stub.hit("IBlockProperties.doesSideBlockRendering(Lnet/minecraft/world/IBlockAccess;Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/util/EnumFacing;)Z");
        return false;
    }
    default BlockFaceShape func_193401_d(IBlockAccess p0, BlockPos p1, EnumFacing p2) {
        Stub.hit("IBlockProperties.func_193401_d(Lnet/minecraft/world/IBlockAccess;Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/util/EnumFacing;)Lnet/minecraft/block/state/BlockFaceShape;");
        return null;
    }
    /** isOpaqueCube (not called by the target mods directly; Block's constructor needs it) */
    default boolean func_185914_p() {
        Stub.hit("IBlockProperties.func_185914_p()Z");
        return false;
    }
    default boolean func_185913_b() {
        Stub.hit("IBlockProperties.func_185913_b()Z");
        return false;
    }
    default IBlockState func_185907_a(legacybridge.v1122.net.minecraft.util.Rotation p0) {
        Stub.hit("IBlockProperties.func_185907_a(Lnet/minecraft/util/Rotation;)Lnet/minecraft/block/state/IBlockState;");
        return null;
    }
    default legacybridge.v1122.net.minecraft.util.EnumBlockRenderType func_185901_i() {
        Stub.hit("IBlockProperties.func_185901_i()Lnet/minecraft/util/EnumBlockRenderType;");
        return null;
    }
    default boolean func_185897_m() {
        Stub.hit("IBlockProperties.func_185897_m()Z");
        return false;
    }
    /** getCollisionBoundingBox: the block's own box; none (null) where nothing stops movement (air, liquids, plants), as 1.12's BlockAir/BlockLiquid/BlockBush */
    default AxisAlignedBB func_185890_d(IBlockAccess p0, BlockPos p1) {
        if (!(this instanceof IBlockState s) || s.func_185904_a() == null || !s.func_185904_a().func_76230_c()) return null;
        return s.func_177230_c().func_180646_a(s, p0, p1);
    }
    default boolean isSideSolid(IBlockAccess p0, BlockPos p1, EnumFacing p2) {
        Stub.hit("IBlockProperties.isSideSolid(Lnet/minecraft/world/IBlockAccess;Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/util/EnumFacing;)Z");
        return false;
    }
    default boolean func_185896_q() {
        return this instanceof IBlockState b && b.func_177230_c().func_185481_k(b); // isTopSolid
    }
    default int func_185889_a(IBlockAccess p0, BlockPos p1) {
        Stub.hit("IBlockProperties.func_185889_a(Lnet/minecraft/world/IBlockAccess;Lnet/minecraft/util/math/BlockPos;)I");
        return 0;
    }
    /** canEntitySpawn: asks the block, as 1.12.2 (the Aether's animals need it to stand on its grass) */
    default boolean func_189884_a(legacybridge.v1122.net.minecraft.entity.Entity p0) {
        return !(this instanceof IBlockState s) || s.func_177230_c().func_189872_a(s, p0);
    }
    /** addCollisionBoxToList */
    default void func_185908_a(legacybridge.v1122.net.minecraft.world.World p0, BlockPos p1, AxisAlignedBB p2, java.util.List p3, legacybridge.v1122.net.minecraft.entity.Entity p4, boolean p5) {
        if (this instanceof IBlockState s && s.func_185904_a() != null && s.func_185904_a().func_76230_c()) s.func_177230_c().func_185477_a(s, p0, p1, p2, p3, p4, p5);
    }
}
