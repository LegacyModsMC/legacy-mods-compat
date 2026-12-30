package legacybridge.facade.world;

import legacybridge.facade.backend.Backend;
import legacybridge.v1122.net.minecraft.block.Block;
import legacybridge.v1122.net.minecraft.block.state.IBlockState;
import legacybridge.v1122.net.minecraft.init.Blocks;
import legacybridge.v1122.net.minecraft.tileentity.TileEntity;
import legacybridge.v1122.net.minecraft.util.ITickable;
import legacybridge.v1122.net.minecraft.util.math.BlockPos;

/**
 * The legacy (1.12.2) World legacy code sees for one modern level (D16), built on Backend.WorldAccess.
 * Blocks, tile entities and ticking follow 1.12.2: setTileEntity validates the tile entity, adds it to
 * the loaded/tickable lists and calls onLoad; tick() posts the world tick events around ticking every
 * tile entity still in the tickable list, as World.updateEntities did.
 */
// shortcut: server side only, no chunks, lighting, entities or neighbour notifications yet; add as legacy code needs them (stub hits show which).
public class BridgedWorld extends legacybridge.v1122.net.minecraft.world.World {
    private final Backend.WorldAccess access;

    /** Forge chunk tickets (ForgeChunkManager) */
    public legacybridge.v1122.net.minecraft.item.ItemStack legacyBridgeBlockItem(legacybridge.v1122.net.minecraft.util.math.BlockPos pos) { return access == null ? null : access.blockItem(pos.func_177958_n(), pos.func_177956_o(), pos.func_177952_p()); }
    public int legacyBridgeBreakEvent(legacybridge.v1122.net.minecraft.entity.player.EntityPlayer player, legacybridge.v1122.net.minecraft.util.math.BlockPos pos) { return access == null || field_72995_K ? 0 : access.breakEvent(player, pos.func_177958_n(), pos.func_177956_o(), pos.func_177952_p()); }
    public boolean legacyBridgeHarvestVanilla(legacybridge.v1122.net.minecraft.entity.player.EntityPlayer player, legacybridge.v1122.net.minecraft.util.math.BlockPos pos, legacybridge.v1122.net.minecraft.item.ItemStack tool) { return access != null && !field_72995_K && access.harvestVanilla(player, pos.func_177958_n(), pos.func_177956_o(), pos.func_177952_p(), tool); }
    public void legacyBridgeForceChunk(int chunkX, int chunkZ, boolean forced) { if (!field_72995_K) access.forceChunk(chunkX, chunkZ, forced); }

    public BridgedWorld(Backend.WorldAccess access) {
        this.access = access;
        this.border = new legacybridge.v1122.net.minecraft.world.border.WorldBorder(access);
        this.field_72995_K = access != null && access.isRemote(); // isRemote (no access: a mod's own dummy world)
        this.field_73012_v = new java.util.Random();   // rand
        this.field_147482_g = new java.util.ArrayList(); // loadedTileEntityList
        this.field_175730_i = new TickList(); // tickableTileEntities
        // shortcut: legacy code sees no players or entities yet (e.g. IC2 machine sound/animation events reach no one); add legacy player wrappers with GUIs.
        this.field_73010_i = new java.util.ArrayList(); // playerEntities
        this.field_72996_f = new LoadedEntities(); // loadedEntityList
        this.field_73011_w = provider(access.dimension()).legacyBridgeAttach(this); // provider
        // a mod's own dimension (D22): its provider class, set up as 1.12.2 did (setWorld -> init makes its biome provider)
        int dim = access.dimension();
        if (legacybridge.v1122.net.minecraftforge.common.DimensionManager.isDimensionRegistered(dim)) {
            try {
                var own = legacybridge.v1122.net.minecraftforge.common.DimensionManager.createProviderFor(dim);
                if (own != null) { this.field_73011_w = own; own.func_76558_a(this); }
            } catch (RuntimeException | LinkageError e) {
                org.apache.logging.log4j.LogManager.getLogger("LegacyBridge").error("dimension {}: the mod's world provider failed, using the bridge's", dim, e);
                this.field_73011_w = provider(dim).legacyBridgeAttach(this);
            }
        }
    }

    /** getMinecraftServer: legacy code (IC2's energy net) checks it's on the server thread before moving energy. */
    @Override public legacybridge.v1122.net.minecraft.server.MinecraftServer func_73046_m() { return Server.INSTANCE; }

    /** The legacy view of the running modern server. */
    // shortcut: only the server-thread check; add player lists, commands etc. as legacy code asks (stub hits).
    /** The one 1.12.2 MinecraftServer legacy code sees (FMLCommonHandler.getMinecraftServerInstance). */
    public static legacybridge.v1122.net.minecraft.server.MinecraftServer server() { return Server.INSTANCE; }

