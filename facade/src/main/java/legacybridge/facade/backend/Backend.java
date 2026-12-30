package legacybridge.facade.backend;

/**
 * The ONLY channel through which Tier 2 (legacy facade) reaches the running game.
 * Tier 3 (a version backend, e.g. NeoForge 26.3) implements it; porting to a new Minecraft
 * version means writing a new implementation, never touching the facade or the mods.
 * Keep it small and in legacy-neutral terms; it grows as facades need more from the game.
 */
public interface Backend {
    /** True on a physical client (game window), false on a dedicated server. */
    boolean isPhysicalClient();

    /** A legacy channel packet to one player's client (by id), or to every player (null) (D20). */
    default void sendToClients(String channel, byte[] data, java.util.UUID player) {}
    /** A mod's map: the land around its holder, as map colour bytes; true when one changed. */
    default boolean paintMap(java.util.UUID player, String name, int centerX, int centerZ, int scale, byte[] colors) { return false; }
    /** A map colour byte as ARGB; 0: nothing there. */
    default int mapColor(byte packed) { return 0; }
    /** A legacy channel packet to every player in a 1.12.2 dimension, or only those within range of a point (range < 0: the whole dimension). */
    default void sendToClientsNear(String channel, byte[] data, int dimension, double x, double y, double z, double range) {}
    /** A legacy channel packet from this client to the server (D20). */
    default void sendToServer(String channel, byte[] data) {}
    /** Whether a modern mod with that id is loaded (Loader.isModLoaded asks for the ones whose 1.12.2 API the bridge provides, e.g. JEI). */
    default boolean modernModLoaded(String id) { return false; }
    /** Close the window open on this client (1.12.2's EntityPlayerSP.closeScreen, displayGuiScreen(null)); the server is told for a container. */
    default void closeClientScreen() {}

    /** Show a legacy screen that has no item slots (a legacybridge.v1122...GuiScreen) on this client. */
    default void showClientScreen(Object legacyScreen) {}
    /** A player's name and id by name, null if unknown; lookUp: ask Mojang for a name this server has not seen. */
    default com.mojang.authlib.GameProfile profile(String name, boolean lookUp) { return null; }
    /** A player this server has seen, or null. */
    default com.mojang.authlib.GameProfile profile(java.util.UUID id) { return null; }
    /** Run on the client's (true) or the server's main thread: now when already there, else queued. */
    default void runOn(boolean client, Runnable task) { task.run(); }
    /** Binary NBT (the standard format, as 1.12.2 wrote it) for a legacy NBTTagCompound. */
    default void writeNbt(Object compound, java.io.DataOutput out) throws java.io.IOException { throw new UnsupportedOperationException("no backend NBT"); }
    default Object readNbt(java.io.DataInput in, long max) throws java.io.IOException { throw new UnsupportedOperationException("no backend NBT"); }

    /** True if the calling thread is the logical server's main thread. */
    boolean isServerThread();

    /** MinecraftServer.getEntityFromUuid: the legacy entity standing for the modern one with this id in any level (null: none). */
    default legacybridge.v1122.net.minecraft.entity.Entity entityByUuid(java.util.UUID id) { return null; }

    /** The game's config directory (1.12.2 mods put their .cfg files here). */
    java.nio.file.Path configDir();

    /** The running server's world folder, known before its worlds are loaded; null without a server. */
    default java.nio.file.Path saveRoot() { return null; }

