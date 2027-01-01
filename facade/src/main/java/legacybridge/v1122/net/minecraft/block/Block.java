// Started as a GENERATED STUB (tools/stubgen). Hand-implemented so far: construction, block states,
// the builder setters and simple property getters (1.12.2 semantics, constructor checked against the
// 1.12.2 reference jar). Everything else still calls Stub.hit(...).
package legacybridge.v1122.net.minecraft.block;

import java.util.List;
import java.util.Random;
import java.util.Set;
import legacybridge.v1122.net.minecraft.block.material.MapColor;
import legacybridge.v1122.net.minecraft.block.material.Material;
import legacybridge.v1122.net.minecraft.block.properties.IProperty;
import legacybridge.v1122.net.minecraft.block.state.BlockFaceShape;
import legacybridge.v1122.net.minecraft.block.state.BlockStateContainer;
import legacybridge.v1122.net.minecraft.block.state.IBlockState;
import legacybridge.v1122.net.minecraft.creativetab.CreativeTabs;
import legacybridge.v1122.net.minecraft.entity.Entity;
import legacybridge.v1122.net.minecraft.entity.EntityLivingBase;
import legacybridge.v1122.net.minecraft.entity.player.EntityPlayer;
import legacybridge.v1122.net.minecraft.init.Blocks;
import legacybridge.v1122.net.minecraft.item.Item;
import legacybridge.v1122.net.minecraft.item.ItemStack;
import legacybridge.v1122.net.minecraft.util.BlockRenderLayer;
import legacybridge.v1122.net.minecraft.util.EnumFacing;
import legacybridge.v1122.net.minecraft.util.EnumHand;
import legacybridge.v1122.net.minecraft.util.NonNullList;
import legacybridge.v1122.net.minecraft.util.math.AxisAlignedBB;
import legacybridge.v1122.net.minecraft.util.math.BlockPos;
import legacybridge.v1122.net.minecraft.util.math.RayTraceResult;
import legacybridge.v1122.net.minecraft.util.math.Vec3d;
import legacybridge.v1122.net.minecraft.world.Explosion;
import legacybridge.v1122.net.minecraft.world.IBlockAccess;
import legacybridge.v1122.net.minecraft.world.World;

public class Block extends legacybridge.v1122.net.minecraftforge.registries.IForgeRegistryEntry.Impl {
    /** REGISTRY: a view of ForgeRegistries.BLOCKS, defaulting to air (as 1.12.2 Forge). */
    public static final legacybridge.v1122.net.minecraft.util.registry.RegistryNamespacedDefaultedByKey field_149771_c =
            new legacybridge.facade.registry.NamespacedView(legacybridge.v1122.net.minecraftforge.fml.common.registry.ForgeRegistries.BLOCKS, new legacybridge.v1122.net.minecraft.util.ResourceLocation("minecraft:air"));
    /** getIdFromBlock */
    public static int func_149682_b(Block block) { return field_149771_c.func_148757_b(block); }
    /** getBlockById (air for an unknown id) */
    public static Block func_149729_e(int id) { return (Block) field_149771_c.func_148754_a(id); }
    /** getStateId: block id and metadata, as 1.12.2 */
    public static int func_176210_f(IBlockState state) { Block b = state.func_177230_c(); return func_149682_b(b) + (b.func_176201_c(state) << 12); }
    /** getStateById */
    public static IBlockState func_176220_d(int id) { return func_149729_e(id & 4095).func_176203_a(id >> 12 & 15); }
    public static AxisAlignedBB field_185505_j = new AxisAlignedBB(0, 0, 0, 1, 1, 1); // FULL_BLOCK_AABB
    /** blockMaterial */
    public Material field_149764_J;
    /** blockState (container of every state) */
    public BlockStateContainer field_176227_L;
    public ThreadLocal harvesters = new ThreadLocal();
    /** Forge: shared Random for drops. */
    public static final Random RANDOM = new Random();

    protected boolean field_149787_q;  // fullBlock
    protected int field_149786_r;      // lightOpacity
    protected boolean field_149785_s;  // translucent
    protected int field_149784_t;      // lightValue
    protected boolean field_149783_u;  // useNeighborBrightness
    public float field_149782_v;    // blockHardness
    protected float field_149781_w;    // blockResistance
    protected boolean field_149790_y = true;  // enableStats
    protected boolean field_149789_z;  // needsRandomTick
    protected boolean field_149758_A;  // isBlockContainer
    protected SoundType field_149762_H = SoundType.field_185851_d; // STONE
    public float field_149763_I = 1.0F;   // blockParticleGravity
    public float field_149765_K = 0.6F;   // slipperiness
    protected MapColor field_181083_K; // blockMapColor
    private IBlockState field_176228_M;          // defaultBlockState
    private String field_149770_b;        // translationKey
    public CreativeTabs field_149772_a; // displayOnCreativeTab
    // Forge per-meta harvest data
    private final boolean isTileProvider = this instanceof ITileEntityProvider;
    private final String[] harvestTool = new String[16];
    private final int[] harvestLevel = {-1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1};
    /** isTopSolid */
    public boolean func_185481_k(IBlockState p0) { return p0.func_185904_a().func_76218_k() && p0.func_185917_h(); }
    /** isFullBlock */
    public boolean func_149730_j(IBlockState p0) { return field_149787_q; }
    /** getUseNeighborBrightness */
    public boolean func_149710_n(IBlockState s) { return field_149783_u; }
    /** getLightOpacity */
    public int func_149717_k(IBlockState p0) { return field_149786_r; }
    /** isTranslucent */
    public boolean func_149751_l(IBlockState p0) { return field_149785_s; }
    /** getMaterial */
    public Material func_149688_o(IBlockState p0) { return field_149764_J; }
    /** getMapColor */
    public MapColor func_180659_g(IBlockState p0, IBlockAccess p1, BlockPos p2) { return field_181083_K; }
    /** Vanilla 1.12.2 blocks only: their metadata <-> state tables, read from the vanilla jar (VanillaContent, D13). Null entry = vanilla rejects that meta. */
    public IBlockState[] legacyBridgeMetaToState;
    public java.util.Map<IBlockState, Integer> legacyBridgeStateToMeta;
    // shortcut: a mod subclass of a vanilla block class doesn't get these tables (it must override, as most do); revisit if one relies on super.
    /** getStateFromMeta: blocks without properties have one state */
    public IBlockState func_176203_a(int p0) {
        if (legacyBridgeMetaToState == null) return func_176223_P();
        IBlockState s = p0 >= 0 && p0 < 16 ? legacyBridgeMetaToState[p0] : null;
        if (s == null) throw new IllegalArgumentException("Metadata " + p0 + " is not valid for " + this);
        return s;
    }
    /** getMetaFromState: a block with properties must override this (1.12.2 threw the same error) */
    public int func_176201_c(IBlockState p0) {
        if (legacyBridgeStateToMeta != null && legacyBridgeStateToMeta.containsKey(p0)) return legacyBridgeStateToMeta.get(p0);
        if (p0 != null && !p0.func_177228_b().isEmpty())
            throw new IllegalArgumentException("Don't know how to convert " + p0 + " back into data...");
        return 0;
    }
    /** getActualState */
    public IBlockState func_176221_a(IBlockState p0, IBlockAccess p1, BlockPos p2) { return p0; }
    public Block(Material p0) {
        this(p0, p0 == null ? null : p0.func_151565_r());
    }

