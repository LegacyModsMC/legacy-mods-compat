package legacybridge.facade;

import legacybridge.facade.lifecycle.LegacyLifecycle;
import legacybridge.v1122.net.minecraftforge.fml.common.Loader;
import legacybridge.v1122.net.minecraftforge.fml.common.LoaderState;
import legacybridge.v1122.net.minecraftforge.fml.common.ModContainer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import java.io.File;
import java.util.concurrent.CompletableFuture;

import static org.junit.jupiter.api.Assertions.*;

class LoaderTest {
    @AfterEach void reset() { Loader.instance().resetForTests(); }

    @Test
    void registeredModsAreLoadedOthersAreNot() {
        LegacyLifecycle.register("ic2", "IndustrialCraft 2", "2.8.222-ex112", "/mods/ic2.jar");
        assertTrue(Loader.isModLoaded("ic2"));
        assertTrue(Loader.isModLoaded("forge"));
        assertFalse(Loader.isModLoaded("jei"), "optional integrations must stay dormant");
        assertEquals(1, Loader.instance().getActiveModList().size());
    }

    @Test
    void activeContainerIsPerThreadAndExposesSourceJar() throws Exception {
        LegacyLifecycle.register("ic2", "IC2", "1", "/mods/ic2.jar");
        LegacyLifecycle.register("gravisuite", "GS", "1", "/mods/gs.jar");
        LegacyLifecycle.setActive("ic2");
        ModContainer mine = Loader.instance().activeModContainer();
        assertEquals("ic2", mine.getModId());
        assertEquals(new File("/mods/ic2.jar"), mine.getSource());
        // another thread (FML constructs mods in parallel) sees its own active mod
        String other = CompletableFuture.supplyAsync(() -> {
            LegacyLifecycle.setActive("gravisuite");
            return Loader.instance().activeModContainer().getModId();
        }).get();
        assertEquals("gravisuite", other);
        assertEquals("ic2", Loader.instance().activeModContainer().getModId());
        LegacyLifecycle.setActive(null);
        assertNull(Loader.instance().activeModContainer());
    }

    @Test
    void loaderStateProgression() {
        assertFalse(Loader.instance().hasReachedState(LoaderState.PREINITIALIZATION));
        LegacyLifecycle.advanceState("INITIALIZATION");
        assertTrue(Loader.instance().hasReachedState(LoaderState.PREINITIALIZATION));
        assertEquals(LoaderState.INITIALIZATION, Loader.instance().getLoaderState());
    }

    @Test
    void duplicateIdsRejected() {
        LegacyLifecycle.register("ic2", "a", "1", "/x.jar");
        assertThrows(IllegalStateException.class, () -> LegacyLifecycle.register("ic2", "b", "1", "/y.jar"));
    }
}