    // ---- time, weather, light, redstone (1.12.2's questions, the modern world's answers)
    /** getWorldTime */
    @Override public long func_72820_D() { return access == null ? 0 : access.dayTime(); }
    /** isDaytime */
    @Override public boolean func_72935_r() { return ownSky() ? func_175657_ab() < 4 : access == null || access.daytime(); }
    /** A mod's dimension keeps its own time of day (the Aether's eternal day): its provider says where the sun is. */
    private boolean ownSky() {
        if (field_73011_w == null || field_73011_w.getClass() == provider(field_73011_w.getDimension()).getClass()) return false;
        return OWN_SKY.get(field_73011_w.getClass());
    }
    private long angleTick = Long.MIN_VALUE, angleTime;
    private float angle;
    /** Asked by every mob every tick, so looked up once per class. */
    private static final ClassValue<Boolean> OWN_SKY = new ClassValue<>() {
        @Override protected Boolean computeValue(Class<?> type) {
            return legacybridge.facade.Overrides.has(type, legacybridge.v1122.net.minecraft.world.WorldProvider.class, "func_76563_a");
        }
    };
    /** getCelestialAngle: 1.12.2's own curve over the 24000-tick day (World.func_72929_e makes radians of it) */
    @Override public float func_72826_c(float partialTicks) {
        if (ownSky()) {
            if (field_72995_K) return field_73011_w.func_76563_a(func_72820_D(), partialTicks);
            // the server's once a tick, as 1.12.2 kept it: every mob asks if it is day, and the Aether's answer moves its clock on and tells every player
            long tick = access.gameTime(), time = func_72820_D();
            if (tick != angleTick || time != angleTime) {
                angle = field_73011_w.func_76563_a(time, partialTicks);
                angleTick = tick;
                angleTime = time;
            }
            return angle;
        }
        float f = ((int) (func_72820_D() % 24000L) + partialTicks) / 24000F - 0.25F;
        if (f < 0) f++;
        if (f > 1) f--;
        float eased = 1F - (float) ((Math.cos(f * Math.PI) + 1D) / 2D);
        return f + (eased - f) / 3F;
    }
    // ---- the sky, as a mod's own sky renderer asks (1.12.2 World handed each of these to the provider)
    /** getSkyColor */
    @Override public legacybridge.v1122.net.minecraft.util.math.Vec3d func_72833_a(legacybridge.v1122.net.minecraft.entity.Entity camera, float partialTicks) { return field_73011_w.getSkyColor(camera, partialTicks); }
    /** getCloudColour */
    @Override public legacybridge.v1122.net.minecraft.util.math.Vec3d func_72824_f(float partialTicks) { return field_73011_w.getCloudColor(partialTicks); }
    /** getStarBrightness: none by day, half at most in the night (1.12.2's curve) */
    @Override public float func_72880_h(float partialTicks) {
        float f = Math.clamp(1F - ((float) Math.cos(func_72826_c(partialTicks) * Math.PI * 2D) * 2F + 0.25F), 0F, 1F);
        return f * f * 0.5F;
    }
    /** getHorizon */
    @Override public double func_72919_O() { return field_73011_w.getHorizon(); }
    /** isRaining */
    @Override public boolean func_72896_J() { return access != null && access.raining(); }
    /** isThundering */
    @Override public boolean func_72911_I() { return access != null && access.thundering(); }
    /** getRainStrength */
    @Override public float func_72867_j(float partialTicks) { return access == null ? 0 : access.rainStrength(partialTicks); }
    /** getThunderStrength */
    @Override public float func_72819_i(float partialTicks) { return access == null ? 0 : access.thunderStrength(partialTicks); }
    /** getLightFor */
    @Override public int func_175642_b(legacybridge.v1122.net.minecraft.world.EnumSkyBlock kind, BlockPos pos) {
        boolean sky = kind == legacybridge.v1122.net.minecraft.world.EnumSkyBlock.SKY;
        return access == null ? (sky ? 15 : 0) : access.light(sky, pos.func_177958_n(), pos.func_177956_o(), pos.func_177952_p());
    }
    /** isBlockIndirectlyGettingPowered: the strongest signal from the six neighbours */
    @Override public int func_175687_A(BlockPos pos) { return access == null ? 0 : access.redstonePower(pos.func_177958_n(), pos.func_177956_o(), pos.func_177952_p()); }
    /** isBlockPowered */
    @Override public boolean func_175640_z(BlockPos pos) { return func_175687_A(pos) > 0; }
    /** playSound (at a block) */
    @Override public void func_184133_a(legacybridge.v1122.net.minecraft.entity.player.EntityPlayer player, BlockPos pos, legacybridge.v1122.net.minecraft.util.SoundEvent sound, legacybridge.v1122.net.minecraft.util.SoundCategory category, float volume, float pitch) {
        func_184148_a(player, pos.func_177958_n() + 0.5, pos.func_177956_o() + 0.5, pos.func_177952_p() + 0.5, sound, category, volume, pitch);
    }
    /** playEvent: 2001 (block broken: sound + particles); other events are still unbridged */
    @Override public void func_175718_b(int type, BlockPos pos, int data) {
        if (type == 2001 && access != null) access.breakEffects(pos.func_177958_n(), pos.func_177956_o(), pos.func_177952_p(), data == 0 ? null : legacybridge.v1122.net.minecraft.block.Block.func_176220_d(data));
        else super.func_175718_b(type, pos, data);
    }
    /** playSound (at a point) */
    @Override public void func_184148_a(legacybridge.v1122.net.minecraft.entity.player.EntityPlayer player, double x, double y, double z, legacybridge.v1122.net.minecraft.util.SoundEvent sound, legacybridge.v1122.net.minecraft.util.SoundCategory category, float volume, float pitch) {
        if (access == null || sound == null) return;
        var name = sound.func_187503_a() != null ? sound.func_187503_a() : sound.getRegistryName();
        if (name != null) access.playSound(player, x, y, z, name.toString(), category == null ? "MASTER" : category.name(), volume, pitch);
    }
    /** playSound (client, at a point; 1.12 does nothing on a server) */
    @Override public void func_184134_a(double x, double y, double z, legacybridge.v1122.net.minecraft.util.SoundEvent sound, legacybridge.v1122.net.minecraft.util.SoundCategory category, float volume, float pitch, boolean distanceDelay) {
        if (field_72995_K) func_184148_a(null, x, y, z, sound, category, volume, pitch);
    }
    /** scheduleUpdate */
    @Override public void func_175684_a(BlockPos pos, legacybridge.v1122.net.minecraft.block.Block block, int delay) {
        if (access != null) access.scheduleTick(pos.func_177958_n(), pos.func_177956_o(), pos.func_177952_p(), delay);
    }
    /** notifyNeighborsOfStateChange */
    @Override public void func_175685_c(BlockPos pos, legacybridge.v1122.net.minecraft.block.Block block, boolean observers) {
        if (access != null) access.notifyNeighbors(pos.func_177958_n(), pos.func_177956_o(), pos.func_177952_p());
    }
    /** neighborChanged */
    @Override public void func_190524_a(BlockPos pos, legacybridge.v1122.net.minecraft.block.Block block, BlockPos from) {
        if (access != null) access.notifyBlock(pos.func_177958_n(), pos.func_177956_o(), pos.func_177952_p(), from.func_177958_n(), from.func_177956_o(), from.func_177952_p());
    }
    /** getRedstonePower: the signal the block there gives towards that side */
    @Override public int func_175651_c(BlockPos pos, legacybridge.v1122.net.minecraft.util.EnumFacing side) { return access == null ? 0 : access.signal(pos.func_177958_n(), pos.func_177956_o(), pos.func_177952_p(), side.func_176745_a()); }
    /** isBlockTickPending */
    @Override public boolean func_175691_a(BlockPos pos, legacybridge.v1122.net.minecraft.block.Block block) { return access != null && access.tickScheduled(pos.func_177958_n(), pos.func_177956_o(), pos.func_177952_p()); }
    /** setWorldTime */
    @Override public void func_72877_b(long time) { if (access != null && !field_72995_K) access.setDayTime(time); }
    private final legacybridge.v1122.net.minecraft.world.border.WorldBorder border;
    /** getWorldBorder */
    @Override public legacybridge.v1122.net.minecraft.world.border.WorldBorder func_175723_af() { return border; }
    /** checkNoEntityCollision: nothing that blocks building (mobs, players, boats) in the box, "except" and what it rides aside */
    @Override public boolean func_72917_a(legacybridge.v1122.net.minecraft.util.math.AxisAlignedBB b, legacybridge.v1122.net.minecraft.entity.Entity except) {
        return access == null || !access.entityInTheWay(b.field_72340_a, b.field_72338_b, b.field_72339_c, b.field_72336_d, b.field_72337_e, b.field_72334_f, except);
    }
    /** isAreaLoaded: the four corners' chunks */
    @Override public boolean func_175697_a(BlockPos pos, int radius) {
        if (access == null) return true;
        int x = pos.func_177958_n(), y = pos.func_177956_o(), z = pos.func_177952_p();
        return access.isLoaded(x - radius, y, z - radius) && access.isLoaded(x + radius, y, z - radius) && access.isLoaded(x - radius, y, z + radius) && access.isLoaded(x + radius, y, z + radius);
    }

