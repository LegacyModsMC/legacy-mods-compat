package legacybridge.loader;

import legacybridge.core.remap.LegacyRelocator;
import net.neoforged.neoforgespi.transformation.ClassProcessor;
import net.neoforged.neoforgespi.transformation.ProcessorName;

import java.util.concurrent.atomic.AtomicInteger;

/** Relocates legacy API references in classes of claimed 1.12.2 jars, in memory, as they load; opens what those mods want opened in the facade. */
public final class LegacyClassProcessor implements ClassProcessor {
    static final ProcessorName NAME = new ProcessorName("legacybridge", "relocate");
    static final AtomicInteger COUNT = new AtomicInteger();

    /** The mods' own class transformers (dotted name, bytes -> bytes), once their loading plugins started; null = none. */
    static volatile java.util.function.BiFunction<String, byte[], byte[]> patcher;

    /** Classes mods wrote at run time, by dotted name: each loads from these bytes, whether its jar has one of that name or not. */
    private static final java.util.Map<String, byte[]> MADE = new java.util.concurrent.ConcurrentHashMap<>();

    /** That class will load from these bytes; false when its package is no mod's. */
    static boolean make(String name, byte[] bytes) {
        if (!LegacyJars.isLegacyClass(name)) return false;
        MADE.put(name, bytes);
        return true;
    }

    @Override public ProcessorName name() { return NAME; }

    /** Relocation must come before anything else looks at the class (e.g. mixins, access transformers). */
    @Override public OrderingHint orderingHint() { return OrderingHint.EARLY; }

    @Override
    public boolean handlesClass(SelectionContext context) {
        return MADE.containsKey(context.type().getClassName()) || !context.empty() && (LegacyJars.isLegacyClass(context.type().getClassName()) || LegacyJars.ACCESS.handles(context.type().getInternalName()));
    }

    @Override
    public ComputeFlags processClass(TransformationContext context) {
        byte[] made = MADE.get(context.type().getClassName());
        if (made != null) { // the mod built it from classes that have their new names
            var node = new org.objectweb.asm.tree.ClassNode();
            new org.objectweb.asm.ClassReader(made).accept(node, 0);
            LegacyRelocator.copy(node, context.node());
            return ComputeFlags.SIMPLE_REWRITE;
        }
        if (LegacyJars.ACCESS.handles(context.type().getInternalName())) {
            LegacyJars.ACCESS.apply(context.node());
            return ComputeFlags.SIMPLE_REWRITE;
        }
        LegacyRelocator.transformInPlace(context.node());
        if (patcher != null) patch(context.node(), context.type().getClassName());
        int n = COUNT.incrementAndGet();
        if (n == 1 || n % 250 == 0) LegacyModFileReader.LOG.info("Relocated {} legacy classes so far (latest {})", n, context.type().getClassName());
        // Relocation only renames types; stack shapes are unchanged, so no frame recomputation is needed. A transformer wrote its own frames.
        return ComputeFlags.SIMPLE_REWRITE;
    }

    /** Through the mods' transformers. */
    private static void patch(org.objectweb.asm.tree.ClassNode node, String name) {
        var writer = new org.objectweb.asm.ClassWriter(0);
        node.accept(writer);
        byte[] before = writer.toByteArray(), after = patcher.apply(name, before);
        if (java.util.Arrays.equals(before, after)) return;
        var out = new org.objectweb.asm.tree.ClassNode();
        new org.objectweb.asm.ClassReader(after).accept(out, 0);
        LegacyRelocator.copy(out, node);
    }
}
