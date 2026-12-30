package legacybridge.backend;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

/** A blockstate's "custom" values and textures reach the model a mod's loader makes. */
class LoaderModelValuesTest {
    @Test
    void valuesAreGivenAsForgeDid() {
        var entry = com.google.gson.JsonParser.parseString("{\"model\":\"a:eval\",\"custom\":{\"expr\":\"x:=1\",\"n\":2},\"textures\":{\"all\":\"a:blocks/b\"}}").getAsJsonObject();
        String look = LegacyLooks.CUSTOM + "a:models/eval" + LegacyModelFixes.given(entry) + LegacyLooks.TURN + 90;
        assertEquals("\"x:=1\"", LegacyModelFixes.given(look, "custom").get("expr"), "a custom value stays JSON text, quotes and all");
        assertEquals("2", LegacyModelFixes.given(look, "custom").get("n"));
        assertEquals("a:blocks/b", LegacyModelFixes.given(look, "textures").get("all"));
        assertEquals(LegacyModelFixes.given(entry), LegacyModelFixes.given(entry.deepCopy()), "equal values share one model");
        assertTrue(LegacyModelFixes.given(LegacyLooks.CUSTOM + "a:models/eval" + LegacyLooks.TURN + 90, "custom").isEmpty());
        assertEquals("", LegacyModelFixes.given(new com.google.gson.JsonObject()));
    }
}
