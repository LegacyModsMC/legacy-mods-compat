package legacybridge.backend;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/** Real model paths from IC2 2.8.222 and CompactSolars 5.0.18. */
class LegacyNamesTest {
    static final List<String> ENTRIES = List.of(
            "assets/ic2/models/block/resource/copper_ore.json",
            "assets/ic2/models/block/resource/rubber_sapling.json",
            "assets/ic2/models/block/cf/wall_black.json",
            "assets/ic2/models/item/resource/ingot/alloy.json",
            "assets/ic2/models/item/armor/nano_boots.json",
            "assets/ic2/textures/blocks/resource/copper_ore.png",
            "assets/compactsolars/models/block/low_voltage.json",
            "assets/gravisuite/models/item/advanced_drill.json");

    @Test
    void aRawKeyIsShownAsWords() {
        assertEquals("Glob Oil", LegacyNames.readable("item.globOil"));
        assertEquals("Mymod Copper Wire", LegacyNames.readable("tile.mymod:copper_wire.name"));
        assertEquals("Oil Bucket", LegacyNames.readable("Oil Bucket"));
    }

    @Test
    void findsModelsByTheMods1122Names() {
        assertEquals("ic2:block/resource/copper_ore", LegacyNames.model(ENTRIES, "ic2", "ic2.resource.copper_ore", "resource", true));
        assertEquals("ic2:block/resource/rubber_sapling", LegacyNames.model(ENTRIES, "ic2", "ic2.sapling.rubber", "sapling", true));
        assertEquals("ic2:block/cf/wall_black", LegacyNames.model(ENTRIES, "ic2", "ic2.wall.black", "wall", true));
        assertEquals("ic2:item/resource/ingot/alloy", LegacyNames.model(ENTRIES, "ic2", "ic2.ingot.alloy", "ingot", false));
        assertEquals("ic2:item/armor/nano_boots", LegacyNames.model(ENTRIES, "ic2", "ic2.nano_boots", "nano_boots", false));
        assertEquals("compactsolars:block/low_voltage",
                LegacyNames.model(ENTRIES, "compactsolars", "tile.compactsolars:low_voltage_block", "compact_solar_block", true));
        assertEquals("gravisuite:item/advanced_drill", LegacyNames.model(ENTRIES, "gravisuite", "gravisuite.advancedDrill", "advanceddrill", false));
        assertNull(LegacyNames.model(ENTRIES, "ic2", "ic2.te.macerator", "te", true));
        assertNull(LegacyNames.model(ENTRIES, "ic2", null, "nothing", false));
    }

    @Test
    void langKeyForms() {
        assertEquals("ic2.foo", LegacyNames.strip("item.ic2.foo.name"));
        assertTrue(LegacyNames.keyForms("ic2.resource.copper_ore").contains("resource.copper_ore")); // IC2's lang_ic2 keys
        assertTrue(LegacyNames.keyForms("tile.compactsolars:low_voltage_block").contains("tile.compactsolars:low_voltage_block.name"));
        assertTrue(LegacyNames.keyForms(null).isEmpty());
    }

    @Test
    void machineFacesFromTextureNames() {
        var entries = List.of(
                "assets/ic2/textures/blocks/machine/processing/basic/macerator_front.png",
                "assets/ic2/textures/blocks/machine/processing/basic/macerator_front_active.png",
                "assets/ic2/textures/blocks/machine/processing/basic/macerator_leftrightback.png",
                "assets/ic2/textures/blocks/machine/processing/basic/macerator_top.png",
                "assets/ic2/textures/blocks/machine/processing/basic/macerator_bottom.png",
                "ic2/profiles/classic/ic2/textures/blocks/machine/processing/basic/macerator_front.png");
        var f = LegacyNames.faces(entries, "ic2", "macerator");
        assertEquals("ic2:blocks/machine/processing/basic/macerator_front", f.get("front"));
        assertEquals("ic2:blocks/machine/processing/basic/macerator_leftrightback", f.get("side"));
        assertEquals("ic2:blocks/machine/processing/basic/macerator_bottom", f.get("bottom"));
        assertNull(LegacyNames.faces(entries, "ic2", "compressor"));
        var fluid = LegacyNames.faces(List.of("assets/ic2/textures/blocks/fluid/steam_still.png", "assets/ic2/textures/blocks/fluid/steam_flow.png"), "ic2", "steam");
        assertEquals("ic2:blocks/fluid/steam_still", fluid.get("top"));     // a fluid block: still texture on every face
        assertEquals("ic2:blocks/fluid/steam_still", fluid.get("front"));
    }

    @Test
    void singleTextureFallback() {
        var entries = List.of("assets/ic2/textures/blocks/fence_iron.png", "assets/ic2/textures/blocks/explosive/dynamite.png",
                "assets/ic2/textures/blocks/explosive/dynamite_remote.png");
        assertEquals("ic2:blocks/fence_iron", LegacyNames.texture(entries, "ic2", "ic2.fence.iron", "fence"));
        assertEquals("ic2:blocks/explosive/dynamite", LegacyNames.texture(entries, "ic2", "ic2.dynamite", "dynamite"));
        assertNull(LegacyNames.texture(entries, "ic2", "ic2.leaves.rubber", "leaves"));
    }
}
