// GENERATED STUB by tools/stubgen from the 1.12.2 API surface used by the target mods.
// Edit freely: stubgen never overwrites an existing file. Unimplemented members call Stub.hit(...).
package legacybridge.v1122.net.minecraft.block.state;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public interface IBlockProperties {
    default legacybridge.v1122.net.minecraft.block.material.Material func_185904_a() {
        legacybridge.facade.Stub.hit("IBlockProperties.func_185904_a()Lnet/minecraft/block/material/Material;");
        return null;
    }
    default boolean func_185916_f() {
        legacybridge.facade.Stub.hit("IBlockProperties.func_185916_f()Z");
        return false;
    }
    default legacybridge.v1122.net.minecraft.block.material.MapColor func_185909_g(legacybridge.v1122.net.minecraft.world.IBlockAccess p0, legacybridge.v1122.net.minecraft.util.math.BlockPos p1) {
        legacybridge.facade.Stub.hit("IBlockProperties.func_185909_g(Lnet/minecraft/world/IBlockAccess;Lnet/minecraft/util/math/BlockPos;)Lnet/minecraft/block/material/MapColor;");
        return null;
    }
    default boolean func_185917_h() {
        legacybridge.facade.Stub.hit("IBlockProperties.func_185917_h()Z");
        return false;
    }
    default float func_185887_b(legacybridge.v1122.net.minecraft.world.World p0, legacybridge.v1122.net.minecraft.util.math.BlockPos p1) {
        legacybridge.facade.Stub.hit("IBlockProperties.func_185887_b(Lnet/minecraft/world/World;Lnet/minecraft/util/math/BlockPos;)F");
        return 0F;
    }
    default float func_185903_a(legacybridge.v1122.net.minecraft.entity.player.EntityPlayer p0, legacybridge.v1122.net.minecraft.world.World p1, legacybridge.v1122.net.minecraft.util.math.BlockPos p2) {
        legacybridge.facade.Stub.hit("IBlockProperties.func_185903_a(Lnet/minecraft/entity/player/EntityPlayer;Lnet/minecraft/world/World;Lnet/minecraft/util/math/BlockPos;)F");
        return 0F;
    }
    default legacybridge.v1122.net.minecraft.block.state.IBlockState func_185899_b(legacybridge.v1122.net.minecraft.world.IBlockAccess p0, legacybridge.v1122.net.minecraft.util.math.BlockPos p1) {
        legacybridge.facade.Stub.hit("IBlockProperties.func_185899_b(Lnet/minecraft/world/IBlockAccess;Lnet/minecraft/util/math/BlockPos;)Lnet/minecraft/block/state/IBlockState;");
        return null;
    }
    default boolean func_185894_c(legacybridge.v1122.net.minecraft.world.IBlockAccess p0, legacybridge.v1122.net.minecraft.util.math.BlockPos p1, legacybridge.v1122.net.minecraft.util.EnumFacing p2) {
        legacybridge.facade.Stub.hit("IBlockProperties.func_185894_c(Lnet/minecraft/world/IBlockAccess;Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/util/EnumFacing;)Z");
        return false;
    }
    default legacybridge.v1122.net.minecraft.util.math.AxisAlignedBB func_185900_c(legacybridge.v1122.net.minecraft.world.IBlockAccess p0, legacybridge.v1122.net.minecraft.util.math.BlockPos p1) {
        legacybridge.facade.Stub.hit("IBlockProperties.func_185900_c(Lnet/minecraft/world/IBlockAccess;Lnet/minecraft/util/math/BlockPos;)Lnet/minecraft/util/math/AxisAlignedBB;");
        return null;
    }
    default boolean doesSideBlockRendering(legacybridge.v1122.net.minecraft.world.IBlockAccess p0, legacybridge.v1122.net.minecraft.util.math.BlockPos p1, legacybridge.v1122.net.minecraft.util.EnumFacing p2) {
        legacybridge.facade.Stub.hit("IBlockProperties.doesSideBlockRendering(Lnet/minecraft/world/IBlockAccess;Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/util/EnumFacing;)Z");
        return false;
    }
    default legacybridge.v1122.net.minecraft.block.state.BlockFaceShape func_193401_d(legacybridge.v1122.net.minecraft.world.IBlockAccess p0, legacybridge.v1122.net.minecraft.util.math.BlockPos p1, legacybridge.v1122.net.minecraft.util.EnumFacing p2) {
        legacybridge.facade.Stub.hit("IBlockProperties.func_193401_d(Lnet/minecraft/world/IBlockAccess;Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/util/EnumFacing;)Lnet/minecraft/block/state/BlockFaceShape;");
        return null;
    }
    /** isOpaqueCube (not called by the target mods directly; Block's constructor needs it) */
    default boolean func_185914_p() {
        legacybridge.facade.Stub.hit("IBlockProperties.func_185914_p()Z");
        return false;
    }
    // ---- added by tools/stubgen --merge
    default boolean func_185913_b() {
        legacybridge.facade.Stub.hit("IBlockProperties.func_185913_b()Z");
        return false;
    }
    default legacybridge.v1122.net.minecraft.block.state.IBlockState func_185907_a(legacybridge.v1122.net.minecraft.util.Rotation p0) {
        legacybridge.facade.Stub.hit("IBlockProperties.func_185907_a(Lnet/minecraft/util/Rotation;)Lnet/minecraft/block/state/IBlockState;");
        return null;
    }
    default legacybridge.v1122.net.minecraft.util.EnumBlockRenderType func_185901_i() {
        legacybridge.facade.Stub.hit("IBlockProperties.func_185901_i()Lnet/minecraft/util/EnumBlockRenderType;");
        return null;
    }
    default boolean func_185897_m() {
        legacybridge.facade.Stub.hit("IBlockProperties.func_185897_m()Z");
        return false;
    }
    default boolean func_185912_n() {
        legacybridge.facade.Stub.hit("IBlockProperties.func_185912_n()Z");
        return false;
    }
    /** getCollisionBoundingBox: the block's own box; none (null) where nothing stops movement (air, liquids, plants), as 1.12's BlockAir/BlockLiquid/BlockBush */
    default legacybridge.v1122.net.minecraft.util.math.AxisAlignedBB func_185890_d(legacybridge.v1122.net.minecraft.world.IBlockAccess p0, legacybridge.v1122.net.minecraft.util.math.BlockPos p1) {
        if (!(this instanceof IBlockState s) || s.func_185904_a() == null || !s.func_185904_a().func_76230_c()) return null;
        return s.func_177230_c().func_180646_a(s, p0, p1);
    }
    default boolean isSideSolid(legacybridge.v1122.net.minecraft.world.IBlockAccess p0, legacybridge.v1122.net.minecraft.util.math.BlockPos p1, legacybridge.v1122.net.minecraft.util.EnumFacing p2) {
        legacybridge.facade.Stub.hit("IBlockProperties.isSideSolid(Lnet/minecraft/world/IBlockAccess;Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/util/EnumFacing;)Z");
        return false;
    }
    // ---- added by tools/stubgen --merge
    default int getLightOpacity(legacybridge.v1122.net.minecraft.world.IBlockAccess p0, legacybridge.v1122.net.minecraft.util.math.BlockPos p1) {
        legacybridge.facade.Stub.hit("IBlockProperties.getLightOpacity(Lnet/minecraft/world/IBlockAccess;Lnet/minecraft/util/math/BlockPos;)I");
        return 0;
    }
    // ---- added by tools/stubgen --merge
    default legacybridge.v1122.net.minecraft.util.math.AxisAlignedBB func_185918_c(legacybridge.v1122.net.minecraft.world.World p0, legacybridge.v1122.net.minecraft.util.math.BlockPos p1) {
        legacybridge.facade.Stub.hit("IBlockProperties.func_185918_c(Lnet/minecraft/world/World;Lnet/minecraft/util/math/BlockPos;)Lnet/minecraft/util/math/AxisAlignedBB;");
        return null;
    }
    // ---- added by tools/stubgen --merge
    default boolean func_185915_l() {
        legacybridge.facade.Stub.hit("IBlockProperties.func_185915_l()Z");
        return false;
    }
    default int func_185888_a(legacybridge.v1122.net.minecraft.world.World p0, legacybridge.v1122.net.minecraft.util.math.BlockPos p1) {
        legacybridge.facade.Stub.hit("IBlockProperties.func_185888_a(Lnet/minecraft/world/World;Lnet/minecraft/util/math/BlockPos;)I");
        return 0;
    }
    // ---- added by tools/stubgen --merge
    /** getLightValue, without a place */
    default int func_185906_d() {
        legacybridge.facade.Stub.hit("IBlockProperties.func_185906_d()I");
        return 0;
    }
    default int getLightValue(legacybridge.v1122.net.minecraft.world.IBlockAccess p0, legacybridge.v1122.net.minecraft.util.math.BlockPos p1) {
        legacybridge.facade.Stub.hit("IBlockProperties.getLightValue(Lnet/minecraft/world/IBlockAccess;Lnet/minecraft/util/math/BlockPos;)I");
        return 0;
    }
    default float func_185892_j() {
        legacybridge.facade.Stub.hit("IBlockProperties.func_185892_j()F");
        return 0F;
    }
    default legacybridge.v1122.net.minecraft.util.math.RayTraceResult func_185910_a(legacybridge.v1122.net.minecraft.world.World p0, legacybridge.v1122.net.minecraft.util.math.BlockPos p1, legacybridge.v1122.net.minecraft.util.math.Vec3d p2, legacybridge.v1122.net.minecraft.util.math.Vec3d p3) {
        legacybridge.facade.Stub.hit("IBlockProperties.func_185910_a(Lnet/minecraft/world/World;Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/util/math/Vec3d;Lnet/minecraft/util/math/Vec3d;)Lnet/minecraft/util/math/RayTraceResult;");
        return null;
    }
    default boolean func_185896_q() {
        return this instanceof IBlockState b && b.func_177230_c().func_185481_k(b); // isTopSolid
    }
    // ---- added by tools/stubgen --merge
    default int func_185889_a(legacybridge.v1122.net.minecraft.world.IBlockAccess p0, legacybridge.v1122.net.minecraft.util.math.BlockPos p1) {
        legacybridge.facade.Stub.hit("IBlockProperties.func_185889_a(Lnet/minecraft/world/IBlockAccess;Lnet/minecraft/util/math/BlockPos;)I");
        return 0;
    }
    /** canEntitySpawn: asks the block, as 1.12.2 (the Aether's animals need it to stand on its grass) */
    default boolean func_189884_a(legacybridge.v1122.net.minecraft.entity.Entity p0) {
        return !(this instanceof IBlockState s) || s.func_177230_c().func_189872_a(s, p0);
    }
    default int func_185911_a(legacybridge.v1122.net.minecraft.world.IBlockAccess p0, legacybridge.v1122.net.minecraft.util.math.BlockPos p1, legacybridge.v1122.net.minecraft.util.EnumFacing p2) {
        legacybridge.facade.Stub.hit("IBlockProperties.func_185911_a(Lnet/minecraft/world/IBlockAccess;Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/util/EnumFacing;)I");
        return 0;
    }
    default legacybridge.v1122.net.minecraft.util.math.Vec3d func_191059_e(legacybridge.v1122.net.minecraft.world.IBlockAccess p0, legacybridge.v1122.net.minecraft.util.math.BlockPos p1) {
        legacybridge.facade.Stub.hit("IBlockProperties.func_191059_e(Lnet/minecraft/world/IBlockAccess;Lnet/minecraft/util/math/BlockPos;)Lnet/minecraft/util/math/Vec3d;");
        return null;
    }
    // ---- added by tools/stubgen --merge
    default int func_185893_b(legacybridge.v1122.net.minecraft.world.IBlockAccess p0, legacybridge.v1122.net.minecraft.util.math.BlockPos p1, legacybridge.v1122.net.minecraft.util.EnumFacing p2) {
        legacybridge.facade.Stub.hit("IBlockProperties.func_185893_b(Lnet/minecraft/world/IBlockAccess;Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/util/EnumFacing;)I");
        return 0;
    }
    /** addCollisionBoxToList */
    default void func_185908_a(legacybridge.v1122.net.minecraft.world.World p0, legacybridge.v1122.net.minecraft.util.math.BlockPos p1, legacybridge.v1122.net.minecraft.util.math.AxisAlignedBB p2, java.util.List p3, legacybridge.v1122.net.minecraft.entity.Entity p4, boolean p5) {
        if (this instanceof IBlockState s && s.func_185904_a() != null && s.func_185904_a().func_76230_c()) s.func_177230_c().func_185477_a(s, p0, p1, p2, p3, p4, p5);
    }
}