    /** The server's loaded legacy worlds. shortcut: the three 1.12.2 dimensions (0, -1, 1); modded dimensions when a mod adds one. */
    public static java.util.List<BridgedWorld> serverWorlds() {
        java.util.List<BridgedWorld> out = new java.util.ArrayList<>();
        for (int dim : new int[] {0, -1, 1})
            if (legacybridge.facade.backend.Backend.Holder.get().serverWorld(dim) instanceof BridgedWorld w) out.add(w);
        return out;
    }

    static final class Server extends legacybridge.v1122.net.minecraft.server.MinecraftServer {
        static final Server INSTANCE = new Server();
        /** getEntityWorld: the overworld (1.12.2 MinecraftServer returned world 0). */
        @Override public legacybridge.v1122.net.minecraft.world.World func_130014_f_() { return Backend.Holder.get().serverWorld(0) instanceof BridgedWorld w ? w : null; }
        @Override public boolean func_152345_ab() { return Backend.Holder.get().isServerThread(); } // isCallingFromMinecraftThread
    }

    private static final class Provider extends legacybridge.v1122.net.minecraft.world.WorldProvider {
        /** canRespawnHere */
        @Override public boolean func_76567_e() { return false; }
        /** isSurfaceWorld */
        @Override public boolean func_76569_d() { return false; }
    }

    /** provider: 1.12.2's own class per vanilla dimension. Any other dimension without a mod's provider gets a plain one. */
    private static legacybridge.v1122.net.minecraft.world.WorldProvider provider(int dimension) {
        var p = switch (dimension) {
            case -1 -> new legacybridge.v1122.net.minecraft.world.WorldProviderHell();
            case 1 -> new legacybridge.v1122.net.minecraft.world.WorldProviderEnd();
            case 0 -> new legacybridge.v1122.net.minecraft.world.WorldProviderSurface();
            default -> new Provider();
        };
        p.setDimension(dimension);
        return p;
    }

    public Backend.WorldAccess access() { return access; }

    /** getBlockState: a bridged block's state from its variant; a modern-only block reads as stone. */
    @Override public IBlockState func_180495_p(BlockPos pos) {
        return access.blockState(pos.func_177958_n(), pos.func_177956_o(), pos.func_177952_p());
    }

    /** setBlockState */
    @Override public boolean func_180501_a(BlockPos pos, IBlockState state, int flags) {
        int meta;
        try { meta = state.func_177230_c().func_176201_c(state); } catch (RuntimeException e) { meta = 0; }
        if (!access.setBlock(pos.func_177958_n(), pos.func_177956_o(), pos.func_177952_p(), state.func_177230_c(), meta, flags)) return false;
        // as 1.12.2's chunk: a block with a tile entity gets a fresh one if none is there yet
        if (state.func_177230_c().hasTileEntity(state) && func_175625_s(pos) == null) {
            TileEntity te = state.func_177230_c().createTileEntity(this, state);
            if (te != null) func_175690_a(pos, te);
        }
        return true;
    }

    /** sendBlockBreakProgress (BuildCraft's quarry shows its drill's progress this way) */
    @Override public void func_175715_c(int breakerId, BlockPos pos, int progress) { if (!field_72995_K) access.breakProgress(breakerId, pos.func_177958_n(), pos.func_177956_o(), pos.func_177952_p(), progress); }

    /** setBlockState with flags 3 */
    @Override public boolean func_175656_a(BlockPos pos, IBlockState state) { return func_180501_a(pos, state, 3); }

    @Override public boolean func_175623_d(BlockPos pos) { return access.isAir(pos.func_177958_n(), pos.func_177956_o(), pos.func_177952_p()); }

    /** canMineBlock. shortcut: always (no adventure-mode or spawn-protection gating for legacy code), like EntityPlayer.canPlayerEdit */
    @Override public boolean func_175660_a(legacybridge.v1122.net.minecraft.entity.player.EntityPlayer player, BlockPos pos) { return true; }

