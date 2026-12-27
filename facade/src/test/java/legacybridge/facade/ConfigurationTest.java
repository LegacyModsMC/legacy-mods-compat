package legacybridge.facade;

import legacybridge.v1122.net.minecraftforge.common.config.ConfigCategory;
import legacybridge.v1122.net.minecraftforge.common.config.ConfigElement;
import legacybridge.v1122.net.minecraftforge.common.config.Configuration;
import legacybridge.v1122.net.minecraftforge.common.config.Property;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ConfigurationTest {
    @TempDir Path dir;

    @Test
    void newFileGetsDefaultsAndRoundTrips() throws Exception {
        File f = dir.resolve("sub/mod.cfg").toFile();
        Configuration c = new Configuration(f);
        Property flag = c.get("General", "someFlag", true);
        flag.setComment("Turns the thing on");
        assertEquals(7, c.get("general", "count", 7).getInt(0));
        assertTrue(c.hasChanged());
        c.save();
        assertFalse(c.hasChanged());

        String text = Files.readString(f.toPath());
        assertTrue(text.contains("general {"), text);
        assertTrue(text.contains("# Turns the thing on"), text);
        assertTrue(text.contains("B:someFlag=true"), text);
        assertTrue(text.contains("I:count=7"), text);

        Configuration again = new Configuration(f);
        assertTrue(again.get("general", "someFlag", false).getBoolean(false), "file value beats default");
        again.get("general", "someFlag", false).setComment("Turns the thing on");
        assertEquals(7, again.get("general", "count", 1).getInt(1));
        assertFalse(again.hasChanged(), "re-reading an unchanged file changes nothing");
    }

    /** A file as Forge 1.12.2 wrote it, including nesting, quoting, a list and the version marker. */
    @Test
    void readsExisting1122File() throws Exception {
        File f = dir.resolve("ic2.cfg").toFile();
        Files.writeString(f.toPath(), """
                # Configuration file
                ~CONFIG_VERSION: 1

                general {
                    # Enable it
                    B:enabled=false
                    I:"odd key!"=42

                    inner {
                        I:depth=3
                    }

                    S:names <
                        a
                        b
                     >
                }
                """);
        Configuration c = new Configuration(f);
        assertFalse(c.get("general", "enabled", true).getBoolean(true));
        assertEquals(42, c.get("general", "odd key!", 0).getInt(0));
        assertEquals(3, c.get("general.inner", "depth", 0).getInt(0));
        assertFalse(c.hasChanged());
        c.save();
        String text = Files.readString(f.toPath());
        assertTrue(text.contains("I:\"odd key!\"=42"), text);
        assertTrue(text.contains("\n    inner {\n"), text);
        assertTrue(text.contains("    S:names <") && text.contains("        b"), "list kept verbatim:\n" + text);
        assertEquals(3, new Configuration(f).get("general.inner", "depth", 0).getInt(0));
    }

    @Test
    void wrongTypeOrGarbageFallsBackToDefault() throws Exception {
        File f = dir.resolve("x.cfg").toFile();
        Files.writeString(f.toPath(), "general {\n    I:flag=1\n    B:b=maybe\n}\n");
        Configuration c = new Configuration(f);
        assertTrue(c.get("general", "flag", true).getBoolean(false), "I: entry replaced by a boolean default");
        assertTrue(c.get("general", "b", true).getBoolean(true), "unparseable boolean -> default");
    }

    @Test
    void listsRoundTrip() throws Exception {
        File f = dir.resolve("lists.cfg").toFile();
        Configuration c = new Configuration(f);
        Property names = c.get("general", "names", new String[] {"a", "b # not a comment", "c>d"}, "Names");
        Property ints = c.get("general", "ints", new int[] {1, 2, 3}, "Ints", 0, 10);
        Property doubles = c.get("general", "doubles", new double[] {0.5, 1.5});
        Property bools = c.get("general", "bools", new boolean[] {true, false});
        assertTrue(names.isList() && ints.isIntList() && doubles.isDoubleList() && bools.isBooleanList());
        assertTrue(ints.isDefault());
        ints.set(new int[] {4, 5});
        assertFalse(ints.isDefault());
        c.save();

        String nl = System.lineSeparator();
        String text = Files.readString(f.toPath());
        assertTrue(text.contains("    I:ints <" + nl + "        4" + nl + "        5" + nl + "     >"), text);

        Configuration again = new Configuration(f);
        assertArrayEquals(new String[] {"a", "b # not a comment", "c>d"}, again.get("general", "names", new String[0]).getStringList());
        assertArrayEquals(new int[] {4, 5}, again.get("general", "ints", new int[] {1}).getIntList());
        assertArrayEquals(new double[] {0.5, 1.5}, again.get("general", "doubles", new double[0]).getDoubleList());
        assertArrayEquals(new boolean[] {true, false}, again.get("general", "bools", new boolean[0]).getBooleanList());
        assertFalse(again.hasChanged());
        Property wrongKind = again.get("general", "names", new int[] {9});
        assertArrayEquals(new int[] {9}, wrongKind.getIntList(), "a list that isn't all ints is reset to the default");
    }

    @Test
    void doublesAndStringsWithValidValues() throws Exception {
        File f = dir.resolve("d.cfg").toFile();
        Files.writeString(f.toPath(), "general {\n    D:speed=2.5\n    D:junk=fast\n    S:mode=on\n    S:big=123456789012\n}\n");
        Configuration c = new Configuration(f);
        Property speed = c.get("general", "speed", 1.0, "Speed", 0, 10);
        assertEquals(2.5, speed.getDouble(), 0);
        assertEquals("0.0", speed.getMinValue());
        assertEquals(Property.Type.DOUBLE, speed.getType());
        assertEquals(1.0, c.get("general", "junk", 1.0).getDouble(), 0, "garbage double -> default");
        Property mode = c.get("general", "mode", "off", "Mode", new String[] {"on", "off"});
        assertEquals("on", mode.getString());
        assertArrayEquals(new String[] {"on", "off"}, mode.getValidValues());
        assertEquals("off", mode.getDefault());
        assertEquals(1.5f, c.getFloat("ratio", "general", 1.5f, 0f, 2f, "Ratio"), 0);
        assertTrue(c.getCategory("general").get("ratio").getComment().endsWith("[range: 0.0 ~ 2.0, default: 1.5]"));
        assertEquals(5, c.getInt("count", "general", 9, 0, 5, "Count"), "clamped to the range");
        assertEquals("x", c.getString("str", "general", "x", "Str"));
        assertEquals(123456789012L, c.get("general", "big", "0").getLong());
    }

    @Test
    void categoriesCommentsAndNesting() throws Exception {
        File f = dir.resolve("cat.cfg").toFile();
        Configuration c = new Configuration(f, "3");
        c.setCategoryComment("general", "All the things\nsecond line");
        c.setCategoryRequiresMcRestart("general", true);
        c.get("general.inner.deep", "x", 1);
        ConfigCategory deep = c.getCategory("general.inner.deep");
        assertEquals("deep", deep.getName());
        assertEquals("general.inner.deep", deep.getQualifiedName());
        assertTrue(deep.isChild());
        assertEquals("general", deep.getFirstParent().getName());
        assertEquals(List.of("general", "general.inner", "general.inner.deep"), List.copyOf(c.getCategoryNames()));
        assertTrue(c.getCategory("general").requiresMcRestart());
        assertEquals("general.inner", c.getCategory("general.inner").getLanguagekey());
        c.save();
        String nl = System.lineSeparator();
        String text = Files.readString(f.toPath());
        assertTrue(text.contains("~CONFIG_VERSION: 3"), text);
        assertTrue(text.contains("# All the things" + nl + "# second line"), text);
        assertTrue(text.contains("        deep {"), text);

        Configuration again = new Configuration(f, "4");
        assertEquals("3", again.getLoadedConfigVersion());
        assertEquals("4", again.getDefinedConfigVersion());
        assertTrue(again.hasKey("general.inner.deep", "x"));
        assertEquals(1, again.getCategory("general.inner").getChildren().size());
        assertEquals(1, new ConfigElement(again.getCategory("general")).getChildElements().size(), "the child category");
        again.removeCategory(again.getCategory("general.inner"));
        assertFalse(again.hasCategory("general.inner.deep"));
        assertTrue(again.getCategory("general").getChildren().isEmpty());
        assertTrue(again.hasChanged());
    }

    @Test
    void renameAndMoveProperty() {
        Configuration c = new Configuration(dir.resolve("r.cfg").toFile());
        c.get("general", "old", 5).setComment("kept");
        assertTrue(c.renameProperty("general", "old", "new"));
        assertFalse(c.hasKey("general", "old"));
        assertEquals("kept", c.getCategory("general").get("new").getComment());
        assertEquals(5, c.get("general", "new", 0).getInt());
        assertTrue(c.moveProperty("general", "new", "other"));
        assertFalse(c.hasKey("general", "new"));
        assertEquals(5, c.getCategory("other").get("new").getInt());
        assertFalse(c.moveProperty("general", "missing", "other"));
        assertFalse(c.renameProperty("nope", "a", "b"));
    }

    @Test
    void propertyOrderAndDefaults() {
        Configuration c = new Configuration(dir.resolve("o.cfg").toFile());
        c.get("general", "b", 1);
        c.get("general", "a", 2);
        assertEquals(List.of("a", "b"), c.getCategory("general").getPropertyOrder(), "sorted by key, as Forge's TreeMap");
        c.setCategoryPropertyOrder("general", new java.util.ArrayList<>(List.of("b")));
        assertEquals(List.of("b", "a"), c.getCategory("general").getPropertyOrder());
        Property p = c.get("general", "a", 2);
        p.set(7);
        assertFalse(p.isDefault());
        p.setToDefault();
        assertEquals(2, p.getInt());
        assertTrue(p.isDefault());
    }

    /** Shaped like BuildCraft 8's main.cfg as Forge 1.12.2 wrote it: category banners, quoted keys, nested lists. */
    @Test
    void readsBuildCraftStyleConfig() throws Exception {
        File f = dir.resolve("main.cfg").toFile();
        Files.writeString(f.toPath(), """
                # Configuration file

                ##########################################################################################################
                # display
                #--------------------------------------------------------------------------------------------------------#
                # Display settings
                ##########################################################################################################

                display {
                    # Should all BC items be hidden?
                    B:hideFluidNumbers=false
                    D:itemLifespan=60.0
                    S:powerUnit=mj
                }


                general {
                    S:chunkLoadLevel=self_tiles
                    I:markerMaxDistance=64

                    # Old option
                    S:"pumpsConsumeWater?"=false

                    S:fuelOilMultipliers <
                        1.0
                        2.0
                     >
                }


                worldgen {
                    I:oilWellGenerationRate=10

                    excludedbiomes {
                        S:biomes <
                            minecraft:hell
                            minecraft:sky
                         >
                    }

                }


                """);
        Configuration c = new Configuration(f);
        assertEquals(List.of("display", "general", "worldgen", "worldgen.excludedbiomes"), List.copyOf(c.getCategoryNames()));
        assertEquals("mj", c.get("display", "powerUnit", "rf", "unit", new String[] {"mj", "rf"}).getString());
        assertEquals(60.0, c.get("display", "itemLifespan", 10.0).getDouble(), 0);
        assertEquals(64, c.get("general", "markerMaxDistance", 32).getInt());
        assertEquals("false", c.getCategory("general").get("pumpsConsumeWater?").getString());
        assertArrayEquals(new String[] {"1.0", "2.0"}, c.get("general", "fuelOilMultipliers", new String[0]).getStringList());
        Property biomes = c.getCategory("worldgen.excludedbiomes").get("biomes");
        assertArrayEquals(new String[] {"minecraft:hell", "minecraft:sky"}, biomes.getStringList());
        assertTrue(biomes.wasRead());
        assertFalse(c.hasChanged());
        c.save();
        Configuration again = new Configuration(f);
        assertArrayEquals(new String[] {"minecraft:hell", "minecraft:sky"}, again.getCategory("worldgen.excludedbiomes").get("biomes").getStringList());
        assertEquals("false", again.getCategory("general").get("pumpsConsumeWater?").getString());
    }

    @Test
    void corruptFileIsRenamedAndReplaced() throws Exception {
        File f = dir.resolve("bad.cfg").toFile();
        Files.writeString(f.toPath(), "general {\n    I:x=1\n}\n}\n");
        Configuration c = new Configuration(f);
        assertEquals(4, c.get("general", "x", 4).getInt());
        assertEquals(1, dir.toFile().list((d, n) -> n.startsWith("bad.cfg_") && n.endsWith(".errored")).length);
    }
}
