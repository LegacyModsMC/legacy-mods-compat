package legacybridge.backend;

import com.mojang.math.Quadrant;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.renderer.block.dispatch.Variant;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.client.event.ModelEvent;
import net.neoforged.neoforge.client.model.DelegateBlockStateModel;
import net.neoforged.neoforge.client.model.standalone.SimpleUnbakedStandaloneModel;
import net.neoforged.neoforge.client.model.standalone.StandaloneModelKey;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Client (D20): a bridged tile-entity block draws as its 1.12.2 actual state says (IC2 machines: facing, on/off).
 * Every look its states can have is baked as a standalone model; the block's model draws its block entity's look.
 */
final class LegacyLooks {
    private LegacyLooks() {}

    private static final Map<String, StandaloneModelKey<BlockStateModel>> KEYS = new HashMap<>();
    private static volatile Map<String, BlockStateModel> baked = Map.of();

    static void registerStandalone(ModelEvent.RegisterStandalone e) {
        KEYS.clear();
        for (var block : LegacyRegistration.blocks().values()) {
            if (!(block instanceof LegacyBridgeBlock b) || !(b instanceof LegacyBridgeEntityBlock || drawsActualState(b))) continue;
            for (Object s : b.legacy().func_176194_O().func_177619_a()) {
                String look;
                try { look = LegacyModelFixes.lookOf(b.legacy(), (legacybridge.v1122.net.minecraft.block.state.IBlockState) s); } catch (RuntimeException ex) { continue; }
                if (look == null || look.startsWith(CUSTOM)) continue;
                for (String part : look.split(";")) { // a look's parts (Forge submodels: BuildCraft's frame arms) are baked one by one
                    if (KEYS.containsKey(part)) continue;
                    String[] p = part.split("\\|");
                    var key = new StandaloneModelKey<BlockStateModel>(() -> "legacybridge look " + part);
                    var variant = new Variant(Identifier.parse(p[0])).withXRot(quadrant(p[1])).withYRot(quadrant(p[2]));
                    e.register(key, SimpleUnbakedStandaloneModel.blockStateModel(variant.modelLocation(), variant.modelState().asModelState()));
                    KEYS.put(part, key);
                }
            }
        }
        LegacyBridgeMod.LOG.info("legacy looks: {} models baked for tile-entity blocks", KEYS.size());
    }

    private static Quadrant quadrant(String degrees) {
        return switch (Integer.parseInt(degrees) % 360) { case 90 -> Quadrant.R90; case 180 -> Quadrant.R180; case 270 -> Quadrant.R270; default -> Quadrant.R0; };
    }

    static void bakingCompleted(ModelEvent.BakingCompleted e) {
        Map<String, BlockStateModel> out = new HashMap<>();
        KEYS.forEach((look, key) -> { var m = e.getModelManager().getStandaloneModel(key); if (m != null) out.put(look, m); });
        baked = out;
        legacybridge.v1122.net.minecraft.client.renderer.texture.TextureAtlasSprite.legacyBridgeAtlasGeneration++;
        // the mods' own models hold atlas positions: 1.12.2 told the loaders of a reload and baked their models again
        var mc = legacybridge.v1122.net.minecraft.client.Minecraft.func_71410_x();
        for (var loader : legacybridge.v1122.net.minecraftforge.client.model.ModelLoaderRegistry.legacyBridgeLoaders()) {
            try { loader.func_110549_a(mc.func_110442_L()); }
            catch (RuntimeException ex) { LegacyBridgeMod.LOG.error("legacy model loader {} failed to reload", loader, ex); }
        }
        CUSTOM_MODELS.clear();
    }

