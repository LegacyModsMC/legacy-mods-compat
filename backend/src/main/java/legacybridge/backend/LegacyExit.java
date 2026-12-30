package legacybridge.backend;

import net.minecraft.server.MinecraftServer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** K32: 1.12.2's dedicated server and client ended with System.exit, so mods never stopped their worker pools (WanionLib's never shuts down). Do the same once the game's own thread has fully finished. */
public final class LegacyExit {
    private static final Logger LOG = LoggerFactory.getLogger("LegacyBridge");
    static final long GRACE_MS = 5000;

    public static void onServerStopped(MinecraftServer server) {
        if (!server.isDedicatedServer()) return; // a client's integrated server must not close the game
        exitAfter(server.getRunningThread());
    }

    /** The client, from its own thread at the very end: today it only returns from main, and Prism showed a closed game as running until the watchdog failed. */
    public static void onClientStopped() { exitAfter(Thread.currentThread()); }

    private static void exitAfter(Thread game) {
        Thread t = new Thread(() -> {
            try { game.join(); Thread.sleep(GRACE_MS); } catch (InterruptedException e) { return; }
            // still here: a mod's non-daemon thread holds the JVM open (this thread is a daemon, so a clean exit never reaches this line)
            try { LOG.info("Game stopped; exiting past leftover mod threads: {}", Thread.getAllStackTraces().keySet().stream()
                .filter(x -> x.isAlive() && !x.isDaemon() && !x.getName().equals("DestroyJavaVM")).map(Thread::getName).toList()); }
            catch (Throwable closed) { } // the class loader is closed by now: a class not loaded yet can't be
            finally { System.exit(0); }
        }, "LegacyBridge exit");
        t.setDaemon(true);
        t.start();
    }
}
