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

import com.google.gson.JsonObject;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import com.mojang.blaze3d.platform.Transparency;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import legacybridge.v1122.net.minecraft.block.state.IBlockState;
import legacybridge.v1122.net.minecraft.client.renderer.block.model.IBakedModel;
import legacybridge.v1122.net.minecraft.util.BlockRenderLayer;
import legacybridge.v1122.net.minecraft.util.EnumFacing;
import legacybridge.v1122.net.minecraftforge.client.ForgeHooksClient;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.builders.UVPair;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.core.Direction;
import net.minecraft.data.AtlasIds;
import org.joml.Vector3f;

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
            if (!(block instanceof LegacyBridgeBlock b) || !LegacyModelFixes.drawsLook(b)) continue;
            for (Object s : b.legacy().func_176194_O().func_177619_a()) {
                String look;
                try { look = LegacyModelFixes.lookOf(b.legacy(), (IBlockState) s); } catch (RuntimeException ex) { continue; }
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
        return switch (Math.floorMod(Integer.parseInt(degrees), 360)) { case 90 -> Quadrant.R90; case 180 -> Quadrant.R180; case 270 -> Quadrant.R270; default -> Quadrant.R0; };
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
    static TextureAtlasSprite sprite(String name) {
        var atlases = Minecraft.getInstance().getAtlasManager();
        var blocks = atlases.getAtlasOrThrow(AtlasIds.BLOCKS).missingSprite();
        var items = atlases.getAtlasOrThrow(AtlasIds.ITEMS).missingSprite();
        var known = sprites;
        if (known.blocks != blocks || known.items != items) sprites = known = new Sprites(blocks, items, new ConcurrentHashMap<>());
        return known.byName.computeIfAbsent(name, LegacyLooks::findSprite);
    }

    /** Sprites already looked up (asked for every quad drawn), until a resource reload stitches new atlases (new missing sprites). */
    private record Sprites(TextureAtlasSprite blocks, TextureAtlasSprite items, Map<String, TextureAtlasSprite> byName) { }
    private static volatile Sprites sprites = new Sprites(null, null, Map.of());

    private static TextureAtlasSprite findSprite(String name) {
        Identifier id = Identifier.tryParse(name.toLowerCase(java.util.Locale.ROOT)); // 1.12.2 names were case-insensitive in practice (IC2 Classic: "replacements/bElec/..."); today's are lower case
        // vanilla's 1.12.2 folders were blocks/ and items/ (minecraft:blocks/water_still is now minecraft:block/water_still)
        if (id != null) id = Identifier.parse(LegacyModelFixes.vanillaTexture(id.toString())); // and today's file names
        var atlases = Minecraft.getInstance().getAtlasManager();
        var atlas = atlases.getAtlasOrThrow(AtlasIds.BLOCKS);
        if (id == null) return atlas.missingSprite();
        var s = atlas.getSprite(id);
        if (s != atlas.missingSprite()) return s;
        // 1.12.2 had one atlas; item textures (items/...) are in today's item atlas (IC2's fluid cell model uses them)
        var items = atlases.getAtlasOrThrow(AtlasIds.ITEMS);
        var i = items.getSprite(id);
        if (i != items.missingSprite()) return i;
        if (!name.isEmpty() && UNKNOWN_SPRITES.size() < 1000 && UNKNOWN_SPRITES.add(name)) LegacyBridgeMod.LOG.info("legacy sprite {} is in no atlas", name);
        return s;
    }

    private static final Set<String> UNKNOWN_SPRITES = ConcurrentHashMap.newKeySet();

    static boolean[] spriteOpaque(String name) {
        if (name.equals("forge:items/bucket_fluid")) return bucketFluid();
        try {
            var c = sprite(name).contents();
            boolean[] out = new boolean[c.width() * c.height()];
            for (int y = 0; y < c.height(); y++) for (int x = 0; x < c.width(); x++) out[y * c.width() + x] = !c.isTransparent(0, x, y);
            return out;
        } catch (RuntimeException e) { // no atlas yet
            return null;
        }
    }

    /** Forge's mask of where a bucket shows its fluid, from the game's own pictures: what differs between a full and an empty one. */
    private static boolean[] bucketFluid() {
        try (var full = LegacyGuiDraw.resource("minecraft", "textures/item/water_bucket.png"); var empty = LegacyGuiDraw.resource("minecraft", "textures/item/bucket.png")) {
            var a = javax.imageio.ImageIO.read(full); var b = javax.imageio.ImageIO.read(empty);
            int w = a.getWidth(), h = a.getHeight();
            boolean[] out = new boolean[w * h];
            for (int i = 0; i < out.length; i++) out[i] = a.getRGB(i % w, i / w) != b.getRGB(i % w, i / w);
            return out;
        } catch (java.io.IOException | RuntimeException e) { return null; } // a resource pack with other sizes
    }

    static String blockSprite(IBlockState legacy) {
        var modern = legacy == null ? null : NeoForgeWorldAccess.modernState(legacy);
        if (modern == null) return null;
        var m = Minecraft.getInstance().getModelManager().getBlockStateModelSet().get(modern).particleMaterial();
        if (m == null || m.sprite() == null) return null;
        String name = m.sprite().contents().name().toString();
        return name.equals("minecraft:block/water_still") ? LegacyClientAssets.BLUE_WATER : name;
    }

    /** A 1.12.2 state's picture outside the world (IC2's lit explosives): the model its own state mapper names, else today's block's; null when there is neither. */
    static net.minecraft.client.renderer.block.BlockModelRenderState drawn(IBlockState legacy) {
        var modern = NeoForgeWorldAccess.modernState(legacy);
        if (modern == null) return null;
        var out = new net.minecraft.client.renderer.block.BlockModelRenderState();
        String look = LegacyModelFixes.lookOf(legacy.func_177230_c(), legacy);
        var model = look == null ? null : baked.get(look);
        if (model == null) Minecraft.getInstance().getBlockModelResolver().update(out, modern, net.minecraft.client.renderer.entity.TntRenderer.BLOCK_DISPLAY_CONTEXT);
        else model.collectParts(out.scratchRandomSource(42), out.setupModel(new org.joml.Matrix4f(), true));
        return out;
    }

    /** See Backend.blockQuads. Null for a block only its mod's code draws, or before the models are there. */
    static List<legacybridge.v1122.net.minecraft.client.renderer.block.model.BakedQuad> blockQuads(IBlockState legacy, EnumFacing side) {
        var modern = NeoForgeWorldAccess.modernState(legacy);
        if (modern == null) return null;
        String look = LegacyModelFixes.lookOf(legacy.func_177230_c(), legacy);
        var model = look == null ? null : baked.get(look);
        if (model == null) model = Minecraft.getInstance().getModelManager().getBlockStateModelSet().get(modern);
        if (isMissing(model.particleMaterial())) return null;
        var parts = new ArrayList<BlockStateModelPart>();
        model.collectParts(RandomSource.create(42), parts);
        var atlas = legacybridge.v1122.net.minecraft.client.Minecraft.func_71410_x().func_147117_R();
        var out = new ArrayList<legacybridge.v1122.net.minecraft.client.renderer.block.model.BakedQuad>();
        for (var part : parts)
            for (var q : part.getQuads(side == null ? null : Direction.from3DDataValue(side.ordinal()))) {
                int[] d = new int[28]; // 1.12.2 BLOCK/ITEM: x y z, colour, u v, light or normal
                for (int v = 0; v < 4; v++) {
                    d[v * 7] = Float.floatToRawIntBits(q.position(v).x());
                    d[v * 7 + 1] = Float.floatToRawIntBits(q.position(v).y());
                    d[v * 7 + 2] = Float.floatToRawIntBits(q.position(v).z());
                    d[v * 7 + 3] = -1;
                    d[v * 7 + 4] = Float.floatToRawIntBits(UVPair.unpackU(q.packedUV(v)));
                    d[v * 7 + 5] = Float.floatToRawIntBits(UVPair.unpackV(q.packedUV(v)));
                }
                out.add(new legacybridge.v1122.net.minecraft.client.renderer.block.model.BakedQuad(d, q.materialInfo().tintIndex(), EnumFacing.values()[q.direction().get3DDataValue()],
                        atlas.func_110572_b(q.materialInfo().sprite().contents().name().toString()), true, null));
            }
        return out;
    }

    static String itemSprite(legacybridge.v1122.net.minecraft.item.ItemStack stack) {
        var mc = Minecraft.getInstance();
        var drawn = new net.minecraft.client.renderer.item.ItemStackRenderState();
        mc.getItemModelResolver().updateForTopItem(drawn, LegacyStacks.toModern(stack), net.minecraft.world.item.ItemDisplayContext.GROUND, mc.level, null, 0);
        var m = drawn.pickParticleMaterial(RandomSource.create(0));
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
    static String location(String look) { int t = look.indexOf('@'); return look.substring(CUSTOM.length(), t < 0 ? look.length() : t); }
    private static int turns(String look) { int t = look.indexOf(TURN); return t < 0 ? 0 : Math.floorMod(Integer.parseInt(look.substring(t + TURN.length())) / 90, 4); }

    /** A quad turned clockwise (seen from above) by 90 degrees, turns times, about the block's middle. */
    static BakedQuad turn(BakedQuad q, int turns) {
        var p = new Vector3f[4];
        for (int v = 0; v < 4; v++) {
            float x = q.position(v).x() - 0.5F, z = q.position(v).z() - 0.5F;
            for (int t = 0; t < turns; t++) { float nx = -z; z = x; x = nx; } // north (-z) becomes east (+x)
            p[v] = new Vector3f(x + 0.5F, q.position(v).y(), z + 0.5F);
        }
        return new BakedQuad(p[0], p[1], p[2], p[3], q.packedUV0(), q.packedUV1(), q.packedUV2(), q.packedUV3(), turned(q.direction(), turns), q.materialInfo());
    }
    private static Direction turned(Direction d, int turns) {
        for (int t = 0; t < turns && d.getAxis().isHorizontal(); t++) d = d.getClockWise();
        return d;
    }
    /** Models the mods baked in code (Forge's ModelBakeEvent registry), by model resource location ("ic2:blockmachinelv#active=false,facing=north"). */
    static final Map<String, IBakedModel> BAKED = legacybridge.v1122.net.minecraft.client.renderer.block.model.ModelManager.LEGACY_BRIDGE.legacyBridgeBaked();
    private static final Map<String, Optional<IBakedModel>> CUSTOM_MODELS = new ConcurrentHashMap<>();

    /** The loader's model for a custom look, baked the 1.12.2 way on first use (and again after a resource reload); null if that failed. */
    static IBakedModel customModel(String look) {
        var baked = BAKED.get(location(look));
        if (baked != null) return baked;
        return CUSTOM_MODELS.computeIfAbsent(look, k -> {
            var name = location(k);
            var location = name.contains("#") ? new legacybridge.v1122.net.minecraft.client.renderer.block.model.ModelResourceLocation(name) : new legacybridge.v1122.net.minecraft.util.ResourceLocation(name);
            try {
                var loader = legacybridge.v1122.net.minecraftforge.client.model.ModelLoaderRegistry.legacyBridgeLoaderFor(location);
                // shortcut: the variant's "transform" is not applied to a loader's model; add when a mod gives one
                var model = loader.loadModel(location).process(LegacyModelFixes.given(k, "custom")).retexture(LegacyModelFixes.given(k, "textures"));
                var atlas = legacybridge.v1122.net.minecraft.client.Minecraft.func_71410_x().func_147117_R();
                java.util.function.Function<Object, Object> sprites = rl -> atlas.func_110572_b(rl.toString());
                model.getTextures(); // 1.12.2 asked for the textures (to stitch them) before baking; IC2's crop model fills its sprite table there
                return Optional.ofNullable(model.bake(model.getDefaultState(), legacybridge.v1122.net.minecraft.client.renderer.vertex.DefaultVertexFormats.field_176599_b, (java.util.function.Function) sprites));
            } catch (Exception | LinkageError e) {
                LegacyBridgeMod.LOG.error("legacy model {} from its mod's loader failed to bake; drawing the stand-in", location, e);
                return Optional.empty();
            }
        }).orElse(null);
    }

    /** Item looks not built yet. 1.12.2 built every model while loading; here one each tick from the title screen on, so a creative tab doesn't stop for each new tool. */
    static final java.util.Queue<String> TO_BUILD = new java.util.concurrent.ConcurrentLinkedQueue<>();

    static void buildNext() {
        if (Minecraft.getInstance().gui.overlay() != null) return; // still loading: no sprites yet
        String look = TO_BUILD.poll();
        if (look != null) customModel(look);
    }

    private static Transparency transparency(BlockRenderLayer pass) {
        return pass == null ? Transparency.NONE : switch (pass) { case SOLID -> Transparency.NONE; case TRANSLUCENT -> Transparency.TRANSLUCENT; default -> Transparency.TRANSPARENT; };
    }

    // ---- blocks with a render type of the mod's own (CodeChickenLib's: Forge Multipart), drawn by the block renderer the mod put in the game's place

    /** A render type a mod added to 1.12.2's four. */
    static boolean drawnByCode(IBlockState state) {
        return state.func_177230_c().func_149645_b(state).ordinal() > legacybridge.v1122.net.minecraft.util.EnumBlockRenderType.MODEL.ordinal();
    }

    /** What the mod's renderer draws there, in every pass the block accepts; empty when it draws nothing (all its parts are drawn as a tile entity). */
    private static BlockStateModelPart codePart(IBlockState state, BlockPos pos) {
        var world = LegacyWorlds.get(Minecraft.getInstance().level);
        var lpos = new legacybridge.v1122.net.minecraft.util.math.BlockPos(pos.getX(), pos.getY(), pos.getZ());
        @SuppressWarnings("unchecked") List<BakedQuad>[] out = new List[7];
        Arrays.fill(out, List.of());
        out[6] = new ArrayList<>(); // the mod's code leaves out hidden faces itself
        try {
            for (var pass : BlockRenderLayer.values()) {
                if (!state.func_177230_c().canRenderInLayer(state, pass)) continue;
                ForgeHooksClient.setRenderLayer(pass);
                var buffer = new legacybridge.v1122.net.minecraft.client.renderer.BufferBuilder.LegacyBridgeTerrain();
                buffer.func_178969_c(-pos.getX(), -pos.getY(), -pos.getZ());
                legacybridge.v1122.net.minecraft.client.Minecraft.func_71410_x().func_175602_ab().func_175018_a(state, lpos, world, buffer);
                for (int c = 0; c + 3 < buffer.corners.size(); c += 4) out[6].add(quad(buffer.corners.subList(c, c + 4), transparency(pass)));
            }
        } finally {
            ForgeHooksClient.setRenderLayer(null);
        }
        var sprite = out[6].isEmpty() ? sprite("") : out[6].getFirst().materialInfo().sprite();
        return new CustomPart(out, new Material.Baked(sprite, false));
    }

    /** Four corners as a modern quad. 1.12.2's side shade and corner shadows are in their colours already, so the game adds none. */
    private static BakedQuad quad(List<legacybridge.v1122.net.minecraft.client.renderer.BufferBuilder.LegacyBridgeTerrain.Corner> corners, Transparency transparency) {
        var q = new net.neoforged.neoforge.client.model.quad.MutableQuad();
        float u = 0, v = 0;
        for (int i = 0; i < 4; i++) {
            var c = corners.get(i);
            q.setPosition(i, c.x(), c.y(), c.z()).setUv(i, c.u(), c.v()).setColor(i, c.argb());
            u += c.u() / 4;
            v += c.v() / 4;
        }
        var n = q.copyPosition(2).sub(q.copyPosition(0)).cross(q.copyPosition(3).sub(q.copyPosition(1)));
        return q.setSprite(new Material.Baked(spriteAt(u, v), false), transparency)
                .setDirection(Direction.getApproximateNearest(n.x, n.y, n.z)).setShadeOverride(Direction.UP).setAmbientOcclusion(false).toBakedQuad();
    }

    private static final Map<Long, TextureAtlasSprite> SPRITE_AT = new ConcurrentHashMap<>(); // emptied when the atlas is made again
    /** The block atlas's sprite around that point. */
    private static TextureAtlasSprite spriteAt(float u, float v) {
        return SPRITE_AT.computeIfAbsent((long) Float.floatToIntBits(u) << 32 | Float.floatToIntBits(v) & 0xFFFFFFFFL, k -> {
            var atlas = Minecraft.getInstance().getAtlasManager().getAtlasOrThrow(AtlasIds.BLOCKS);
            for (var s : atlas.getTextures().values()) if (u >= s.getU0() && u <= s.getU1() && v >= s.getV0() && v <= s.getV1()) return s;
            return atlas.missingSprite();
        });
    }

    /** One block's quads from its mod's model, for its 1.12.2 extended state (IC2: the cable's joins and kind); null if there are none. */
    private static BlockStateModelPart customPart(String look, IBlockState state) {
        var model = customModel(look);
        if (model == null || state == null) return null;
        int turns = turns(look);
        @SuppressWarnings("unchecked") List<BakedQuad>[] out = new List[7];
        TextureAtlasSprite particle = null;
        boolean any = false;
        for (int i = 0; i < 7; i++) out[i] = new ArrayList<>();
        // 1.12.2 drew a block in each pass (layer) its block accepted, not by its texture's see-through pixels: the solid pass shows those opaque (IC2's glass fibre cable is white there)
        var passes = new ArrayList<>(Arrays.stream(BlockRenderLayer.values()).filter(l -> state.func_177230_c().canRenderInLayer(state, l)).toList());
        if (passes.isEmpty()) passes.add(null);
        try {
            for (var pass : passes) {
                ForgeHooksClient.setRenderLayer(pass); // models that answer per pass (MinecraftForgeClient.getRenderLayer)
                var transparency = transparency(pass);
                for (int i = 0; i < 7; i++) { // the six cull faces, then the quads that are always drawn
                    var side = i < 6 ? EnumFacing.values()[i] : null;
                    var quads = convert(model.func_188616_a(state, side, 0L), transparency);
                    if (turns > 0) quads = quads.stream().map(q -> turn(q, turns)).toList();
                    out[i < 6 ? turned(Direction.from3DDataValue(i), turns).get3DDataValue() : i].addAll(quads);
                    for (var q : quads) { any = true; if (particle == null) particle = q.materialInfo().sprite(); }
                }
            }
        } finally {
            ForgeHooksClient.setRenderLayer(null);
        }
        if (any && DRAWN.add(look)) LegacyBridgeMod.LOG.info("legacy looks: {} draws with its mod's own quads ({} in the first block, {})", look, Arrays.stream(out).mapToInt(List::size).sum(), passes);
        if (!any) { // the mod's model draws nothing for this block (its own renderer does): as 1.12.2, no stand-in cube
            var p = model.func_177554_e();
            particle = sprite(p == null ? "" : p.func_94215_i());
        }
        return new CustomPart(out, new Material.Baked(particle, false));
    }

    /** A legacy model's quads (1.12.2 BakedQuad vertex data) as modern quads drawn with that transparency. */
    static List<BakedQuad> convert(List<?> quads, Transparency transparency) {
        return convert(quads, transparency, null, null);
    }

    /**
     * As above; with colours non-null (items), a quad's own vertex colour (1.12.2 coloured quads: IC2's fluid in a cell) becomes
     * a tint index into colours, which the item layer multiplies in. Items ask for the same quads every frame: known remembers what they became.
     */
    static List<BakedQuad> convert(List<?> quads, Transparency transparency, it.unimi.dsi.fastutil.ints.IntList colours, KnownQuads known) {
        var result = new ArrayList<BakedQuad>();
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
                if (before != null && before.tint == tint && before.sprite == q.func_187508_a() && before.face == q.func_178210_d() && Arrays.equals(before.data, d)) { // a mod may change a quad in place
                    result.add(before.modern);
                    known.again++;
                    continue;
                }
                var sprite = sprite(q.func_187508_a() == null ? "" : q.func_187508_a().func_94215_i());
                var face = Direction.from3DDataValue(q.func_178210_d() == null ? 1 : q.func_178210_d().ordinal());
                var pos = new Vector3f[4];
                long[] uv = new long[4];
                for (int v = 0; v < 4; v++) {
                    pos[v] = new Vector3f(Float.intBitsToFloat(d[v * stride]), Float.intBitsToFloat(d[v * stride + 1]), Float.intBitsToFloat(d[v * stride + 2]));
                    uv[v] = UVPair.pack(Float.intBitsToFloat(d[v * stride + 4]), Float.intBitsToFloat(d[v * stride + 5]));
                }
                var material = BakedQuad.MaterialInfo.of(new Material.Baked(sprite, false), transparency, tint, null, 0);
                result.add(new BakedQuad(pos[0], pos[1], pos[2], pos[3], uv[0], uv[1], uv[2], uv[3], face, material));
                if (known != null) {
                    known.quads.put(q, new KnownQuad(d.clone(), q.func_187508_a(), q.func_178210_d(), tint, result.getLast()));
                    known.made++;
                }
            }
        }
        return result;
    }

    /** What a legacy quad was when it became that modern one. */
    private record KnownQuad(int[] data, Object sprite, Object face, int tint, BakedQuad modern) {}

    /** One item model's quads, weakly, by identity. */
    static final class KnownQuads {
        private final Map<Object, KnownQuad> quads = new com.google.common.collect.MapMaker().weakKeys().makeMap();
        private int again, made;
        /** This, or null once it turns out the mod makes new quads every time (BuildCraft's pipes): remembering those only costs. */
        KnownQuads ifUseful() { return made < 500 || again > made ? this : null; }
    }

    private record CustomPart(List<BakedQuad>[] quads, Material.Baked particleMaterial) implements BlockStateModelPart {
        @Override public List<BakedQuad> getQuads(Direction side) { return quads[side == null ? 6 : side.get3DDataValue()]; }
        @Override public boolean useAmbientOcclusion() { return true; }
        @Override public int materialFlags() { return 0; }
    }

    /** The look of a block without a tile entity, from its actual state in the client's legacy world. */
    private static String lookAt(LegacyBridgeBlock b, BlockState state, BlockPos pos) {
        var level = Minecraft.getInstance().level;
        if (level == null) return null;
        var actual = b.legacy().func_176221_a(b.legacyState(state), LegacyWorlds.get(level), new legacybridge.v1122.net.minecraft.util.math.BlockPos(pos.getX(), pos.getY(), pos.getZ()));
        return LegacyModelFixes.lookOf(b.legacy(), actual);
    }

    /** A block without a tile entity: the state its mod's own model draws from (actual plus extended state). */
    private static IBlockState extendedAt(LegacyBridgeBlock b, BlockState state, BlockPos pos) {
        var world = LegacyWorlds.get(Minecraft.getInstance().level);
        var lpos = new legacybridge.v1122.net.minecraft.util.math.BlockPos(pos.getX(), pos.getY(), pos.getZ());
        return b.legacy().getExtendedState(b.legacy().func_176221_a(b.legacyState(state), world, lpos), world, lpos);
    }

    /** Every state of a bridged tile-entity block, or of one whose look follows its surroundings, gets a model that draws that look, if it has one. */
    static void wrap(ModelEvent.ModifyBakingResult e) {
        var models = e.getBakingResult().blockStateModels();
        SPRITE_AT.clear();
        for (var block : LegacyRegistration.blocks().values())
            if (block instanceof LegacyBridgeBlock b)
                for (BlockState s : b.getStateDefinition().getPossibleStates()) {
                    BlockStateModel m = models.get(s);
                    if (m == null && drawnByCode(b.legacyState(s))) m = e.getBakingResult().missingModels().block(); // no blockstate file: only the mod's code draws it
                    if (m == null) continue;
                    boolean placeholder = isMissing(m.particleMaterial()); // a code-drawn block's stand-in (pink/black)
                    if (placeholder) m = new ParticleFix(m, b, s); // i121: break particles were pink/black
                    if (LegacyModelFixes.drawsLook(b) || drawnByCode(b.legacyState(s))) m = new LookModel(m, placeholder);
                    models.put(s, m);
                }
    }

    static boolean isMissing(Material.Baked m) {
        return m == null || m.sprite() == null || m.sprite().contents().name().equals(net.minecraft.client.renderer.texture.MissingTextureAtlasSprite.getLocation());
    }

    /**
     * A model with no particle texture of its own (code-drawn blocks: a "dummy" model, cube_all models its blockstate
     * retextures): 1.12.2's particle came from the Forge blockstate's textures, so use those, else the block's item look.
     */
    private static final class ParticleFix extends DelegateBlockStateModel {
        private final LegacyBridgeBlock block;
        private final BlockState state;
        private Material.Baked found; // worked out on first use: the atlas is ready by then
        ParticleFix(BlockStateModel delegate, LegacyBridgeBlock block, BlockState state) { super(delegate); this.block = block; this.state = state; }

        @Override public Material.Baked particleMaterial() {
            if (found == null) found = find();
            return found;
        }
        @Override public Material.Baked particleMaterial(BlockAndTintGetter level, BlockPos pos, BlockState s) { return particleMaterial(); }

        private Material.Baked find() {
            try {
                var key = net.minecraft.core.registries.BuiltInRegistries.BLOCK.getKey(block);
                String json = LegacyContent.jarText("assets/" + key.getNamespace() + "/blockstates/" + key.getPath() + ".json");
                for (String tex : LegacyModelFixes.blockstateTextures(json)) {
                    var s = sprite(tex);
                    if (!isMissing(new Material.Baked(s, false))) return new Material.Baked(s, false);
                }
                var mc = Minecraft.getInstance();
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


    private static final Set<String> DRAWN = ConcurrentHashMap.newKeySet(); // logged once each
    private static final Set<String> FAILED = ConcurrentHashMap.newKeySet(); // logged once each

    /** Per drawn position, its particle texture. shortcut: the last 8192 positions drawn; enough for what's in view, raise if far-off particles show the stand-in. */
    private static final Map<BlockPos, Material.Baked> PARTICLES = java.util.Collections.synchronizedMap(
            new java.util.LinkedHashMap<>(256, 0.75f, true) { @Override protected boolean removeEldestEntry(Map.Entry<BlockPos, Material.Baked> e) { return size() > 8192; } });

    private static void remember(BlockPos pos, Material.Baked particle) {
        if (particle != null && particle.sprite() != null) PARTICLES.put(pos.immutable(), particle);
    }

    private static final class LookModel extends DelegateBlockStateModel {
        private final boolean placeholder;
        LookModel(BlockStateModel delegate, boolean placeholder) { super(delegate); this.placeholder = placeholder; }

        /** Hit and break particles: the texture the block was last drawn with (the block entity is gone by the time it breaks). */
        @Override public Material.Baked particleMaterial(BlockAndTintGetter level, BlockPos pos, BlockState state) {
            var drawn = PARTICLES.get(pos);
            return drawn != null ? drawn : super.particleMaterial(level, pos, state);
        }

        /**
         * Cracks: the game asks for the block being broken without saying where it is, so the one being broken is looked up (a pipe's joins, a crystal's side come from there).
         * shortcut: two players breaking two of the same kind at once both get the first one's shape; needs the place from the game
         */
        private static BlockPos breaking(BlockState state) {
            var level = Minecraft.getInstance().level;
            if (level != null) for (long at : level.destructionProgress().keySet()) if (level.getBlockState(BlockPos.of(at)) == state) return BlockPos.of(at);
            return null;
        }

        @Override public void collectParts(BlockAndTintGetter level, BlockPos pos, BlockState state, RandomSource random, List<BlockStateModelPart> parts) {
            if (level == BlockAndTintGetter.EMPTY && breaking(state) instanceof BlockPos at) { level = Minecraft.getInstance().level; pos = at; }
            String id = null;
            // a just-placed block whose tile data hasn't arrived yet (BuildCraft pipes): nothing for a moment, not the pink stand-in; clientUpdate redraws it
            // shortcut: stays invisible if the data never comes; show the stand-in after a timeout if that ever happens
            if (placeholder && level.getBlockEntity(pos) instanceof LegacyBridgeBlockEntity be && be.legacy() == null) return;
            if (state.getBlock() instanceof LegacyBridgeBlock b && drawnByCode(b.legacyState(state))) {
                try {
                    var part = codePart(b.legacyState(state), pos);
                    if (!part.getQuads(null).isEmpty()) { parts.add(part); remember(pos, part.particleMaterial()); }
                } catch (RuntimeException | LinkageError e) {
                    if (FAILED.add("own drawing of " + b)) LegacyBridgeMod.LOG.error("legacy block {} failed to draw itself; drawing nothing", b, e);
                }
                return;
            }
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
                var looks = new ArrayList<BlockStateModel>();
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
