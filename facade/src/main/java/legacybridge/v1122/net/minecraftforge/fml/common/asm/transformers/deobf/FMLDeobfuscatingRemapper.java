package legacybridge.v1122.net.minecraftforge.fml.common.asm.transformers.deobf;

/** The bridge runs SRG-named code everywhere, so 1.12.2's obf to SRG remapper is the identity (CodeChickenLib's ObfMapping asks it). */
public class FMLDeobfuscatingRemapper extends org.objectweb.asm.commons.Remapper {
    public static final FMLDeobfuscatingRemapper INSTANCE = new FMLDeobfuscatingRemapper();
    // read by reflection (CodeChickenLib's ObfMapping builds its lookup from them); empty: every name is already SRG
    private final java.util.Map<String, java.util.Map<String, String>> rawFieldMaps = new java.util.HashMap<>(), rawMethodMaps = new java.util.HashMap<>();
    public String map(String typeName) { return typeName; }
    public String unmap(String typeName) { return typeName; }
    public String mapFieldName(String owner, String name, String desc) { return name; }
    public String mapMethodName(String owner, String name, String desc) { return name; }
    protected FMLDeobfuscatingRemapper() {}
}
