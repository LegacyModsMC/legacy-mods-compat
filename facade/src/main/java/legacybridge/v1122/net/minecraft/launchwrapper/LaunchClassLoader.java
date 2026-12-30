package legacybridge.v1122.net.minecraft.launchwrapper;

/** 1.12.2's transforming class loader. Mods read class bytes through it (CodeChickenLib's ObfMapping) and
 * register the transformers that change mod classes (never Minecraft's: see LegacyCoremods). Classes themselves load through the modern loader. */
@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class LaunchClassLoader extends java.net.URLClassLoader {
    // mods find these by reflection, under these names
    private final java.util.List<IClassTransformer> transformers = new java.util.concurrent.CopyOnWriteArrayList<>();
    private final java.util.Map<String, byte[]> resourceCache = new java.util.concurrent.ConcurrentHashMap<>();
    private final java.util.Set<String> invalidClasses = java.util.concurrent.ConcurrentHashMap.newKeySet();
    private final java.util.Set<String> negativeResourceCache = java.util.concurrent.ConcurrentHashMap.newKeySet();
    private final java.util.Set<String> transformerExceptions = java.util.concurrent.ConcurrentHashMap.newKeySet();

    public void registerTransformer(String className) {
        try { transformers.add((IClassTransformer) Class.forName(className, true, getParent()).getDeclaredConstructor().newInstance()); }
        catch (ReflectiveOperationException | LinkageError | RuntimeException e) { org.apache.logging.log4j.LogManager.getLogger("LegacyBridge").error("class transformer {} can't start", className, e); }
    }
    public java.util.List<IClassTransformer> getTransformers() { return java.util.Collections.unmodifiableList(transformers); }
    public void addTransformerExclusion(String prefix) { transformerExceptions.add(prefix); }
    /** True for a class no transformer may see (its own helpers). */
    public boolean excluded(String name) { return transformerExceptions.stream().anyMatch(name::startsWith); }
    public void clearNegativeEntries(java.util.Set<String> names) { negativeResourceCache.removeAll(names); }
    @Override public void addURL(java.net.URL url) { super.addURL(url); }

    /** Gives a mod class's bytes the names it is loaded with (set by the loader). */
    public java.util.function.BiFunction<String, byte[], byte[]> legacyBridgeRelocator = (name, bytes) -> bytes;
    private byte[] runTransformers(String name, String transformedName, byte[] bytes) { return legacybridge.facade.lifecycle.LegacyCoremods.transformer().apply(transformedName, bytes); }

    /** Has the game load the class of that name from these bytes; false when no mod has its package (set by the loader).
     * shortcut: one the game loaded already stays as it was (1.12.2 threw); throw too if a mod relies on it. */
    public java.util.function.BiPredicate<String, byte[]> legacyBridgeMade = (name, bytes) -> false;
    /** ClassLoader.defineClass for mods that write classes at run time: beside the mod classes of that package, so all of them see it; one with no package only here (Forge Multipart's combined blocks). */
    public Class<?> legacyBridgeDefine(byte[] bytes, int offset, int length) throws ReflectiveOperationException {
        byte[] b = java.util.Arrays.copyOfRange(bytes, offset, offset + length);
        String name = java.lang.classfile.ClassFile.of().parse(b).thisClass().asInternalName().replace('/', '.');
        return legacyBridgeMade.test(name, b) ? Class.forName(name, false, getParent()) : defineClass(name, b, 0, length);
    }
    /** The one that also takes the name, which the bytes hold anyway. */
    public Class<?> legacyBridgeDefine(String name, byte[] bytes, int offset, int length) throws ReflectiveOperationException { return legacyBridgeDefine(bytes, offset, length); }
    /** Open to mods, as 1.12.2's was: a class a mod made here, or any the game has. */
    @Override public Class<?> findClass(String name) throws ClassNotFoundException {
        var made = findLoadedClass(name);
        return made != null ? made : legacybridge.facade.Compat.forName(name, false, getParent());
    }

    public LaunchClassLoader() { super(new java.net.URL[0], LaunchClassLoader.class.getClassLoader()); }
    /** null for Minecraft's and Forge's own classes: here they are SRG-named and relocated, so CodeChickenLib's ObfMapping must see an obfuscated environment (it tests for net.minecraft.world.World). */
    public byte[] getClassBytes(String name) {
        // the relocator rewrites the class-name strings of mods to the facade names, so both spellings count
        String n = name.startsWith("legacybridge.v1122.") ? name.substring("legacybridge.v1122.".length()) : name;
        if (n.startsWith("net.minecraft.") || n.startsWith("net.minecraftforge.")) return null;
        try (var in = getResourceAsStream(name.replace('.', '/') + ".class")) { return in == null ? null : legacyBridgeRelocator.apply(name.replace('/', '.'), in.readAllBytes()); }
        catch (java.io.IOException e) { return null; }
    }
}