    /** A 1.12.2 sprite name ("ic2:blocks/x") in the modern block atlas; the atlas's missing sprite when it has none by that name. */
    static net.minecraft.client.renderer.texture.TextureAtlasSprite sprite(String name) {
        Identifier id = Identifier.tryParse(name.toLowerCase(java.util.Locale.ROOT)); // 1.12.2 names were case-insensitive in practice (IC2 Classic: "replacements/bElec/..."); today's are lower case
        // vanilla's 1.12.2 folders were blocks/ and items/ (minecraft:blocks/water_still is now minecraft:block/water_still)
        if (id != null && id.getNamespace().equals("minecraft") && (id.getPath().startsWith("blocks/") || id.getPath().startsWith("items/")))
            id = id.withPath(p -> p.replaceFirst("^(block|item)s/", "$1/"));
        var atlases = net.minecraft.client.Minecraft.getInstance().getAtlasManager();
        var atlas = atlases.getAtlasOrThrow(net.minecraft.data.AtlasIds.BLOCKS);
        if (id == null) return atlas.missingSprite();
        var s = atlas.getSprite(id);
        if (s != atlas.missingSprite()) return s;
        // 1.12.2 had one atlas; item textures (items/...) are in today's item atlas (IC2's fluid cell model uses them)
        var items = atlases.getAtlasOrThrow(net.minecraft.data.AtlasIds.ITEMS);
        var i = items.getSprite(id);
        return i != items.missingSprite() ? i : s;
    }

    static boolean[] spriteOpaque(String name) {
        try {
            var c = sprite(name).contents();
            boolean[] out = new boolean[c.width() * c.height()];
            for (int y = 0; y < c.height(); y++) for (int x = 0; x < c.width(); x++) out[y * c.width() + x] = !c.isTransparent(0, x, y);
            return out;
        } catch (RuntimeException e) { // no atlas yet
            return null;
        }
    }

    static String blockSprite(legacybridge.v1122.net.minecraft.block.state.IBlockState legacy) {
        var modern = legacy == null ? null : NeoForgeWorldAccess.modernState(legacy);
        if (modern == null) return null;
        var m = net.minecraft.client.Minecraft.getInstance().getModelManager().getBlockStateModelSet().get(modern).particleMaterial();
        if (m == null || m.sprite() == null) return null;
        String name = m.sprite().contents().name().toString();
        return name.equals("minecraft:block/water_still") ? LegacyClientAssets.BLUE_WATER : name;
    }

    static String itemSprite(legacybridge.v1122.net.minecraft.item.ItemStack stack) {
        var mc = net.minecraft.client.Minecraft.getInstance();
        var drawn = new net.minecraft.client.renderer.item.ItemStackRenderState();
        mc.getItemModelResolver().updateForTopItem(drawn, LegacyStacks.toModern(stack), net.minecraft.world.item.ItemDisplayContext.GROUND, mc.level, null, 0);
        var m = drawn.pickParticleMaterial(net.minecraft.util.RandomSource.create(0));
        return m == null || m.sprite() == null ? null : m.sprite().contents().name().toString();
    }

    static float[] spriteUv(String name) {
        try {
            var s = sprite(name);
            return new float[] {s.getU0(), s.getU1(), s.getV0(), s.getV1(), s.contents().width(), s.contents().height()};
        } catch (RuntimeException e) { // no atlas yet
            return null;
        }
    }

    // ---- models from a mod's own loader (Forge's ICustomModelLoader; IC2 cables): the mod's code makes the quads

    /** Prefix of a look that names a loader's model: "custom|ic2:models/block/wiring/cable". */
    static final String CUSTOM = "custom|";
    /** Suffix of a custom look whose blockstate variant turns the model about Y: "custom|roost:models/block/roost@y90". */
    static final String TURN = "@y";
    private static String location(String look) { int t = look.indexOf(TURN); return look.substring(CUSTOM.length(), t < 0 ? look.length() : t); }
    private static int turns(String look) { int t = look.indexOf(TURN); return t < 0 ? 0 : Math.floorMod(Integer.parseInt(look.substring(t + TURN.length())) / 90, 4); }

