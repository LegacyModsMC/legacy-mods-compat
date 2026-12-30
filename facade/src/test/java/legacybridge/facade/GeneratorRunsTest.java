package legacybridge.facade;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTimeoutPreemptively;

import java.time.Duration;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.locks.ReentrantLock;
import legacybridge.facade.world.GeneratorRuns;
import org.junit.jupiter.api.Test;

class GeneratorRunsTest {
    /** The server thread holds the generator while populating and waits for a chunk whose terrain needs that generator. */
    @Test void populateWaitingForTerrainFinishes() {
        assertTimeoutPreemptively(Duration.ofSeconds(10), () -> {
            var lock = new ReentrantLock();
            var tasks = new LinkedBlockingQueue<Runnable>();
            lock.lock();
            try {
                var chunk = CompletableFuture.supplyAsync(() -> GeneratorRuns.offThread(lock, tasks::add, () -> "terrain"));
                while (!chunk.isDone()) { // as ServerChunkCache.getChunk's managedBlock: run queued tasks until the chunk is there
                    var task = tasks.poll(10, java.util.concurrent.TimeUnit.MILLISECONDS);
                    if (task != null) task.run();
                }
                assertEquals("terrain", chunk.join());
            } finally { lock.unlock(); }
        });
    }
}
