package legacybridge.backend;

import static org.junit.jupiter.api.Assertions.*;

import java.util.List;
import org.junit.jupiter.api.Test;

/** i121: a code-drawn block's break particle comes from its Forge blockstate's textures, "particle" first. */
class ParticleTexturesTest {
    @Test void particleComesFirstThenTheRestInOrder() {
        // ProjectE's alchemical chest: a "dummy" model, the particle given beside it
        String chest = "{\"forge_marker\":1,\"defaults\":{\"textures\":{\"particle\":\"projecte:blocks/alchemy_chest\"}},"
                + "\"variants\":{\"inventory\":[{\"model\":\"projecte:base_chest\",\"textures\":{\"chest\":\"projecte:blocks/other\",\"#ref\":\"#chest\"}}]}}";
        assertEquals(List.of("projecte:blocks/alchemy_chest", "projecte:blocks/other"), LegacyModelFixes.blockstateTextures(chest));
    }

    @Test void noTexturesOrBadJsonGiveNothing() {
        assertEquals(List.of(), LegacyModelFixes.blockstateTextures(null));
        assertEquals(List.of(), LegacyModelFixes.blockstateTextures("not json {"));
        assertEquals(List.of(), LegacyModelFixes.blockstateTextures("{\"variants\":{\"normal\":{\"model\":\"x:y\"}}}"));
    }
}