    /** A quad turned clockwise (seen from above) by 90 degrees, turns times, about the block's middle. */
    static net.minecraft.client.resources.model.geometry.BakedQuad turn(net.minecraft.client.resources.model.geometry.BakedQuad q, int turns) {
        var p = new org.joml.Vector3f[4];
        for (int v = 0; v < 4; v++) {
            float x = q.position(v).x() - 0.5F, z = q.position(v).z() - 0.5F;
            for (int t = 0; t < turns; t++) { float nx = -z; z = x; x = nx; } // north (-z) becomes east (+x)
            p[v] = new org.joml.Vector3f(x + 0.5F, q.position(v).y(), z + 0.5F);
        }
        return new net.minecraft.client.resources.model.geometry.BakedQuad(p[0], p[1], p[2], p[3], q.packedUV0(), q.packedUV1(), q.packedUV2(), q.packedUV3(), turned(q.direction(), turns), q.materialInfo());
    }
    private static net.minecraft.core.Direction turned(net.minecraft.core.Direction d, int turns) {
        for (int t = 0; t < turns && d.getAxis().isHorizontal(); t++) d = d.getClockWise();
        return d;
    }
    /** Models the mods baked in code (Forge's ModelBakeEvent registry), by model resource location ("ic2:blockmachinelv#active=false,facing=north"). */
    static final Map<String, legacybridge.v1122.net.minecraft.client.renderer.block.model.IBakedModel> BAKED = legacybridge.v1122.net.minecraft.client.renderer.block.model.ModelManager.LEGACY_BRIDGE.legacyBridgeBaked();
    private static final Map<String, java.util.Optional<legacybridge.v1122.net.minecraft.client.renderer.block.model.IBakedModel>> CUSTOM_MODELS = new java.util.concurrent.ConcurrentHashMap<>();

    /** The loader's model for a custom look, baked the 1.12.2 way on first use (and again after a resource reload); null if that failed. */
    static legacybridge.v1122.net.minecraft.client.renderer.block.model.IBakedModel customModel(String look) {
        var baked = BAKED.get(location(look));
        if (baked != null) return baked;
        return CUSTOM_MODELS.computeIfAbsent(look, k -> {
            var location = new legacybridge.v1122.net.minecraft.util.ResourceLocation(location(k));
            try {
                var loader = legacybridge.v1122.net.minecraftforge.client.model.ModelLoaderRegistry.legacyBridgeLoaderFor(location);
                var model = loader.loadModel(location);
                var atlas = legacybridge.v1122.net.minecraft.client.Minecraft.func_71410_x().func_147117_R();
                java.util.function.Function<Object, Object> sprites = rl -> atlas.func_110572_b(rl.toString());
                model.getTextures(); // 1.12.2 asked for the textures (to stitch them) before baking; IC2's crop model fills its sprite table there
                return java.util.Optional.ofNullable(model.bake(model.getDefaultState(), legacybridge.v1122.net.minecraft.client.renderer.vertex.DefaultVertexFormats.field_176599_b, (java.util.function.Function) sprites));
            } catch (Exception | LinkageError e) {
                LegacyBridgeMod.LOG.error("legacy model {} from its mod's loader failed to bake; drawing the stand-in", location, e);
                return java.util.Optional.empty();
            }
        }).orElse(null);
    }