    /** getTileEntity */
    @Override public TileEntity func_175625_s(BlockPos pos) { return access.tileEntity(pos.func_177958_n(), pos.func_177956_o(), pos.func_177952_p()); }

    /** setTileEntity: as 1.12.2, the tile entity joins this world at pos and starts ticking if it can. */
    @Override public void func_175690_a(BlockPos pos, TileEntity te) {
        TileEntity old = func_175625_s(pos);
        if (old != null && old != te) removeLoaded(old);
        if (te != null) { // before it is stored, as 1.12.2's chunk: storing saves it, and OpenModsLib only has its data once validated
            te.func_145834_a(this);       // setWorld
            te.func_174878_a(pos);        // setPos
            te.func_145829_t();           // validate
        }
        access.setTileEntity(pos.func_177958_n(), pos.func_177956_o(), pos.func_177952_p(), te);
        if (te == null) return;
        if (!field_147482_g.contains(te)) field_147482_g.add(te);
        if (te instanceof ITickable && !field_175730_i.contains(te)) field_175730_i.add(te);
        te.onLoad();
    }

    /** removeTileEntity */
    public void func_175713_t(BlockPos pos) {
        TileEntity te = func_175625_s(pos);
        if (te == null) return;
        te.func_145843_s();           // invalidate
        removeLoaded(te);
        access.setTileEntity(pos.func_177958_n(), pos.func_177956_o(), pos.func_177952_p(), null);
    }

    /** 1.12.2 client chunk (Chunk/World.addTileEntity): a tile entity made from the server's data joins the loaded and ticking lists. */
    public void legacyBridgeAddClientTile(TileEntity te) {
        te.func_145829_t(); // validate
        if (!field_147482_g.contains(te)) field_147482_g.add(te);
        if (te instanceof ITickable && !field_175730_i.contains(te)) field_175730_i.add(te);
        te.onLoad();
    }

    /** The client's copy went away (block removed, chunk unloaded): invalidated and out of the lists. */
    public void legacyBridgeRemoveClientTile(TileEntity te) {
        te.func_145843_s();
        removeLoaded(te);
    }

    private void removeLoaded(TileEntity te) {
        field_147482_g.remove(te);
        field_175730_i.remove(te);
    }

    /** A tile entity of this world whose chunk unloaded (Tier 3 calls it): stop ticking it, as 1.12.2. */
    public void unloaded(TileEntity te, boolean chunkUnload) {
        if (chunkUnload) te.onChunkUnload(); // a block removed is not an unload: BuildCraft's marker cache would keep an "unloaded" marker for the gone block
        removeLoaded(te);
    }

    @Override public void markAndNotifyBlock(BlockPos pos, legacybridge.v1122.net.minecraft.world.chunk.Chunk chunk, IBlockState oldState, IBlockState newState, int flags) {}
    @Override public long func_82737_E() { return access.gameTime(); }     // getTotalWorldTime
    @Override public boolean func_175667_e(BlockPos pos) { return access.isLoaded(pos.func_177958_n(), pos.func_177956_o(), pos.func_177952_p()); }  // isBlockLoaded
    /** isOutsideBuildHeight: the modern world's real limits (1.12.2's were 0-255) */
    @Override public boolean func_189509_E(BlockPos pos) { return pos.func_177956_o() < access.worldBottom() || pos.func_177956_o() >= access.worldHeight(); }
    // getHeight: blocks are below it. During world generation 1.12.2's 256, not the modern 320: mods scale ore heights by it (Thaumcraft quartz getHeight()/4, cinnabar /5), so 320 put them at the surface. Otherwise the real height (building above 256 keeps working).
    /** getActualHeight (1.12.2: the provider's, 256 or the nether's 128): the world's height; portals search and build below it */
    @Override public int func_72940_L() { return func_72800_K(); }
    @Override public int func_72800_K() { return legacybridge.v1122.net.minecraftforge.fml.common.registry.GameRegistry.GENERATING.get() ? Math.min(256, access.worldHeight()) : access.worldHeight(); }
    /** getHeight(pos): the same x/z at the column's height (BuildCraft's oil lakes sit on the terrain) */
    @Override public BlockPos func_175645_m(BlockPos pos) { return new BlockPos(pos.func_177958_n(), access.height(pos.func_177958_n(), pos.func_177952_p()), pos.func_177952_p()); }
    /** getHeight(x, z) */
    @Override public int func_189649_b(int x, int z) { return access.height(x, z); }
    /** canSnowAt and canBlockFreezeNoWater: a mod's chunk generator lays snow and ice with these. */
    @Override public boolean func_175708_f(BlockPos p, boolean checkLight) { return access.snows(p.func_177958_n(), p.func_177956_o(), p.func_177952_p()); }
    @Override public boolean func_175675_v(BlockPos p) { return access.freezes(p.func_177958_n(), p.func_177956_o(), p.func_177952_p()); }
    /** getPrecipitationHeight. shortcut: it is the column height (the world's heightmap), not 1.12.2's rain-blocking and solid-or-liquid refinements */
    @Override public BlockPos func_175725_q(BlockPos pos) { return func_175645_m(pos); }
    @Override public void func_175666_e(BlockPos pos, Block block) {}      // updateComparatorOutputLevel

    /** Knows whether anything was added or removed: the tick loop then needn't search the whole list for every machine in it. */
    private static final class TickList extends java.util.ArrayList<Object> {
        int changes() { return modCount; }
        @Override public Object set(int i, Object o) { modCount++; return super.set(i, o); }
    }