    /** As 1.12.2: build the state container, then derive full-block, opacity and translucency from the default state. */
    public Block(Material material, MapColor mapColor) {
        this.field_149764_J = material;
        this.field_181083_K = mapColor;
        this.field_176227_L = func_180661_e();
        func_180632_j(field_176227_L.func_177621_b());
        this.field_149787_q = func_176223_P().func_185914_p();
        this.field_149786_r = field_149787_q ? 255 : 0;
        this.field_149785_s = material != null && !material.func_76228_b();
    }
    /** setSoundType */
    protected Block func_149672_a(SoundType p0) { field_149762_H = p0; return this; }
    /** setResistance: stored x3, as 1.12.2 */
    public Block func_149752_b(float p0) { field_149781_w = p0 * 3.0F; return this; }
    /** isNormalCube: opaque material, full cube, gives no power */
    public boolean func_149721_r(IBlockState s) { return s.func_185904_a().func_76218_k() && s.func_185917_h() && !s.func_185897_m(); }
    /** causesSuffocation */
    public boolean func_176214_u(IBlockState p0) { return field_149764_J.func_76230_c() && func_176223_P().func_185917_h(); }
    /** isFullCube */
    public boolean func_149686_d(IBlockState p0) { return !legacyBridgeThin(); }
    /** The game's own thin blocks that have no 1.12.2 class of their own here. */
    private static final Set<String> LEGACY_BRIDGE_THIN = Set.of("chorus_plant", "chorus_flower", "structure_void", "web", "dragon_egg", "cake", "flower_pot", "tripwire", "brewing_stand", "enchanting_table", "grass_path", "end_portal",
            "stone_button", "wooden_button", "wooden_pressure_plate", "stone_pressure_plate", "light_weighted_pressure_plate", "heavy_weighted_pressure_plate");
    private boolean legacyBridgeThin() { return getClass() == Block.class && getRegistryName() != null && getRegistryName().func_110624_b().equals("minecraft") && LEGACY_BRIDGE_THIN.contains(getRegistryName().func_110623_a()); }
    /** isPassable */
    public boolean func_176205_b(IBlockAccess p0, BlockPos p1) { return !field_149764_J.func_76230_c(); }
    /** isReplaceable: by material, as Forge 1.12.2 */
    public boolean func_176200_f(IBlockAccess world, BlockPos pos) { return field_149764_J != null && field_149764_J.func_76222_j(); }
    /** setHardness: also raises resistance to at least hardness x5 */
    public Block func_149711_c(float p0) {
        field_149782_v = p0;
        if (field_149781_w < p0 * 5.0F) field_149781_w = p0 * 5.0F;
        return this;
    }

    /** setBlockUnbreakable */
    public Block func_149722_s() { func_149711_c(-1.0F); return this; }

    /** setLightLevel (0..1 -> 0..15) */
    public Block func_149715_a(float p0) { field_149784_t = (int) (15.0F * p0); return this; }