    /**
     * One loaded modern world, in legacy terms (D16). Tier 3 implements it per level; the facade's
     * BridgedWorld is the legacy World built on it. Coordinates are block coordinates.
     */
    interface WorldAccess {
        /** A client's copy of the world (D20): legacy code sees isRemote. */
        default boolean isRemote() { return false; }
        /** The light a block works out for itself (by its tile entity) may have changed. */
        default void lightChanged(int x, int y, int z) {}
        /** 1.12.2 notifyBlockUpdate: the server sends the block and its tile entity data to clients; a client redraws it. */
        default void blockUpdated(int x, int y, int z) {}
        /** addBlockEvent: both sides run the tile entity's receiveClientEvent (a chest lid). */
        default void blockEvent(int x, int y, int z, int id, int param) {}
        /** A door a hand can open (either half): 1 open, 0 closed; -1 none. */
        default int door(int x, int y, int z) { return -1; }
        /** BlockDoor.toggleDoor. */
        default void setDoor(int x, int y, int z, boolean open) {}
        /** Whether that block's chunk is loaded here (1.12.2 isBlockLoaded). */
        default boolean isLoaded(int x, int y, int z) { return true; }
        /** sendBlockBreakProgress: the cracks on a block being broken (progress 0-9, anything else clears them). */
        default void breakProgress(int breakerId, int x, int y, int z, int progress) {}
        /** Ids of the players whose client has this chunk (1.12.2 PlayerChunkMap). */
        default java.util.Set<java.util.UUID> chunkWatchers(int cx, int cz) { return java.util.Set.of(); }
        /** The legacy block there, or null for a modern block with no legacy counterpart (treated as stone). */
        legacybridge.v1122.net.minecraft.block.Block block(int x, int y, int z);
        /** The variant (legacy metadata) of a bridged block there; 0 otherwise. */
        int meta(int x, int y, int z);
        boolean isAir(int x, int y, int z);
        /** The legacy state there, made from its metadata as 1.12.2 stored it; a modern-only block reads as stone. */
        default legacybridge.v1122.net.minecraft.block.state.IBlockState blockState(int x, int y, int z) {
            if (isAir(x, y, z)) return legacybridge.v1122.net.minecraft.init.Blocks.field_150350_a.func_176223_P();
            return stateFrom(block(x, y, z), meta(x, y, z));
        }
        static legacybridge.v1122.net.minecraft.block.state.IBlockState stateFrom(legacybridge.v1122.net.minecraft.block.Block b, int meta) {
            if (b == null) return legacybridge.v1122.net.minecraft.init.Blocks.field_150348_b.func_176223_P();
            try { return b.func_176203_a(meta & 15); } catch (RuntimeException e) { return b.func_176223_P(); }
        }
        /** Place a legacy block (bridged or vanilla); flags as 1.12.2 (1 notify, 2 send to clients). */
        boolean setBlock(int x, int y, int z, legacybridge.v1122.net.minecraft.block.Block block, int meta, int flags);
        legacybridge.v1122.net.minecraft.tileentity.TileEntity tileEntity(int x, int y, int z);
        /** Store a legacy tile entity in the bridge block entity there (null removes it). */
        void setTileEntity(int x, int y, int z, legacybridge.v1122.net.minecraft.tileentity.TileEntity te);
        /** The tile entity there changed: save it with the chunk (1.12.2 markDirty). */
        void markDirty(int x, int y, int z);
        long gameTime();
        /** The world's time of day in ticks, ever increasing (1.12.2 getWorldTime). */
        default long dayTime() { return gameTime(); }
        /** 1.12.2 isDaytime: bright enough outside that the sky gives full light. */
        default boolean daytime() { return true; }
        default boolean raining() { return false; }
        /** Rain (not snow) falls on this spot. */
        default boolean rainingAt(int x, int y, int z) { return false; }
        default boolean thundering() { return false; }
        /** 0..1, eased over a few ticks. */
        default float rainStrength(float partialTicks) { return 0; }
        default float thunderStrength(float partialTicks) { return 0; }
        /** Sky light (true) or block light (false) there, 0..15. */
        default int light(boolean sky, int x, int y, int z) { return sky ? 15 : 0; }
        /** 1.12.2 scheduleUpdate: the block there gets its updateTick after that many ticks (server). */
        default void scheduleTick(int x, int y, int z, int delay) {}
        /** 1.12.2 notifyNeighborsOfStateChange: the six neighbours of that block hear that it changed. */
        default void notifyNeighbors(int x, int y, int z) {}
        /** 1.12.2 neighborChanged: that one block hears that the block at "from" changed. */
        default void notifyBlock(int x, int y, int z, int fromX, int fromY, int fromZ) {}
        /**
         * 1.12.2 playSound: a sound by id ("block.lever.click", "mymod:whirr") at a place. On a server everyone near hears it
         * but "except" (a legacy player; null: nobody is left out); on a client it plays only if "except" is this client's player.
         */
        default void playSound(Object except, double x, double y, double z, String sound, String category, float volume, float pitch) {}
        /** Server: a 1.12.2 particle (EnumParticleTypes name) for every client near, count of them spread by dx, dy, dz. */
        default void particles(String type, boolean far, double x, double y, double z, int count, double dx, double dy, double dz, double speed, int[] args) {}
        /** 1.12.2 playEvent 2001: the break sound and particles of the block at that place, or of was (may be null) if it is gone already; for everyone near. */
        default void breakEffects(int x, int y, int z, legacybridge.v1122.net.minecraft.block.state.IBlockState was) {}
        /** The strongest redstone signal reaching that block from its neighbours, 0..15. */
        default int redstonePower(int x, int y, int z) { return 0; }
        /** The signal the block there gives towards a side (1.12.2 getRedstonePower; side: EnumFacing index). */
        default int signal(int x, int y, int z, int side) { return 0; }
        default boolean tickScheduled(int x, int y, int z) { return false; }
        default void setDayTime(long time) {}
        /** "raining"/"thundering" (0 or 1), "rainTime"/"thunderTime" (ticks until it changes). */
        default void setWeather(String what, int value) {}
        default boolean insideBorder(int x, int z) { return true; }
        /** An entity that blocks building is in the box; "except" and what it rides don't count. */
        default boolean entityInTheWay(double minX, double minY, double minZ, double maxX, double maxY, double maxZ, legacybridge.v1122.net.minecraft.entity.Entity except) { return false; }
        default void spawnExperience(double x, double y, double z, int amount) {}
        default void spawnLightning(double x, double y, double z, boolean effectOnly) {}
        /** Bone meal on a modern plant; true if it did something (the caller uses the item up). */
        default boolean bonemeal(int x, int y, int z) { return false; }
        /** A game rule's value by its 1.12.2 name ("mobGriefing", "doTileDrops"), written as 1.12.2 did ("true", "3"); null if there's no such rule. */
        default String gameRule(String name) { return null; }
        /** Where the world spawns new players (x, y, z). */
        default int[] worldSpawn() { return new int[3]; }
        /** 1.12.2 dimension id: 0 overworld, -1 nether, 1 end. */
        int dimension();
        /** The modern biome's id there ("minecraft:forest"). */
        String biome(int x, int y, int z);
        /** BiomeDictionary type names (FOREST, SWAMP, ...) the modern biome has, from its c:is_* and minecraft:is_* tags. */
        java.util.Set<String> biomeTypes(String biomeId);
        /** The folder for this world's 1.12.2 saved data (MapStorage); null: kept in memory only (client worlds). */
        default java.nio.file.Path legacyDataDir() { return null; }
        /** The modern biome's base temperature and downfall (1.12.2's temperature and rainfall). */
        default float[] climate(String biomeId) { return new float[] {0.8F, 0.4F}; }
        int seaLevel();
        /** Difficulty 0 peaceful .. 3 hard. */
        default int difficulty() { return 2; }
        /** How hard this spot is, 0..1 (1.12.2 getClampedAdditionalDifficulty). */
        default float localDifficulty(int x, int y, int z) { return 0; }
        /** 1.12.2 getHeight: legacy code sees blocks from y 0 up to below this (256 in 1.12.2; the modern top is higher). */
        default int worldHeight() { return 256; }
        /** The lowest block y (0 in 1.12.2, -64 in today's overworld). */
        default int worldBottom() { return 0; }
        /** The y just above the highest block that blocks movement in that column (1.12.2 getHeight). */
        default int height(int x, int z) { return seaLevel(); }
        /** 1.12.2 canSnowAt (checkLight) and canBlockFreezeNoWater, as the biome there decides. */
        default boolean snows(int x, int y, int z) { return false; }
        default boolean freezes(int x, int y, int z) { return false; }
        /** 1.12.2 WorldGenDungeons: the game's monster room, if the place suits one. */
        default boolean dungeon(int x, int y, int z, java.util.Random random) { return false; }
        /** Whether that player may use operator commands (1.12.2 PlayerList.canSendCommands). */
        default boolean isOperator(java.util.UUID player) { return false; }
        /** The world seed (1.12.2 world generators are seeded from it per chunk). */
        long seed();
        /** Light level there, 0-15 (block or sky, whichever is brighter now). */
        int light(int x, int y, int z);
        boolean canSeeSky(int x, int y, int z);
        /** Drop a stack as an item entity there, moving at (mx, my, mz) blocks per tick, pickable after the delay in ticks. */
        void spawnItem(double x, double y, double z, legacybridge.v1122.net.minecraft.item.ItemStack stack, double mx, double my, double mz, int pickupDelay, boolean invulnerable);
        /** The item of the block there, as a legacy stack (vanilla leaves keep their wood kind); null if it has none. */
        default legacybridge.v1122.net.minecraft.item.ItemStack blockItem(int x, int y, int z) { return null; }
        /** A player harvested the vanilla block there (just removed): drop what the modern game drops for it with that tool. False: not handled. */
        /** Asks every mod whether the player may break that block: -1 if not, else the experience in it (none for silk touch). */
        default int breakEvent(legacybridge.v1122.net.minecraft.entity.player.EntityPlayer player, int x, int y, int z) { return 0; }
        default boolean harvestVanilla(legacybridge.v1122.net.minecraft.entity.player.EntityPlayer player, int x, int y, int z, legacybridge.v1122.net.minecraft.item.ItemStack tool) { return false; }
        /** Keep a chunk loaded without players (Forge's chunk tickets), or stop. */
        default void forceChunk(int chunkX, int chunkZ, boolean forced) {}
        /** The loaded chunks: x in the low half, z in the high. */
        default long[] loadedChunks() { return new long[0]; }