    /** One modern level tick: world tick events around ticking the tickable tile entities, as 1.12.2. */
    public void tick() {
        var side = legacybridge.v1122.net.minecraftforge.fml.relauncher.Side.SERVER;
        // a client world ticks its tile entities too (1.12.2 World.updateEntities: BuildCraft's quarry moves its drill there); WorldTickEvent is server-only, as in Forge 1.12.2
        if (!field_72995_K) legacybridge.v1122.net.minecraftforge.common.ForgeHooks.legacyBridgePost(new legacybridge.v1122.net.minecraftforge.fml.common.gameevent.TickEvent.WorldTickEvent(side, legacybridge.v1122.net.minecraftforge.fml.common.gameevent.TickEvent.Phase.START, this));
        int before = field_175730_i instanceof TickList l ? l.changes() : -1;
        for (Object o : new java.util.ArrayList<>(field_175730_i)) {
            TileEntity te = (TileEntity) o;
            if (!te.func_145837_r() && (field_175730_i instanceof TickList l && l.changes() == before || field_175730_i.contains(te))) { // not invalidated, still subscribed
                try { ((ITickable) te).func_73660_a(); }
                catch (RuntimeException e) {
                    org.apache.logging.log4j.LogManager.getLogger("LegacyBridge").error("legacy tile entity {} at {} failed to tick; it stops ticking", te, te.func_174877_v(), e);
                    field_175730_i.remove(te);
                }
            }
        }
        if (!field_72995_K) legacybridge.v1122.net.minecraftforge.common.ForgeHooks.legacyBridgePost(new legacybridge.v1122.net.minecraftforge.fml.common.gameevent.TickEvent.WorldTickEvent(side, legacybridge.v1122.net.minecraftforge.fml.common.gameevent.TickEvent.Phase.END, this));
    }

    // ---- biomes, chunks, generation (D18)

    /** getBiome */
    @Override public legacybridge.v1122.net.minecraft.world.biome.Biome func_180494_b(BlockPos pos) {
        // a mod dimension's chunk generator runs on worker threads and asks for biomes (the Aether's quicksoil): its own biome provider answers,
        // as the live level would wait for the server thread, which may be waiting for this worker (deadlock, 19 Dec)
        var mod = field_73011_w == null ? null : field_73011_w.func_177499_m();
        if (mod != null && (!Backend.Holder.get().isServerThread() || legacybridge.v1122.net.minecraftforge.fml.common.registry.GameRegistry.GENERATING.get())) { // populate too: its chunk may still be generating
            var b = mod.func_180300_a(pos, null);
            if (b != null) return b;
        }
        String id = access.biome(pos.func_177958_n(), pos.func_177956_o(), pos.func_177952_p());
        var own = legacybridge.v1122.net.minecraft.world.biome.BridgedBiome.modBiome(id);
        return own != null ? own : legacybridge.v1122.net.minecraft.world.biome.BridgedBiome.of(id, () -> access.biomeTypes(id), () -> access.climate(id));
    }

    private final legacybridge.v1122.net.minecraft.world.biome.BiomeProvider biomes = new legacybridge.v1122.net.minecraft.world.biome.BiomeProvider() {
        @Override public legacybridge.v1122.net.minecraft.world.biome.Biome func_180631_a(BlockPos pos) { return func_180494_b(pos); }
    };

    protected void legacyBridgeParticles(legacybridge.v1122.net.minecraft.util.EnumParticleTypes type, boolean far, double x, double y, double z, int count, double dx, double dy, double dz, double speed, int[] args) {
        if (access != null && type != null) access.particles(type.name(), far, x, y, z, count, dx, dy, dz, speed, args);
    }

    /** getBiomeProvider */
    @Override public legacybridge.v1122.net.minecraft.world.biome.BiomeProvider func_72959_q() {
        var own = field_73011_w == null ? null : field_73011_w.func_177499_m(); // a mod's provider made its own (D22)
        return own != null ? own : biomes;
    }

    /** getDifficulty */
    @Override public legacybridge.v1122.net.minecraft.world.EnumDifficulty func_175659_aa() { return access == null ? super.func_175659_aa() : legacybridge.v1122.net.minecraft.world.EnumDifficulty.values()[access.difficulty()]; }
    /** getDifficultyForLocation */
    @Override public legacybridge.v1122.net.minecraft.world.DifficultyInstance func_175649_E(BlockPos pos) {
        return access == null ? super.func_175649_E(pos) : new legacybridge.v1122.net.minecraft.world.DifficultyInstance(access.localDifficulty(pos.func_177958_n(), pos.func_177956_o(), pos.func_177952_p()));
    }
    /** getSeaLevel */
    @Override public int func_181545_F() { return access.seaLevel(); }

    /** shortcut: legacy Chunk handles are kept for the world's life (IC2 keys data by them); fine for a play session, revisit for huge worlds. */
    private final java.util.Map<Long, legacybridge.v1122.net.minecraft.world.chunk.Chunk> chunks = new java.util.concurrent.ConcurrentHashMap<>();

    /** getChunkFromChunkCoords: a handle with its coordinates and world (blocks go through the world). */
    @Override public legacybridge.v1122.net.minecraft.world.chunk.Chunk func_72964_e(int cx, int cz) {
        return chunks.computeIfAbsent(((long) cx << 32) ^ (cz & 0xFFFFFFFFL), k -> new legacybridge.v1122.net.minecraft.world.chunk.Chunk(this, cx, cz));
    }

    /** getChunkFromBlockCoords */
    @Override public legacybridge.v1122.net.minecraft.world.chunk.Chunk func_175726_f(BlockPos pos) { return func_72964_e(pos.func_177958_n() >> 4, pos.func_177952_p() >> 4); }

    private final legacybridge.v1122.net.minecraft.world.chunk.IChunkProvider chunkProvider = new legacybridge.v1122.net.minecraft.world.chunk.IChunkProvider() {
        @Override public legacybridge.v1122.net.minecraft.world.chunk.Chunk func_186025_d(int x, int z) { return func_72964_e(x, z); }
        @Override public legacybridge.v1122.net.minecraft.world.chunk.Chunk func_186026_b(int x, int z) { return func_72964_e(x, z); }
    };

    /** getSpawnPoint: Forge asks the provider (a mod's may search its own dimension for ground, as Mystcraft's ages do) */
    @Override public BlockPos func_175694_M() { return field_73011_w == null ? legacyBridgeSpawn() : field_73011_w.getSpawnPoint(); }
    /** The modern world's spawn: what a provider without its own answers. */
    public BlockPos legacyBridgeSpawn() { if (access == null) return BlockPos.field_177992_a; int[] p = access.worldSpawn(); return new BlockPos(p[0], p[1], p[2]); }
    /** getChunkProvider */
    @Override public legacybridge.v1122.net.minecraft.world.chunk.IChunkProvider func_72863_F() { return chunkProvider; }