    /** setLightOpacity */
    public Block func_149713_g(int p0) { field_149786_r = p0; return this; }
    /** getBlockHardness */
    public float func_176195_g(IBlockState p0, World p1, BlockPos p2) { return field_149782_v; }
    /** setTickRandomly */
    public Block func_149675_a(boolean p0) { field_149789_z = p0; return this; }
    /** getTickRandomly */
    public boolean func_149653_t() { return field_149789_z; }
    /** hasTileEntity() (deprecated in 1.12.2) */
    public boolean func_149716_u() { return field_149758_A; }
    /** getBoundingBox: the whole block unless the mod says otherwise */
    public AxisAlignedBB func_185496_a(IBlockState p0, IBlockAccess p1, BlockPos p2) {
        return field_185505_j;
    }
    /** shouldSideBeRendered: not where its box ends at the block's edge and the neighbour hides that side */
    public boolean func_176225_a(IBlockState p0, IBlockAccess p1, BlockPos p2, EnumFacing p3) {
        var box = p0.func_185900_c(p1, p2);
        boolean inside = switch (p3) {
            case DOWN -> box.field_72338_b > 0; case UP -> box.field_72337_e < 1; case NORTH -> box.field_72339_c > 0;
            case SOUTH -> box.field_72334_f < 1; case WEST -> box.field_72340_a > 0; case EAST -> box.field_72336_d < 1;
        };
        var next = p2.func_177972_a(p3);
        return inside || !p1.func_180495_p(next).doesSideBlockRendering(p1, next, p3.func_176734_d());
    }
    /** getBlockFaceShape: SOLID unless the block says otherwise (1.12.2) */
    public BlockFaceShape func_193383_a(IBlockAccess world, IBlockState state, BlockPos pos, EnumFacing face) {
        // 1.12.2: solid unless a block says otherwise; its own thin blocks and air did. shortcut: the vanilla stand-ins only know "full cube or not"
        var material = state.func_185904_a();
        boolean open = material == Material.field_151579_a
                || getRegistryName() != null && getRegistryName().func_110624_b().equals("minecraft") && !func_149686_d(state);
        return open ? BlockFaceShape.UNDEFINED : BlockFaceShape.SOLID;
    }
    /** addCollisionBoxToList: the block's collision boxes that touch the asking box, in world coordinates */
    public void func_185477_a(IBlockState p0, World p1, BlockPos p2, AxisAlignedBB p3, List p4, Entity p5, boolean p6) {
        func_185492_a(p2, p3, p4, func_180646_a(p0, p1, p2));
    }
    /** addCollisionBoxToList (static helper): the box, moved to the block, if it touches the asking box */
    protected static void func_185492_a(BlockPos p0, AxisAlignedBB p1, List p2, AxisAlignedBB p3) {
        if (p3 != null) { var box = p3.func_186670_a(p0); if (p1.func_72326_a(box)) p2.add(box); }
    }
    /** getCollisionBoundingBox: the bounding box (null = no collision: air, liquids, and the vanilla stand-ins nothing bumps into, as 1.12's BlockAir/BlockLiquid/BlockBush) */
    public AxisAlignedBB func_180646_a(IBlockState p0, IBlockAccess p1, BlockPos p2) {
        var material = field_149764_J;
        if (material == Material.field_151579_a || material != null && (material.func_76224_d()
                || !material.func_76230_c() && getRegistryName() != null && getRegistryName().func_110624_b().equals("minecraft"))) return null;
        return func_185496_a(p0, p1, p2);
    }
    /** getSelectedBoundingBox: the bounding box, in the world */
    public AxisAlignedBB func_180640_a(IBlockState p0, World p1, BlockPos p2) {
        return func_185496_a(p0, p1, p2).func_186670_a(p2);
    }
    /** isOpaqueCube */
    public boolean func_149662_c(IBlockState p0) { return !legacyBridgeThin(); }
    /** canCollideCheck: ray traces may hit it (isCollidable); never air, as 1.12's BlockAir */
    public boolean func_176209_a(IBlockState p0, boolean p1) {
        return p0 == null || p0.func_185904_a() != Material.field_151579_a;
    }
    /** randomTick: updateTick by default, as 1.12.2 */
    public void func_180645_a(World world, BlockPos pos, IBlockState state, Random rand) { func_180650_b(world, pos, state, rand); }
    /** updateTick: nothing by default */
    public void func_180650_b(World world, BlockPos pos, IBlockState state, Random rand) {}
    /** onBlockDestroyedByPlayer: nothing by default */
    public void func_176206_d(World world, BlockPos pos, IBlockState state) {}
    public void func_189540_a(IBlockState p0, World p1, BlockPos p2, Block p3, BlockPos p4) {
        // neighborChanged: nothing by default, as in 1.12.2
    }
    /** tickRate */
    public int func_149738_a(World p0) { return 10; }
    public void func_176213_c(World p0, BlockPos p1, IBlockState p2) {
        // onBlockAdded: nothing by default, as 1.12.2
    }
    /** breakBlock: nothing by default, as in 1.12.2 */
    public void func_180663_b(World p0, BlockPos p1, IBlockState p2) {}
    /** quantityDropped */
    public int func_149745_a(Random p0) { return 1; }
    /** getItemDropped: the block's own item, as 1.12.2 */
    public Item func_180660_a(IBlockState state, Random rand, int fortune) { return Item.func_150898_a(this); }
    public float func_180647_a(IBlockState p0, EntityPlayer p1, World p2, BlockPos p3) {
        return legacybridge.v1122.net.minecraftforge.common.ForgeHooks.blockStrength(p0, p1, p2, p3); // getPlayerRelativeBlockHardness, as Forge 1.12.2
    }
    /** dropBlockAsItem */
    public final void func_176226_b(World world, BlockPos pos, IBlockState state, int fortune) { func_180653_a(world, pos, state, 1.0F, fortune); }
    /** dropBlockAsItemWithChance: getDrops, each spawned with the chance, as 1.12.2 */
    public void func_180653_a(World world, BlockPos pos, IBlockState state, float chance, int fortune) {
        if (world.field_72995_K) return;
        Random r = world.field_73012_v != null ? world.field_73012_v : new Random();
        List drops = getDrops(world, pos, state, fortune);
        chance = legacybridge.v1122.net.minecraftforge.event.ForgeEventFactory.fireBlockHarvesting(drops, world, pos, state, fortune, chance, false, (EntityPlayer) harvesters.get());
        for (Object o : drops) if (r.nextFloat() <= chance) func_180635_a(world, pos, (ItemStack) o);
    }
    /** spawnAsEntity: the stack as a dropped item near the block's centre */
    public static void func_180635_a(World world, BlockPos pos, ItemStack stack) {
        if (world.field_72995_K || stack == null || stack.func_190926_b()) return;
        Random r = world.field_73012_v != null ? world.field_73012_v : new Random();
        var e = new legacybridge.v1122.net.minecraft.entity.item.EntityItem(world, pos.func_177958_n() + 0.25 + r.nextFloat() * 0.5, pos.func_177956_o() + 0.25 + r.nextFloat() * 0.5, pos.func_177952_p() + 0.25 + r.nextFloat() * 0.5, stack);
        e.func_174869_p();
        world.func_72838_d(e);
    }
    /** dropXpOnBlockBreak */
    public void func_180637_b(World p0, BlockPos p1, int p2) {
        if (p0.field_72995_K) return;
        while (p2 > 0) {
            int size = legacybridge.v1122.net.minecraft.entity.item.EntityXPOrb.func_70527_a(p2);
            p2 -= size;
            p0.func_72838_d(new legacybridge.v1122.net.minecraft.entity.item.EntityXPOrb(p0, p1.func_177958_n() + 0.5D, p1.func_177956_o() + 0.5D, p1.func_177952_p() + 0.5D, size));
        }
    }
    /** damageDropped */
    public int func_180651_a(IBlockState p0) { return 0; }
    /** collisionRayTrace, as 1.12.2: the segment against the block's bounding box (the hit is in world space); null on a miss */
    public RayTraceResult func_180636_a(IBlockState p0, World p1, BlockPos p2, Vec3d p3, Vec3d p4) {
        double x = p2.func_177958_n(), y = p2.func_177956_o(), z = p2.func_177952_p();
        var hit = func_185496_a(p0, p1, p2).func_72327_a(new Vec3d(p3.field_72450_a - x, p3.field_72448_b - y, p3.field_72449_c - z), new Vec3d(p4.field_72450_a - x, p4.field_72448_b - y, p4.field_72449_c - z));
        return hit == null ? null : new RayTraceResult(new Vec3d(hit.field_72307_f.field_72450_a + x, hit.field_72307_f.field_72448_b + y, hit.field_72307_f.field_72449_c + z), hit.field_178784_b, p2);
    }
    /** onBlockDestroyedByExplosion */
    public void func_180652_a(World p0, BlockPos p1, Explosion p2) {}
    /** getRenderLayer */
    public BlockRenderLayer func_180664_k() { return BlockRenderLayer.SOLID; }
    /** canPlaceBlockOnSide: as 1.12.2, canPlaceBlockAt (IC2's foam sprayer asks it). */
    public boolean func_176198_a(World p0, BlockPos p1, EnumFacing p2) { return func_176196_c(p0, p1); }
    /** canPlaceBlockAt: where the block there is replaceable (air, water, tall grass). */
    public boolean func_176196_c(World p0, BlockPos p1) { return p0.func_180495_p(p1).func_177230_c().func_176200_f(p0, p1); }
    public boolean func_180639_a(World p0, BlockPos p1, IBlockState p2, EntityPlayer p3, EnumHand p4, EnumFacing p5, float p6, float p7, float p8) {
        legacybridge.facade.Stub.hit("Block.func_180639_a(Lnet/minecraft/world/World;Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/block/state/IBlockState;Lnet/minecraft/entity/player/EntityPlayer;Lnet/minecraft/util/EnumHand;Lnet/minecraft/util/EnumFacing;FFF)Z");
        return false;
    }
    /** onEntityWalk: nothing by default */
    public void func_176199_a(World p0, BlockPos p1, Entity p2) {}
    /** getStateForPlacement (deprecated form): getStateFromMeta, as 1.12.2 */
    public IBlockState func_180642_a(World world, BlockPos pos, EnumFacing facing, float hx, float hy, float hz, int meta, EntityLivingBase placer) { return func_176203_a(meta); }
    /** onBlockClicked */
    public void func_180649_a(World p0, BlockPos p1, EntityPlayer p2) {}
    /** 1.12.2 default: no power */
    public int func_180656_a(IBlockState p0, IBlockAccess p1, BlockPos p2, EnumFacing p3) {
        return 0;
    }
    public void func_180634_a(World p0, BlockPos p1, IBlockState p2, Entity p3) {
        // onEntityCollidedWithBlock: nothing by default (1.12.2); the bridge calls it for every entity inside a legacy block
    }
    /** harvestBlock: the block's drops at its place, as a player mining it (IC2's miner and mining laser call it).
     *  shortcut: no silk touch, fortune or exhaustion; read the tool's enchantments when a mod's harvesting depends on them. */
    public void func_180657_a(World world, EntityPlayer player, BlockPos pos, IBlockState state, legacybridge.v1122.net.minecraft.tileentity.TileEntity te, ItemStack tool) {
        // a vanilla block drops what today's game drops for it (stone: cobblestone; the tool's Silk Touch and Fortune count)
        if (getRegistryName() != null && "minecraft".equals(getRegistryName().func_110624_b()) && world instanceof legacybridge.facade.world.BridgedWorld bw && bw.legacyBridgeHarvestVanilla(player, pos, tool)) return;
        harvesters.set(player); // HarvestDropsEvent tells handlers who mined it
        try { func_176226_b(world, pos, state, 0); } finally { harvesters.remove(); }
    }
    /** onBlockPlacedBy: nothing by default, as 1.12.2 */
    public void func_180633_a(World world, BlockPos pos, IBlockState state, EntityLivingBase placer, ItemStack stack) {}
    /** canSpawnInBlock */
    public boolean func_181623_g() { return !field_149764_J.func_76220_a() && !field_149764_J.func_76224_d(); }
    /** setTranslationKey */
    public Block func_149663_c(String p0) { field_149770_b = p0; return this; }
    /** getLocalizedName */
    public String func_149732_F() { return legacybridge.v1122.net.minecraft.util.text.translation.I18n.func_74838_a(func_149739_a() + ".name"); }
    /** getTranslationKey */
    public String func_149739_a() { return "tile." + field_149770_b; }
    /** disableStats */
    protected Block func_149649_H() { field_149790_y = false; return this; }
    /** getPushReaction */
    public legacybridge.v1122.net.minecraft.block.material.EnumPushReaction func_149656_h(IBlockState p0) { return field_149764_J.func_186274_m(); }
    /** getItem: the block as an item, with its dropped damage */
    public ItemStack func_185473_a(World p0, BlockPos p1, IBlockState p2) { return new ItemStack(Item.func_150898_a(this), 1, func_180651_a(p2)); }
    /** getSubBlocks: just itself by default */
    public void func_149666_a(CreativeTabs tab, NonNullList items) {
        // vanilla's variant blocks (planks, wool, logs...) listed one stack per metadata that maps to its own state; shortcut: also lists slab top halves, harmless for the mods that read it (ProjectE's ore expansion)
        int before = items.size();
        if (legacyBridgeMetaToState != null && legacyBridgeStateToMeta != null)
            for (int m = 0; m < 16; m++) {
                var s = legacyBridgeMetaToState[m];
                if (s != null && Integer.valueOf(m).equals(legacyBridgeStateToMeta.get(s))) items.add(new ItemStack(this, 1, m));
            }
        if (items.size() == before) items.add(new ItemStack(this));
    }
    /** setCreativeTab */
    public Block func_149647_a(CreativeTabs p0) { field_149772_a = p0; return this; }