    /** One block's quads from its mod's model, for its 1.12.2 extended state (IC2: the cable's joins and kind); null if there are none. */
    private static BlockStateModelPart customPart(String look, legacybridge.v1122.net.minecraft.block.state.IBlockState state) {
        var model = customModel(look);
        if (model == null || state == null) return null;
        int turns = turns(look);
        @SuppressWarnings("unchecked") List<net.minecraft.client.resources.model.geometry.BakedQuad>[] out = new List[7];
        net.minecraft.client.renderer.texture.TextureAtlasSprite particle = null;
        boolean any = false;
        // 1.12.2 drew a block in the pass (layer) its block named, not by its texture's see-through pixels: the solid pass shows those opaque (IC2's glass fibre cable is white there)
        var transparency = com.mojang.blaze3d.platform.Transparency.NONE;
        legacybridge.v1122.net.minecraft.util.BlockRenderLayer pass = null;
        for (var layer : legacybridge.v1122.net.minecraft.util.BlockRenderLayer.values()) // shortcut: the first pass the block accepts; 1.12.2 asked the model once per accepted pass
            if (state.func_177230_c().canRenderInLayer(state, layer)) {
                transparency = switch (layer) { case SOLID -> com.mojang.blaze3d.platform.Transparency.NONE; case TRANSLUCENT -> com.mojang.blaze3d.platform.Transparency.TRANSLUCENT; default -> com.mojang.blaze3d.platform.Transparency.TRANSPARENT; };
                pass = layer;
                break;
            }
        legacybridge.v1122.net.minecraftforge.client.ForgeHooksClient.setRenderLayer(pass); // models that answer per pass (MinecraftForgeClient.getRenderLayer)
        try {
            for (int i = 0; i < 7; i++) { // the six cull faces, then the quads that are always drawn
                var side = i < 6 ? legacybridge.v1122.net.minecraft.util.EnumFacing.values()[i] : null;
                var quads = convert(model.func_188616_a(state, side, 0L), transparency);
                if (turns > 0) quads = quads.stream().map(q -> turn(q, turns)).toList();
                out[i < 6 ? turned(net.minecraft.core.Direction.from3DDataValue(i), turns).get3DDataValue() : i] = quads;
                for (var q : quads) { any = true; if (particle == null) particle = q.materialInfo().sprite(); }
            }
        } finally {
            legacybridge.v1122.net.minecraftforge.client.ForgeHooksClient.setRenderLayer(null);
        }
        if (any && DRAWN.add(look)) LegacyBridgeMod.LOG.info("legacy looks: {} draws with its mod's own quads ({} in the first block, {})", look, java.util.Arrays.stream(out).mapToInt(List::size).sum(), transparency);
        return any ? new CustomPart(out, new net.minecraft.client.resources.model.sprite.Material.Baked(particle, false)) : null;
    }

    /** A legacy model's quads (1.12.2 BakedQuad vertex data) as modern quads drawn with that transparency. */
    static List<net.minecraft.client.resources.model.geometry.BakedQuad> convert(List<?> quads, com.mojang.blaze3d.platform.Transparency transparency) {
        return convert(quads, transparency, null, null);
    }

    /**
     * As above; with colours non-null (items), a quad's own vertex colour (1.12.2 coloured quads: IC2's fluid in a cell) becomes
     * a tint index into colours, which the item layer multiplies in. Items ask for the same quads every frame: known remembers what they became.
     */
    static List<net.minecraft.client.resources.model.geometry.BakedQuad> convert(List<?> quads, com.mojang.blaze3d.platform.Transparency transparency, it.unimi.dsi.fastutil.ints.IntList colours, KnownQuads known) {
        var result = new java.util.ArrayList<net.minecraft.client.resources.model.geometry.BakedQuad>();
        if (quads == null) return result;
        {
            for (Object o : quads) {
                var q = (legacybridge.v1122.net.minecraft.client.renderer.block.model.BakedQuad) o;
                int[] d = q.func_178209_a();
                int stride = d.length / 4; // 1.12.2 BLOCK/ITEM: x y z, colour, u v, light or normal
                // shortcut: the quad's own vertex colours and normals are dropped (the modern game shades by face); keep them when a mod's model needs them
                int tint = q.func_178211_c();
                if (colours != null && stride >= 4 && d[3] != -1) { // 1.12.2 stored RGBA bytes little-endian: 0xAABBGGRR
                    int abgr = d[3], argb = (abgr & 0xFF00FF00) | (abgr & 0xFF) << 16 | (abgr >> 16 & 0xFF);
                    int at = colours.indexOf(argb);
                    if (at < 0) { at = colours.size(); colours.add(argb); }
                    tint = at;
                }
                var before = known == null ? null : known.quads.get(q);
                if (before != null && before.tint == tint && before.sprite == q.func_187508_a() && before.face == q.func_178210_d() && java.util.Arrays.equals(before.data, d)) { // a mod may change a quad in place
                    result.add(before.modern);
                    known.again++;
                    continue;
                }
                var sprite = sprite(q.func_187508_a() == null ? "" : q.func_187508_a().func_94215_i());
                var face = net.minecraft.core.Direction.from3DDataValue(q.func_178210_d() == null ? 1 : q.func_178210_d().ordinal());
                var pos = new org.joml.Vector3f[4];
                long[] uv = new long[4];
                for (int v = 0; v < 4; v++) {
                    pos[v] = new org.joml.Vector3f(Float.intBitsToFloat(d[v * stride]), Float.intBitsToFloat(d[v * stride + 1]), Float.intBitsToFloat(d[v * stride + 2]));
                    uv[v] = net.minecraft.client.model.geom.builders.UVPair.pack(Float.intBitsToFloat(d[v * stride + 4]), Float.intBitsToFloat(d[v * stride + 5]));
                }
                var material = net.minecraft.client.resources.model.geometry.BakedQuad.MaterialInfo.of(new net.minecraft.client.resources.model.sprite.Material.Baked(sprite, false), transparency, tint, null, 0);
                result.add(new net.minecraft.client.resources.model.geometry.BakedQuad(pos[0], pos[1], pos[2], pos[3], uv[0], uv[1], uv[2], uv[3], face, material));
                if (known != null) {
                    known.quads.put(q, new KnownQuad(d.clone(), q.func_187508_a(), q.func_178210_d(), tint, result.getLast()));
                    known.made++;
                }
            }
        }
        return result;
    }

