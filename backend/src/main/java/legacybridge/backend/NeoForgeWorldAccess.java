package legacybridge.backend;

import legacybridge.facade.backend.Backend;
import legacybridge.v1122.net.minecraft.util.ResourceLocation;
import legacybridge.v1122.net.minecraftforge.fml.common.registry.ForgeRegistries;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/** Backend.WorldAccess over one modern level: the server's (D16) or the client's copy (D20). */
final class NeoForgeWorldAccess implements Backend.WorldAccess {
    private final net.minecraft.world.level.Level level;

    private final boolean modDimension; // asked on every read: worked out once

    NeoForgeWorldAccess(net.minecraft.world.level.Level level) {
        this.level = level;
        modDimension = level instanceof ServerLevel sl && LegacyDimensions.idOf(sl.dimension()) != null;
    }

    @Override public boolean isRemote() { return level.isClientSide(); }

    /**
     * The display's thread at work on the server's world in single player (CodeChickenLib keeps its tickers by dimension number, so the client's
     * tick runs the server's parts too). 1.12.2 let it; today a chunk asked for there waits for the server thread, forever if that lags. Reads
     * take the loaded chunk, changes and notices go to the server thread ({@link #handOver}).
     */
    private boolean fromDisplay() {
        return level instanceof ServerLevel sl && !sl.getServer().isSameThread() && net.neoforged.fml.loading.FMLEnvironment.getDist().isClient() && LegacyNetwork.Client.isThread();
    }
    private boolean handOver(Runnable change) {
        if (!fromDisplay()) return false;
        ((ServerLevel) level).getServer().execute(change);
        return true;
    }

    /** The chunk the server thread read last (legacy scans read a column, then the next: the Aether's portal search reads 34 million blocks). */
    private static net.minecraft.world.level.chunk.LevelChunk lastChunk;

    /** Every tick, and when a chunk unloads: the next read asks the game again. */
    static void forgetChunk() { lastChunk = null; }

    /** What {@code level.getBlockState} answers (air for a chunk {@link #unbuilt}), without finding the chunk again for every block of it. */
    BlockState state(int x, int y, int z) {
        if (fromDisplay() && ((ServerLevel) level).getChunkSource().getChunkForLighting(x >> 4, z >> 4) instanceof net.minecraft.world.level.chunk.ChunkAccess c)
            return (c instanceof net.minecraft.world.level.chunk.ImposterProtoChunk full ? full.getWrapped() : c).getBlockState(new BlockPos(x, y, z));
        if (!(level instanceof ServerLevel sl) || !sl.getServer().isSameThread() || sl.isDebug())
            return unbuilt(x, z) ? net.minecraft.world.level.block.Blocks.AIR.defaultBlockState() : level.getBlockState(new BlockPos(x, y, z));
        var chunk = lastChunk;
        if (chunk == null || chunk.getLevel() != sl || chunk.getPos().x() != x >> 4 || chunk.getPos().z() != z >> 4) {
            if (unbuilt(x, z)) return net.minecraft.world.level.block.Blocks.AIR.defaultBlockState();
            if (Math.abs((long) x) >= 29_999_984 || Math.abs((long) z) >= 29_999_984) return level.getBlockState(new BlockPos(x, y, z)); // past the world's edge: no chunk there
            lastChunk = chunk = sl.getChunk(x >> 4, z >> 4);
        }
        int i = chunk.getSectionIndex(y);
        if (i < 0 || i >= chunk.getSectionsCount()) return net.minecraft.world.level.block.Blocks.VOID_AIR.defaultBlockState();
        var section = chunk.getSection(i);
        return section.hasOnlyAir() ? net.minecraft.world.level.block.Blocks.AIR.defaultBlockState() : section.getBlockState(x & 15, y & 15, z & 15);
    }

    /**
     * A mod dimension's populate (D22) touching a chunk that isn't fully loaded: reads see air and writes are dropped, as the modern game's own
     * world generation is limited to its region. Waiting for that chunk would deadlock: the server thread holds the mod's generator lock, which the
     * worker making the chunk needs (19 Dec: the Aether's clouds and bronze dungeons reach past the chunk's neighbours).
     * shortcut: a structure reaching further than the 8 loaded neighbours is cut off there; generate it in pieces per chunk if a mod's dungeons come out broken.
     */
    private boolean unbuiltRisk() {
        return modDimension && legacybridge.v1122.net.minecraftforge.fml.common.registry.GameRegistry.GENERATING.get();
    }

    private boolean unbuilt(int x, int z) {
        return unbuiltRisk() && ((ServerLevel) level).getChunkSource().getChunkNow(x >> 4, z >> 4) == null;
    }

    @Override public legacybridge.v1122.net.minecraft.block.Block block(int x, int y, int z) {
        return legacyBlock(state(x, y, z).getBlock());
    }

    /** The legacy state a modern state stands for (a vanilla block: its legacy default state); null if there is none. */
    static legacybridge.v1122.net.minecraft.block.state.IBlockState legacyState(BlockState state) {
        return state.getBlock() instanceof LegacyBridgeBlock b ? b.legacyState(state) : vanilla(state).legacy;
    }

    /** What a block that isn't a mod's is to legacy code: the state it stands for (null: none), its metadata, and what getBlockState answers. */
    record Vanilla(legacybridge.v1122.net.minecraft.block.state.IBlockState legacy, int meta, legacybridge.v1122.net.minecraft.block.state.IBlockState read) {
        static Vanilla of(BlockState state) {
            var same = sameId(state.getBlock());
            var legacy = same != null ? withModernValues(same.func_176223_P(), state) : flattened(state.getBlock());
            if (legacy == null) legacy = newerBlock(state);
            int meta = 0;
            try { if (legacy != null) meta = legacy.func_177230_c().func_176201_c(legacy) & 15; } catch (RuntimeException e) { /* 0 */ }
            return new Vanilla(legacy, meta, state.isAir() ? legacybridge.v1122.net.minecraft.init.Blocks.field_150350_a.func_176223_P()
                    : Backend.WorldAccess.stateFrom(legacy == null ? null : legacy.func_177230_c(), meta));
        }
    }

    /** Worked out once per state (a quarry or new chunks read thousands of blocks a tick) until the tags, which decide {@link #newerBlock}, load again. */
    private static volatile java.util.Map<BlockState, Vanilla> vanilla = new java.util.concurrent.ConcurrentHashMap<>();
    static void forgetVanilla() { vanilla = new java.util.concurrent.ConcurrentHashMap<>(); }
    static Vanilla vanilla(BlockState state) {
        var known = vanilla;
        var v = known.get(state);
        if (v == null) known.put(state, v = Vanilla.of(state));
        return v;
    }

    /** A vanilla block's legacy default state with every property both versions name alike set from the modern state (a dispenser's facing, water's level). */
    @SuppressWarnings({"unchecked", "rawtypes"})
    static legacybridge.v1122.net.minecraft.block.state.IBlockState withModernValues(legacybridge.v1122.net.minecraft.block.state.IBlockState legacy, BlockState state) {
        var result = legacy;
        for (Object o : legacy.func_177227_a()) {
            var lp = (legacybridge.v1122.net.minecraft.block.properties.IProperty) o;
            for (var mp : state.getProperties()) {
                if (!mp.getName().equals(lp.func_177701_a())) continue;
                var value = lp.func_185929_b(((net.minecraft.world.level.block.state.properties.Property) mp).getName(state.getValue(mp)));
                if (value.isPresent()) result = result.func_177226_a(lp, (Comparable) value.get());
            }
        }
        return result;
    }

    /** The legacy block a modern block stands for. */
    static legacybridge.v1122.net.minecraft.block.Block legacyBlock(net.minecraft.world.level.block.Block block) {
        if (block instanceof LegacyBridgeBlock b) return b.legacy();
        var legacy = vanilla(block.defaultBlockState()).legacy;
        return legacy == null ? null : legacy.func_177230_c();
    }

