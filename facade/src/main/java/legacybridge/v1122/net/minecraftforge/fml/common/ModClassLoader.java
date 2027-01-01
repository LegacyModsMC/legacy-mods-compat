package legacybridge.v1122.net.minecraftforge.fml.common;

public class ModClassLoader extends java.net.URLClassLoader {
    public void addFile(java.io.File f) {
        try { addURL(f.toURI().toURL()); } catch (java.net.MalformedURLException e) { throw new IllegalArgumentException(e); }
    }
    public boolean containsSource(java.io.File f) { try { return java.util.Arrays.asList(getURLs()).contains(f.toURI().toURL()); } catch (java.net.MalformedURLException e) { return false; } }
    protected ModClassLoader() { super(new java.net.URL[0], ModClassLoader.class.getClassLoader()); }
}
