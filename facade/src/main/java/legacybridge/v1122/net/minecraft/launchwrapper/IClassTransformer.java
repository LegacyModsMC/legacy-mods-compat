package legacybridge.v1122.net.minecraft.launchwrapper;

/** 1.12.2: changes a class's bytes as it loads; null or the same bytes = no change. */
public interface IClassTransformer {
    byte[] transform(String name, String transformedName, byte[] basicClass);
}
