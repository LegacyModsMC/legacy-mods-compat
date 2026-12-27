package legacybridge.backend;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

/** Sprite names mods register at stitch time (BuildCraft's lasers and pipes) -> their png and whether the atlas needs a single-file source for it. */
class SpriteNamesTest {
    @Test void laserAndPipeSpritesAreSingleFilesOutsideTheAtlasFolders() {
        assertEquals("assets/buildcraftcore/textures/lasers/power_low.png", LegacyModelFixes.spriteFile("buildcraftcore:lasers/power_low"));
        assertTrue(LegacyModelFixes.outsideAtlasFolders("buildcraftcore:lasers/power_low"));
        assertTrue(LegacyModelFixes.outsideAtlasFolders("buildcrafttransport:pipes/diamond_rf_m32"));
    }

    @Test void blocksAndItemsFoldersComeWithTheAtlasDirectories() {
        assertFalse(LegacyModelFixes.outsideAtlasFolders("ic2:blocks/machine"));
        assertFalse(LegacyModelFixes.outsideAtlasFolders("ic2:items/tool/wrench"));
    }
}