        // ---- entities (D20 note "mod entities")
        /** A legacy entity joins this world as a modern entity of its registered type (EntityRegistry.registerModEntity); false if its class isn't registered. */
        default boolean spawnEntity(legacybridge.v1122.net.minecraft.entity.Entity e) { return false; }
        /** 1.12.2 setEntityState: a bridged entity's one-byte signal to the clients tracking it. */
        default void entityState(legacybridge.v1122.net.minecraft.entity.Entity e, byte state) {}
        /** rider (a legacy player or bridged entity) rides vehicle the modern way; null when either has no modern counterpart (D20 "boats and riding"). */
        default Boolean startRiding(legacybridge.v1122.net.minecraft.entity.Entity rider, legacybridge.v1122.net.minecraft.entity.Entity vehicle, boolean force) { return null; }
        /** rider gets off its modern vehicle; false when it has no modern counterpart. */
        default boolean dismount(legacybridge.v1122.net.minecraft.entity.Entity rider) { return false; }
        default double nearestPlayerSq(double x, double y, double z) { return -1; }
        /** The legacy entities whose box touches this one: bridged mod entities and players (as legacy players). */
        default java.util.List<legacybridge.v1122.net.minecraft.entity.Entity> entities(double minX, double minY, double minZ, double maxX, double maxY, double maxZ) { return java.util.List.of(); }
        /** Movable stand-ins (PortalTraveller) for the modern mobs and dropped items in the box, seen from a portal face (normal, position along it). */
        default java.util.List<legacybridge.v1122.net.minecraft.entity.Entity> portalTravellers(double minX, double minY, double minZ, double maxX, double maxY, double maxZ, int nx, int ny, int nz, double plane) { return java.util.List.of(); }
        /** Read-only 1.12.2 stand-ins (right class, place, size and eye height) for the vanilla mobs in the box; none on a client. */
        default java.util.List<legacybridge.v1122.net.minecraft.entity.Entity> scanTargets(double minX, double minY, double minZ, double maxX, double maxY, double maxZ) { return java.util.List.of(); }
        /** Client: the legacy local player, set up for a portal with this face, when the local player is in the box; else null. */
        default legacybridge.v1122.net.minecraft.entity.Entity portalPlayer(double minX, double minY, double minZ, double maxX, double maxY, double maxZ, int nx, int ny, int nz, double plane) { return null; }
        /** Every entity in this world, as {@link #entities} shows them. */
        default java.util.List<legacybridge.v1122.net.minecraft.entity.Entity> allEntities() { return java.util.List.of(); }
        /** The entity with this UUID, or null. */
        default legacybridge.v1122.net.minecraft.entity.Entity entityByUuid(java.util.UUID id) { return null; }
        /** The entity or player with this id, or null: Thaumcraft's seals remember the items they target by id; portal packets name the player. */
        default legacybridge.v1122.net.minecraft.entity.Entity entityById(int id) { return null; }
        /** The block collision boxes inside this box, each {minX, minY, minZ, maxX, maxY, maxZ}. */
        default java.util.List<double[]> collisionBoxes(double minX, double minY, double minZ, double maxX, double maxY, double maxZ) { return java.util.List.of(); }
        /**
         * The first block the segment a->b hits: {hitX, hitY, hitZ, blockX, blockY, blockZ, face (1.12.2 index)}, or null.
         * liquids: liquids stop it; ignoreNoBox: blocks without a collision box are passed through.
         */
        default double[] rayTrace(double ax, double ay, double az, double bx, double by, double bz, boolean liquids, boolean ignoreNoBox) { return null; }
        /** Break the block there the modern game's way (its drops if drop). */
        default void destroyBlock(int x, int y, int z, boolean drop) {}
        /** The modern game's explosion (vanilla 1.12.2 World.newExplosion). */
        default void explode(legacybridge.v1122.net.minecraft.entity.Entity exploder, double x, double y, double z, float size, boolean fire, boolean terrain) {}
    }