    /** getSeed: the modern world's (BuildCraft's oil places itself from it) */
    private legacybridge.v1122.net.minecraft.world.storage.WorldInfo info;
    /** getWorldInfo */
    @Override public synchronized legacybridge.v1122.net.minecraft.world.storage.WorldInfo func_72912_H() {
        if (info == null) {
            var dir = access == null ? null : access.legacyDataDir();
            info = legacybridge.v1122.net.minecraft.world.storage.WorldInfo.legacyBridge(func_72905_C(), dir == null ? null : dir.getParent());
            info.legacyBridgeAccess = access;
            field_72986_A = info;
        }
        return field_72986_A; // a mod may have put its own around it (an age with its own clock and weather)
    }
    @Override public long func_72905_C() { return access == null ? 0L : access.seed(); }

    private legacybridge.v1122.net.minecraft.world.gen.IChunkGenerator legacyChunkGenerator;
    private boolean legacyChunkGeneratorMade;
    /** Held around every run of the generator ({@link GeneratorRuns}). */
    public final java.util.concurrent.locks.ReentrantLock legacyBridgeGeneratorLock = new java.util.concurrent.locks.ReentrantLock();
    /** A mod dimension's own chunk generator (its provider's createChunkGenerator, made once); null in the vanilla three (D22). */
    public synchronized legacybridge.v1122.net.minecraft.world.gen.IChunkGenerator legacyBridgeChunkGenerator() {
        if (!legacyChunkGeneratorMade) {
            legacyChunkGeneratorMade = true;
            if (!(field_73011_w.getClass() == provider(field_73011_w.getDimension()).getClass())) {
                try { legacyChunkGenerator = field_73011_w.func_186060_c(); }
                catch (RuntimeException | LinkageError e) { org.apache.logging.log4j.LogManager.getLogger("LegacyBridge").error("dimension {}: the mod's chunk generator could not be made", field_73011_w.getDimension(), e); }
            }
        }
        return legacyChunkGenerator;
    }

    /** Run the legacy world generators for a newly generated chunk, as 1.12.2 FML did when populating it. */
    public void generate(int cx, int cz) {
        var gen = legacyBridgeChunkGenerator();
        if (gen != null) {
            legacyBridgeGeneratorLock.lock();
            // as 1.12.2 did on loading a chunk: structure starts aren't saved, this makes them again (a temple half built at a restart)
            try { gen.func_180514_a(func_72964_e(cx, cz), cx, cz); }
            catch (RuntimeException | LinkageError e) { // a mod's fault must not stop the server: the chunk goes without
                org.apache.logging.log4j.LogManager.getLogger("LegacyBridge").error("dimension {}: the mod's generator failed to populate chunk {},{}", field_73011_w.getDimension(), cx, cz, e);
            } finally { legacyBridgeGeneratorLock.unlock(); }
        }
        legacybridge.v1122.net.minecraftforge.fml.common.registry.GameRegistry.legacyBridgeGenerate(cx, cz, this, access.seed(), chunkProvider);
    }

    // ---- entities (D20 note "mod entities")
    /**
     * spawnEntity: a dropped item, experience or lightning becomes the modern one; a mod's entity (EntityRegistry.registerModEntity) a modern entity of its
     * own type that runs it (server). shortcut: a client-only entity (spawned in a client world) isn't shown.
     */
    @Override public boolean func_72838_d(legacybridge.v1122.net.minecraft.entity.Entity e) {
        if (e instanceof legacybridge.v1122.net.minecraft.entity.item.EntityItem item) {
            if (item.func_92059_d().func_190926_b()) return false;
            access.spawnItem(item.field_70165_t, item.field_70163_u, item.field_70161_v, item.func_92059_d(), item.field_70159_w, item.field_70181_x, item.field_70179_y, item.legacyBridgePickupDelay, item.func_190530_aW());
            return true;
        }
        if (field_72995_K) { e.field_70170_p = this; return access.spawnEntity(e); }
        e.field_70170_p = this;
        if (e instanceof legacybridge.v1122.net.minecraft.entity.item.EntityXPOrb orb) { access.spawnExperience(e.field_70165_t, e.field_70163_u, e.field_70161_v, orb.field_70530_e); return true; }
        if (e instanceof legacybridge.v1122.net.minecraft.entity.effect.EntityLightningBolt bolt) { access.spawnLightning(e.field_70165_t, e.field_70163_u, e.field_70161_v, bolt.legacyBridgeEffectOnly); return true; }
        if (access.spawnEntity(e)) return true;
        org.apache.logging.log4j.LogManager.getLogger("LegacyBridge").debug("legacy entity {} not spawned: its class isn't registered", e);
        return false;
    }

    @Override public Boolean legacyBridgeStartRiding(legacybridge.v1122.net.minecraft.entity.Entity rider, legacybridge.v1122.net.minecraft.entity.Entity vehicle, boolean force) { return access == null ? null : access.startRiding(rider, vehicle, force); }
    @Override public boolean legacyBridgeDismount(legacybridge.v1122.net.minecraft.entity.Entity rider) { return access != null && access.dismount(rider); }