    /**
     * A block 1.12.2 never had (tuff, deepslate ores): "deepslate_X" stands for X, others for the plain block their tool mines,
     * so legacy tools judge them right (IC2's Vajra breaks them fast). shortcut: by tool only (no hardness or harvest level of its own);
     * give them their own legacy stand-ins if a mod treats tuff differently from stone.
     */
    private static legacybridge.v1122.net.minecraft.block.state.IBlockState newerBlock(BlockState state) {
        Identifier id = BuiltInRegistries.BLOCK.getKey(state.getBlock());
        if (!id.getNamespace().equals("minecraft") || state.isAir()) return null;
        if (id.getPath().startsWith("deepslate_")) {
            var plain = ForgeRegistries.BLOCKS.getValue(new ResourceLocation("minecraft", id.getPath().substring("deepslate_".length())));
            if (plain != null && plain.getRegistryName() != null && !plain.getRegistryName().func_110623_a().equals("air")) return ((legacybridge.v1122.net.minecraft.block.Block) plain).func_176223_P();
        }
        String stand = state.is(net.minecraft.tags.BlockTags.MINEABLE_WITH_PICKAXE) ? "stone" : state.is(net.minecraft.tags.BlockTags.MINEABLE_WITH_SHOVEL) ? "dirt"
                : state.is(net.minecraft.tags.BlockTags.MINEABLE_WITH_AXE) ? "planks" : null;
        var b = stand == null ? null : ForgeRegistries.BLOCKS.getValue(new ResourceLocation("minecraft", stand));
        return b == null ? null : ((legacybridge.v1122.net.minecraft.block.Block) b).func_176223_P();
    }

    /** A vanilla block: the legacy vanilla block of the same id, or a renamed one (RENAMED_TO_LEGACY). */
    private static legacybridge.v1122.net.minecraft.block.Block sameId(net.minecraft.world.level.block.Block block) {
        Identifier id = BuiltInRegistries.BLOCK.getKey(block);
        String path = RENAMED_TO_LEGACY.getOrDefault(id.toString(), id.getPath());
        return (legacybridge.v1122.net.minecraft.block.Block) ForgeRegistries.BLOCKS.getValue(new ResourceLocation(id.getNamespace(), path));
    }

    /** A vanilla block split by the 1.13 flattening (oak_log was log:0): the legacy state its item came from, by the game's data fixers (LegacyFlattening). */
    private static legacybridge.v1122.net.minecraft.block.state.IBlockState flattened(net.minecraft.world.level.block.Block block) {
        var item = block.asItem();
        if (item == net.minecraft.world.item.Items.AIR) return null;
        Object[] l = LegacyFlattening.legacy(item);
        return l != null && l[0] instanceof legacybridge.v1122.net.minecraft.item.ItemBlock ib ? ib.func_179223_d().func_176203_a((Integer) l[1]) : null;
    }

    /** Vanilla blocks renamed since 1.12.2 that legacy world code looks for (IC2 trees need grass under them; ores replace stone). */
    private static final java.util.Map<String, String> RENAMED_TO_LEGACY = java.util.Map.of(
            "minecraft:grass_block", "grass", "minecraft:short_grass", "tallgrass", "minecraft:deepslate", "stone", "minecraft:water_cauldron", "cauldron");
    private static final java.util.Map<String, String> RENAMED_TO_MODERN = java.util.Map.of(
            "minecraft:grass", "grass_block", "minecraft:tallgrass", "short_grass",
            "minecraft:flowing_water", "water", "minecraft:flowing_lava", "lava");

    @Override public int meta(int x, int y, int z) {
        BlockState s = state(x, y, z);
        // a vanilla block: the metadata of the legacy state it stands for (a dispenser's facing, a birch log's variant)
        return s.getBlock() instanceof LegacyBridgeBlock b ? s.getValue(b.meta()) : vanilla(s).meta;
    }

    @Override public legacybridge.v1122.net.minecraft.block.state.IBlockState blockState(int x, int y, int z) {
        BlockState s = state(x, y, z);
        if (s.isAir()) return legacybridge.v1122.net.minecraft.init.Blocks.field_150350_a.func_176223_P(); // most of a scan: no lookup
        return s.getBlock() instanceof LegacyBridgeBlock b ? Backend.WorldAccess.stateFrom(b.legacy(), s.getValue(b.meta())) : vanilla(s).read;
    }

    // shortcut: today's doors (and subclasses); a mod's own door block is not seen as one
    @Override public int door(int x, int y, int z) {
        BlockState s = state(x, y, z);
        return s.getBlock() instanceof net.minecraft.world.level.block.DoorBlock d && d.type().canOpenByHand() ? s.getValue(net.minecraft.world.level.block.DoorBlock.OPEN) ? 1 : 0 : -1;
    }

    @Override public void setDoor(int x, int y, int z, boolean open) {
        var pos = new net.minecraft.core.BlockPos(x, y, z);
        BlockState s = state(x, y, z);
        if (door(x, y, z) >= 0) ((net.minecraft.world.level.block.DoorBlock) s.getBlock()).setOpen(null, level, s, pos, open);
    }

    @Override public boolean isAir(int x, int y, int z) { return state(x, y, z).isAir(); }

    /** IC2's te block keeps what it is in a property whose value (MetaTeBlock) holds a TeBlock; its id is the item's metadata (see ic2Variant). -1 if the state has none. */
    private static int ic2TypeId(legacybridge.v1122.net.minecraft.block.state.IBlockState legacy) {
        try {
            for (Object v : legacy.func_177228_b().values()) {
                java.lang.reflect.Field f;
                try { f = v.getClass().getField("teBlock"); } catch (NoSuchFieldException ignored) { continue; }
                Object tb = f.get(v);
                var getId = tb.getClass().getMethod("getId"); // on an enum constant's own (non-public) class
                getId.setAccessible(true);
                if (getId.invoke(tb) instanceof Integer id && id >= 0) return id;
            }
        } catch (ReflectiveOperationException | RuntimeException e) { LegacyBridgeMod.LOG.debug("no IC2 type in state {}: {}", legacy, e.toString()); }
        return -1;
    }

    /** The modern state a legacy state stands for (a bridged block: its metadata's state; a vanilla block: today's block and values), or null. */
    static BlockState modernState(legacybridge.v1122.net.minecraft.block.state.IBlockState legacy) {
        var block = legacy.func_177230_c();
        Block modern = LegacyRegistration.blocks().get(block);
        if (modern == null) {
            var rl = block.getRegistryName();
            if (rl == null) return null;
            Identifier mid = Identifier.fromNamespaceAndPath(rl.func_110624_b(), RENAMED_TO_MODERN.getOrDefault(rl.toString(), rl.func_110623_a()));
            var today = split(rl, block.func_180651_a(legacy), mid); // renamed or split up since (brick_block, stone's granite, coloured wool)
            if (BuiltInRegistries.BLOCK.containsKey(today)) mid = today;
            if (!BuiltInRegistries.BLOCK.containsKey(mid)) return null;
            return withLegacyValues(BuiltInRegistries.BLOCK.getValue(mid).defaultBlockState(), block, block.func_176201_c(legacy));
        }
        BlockState s = modern.defaultBlockState();
        if (modern instanceof LegacyBridgeBlock b) {
            int meta = ic2TypeId(legacy);
            if (meta < 0) meta = block.func_176201_c(legacy);
            if (meta <= b.maxMeta()) s = s.setValue(b.meta(), meta);
        }
        return s;
    }

    /** An id 1.13 split up (red_flower:2 is allium now): the block of the item it became, else the id given. */
    private static Identifier split(ResourceLocation legacy, int meta, Identifier otherwise) {
        String id = LegacyFlattening.modernId(legacy.toString(), meta);
        return id == null ? otherwise : Identifier.parse(id);
    }