    /**
     * Drawing for a legacy (1.12.2) window being drawn now (D17), in GUI coordinates. Colours are ARGB;
     * texture ids are "namespace:path" as legacy code binds them.
     */
    interface GuiDraw {
        void blit(String texture, double x0, double y0, double x1, double y1, double u0, double v0, double u1, double v1, int argb);
        void fill(double x0, double y0, double x1, double y1, int argb);
        /** GL scissor (window pixels from the bottom-left, as glScissor): later drawing is clipped to it until noScissor. */
        default void scissor(int x, int y, int width, int height) {}
        default void noScissor() {}
        /** A window's frame is being drawn (not the HUD's measuring, not the world). */
        default boolean drawingScreen() { return false; }
        default int windowWidth() { return 0; }
        default int windowHeight() { return 0; }
        /** What a window drew through its own viewport (window pixels from the bottom-left): quads in normalised device coordinates. */
        default void view(int x, int y, int width, int height, java.util.List<legacybridge.facade.client.LegacyWorldRender.Quad> quads) {}
        /** Later drawing lies over all earlier drawing, items too. */
        default void newLayer() {}
        /** The game's own button background: state 0 disabled, 1 normal, 2 under the mouse (1.12.2 GuiButton). */
        default void button(int x, int y, int w, int h, int state) { fill(x, y, x + w, y + h, state == 2 ? 0xFF8080A0 : state == 1 ? 0xFF6F6F6F : 0xFF303030); }
        /** Returns the x just after the text, as 1.12.2's FontRenderer. */
        int text(String s, float x, float y, int argb, boolean shadow);
        int textWidth(String s);
        void item(legacybridge.v1122.net.minecraft.item.ItemStack stack, int x, int y);
        void itemDecorations(legacybridge.v1122.net.minecraft.item.ItemStack stack, int x, int y, String countText);
        void tooltip(java.util.List<String> lines, int x, int y);
        void push();
        void pop();
        void translate(double x, double y);
        void scale(double x, double y);
        int guiWidth();
        int guiHeight();
        int guiScale();
        boolean shiftDown();
        boolean ctrlDown();
    }