    /** What a legacy quad was when it became that modern one. */
    private record KnownQuad(int[] data, Object sprite, Object face, int tint, net.minecraft.client.resources.model.geometry.BakedQuad modern) {}

    /** One item model's quads, weakly, by identity. */
    static final class KnownQuads {
        private final Map<Object, KnownQuad> quads = new com.google.common.collect.MapMaker().weakKeys().makeMap();
        private int again, made;
        /** This, or null once it turns out the mod makes new quads every time (BuildCraft's pipes): remembering those only costs. */
        KnownQuads ifUseful() { return made < 500 || again > made ? this : null; }
    }

    private record CustomPart(List<net.minecraft.client.resources.model.geometry.BakedQuad>[] quads, net.minecraft.client.resources.model.sprite.Material.Baked particleMaterial) implements BlockStateModelPart {
        @Override public List<net.minecraft.client.resources.model.geometry.BakedQuad> getQuads(net.minecraft.core.Direction side) { return quads[side == null ? 6 : side.get3DDataValue()]; }
        @Override public boolean useAmbientOcclusion() { return true; }
        @Override public int materialFlags() { return 0; }
    }

    /**
     * A block without a tile entity whose 1.12.2 look depends on its surroundings: its code overrides getActualState
     * (BuildCraft's frame joins its neighbours; fences, walls). Its look is worked out when its chunk is drawn.
     */
    static boolean drawsActualState(LegacyBridgeBlock b) {
        return ACTUAL_STATE.computeIfAbsent(b, k -> {
            // a block its mod gave a state mapper (IC2 Classic's ores and casings, drawn by models it baked in code)
            if (legacybridge.v1122.net.minecraftforge.client.model.ModelLoader.legacyBridgeStateMappers().containsKey(k.legacy())) return true;
            try {
                return k.legacy().getClass().getMethod("func_176221_a", legacybridge.v1122.net.minecraft.block.state.IBlockState.class,
                        legacybridge.v1122.net.minecraft.world.IBlockAccess.class, legacybridge.v1122.net.minecraft.util.math.BlockPos.class).getDeclaringClass()
                        != legacybridge.v1122.net.minecraft.block.Block.class;
            } catch (NoSuchMethodException e) { return false; }
        });
    }
    private static final Map<LegacyBridgeBlock, Boolean> ACTUAL_STATE = new java.util.concurrent.ConcurrentHashMap<>();

    /** The look of a block without a tile entity, from its actual state in the client's legacy world. */
    private static String lookAt(LegacyBridgeBlock b, BlockState state, BlockPos pos) {
        var level = net.minecraft.client.Minecraft.getInstance().level;
        if (level == null) return null;
        var actual = b.legacy().func_176221_a(b.legacyState(state), LegacyWorlds.get(level), new legacybridge.v1122.net.minecraft.util.math.BlockPos(pos.getX(), pos.getY(), pos.getZ()));
        return LegacyModelFixes.lookOf(b.legacy(), actual);
    }

