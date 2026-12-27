package legacybridge.facade;

import legacybridge.facade.backend.Backend;
import legacybridge.facade.lifecycle.LegacyLifecycle;
import legacybridge.facade.lifecycle.LegacyLifecycle.Phase;
import legacybridge.v1122.net.minecraftforge.common.MinecraftForge;
import legacybridge.v1122.net.minecraftforge.fml.common.Loader;
import legacybridge.v1122.net.minecraftforge.fml.common.LoaderState;
import legacybridge.v1122.net.minecraftforge.fml.common.Mod;
import legacybridge.v1122.net.minecraftforge.fml.common.event.*;
import legacybridge.v1122.net.minecraftforge.fml.common.eventhandler.Event;
import legacybridge.v1122.net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.File;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class LifecycleTest {
    static final List<String> LOG = new ArrayList<>();

    public interface Proxy { String name(); }
    public static class ClientProxy implements Proxy { public String name() { return "client"; } }
    public static class ServerProxy implements Proxy { public String name() { return "server"; } }

    public static class Base {
        @Mod.Instance public static Base INSTANCE;
        @Mod.Instance("dep") public static Object DEP;
        public static Proxy proxy;
        static File config, source;
        static String version;

        @Mod.EventHandler public void pre(FMLPreInitializationEvent e) {
            LOG.add("base:preInit:" + proxy.name() + ":" + (DEP != null));
            config = e.getSuggestedConfigurationFile();
            source = e.getSourceFile();
            version = e.getModMetadata().version;
        }
        @Mod.EventHandler public void init(FMLInitializationEvent e) { LOG.add("base:init:" + e.getSide()); }
        public void notAHandler(FMLInitializationEvent e) { LOG.add("never"); }
    }

    public static class Dep {
        @Mod.EventHandler private void pre(FMLPreInitializationEvent e) { LOG.add("dep:preInit"); }
        @Mod.EventHandler public void init(FMLInitializationEvent e) { throw new IllegalStateException("boom"); }
        @Mod.EventHandler public void post(FMLPostInitializationEvent e) { LOG.add("dep:postInit"); }
    }

    public static class Ping extends Event {}
    public static class Subscriber {
        @SubscribeEvent public static void on(Ping p) { LOG.add("subscriber"); }
    }
    public static class ClientOnlySubscriber {
        @SubscribeEvent public static void on(Ping p) { LOG.add("client-subscriber"); }
    }

    @BeforeEach
    void setUp() {
        LOG.clear();
        Loader.instance().resetForTests();
        Backend.Holder.install(new Backend() {
            public boolean isPhysicalClient() { return false; }
            public boolean isServerThread() { return true; }
            public Path configDir() { return Path.of("/game/config"); }
        });
    }

    @AfterEach
    void tearDown() {
        Backend.Holder.reset();
        Loader.instance().resetForTests();
        MinecraftForge.EVENT_BUS.unregister(Subscriber.class);
        MinecraftForge.EVENT_BUS.unregister(ClientOnlySubscriber.class);
        Base.INSTANCE = null; Base.DEP = null; Base.proxy = null;
    }

    /** "base" depends on "dep" but registers first, so ordering must come from the dependency. */
    private void loadBoth() throws Exception {
        LegacyLifecycle.register("base", "Base", "1.2.3", "/mods/base.jar");
        LegacyLifecycle.register("dep", "Dep", "1", "/mods/dep.jar");
        LegacyLifecycle.setOrdering("base", "dep", "");
        LegacyLifecycle.addProxy("base", Base.class.getName().replace('.', '/'), "proxy",
                ClientProxy.class.getName(), ServerProxy.class.getName());
        LegacyLifecycle.addSubscriber("base", Subscriber.class.getName(), "");
        LegacyLifecycle.addSubscriber("base", ClientOnlySubscriber.class.getName(), "CLIENT");
        LegacyLifecycle.setMod("base", new Base());
        LegacyLifecycle.setMod("dep", new Dep());
    }

    @Test
    void constructionInjectsProxyInstanceAndSubscribers() throws Exception {
        loadBoth();
        assertEquals("server", Base.proxy.name(), "dedicated server gets serverSide proxy");
        assertNotNull(Base.INSTANCE);
        MinecraftForge.EVENT_BUS.post(new Ping());
        assertEquals(List.of("subscriber"), LOG, "client-only subscriber is not registered on a server");
    }

    @Test
    void phasesRunInDependencyOrderWithPerModEvents() throws Exception {
        loadBoth();
        Map<String, String> pre = LegacyLifecycle.runPhase(Phase.PREINIT);
        assertEquals(List.of("dep", "base"), List.copyOf(pre.keySet()));
        assertNull(pre.get("dep"));
        assertNull(pre.get("base"));
        assertEquals(List.of("dep:preInit", "base:preInit:server:true"), LOG, "cross-mod @Mod.Instance filled by preInit");
        assertEquals(new File("/game/config/base.cfg"), Base.config);
        assertEquals(new File("/mods/base.jar"), Base.source);
        assertEquals("1.2.3", Base.version);
        assertEquals(LoaderState.PREINITIALIZATION, Loader.instance().getLoaderState());
    }

    @Test
    void failingModIsReportedAndSkippedLaterWithoutStoppingOthers() throws Exception {
        loadBoth();
        LegacyLifecycle.runPhase(Phase.PREINIT);
        LOG.clear();
        Map<String, String> init = LegacyLifecycle.runPhase(Phase.INIT);
        assertTrue(init.get("dep").startsWith("IllegalStateException: boom"), init.get("dep"));
        assertNull(init.get("base"));
        assertEquals(List.of("base:init:SERVER"), LOG);
        Map<String, String> post = LegacyLifecycle.runPhase(Phase.POSTINIT);
        assertEquals("skipped: init failed", post.get("dep"));
    }

    @Test
    void unconstructedModIsSkipped() {
        LegacyLifecycle.register("ghost", "Ghost", "1", "/mods/ghost.jar");
        LegacyLifecycle.markFailed("ghost", "construct");
        assertEquals(Map.of("ghost", "skipped: construct failed"), LegacyLifecycle.runPhase(Phase.PREINIT));
    }

    @Test
    void afterStarMeansLast() {
        LegacyLifecycle.register("last", "Last", "1", "/l.jar"); // registered first, but after:*
        LegacyLifecycle.register("x", "X", "1", "/x.jar");
        LegacyLifecycle.register("y", "Y", "1", "/y.jar");
        LegacyLifecycle.setOrdering("last", "*", "");
        assertEquals(List.of("x", "y", "last"), LegacyLifecycle.orderedMods().stream().map(c -> c.getModId()).toList());
    }

    @Test
    void dependencyCycleIsAnError() {
        LegacyLifecycle.register("a", "A", "1", "/a.jar");
        LegacyLifecycle.register("b", "B", "1", "/b.jar");
        LegacyLifecycle.setOrdering("a", "b", "");
        LegacyLifecycle.setOrdering("b", "a", "");
        assertThrows(IllegalStateException.class, () -> LegacyLifecycle.runPhase(Phase.PREINIT));
    }

    /** Mantle's Pulsar: casts the container to FMLModContainer, finds "eventBus" by reflection and subscribes to it. */
    public static class PulseListener {
        final boolean fail;
        PulseListener(boolean fail) { this.fail = fail; }
        @com.google.common.eventbus.Subscribe public void pre(FMLPreInitializationEvent e) {
            if (fail) throw new IllegalStateException("pulse boom");
            LOG.add("pulsar:preInit");
        }
    }

    private void subscribeLikePulsar(String modId, boolean fail) throws Exception {
        var c = (legacybridge.v1122.net.minecraftforge.fml.common.FMLModContainer) Loader.instance().getIndexedModList().get(modId);
        var f = c.getClass().getDeclaredField("eventBus");
        f.setAccessible(true);
        ((com.google.common.eventbus.EventBus) f.get(c)).register(new PulseListener(fail));
    }

    @Test
    void modBusGetsLifecycleEventsAfterHandlersAndSubscriberErrorsFailTheMod() throws Exception {
        loadBoth();
        subscribeLikePulsar("base", false);
        subscribeLikePulsar("dep", true);
        Map<String, String> pre = LegacyLifecycle.runPhase(Phase.PREINIT);
        assertNull(pre.get("base"));
        int handler = LOG.indexOf("base:preInit:server:true"), pulse = LOG.indexOf("pulsar:preInit");
        assertTrue(handler >= 0 && pulse > handler, "bus event after the mod's own handler: " + LOG);
        assertNotNull(pre.get("dep"), "a throwing bus subscriber fails its mod");
        assertTrue(pre.get("dep").contains("pulse boom"), pre.get("dep"));
    }

    public static class Sender {
        @Mod.EventHandler public void init(FMLInitializationEvent e) {
            LOG.add("send:" + FMLInterModComms.sendMessage("receiver", "smelt", "iron") + ":" + FMLInterModComms.sendMessage("nobody", "x", "y"));
        }
    }
    public static class Receiver {
        @Mod.EventHandler public void imc(FMLInterModComms.IMCEvent e) {
            for (Object o : e.getMessages()) {
                FMLInterModComms.IMCMessage m = (FMLInterModComms.IMCMessage) o;
                LOG.add("imc:" + m.getSender() + ":" + m.key + ":" + m.isStringMessage() + ":" + m.getStringValue());
            }
        }
        @Mod.EventHandler public void post(FMLPostInitializationEvent e) { LOG.add("receiver:postInit"); }
    }

    @Test
    void imcMessagesArriveBeforePostInitAndLaterOnesByFetch() throws Exception {
        FMLInterModComms.resetForTests();
        LegacyLifecycle.register("sender", "S", "1", "/s.jar");
        LegacyLifecycle.register("receiver", "R", "1", "/r.jar");
        Receiver receiver = new Receiver();
        LegacyLifecycle.setMod("sender", new Sender());
        LegacyLifecycle.setMod("receiver", receiver);
        LegacyLifecycle.runPhase(Phase.PREINIT);
        LegacyLifecycle.runPhase(Phase.INIT);
        LegacyLifecycle.runPhase(Phase.POSTINIT);
        assertEquals(List.of("send:true:false", "imc:sender:smelt:true:iron", "receiver:postInit"), LOG);
        assertTrue(FMLInterModComms.fetchRuntimeMessages(receiver).isEmpty(), "delivered messages are gone");
        assertTrue(FMLInterModComms.sendMessage("receiver", "late", "gold"));
        var late = FMLInterModComms.fetchRuntimeMessages(receiver);
        assertEquals(1, late.size());
        assertEquals("minecraft", ((FMLInterModComms.IMCMessage) late.get(0)).getSender(), "no mod active: sent by the game");
        assertTrue(FMLInterModComms.fetchRuntimeMessages(receiver).isEmpty(), "fetching drains");
    }
}
