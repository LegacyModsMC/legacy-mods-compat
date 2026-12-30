package legacybridge.backend;

import static org.junit.jupiter.api.Assertions.*;

import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class LoaderLookTest {
    /** The looks whose loader textures get stitched are read off the written JSON; a blockstate's file names the stand-in model. */
    @Test void writtenLooksAreRemembered(@TempDir Path dir) throws Exception {
        LegacyClientAssets.WRITTEN_LOOKS.clear();
        var json = new com.google.gson.JsonObject();
        json.addProperty("model", LegacyLooks.CUSTOM + "lp:power_junction#active=false");
        LegacyClientAssets.write(dir.resolve("blockstates/a.json"), json);
        assertEquals(java.util.List.of("lp:power_junction#active=false"), LegacyClientAssets.WRITTEN_LOOKS.stream().map(LegacyLooks::location).toList());
        assertTrue(Files.readString(dir.resolve("blockstates/a.json")).contains("legacybridge:block/code_model"));
    }

    /** handlePerspective turns the model about its centre, so the centre stays put under a rotation; no matrix, no transform. */
    @Test void perspectiveTurnsAboutTheCentre() {
        var context = net.minecraft.world.item.ItemDisplayContext.GUI;
        var turn = new legacybridge.v1122.net.minecraft.client.renderer.block.model.ItemTransformVec3f(
                new legacybridge.v1122.org.lwjgl.util.vector.Vector3f(0, 90, 0), new legacybridge.v1122.org.lwjgl.util.vector.Vector3f(0, 0, 0), new legacybridge.v1122.org.lwjgl.util.vector.Vector3f(1, 1, 1));
        var by = LegacyItemModel.byPerspective(org.apache.commons.lang3.tuple.Pair.of(null, new legacybridge.v1122.net.minecraftforge.common.model.TRSRTransformation(turn).getMatrix()), context);
        assertTrue(by.transformPosition(new org.joml.Vector3f(0.5F)).equals(new org.joml.Vector3f(0.5F), 1e-5F));
        assertFalse(by.transformPosition(new org.joml.Vector3f(1, 0.5F, 0.5F)).equals(new org.joml.Vector3f(1, 0.5F, 0.5F), 1e-5F));
        assertNull(LegacyItemModel.byPerspective(org.apache.commons.lang3.tuple.Pair.of(null, null), context));
    }

    /** Blending with a corner short of opaque is drawn see-through; an opaque one, or one without blending, stays as before. */
    @Test void onlyBlendedFaintQuadsAreSeeThrough() {
        assertTrue(LegacyTesr.seeThrough(quad(0x50FFFFFF, true)));
        assertFalse(LegacyTesr.seeThrough(quad(0x50FFFFFF, false)));
        assertFalse(LegacyTesr.seeThrough(quad(0xFFFFFFFF, true)));
    }

    private static legacybridge.facade.client.LegacyWorldRender.Quad quad(int argb, boolean blend) {
        return new legacybridge.facade.client.LegacyWorldRender.Quad("a", new float[12], new float[8], 0, 1, 0, argb, null, -1, blend, false, false, false, true);
    }
}
