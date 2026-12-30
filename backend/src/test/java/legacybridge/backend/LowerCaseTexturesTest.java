package legacybridge.backend;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

/** GraviSuite 3.1.1 names textures in upper case (invalid in 26.3); the generated pack fixes them. */
class LowerCaseTexturesTest {
    @Test
    void graviSuiteModelsGetLowerCaseTextures(@TempDir Path out) throws Exception {
        Path jar = Path.of(System.getProperty("legacybridge.modsDir", "."), "Gravitation Suite-3.1.1.jar");
        assumeTrue(Files.exists(jar), "no GraviSuite jar");
        int fixed = LegacyModelFixes.lowerCaseTextures(out, List.of(jar.toString()));
        assertTrue(fixed > 0);
        String model = Files.readString(out.resolve("assets/gravisuite/models/item/advanced_drill.json"));
        assertTrue(model.contains("gravisuite:items/advanceddrill"), model);
        // 1.12.2 lower-cased resource paths itself, so GraviSuite's files are already lower case: only the models needed fixing
        assertFalse(Files.exists(out.resolve("assets/gravisuite/textures/items/advanceddrill.png")));
    }

    @Test
    void thaumcraftObjModelsUseNeoForgesObjLoader() throws Exception {
        Path jar = Path.of(System.getProperty("legacybridge.modsDir", "."), "Thaumcraft-1.12.2-6.1.BETA26.jar");
        assumeTrue(Files.exists(jar), "no Thaumcraft jar");
        String mtl;
        try (var z = new java.util.zip.ZipFile(jar.toFile())) { mtl = new String(z.getInputStream(z.getEntry("assets/thaumcraft/models/item/scanner.mtl")).readAllBytes()); }
        // the thaumometer's blockstate: "model": "thaumcraft:scanner.obj", "textures": {"#body": ..., "#pane": ...}, "custom": {"flip-v": true}
        String id = LegacyModelFixes.objModel("thaumcraft", "models/item/scanner.obj", mtl, java.util.Map.of("#pane", "thaumcraft:items/scanscreen"), true);
        Object json = ((java.util.Map<?, ?>) LegacyModelFixes.TEXTURED).get(id);
        String model = String.valueOf(json); // checked as text: Gson isn't on the test classpath
        assertTrue(model.contains("\"loader\":\"neoforge:obj\"") && model.contains("thaumcraft:models/item/scanner.obj") && model.contains("\"flip_v\":true"), model);
        assertTrue(model.contains("\"body\":\"thaumcraft:items/scanner\"") && model.contains("\"pane\":\"thaumcraft:items/scanscreen\""), model);
        assertTrue(LegacyModelFixes.OBJ_MATERIALS.values().stream().anyMatch(m -> m.contains("map_Kd #body") && !m.contains("map_Kd thaumcraft")));
    }

    @Test
    void texturesOutsideBlocksAndItemsFolders() throws Exception {
        Path jar = Path.of(System.getProperty("legacybridge.modsDir", "."), "buildcraft-all-8.0.0.jar");
        assumeTrue(Files.exists(jar), "no BuildCraft jar");
        var found = LegacyModelFixes.otherFolderTextures(List.of(jar.toString()));
        assertTrue(found.contains("buildcraftbuilders:addons/filler_planner"), found.toString());
        assertTrue(found.stream().noneMatch(t -> t.contains(":blocks/") || t.contains(":items/")), found.toString());
    }

    @Test
    void faceUvsOutsideTheTextureMoveInside() {
        String out = LegacyModelFixes.fixOverflowingUvsJson("{\"elements\":[{\"from\":[3,16,3],\"to\":[13,17,13],\"faces\":{\"up\":{\"texture\":\"#t\"},\"south\":{\"texture\":\"#t\"},\"north\":{\"texture\":\"#t\",\"uv\":[0,-1,1,0]}}}]}");
        assertTrue(out.contains("\"uv\":[3.0,15.0,13.0,16.0]"), out);
        assertTrue(out.contains("\"uv\":[0,-1,1,0]"), out); // explicit uv left alone
        assertTrue(out.indexOf("\"uv\"") == out.lastIndexOf("\"uv\"") || out.split("\"uv\"").length == 3, out); // up unchanged: 2 uvs only
        assertEquals(null, LegacyModelFixes.fixOverflowingUvsJson("{\"elements\":[{\"from\":[0,0,0],\"to\":[\"4 + progress_size\",1,1],\"faces\":{\"up\":{}}}]}"));
        assertEquals(null, LegacyModelFixes.fixOverflowingUvsJson("{\"elements\":[{\"from\":[0,0,0],\"to\":[16,16,16],\"faces\":{\"up\":{}}}]}"));
    }

    @Test
    void vanillaTexturePathsGetTodaysNames() {
        assertEquals("textures/block/sponge.png", LegacyModelFixes.vanillaTexturePath("textures/blocks/sponge.png"));
        assertEquals("textures/block/oak_planks.png", LegacyModelFixes.vanillaTexturePath("textures/blocks/planks_oak.png"));
        assertEquals("textures/item/apple.png", LegacyModelFixes.vanillaTexturePath("textures/items/apple.png"));
        assertEquals("textures/gui/icons.png", LegacyModelFixes.vanillaTexturePath("textures/gui/icons.png"));
        assertEquals("models/block/x.json", LegacyModelFixes.vanillaTexturePath("models/block/x.json"));
    }