    @Override public double legacyBridgeNearestPlayerSq(legacybridge.v1122.net.minecraft.entity.Entity e) {
        return access == null ? super.legacyBridgeNearestPlayerSq(e) : access.nearestPlayerSq(e.field_70165_t, e.field_70163_u, e.field_70161_v);
    }
    private java.util.List<legacybridge.v1122.net.minecraft.entity.Entity> entitiesIn(legacybridge.v1122.net.minecraft.util.math.AxisAlignedBB b) {
        return access.entities(b.field_72340_a, b.field_72338_b, b.field_72339_c, b.field_72336_d, b.field_72337_e, b.field_72334_f);
    }
    /** getEntitiesWithinAABBExcludingEntity. shortcut: modern-only entities (mobs, items) aren't seen; bridged mod entities and players are */
    @Override public java.util.List func_72839_b(legacybridge.v1122.net.minecraft.entity.Entity except, legacybridge.v1122.net.minecraft.util.math.AxisAlignedBB box) { return func_175674_a(except, box, null); }
    /** getEntitiesInAABBexcluding */
    @Override public java.util.List func_175674_a(legacybridge.v1122.net.minecraft.entity.Entity except, legacybridge.v1122.net.minecraft.util.math.AxisAlignedBB box, com.google.common.base.Predicate filter) {
        java.util.List out = new java.util.ArrayList();
        for (var e : entitiesIn(box)) if (e != except && (filter == null || filter.apply(e))) out.add(e);
        return out;
    }
    /** getEntitiesWithinAABB */
    @Override public java.util.List func_72872_a(java.lang.Class type, legacybridge.v1122.net.minecraft.util.math.AxisAlignedBB box) { return func_175647_a(type, box, null); }
    @Override public java.util.List func_175647_a(java.lang.Class type, legacybridge.v1122.net.minecraft.util.math.AxisAlignedBB box, com.google.common.base.Predicate filter) {
        java.util.List out = new java.util.ArrayList();
        for (var e : entitiesIn(box)) if (type.isInstance(e) && (filter == null || filter.apply(e))) out.add(e);
        return out;
    }
    /** Stand-ins for the modern mobs and dropped items in a portal's scan box (Compat.portalEntities). */
    public java.util.List<legacybridge.v1122.net.minecraft.entity.Entity> legacyBridgePortalTravellers(legacybridge.v1122.net.minecraft.util.math.AxisAlignedBB b, int nx, int ny, int nz, double plane) {
        return access.portalTravellers(b.field_72340_a, b.field_72338_b, b.field_72339_c, b.field_72336_d, b.field_72337_e, b.field_72334_f, nx, ny, nz, plane);
    }
    /** Stand-ins for the vanilla mobs in the box, to look at only (Compat.scanTargets). */
    public java.util.List<legacybridge.v1122.net.minecraft.entity.Entity> legacyBridgeScanTargets(legacybridge.v1122.net.minecraft.util.math.AxisAlignedBB b) {
        return access.scanTargets(b.field_72340_a, b.field_72338_b, b.field_72339_c, b.field_72336_d, b.field_72337_e, b.field_72334_f);
    }
    /** Client: the local player, if a portal with this face could take it (Compat.portalEntities). */
    public legacybridge.v1122.net.minecraft.entity.Entity legacyBridgePortalPlayer(legacybridge.v1122.net.minecraft.util.math.AxisAlignedBB b, int nx, int ny, int nz, double plane) {
        return access.portalPlayer(b.field_72340_a, b.field_72338_b, b.field_72339_c, b.field_72336_d, b.field_72337_e, b.field_72334_f, nx, ny, nz, plane);
    }
    @Override public int legacyBridgeDoor(int x, int y, int z) { return access == null ? -1 : access.door(x, y, z); }
    @Override public void legacyBridgeSetDoor(int x, int y, int z, boolean open) { if (access != null && !field_72995_K) access.setDoor(x, y, z, open); }
    /** setEntityState: the entity's copy on every client that tracks it runs handleStatusUpdate(state) */
    @Override public void func_72960_a(legacybridge.v1122.net.minecraft.entity.Entity e, byte state) { if (access != null && !field_72995_K && e != null) access.entityState(e, state); }
    /** getEntityByID: among this world's legacy entities and players (the Aether's accessory packet names the player) */
    @Override public legacybridge.v1122.net.minecraft.entity.Entity func_73045_a(int id) {
        for (Object o : field_73010_i) if (((legacybridge.v1122.net.minecraft.entity.Entity) o).func_145782_y() == id) return (legacybridge.v1122.net.minecraft.entity.Entity) o;
        if (field_72995_K) { // a client's world doesn't list its own player
            var own = legacybridge.v1122.net.minecraft.client.Minecraft.func_71410_x().field_71439_g;
            if (own != null && own.func_145782_y() == id) return own;
        }
        return access.entityById(id);
    }
    /** getEntityFromUuid (WorldServer) */
    public legacybridge.v1122.net.minecraft.entity.Entity func_175733_a(java.util.UUID id) { return id == null || access == null ? null : access.entityByUuid(id); }
    /** loadedEntityList: what is in the world now, read afresh each tick; mods read it (OpenBlocks' bear trap finds its catch), the game keeps it. */
    private final class LoadedEntities extends java.util.AbstractList<legacybridge.v1122.net.minecraft.entity.Entity> {
        private java.util.List<legacybridge.v1122.net.minecraft.entity.Entity> now = java.util.List.of();
        private long at = Long.MIN_VALUE;
        private java.util.List<legacybridge.v1122.net.minecraft.entity.Entity> now() {
            if (access == null) return now;
            long t = func_82737_E();
            if (t != at) { at = t; now = java.util.List.copyOf(access.allEntities()); }
            return now;
        }
        @Override public legacybridge.v1122.net.minecraft.entity.Entity get(int i) { return now().get(i); }
        @Override public int size() { return now().size(); }
        @Override public java.util.Iterator<legacybridge.v1122.net.minecraft.entity.Entity> iterator() { at = Long.MIN_VALUE; return now().iterator(); }
        @Override public void add(int i, legacybridge.v1122.net.minecraft.entity.Entity e) {} // spawnEntity adds, setDead takes away
        @Override public boolean remove(Object e) { return false; }
    }
    /** getCollisionBoxes: the block boxes in the way, then GetCollisionBoxesEvent as Forge (mods may remove boxes). shortcut: no world border or other entities' boxes */
    @Override public java.util.List func_184144_a(legacybridge.v1122.net.minecraft.entity.Entity e, legacybridge.v1122.net.minecraft.util.math.AxisAlignedBB b) {
        java.util.List out = new java.util.ArrayList();
        for (double[] d : access.collisionBoxes(b.field_72340_a, b.field_72338_b, b.field_72339_c, b.field_72336_d, b.field_72337_e, b.field_72334_f))
            out.add(new legacybridge.v1122.net.minecraft.util.math.AxisAlignedBB(d[0], d[1], d[2], d[3], d[4], d[5]));
        legacybridge.v1122.net.minecraftforge.common.ForgeHooks.legacyBridgePost(new legacybridge.v1122.net.minecraftforge.event.world.GetCollisionBoxesEvent(this, e, b, out));
        return out;
    }
    /** rayTraceBlocks: the modern game's ray trace over the blocks' shapes (a mod's block: its legacy boxes, D20 "shapes"). shortcut: returnLastUncollidableBlock is ignored */
    @Override public legacybridge.v1122.net.minecraft.util.math.RayTraceResult func_147447_a(legacybridge.v1122.net.minecraft.util.math.Vec3d a, legacybridge.v1122.net.minecraft.util.math.Vec3d b, boolean liquids, boolean ignoreNoBox, boolean returnLast) {
        if (a == null || b == null || Double.isNaN(a.field_72450_a + a.field_72448_b + a.field_72449_c + b.field_72450_a + b.field_72448_b + b.field_72449_c)) return null;
        double drop = 0;
        if (field_73010_i != null) for (Object o : field_73010_i) if (drop == 0 && o instanceof BridgedPlayer p)
            drop = BridgedPlayer.eyeDrop(a.field_72450_a, a.field_72448_b, a.field_72449_c, p.field_70165_t, p.field_70163_u, p.field_70161_v, p.func_70093_af(), p.func_70047_e());
        double[] h = access.rayTrace(a.field_72450_a, a.field_72448_b - drop, a.field_72449_c, b.field_72450_a, b.field_72448_b - drop, b.field_72449_c, liquids, ignoreNoBox);
        if (h == null) return null;
        return new legacybridge.v1122.net.minecraft.util.math.RayTraceResult(new legacybridge.v1122.net.minecraft.util.math.Vec3d(h[0], h[1], h[2]),
                legacybridge.v1122.net.minecraft.util.EnumFacing.func_82600_a((int) h[6]), new BlockPos((int) h[3], (int) h[4], (int) h[5]));
    }
    @Override public legacybridge.v1122.net.minecraft.util.math.RayTraceResult func_72901_a(legacybridge.v1122.net.minecraft.util.math.Vec3d a, legacybridge.v1122.net.minecraft.util.math.Vec3d b, boolean liquids) { return func_147447_a(a, b, liquids, false, false); }
    /** newExplosion: the modern game's explosion (it hurts modern mobs too); the returned legacy one only describes it */
    @Override public legacybridge.v1122.net.minecraft.world.Explosion func_72885_a(legacybridge.v1122.net.minecraft.entity.Entity e, double x, double y, double z, float size, boolean fire, boolean terrain) {
        if (!field_72995_K) access.explode(e, x, y, z, size, fire, terrain);
        return new legacybridge.v1122.net.minecraft.world.Explosion(this, e, x, y, z, size, fire, terrain);
    }

