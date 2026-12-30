package legacybridge.facade;

import static org.junit.jupiter.api.Assertions.assertNotNull;

import legacybridge.v1122.net.minecraft.world.World;
import legacybridge.v1122.net.minecraft.world.storage.MapData;
import org.junit.jupiter.api.Test;

class ClientDataStoreTest {
    @Test void aWorldWithNoSaveFolderKeepsWhatIsPutInIt() {
        World w = new World() {}; // as a client's
        w.func_72823_a("map_1", new MapData("map_1"));
        assertNotNull(w.func_72943_a(MapData.class, "map_1"));
    }
}