    /** The legacy window being drawn now, or null when none is (legacy draw calls then do nothing). */
    default GuiDraw guiDraw() { return null; }

    /** The modern game's own English string for a translation key, or null if it has none. */
    default String translate(String key) { return null; }
    /** What the game itself calls a vanilla item now; null for a mod's. */
    default String vanillaName(legacybridge.v1122.net.minecraft.item.ItemStack stack) { return null; }

    /** Client: the look ("model|x|y") a 1.12.2 block state draws with, or null if it names no model we have (D20). */
    default String blockLook(Object legacyState) { return null; }
    /** Client: the 1.12.2 model behind a look the mod builds in code, or null for a look from files. */
    default Object customBlockModel(String look) { return null; }

    /** The server's legacy world (a 1.12.2 WorldServer) for a 1.12.2 dimension id, or null when it isn't loaded. */
    default Object serverWorld(int dimension) { return null; }

    /** Forge changeDimension (D22): moves the entity's modern entity to the dimension's level, the teleporter placing the legacy one there; the legacy entity now standing for it, or null if it couldn't move. */
    default legacybridge.v1122.net.minecraft.entity.Entity changeDimension(legacybridge.v1122.net.minecraft.entity.Entity entity, int dimension, legacybridge.v1122.net.minecraftforge.common.util.ITeleporter teleporter) { return null; }
    /** The modern entity goes to the legacy one's position and rotation (setPlayerLocation); not while a dimension change places it. */
    default void moveEntity(legacybridge.v1122.net.minecraft.entity.Entity entity) {}
    /** Server: the real player is where its client already put it (setPositionAndRotation): no packet back, so it keeps its speed. */
    default void snapPlayer(legacybridge.v1122.net.minecraft.entity.Entity player) {}
    /** Client: a portal moved the legacy local player to its pair (that face): the real one goes there too. */
    default void portalPlayerExit(legacybridge.v1122.net.minecraft.entity.player.EntityPlayer player, int nx, int ny, int nz, double plane) {}

    /** Client: a 1.12.2 sprite's place in the modern block atlas as {minU, maxU, minV, maxV, width, height}, or null before the atlas exists. */
    default float[] spriteUv(String name) { return null; }
    /** Client: the name of the sprite that stands for a legacy block state (its model's particle texture), or null when unknown. */
    default String blockSprite(Object legacyState) { return null; }
    /** Client: what a legacy block state's model draws on that side (null: the quads no neighbour hides), as 1.12.2 quads; null when unknown. */
    default java.util.List<legacybridge.v1122.net.minecraft.client.renderer.block.model.BakedQuad> blockQuads(Object legacyState, legacybridge.v1122.net.minecraft.util.EnumFacing side) { return null; }
    /** The name of the sprite an item's crumbs show; null if it has none. */
    default String itemSprite(legacybridge.v1122.net.minecraft.item.ItemStack stack) { return null; }
    /** Client: a sprite's opaque pixels, row by row from the top, width x height booleans (item edge quads); null when unknown. */
    default boolean[] spriteOpaque(String name) { return null; }


    /** A chat line (1.12.2 formatting codes allowed) to that player, or into this client's own chat (null); actionBar: above the hotbar instead. */
    default void chat(java.util.UUID player, String text, boolean actionBar) {}

    /** One playing (or ready to play) sound of the game's sound engine (D20 sound). */
    interface SoundSource {
        void play();
        void stop();
        boolean playing();
        void set(float volume, float pitch, float x, float y, float z);
    }
    /**
     * Client: a sound from an Ogg Vorbis file at a world position, not yet playing; null when there is no sound engine.
     * distance: how far it carries (blocks), 0 for the game's default.
     */
    default SoundSource soundSource(java.net.URL file, boolean loop, float x, float y, float z, float distance) { return null; }

