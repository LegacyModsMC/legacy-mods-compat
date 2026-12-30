package legacybridge.facade;

import static org.junit.jupiter.api.Assertions.*;

import legacybridge.v1122.net.minecraft.util.text.ITextComponent;
import legacybridge.v1122.net.minecraft.util.text.TextComponentString;
import legacybridge.v1122.net.minecraft.util.text.TextFormatting;
import legacybridge.v1122.net.minecraft.world.storage.MapStorage;
import org.junit.jupiter.api.Test;

/** What mods save: text as JSON, and numbers for their own files. */
class TextJsonTest {
    @Test void thereAndBack() {
        ITextComponent t = new TextComponentString("grave of ").func_150257_a(new TextComponentString("Alex"));
        t.func_150256_b().func_150238_a(TextFormatting.RED);
        String json = ITextComponent.Serializer.func_150696_a(t);
        assertEquals("{\"text\":\"grave of \",\"color\":\"red\",\"extra\":[{\"text\":\"Alex\"}]}", json);
        assertEquals(json, ITextComponent.Serializer.func_150696_a(ITextComponent.Serializer.func_150699_a(json)));
        assertEquals("a", ITextComponent.Serializer.func_150699_a("\"a\"").func_150260_c());
    }
    @Test void idsCountUp() {
        var s = new MapStorage((java.nio.file.Path) null);
        assertEquals(0, s.func_75743_a("map"));
        assertEquals(1, s.func_75743_a("map"));
        assertEquals(0, s.func_75743_a("height"));
    }
}
