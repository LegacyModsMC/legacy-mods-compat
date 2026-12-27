package legacybridge.facade;

import legacybridge.v1122.net.minecraftforge.common.capabilities.Capability;
import legacybridge.v1122.net.minecraftforge.common.capabilities.CapabilityManager;
import legacybridge.v1122.net.minecraftforge.fluids.capability.CapabilityFluidHandler;
import legacybridge.v1122.net.minecraftforge.fluids.capability.IFluidHandler;
import org.junit.jupiter.api.Test;

import java.util.IdentityHashMap;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.*;

class CapabilityManagerTest {
    interface Widget { int size(); }

    @Test
    void injectWaitsForRegistrationAndProvidersIsForgesField() throws Exception {
        AtomicReference<Capability<?>> injected = new AtomicReference<>();
        CapabilityManager.INSTANCE.whenRegistered(Widget.class, injected::set);
        assertNull(injected.get());
        CapabilityManager.INSTANCE.register(Widget.class, null, () -> () -> 3);
        assertNotNull(injected.get());
        assertEquals(3, ((Widget) injected.get().getDefaultInstance()).size());
        // BuildCraft reads this private field by name and looks the capability up by the interned class name
        var f = CapabilityManager.class.getDeclaredField("providers");
        f.setAccessible(true);
        assertSame(injected.get(), ((IdentityHashMap<?, ?>) f.get(CapabilityManager.INSTANCE)).get(Widget.class.getName().intern()));
        assertThrows(IllegalArgumentException.class, () -> CapabilityManager.INSTANCE.register(Widget.class, null, () -> null));
    }

    @Test
    void forgeCapabilitiesAreRegistered() {
        AtomicReference<Capability<?>> fluid = new AtomicReference<>();
        CapabilityManager.INSTANCE.whenRegistered(IFluidHandler.class, fluid::set);
        assertSame(CapabilityFluidHandler.FLUID_HANDLER_CAPABILITY, fluid.get());
    }
}