    // ---- what legacy code does to a creature the game itself runs (a player, a vanilla mob; Entity.legacyBridgeVanilla): done to the real one
    /** attackEntityFrom; false if nothing was hurt. */
    default boolean hurt(legacybridge.v1122.net.minecraft.entity.Entity victim, legacybridge.v1122.net.minecraft.util.DamageSource source, float amount) { return false; }
    /** Health, or null if there is no such creature (any more); and setting it. */
    default Float health(legacybridge.v1122.net.minecraft.entity.Entity e) { return null; }
    default void setHealth(legacybridge.v1122.net.minecraft.entity.Entity e, float health) {}
    /** The value of one of its attributes by the 1.12.2 name ("generic.attackDamage"), held weapon and effects included; null if unknown. */
    /** Client: the game's own inventory screen, closing whatever window was open. */
    default void openInventoryScreen() {}
    /** The local player's model in the open window, feet at (x, y), looking at the mouse. */
    default void drawPlayer(int x, int y, int scale, float mouseX, float mouseY) {}
    /** Attribute modifiers on a real player, by the 1.12.2 attribute name; hasModifier is null where this side can't say. */
    default Boolean hasModifier(legacybridge.v1122.net.minecraft.entity.Entity e, String attribute, java.util.UUID id) { return null; }
    default void setModifier(legacybridge.v1122.net.minecraft.entity.Entity e, String attribute, java.util.UUID id, double amount, int operation, boolean saved) {}
    default void removeModifier(legacybridge.v1122.net.minecraft.entity.Entity e, String attribute, java.util.UUID id) {}
    default Double attribute(legacybridge.v1122.net.minecraft.entity.Entity e, String name) { return null; }
    /** The mods' own attributes of a creature, to keep with the real one. */
    default void keepAttributes(legacybridge.v1122.net.minecraft.entity.Entity e, legacybridge.v1122.net.minecraft.nbt.NBTTagCompound tag) {}
    /** Of a real creature: its extra hearts, name (custom or its kind's) and that it never despawns. */
    default Float absorption(legacybridge.v1122.net.minecraft.entity.Entity e) { return null; }
    default void setAbsorption(legacybridge.v1122.net.minecraft.entity.Entity e, float amount) {}
    /** Everything the game saves of a creature it runs itself, to carry in 1.12.2 NBT (see Entity.writeToNBT); null for any other. */
    default byte[] creatureData(legacybridge.v1122.net.minecraft.entity.Entity e) { return null; }
    /** Today's id of a creature the game runs that 1.12.2 never had ("minecraft:fox"); null for any other. */
    default String creatureId(legacybridge.v1122.net.minecraft.entity.Entity e) { return null; }
    /** A bare stand-in for such an id, not in any world; null if there is no such creature. */
    default legacybridge.v1122.net.minecraft.entity.Entity newerCreature(String id, legacybridge.v1122.net.minecraft.world.World world) { return null; }
    default String entityName(legacybridge.v1122.net.minecraft.entity.Entity e) { return null; }
    default void setEntityName(legacybridge.v1122.net.minecraft.entity.Entity e, String name) {}
    default void persist(legacybridge.v1122.net.minecraft.entity.Entity e) {}
    /** Whether it burns, and setting it on fire for so many ticks (0: out). */
    /** setInvisible on a real living entity. */
    default void setInvisible(legacybridge.v1122.net.minecraft.entity.Entity e, boolean invisible) {}
    default boolean burning(legacybridge.v1122.net.minecraft.entity.Entity e) { return false; }
    default void burn(legacybridge.v1122.net.minecraft.entity.Entity e, int ticks) {}
    /** IShearable of a vanilla mob: whether it has something to shear, and shearing it (its drops are returned, not spawned). */
    default boolean shearable(legacybridge.v1122.net.minecraft.entity.Entity e, legacybridge.v1122.net.minecraft.item.ItemStack tool) { return false; }
    default java.util.List<legacybridge.v1122.net.minecraft.item.ItemStack> shear(legacybridge.v1122.net.minecraft.entity.Entity e, legacybridge.v1122.net.minecraft.item.ItemStack tool) { return java.util.List.of(); }
    /** The permission level (0 to 4) of this client's player. */
    /** Every potion effect off (milk). */
    /** Puts the player to bed; false if monsters are near. */
    default boolean lieDown(legacybridge.v1122.net.minecraft.entity.player.EntityPlayer player, int x, int y, int z) { return true; }
    /** Ticks slept, -1 when awake. */
    default int sleepTimer(legacybridge.v1122.net.minecraft.entity.player.EntityPlayer player) { return -1; }
    default void setSpawnPoint(legacybridge.v1122.net.minecraft.entity.player.EntityPlayer player, int dimension, int x, int y, int z, boolean forced) {}
    /** The player's spawn point {x, y, z} if it is in that dimension. */
    default int[] spawnPoint(legacybridge.v1122.net.minecraft.entity.player.EntityPlayer player, int dimension) { return null; }
    default void clearEffects(legacybridge.v1122.net.minecraft.entity.Entity entity) {}

    default int clientPermissionLevel() { return 0; }
    /** A legacy mod makes the player hit something (the Aether's long-reach weapons). */
    default void playerAttack(legacybridge.v1122.net.minecraft.entity.player.EntityPlayer player, legacybridge.v1122.net.minecraft.entity.Entity target) {}

    /** It gets a status effect: the game's effect of that registry name ("minecraft:speed", "ic2:radiation"). */
    default void addEffect(legacybridge.v1122.net.minecraft.entity.Entity e, String effect, int duration, int amplifier, boolean ambient, boolean particles) {}
    /** Its effect of that name removed (IC2's helmets cure poison). */
    default void removeEffect(legacybridge.v1122.net.minecraft.entity.Entity e, String effect) {}
    /** {duration, amplifier} of its effect of that name, or null if it has none. */
    default int[] effect(legacybridge.v1122.net.minecraft.entity.Entity e, String effect) { return null; }
    /** The player's air (300 = full), and setting it (IC2's quantum helmet keeps it full underwater). */
    default int air(java.util.UUID player) { return 300; }
    default void setAir(java.util.UUID player, int air) {}

