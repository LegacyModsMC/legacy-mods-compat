package legacybridge.facade;

import legacybridge.v1122.net.minecraft.client.renderer.block.model.BakedQuad;
import legacybridge.v1122.net.minecraft.client.renderer.block.model.ModelResourceLocation;
import legacybridge.v1122.net.minecraft.client.renderer.texture.TextureAtlasSprite;
import legacybridge.v1122.net.minecraft.util.EnumFacing;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/** A mod asking for a variant of a 1.12.2 block state file as a model: turns, moves, submodels, layers. */
class VariantModelTest {
    private static final Map<String, String> FILES = Map.of(
        "blockstates/thing.json", """
            {"forge_marker": 1, "defaults": {"model": "tt:post", "textures": {"all": "tt:a"}},
             "variants": {"facing": {"north": {}, "east": {"y": 90}}, "moved": {"model": "tt:post", "transform": {"translation": [1, 0, 0]}},
                          "both": [{"submodel": {"arm": {"model": "tt:post", "transform": {"translation": [0, 1, 0]}}}}],
                          "named": [{"model": "forge:multi-layer", "custom": {"Solid": "tt:thing#moved", "Cutout": "tt:thing#facing=north"}}]}}""",
        "blockstates/plain.json", "{\"variants\": {\"facing=east\": {\"model\": \"tt:post\", \"y\": 90}}}",
        "blockstates/shard.json", "{\"forge_marker\": 1, \"variants\": {\"inventory\": {\"model\": \"forge:forgebucket\", \"textures\": {\"base\": \"tt:base\", \"fluid\": \"tt:mask\"}, \"custom\": {\"fluid\": \"water\", \"flipGas\": true}}}}",
        "models/item/tank.json", "{\"textures\": {}, \"overrides\": [{\"predicate\": {\"tt:level\": 1}, \"model\": \"tt:low\"}, {\"predicate\": {\"tt:level\": 5}, \"model\": \"tt:high\"}]}",
        "models/block/post.json", "{\"elements\": [{\"from\": [0, 0, 0], \"to\": [16, 16, 4], \"faces\": {\"north\": {\"texture\": \"#all\", \"cullface\": \"north\"}}}], \"textures\": {\"all\": \"tt:b\"}}");

    @BeforeEach void files() {
        legacybridge.facade.backend.Backend.Holder.install(new legacybridge.facade.backend.Backend() {
            public boolean isPhysicalClient() { return true; } public boolean isServerThread() { return true; } public java.nio.file.Path configDir() { return java.nio.file.Path.of("config"); }
            public boolean[] spriteOpaque(String name) { if (!name.equals("tt:mask")) return null; var px = new boolean[256]; for (int x = 4; x < 12; x++) px[x] = true; px[14] = true; return px; } // two runs in the top row
            public float[] spriteUv(String name) { return new float[] {0, 1, 0, 1, 16, 16}; }
            public java.io.InputStream clientResource(String ns, String file) { var s = FILES.get(file); return s == null ? null : new java.io.ByteArrayInputStream(s.getBytes()); }
        });
    }
    @AfterEach void reset() { legacybridge.facade.backend.Backend.Holder.reset(); }

    private static java.util.List<?> quads(String variant, EnumFacing side) throws Exception {
        var m = legacybridge.v1122.net.minecraftforge.client.model.ModelLoaderRegistry.getModel(new ModelResourceLocation(variant));
        assertNotNull(m, variant);
        return m.bake(m.getDefaultState(), null, t -> new TextureAtlasSprite(t.toString()) {}).func_188616_a(null, side, 0L);
    }
    private static float x(Object q, int corner) { return Float.intBitsToFloat(((BakedQuad) q).func_178209_a()[corner * 7]); }

    @Test void turnsAndMoves() throws Exception {
        assertEquals(1, quads("tt:thing#facing=north", EnumFacing.NORTH).size());
        var east = quads("tt:thing#facing=east", EnumFacing.EAST);
        assertEquals(1, east.size(), "turned, its north face looks east");
        assertEquals(EnumFacing.EAST, ((BakedQuad) east.get(0)).func_178210_d());
        for (int v = 0; v < 4; v++) assertEquals(1, x(east.get(0), v), 1e-5);
        assertEquals(1, quads("tt:plain#facing=east", EnumFacing.EAST).size());
        var moved = quads("tt:thing#moved", EnumFacing.NORTH).get(0);
        assertEquals(3, x(moved, 0) + x(moved, 2), 1e-5);
        assertEquals("tt:a", ((BakedQuad) moved).func_187508_a().func_94215_i());
        assertEquals(2, quads("tt:thing#both", EnumFacing.NORTH).size());
        assertNull(legacybridge.facade.client.LegacyVariantModel.load(new ModelResourceLocation("tt:thing#facing=up")));
    }

    @Test void keptForLater() {
        var kept = legacybridge.facade.client.LegacyJsonModel.keptVariant(new ModelResourceLocation("tt:thing#facing=north"));
        TextureAtlasSprite.legacyBridgeAtlasGeneration++; // a resource reload
        assertEquals(1, kept.func_188616_a(null, EnumFacing.NORTH, 0L).size());
        assertEquals(1, new legacybridge.v1122.net.minecraftforge.client.model.BakedModelWrapper(kept) {}.func_188616_a(null, EnumFacing.NORTH, 0L).size(), "wrapped, it answers as before");
        assertNull(legacybridge.facade.client.LegacyJsonModel.keptVariant(new ModelResourceLocation("tt:none#facing=north")), "what isn't there stays null");
    }

    @Test void overridesAreRead() throws Exception {
        var m = legacybridge.v1122.net.minecraftforge.client.model.ModelLoaderRegistry.getModel(new legacybridge.v1122.net.minecraft.util.ResourceLocation("tt:item/tank"));
        assertEquals(2, m.bake(m.getDefaultState(), null, t -> null).func_188617_f().getOverrides().size());
    }

    @Test void aFluidInItsMask() throws Exception {
        var all = quads("tt:shard#inventory", null);
        var water = all.stream().map(q -> (BakedQuad) q).filter(q -> q.func_187508_a().func_94215_i().contains("water")).toList();
        assertEquals(4, water.size(), "two runs of pixels, front and back");
        assertEquals(0.75F, x(water.get(0), 0), 1e-5);
        assertEquals(12 / 16F, Float.intBitsToFloat(water.get(0).func_178209_a()[4]), 1e-5, "the texture's own place, not squeezed");
        assertTrue(all.size() > 4, "and the base picture");
    }

    @Test void aModelPerLayer() throws Exception {
        assertEquals(2, quads("tt:thing#named", EnumFacing.NORTH).size());
        legacybridge.v1122.net.minecraftforge.client.ForgeHooksClient.setRenderLayer(legacybridge.v1122.net.minecraft.util.BlockRenderLayer.CUTOUT);
        try { assertEquals(1, quads("tt:thing#named", EnumFacing.NORTH).size()); }
        finally { legacybridge.v1122.net.minecraftforge.client.ForgeHooksClient.setRenderLayer(null); }
    }
}