    @Override public boolean setBlock(int x, int y, int z, legacybridge.v1122.net.minecraft.block.Block block, int meta, int flags) {
        if (handOver(() -> setBlock(x, y, z, block, meta, flags))) return true;
        if (unbuilt(x, z)) return false;
        BlockPos pos = new BlockPos(x, y, z);
        BlockState s = modernState(block, meta);
        if (s == null) return false;
        Block modern = s.getBlock();
        BlockState current = level.getBlockState(pos);
        // a machine keeps its variant (the item's, see ic2Variant); a plain block takes the legacy state's (rubber wood drying, regrowing resin)
        if (current.getBlock() == modern && !(modern instanceof LegacyBridgeBlock) && current != s) return level.setBlock(pos, s, flags & 3); // a vanilla block's state turned by legacy code (a screwdriver's facing)
        if (current.getBlock() == modern && ((modern instanceof LegacyBridgeEntityBlock && !metaIsState(block, current, meta)) || !(modern instanceof LegacyBridgeBlock pb) || current.getValue(pb.meta()) == meta || meta > pb.maxMeta())) return true;
        if (s.isAir()) removed = new Object[] {pos, current}; // legacy harvesting asks for its drops next (harvestVanilla)
        // populating a mod dimension: no neighbour or shape updates (they read the next block, maybe in an unloaded chunk); 1.12.2 populate used flag 2 anyway
        if (unbuiltRisk()) return level.setBlock(pos, s, (flags & 2) | Block.UPDATE_KNOWN_SHAPE);
        return level.setBlock(pos, s, flags & 3);
    }

    /** The modern state for a legacy block and metadata (bridged blocks by their variant, legacy vanilla ones by id); null when there is none. */
    static BlockState modernState(legacybridge.v1122.net.minecraft.block.Block block, int meta) {
        Block modern = LegacyRegistration.blocks().get(block);
        if (modern == null) { // a legacy vanilla block: the modern block of the same id
            var rl = block.getRegistryName();
            if (rl == null) return null;
            Identifier mid = Identifier.fromNamespaceAndPath(rl.func_110624_b(), RENAMED_TO_MODERN.getOrDefault(rl.toString(), rl.func_110623_a()));
            // unknown ids would come back as air: refuse rather than delete the block there
            if (!BuiltInRegistries.BLOCK.containsKey(mid)) mid = split(rl, meta, mid);
            if (!BuiltInRegistries.BLOCK.containsKey(mid)) { LegacyBridgeMod.LOG.warn("legacy code placed {} (no modern block); left as it was", rl); return null; }
            modern = BuiltInRegistries.BLOCK.getValue(mid);
            if (modern == net.minecraft.world.level.block.Blocks.CAULDRON && meta > 0) modern = net.minecraft.world.level.block.Blocks.WATER_CAULDRON; // one with water is a block of its own now
            if ((meta == 10 || meta == 15) && (modern == net.minecraft.world.level.block.Blocks.RED_MUSHROOM_BLOCK || modern == net.minecraft.world.level.block.Blocks.BROWN_MUSHROOM_BLOCK)) modern = net.minecraft.world.level.block.Blocks.MUSHROOM_STEM; // variants stem, all_stem
        }
        BlockState s = modern.defaultBlockState();
        if (modern instanceof LegacyBridgeBlock b && meta <= b.maxMeta()) s = s.setValue(b.meta(), meta);
        else if (!(modern instanceof LegacyBridgeBlock)) s = withLegacyValues(s, block, meta);
        return s;
    }

    /** A vanilla block's modern state with every property both versions name alike taken from the legacy metadata's state (a furnace's or glazed terracotta's facing). */
    @SuppressWarnings({"unchecked", "rawtypes"})
    private static BlockState withLegacyValues(BlockState s, legacybridge.v1122.net.minecraft.block.Block block, int meta) {
        legacybridge.v1122.net.minecraft.block.state.IBlockState legacy;
        try { legacy = block.func_176203_a(meta); } catch (RuntimeException e) { return s; }
        if (legacy == null) return s;
        for (Object o : legacy.func_177227_a()) {
            var lp = (legacybridge.v1122.net.minecraft.block.properties.IProperty) o;
            for (var mp : s.getProperties()) {
                if (!mp.getName().equals(lp.func_177701_a())) continue;
                var value = ((net.minecraft.world.level.block.state.properties.Property) mp).getValue(lp.func_177702_a(legacy.func_177229_b(lp)));
                if (value.isPresent()) s = s.setValue((net.minecraft.world.level.block.state.properties.Property) mp, (Comparable) value.get());
            }
        }
        return s;
    }

    /**
     * A tile-entity block whose metadata round-trips through its legacy state (BuildCraft's quarry: the facing is the meta) takes a
     * new meta from legacy code. One whose meta is a machine variant (IC2) keeps the item's.
     */
    private static boolean metaIsState(legacybridge.v1122.net.minecraft.block.Block block, BlockState current, int meta) {
        if (!(current.getBlock() instanceof LegacyBridgeBlock b) || meta > b.maxMeta()) return false;
        int cur = current.getValue(b.meta());
        try {
            if (cur == meta) return false;
            if (block.func_176201_c(block.func_176203_a(cur)) == cur) return true;
            return LegacyClientAssets.statesRoundTrip(block) && block.func_176201_c(block.func_176203_a(meta)) == meta; // a torch's default meta 0 is no state, the placed facing is
        } catch (RuntimeException e) { return false; }
    }

    /** A block entity being broken: legacy code asking for its drops still finds its tile entity there. */
    static final ThreadLocal<LegacyBridgeBlockEntity> BREAKING = new ThreadLocal<>();

    @Override public legacybridge.v1122.net.minecraft.tileentity.TileEntity tileEntity(int x, int y, int z) {
        if (unbuilt(x, z)) return null;
        LegacyBridgeBlockEntity breaking = BREAKING.get();
        if (breaking != null && breaking.getBlockPos().getX() == x && breaking.getBlockPos().getY() == y && breaking.getBlockPos().getZ() == z) return breaking.legacyOrRemoved();
        BlockPos pos = new BlockPos(x, y, z);
        if (level.getBlockEntity(pos) instanceof LegacyBridgeBlockEntity be && be.wake() != null) return be.legacy();
        if (level.isClientSide()) {
            var pending = LegacyBridgeBlockEntity.pendingAt(level, pos);
            return pending != null ? pending : LegacyModernInventory.at(level, pos);
        }
        if (level instanceof ServerLevel sl && legacybridge.v1122.net.minecraftforge.fml.common.registry.GameRegistry.GENERATING.get()
                && level.getBlockEntity(pos) instanceof net.minecraft.world.level.block.entity.ChestBlockEntity chest) return new LegacyModernChest(sl, chest);
        return LegacyModernInventory.at(level, pos); // a modern inventory (a chest) as a 1.12.2 tile entity
    }

    @Override public void setTileEntity(int x, int y, int z, legacybridge.v1122.net.minecraft.tileentity.TileEntity te) {
        if (unbuilt(x, z)) return;
        BlockPos pos = new BlockPos(x, y, z);
        // a client: the mod's data can come before the block does (IC2's network); 1.12.2 keeps the tile entity anyway, so hold it for the block entity
        if (level.isClientSide() && !(level.getBlockEntity(pos) instanceof LegacyBridgeBlockEntity)) { LegacyBridgeBlockEntity.hold(level, pos, te); return; }
        if (level.getBlockEntity(pos) instanceof LegacyBridgeBlockEntity be) {
            be.setLegacy(te);
            if (level.isClientSide()) LegacyBridgeBlockEntity.redrawLater(level, pos); // the mod fills it in after installing it (IC2): drawn at the end of the tick, as 1.12.2 drew lazily
            if (!level.isClientSide()) blockUpdated(x, y, z); // the client's copy gets the new tile entity
            int variant = level.isClientSide() ? -1 : ic2Variant(te); // the client's copy never changes blocks: the server does
            BlockState s = level.getBlockState(pos), v = s;
            if (variant >= 0 && s.getBlock() instanceof LegacyBridgeBlock b && variant <= b.maxMeta() && s.getValue(b.meta()) != variant)
                v = s.setValue(b.meta(), variant);
            if (!level.isClientSide() && te != null && v.getBlock() instanceof LegacyBridgeEntityBlock eb) v = v.setValue(LegacyBridgeBlock.OCCLUDES, eb.legacyOccludes(level, pos, v));
            if (v != s) level.setBlock(pos, v, 3); // same block: the block entity stays
        }
        else if (te != null) LegacyBridgeMod.LOG.warn("legacy tile entity {} at {},{},{} has no bridge block entity to live in", te, x, y, z);
    }

