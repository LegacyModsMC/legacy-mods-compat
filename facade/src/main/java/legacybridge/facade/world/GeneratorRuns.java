package legacybridge.facade.world;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.locks.ReentrantLock;
import java.util.function.Supplier;

/**
 * A mod's chunk generator is single threaded, as in 1.12.2, but here terrain is asked for on a worldgen thread while the server
 * thread populates. A populate that reads an unmade chunk waits for that terrain while holding the generator, so the waiting
 * worker hands its work to the server thread, which runs it (re-entering the generator, as 1.12.2 did) while it waits.
 */
public final class GeneratorRuns {
    private GeneratorRuns() {}

    /** {@code server} must be a queue the server thread runs while it waits for a chunk. The work runs once, on whichever thread gets there first. */
    public static <T> T offThread(ReentrantLock generator, Executor server, Supplier<T> work) {
        var done = new CompletableFuture<T>();
        var taken = new AtomicBoolean();
        var queued = new AtomicBoolean();
        Runnable attempt = () -> {
            if (!taken.compareAndSet(false, true)) return;
            try { done.complete(work.get()); }
            catch (Throwable t) { done.completeExceptionally(t); }
        };
        boolean interrupted = false;
        while (!taken.get()) {
            try {
                if (generator.tryLock(20, TimeUnit.MILLISECONDS)) {
                    try { attempt.run(); }
                    finally { generator.unlock(); }
                } else if (queued.compareAndSet(false, true)) {
                    server.execute(() -> { // never blocks the server thread: busy elsewhere, the worker asks again
                        if (generator.tryLock()) {
                            try { attempt.run(); }
                            finally { generator.unlock(); }
                        } else queued.set(false);
                    });
                }
            } catch (InterruptedException e) { interrupted = true; }
        }
        if (interrupted) Thread.currentThread().interrupt();
        return done.join();
    }
}
