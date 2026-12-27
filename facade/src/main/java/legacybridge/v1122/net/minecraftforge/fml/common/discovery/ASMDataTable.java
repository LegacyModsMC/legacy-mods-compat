package legacybridge.v1122.net.minecraftforge.fml.common.discovery;

/**
 * 1.12.2 FML's table of annotated classes, answered from the bridge's own jar scan (class-level annotations of every constructed mod).
 * shortcut: class-level annotations only, no annotation values and no field/method annotations (getObjectName is null);
 * upgrade when a mod reads those.
 */
@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class ASMDataTable {
    public ASMDataTable() {}

    public java.util.Set getAll(java.lang.String annotationName) {
        java.util.Set<ASMData> out = new java.util.LinkedHashSet<>();
        for (Class<?> c : legacybridge.facade.lifecycle.LegacyLifecycle.annotatedClasses("L" + annotationName.replace('.', '/') + ";"))
            out.add(new ASMData(c, annotationName));
        return out;
    }

    public static class ASMData implements java.lang.Cloneable {
        private final Class<?> cls;
        private final String annotation;
        ASMData(Class<?> cls, String annotation) { this.cls = cls; this.annotation = annotation; }
        protected ASMData() { this(Object.class, ""); }

        public legacybridge.v1122.net.minecraftforge.fml.common.discovery.ModCandidate getCandidate() {
            java.io.File jar = null;
            try { jar = new java.io.File(cls.getProtectionDomain().getCodeSource().getLocation().toURI()); } catch (Exception e) { /* in-memory jar: no file */ }
            return new legacybridge.v1122.net.minecraftforge.fml.common.discovery.ModCandidate(jar);
        }
        public java.lang.String getAnnotationName() { return annotation; }
        public java.lang.String getClassName() { return cls.getName(); }
        public java.lang.String getObjectName() { return cls.getName(); }
        public java.util.Map getAnnotationInfo() { return new java.util.HashMap(); }
        public legacybridge.v1122.net.minecraftforge.fml.common.discovery.ASMDataTable.ASMData copy(java.util.Map p0) { return this; }
    }
}
