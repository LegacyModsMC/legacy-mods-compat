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
    // ---- added by tools/stubgen --merge
    public void setupLoadOnly(java.lang.String p0, boolean p1) {
        legacybridge.facade.Stub.hit("FMLDeobfuscatingRemapper.setupLoadOnly(Ljava/lang/String;Z)V");
    }
    public void setup(java.io.File p0, legacybridge.v1122.net.minecraft.launchwrapper.LaunchClassLoader p1, java.lang.String p2) {
        legacybridge.facade.Stub.hit("FMLDeobfuscatingRemapper.setup(Ljava/io/File;Lnet/minecraft/launchwrapper/LaunchClassLoader;Ljava/lang/String;)V");
    }
    public boolean isRemappedClass(java.lang.String p0) {
        legacybridge.facade.Stub.hit("FMLDeobfuscatingRemapper.isRemappedClass(Ljava/lang/String;)Z");
        return false;
    }
    public void parseField(java.lang.String[] p0) {
        legacybridge.facade.Stub.hit("FMLDeobfuscatingRemapper.parseField([Ljava/lang/String;)V");
    }
    public java.lang.String getFieldType(java.lang.String p0, java.lang.String p1) {
        legacybridge.facade.Stub.hit("FMLDeobfuscatingRemapper.getFieldType(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;");
        return null;
    }
    public void parseClass(com.google.common.collect.ImmutableBiMap.Builder p0, java.lang.String[] p1) {
        legacybridge.facade.Stub.hit("FMLDeobfuscatingRemapper.parseClass(Lcom/google/common/collect/ImmutableBiMap$Builder;[Ljava/lang/String;)V");
    }
    public void parseMethod(java.lang.String[] p0) {
        legacybridge.facade.Stub.hit("FMLDeobfuscatingRemapper.parseMethod([Ljava/lang/String;)V");
    }
    public java.lang.String mapMemberFieldName(java.lang.String p0, java.lang.String p1, java.lang.String p2) {
        legacybridge.facade.Stub.hit("FMLDeobfuscatingRemapper.mapMemberFieldName(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;");
        return null;
    }
    public void storeMemberFieldMapping(java.lang.String p0, java.lang.String p1, java.lang.String p2, java.lang.String p3) {
        legacybridge.facade.Stub.hit("FMLDeobfuscatingRemapper.storeMemberFieldMapping(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)V");
    }
    public java.lang.String mapFieldName(java.lang.String p0, java.lang.String p1, java.lang.String p2, boolean p3) {
        legacybridge.facade.Stub.hit("FMLDeobfuscatingRemapper.mapFieldName(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Z)Ljava/lang/String;");
        return null;
    }
    public java.lang.String mapSignature(java.lang.String p0, boolean p1) {
        legacybridge.facade.Stub.hit("FMLDeobfuscatingRemapper.mapSignature(Ljava/lang/String;Z)Ljava/lang/String;");
        return null;
    }
    public java.util.Map getRawFieldMap(java.lang.String p0) {
        legacybridge.facade.Stub.hit("FMLDeobfuscatingRemapper.getRawFieldMap(Ljava/lang/String;)Ljava/util/Map;");
        return null;
    }
    public java.util.Map getFieldMap(java.lang.String p0, boolean p1) {
        legacybridge.facade.Stub.hit("FMLDeobfuscatingRemapper.getFieldMap(Ljava/lang/String;Z)Ljava/util/Map;");
        return null;
    }
    public java.util.Map getMethodMap(java.lang.String p0) {
        legacybridge.facade.Stub.hit("FMLDeobfuscatingRemapper.getMethodMap(Ljava/lang/String;)Ljava/util/Map;");
        return null;
    }
    public void findAndMergeSuperMaps(java.lang.String p0) {
        legacybridge.facade.Stub.hit("FMLDeobfuscatingRemapper.findAndMergeSuperMaps(Ljava/lang/String;)V");
    }
    public void mergeSuperMaps(java.lang.String p0, java.lang.String p1, java.lang.String[] p2) {
        legacybridge.facade.Stub.hit("FMLDeobfuscatingRemapper.mergeSuperMaps(Ljava/lang/String;Ljava/lang/String;[Ljava/lang/String;)V");
    }
    public java.util.Set getObfedClasses() {
        legacybridge.facade.Stub.hit("FMLDeobfuscatingRemapper.getObfedClasses()Ljava/util/Set;");
        return null;
    }
    public java.lang.String getStaticFieldType(java.lang.String p0, java.lang.String p1, java.lang.String p2, java.lang.String p3) {
        legacybridge.facade.Stub.hit("FMLDeobfuscatingRemapper.getStaticFieldType(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;");
        return null;
    }
}