    // ---- updates (D20): what changed reaches the client copy, which redraws
    private static int x(legacybridge.v1122.net.minecraft.util.math.BlockPos p) { return p.func_177958_n(); }
    private static int y(legacybridge.v1122.net.minecraft.util.math.BlockPos p) { return p.func_177956_o(); }
    private static int z(legacybridge.v1122.net.minecraft.util.math.BlockPos p) { return p.func_177952_p(); }

    /** checkLightFor */
    @Override public boolean func_180500_c(legacybridge.v1122.net.minecraft.world.EnumSkyBlock kind, legacybridge.v1122.net.minecraft.util.math.BlockPos pos) { access.lightChanged(x(pos), y(pos), z(pos)); return true; }

    /** notifyBlockUpdate */
    @Override public void func_184138_a(legacybridge.v1122.net.minecraft.util.math.BlockPos pos, legacybridge.v1122.net.minecraft.block.state.IBlockState oldState, legacybridge.v1122.net.minecraft.block.state.IBlockState newState, int flags) {
        access.blockUpdated(x(pos), y(pos), z(pos));
    }

    /** addBlockEvent: the modern block event reaches both sides' tile entity (LegacyBridgeBlockEntity.triggerEvent). */
    @Override public void func_175641_c(legacybridge.v1122.net.minecraft.util.math.BlockPos pos, legacybridge.v1122.net.minecraft.block.Block block, int id, int param) {
        access.blockEvent(x(pos), y(pos), z(pos), id, param);
    }

    /** markBlockRangeForRenderUpdate */
    @Override public void func_175704_b(legacybridge.v1122.net.minecraft.util.math.BlockPos from, legacybridge.v1122.net.minecraft.util.math.BlockPos to) {
        if (!field_72995_K) return; // only a client draws
        for (int bx = Math.min(x(from), x(to)); bx <= Math.max(x(from), x(to)); bx++)
            for (int by = Math.min(y(from), y(to)); by <= Math.max(y(from), y(to)); by++)
                for (int bz = Math.min(z(from), z(to)); bz <= Math.max(z(from), z(to)); bz++) access.blockUpdated(bx, by, bz);
    }

    /** markChunkDirty */
    @Override public void func_175646_b(legacybridge.v1122.net.minecraft.util.math.BlockPos pos, legacybridge.v1122.net.minecraft.tileentity.TileEntity te) {
        access.markDirty(x(pos), y(pos), z(pos));
    }
    /** The players whose client has that chunk (WorldServer's PlayerChunkMap). */
    public java.util.Set<java.util.UUID> legacyBridgeWatchers(int cx, int cz) { return access.chunkWatchers(cx, cz); }
    /** isBlockLoaded(pos, allowEmpty) */
    @Override public boolean func_175668_a(legacybridge.v1122.net.minecraft.util.math.BlockPos pos, boolean allowEmpty) { return access.isLoaded(x(pos), y(pos), z(pos)); }
}
