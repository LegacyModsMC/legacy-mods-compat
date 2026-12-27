package legacybridge.facade;

import legacybridge.v1122.net.minecraftforge.fml.common.eventhandler.*;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class EventBusTest {
    public static class Ping extends Event {}
    @Cancelable public static class CancelPing extends Event {}
    public static class Typed<T> extends GenericEvent { public Typed(Class<T> t) { super(t); } }

    static final List<String> LOG = new ArrayList<>();

    public static class Handlers {
        @SubscribeEvent(priority = EventPriority.LOW) public void low(Ping e) { LOG.add("low"); }
        @SubscribeEvent(priority = EventPriority.HIGHEST) public void highest(Ping e) { LOG.add("highest"); }
        @SubscribeEvent public void normal(Ping e) { LOG.add("normal"); }
        @SubscribeEvent public void cancelIt(CancelPing e) { LOG.add("cancel"); e.setCanceled(true); }
        @SubscribeEvent(priority = EventPriority.LOW) public void afterCancel(CancelPing e) { LOG.add("skipped?"); }
        @SubscribeEvent(priority = EventPriority.LOWEST, receiveCanceled = true) public void seesCanceled(CancelPing e) { LOG.add("sees"); }
        @SubscribeEvent public void strings(Typed<String> e) { LOG.add("string"); }
        @SubscribeEvent public void ints(Typed<Integer> e) { LOG.add("int"); }
        public void notAHandler(Ping e) { LOG.add("never"); }
    }

    public static class Statics {
        @SubscribeEvent public static void st(Ping e) { LOG.add("static"); }
        @SubscribeEvent public void inst(Ping e) { LOG.add("instance-ignored-for-class-registration"); }
    }

    @Test
    void priorityOrderCancellationAndGenerics() {
        LOG.clear();
        EventBus bus = new EventBus();
        bus.register(new Handlers());
        assertFalse(bus.post(new Ping()));
        assertEquals(List.of("highest", "normal", "low"), LOG);

        LOG.clear();
        assertTrue(bus.post(new CancelPing()));
        assertEquals(List.of("cancel", "sees"), LOG);

        LOG.clear();
        bus.post(new Typed<>(String.class));
        assertEquals(List.of("string"), LOG);
    }

    public static class Broken {
        @SubscribeEvent(priority = EventPriority.HIGHEST) public void boom(Ping e) { throw new NoClassDefFoundError("gone"); }
    }

    @Test
    void oneBrokenModStopsNeitherTheOthersNorTheGame() {
        LOG.clear();
        var bus = legacybridge.v1122.net.minecraftforge.common.MinecraftForge.EVENT_BUS;
        var broken = new Broken();
        var works = new Handlers();
        bus.register(broken);
        bus.register(works);
        try {
            for (int tick = 0; tick < 2; tick++) assertFalse(legacybridge.v1122.net.minecraftforge.common.ForgeHooks.legacyBridgePost(new Ping()));
            assertTrue(legacybridge.v1122.net.minecraftforge.common.ForgeHooks.legacyBridgePost(new CancelPing()));
        } finally {
            bus.unregister(broken);
            bus.unregister(works);
        }
        assertEquals(List.of("highest", "normal", "low", "highest", "normal", "low", "cancel", "sees"), LOG);
    }

    @Test
    void classRegistrationUsesStaticMethodsOnly() {
        LOG.clear();
        EventBus bus = new EventBus();
        bus.register(Statics.class);
        bus.post(new Ping());
        assertEquals(List.of("static"), LOG);
    }

    @Test
    void unregisterAndDoubleRegister() {
        LOG.clear();
        EventBus bus = new EventBus();
        Handlers h = new Handlers();
        bus.register(h);
        bus.register(h); // ignored
        bus.post(new Ping());
        assertEquals(3, LOG.size());
        bus.unregister(h);
        LOG.clear();
        bus.post(new Ping());
        assertTrue(LOG.isEmpty());
    }

    @Test
    void cancelingNonCancelableThrowsLike1122() {
        assertThrows(UnsupportedOperationException.class, () -> new Ping().setCanceled(true));
        assertTrue(new CancelPing().isCancelable());
        Ping p = new Ping();
        p.setResult(Event.Result.ALLOW);
        assertEquals(Event.Result.ALLOW, p.getResult());
    }

    @Test
    void fallEventIsCancelableAndKeepsItsValues() {
        var e = new legacybridge.v1122.net.minecraftforge.event.entity.living.LivingFallEvent(null, 12F, 1F);
        assertTrue(e.isCancelable());
        e.setDistance(3F); e.setDamageMultiplier(0F); e.setCanceled(true);
        assertEquals(3F, e.getDistance());
        assertEquals(0F, e.getDamageMultiplier());
        assertTrue(e.isCanceled());
    }

    public static class KeyHandler {
        @SubscribeEvent public void key(legacybridge.v1122.net.minecraftforge.fml.common.gameevent.InputEvent.KeyInputEvent e) { LOG.add("key"); }
    }

    @Test
    void keyInputEventCanBePostedByTheBridge() { // ProjectE's armour toggle listens to it; the bridge never posted it
        LOG.clear();
        EventBus bus = new EventBus();
        bus.register(new KeyHandler());
        bus.post(new legacybridge.v1122.net.minecraftforge.fml.common.gameevent.InputEvent.KeyInputEvent());
        assertEquals(List.of("key"), LOG);
    }
}
