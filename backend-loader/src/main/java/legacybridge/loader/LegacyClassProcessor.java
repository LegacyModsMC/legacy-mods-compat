package legacybridge.loader;

import legacybridge.core.remap.LegacyRelocator;
import net.neoforged.neoforgespi.transformation.ClassProcessor;
import net.neoforged.neoforgespi.transformation.ProcessorName;

import java.util.concurrent.atomic.AtomicInteger;

/** Relocates legacy API references in classes of claimed 1.12.2 jars, in memory, as they load. */
public final class LegacyClassProcessor implements ClassProcessor {
    static final ProcessorName NAME = new ProcessorName("legacybridge", "relocate");
    static final AtomicInteger COUNT = new AtomicInteger();

    @Override public ProcessorName name() { return NAME; }

    /** Relocation must come before anything else looks at the class (e.g. mixins, access transformers). */
    @Override public OrderingHint orderingHint() { return OrderingHint.EARLY; }

    @Override
    public boolean handlesClass(SelectionContext context) {
        return !context.empty() && LegacyJars.isLegacyClass(context.type().getClassName());
    }

    @Override
    public ComputeFlags processClass(TransformationContext context) {
        LegacyRelocator.transformInPlace(context.node());
        int n = COUNT.incrementAndGet();
        if (n == 1 || n % 250 == 0) LegacyModFileReader.LOG.info("Relocated {} legacy classes so far (latest {})", n, context.type().getClassName());
        // Relocation only renames types; stack shapes are unchanged, so no frame recomputation is needed.
        return ComputeFlags.SIMPLE_REWRITE;
    }
}