    /**
     * The variant an IC2 tile entity should show: its TeBlock id, which is also its item's metadata (a cable has none). IC2 keeps
     * the block's material in the legacy metadata, so a tile IC2 places itself would otherwise count as
     * whatever item variant shares that number. -1 for other tile entities.
     * shortcut: IC2's field and method found by name; generalise if another mod's block hides its type the same way.
     */
    static int ic2Variant(Object te) {
        if (te == null) return -1;
        for (Class<?> c = te.getClass(); c != null; c = c.getSuperclass()) {
            try {
                var f = c.getDeclaredField("teBlock");
                f.setAccessible(true);
                Object tb = f.get(te);
                if (tb == null) return -1;
                var getId = tb.getClass().getMethod("getId"); // on an enum constant's own (non-public) class
                getId.setAccessible(true);
                return (Integer) getId.invoke(tb); // -1: a tile with no item (cables)
            } catch (NoSuchFieldException ignored) {
            } catch (ReflectiveOperationException | RuntimeException e) {
                LegacyBridgeMod.LOG.debug("no IC2 variant for {}: {}", te, e.toString());
                return -1;
            }
        }
        return -1;
    }

    @Override public String biome(int x, int y, int z) {
        return level.getBiome(new BlockPos(x, y, z)).unwrapKey().map(k -> k.identifier().toString()).orElse("minecraft:plains");
    }

