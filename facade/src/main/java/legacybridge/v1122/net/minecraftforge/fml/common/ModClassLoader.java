// GENERATED STUB by tools/stubgen from the 1.12.2 API surface used by the target mods.
// Edit freely: stubgen never overwrites an existing file. Unimplemented members call Stub.hit(...).
package legacybridge.v1122.net.minecraftforge.fml.common;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class ModClassLoader extends java.net.URLClassLoader {
    public void addFile(java.io.File f) {
        try { addURL(f.toURI().toURL()); } catch (java.net.MalformedURLException e) { throw new IllegalArgumentException(e); }
    }
    public java.io.File[] getParentSources() {
        legacybridge.facade.Stub.hit("ModClassLoader.getParentSources()[Ljava/io/File;");
        return null;
    }
    public java.util.List getDefaultLibraries() {
        legacybridge.facade.Stub.hit("ModClassLoader.getDefaultLibraries()Ljava/util/List;");
        return null;
    }
    public boolean isDefaultLibrary(java.io.File p0) {
        legacybridge.facade.Stub.hit("ModClassLoader.isDefaultLibrary(Ljava/io/File;)Z");
        return false;
    }
    public void clearNegativeCacheFor(java.util.Set p0) {
        legacybridge.facade.Stub.hit("ModClassLoader.clearNegativeCacheFor(Ljava/util/Set;)V");
    }
    public boolean containsSource(java.io.File f) { try { return java.util.Arrays.asList(getURLs()).contains(f.toURI().toURL()); } catch (java.net.MalformedURLException e) { return false; } }
    protected ModClassLoader() { super(new java.net.URL[0], ModClassLoader.class.getClassLoader()); }
    // ---- added by tools/stubgen --merge
}
