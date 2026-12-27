package legacybridge.facade;

import legacybridge.facade.backend.Backend;
import legacybridge.v1122.net.minecraftforge.fml.common.FMLCommonHandler;
import legacybridge.v1122.net.minecraftforge.fml.relauncher.Side;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class FMLCommonHandlerTest {

    record FakeBackend(boolean client, boolean serverThread) implements Backend {
        public boolean isPhysicalClient() { return client; }
        public boolean isServerThread() { return serverThread; }
        public java.nio.file.Path configDir() { return java.nio.file.Path.of("config"); }
    }

    @AfterEach void reset() { Backend.Holder.reset(); }

    @Test
    void singletonAndSides() {
        assertSame(FMLCommonHandler.instance(), FMLCommonHandler.instance());
        Backend.Holder.install(new FakeBackend(false, false));
        assertEquals(Side.SERVER, FMLCommonHandler.instance().getSide());
        assertEquals(Side.SERVER, FMLCommonHandler.instance().getEffectiveSide(), "dedicated server is always logically SERVER");
    }

    @Test
    void clientWithIntegratedServer() {
        Backend.Holder.install(new FakeBackend(true, true));
        assertEquals(Side.CLIENT, FMLCommonHandler.instance().getSide());
        assertEquals(Side.SERVER, FMLCommonHandler.instance().getEffectiveSide(), "integrated server thread is logically SERVER");
        Backend.Holder.reset();
        Backend.Holder.install(new FakeBackend(true, false));
        assertEquals(Side.CLIENT, FMLCommonHandler.instance().getEffectiveSide());
    }

    @Test
    void sideHelpers() {
        assertTrue(Side.SERVER.isServer());
        assertFalse(Side.SERVER.isClient());
        assertTrue(Side.CLIENT.isClient());
    }

    @Test
    void failsLoudlyIfBackendMissing() {
        assertThrows(IllegalStateException.class, () -> FMLCommonHandler.instance().getSide());
    }
}