    @Override public java.util.Set<String> biomeTypes(String biomeId) {
        var reg = level.registryAccess().lookupOrThrow(net.minecraft.core.registries.Registries.BIOME);
        var holder = reg.get(net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.BIOME, Identifier.parse(biomeId)));
        java.util.Set<String> out = new java.util.HashSet<>();
        if (holder.isEmpty()) return out;
        for (String t : legacybridge.v1122.net.minecraftforge.common.BiomeDictionary.Type.names()) {
            String tag = "is_" + t.toLowerCase(java.util.Locale.ROOT);
            for (String ns : new String[]{"c", "minecraft"})
                if (holder.get().is(net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.BIOME, Identifier.fromNamespaceAndPath(ns, tag)))) out.add(t);
        }
        // 1.12.2 counted taiga as FOREST and CONIFEROUS (IC2 plants rubber trees by these); modern tags name it only is_taiga
        if (holder.get().is(net.minecraft.tags.BiomeTags.IS_TAIGA)) { out.add("FOREST"); out.add("CONIFEROUS"); }
        return out;
    }

    @Override public float[] climate(String biomeId) {
        var holder = level.registryAccess().lookupOrThrow(net.minecraft.core.registries.Registries.BIOME).get(net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.BIOME, Identifier.parse(biomeId)));
        if (holder.isEmpty()) return new float[] {0.8F, 0.4F};
        var c = holder.get().value().getModifiedClimateSettings();
        return new float[] {c.temperature(), c.downfall()};
    }

    /** <world>/data/legacybridge/<dimension>/: apart from today's own saved data. */
    @Override public java.nio.file.Path legacyDataDir() {
        if (!(level instanceof net.minecraft.server.level.ServerLevel sl)) return null;
        return legacyDataDir(sl.getServer(), sl.dimension());
    }
    static java.nio.file.Path legacyDataDir(net.minecraft.server.MinecraftServer server, net.minecraft.resources.ResourceKey<Level> dimension) {
        return server.getWorldPath(net.minecraft.world.level.storage.LevelResource.ROOT).resolve("data").resolve("legacybridge").resolve(dimension.identifier().toString().replace(':', '_'));
    }

    @Override public int difficulty() { return level.getDifficulty().getId(); }
    /** 0 off the server thread (chunk generation): asking there would wait for the server thread. */
    @Override public float localDifficulty(int x, int y, int z) {
        return level instanceof ServerLevel sl && sl.getServer().isSameThread() ? sl.getCurrentDifficultyAt(new BlockPos(x, y, z)).getSpecialMultiplier() : 0;
    }
    @Override public int seaLevel() { return level.getSeaLevel(); }
    // shortcut: legacy code still takes y 0 as the bottom (blocks below 0 are out of its reach); a y offset if a mod needs the deep levels
    @Override public int worldHeight() { return level.getMaxY() + 1; }
    @Override public int worldBottom() { return level.getMinY(); }
    @Override public boolean snows(int x, int y, int z) { var p = new BlockPos(x, y, z); return level.getBiome(p).value().shouldSnow(level, p); }
    @Override public boolean freezes(int x, int y, int z) { var p = new BlockPos(x, y, z); return level.getBiome(p).value().shouldFreeze(level, p, false); }
    @Override public boolean dungeon(int x, int y, int z, java.util.Random random) {
        return level instanceof ServerLevel sl && new net.minecraft.world.level.levelgen.feature.MonsterRoomFeature()
                .place(sl, sl.getChunkSource().getGenerator(), net.minecraft.util.RandomSource.create(random.nextLong()), new BlockPos(x, y, z));
    }
    @Override public int height(int x, int z) { return level.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING, x, z); }
    @Override public boolean isOperator(java.util.UUID player) {
        var server = level.getServer();
        var sp = server == null ? null : server.getPlayerList().getPlayer(player);
        return server.getPlayerList().isOp(sp != null ? sp.nameAndId() : new net.minecraft.server.players.NameAndId(player, "")); // the list knows them by id, also those not online
    }

    /** 1.12.2's rule names -> today's (from vanilla's GameRuleRegistryFix); "!" means the rule was turned around. */
    private static final java.util.Map<String, String> RULES = java.util.Map.ofEntries(
            java.util.Map.entry("commandBlockOutput", "command_block_output"), java.util.Map.entry("doDaylightCycle", "advance_time"),
            java.util.Map.entry("doEntityDrops", "entity_drops"), java.util.Map.entry("doLimitedCrafting", "limited_crafting"),
            java.util.Map.entry("doMobLoot", "mob_drops"), java.util.Map.entry("doMobSpawning", "spawn_mobs"),
            java.util.Map.entry("doTileDrops", "block_drops"), java.util.Map.entry("doWeatherCycle", "advance_weather"),
            java.util.Map.entry("keepInventory", "keep_inventory"), java.util.Map.entry("logAdminCommands", "log_admin_commands"),
            java.util.Map.entry("maxCommandChainLength", "max_command_sequence_length"), java.util.Map.entry("maxEntityCramming", "max_entity_cramming"),
            java.util.Map.entry("mobGriefing", "mob_griefing"), java.util.Map.entry("naturalRegeneration", "natural_health_regeneration"),
            java.util.Map.entry("randomTickSpeed", "random_tick_speed"), java.util.Map.entry("reducedDebugInfo", "reduced_debug_info"),
            java.util.Map.entry("sendCommandFeedback", "send_command_feedback"), java.util.Map.entry("showDeathMessages", "show_death_messages"),
            java.util.Map.entry("spawnRadius", "respawn_radius"), java.util.Map.entry("spectatorsGenerateChunks", "spectators_generate_chunks"),
            java.util.Map.entry("announceAdvancements", "show_advancement_messages"), java.util.Map.entry("disableElytraMovementCheck", "!elytra_movement_check"));

    // shortcut: the server's rules only (a client copy answers null, so false/0), and rules a mod adds (GameRules.addGameRule) don't exist; add them when a mod needs one
    @Override public String gameRule(String name) {
        if (!(level instanceof ServerLevel sl)) return null;
        if (name.equals("doFireTick")) return String.valueOf(sl.getGameRules().get(net.minecraft.world.level.gamerules.GameRules.FIRE_SPREAD_RADIUS_AROUND_PLAYER) != 0);
        String id = RULES.get(name);
        if (id == null) return null;
        var rule = BuiltInRegistries.GAME_RULE.getValue(Identifier.withDefaultNamespace(id.replace("!", "")));
        if (rule == null) return null;
        String value = sl.getGameRules().getAsString(rule);
        return id.startsWith("!") ? String.valueOf(!Boolean.parseBoolean(value)) : value;
    }

    @Override public long seed() { return level instanceof ServerLevel sl ? sl.getSeed() : 0L; } // the client never knows the seed

    @Override public int light(int x, int y, int z) { return unbuilt(x, z) ? 15 : level.getMaxLocalRawBrightness(new BlockPos(x, y, z)); }
    @Override public boolean canSeeSky(int x, int y, int z) { return unbuilt(x, z) || level.canSeeSky(new BlockPos(x, y, z)); }

    /** Like /forceload's ticket but not saved: mods get their own saved tickets back and ask again (ForgeChunkManager), and a chunk nobody asks for stays unloaded. */
    private static final net.minecraft.server.level.TicketType LEGACY_FORCED = new net.minecraft.server.level.TicketType(net.minecraft.server.level.TicketType.NO_TIMEOUT,
            net.minecraft.server.level.TicketType.FLAG_LOADING | net.minecraft.server.level.TicketType.FLAG_SIMULATION | net.minecraft.server.level.TicketType.FLAG_KEEP_DIMENSION_ACTIVE);
    @Override public void forceChunk(int chunkX, int chunkZ, boolean forced) {
        if (!(level instanceof ServerLevel sl)) return;
        var pos = new net.minecraft.world.level.ChunkPos(chunkX, chunkZ);
        if (forced) sl.getChunkSource().addTicketWithRadius(LEGACY_FORCED, pos, 2); else sl.getChunkSource().removeTicketWithRadius(LEGACY_FORCED, pos, 2); // 2: entities tick
    }
    @Override public long[] loadedChunks() {
        if (!(level instanceof ServerLevel sl)) return new long[0];
        var out = new it.unimi.dsi.fastutil.longs.LongArrayList();
        sl.getChunkSource().chunkMap.forEachReadyToSendChunk(c -> out.add(c.getPos().pack()));
        return out.toLongArray();
    }

    @Override public void spawnItem(double x, double y, double z, legacybridge.v1122.net.minecraft.item.ItemStack stack, double mx, double my, double mz, int pickupDelay, boolean invulnerable) {
        var modern = LegacyStacks.toModern(stack);
        if (modern.isEmpty()) return;
        var e = new net.minecraft.world.entity.item.ItemEntity(level, x, y, z, modern, mx, my, mz);
        e.setPickUpDelay(pickupDelay);
        e.setPermanentlyInvulnerable(invulnerable); // the Aether's boss drops: the Sun Spirit's key falls beside lava
        level.addFreshEntity(e);
    }

    private Object[] removed; // the last block legacy code removed: {pos, modern state}

    @Override public int breakEvent(legacybridge.v1122.net.minecraft.entity.player.EntityPlayer player, int x, int y, int z) {
        if (!(level instanceof net.minecraft.server.level.ServerLevel sl) || player == null || !(LegacyMenus.modern(player.func_110124_au()) instanceof net.minecraft.server.level.ServerPlayer sp)) return 0;
        BlockPos pos = new BlockPos(x, y, z);
        BlockState s = level.getBlockState(pos);
        if (LegacyBridgeItem.breakAsked(() -> net.neoforged.neoforge.common.CommonHooks.fireBlockBreak(sl, sp.gameMode.getGameModeForPlayer(), sp, pos, s).isCanceled())) return -1;
        var tool = sp.getMainHandItem();
        return net.minecraft.world.item.enchantment.EnchantmentHelper.processBlockExperience(sl, tool, s.getExpDrop(sl, pos, level.getBlockEntity(pos), sp, tool));
    }

    @Override public boolean harvestVanilla(legacybridge.v1122.net.minecraft.entity.player.EntityPlayer player, int x, int y, int z, legacybridge.v1122.net.minecraft.item.ItemStack tool) {
        if (!(level instanceof net.minecraft.server.level.ServerLevel sl)) return false;
        BlockPos pos = new BlockPos(x, y, z);
        BlockState s = removed != null && removed[0].equals(pos) ? (BlockState) removed[1] : level.getBlockState(pos);
        if (s.isAir() || s.getBlock() instanceof LegacyBridgeBlock) return false;
        var p = player == null ? null : LegacyMenus.modern(player.func_110124_au());
        var t = tool == null || tool.func_190926_b() ? net.minecraft.world.item.ItemStack.EMPTY : LegacyStacks.toModern(tool);
        for (var drop : Block.getDrops(s, sl, pos, null, p, t)) Block.popResource(level, pos, drop);
        return true;
    }

    @Override public legacybridge.v1122.net.minecraft.item.ItemStack blockItem(int x, int y, int z) {
        var item = state(x, y, z).getBlock().asItem();
        return item == net.minecraft.world.item.Items.AIR ? null : LegacyStacks.toLegacy(new net.minecraft.world.item.ItemStack(item));
    }

    // ---- entities (D20 note "mod entities")
    /** The newest bridged entity spawned (the smoke reads it: a level search can miss an entity whose chunk section isn't loaded yet). */
    static volatile LegacyBridgeEntity LAST_SPAWNED;
    private static final java.util.Set<String> SPAWNED = java.util.concurrent.ConcurrentHashMap.newKeySet();
    @Override public boolean spawnEntity(legacybridge.v1122.net.minecraft.entity.Entity e) {
        var type = LegacyBridgeEntity.typeOf(e.getClass());
        if (level.isClientSide()) { // 1.12.2 ticked what a mod spawned on the client too (the Aether's parachute holds the player there)
            if (type != null) LegacyPlayerTick.Client.own(e);
            return type != null;
        }
        if (e instanceof legacybridge.v1122.net.minecraft.entity.item.EntityXPOrb orb) // champions' and pech's extra experience
            return level.addFreshEntity(new net.minecraft.world.entity.ExperienceOrb(level, e.field_70165_t, e.field_70163_u, e.field_70161_v, orb.field_70530_e));
        if (type == null) { // a mob of the game made by a mod (ProjectE's mob randomizer), or one it kept and lets go (a net). shortcut: a new one of that kind; of what the mod itself set on it only age and name count
            var key = legacybridge.v1122.net.minecraft.entity.EntityList.func_191301_a(e);
            if (key == null) return false;
            var kept = e.legacyBridgeCreature == null ? null : LegacyMobView.load(e.legacyBridgeCreature, (net.minecraft.server.level.ServerLevel) level);
            var kind = LegacyMobView.kindOf(e);
            var m = kept != null ? kept : kind == null ? null : kind.create(level, net.minecraft.world.entity.EntitySpawnReason.MOB_SUMMONED);
            if (m instanceof net.minecraft.world.entity.projectile.Projectile || m instanceof net.minecraft.world.entity.item.PrimedTnt) return launch(e, m);
            if (!(m instanceof net.minecraft.world.entity.LivingEntity)) return false;
            if (kept == null && e instanceof legacybridge.v1122.net.minecraft.entity.monster.EntityCreeper c) { // charge and blast size as the mod set them
                var out = net.minecraft.world.level.storage.TagValueOutput.createWithContext(net.minecraft.util.ProblemReporter.DISCARDING, level.registryAccess());
                m.saveWithoutId(out);
                var set = c.func_189511_e(new legacybridge.v1122.net.minecraft.nbt.NBTTagCompound());
                out.putBoolean("powered", set.func_74767_n("powered"));
                out.putByte("ExplosionRadius", set.func_74771_c("ExplosionRadius"));
                m.load(net.minecraft.world.level.storage.TagValueInput.create(net.minecraft.util.ProblemReporter.DISCARDING, level.registryAccess(), out.buildResult()));
            }
            m.snapTo(e.field_70165_t, e.field_70163_u, e.field_70161_v, e.field_70177_z, e.field_70125_A);
            if (e instanceof legacybridge.v1122.net.minecraft.entity.EntityAgeable a && m instanceof net.minecraft.world.entity.AgeableMob g) g.setAge(a.func_70874_b()); // a baby stays one
            if (e.func_145818_k_() && !(m.hasCustomName() && m.getCustomName().getString().equals(e.func_95999_t()))) m.setCustomName(net.minecraft.network.chat.Component.literal(e.func_95999_t()));
            return level.addFreshEntity(m);
        }
        var modern = new LegacyBridgeEntity(type, level, e);
        boolean added = level.addFreshEntity(modern);
        if (added) LAST_SPAWNED = modern;
        if (SPAWNED.add(e.getClass().getName())) LegacyBridgeMod.LOG.info("legacy entity {} joins the level as {} (added: {}; logged once per class)", e, BuiltInRegistries.ENTITY_TYPE.getKey(type), added);
        return added;
    }

    /** A projectile or lit TNT of the game that a mod made: flies as the mod set it off, for the one who threw it. */
    private boolean launch(legacybridge.v1122.net.minecraft.entity.Entity e, net.minecraft.world.entity.Entity m) {
        m.snapTo(e.field_70165_t, e.field_70163_u, e.field_70161_v, e.field_70177_z, e.field_70125_A);
        m.setDeltaMovement(e.field_70159_w, e.field_70181_x, e.field_70179_y);
        var by = switch (e) {
            case legacybridge.v1122.net.minecraft.entity.projectile.EntityThrowable t -> t.func_85052_h();
            case legacybridge.v1122.net.minecraft.entity.projectile.EntityArrow a -> a.field_70250_c;
            case legacybridge.v1122.net.minecraft.entity.projectile.EntityFireball f -> f.field_70235_a;
            default -> null;
        };
        if (by != null && m instanceof net.minecraft.world.entity.projectile.Projectile p) p.setOwner(modern(by));
        if (e instanceof legacybridge.v1122.net.minecraft.entity.projectile.EntityArrow a && m instanceof net.minecraft.world.entity.projectile.arrow.AbstractArrow n) n.setBaseDamage(a.func_70242_d());
        if (e instanceof legacybridge.v1122.net.minecraft.entity.item.EntityTNTPrimed t && m instanceof net.minecraft.world.entity.item.PrimedTnt n) n.setFuse(t.func_184536_l());
        return level.addFreshEntity(m);
    }

    // The game's own entity event packet. Its client handles 21, 35 and 63 before the entity sees them: 35 (totem) as 1.12.2 did, but 21 and 63
    // cast it to a guardian or a sniffer, which would disconnect the player, so those stay here (21 crashed a 1.12.2 client the same way).
    // shortcut: bridged entities only; a legacy player's states (30 shield, 35 totem) aren't sent, add when a mod's reaches this
    @Override public void particles(String type, boolean far, double x, double y, double z, int count, double dx, double dy, double dz, double speed, int[] args) {
        var options = level instanceof ServerLevel ? LegacyParticles.options(type, dx, dy, dz, args) : null;
        if (options != null) ((ServerLevel) level).sendParticles(options, far, false, x, y, z, count, dx, dy, dz, speed);
    }

    @Override public void entityState(legacybridge.v1122.net.minecraft.entity.Entity e, byte state) {
        if (state != 21 && state != 63 && e.legacyBridgeModern instanceof LegacyBridgeEntity m) m.level().broadcastEntityEvent(m, state);
    }

    /** The modern entity a legacy one stands for: a bridged entity's, or a legacy player's modern player; null if none. */
    private net.minecraft.world.entity.Entity modern(legacybridge.v1122.net.minecraft.entity.Entity e) {
        if (e.legacyBridgeModern instanceof net.minecraft.world.entity.Entity m) return m;
        if (e instanceof legacybridge.facade.world.BridgedPlayer bp) return LegacyMenus.modern(bp.legacyBridgeId());
        return null;
    }

    @Override public Boolean startRiding(legacybridge.v1122.net.minecraft.entity.Entity rider, legacybridge.v1122.net.minecraft.entity.Entity vehicle, boolean force) {
        var r = modern(rider);
        var v = modern(vehicle);
        if (r == null || v == null) return null;
        if (v instanceof net.minecraft.server.level.ServerPlayer p && !(r instanceof net.minecraft.world.entity.player.Player)) return rideAPlayer(r, p);
        return r.startRiding(v, force, true);
    }

    /**
     * The game lets nothing ride a player (a player's type isn't saved); 1.12.2 did, and the Aether's aerbunny is carried so. The client
     * accepts it when told. The rider isn't saved with the player: logging out puts it down, as the game does with all passengers.
     */
    private static boolean rideAPlayer(net.minecraft.world.entity.Entity rider, net.minecraft.server.level.ServerPlayer player) {
        if (rider.getVehicle() == player || !player.getPassengers().isEmpty()) return false;
        rider.stopRiding();
        try {
            var vehicle = net.minecraft.world.entity.Entity.class.getDeclaredField("vehicle");
            var add = net.minecraft.world.entity.Entity.class.getDeclaredMethod("addPassenger", net.minecraft.world.entity.Entity.class);
            vehicle.setAccessible(true);
            add.setAccessible(true);
            vehicle.set(rider, player);
            add.invoke(player, rider);
        } catch (ReflectiveOperationException e) { throw new IllegalStateException("can't put " + rider + " on a player", e); }
        player.connection.send(new net.minecraft.network.protocol.game.ClientboundSetPassengersPacket(player));
        return true;
    }

    @Override public double nearestPlayerSq(double x, double y, double z) { // the real players, not the legacy list: a mob must not vanish beside one
        double best = -1;
        for (var p : level.players()) if (!p.isSpectator()) { double d = p.distanceToSqr(x, y, z); if (best < 0 || d < best) best = d; }
        return best;
    }

    @Override public boolean dismount(legacybridge.v1122.net.minecraft.entity.Entity rider) {
        var r = modern(rider);
        if (r == null || !r.isPassenger()) return false;
        var vehicle = r.getVehicle();
        r.stopRiding();
        if (vehicle instanceof net.minecraft.server.level.ServerPlayer p) p.connection.send(new net.minecraft.network.protocol.game.ClientboundSetPassengersPacket(p));
        return true;
    }

    @Override public java.util.List<legacybridge.v1122.net.minecraft.entity.Entity> entities(double minX, double minY, double minZ, double maxX, double maxY, double maxZ) {
        java.util.List<legacybridge.v1122.net.minecraft.entity.Entity> out = new java.util.ArrayList<>();
        for (var m : level.getEntities((net.minecraft.world.entity.Entity) null, new net.minecraft.world.phys.AABB(minX, minY, minZ, maxX, maxY, maxZ))) {
            var e = legacy(m);
            if (e != null) out.add(e);
        }
        return out;
    }

    /** What legacy code sees of an entity here: a bridged one's own, a player's (server), a dropped item's view (BuildCraft collects drops), a vanilla mob's or projectile's stand-in; null if nothing. */
    private legacybridge.v1122.net.minecraft.entity.Entity legacy(net.minecraft.world.entity.Entity m) {
        if (m instanceof LegacyBridgeEntity b && b.legacy() != null && !b.legacy().field_70128_L) return b.legacy();
        if (m instanceof net.minecraft.world.entity.player.Player p && !level.isClientSide()) return LegacyMenus.player(p);
        if (m instanceof net.minecraft.world.entity.item.ItemEntity i && !level.isClientSide() && !i.isRemoved()) return LegacyItemEntityView.of(LegacyWorlds.get(level), i);
        return level.isClientSide() ? LegacyMobView.clientView(m) : m instanceof net.minecraft.world.entity.projectile.Projectile ? LegacyMobView.shot(m) : LegacyMobView.of(m);
    }

    @Override public java.util.List<legacybridge.v1122.net.minecraft.entity.Entity> allEntities() {
        var out = new java.util.ArrayList<legacybridge.v1122.net.minecraft.entity.Entity>();
        var all = level instanceof net.minecraft.server.level.ServerLevel s ? s.getAllEntities() : ((net.minecraft.client.multiplayer.ClientLevel) level).entitiesForRendering();
        for (var m : all) { var e = legacy(m); if (e != null) out.add(e); }
        return out;
    }

    @Override public legacybridge.v1122.net.minecraft.entity.Entity entityByUuid(java.util.UUID id) {
        var m = level.getEntity(id);
        return m == null ? null : legacy(m);
    }

    @Override public java.util.List<legacybridge.v1122.net.minecraft.entity.Entity> portalTravellers(double minX, double minY, double minZ, double maxX, double maxY, double maxZ, int nx, int ny, int nz, double plane) {
        java.util.List<legacybridge.v1122.net.minecraft.entity.Entity> out = new java.util.ArrayList<>();
        if (level.isClientSide()) return out;
        var box = new net.minecraft.world.phys.AABB(minX, minY, minZ, maxX, maxY, maxZ);
        LegacyPortalTravellerView.seen(level, box);
        // canUsePortal: alive, not riding, and not a boss that vanilla keeps out of portals
        for (var m : level.getEntities((net.minecraft.world.entity.Entity) null, box, m -> (m instanceof net.minecraft.world.entity.LivingEntity || m instanceof net.minecraft.world.entity.item.ItemEntity)
                && !(m instanceof net.minecraft.world.entity.player.Player) && !m.isVehicle() && m.canUsePortal(false)))
            out.add(LegacyPortalTravellerView.of(LegacyWorlds.get(level), m, nx, ny, nz, plane));
        return out;
    }

    /** shortcut: active potion effects aren't copied; upgrade if a mod needs them. */
    @Override public java.util.List<legacybridge.v1122.net.minecraft.entity.Entity> scanTargets(double minX, double minY, double minZ, double maxX, double maxY, double maxZ) {
        java.util.List<legacybridge.v1122.net.minecraft.entity.Entity> out = new java.util.ArrayList<>();
        if (level.isClientSide()) return out;
        for (var m : level.getEntities((net.minecraft.world.entity.Entity) null, new net.minecraft.world.phys.AABB(minX, minY, minZ, maxX, maxY, maxZ))) {
            // creatures, projectiles and dropped items are in every query already
            if (m instanceof LegacyBridgeEntity || m instanceof net.minecraft.world.entity.projectile.Projectile || m instanceof net.minecraft.world.entity.LivingEntity || m instanceof net.minecraft.world.entity.item.ItemEntity) continue;
            var e = LegacyMobView.standIn(m);
            if (e != null) out.add(e);
        }
        return out;
    }

    @Override public legacybridge.v1122.net.minecraft.entity.Entity portalPlayer(double minX, double minY, double minZ, double maxX, double maxY, double maxZ, int nx, int ny, int nz, double plane) {
        return level.isClientSide() ? LegacyPortalTravellerView.Client.player(level, new net.minecraft.world.phys.AABB(minX, minY, minZ, maxX, maxY, maxZ), nx, ny, nz, plane) : null;
    }

    @Override public legacybridge.v1122.net.minecraft.entity.Entity entityById(int id) {
        // a player by id is its legacy player, on a client too (the Aether's accessory packet looks itself up that way)
        if (level.getEntity(id) instanceof net.minecraft.world.entity.player.Player p && LegacyBridgeEntity.legacyOf(p) instanceof legacybridge.v1122.net.minecraft.entity.Entity own) return own;
        var m = level.getEntity(id);
        return m == null ? null : legacy(m);
    }

    @Override public java.util.List<double[]> collisionBoxes(double minX, double minY, double minZ, double maxX, double maxY, double maxZ) {
        java.util.List<double[]> out = new java.util.ArrayList<>();
        for (var shape : level.getBlockCollisions(null, new net.minecraft.world.phys.AABB(minX, minY, minZ, maxX, maxY, maxZ)))
            for (var b : shape.toAabbs()) out.add(new double[] {b.minX, b.minY, b.minZ, b.maxX, b.maxY, b.maxZ});
        return out;
    }

    @Override public double[] rayTrace(double ax, double ay, double az, double bx, double by, double bz, boolean liquids, boolean ignoreNoBox) {
        var hit = level.clip(new net.minecraft.world.level.ClipContext(new net.minecraft.world.phys.Vec3(ax, ay, az), new net.minecraft.world.phys.Vec3(bx, by, bz),
                ignoreNoBox ? net.minecraft.world.level.ClipContext.Block.COLLIDER : net.minecraft.world.level.ClipContext.Block.OUTLINE,
                liquids ? net.minecraft.world.level.ClipContext.Fluid.ANY : net.minecraft.world.level.ClipContext.Fluid.NONE, net.minecraft.world.phys.shapes.CollisionContext.empty()));
        if (hit.getType() != net.minecraft.world.phys.HitResult.Type.BLOCK) return null;
        var p = hit.getBlockPos();
        return new double[] {hit.getLocation().x, hit.getLocation().y, hit.getLocation().z, p.getX(), p.getY(), p.getZ(), hit.getDirection().get3DDataValue()};
    }

    @Override public void destroyBlock(int x, int y, int z, boolean drop) { level.destroyBlock(new BlockPos(x, y, z), drop); }

    @Override public void explode(legacybridge.v1122.net.minecraft.entity.Entity exploder, double x, double y, double z, float size, boolean fire, boolean terrain) {
        var source = exploder != null && exploder.legacyBridgeModern instanceof net.minecraft.world.entity.Entity m ? m : null;
        level.explode(source, x, y, z, size, fire, terrain ? Level.ExplosionInteraction.TNT : Level.ExplosionInteraction.NONE);
    }

    @Override public void blockEvent(int x, int y, int z, int id, int param) {
        BlockPos pos = new BlockPos(x, y, z);
        level.blockEvent(pos, level.getBlockState(pos).getBlock(), id, param);
    }

    @Override public void lightChanged(int x, int y, int z) { LegacyBridgeBlock.refreshLight(level, new BlockPos(x, y, z)); }

    @Override public void blockUpdated(int x, int y, int z) {
        BlockPos pos = new BlockPos(x, y, z);
        BlockState s = level.getBlockState(pos);
        level.sendBlockUpdated(pos, s, s, 3);
        LegacyBridgeBlock.refreshLight(level, pos);
    }

    @Override public void breakProgress(int breakerId, int x, int y, int z, int progress) { level.destroyBlockProgress(breakerId, new BlockPos(x, y, z), progress); }

    @Override public java.util.Set<java.util.UUID> chunkWatchers(int cx, int cz) {
        if (!(level instanceof ServerLevel sl)) return java.util.Set.of();
        java.util.Set<java.util.UUID> out = new java.util.HashSet<>();
        for (var p : sl.getChunkSource().chunkMap.getPlayers(new net.minecraft.world.level.ChunkPos(cx, cz), false)) out.add(p.getUUID());
        return out;
    }

    @Override public boolean isLoaded(int x, int y, int z) { return !unbuilt(x, z) && level.isLoaded(new BlockPos(x, y, z)); }

    @Override public void markDirty(int x, int y, int z) {
        var pos = new BlockPos(x, y, z); // 1.12.2 passed over chunks that aren't loaded: Thaumcraft's aura marks far ones every second, and loading each froze the server
        if (level.isLoaded(pos) && level.getBlockEntity(pos) instanceof LegacyBridgeBlockEntity be) be.setChanged();
    }

    @Override public long gameTime() { return level.getGameTime(); }
    // 1.12.2 had one world time, which setDayTime sets too; a mod dimension's own clock only shows its sky
    @Override public long dayTime() { return LegacyDimensions.idOf(level.dimension()) != null ? level.getOverworldClockTime() : level.getDefaultClockTime(); }
    @Override public boolean daytime() { return level.isBrightOutside(); }
    @Override public boolean raining() { return level.isRaining(); }
    @Override public boolean rainingAt(int x, int y, int z) { return level.isRainingAt(new BlockPos(x, y, z)); }
    @Override public boolean thundering() { return level.isThundering(); }
    @Override public float rainStrength(float partialTicks) { return level.getRainLevel(partialTicks); }
    @Override public float thunderStrength(float partialTicks) { return level.getThunderLevel(partialTicks); }
    @Override public int light(boolean sky, int x, int y, int z) {
        return level.getBrightness(sky ? net.minecraft.world.level.LightLayer.SKY : net.minecraft.world.level.LightLayer.BLOCK, new BlockPos(x, y, z));
    }
    static final java.util.concurrent.atomic.AtomicInteger BREAK_EFFECTS = new java.util.concurrent.atomic.AtomicInteger(); // smoke: BuildCraft's quarry breaks are heard
    @Override public void breakEffects(int x, int y, int z, legacybridge.v1122.net.minecraft.block.state.IBlockState was) {
        var pos = new BlockPos(x, y, z);
        var state = level.getBlockState(pos);
        if (state.isAir() && was != null) state = modernState(was);
        if (state.isAir()) return;
        level.levelEvent(2001, pos, net.minecraft.world.level.block.Block.getId(state));
        BREAK_EFFECTS.incrementAndGet();
    }
    private static final java.util.Set<String> UNKNOWN_SOUNDS = java.util.concurrent.ConcurrentHashMap.newKeySet();

    @Override public void playSound(Object except, double x, double y, double z, String sound, String category, float volume, float pitch) {
        Identifier id = Identifier.tryParse(sound);
        if (id == null) return;
        // shortcut: a vanilla sound keeps its 1.12.2 id; one renamed since then is silent and logged once (add a rename table when heard missing)
        if (id.getNamespace().equals("minecraft") && !BuiltInRegistries.SOUND_EVENT.containsKey(id) && UNKNOWN_SOUNDS.add(sound))
            LegacyBridgeMod.LOG.info("legacy sound {} has no modern sound of that name", sound);
        else if (UNKNOWN_SOUNDS.add(sound)) LegacyBridgeMod.LOG.info("legacy sound: a mod plays {} through the world (first time)", sound);
        net.minecraft.world.entity.Entity left = null;
        if (except instanceof legacybridge.facade.world.BridgedPlayer bp && level.getServer() != null) left = level.getServer().getPlayerList().getPlayer(bp.legacyBridgeId());
        else if (except != null && level.isClientSide()) left = LegacyNetwork.Client.player();
        else if (except != null) return; // a legacy player we can't place: 1.12.2 would leave them out; nobody else is known to be meant
        net.minecraft.sounds.SoundSource source;
        try { source = net.minecraft.sounds.SoundSource.valueOf(category); } catch (IllegalArgumentException e) { source = net.minecraft.sounds.SoundSource.MASTER; }
        level.playSound(left, x, y, z, net.minecraft.sounds.SoundEvent.createVariableRangeEvent(id), source, volume, pitch);
    }

    @Override public void scheduleTick(int x, int y, int z, int delay) {
        if (handOver(() -> scheduleTick(x, y, z, delay))) return;
        BlockPos pos = new BlockPos(x, y, z);
        if (!level.isClientSide()) level.scheduleTick(pos, level.getBlockState(pos).getBlock(), delay); // the block that is there, as 1.12.2 checked when the tick came due
    }
    @Override public void notifyNeighbors(int x, int y, int z) {
        if (handOver(() -> notifyNeighbors(x, y, z))) return;
        BlockPos pos = new BlockPos(x, y, z);
        level.updateNeighborsAt(pos, level.getBlockState(pos).getBlock(), null);
    }
    @Override public void notifyBlock(int x, int y, int z, int fromX, int fromY, int fromZ) {
        if (handOver(() -> notifyBlock(x, y, z, fromX, fromY, fromZ))) return;
        level.neighborChanged(new BlockPos(x, y, z), level.getBlockState(new BlockPos(fromX, fromY, fromZ)).getBlock(), null);
    }
    @Override public int signal(int x, int y, int z, int side) { return level.getSignal(new BlockPos(x, y, z), net.minecraft.core.Direction.from3DDataValue(side)); }
    @Override public boolean tickScheduled(int x, int y, int z) {
        var pos = new BlockPos(x, y, z);
        return level.getBlockTicks().hasScheduledTick(pos, level.getBlockState(pos).getBlock());
    }
    @Override public void setDayTime(long time) {
        // 1.12.2 had one world time: a mod dimension's own clock only shows its sky (LegacyDimensions.tick)
        if (level instanceof ServerLevel sl) (LegacyDimensions.idOf(sl.dimension()) == null ? sl : sl.getServer().overworld()).dimensionType().defaultClock().ifPresent(c -> sl.getServer().clockManager().setTotalTicks(c, time));
    }
    @Override public void setWeather(String what, int value) {
        if (!(level instanceof ServerLevel sl)) return;
        var w = sl.getWeatherData();
        switch (what) {
            case "raining" -> w.setRaining(value != 0);
            case "thundering" -> w.setThundering(value != 0);
            case "rainTime" -> w.setRainTime(value);
            case "thunderTime" -> w.setThunderTime(value);
            default -> throw new IllegalArgumentException(what);
        }
    }
    @Override public boolean insideBorder(int x, int z) { return level.getWorldBorder().isWithinBounds(new BlockPos(x, 0, z)); }
    @Override public boolean entityInTheWay(double minX, double minY, double minZ, double maxX, double maxY, double maxZ, legacybridge.v1122.net.minecraft.entity.Entity except) {
        var skip = except == null ? null : except instanceof legacybridge.facade.world.BridgedPlayer bp ? LegacyMenus.modern(bp.legacyBridgeId())
                : except.legacyBridgeModern instanceof net.minecraft.world.entity.Entity m ? m : null;
        return !level.getEntities(skip, new net.minecraft.world.phys.AABB(minX, minY, minZ, maxX, maxY, maxZ),
                e -> e.blocksBuilding && !e.isRemoved() && (skip == null || !skip.isPassengerOfSameVehicle(e))).isEmpty();
    }
    @Override public void spawnExperience(double x, double y, double z, int amount) {
        if (level instanceof ServerLevel sl && amount > 0) net.minecraft.world.entity.ExperienceOrb.award(sl, new net.minecraft.world.phys.Vec3(x, y, z), amount);
    }
    @Override public void spawnLightning(double x, double y, double z, boolean effectOnly) {
        var bolt = new net.minecraft.world.entity.LightningBolt(net.minecraft.world.entity.EntityTypes.LIGHTNING_BOLT, level);
        bolt.setPos(x, y, z);
        bolt.setVisualOnly(effectOnly);
        level.addFreshEntity(bolt);
    }
    @Override public boolean bonemeal(int x, int y, int z) {
        var pos = new BlockPos(x, y, z);
        boolean grew = net.minecraft.world.item.BoneMealItem.applyBonemeal(new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.BONE_MEAL), level, pos, null);
        if (grew && !level.isClientSide()) level.levelEvent(1505, pos, 15); // the green sparkles
        return grew;
    }
    @Override public int redstonePower(int x, int y, int z) { return level.getBestNeighborSignal(new BlockPos(x, y, z)); }

    @Override public int[] worldSpawn() { var p = level.getRespawnData().pos(); return new int[] {p.getX(), p.getY(), p.getZ()}; }
    @Override public int dimension() { return LegacyDimensions.numberOf(level.dimension()); }
}
