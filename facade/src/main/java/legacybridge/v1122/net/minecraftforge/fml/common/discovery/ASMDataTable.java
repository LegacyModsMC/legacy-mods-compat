package legacybridge.v1122.net.minecraftforge.fml.common.discovery;

import legacybridge.facade.lifecycle.LegacyLifecycle;

/**
 * 1.12.2 FML's table of annotations, answered from the bridge's own jar scan; no class is loaded for it.
 * shortcut: an enum value is its name (Forge: an EnumHolder), values naming a Minecraft class keep its 1.12.2 name; upgrade when a mod reads those.
 */
public class ASMDataTable {
    public ASMDataTable() {}

    public java.util.Set getAll(String annotationName) {
        java.util.Set<ASMData> out = new java.util.LinkedHashSet<>();
        for (var use : LegacyLifecycle.annotationUses("L" + legacyName(annotationName).replace('.', '/') + ";"))
            out.add(new ASMData(use, annotationName));
        return out;
    }
    /** Mods' class names were relocated, the scan holds the jar's own. */
    private static String legacyName(String n) { return n.startsWith("legacybridge.v1122.") ? n.substring("legacybridge.v1122.".length()) : n; }

    public static class ASMData implements Cloneable {
        private final LegacyLifecycle.AnnotationUse use;
        private final String annotation;
        ASMData(LegacyLifecycle.AnnotationUse use, String annotation) { this.use = use; this.annotation = annotation; }

        public ModCandidate getCandidate() {
            return new ModCandidate(use.mod().getSource());
        }
        public String getAnnotationName() { return annotation; }
        public String getClassName() { return use.className(); }
        public String getObjectName() { return use.member() == null ? use.className() : use.member(); }
        public java.util.Map getAnnotationInfo() { return use.values(); }
        public ASMDataTable.ASMData copy(java.util.Map p0) { return this; }
    }
}