    /** A block without a tile entity: the state its mod's own model draws from (actual plus extended state). */
    private static legacybridge.v1122.net.minecraft.block.state.IBlockState extendedAt(LegacyBridgeBlock b, BlockState state, BlockPos pos) {
        var world = LegacyWorlds.get(net.minecraft.client.Minecraft.getInstance().level);
        var lpos = new legacybridge.v1122.net.minecraft.util.math.BlockPos(pos.getX(), pos.getY(), pos.getZ());
        return b.legacy().getExtendedState(b.legacy().func_176221_a(b.legacyState(state), world, lpos), world, lpos);
    }

    /** Every state of a bridged tile-entity block, or of one whose look follows its surroundings, gets a model that draws that look, if it has one. */
    static void wrap(ModelEvent.ModifyBakingResult e) {
        var models = e.getBakingResult().blockStateModels();
        for (var block : LegacyRegistration.blocks().values())
            if (block instanceof LegacyBridgeBlock b)
                for (BlockState s : b.getStateDefinition().getPossibleStates()) {
                    BlockStateModel m = models.get(s);
                    if (m == null) continue;
                    boolean placeholder = isMissing(m.particleMaterial()); // a code-drawn block's stand-in (pink/black)
                    if (placeholder) m = new ParticleFix(m, b, s); // i121: break particles were pink/black
                    if (b instanceof LegacyBridgeEntityBlock || drawsActualState(b)) m = new LookModel(m, placeholder);
                    models.put(s, m);
                }
    }

    static boolean isMissing(net.minecraft.client.resources.model.sprite.Material.Baked m) {
        return m == null || m.sprite() == null || m.sprite().contents().name().equals(net.minecraft.client.renderer.texture.MissingTextureAtlasSprite.getLocation());
    }

    /**
     * A model with no particle texture of its own (code-drawn blocks: a "dummy" model, cube_all models its blockstate
     * retextures): 1.12.2's particle came from the Forge blockstate's textures, so use those, else the block's item look.
     */
    private static final class ParticleFix extends DelegateBlockStateModel {
        private final LegacyBridgeBlock block;
        private final BlockState state;
        private net.minecraft.client.resources.model.sprite.Material.Baked found; // worked out on first use: the atlas is ready by then
        ParticleFix(BlockStateModel delegate, LegacyBridgeBlock block, BlockState state) { super(delegate); this.block = block; this.state = state; }

        @Override public net.minecraft.client.resources.model.sprite.Material.Baked particleMaterial() {
            if (found == null) found = find();
            return found;
        }
        @Override public net.minecraft.client.resources.model.sprite.Material.Baked particleMaterial(net.minecraft.client.renderer.block.BlockAndTintGetter level, BlockPos pos, BlockState s) { return particleMaterial(); }

        private net.minecraft.client.resources.model.sprite.Material.Baked find() {
            try {
                var key = net.minecraft.core.registries.BuiltInRegistries.BLOCK.getKey(block);
                String json = LegacyContent.jarText("assets/" + key.getNamespace() + "/blockstates/" + key.getPath() + ".json");
                for (String tex : LegacyModelFixes.blockstateTextures(json)) {
                    var s = sprite(tex);
                    if (!isMissing(new net.minecraft.client.resources.model.sprite.Material.Baked(s, false))) return new net.minecraft.client.resources.model.sprite.Material.Baked(s, false);
                }
                var mc = net.minecraft.client.Minecraft.getInstance();
                var look = new net.minecraft.client.renderer.item.ItemStackRenderState();
                mc.getItemModelResolver().updateForTopItem(look, LegacyContent.stack(block.asItem(), block.legacy().func_180651_a(block.legacyState(state))), net.minecraft.world.item.ItemDisplayContext.GUI, mc.level, null, 0);
                var m = look.pickParticleMaterial(RandomSource.create(0));
                if (!isMissing(m)) return m;
            } catch (RuntimeException | LinkageError ex) {
                if (FAILED.add("particle of " + block)) LegacyBridgeMod.LOG.error("particle texture of {} not found", block, ex);
            }
            return super.particleMaterial();
        }
    }


