package legacybridge.facade;

import legacybridge.v1122.net.minecraftforge.common.config.Config;
import legacybridge.v1122.net.minecraftforge.common.config.ConfigManager;
import legacybridge.v1122.net.minecraftforge.common.config.Configuration;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

/** @Config classes: defaults written, the player's edits read, the mod's own changes saved, nonsense in the file ignored. */
class ConfigManagerTest {
    @TempDir Path dir;

    public enum Mode { FAST, SLOW }

    @Config(modid = "m")
    public static class Settings {
        @Config.Comment({"how many", "per hour"}) @Config.RangeInt(min = 1, max = 9) public static int count = 3;
        @Config.Name("Pretty Name") public static double rate = 0.5;
        public static float broken = 1.5F;
        public static Mode mode = Mode.FAST;
        public static String[] names = {"a", "b"};
        public static final Inner INNER = new Inner();
        @Config.Ignore public static int ignored = 1;
        static int hidden = 1;
        public static class Inner { public boolean on = true; }
    }

    @Test
    void editsReachTheFieldsAndChangesReachTheFile() throws Exception {
        Path f = dir.resolve("m.cfg");
        Configuration cfg = new Configuration(f.toFile());
        ConfigManager.legacyBridgeSync(cfg, Settings.class, true);
        cfg.save();
        String text = Files.readString(f);
        for (String s : new String[] {"general {", "# how many", "# Max: 9", "I:count=3", "D:\"Pretty Name\"=0.5", "S:mode=FAST", "inner {", "B:on=true"}) assertTrue(text.contains(s), s + " in " + text);
        assertFalse(text.contains("ignored") || text.contains("hidden"), text);

        Files.writeString(f, text.replace("count=3", "count=7").replace("=0.5", "=0.25").replace("broken=1.5", "broken=lots").replace("mode=FAST", "mode=SLOW").replace("on=true", "on=false").replaceFirst("(?m)^ *b$", "        c\n        d"));
        cfg = new Configuration(f.toFile());
        ConfigManager.legacyBridgeSync(cfg, Settings.class, true);
        assertEquals(7, Settings.count);
        assertEquals(0.25, Settings.rate);
        assertEquals(1.5F, Settings.broken, "nonsense in the file leaves the default");
        assertEquals(Mode.SLOW, Settings.mode);
        assertFalse(Settings.INNER.on);
        assertArrayEquals(new String[] {"a", "c", "d"}, Settings.names);

        Settings.count = 5;
        ConfigManager.legacyBridgeSync(cfg, Settings.class, false);
        assertTrue(cfg.hasChanged());
        cfg.save();
        assertTrue(Files.readString(f).contains("I:count=5"));
    }
}