    /** A server player starts using the item in a hand (1.12.2 setActiveHand: eating, drawing a bow). */
    default int useTicksLeft(legacybridge.v1122.net.minecraft.entity.EntityLivingBase player) { return 0; }
    default void startUsing(java.util.UUID player, boolean offHand) {}

    /** A server player's food level 0..20 (20 when unknown). */
    default int foodLevel(java.util.UUID player) { return 20; }
    /** A server player eats: food points and saturation modifier, as 1.12.2 FoodStats.addStats. */
    default void feed(java.util.UUID player, int food, float saturation) {}

    /** 1.12.2 addExhaustion: an action makes a server player hungrier. */
    default void exhaust(java.util.UUID player, float exhaustion) {}
    /** A 1.12.2 statistic of the real player, by its old name. shortcut: only the movement ones mods read (Thaumcraft's Boots of the Traveller research) */
    default int stat(java.util.UUID player, String name) { return 0; }
    default float saturation(java.util.UUID player) { return 5; }
    default void setFoodLevel(java.util.UUID player, int food) {}
    /** The stack goes into the real player's inventory, what doesn't fit on the ground; false (nothing given) if there is no such player. */
    default boolean giveItem(java.util.UUID player, legacybridge.v1122.net.minecraft.item.ItemStack stack) { return false; }
    /** How far the player's swing has recovered, 0 to 1 (getCooledAttackStrength); and starting it over. */
    default float attackStrength(java.util.UUID player, float partialTicks) { return 1; }
    default void resetAttackStrength(java.util.UUID player) {}
    /** Absorption (the yellow hearts), in half hearts. */
    default float absorption(java.util.UUID player) { return 0; }
    default void setAbsorption(java.util.UUID player, float amount) {}
    /** May players hurt each other. */
    default boolean pvp() { return true; }
    /** The server's view distance in chunks. */
    default int viewDistance() { return 10; }
    /** A boss's health bar (1.12.2 BossInfoServer), its colour and overlay by their 1.12.2 names. */
    interface BossBar {
        void progress(float part);
        void name(String name);
        void darkenSky(boolean dark);
        void player(java.util.UUID id, boolean shown);
    }
    default BossBar bossBar(String name, String color, String overlay) { return null; }
    /** Experience points and levels for the real player (negative levels are taken); the legacy player's fields follow. */
    default void giveExperience(legacybridge.facade.world.BridgedPlayer player, int points, int levels) {}

    // ---- client keys (D20 input): a legacy KeyBinding is a modern key mapping in the controls screen
    /** A new key mapping (1.12.2 ClientRegistry.registerKeyBinding), its default key as an LWJGL2 code; a handle, or null without a client. */
    default Object keyBinding(String description, int legacyKeyCode, String category) { return null; }
    /** The game's own key mapping by its 1.12.2 name ("key.jump"); a handle, or null. */
    default Object vanillaKey(String name) { return null; }
    /** Is that mapping's key held now. */
    default boolean keyDown(Object handle) { return false; }
    /** Was it pressed since the last call (1.12.2 isPressed: one press is reported once). */
    default boolean keyPressed(Object handle) { return false; }
    /** The LWJGL2 code of the key it's bound to now (0: none). */
    default int keyCode(Object handle, int unresolved) { return unresolved; }
    /** Is that LWJGL2 key held now (1.12.2 Keyboard.isKeyDown). */
    default boolean legacyKeyDown(int legacyKeyCode) { return false; }
    /** Client: the bindings on that key count as held, or as let go. */
    default void setKeyDown(int legacyKeyCode, boolean down) {}
    /** Client: a button of the open window, by the mod's number, for its container on the server. */
    default void clickWindowButton(int button) {}
    /** Client: the line above the hotbar, as a record starting to play. */
    default void nowPlaying(String text) {}
    /** Clicks a slot of the open window as the player: 1.12.2's slot number, button and ClickType name. */
    default void clickWindowSlot(int slot, int button, String type) {}
    /** Says that in chat as this client's player, or runs it when it starts with a slash. */
    default void sendChat(String text) {}
    /** This client's chat: emptied (with the player's own sent lines, when asked), and those sent lines. */
    default void clearChat(boolean sentToo) {}
    default java.util.List<String> sentChat() { return new java.util.ArrayList<>(); }
    default void addSentChat(String line) {}
    /** How many ticks the server has run. */
    default int serverTicks() { return 0; }
    default String[] operatorNames() { return new String[0]; }
    /** Server: the player clicks that block with what is in that hand (hit: 0..1 within the block). */
    default legacybridge.v1122.net.minecraft.util.EnumActionResult useItemOn(legacybridge.v1122.net.minecraft.entity.player.EntityPlayer player, legacybridge.v1122.net.minecraft.util.EnumHand hand, legacybridge.v1122.net.minecraft.util.math.BlockPos pos, legacybridge.v1122.net.minecraft.util.EnumFacing face, float x, float y, float z) { return legacybridge.v1122.net.minecraft.util.EnumActionResult.FAIL; }
    /** The game's name for the key an LWJGL2 key code maps to ("X"), or null. */
    default String legacyKeyName(int legacyKeyCode) { return null; }
    /** The game's current language code ("en_us"); the server's is "en_us". */
    default String languageCode() { return "en_us"; }
    /** Client: the signed-in user as {name, uuid} (1.12.2 Minecraft.getSession); null on a server. */
    default String[] sessionUser() { return null; }
    /** Is the single-player game paused (1.12.2 Minecraft.isGamePaused); false on a server. */
    default boolean gamePaused() { return false; }