    /** getCreativeTab */
    public CreativeTabs func_149708_J() { return field_149772_a; }
    /** onBlockHarvested: nothing by default */
    public void func_176208_a(World world, BlockPos pos, IBlockState state, EntityPlayer player) {}
    /** canDropFromExplosion */
    public boolean func_149659_a(Explosion p0) { return true; }
    public boolean func_149740_M(IBlockState p0) {
        return false; // hasComparatorInputOverride
    }
    public int func_180641_l(IBlockState p0, World p1, BlockPos p2) {
        return 0; // getComparatorInputOverride
    }
    /** createBlockState: no properties by default */
    protected BlockStateContainer func_180661_e() {
        return new BlockStateContainer(this, new IProperty[0]);
    }
    /** getBlockState */
    public BlockStateContainer func_176194_O() { return field_176227_L; }
    /** setDefaultState */
    protected void func_180632_j(IBlockState p0) { field_176228_M = p0; }
    /** getDefaultState */
    public IBlockState func_176223_P() { return field_176228_M; }
    public int getLightValue(IBlockState p0, IBlockAccess p1, BlockPos p2) { return func_149750_m(p0); }
    public boolean isLadder(IBlockState p0, IBlockAccess p1, BlockPos p2, EntityLivingBase p3) {
        return false;
    }
    public boolean isNormalCube(IBlockState s, IBlockAccess w, BlockPos pos) { return func_149721_r(s); }
    public boolean doesSideBlockRendering(IBlockState p0, IBlockAccess p1, BlockPos p2, EnumFacing p3) {
        return func_149662_c(p0); // Forge's default: an opaque cube hides its neighbours' faces
    }
    /** Forge's isSideSolid: a solid top, or a normal cube. shortcut: Forge's vanilla special cases (slabs, stairs, farmland, snow, hopper) are left out; vanilla blocks are today's. */
    public boolean isSideSolid(IBlockState s, IBlockAccess w, BlockPos pos, EnumFacing side) {
        return (side == EnumFacing.UP && func_185481_k(s)) || isNormalCube(s, w, pos);
    }
    public boolean isAir(IBlockState p0, IBlockAccess p1, BlockPos p2) { return p0.func_185904_a() == Material.field_151579_a; }
    /** canHarvestBlock (Forge): no tool needed, else the player's own check. shortcut: not Forge's harvest-tool/level test; add when a mod's tool has custom levels. */
    public boolean canHarvestBlock(IBlockAccess world, BlockPos pos, EntityPlayer player) {
        IBlockState state = world.func_180495_p(pos);
        if (legacyBridgeHasHarvestRule(state)) return legacyBridgeCanHarvest(state, player == null ? null : player.func_184586_b(EnumHand.MAIN_HAND));
        return state.func_185904_a().func_76229_l() || (player != null && player.func_184823_b(state));
    }
    /** The block set a harvest tool and level (setHarvestLevel) for this state; only then do we enforce Forge's rule. shortcut: states with no tool set keep dropping for any tool. */
    public boolean legacyBridgeHasHarvestRule(IBlockState state) { return getHarvestTool(state) != null && getHarvestLevel(state) >= 0; }
    /** Forge 1.12.2 ForgeHooks.canHarvestBlock for a state with a harvest rule: tool-free materials always; else the held item's level for that tool class, or the held item's own canHarvestBlock. */
    public boolean legacyBridgeCanHarvest(IBlockState state, ItemStack held) {
        if (!legacyBridgeHasHarvestRule(state) || state.func_185904_a().func_76229_l()) return true;
        if (held == null || held.func_190926_b()) return false;
        int level = held.func_77973_b().getHarvestLevel(held, getHarvestTool(state), null, state);
        return level >= 0 ? level >= getHarvestLevel(state) : held.func_150998_b(state);
    }
    /** removedByPlayer (Forge): onBlockHarvested, then air, as Forge 1.12.2 */
    public boolean removedByPlayer(IBlockState state, World world, BlockPos pos, EntityPlayer player, boolean willHarvest) {
        func_176208_a(world, pos, state, player);
        return world.func_180501_a(pos, Blocks.field_150350_a.func_176223_P(), world.field_72995_K ? 11 : 3);
    }
    public int getFlammability(IBlockAccess p0, BlockPos p1, EnumFacing p2) { return BlockFire.legacyBridgeFire(this)[1]; }
    public boolean isFlammable(IBlockAccess p0, BlockPos p1, EnumFacing p2) { return getFlammability(p0, p1, p2) > 0; }
    public int getFireSpreadSpeed(IBlockAccess p0, BlockPos p1, EnumFacing p2) { return BlockFire.legacyBridgeFire(this)[0]; }
    /** Forge: a block has a tile entity if it implements ITileEntityProvider (subclasses override) */
    public boolean hasTileEntity(IBlockState p0) { return isTileProvider; }
    /** getDrops (Forge, deprecated list form): the NonNullList form, as Forge 1.12.2 */
    public List getDrops(IBlockAccess world, BlockPos pos, IBlockState state, int fortune) {
        NonNullList ret = NonNullList.func_191196_a();
        getDrops(ret, world, pos, state, fortune);
        return ret;
    }
    /** getDrops (Forge): quantityDropped x getItemDropped with damageDropped, as Forge 1.12.2 */
    public void getDrops(NonNullList drops, IBlockAccess world, BlockPos pos, IBlockState state, int fortune) {
        Random rand = world instanceof World w ? w.field_73012_v : new Random();
        int count = quantityDropped(state, fortune, rand);
        for (int i = 0; i < count; i++) {
            Item item = func_180660_a(state, rand, fortune);
            if (item != null && item != legacybridge.v1122.net.minecraft.init.Items.field_190931_a) drops.add(new ItemStack(item, 1, func_180651_a(state)));
        }
    }
    /** Forge: the block's own rule */
    public boolean canSilkHarvest(World p0, BlockPos p1, IBlockState p2, EntityPlayer p3) { return func_149700_E(); }
    public boolean canCreatureSpawn(IBlockState p0, IBlockAccess p1, BlockPos p2, legacybridge.v1122.net.minecraft.entity.EntityLiving.SpawnPlacementType p3) {
        return isSideSolid(p0, p1, p2, EnumFacing.UP); // Forge: on any solid top
    }
    /** Forge default: no-op (BlockLeaves overrides) */
    public void beginLeavesDecay(IBlockState p0, World p1, BlockPos p2) { }
    /** canSustainLeaves (Forge): wood does, as Forge's default via isWood */
    public boolean canSustainLeaves(IBlockState state, IBlockAccess world, BlockPos pos) { return field_149764_J == Material.field_151575_d; }
    /** Forge: leaves material */
    public boolean isLeaves(IBlockState p0, IBlockAccess p1, BlockPos p2) { return p0.func_185904_a() == Material.field_151584_j; }
    /** Forge: air or leaves */
    public boolean canBeReplacedByLeaves(IBlockState p0, IBlockAccess p1, BlockPos p2) { return isAir(p0, p1, p2) || isLeaves(p0, p1, p2); }
    /** Forge default: false */
    public boolean isWood(IBlockAccess p0, BlockPos p1) { return false; }
    /** Forge getExplosionResistance: the block's own (1.12.2 getExplosionResistance(Entity)) */
    public float getExplosionResistance(World p0, BlockPos p1, Entity p2, Explosion p3) { return func_149638_a(p2); }
    /** Forge onBlockExploded: gone, then told */
    public void onBlockExploded(World world, BlockPos pos, Explosion explosion) {
        world.func_175698_g(pos);
        func_180652_a(world, pos, explosion);
    }
    /** Forge: blocks that give power */
    public boolean canConnectRedstone(IBlockState p0, IBlockAccess p1, BlockPos p2, EnumFacing p3) { return p0.func_185897_m() && p3 != null; }
    /** getPickBlock: the block as an item (1.12.2's default getItem: the item of the block with its dropped damage) */
    public ItemStack getPickBlock(IBlockState state, RayTraceResult target, World world, BlockPos pos, EntityPlayer player) {
        var item = Item.func_150898_a(this);
        return item == null ? ItemStack.field_190927_a : new ItemStack(item, 1, func_180651_a(state));
    }
    /** canSustainPlant. shortcut: plains plants only (grass, dirt, farmland); add the other EnumPlantTypes when a mod grows desert or cave plants. */
    public boolean canSustainPlant(IBlockState state, IBlockAccess world, BlockPos pos, EnumFacing direction, legacybridge.v1122.net.minecraftforge.common.IPlantable plantable) {
        return this == Blocks.field_150349_c || this == Blocks.field_150346_d || this == Blocks.field_150458_ak;
    }
    public int getLightOpacity(IBlockState s, IBlockAccess w, BlockPos pos) { return func_149717_k(s); }
    /** Forge. shortcut: 1.12.2 also kept the dragon and the Wither from breaking bedrock-like blocks */
    public boolean canEntityDestroy(IBlockState p0, IBlockAccess p1, BlockPos p2, Entity p3) { return true; }
    /** Forge 1.12.2's default: cycle the state's "facing" or "rotation" property (any block, vanilla ones too); false if it has neither. */
    public boolean rotateBlock(World w, BlockPos pos, EnumFacing axis) {
        var state = w.func_180495_p(pos);
        for (Object k : state.func_177228_b().keySet()) {
            var prop = (IProperty) k;
            if (prop.func_177701_a().equals("facing") || prop.func_177701_a().equals("rotation")) return w.func_175656_a(pos, state.func_177231_a(prop));
        }
        return false;
    }
    /** Forge 1.12.2's default: the allowed values of a "facing" direction property, else null. */
    public EnumFacing[] getValidRotations(World w, BlockPos pos) {
        for (Object k : w.func_180495_p(pos).func_177228_b().keySet())
            if (k instanceof legacybridge.v1122.net.minecraft.block.properties.PropertyDirection d && d.func_177701_a().equals("facing")) return ((java.util.Collection<EnumFacing>) d.func_177700_c()).toArray(new EnumFacing[0]);
        return null;
    }
    /** Forge: a block with a "color" property takes that colour, false if it has none or has it already */
    public boolean recolorBlock(World p0, BlockPos p1, EnumFacing p2, legacybridge.v1122.net.minecraft.item.EnumDyeColor p3) {
        var state = p0.func_180495_p(p1);
        for (Object o : state.func_177227_a()) {
            var prop = (IProperty) o;
            if (!prop.func_177701_a().equals("color") || prop.func_177699_b() != legacybridge.v1122.net.minecraft.item.EnumDyeColor.class) continue;
            if (state.func_177229_b(prop) != p3 && prop.func_177700_c().contains(p3)) { p0.func_175656_a(p1, state.func_177226_a(prop, p3)); return true; }
        }
        return false;
    }
    /** Forge: same tool and level for every state */
    public void setHarvestLevel(String p0, int p1) {
        for (Object s : func_176194_O().func_177619_a()) setHarvestLevel(p0, p1, (IBlockState) s);
    }
    public void setHarvestLevel(String p0, int p1, IBlockState p2) {
        int meta = func_176201_c(p2);
        harvestTool[meta] = p0;
        harvestLevel[meta] = p1;
    }
    public String getHarvestTool(IBlockState p0) { return harvestTool[func_176201_c(p0)]; }
    public int getHarvestLevel(IBlockState p0) { return harvestLevel[func_176201_c(p0)]; }
    public IBlockState getExtendedState(IBlockState p0, IBlockAccess p1, BlockPos p2) {
        return p0; // Forge's default: no extra (unlisted) properties
    }
    public boolean canRenderInLayer(IBlockState p0, BlockRenderLayer p1) { return func_180664_k() == p1; }
    public SoundType getSoundType(IBlockState p0, World p1, BlockPos p2, Entity p3) {
        return func_185467_w();
    }
    /** getStateForPlacement (Forge): the deprecated form, as Forge 1.12.2 */
    public IBlockState getStateForPlacement(World world, BlockPos pos, EnumFacing facing, float hx, float hy, float hz, int meta, EntityLivingBase placer, EnumHand hand) { return func_180642_a(world, pos, facing, hx, hy, hz, meta, placer); }
    protected Block() { this(Material.field_151579_a); }
    /** getBlockFromName: null if there is none */
    public static Block func_149684_b(String p0) { return (Block) legacybridge.v1122.net.minecraftforge.fml.common.registry.ForgeRegistries.BLOCKS.getValue(new legacybridge.v1122.net.minecraft.util.ResourceLocation(p0)); }
    /** withRotation: unchanged unless the block says otherwise */
    public IBlockState func_185499_a(IBlockState p0, legacybridge.v1122.net.minecraft.util.Rotation p1) { return p0; }
    /** withMirror: unchanged unless the block says otherwise */
    public IBlockState func_185471_a(IBlockState p0, legacybridge.v1122.net.minecraft.util.Mirror p1) { return p0; }
    /** getBlockFromItem: an ItemBlock's block, else air (as 1.12.2) */
    public static Block func_149634_a(Item p0) {
        return p0 instanceof legacybridge.v1122.net.minecraft.item.ItemBlock ib ? ib.func_179223_d() : Blocks.field_150350_a;
    }
    /** getRenderType: a normal block model, as vanilla's default */
    public legacybridge.v1122.net.minecraft.util.EnumBlockRenderType func_149645_b(IBlockState s) { return legacybridge.v1122.net.minecraft.util.EnumBlockRenderType.MODEL; }
    /** getExplosionResistance(Entity): 1.12.2 stored resistance x3 and divided by 5 */
    public float func_149638_a(Entity p0) { return field_149781_w / 5F; }
    /** rayTrace: the segment against a box of the block at p0 */
    protected RayTraceResult func_185503_a(BlockPos p0, Vec3d p1, Vec3d p2, AxisAlignedBB p3) {
        var hit = p3.func_72327_a(p1.func_178786_a(p0.func_177958_n(), p0.func_177956_o(), p0.func_177952_p()), p2.func_178786_a(p0.func_177958_n(), p0.func_177956_o(), p0.func_177952_p()));
        return hit == null ? null : new RayTraceResult(hit.field_72307_f.func_72441_c(p0.func_177958_n(), p0.func_177956_o(), p0.func_177952_p()), hit.field_178784_b, p0);
    }
    /** canProvidePower */
    public boolean func_149744_f(IBlockState s) { return false; }
    /** 1.12.2 default: no power */
    public int func_176211_b(IBlockState p0, IBlockAccess p1, BlockPos p2, EnumFacing p3) {
        return 0;
    }
    /** createTileEntity: Forge's default asks ITileEntityProvider with the state's metadata. */
    public legacybridge.v1122.net.minecraft.tileentity.TileEntity createTileEntity(World world, IBlockState state) {
        return isTileProvider ? ((ITileEntityProvider) this).func_149915_a(world, func_176201_c(state)) : null;
    }
    /** quantityDropped (Forge, with state and fortune) */
    public int quantityDropped(IBlockState state, int fortune, Random rand) { return func_149745_a(rand); }
    /** addInformation: a block's item tooltip lines; ItemBlock asks it. */
    public void func_190948_a(ItemStack stack, World world, List tooltip, legacybridge.v1122.net.minecraft.client.util.ITooltipFlag flag) {}
    public static AxisAlignedBB field_185506_k;
    /** randomDisplayTick */
    public void func_180655_c(IBlockState p0, World p1, BlockPos p2, Random p3) {}
    /** getSilkTouchDrop */
    protected ItemStack func_180643_i(IBlockState p0) {
        var item = Item.func_150898_a(this);
        return new ItemStack(item, 1, item.func_77614_k() ? func_176201_c(p0) : 0);
    }
    /** eventReceived */
    public boolean func_189539_a(IBlockState p0, World p1, BlockPos p2, int p3, int p4) { return false; }
    public void func_180658_a(World p0, BlockPos p1, Entity p2, float p3) {
        p2.func_180430_e(p3, 1.0F); // onFallenUpon: an ordinary block takes nothing off the fall
    }
    public void func_176216_a(World p0, Entity p1) {
        p1.field_70181_x = 0; // onLanded: an ordinary block stops the fall
    }
    public SoundType func_185467_w() {
        return field_149762_H; // getSoundType()
    }
    public void onPlantGrow(IBlockState p0, World p1, BlockPos p2, BlockPos p3) {
        // Forge's default: a plant grown on grass or farmland turns it to dirt
        if (this == Blocks.field_150349_c || this == Blocks.field_150458_ak) p1.func_180501_a(p2, Blocks.field_150346_d.func_176223_P(), 2);
    }
    /** Forge: bookshelves count 1 */
    public float getEnchantPowerBonus(World p0, BlockPos p1) { return this == Blocks.field_150342_X ? 1F : 0F; }
    /** Forge: the tool type is this state's harvest tool (Forge's pickaxe exception for redstone ore and obsidian left out) */
    public boolean isToolEffective(String p0, IBlockState p1) { return p0 != null && p0.equals(getHarvestTool(p1)); }
    public enum EnumOffsetType {
        NONE, XZ, XYZ;
    }
    /** canEntitySpawn: 1.12.2's default is yes; mods override it */
    public boolean func_189872_a(IBlockState p0, Entity p1) {
        return true;
    }
    /** getLightValue, of a state */
    public int func_149750_m(IBlockState p0) { return field_149784_t; }
    /** canSilkHarvest: a full cube without a tile entity */
    protected boolean func_149700_E() { return func_176223_P().func_185917_h() && !hasTileEntity(func_176223_P()); }
    /** Forge: only through full, opaque blocks */
    public boolean shouldCheckWeakPower(IBlockState p0, IBlockAccess p1, BlockPos p2, EnumFacing p3) { return isNormalCube(p0, p1, p2); }
    /** getPackedLightmapCoords, as 1.12.2 (its slab neighbour lookup left out): the light a mod's drawing code lights its quads with (Thaumcraft's crucible water was black at 0) */
    public int func_185484_c(IBlockState p0, IBlockAccess p1, BlockPos p2) {
        return p1.func_175626_b(p2, getLightValue(p0, p1, p2));
    }
    /** isAssociatedBlock */
    public boolean func_149667_c(Block p0) { return this == p0; }
    /** isReplaceableOreGen: Forge's default: the vein's target predicate says (stone for the vanilla ores) */
    public boolean isReplaceableOreGen(IBlockState p0, IBlockAccess p1, BlockPos p2, com.google.common.base.Predicate p3) {
        return p3 != null && p3.apply(p0);
    }
    public int getExpDrop(IBlockState p0, IBlockAccess p1, BlockPos p2, int p3) {
        return 0;
    }
    /** getAmbientOcclusionLightValue */
    public float func_185485_f(IBlockState p0) { return p0.func_185904_a().func_76230_c() && p0.func_185917_h() ? 0.2F : 1.0F; }
    /** isCollidable */
    public boolean func_149703_v() { return true; }
    public void setDefaultSlipperiness(float p0) {
        field_149765_K = p0;
    }
    public boolean isBed(IBlockState p0, IBlockAccess p1, BlockPos p2, Entity p3) {
        legacybridge.facade.Stub.hit("Block.isBed(Lnet/minecraft/block/state/IBlockState;Lnet/minecraft/world/IBlockAccess;Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/entity/Entity;)Z");
        return false;
    }
    /** isFertile, as Forge: wet farmland */
    public boolean isFertile(World world, BlockPos pos) {
        return this == Blocks.field_150458_ak && world.func_180495_p(pos).func_177229_b(BlockFarmland.field_176531_a) instanceof Integer wet && wet > 0;
    }
    /** isExceptionBlockForAttaching: blocks nothing hangs on though they are full */
    protected static boolean func_193384_b(Block p0) {
        return p0 instanceof BlockShulkerBox || p0 instanceof BlockLeaves || p0 instanceof BlockTrapDoor
            || Set.of("beacon", "cauldron", "glass", "glowstone", "ice", "sea_lantern", "stained_glass").stream().anyMatch(n -> ("minecraft:" + n).equals(String.valueOf(p0.getRegistryName())));
    }
    public float getSlipperiness(IBlockState p0, IBlockAccess p1, BlockPos p2, Entity p3) { return field_149765_K; }
    public boolean isBurning(IBlockAccess p0, BlockPos p1) { return false; }
    public boolean isFireSource(World p0, BlockPos p1, EnumFacing p2) { return p2 == EnumFacing.UP && (this == Blocks.field_150424_aL || this == Blocks.field_189877_df); }
    /** Forge: whether comparators also hear of this block through one block. shortcut: not asked */
    public boolean getWeakChanges(IBlockAccess p0, BlockPos p1) { return false; }
    /** Forge: null leaves the answer to the material. shortcut: not asked */
    public Boolean isAABBInsideMaterial(World p0, BlockPos p1, AxisAlignedBB p2, Material p3) { return null; }
    /** hasCustomBreakingProgress */
    public boolean func_190946_v(IBlockState p0) { return false; }
    public boolean isFoliage(IBlockAccess p0, BlockPos p1) { return false; }
    /** fillWithRain. shortcut: not called */
    public void func_176224_k(World p0, BlockPos p1) {}
}
