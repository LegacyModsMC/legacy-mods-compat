package legacybridge.facade;

import legacybridge.facade.backend.Backend;
import legacybridge.facade.lifecycle.LegacyLifecycle;
import legacybridge.facade.lifecycle.LegacyLifecycle.Phase;
import legacybridge.facade.registry.LegacyRegistry;
import legacybridge.v1122.net.minecraft.block.Block;
import legacybridge.v1122.net.minecraft.item.Item;
import legacybridge.v1122.net.minecraft.item.ItemBlock;
import legacybridge.v1122.net.minecraft.util.ResourceLocation;
import legacybridge.v1122.net.minecraftforge.common.MinecraftForge;
import legacybridge.v1122.net.minecraftforge.event.RegistryEvent;
import legacybridge.v1122.net.minecraftforge.fml.common.Loader;
import legacybridge.v1122.net.minecraftforge.fml.common.registry.ForgeRegistries;
import legacybridge.v1122.net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class RegistryTest {
    static final List<String> LOG = new ArrayList<>();

    public static class ModA { }
    public static class ModB { }

    /** Registered while "moda" is active: the active mod must be moda again inside the handlers. */
    public static class ModASubscriber {
        public static Block block;
        @SubscribeEvent public static void blocks(RegistryEvent.Register<Block> e) {
            LOG.add("a:blocks:" + Loader.instance().activeModContainer().getModId());
            block = new Block(null);
            block.setRegistryName("machine");              // bare name -> active mod's prefix
            e.getRegistry().register(block);
        }
        @SubscribeEvent public static void items(RegistryEvent.Register<Item> e) {
            LOG.add("a:items");
            Item i = new ItemBlock(block);
            i.setRegistryName(block.getRegistryName());
            e.getRegistry().register(i);
        }
    }

    public static class ModBSubscriber {
        @SubscribeEvent public static void blocks(RegistryEvent.Register<Block> e) {
            LOG.add("b:blocks:" + Loader.instance().activeModContainer().getModId());
            throw new IllegalStateException("b is broken");
        }
        @SubscribeEvent public static void items(RegistryEvent.Register<Item> e) { LOG.add("b:items (must not run: b failed)"); }
    }

    /** A mod's own registry, as The Aether makes them (accessories, moa types): created in NewRegistry, filled in Register<Thing>. */
    public static class Thing extends legacybridge.v1122.net.minecraftforge.registries.IForgeRegistryEntry.Impl<Thing> { }
    public static class ModCSubscriber {
        public static legacybridge.v1122.net.minecraftforge.registries.IForgeRegistry things;
        @SubscribeEvent public static void make(RegistryEvent.NewRegistry e) {
            things = new legacybridge.v1122.net.minecraftforge.registries.RegistryBuilder().setName(new ResourceLocation("modc:things")).setType(Thing.class).setIDRange(0, 255).create();
        }
        @SubscribeEvent public static void fill(RegistryEvent.Register<Thing> e) {
            e.getRegistry().register(new Thing().setRegistryName("cloud"));
        }
    }

    @BeforeEach
    void setUp() {
        LOG.clear();
        Loader.instance().resetForTests();
        ForgeRegistries.inEventOrder().forEach(LegacyRegistry::resetForTests);
        Backend.Holder.install(new Backend() {
            public boolean isPhysicalClient() { return false; }
            public boolean isServerThread() { return true; }
            public Path configDir() { return Path.of("config"); }
        });
    }

    @AfterEach
    void tearDown() {
        MinecraftForge.EVENT_BUS.unregister(ModASubscriber.class);
        MinecraftForge.EVENT_BUS.unregister(ModBSubscriber.class);
        MinecraftForge.EVENT_BUS.unregister(ModCSubscriber.class);
        ForgeRegistries.MOD_REGISTRIES.clear();
        ForgeRegistries.inEventOrder().forEach(LegacyRegistry::resetForTests);
        Loader.instance().resetForTests();
        Backend.Holder.reset();
    }

    @Test
    void resourceLocationMatches1122() {
        assertEquals(new ResourceLocation("minecraft", "stone"), new ResourceLocation("stone"));
        assertEquals("ic2:te", new ResourceLocation("IC2:TE").toString(), "both parts lower-cased");
        assertEquals("te", new ResourceLocation("ic2:te").func_110623_a());
        assertEquals("ic2", new ResourceLocation("ic2:te").func_110624_b());
        assertTrue(new ResourceLocation("aa:z").compareTo(new ResourceLocation("bb:a")) < 0);
        assertEquals("minecraft:b", new ResourceLocation("a:b").toString(), "1.12.2 quirk: one-char namespace ignored");
    }

    @Test
    void registryNamesArePrefixedWithTheActiveMod() {
        LegacyLifecycle.register("moda", "A", "1", "/a.jar");
        LegacyLifecycle.setActive("moda");
        Block b = new Block(null);
        b.setRegistryName("thing");
        assertEquals(new ResourceLocation("moda:thing"), b.getRegistryName());
        assertThrows(IllegalStateException.class, () -> b.setRegistryName("again"), "name is set once");
        Block other = new Block(null);
        other.setRegistryName("othermod:x");
        assertEquals(new ResourceLocation("othermod:x"), other.getRegistryName(), "explicit prefix kept (with a warning)");
        LegacyLifecycle.setActive(null);
        Block vanilla = new Block(null);
        vanilla.setRegistryName("plain");
        assertEquals("minecraft", vanilla.getRegistryName().func_110624_b());
    }

    @Test
    void duplicateRulesMatch1122() {
        LegacyRegistry<Block> reg = (LegacyRegistry<Block>) ForgeRegistries.BLOCKS;
        Block a = new Block(null); a.setRegistryName("xx:a");
        Block a2 = new Block(null); a2.setRegistryName("xx:a");
        reg.register(a);
        reg.register(a); // same object, same name: warning only
        assertThrows(IllegalStateException.class, () -> reg.register(a2), "two objects, one name, no mod active: no override owner");
        assertThrows(NullPointerException.class, () -> reg.register(new Block(null)), "no name");
        assertThrows(IllegalArgumentException.class, () -> reg.register(new Item().setRegistryName("xx:item")), "wrong type");
        assertSame(a, reg.getValue(new ResourceLocation("xx:a")));
        assertEquals(new ResourceLocation("xx:a"), reg.getKey(a));
        assertEquals(1, reg.getValues().size());

        LegacyLifecycle.register("moda", "A", "1", "/a.jar");
        LegacyLifecycle.setActive("moda");
        try { reg.register(a2); } finally { LegacyLifecycle.setActive(null); }  // with a mod active: Forge override
        assertSame(a2, reg.getValue(new ResourceLocation("xx:a")));
        assertNull(reg.getKey(a));
        assertEquals(1, reg.getValues().size());
    }

    @Test
    void registryEventsInOrderWithContextAndFailureAttribution() throws Exception {
        LegacyLifecycle.register("moda", "A", "1", "/a.jar");
        LegacyLifecycle.register("modb", "B", "1", "/b.jar");
        // Subscribers are registered during construction, with their mod active (as the loader does).
        LegacyLifecycle.setActive("moda");
        LegacyLifecycle.addSubscriber("moda", ModASubscriber.class.getName(), "");
        LegacyLifecycle.setMod("moda", new ModA());
        LegacyLifecycle.setActive("modb");
        LegacyLifecycle.addSubscriber("modb", ModBSubscriber.class.getName(), "");
        LegacyLifecycle.setMod("modb", new ModB());
        LegacyLifecycle.setActive(null);

        Map<String, String> r = LegacyLifecycle.runPhase(Phase.REGISTRIES);
        assertNull(r.get("moda"), String.valueOf(r));
        assertTrue(r.get("modb").contains("b is broken"), String.valueOf(r));
        assertEquals("a:blocks:moda", LOG.get(0), "ModA's listener ran with moda active");
        assertTrue(LOG.contains("b:blocks:modb"), "ModB's listener ran with modb active: " + LOG);
        assertTrue(LOG.contains("a:items"), "items event after blocks: " + LOG);
        assertFalse(LOG.stream().anyMatch(s -> s.startsWith("b:items")), "failed mod gets no more events: " + LOG);
        assertNull(Loader.instance().activeModContainer(), "context restored");

        LegacyRegistry<Block> blocks = (LegacyRegistry<Block>) ForgeRegistries.BLOCKS;
        assertEquals(new ResourceLocation("moda:machine"), blocks.getKey(ModASubscriber.block));
        assertEquals("moda", blocks.ownerOf(new ResourceLocation("moda:machine")));
        ItemBlock ib = (ItemBlock) ForgeRegistries.ITEMS.getValue(new ResourceLocation("moda:machine"));
        assertSame(ModASubscriber.block, ib.func_179223_d());
    }

    @Test
    void aModMakesItsOwnRegistryAndFillsIt() throws Exception {
        LegacyLifecycle.register("modc", "C", "1", "/c.jar");
        LegacyLifecycle.setActive("modc");
        LegacyLifecycle.addSubscriber("modc", ModCSubscriber.class.getName(), "");
        LegacyLifecycle.setMod("modc", new ModA());
        LegacyLifecycle.setActive(null);

        Map<String, String> r = LegacyLifecycle.runPhase(Phase.REGISTRIES);
        assertNull(r.get("modc"), String.valueOf(r));
        assertNotNull(ModCSubscriber.things, "NewRegistry fired");
        assertTrue(ModCSubscriber.things.containsKey(new ResourceLocation("modc:cloud")), "Register<Thing> fired for the mod's registry");
        assertTrue(ForgeRegistries.inEventOrder().contains(ModCSubscriber.things));
    }

    @Test
    void aFailingListenerDoesNotCutLaterModsOutOfTheEvent() throws Exception {
        LegacyLifecycle.register("modb", "B", "1", "/b.jar");
        LegacyLifecycle.register("moda", "A", "1", "/a.jar");
        // B's listeners come first on the bus this time.
        LegacyLifecycle.setActive("modb");
        LegacyLifecycle.addSubscriber("modb", ModBSubscriber.class.getName(), "");
        LegacyLifecycle.setMod("modb", new ModB());
        LegacyLifecycle.setActive("moda");
        LegacyLifecycle.addSubscriber("moda", ModASubscriber.class.getName(), "");
        LegacyLifecycle.setMod("moda", new ModA());
        LegacyLifecycle.setActive(null);

        Map<String, String> r = LegacyLifecycle.runPhase(Phase.REGISTRIES);
        assertTrue(r.get("modb").contains("b is broken"), String.valueOf(r));
        assertNull(r.get("moda"), String.valueOf(r));
        assertTrue(LOG.indexOf("b:blocks:modb") < LOG.indexOf("a:blocks:moda"), "B threw first, A still ran: " + LOG);
        assertNotNull(ForgeRegistries.BLOCKS.getValue(new ResourceLocation("moda:machine")), "A's block registered");
        assertFalse(LOG.stream().anyMatch(s -> s.startsWith("b:items")), "failed mod gets no more events: " + LOG);
    }

    @Test
    void frozenRegistryRejectsLateRegistrationClearly() {
        LegacyRegistry<Block> reg = (LegacyRegistry<Block>) ForgeRegistries.BLOCKS;
        Block early = new Block(null); early.setRegistryName("xx:early");
        reg.register(early);
        Map<ResourceLocation, Block> snap = reg.freeze("modern block registration");
        assertEquals(1, snap.size());
        Block late = new Block(null); late.setRegistryName("xx:late");
        IllegalStateException e = assertThrows(IllegalStateException.class, () -> reg.register(late));
        assertTrue(e.getMessage().contains("after modern block registration"), e.getMessage());
        assertTrue(reg.isLocked());
    }

    /** A client on a server whose mods registered in another order, with one block this side hasn't and one only it has. */
    @Test
    void clientTakesTheServersIds() {
        var reg = new LegacyRegistry<Block>("test:blocks", Block.class);
        var blocks = new java.util.HashMap<String, Block>();
        for (String name : List.of("xx:a", "xx:b", "xx:mine")) {
            Block b = new Block(null); b.setRegistryName(name); reg.register(b); blocks.put(name, b);
        }
        reg.useIds(List.of("xx:b", "xx:theirs", "xx:a"));
        assertEquals(0, reg.idOf(blocks.get("xx:b")));
        assertNull(reg.byId(1));
        assertSame(blocks.get("xx:a"), reg.byId(2));
        assertSame(blocks.get("xx:mine"), reg.byId(reg.idOf(blocks.get("xx:mine"))));
        assertEquals(0, reg.useIds(reg.idNames()));
    }
}
