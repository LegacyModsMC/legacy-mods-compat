package legacybridge.v1122.net.minecraft.launchwrapper;

/** 1.12.2's transforming class loader. Mods only read class bytes through it (CodeChickenLib's ObfMapping); there are no transformers here. */
public class LaunchClassLoader extends java.net.URLClassLoader {
    public LaunchClassLoader() { super(new java.net.URL[0], LaunchClassLoader.class.getClassLoader()); }
    /** null for Minecraft's and Forge's own classes: here they are SRG-named and relocated, so CodeChickenLib's ObfMapping must see an obfuscated environment (it tests for net.minecraft.world.World). */
    public byte[] getClassBytes(String name) {
        // the relocator rewrites the class-name strings of mods to the facade names, so both spellings count
        String n = name.startsWith("legacybridge.v1122.") ? name.substring("legacybridge.v1122.".length()) : name;
        if (n.startsWith("net.minecraft.") || n.startsWith("net.minecraftforge.")) return null;
        try (var in = getResourceAsStream(name.replace('.', '/') + ".class")) { return in == null ? null : in.readAllBytes(); }
        catch (java.io.IOException e) { return null; }
    }
}
