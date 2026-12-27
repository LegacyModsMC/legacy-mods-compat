package legacybridge.v1122.net.minecraft.client.resources;

/** 1.12.2's resources of one domain: a stack of packs, the last added wins (D20). Its pack list is found by type (IC2). */
@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class FallbackResourceManager implements IResourceManager {
    protected final java.util.List<IResourcePack> field_110540_a = new java.util.ArrayList<>(); // resourcePacks

    public FallbackResourceManager(legacybridge.v1122.net.minecraft.client.resources.data.MetadataSerializer serializer) {}

    /** addResourcePack */
    public void func_110538_a(IResourcePack pack) { field_110540_a.add(pack); }

    @Override public IResource func_110536_a(legacybridge.v1122.net.minecraft.util.ResourceLocation rl) throws java.io.IOException {
        for (int i = field_110540_a.size() - 1; i >= 0; i--) {
            IResourcePack pack = field_110540_a.get(i);
            if (pack.func_110589_b(rl)) return resource(pack, rl);
        }
        throw new java.io.FileNotFoundException(rl.toString());
    }

    /** getAllResources: every pack's copy, lowest first. */
    @Override public java.util.List func_135056_b(legacybridge.v1122.net.minecraft.util.ResourceLocation rl) throws java.io.IOException {
        java.util.List<IResource> out = new java.util.ArrayList<>();
        for (IResourcePack pack : field_110540_a) if (pack.func_110589_b(rl)) out.add(resource(pack, rl));
        if (out.isEmpty()) throw new java.io.FileNotFoundException(rl.toString());
        return out;
    }

    private static IResource resource(IResourcePack pack, legacybridge.v1122.net.minecraft.util.ResourceLocation rl) throws java.io.IOException {
        java.io.InputStream in = pack.func_110590_a(rl);
        return new IResource() {
            @Override public legacybridge.v1122.net.minecraft.util.ResourceLocation func_177241_a() { return rl; }
            @Override public java.io.InputStream func_110527_b() { return in; }
            @Override public void close() throws java.io.IOException { in.close(); }
        };
    }
}