    /** Client: the game's button click sound. */
    default void uiClick() {}
    /** Client: a sound by its id ("minecraft:ui.button.click") as a UI sound; volume and pitch as 1.12.2 gave them (master records 0.25, as today's UI sounds). */
    default void playSound(legacybridge.v1122.net.minecraft.client.audio.ISound sound) {}
    default void stopSound(legacybridge.v1122.net.minecraft.client.audio.ISound sound) {}
    default boolean soundPlaying(legacybridge.v1122.net.minecraft.client.audio.ISound sound) { return false; }

    /** Client: a JEI 4 recipe transfer for the server to apply in the player's open legacy container. */
    default void jeiRecipeTransfer(legacybridge.v1122.mezz.jei.network.packets.PacketRecipeTransfer packet) {}

    /** Server: vanilla's crafting result for a grid (row by row, width x height) as {result, remaining items...}, or null if none. */
    default legacybridge.v1122.net.minecraft.item.ItemStack[] vanillaCraft(legacybridge.v1122.net.minecraft.item.ItemStack[] grid, int width, int height) { return null; }

    /** Server: the modern game's shaped and shapeless crafting recipes as legacy ShapelessRecipes (1.12.2's recipe registry held vanilla's: ProjectE's EMC mapper reads them), or empty. */
    default java.util.List<legacybridge.v1122.net.minecraft.item.crafting.IRecipe> vanillaRecipes() { return java.util.List.of(); }

    /** Client: pixels a mod uploaded itself (raw GL), as a texture of that name; and its release. */
    /** Pixels (ARGB, level by level) painted over a part of the block atlas. */
    default void paintAtlas(int[][] levels, int width, int height, int x, int y) {}
    default void uploadTexture(String name, int width, int height, int[] argb) {}
    default void releaseTexture(String name) {}

    /** A 1.12.2 particle (EnumParticleTypes name) on the client world; servers ignore it. */
    default void particle(String type, double x, double y, double z, double dx, double dy, double dz, int[] args) {}
    /** Client: a mod's own particle object (ParticleManager.addEffect). */
    default void legacyParticle(legacybridge.v1122.net.minecraft.client.particle.Particle particle) {}

    /** A legacy command (ICommand) becomes a server command of the same name and aliases. */
    default void registerCommand(Object legacyCommand) {}

    /** A client resource (texture, guidef, lang) from the game's resource packs, or null. */
    default java.io.InputStream clientResource(String namespace, String path) { return null; }

    /** Server: ties a mob's lead to that entity, or (null) takes it off, dropping it if asked. The client's copy only asks. */
    default void leash(legacybridge.v1122.net.minecraft.entity.Entity mob, legacybridge.v1122.net.minecraft.entity.Entity holder, boolean drop) {}
    default boolean leashed(legacybridge.v1122.net.minecraft.entity.Entity mob) { return false; }
    /** Who holds the lead; null for a fence. */
    default legacybridge.v1122.net.minecraft.entity.Entity leashHolder(legacybridge.v1122.net.minecraft.entity.Entity mob) { return null; }

    /** A mod wants this dimension's world: it is loaded if it isn't yet. */
    default void loadDimension(int dimension) {}
    /** Server: a vanilla packet a mod sends one player itself; false if it has no counterpart here. */
    default boolean sendPacket(legacybridge.v1122.net.minecraft.entity.player.EntityPlayerMP to, legacybridge.v1122.net.minecraft.network.Packet packet) { return false; }
    /** Server: the player's client gets its inventory and open window afresh. */
    default void resendInventory(legacybridge.v1122.net.minecraft.entity.player.EntityPlayer player) {}
    /** Server: the animation of an entity picked up by another. */
    default void pickedUp(legacybridge.v1122.net.minecraft.entity.Entity by, legacybridge.v1122.net.minecraft.entity.Entity item, int count) {}

    /** Installed backend. Set once by Tier 3 before any legacy mod code runs. */
    final class Holder {
        private static volatile Backend instance;
        private Holder() {}

        public static void install(Backend backend) {
            if (instance != null && instance != backend) throw new IllegalStateException("Backend already installed: " + instance);
            instance = backend;
        }

        public static Backend get() {
            Backend b = instance;
            if (b == null) throw new IllegalStateException("Legacy Mods Compat backend not installed yet (legacy code ran too early?)");
            return b;
        }

        /** Tests only. */
        public static void reset() { instance = null; }
    }
}
