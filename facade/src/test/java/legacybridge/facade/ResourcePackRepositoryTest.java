package legacybridge.facade;

import legacybridge.v1122.net.minecraft.client.resources.ResourcePackRepository;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ResourcePackRepositoryTest {
    @Test
    void entriesAreEmptyNotNull() {
        assertTrue(ResourcePackRepository.LEGACY_BRIDGE.func_110613_c().isEmpty());
    }
}