    @Test
    void vanillaTexturesGetTodaysNames() {
        assertEquals("minecraft:item/golden_sword", LegacyModelFixes.vanillaTexture("minecraft:items/gold_sword"));
        for (String t : LegacyModelFixes.texturesToday()) assertTrue(net.minecraft.world.level.Level.class.getResource("/assets/minecraft/textures/" + t + ".png") != null, t + " is no texture today");
        assertEquals("minecraft:block/oak_planks", LegacyModelFixes.vanillaTexture("minecraft:blocks/planks_oak"));
        assertEquals("minecraft:block/oak_planks", LegacyModelFixes.vanillaTexture("blocks/planks_oak"));
        assertEquals("minecraft:block/oak_planks", LegacyModelFixes.vanillaTexture("minecraft:block/planks_oak"));
        assertEquals("minecraft:block/furnace_top", LegacyModelFixes.vanillaTexture("minecraft:blocks/furnace_top"));
        assertEquals("minecraft:item/apple", LegacyModelFixes.vanillaTexture("minecraft:items/apple"));
        assertEquals("thaumcraft:blocks/planks_oak", LegacyModelFixes.vanillaTexture("thaumcraft:blocks/planks_oak"));
        assertEquals("#all", LegacyModelFixes.vanillaTexture("#all"));
    }

    @Test
    void forgeBlockstateModels() throws Exception {
        Path jar = Path.of(System.getProperty("legacybridge.modsDir", "."), "industrialcraft-2-2.8.222-ex112.jar");
        assumeTrue(Files.exists(jar), "no IC2 jar");
        String leaves;
        try (var z = new java.util.zip.ZipFile(jar.toFile())) {
            leaves = new String(z.getInputStream(z.getEntry("assets/ic2/blockstates/leaves.json")).readAllBytes());
        }
        assertEquals("minecraft:block/birch_leaves", LegacyModelFixes.blockstateModel(leaves, "rubber"));
        assertEquals("ic2:block/resource/copper_ore",
                LegacyModelFixes.blockstateModel("{\"variants\":{\"type\":{\"copper_ore\":{\"model\":\"ic2:resource/copper_ore\"}}}}", "copper_ore"));
        assertNull(LegacyModelFixes.blockstateModel("not json", "x"));
        assertEquals("minecraft:block/grass_block", LegacyModelFixes.blockstateModel("{\"variants\":{\"normal\":{\"model\":\"grass\"}}}", "normal")); // renamed in 26.3
        // a registered model location's variant (D20): vanilla exact key, Forge per property, texture-only -> null
        assertEquals("minecraft:block/stone", LegacyModelFixes.variantModel("{\"variants\":{\"inventory\":[{\"model\":\"stone\"}]}}", "inventory"));
        String forge = "{\"forge_marker\":1,\"variants\":{\"type\":{\"generator\":{\"model\":\"ic2:generator/electric/generator\"},\"other\":{\"textures\":{\"all\":\"x\"}}},\"facing\":{\"north\":{}}}}";
        assertEquals("ic2:block/generator/electric/generator", LegacyModelFixes.variantModel(forge, "facing=north,type=generator"));
        assertNull(LegacyModelFixes.variantModel(forge, "type=other"));
        // ProjectE's relay: the model and textures only in "defaults", the item's "inventory" variant empty
        String relay = "{\"forge_marker\":1,\"defaults\":{\"model\":\"projecte:orientable_horizontal\",\"textures\":{\"top\":\"projecte:blocks/relays/top_1\"}},\"variants\":{\"facing\":{\"north\":{}},\"inventory\":[{}]}}";
        assertNotNull(LegacyModelFixes.variantModel(relay, "inventory"));
        // Forge combines properties: the model from one, the rotation from another
        Object e = LegacyModelFixes.class.getDeclaredMethod("variantEntry", String.class, String.class).invoke(null, "{\"forge_marker\":1,\"defaults\":{\"model\":\"ic2:base\"},\"variants\":{\"facing\":{\"east\":{\"y\":90}},\"type\":{\"a\":{}}}}", "facing=east,type=a");
        assertEquals("{\"model\":\"ic2:block/base\",\"y\":90}", e.toString()); // checked as text: Gson isn't on the test classpath
        // Forge's blockstate "transform" -> model display (ProjectE's alchemical chest: "forge:default-block" -> gui 30/225/0 at 0.625, hand 0.4)
        var entry = LegacyModelFixes.class.getDeclaredMethod("variantEntry", String.class, String.class);
        String chest = entry.invoke(null, "{\"forge_marker\":1,\"defaults\":{\"transform\":\"forge:default-block\"},\"variants\":{\"inventory\":[{\"model\":\"minecraft:cube_all\"}]}}", "inventory").toString();
        assertTrue(chest.contains("legacybridge:block/forge_state/"), chest); // the model now carries a display block
        String models = LegacyModelFixes.class.getDeclaredField("TEXTURED").get(null).toString();
        assertTrue(models.contains("\"gui\":{\"rotation\":[30.0,225.0,0.0],\"translation\":[0.0,0.0,0.0],\"scale\":[0.625,0.625,0.625]}"), models);
        assertTrue(models.contains("\"firstperson_righthand\":{\"rotation\":[0.0,45.0,0.0],\"translation\":[0.0,0.0,0.0],\"scale\":[0.4,0.4,0.4]}"), models);
        // no transform, no wrapper model
        assertEquals("{\"model\":\"minecraft:block/cube_all\"}", entry.invoke(null, "{\"variants\":{\"inventory\":[{\"model\":\"minecraft:cube_all\"}]}}", "inventory").toString().replace("block/block/", "block/"));
    }
}
