package legacybridge.v1122.net.minecraftforge.fml.common.discovery;

/**
 * 1.12.2 FML's table of annotations, answered from the bridge's own jar scan; no class is loaded for it.
 * shortcut: an enum value is its name (Forge: an EnumHolder), values naming a Minecraft class keep its 1.12.2 name; upgrade when a mod reads those.
 */
@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class ASMDataTable {
    public ASMDataTable() {}

    public java.util.Set getAll(java.lang.String annotationName) {
        java.util.Set<ASMData> out = new java.util.LinkedHashSet<>();
        for (var use : legacybridge.facade.lifecycle.LegacyLifecycle.annotationUses("L" + legacyName(annotationName).replace('.', '/') + ";"))
            out.add(new ASMData(use, annotationName));
        return out;
    }
    /** Mods' class names were relocated, the scan holds the jar's own. */
    private static String legacyName(String n) { return n.startsWith("legacybridge.v1122.") ? n.substring("legacybridge.v1122.".length()) : n; }

    public static class ASMData implements java.lang.Cloneable {
        private final legacybridge.facade.lifecycle.LegacyLifecycle.AnnotationUse use;
        private final String annotation;
        ASMData(legacybridge.facade.lifecycle.LegacyLifecycle.AnnotationUse use, String annotation) { this.use = use; this.annotation = annotation; }

        public legacybridge.v1122.net.minecraftforge.fml.common.discovery.ModCandidate getCandidate() {
            return new legacybridge.v1122.net.minecraftforge.fml.common.discovery.ModCandidate(use.mod().getSource());
        }
        public java.lang.String getAnnotationName() { return annotation; }
        public java.lang.String getClassName() { return use.className(); }
        public java.lang.String getObjectName() { return use.member() == null ? use.className() : use.member(); }
        public java.util.Map getAnnotationInfo() { return use.values(); }
        public legacybridge.v1122.net.minecraftforge.fml.common.discovery.ASMDataTable.ASMData copy(java.util.Map p0) { return this; }
    }
    // ---- added by tools/stubgen --merge
    public java.util.Set getCandidatesFor(java.lang.String p0) {
        legacybridge.facade.Stub.hit("ASMDataTable.getCandidatesFor(Ljava/lang/String;)Ljava/util/Set;");
        return null;
    }
}
