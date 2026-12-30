// Started as a GENERATED STUB by tools/stubgen from the 1.12.2 API surface used by the target mods.
// Edit freely: stubgen never overwrites an existing file. Unimplemented members call Stub.hit(...).
package legacybridge.v1122.net.minecraft.tileentity;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public abstract class TileEntity implements legacybridge.v1122.net.minecraftforge.common.capabilities.ICapabilitySerializable {
    public boolean field_145846_f; // tileEntityInvalid
    /** REGISTRY: id to class. Forge Multipart puts its own in its place, which also knows the classes it makes. */
    public static volatile legacybridge.v1122.net.minecraft.util.registry.RegistryNamespaced field_190562_f = new legacybridge.v1122.net.minecraft.util.registry.RegistryNamespaced() {
        @Override protected java.util.Map func_148740_a() { return new java.util.concurrent.ConcurrentHashMap(); }
    };

    public legacybridge.v1122.net.minecraft.world.World field_145850_b;
    public legacybridge.v1122.net.minecraft.util.math.BlockPos field_174879_c;
    public legacybridge.v1122.net.minecraft.world.World func_145831_w() {
        return field_145850_b;
    }
    public void func_145834_a(legacybridge.v1122.net.minecraft.world.World p0) {
        field_145850_b = p0;
    }
    public boolean func_145830_o() {
        return field_145850_b != null;
    }
    public void func_145839_a(legacybridge.v1122.net.minecraft.nbt.NBTTagCompound p0) {
        field_174879_c = new legacybridge.v1122.net.minecraft.util.math.BlockPos(p0.func_74762_e("x"), p0.func_74762_e("y"), p0.func_74762_e("z"));
        if (p0.func_74764_b("ForgeData")) customTileData = p0.func_74775_l("ForgeData");
    }
    public legacybridge.v1122.net.minecraft.nbt.NBTTagCompound func_189515_b(legacybridge.v1122.net.minecraft.nbt.NBTTagCompound p0) { return func_189516_d(p0); }
    /** writeInternal: what every tile entity has, never the mod's own data */
    private legacybridge.v1122.net.minecraft.nbt.NBTTagCompound func_189516_d(legacybridge.v1122.net.minecraft.nbt.NBTTagCompound p0) {
        String id = legacybridge.v1122.net.minecraftforge.fml.common.registry.GameRegistry.legacyBridgeTileEntityId(getClass());
        if (id != null) p0.func_74778_a("id", id);
        if (customTileData != null) p0.func_74782_a("ForgeData", customTileData);
        if (field_174879_c != null) { p0.func_74768_a("x", field_174879_c.func_177958_n()); p0.func_74768_a("y", field_174879_c.func_177956_o()); p0.func_74768_a("z", field_174879_c.func_177952_p()); }
        return p0;
    }
    public void func_70296_d() {
        if (field_145850_b instanceof legacybridge.facade.world.BridgedWorld w && field_174879_c != null) w.access().markDirty(field_174879_c.func_177958_n(), field_174879_c.func_177956_o(), field_174879_c.func_177952_p());
    }
    public legacybridge.v1122.net.minecraft.util.math.BlockPos func_174877_v() {
        return field_174879_c;
    }
    public legacybridge.v1122.net.minecraft.block.Block func_145838_q() {
        return field_145850_b == null ? null : field_145850_b.func_180495_p(field_174879_c).func_177230_c();
    }
    public legacybridge.v1122.net.minecraft.network.play.server.SPacketUpdateTileEntity func_189518_D_() {
        return null;
    }
    public legacybridge.v1122.net.minecraft.nbt.NBTTagCompound func_189517_E_() {
        return func_189516_d(new legacybridge.v1122.net.minecraft.nbt.NBTTagCompound());
    }
    public boolean func_145837_r() {
        return field_145846_f;
    }
    public void func_145843_s() {
        field_145846_f = true;
    }
    public void func_145829_t() {
        field_145846_f = false;
    }
    public void func_174878_a(legacybridge.v1122.net.minecraft.util.math.BlockPos p0) {
        field_174879_c = p0.func_185334_h();
    }
    /** getDisplayName: none by default */
    public legacybridge.v1122.net.minecraft.util.text.ITextComponent func_145748_c_() { return null; }
    public void onChunkUnload() {
    }
    public boolean shouldRefresh(legacybridge.v1122.net.minecraft.world.World p0, legacybridge.v1122.net.minecraft.util.math.BlockPos p1, legacybridge.v1122.net.minecraft.block.state.IBlockState p2, legacybridge.v1122.net.minecraft.block.state.IBlockState p3) {
        return p2.func_177230_c() != p3.func_177230_c();
    }
    public boolean canRenderBreaking() {
        return false;
    }
    public void onLoad() {
    }
    public TileEntity() {}
    public boolean hasCapability(legacybridge.v1122.net.minecraftforge.common.capabilities.Capability p0, legacybridge.v1122.net.minecraft.util.EnumFacing p1) {
        return false;
    }
    public java.lang.Object getCapability(legacybridge.v1122.net.minecraftforge.common.capabilities.Capability p0, legacybridge.v1122.net.minecraft.util.EnumFacing p1) {
        return null;
    }
    // ---- added by tools/stubgen --merge
    public static legacybridge.v1122.net.minecraft.util.math.AxisAlignedBB INFINITE_EXTENT_AABB = new legacybridge.v1122.net.minecraft.util.math.AxisAlignedBB(Double.NEGATIVE_INFINITY, Double.NEGATIVE_INFINITY, Double.NEGATIVE_INFINITY, Double.POSITIVE_INFINITY, Double.POSITIVE_INFINITY, Double.POSITIVE_INFINITY);
    /** create: a tile entity from saved NBT, by its "id" (null, logged, if unknown or broken), as 1.12.2. */
    public static legacybridge.v1122.net.minecraft.tileentity.TileEntity func_190200_a(legacybridge.v1122.net.minecraft.world.World world, legacybridge.v1122.net.minecraft.nbt.NBTTagCompound nbt) {
        String id = nbt.func_74779_i("id");
        Class<?> c = legacybridge.v1122.net.minecraftforge.fml.common.registry.GameRegistry.legacyBridgeTileEntityClass(id);
        var log = org.apache.logging.log4j.LogManager.getLogger("LegacyBridge");
        if (c == null) { log.warn("Skipping BlockEntity with id {}", id); return null; }
        try {
            var ctor = c.getDeclaredConstructor();
            ctor.setAccessible(true);
            TileEntity te = (TileEntity) ctor.newInstance();
            te.func_190201_b(world); // setWorldCreate. Only this: IC2's reactor takes "no world yet" as all its columns, and drops what lies outside its chambers once it has one
            te.func_145839_a(nbt);   // readFromNBT
            return te;
        } catch (Throwable t) {
            log.error("Failed to load data for block entity {}", id, t);
            return null;
        }
    }
    /** setWorldCreate: nothing by default */
    protected void func_190201_b(legacybridge.v1122.net.minecraft.world.World p0) {}
    public double func_145833_n() {
        return 4096.0D;
    }
    public void func_189667_a(legacybridge.v1122.net.minecraft.util.Rotation p0) {
    }
    public void onDataPacket(legacybridge.v1122.net.minecraft.network.NetworkManager p0, legacybridge.v1122.net.minecraft.network.play.server.SPacketUpdateTileEntity p1) {
        handleUpdateTag(p1.func_148857_g()); // Forge 1.12's default does nothing; the bridge sends the update tag in every packet, so read it as before
    }
    public void handleUpdateTag(legacybridge.v1122.net.minecraft.nbt.NBTTagCompound p0) {
        func_145839_a(p0);
    }
    public legacybridge.v1122.net.minecraft.util.math.AxisAlignedBB getRenderBoundingBox() {
        // shortcut: the block cube (1.12 used the block's collision box), enough while the backend inflates it
        return field_174879_c == null ? null : new legacybridge.v1122.net.minecraft.util.math.AxisAlignedBB(field_174879_c);
    }
    public boolean hasFastRenderer() {
        legacybridge.facade.Stub.hit("TileEntity.hasFastRenderer()Z");
        return false;
    }
    public legacybridge.v1122.net.minecraft.nbt.NBTTagCompound serializeNBT() {
        return func_189515_b(new legacybridge.v1122.net.minecraft.nbt.NBTTagCompound());
    }
    /** getKey: the registered name, or null */
    public static legacybridge.v1122.net.minecraft.util.ResourceLocation func_190559_a(java.lang.Class p0) {
        String id = legacybridge.v1122.net.minecraftforge.fml.common.registry.GameRegistry.legacyBridgeTileEntityId(p0);
        return id == null ? null : new legacybridge.v1122.net.minecraft.util.ResourceLocation(id);
    }
    /** getBlockMetadata: the metadata of the block there now */
    public int func_145832_p() {
        if (field_145850_b == null || field_174879_c == null) return 0;
        var state = field_145850_b.func_180495_p(field_174879_c);
        return state.func_177230_c().func_176201_c(state);
    }
    public boolean func_145842_c(int p0, int p1) {
        return false; // receiveClientEvent: nothing by default
    }
    private legacybridge.v1122.net.minecraft.nbt.NBTTagCompound customTileData;
    /** getTileData, as Forge 1.12.2: a mod's own extra data, created on first use and saved under "ForgeData" */
    public legacybridge.v1122.net.minecraft.nbt.NBTTagCompound getTileData() {
        if (customTileData == null) customTileData = new legacybridge.v1122.net.minecraft.nbt.NBTTagCompound();
        return customTileData;
    }
    // ---- added by tools/stubgen --merge
    public legacybridge.v1122.net.minecraft.block.Block field_145854_h;
    /** getDistanceSq: to the block's centre */
    public double func_145835_a(double p0, double p1, double p2) {
        double x = field_174879_c.func_177958_n() + 0.5D - p0, y = field_174879_c.func_177956_o() + 0.5D - p1, z = field_174879_c.func_177952_p() + 0.5D - p2;
        return x * x + y * y + z * z;
    }
    // ---- added by tools/stubgen --merge
    public boolean shouldRenderInPass(int p0) { return p0 == 0; } // Forge default
    // ---- added by tools/stubgen --merge
    /** updateContainingBlockInfo */
    public void func_145836_u() { field_145854_h = null; }
    // ---- added by tools/stubgen --merge
    /** mirror (a structure placed mirrored) */
    public void func_189668_a(legacybridge.v1122.net.minecraft.util.Mirror p0) {}
    /** addInfoToCrashReport */
    public void func_145828_a(legacybridge.v1122.net.minecraft.crash.CrashReportCategory p0) {}
}
