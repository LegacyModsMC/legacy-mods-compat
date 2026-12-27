package legacybridge.facade;

import legacybridge.v1122.net.minecraftforge.fml.common.network.FMLEventChannel;
import legacybridge.v1122.net.minecraftforge.fml.common.network.IGuiHandler;
import legacybridge.v1122.net.minecraftforge.fml.common.network.NetworkRegistry;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class NetworkRegistryTest {
    @AfterEach void reset() { NetworkRegistry.INSTANCE.resetForTests(); }

    @Test
    void createsNamedChannelsAndRegistersListeners() {
        FMLEventChannel ch = NetworkRegistry.INSTANCE.newEventDrivenChannel("ic2");
        assertEquals("ic2", ch.channelName());
        Object listener = new Object();
        ch.register(listener);
        assertEquals(List.of(listener), ch.listeners());
        assertSame(ch, NetworkRegistry.INSTANCE.channels().get("ic2"));
    }

    @Test
    void rejectsDuplicateAndInvalidNamesLike1122() {
        NetworkRegistry.INSTANCE.newEventDrivenChannel("dup");
        assertThrows(RuntimeException.class, () -> NetworkRegistry.INSTANCE.newEventDrivenChannel("dup"));
        assertThrows(RuntimeException.class, () -> NetworkRegistry.INSTANCE.newEventDrivenChannel("this-name-is-longer-than-20"));
        assertThrows(RuntimeException.class, () -> NetworkRegistry.INSTANCE.newEventDrivenChannel(""));
    }

    @Test
    void storesGuiHandlerPerMod() {
        Object mod = new Object();
        IGuiHandler h = new IGuiHandler() {};
        NetworkRegistry.INSTANCE.registerGuiHandler(mod, h);
        assertSame(h, NetworkRegistry.INSTANCE.guiHandlerFor(mod));
    }
}
