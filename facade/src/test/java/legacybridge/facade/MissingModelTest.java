package legacybridge.facade;

import legacybridge.facade.client.LegacyMissingModel;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import legacybridge.facade.backend.Backend;

class MissingModelTest {
    @Test
    void missingModelIsACubeOfMissingTexture() {
        Backend.Holder.install(new Backend() { public boolean isPhysicalClient() { return false; } public boolean isServerThread() { return true; } public java.nio.file.Path configDir() { return java.nio.file.Path.of("config"); } });
        try {
        var m = LegacyMissingModel.INSTANCE.bake(null, null, null);
        var quads = m.func_188616_a(null, null, 0L);
        assertEquals(6, quads.size());
        assertEquals("missingno", ((legacybridge.v1122.net.minecraft.client.renderer.block.model.BakedQuad) quads.get(0)).func_187508_a().func_94215_i());
        assertTrue(m.func_188616_a(null, legacybridge.v1122.net.minecraft.util.EnumFacing.UP, 0L).isEmpty());
        } finally { Backend.Holder.reset(); }
    }
}