    private static final java.util.Set<String> DRAWN = java.util.concurrent.ConcurrentHashMap.newKeySet(); // logged once each
    private static final java.util.Set<String> FAILED = java.util.concurrent.ConcurrentHashMap.newKeySet(); // logged once each

    /** Per drawn position, its particle texture. shortcut: the last 8192 positions drawn; enough for what's in view, raise if far-off particles show the stand-in. */
    private static final Map<BlockPos, net.minecraft.client.resources.model.sprite.Material.Baked> PARTICLES = java.util.Collections.synchronizedMap(
            new java.util.LinkedHashMap<>(256, 0.75f, true) { @Override protected boolean removeEldestEntry(Map.Entry<BlockPos, net.minecraft.client.resources.model.sprite.Material.Baked> e) { return size() > 8192; } });

    private static void remember(BlockPos pos, net.minecraft.client.resources.model.sprite.Material.Baked particle) {
        if (particle != null && particle.sprite() != null) PARTICLES.put(pos.immutable(), particle);
    }

    private static final class LookModel extends DelegateBlockStateModel {
        private final boolean placeholder;
        LookModel(BlockStateModel delegate, boolean placeholder) { super(delegate); this.placeholder = placeholder; }

        /** Hit and break particles: the texture the block was last drawn with (the block entity is gone by the time it breaks). */
        @Override public net.minecraft.client.resources.model.sprite.Material.Baked particleMaterial(net.minecraft.client.renderer.block.BlockAndTintGetter level, BlockPos pos, BlockState state) {
            var drawn = PARTICLES.get(pos);
            return drawn != null ? drawn : super.particleMaterial(level, pos, state);
        }

        @Override public void collectParts(net.minecraft.client.renderer.block.BlockAndTintGetter level, BlockPos pos, BlockState state, RandomSource random, List<BlockStateModelPart> parts) {
            String id = null;
            // a just-placed block whose tile data hasn't arrived yet (BuildCraft pipes): nothing for a moment, not the pink stand-in; clientUpdate redraws it
            // shortcut: stays invisible if the data never comes; show the stand-in after a timeout if that ever happens
            if (placeholder && level.getBlockEntity(pos) instanceof LegacyBridgeBlockEntity be && be.legacy() == null) return;
            if (level.getBlockEntity(pos) instanceof LegacyBridgeBlockEntity be) id = be.look();
            else if (state.getBlock() instanceof LegacyBridgeBlock b && !(b instanceof LegacyBridgeEntityBlock))
                try { id = lookAt(b, state, pos); } catch (RuntimeException ex) { if (FAILED.add("actual state of " + b)) LegacyBridgeMod.LOG.error("legacy look of {} failed; drawing its default", b, ex); }
            if (id != null && id.startsWith(CUSTOM)) {
                try {
                    var part = customPart(id, level.getBlockEntity(pos) instanceof LegacyBridgeBlockEntity be ? be.drawState() : extendedAt((LegacyBridgeBlock) state.getBlock(), state, pos));
                    if (part != null) { parts.add(part); remember(pos, part.particleMaterial()); return; }
                } catch (RuntimeException | LinkageError e) {
                    if (FAILED.add(id)) LegacyBridgeMod.LOG.error("legacy model {} failed to draw; drawing the stand-in", id, e);
                }
            } else if (id != null) {
                var looks = new java.util.ArrayList<BlockStateModel>();
                for (String part : id.split(";")) { BlockStateModel m = baked.get(part); if (m == null) { looks.clear(); break; } looks.add(m); }
                if (!looks.isEmpty()) { // every part, or the stand-in
                    for (var look : looks) look.collectParts(level, pos, state, random, parts);
                    remember(pos, looks.get(0).particleMaterial());
                    return;
                }
            }
            super.collectParts(level, pos, state, random, parts);
        }
    }
}
