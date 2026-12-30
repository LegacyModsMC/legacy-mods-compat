package legacybridge.facade;

import static org.junit.jupiter.api.Assertions.assertTrue;

import legacybridge.v1122.net.minecraft.util.ResourceLocation;
import legacybridge.v1122.net.minecraft.world.storage.loot.LootTableManager;
import org.junit.jupiter.api.Test;

class LootAdditionsTest {
    /** The game rolls vanilla's own contents: what the bridge adds on top of them must be the mods' only. */
    @Test void nothingIsAddedToAVanillaTableOfItsOwn() {
        var tables = new LootTableManager();
        for (String path : new String[] {"entities/slime", "chests/simple_dungeon"}) {
            var additions = tables.legacyBridgeAdditions(new ResourceLocation("minecraft", path));
            for (int i = 0; i < 50; i++) assertTrue(additions.legacyBridgeGenerate(new java.util.Random(i), true, 3).isEmpty(), path);
        }
    }
}
