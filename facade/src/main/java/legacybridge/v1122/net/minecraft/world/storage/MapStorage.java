package legacybridge.v1122.net.minecraft.world.storage;

import legacybridge.v1122.net.minecraft.nbt.CompressedStreamTools;
import legacybridge.v1122.net.minecraft.nbt.NBTTagCompound;

/**
 * 1.12.2's saved-data store: each WorldSavedData is a compressed NBT file {"data": ...} named after it, as 1.12.2 wrote
 * them, in a folder of the world save the backend chooses (one store per folder). A null folder keeps data in memory only
 * (client worlds). Data is written when the world saves (MapStorage.saveAll from the backend).
 */
@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class MapStorage {
    private static final java.util.Map<java.nio.file.Path, MapStorage> STORES = new java.util.concurrent.ConcurrentHashMap<>();
    private final java.nio.file.Path dir;
    private final java.util.Map<String, WorldSavedData> loaded = new java.util.LinkedHashMap<>();

    public MapStorage(java.nio.file.Path dir) { this.dir = dir; }
    protected MapStorage() { this(null); }

    /** The store for a save folder (one per folder; null: in memory). */
    public static MapStorage forDir(java.nio.file.Path dir) { return dir == null ? new MapStorage(null) : STORES.computeIfAbsent(dir, MapStorage::new); }
    /** Write every store's changed data (the world saves). */
    public static void saveAll() { for (MapStorage s : STORES.values()) s.func_75744_a(); }
    /** Save and forget all stores (the server stops; the next world gets its own). */
    public static void closeAll() { saveAll(); STORES.clear(); }

    /** getOrLoadData: kept, or read from its file through the class's (String) constructor; null if never saved */
    public synchronized WorldSavedData func_75742_a(Class clazz, String name) {
        WorldSavedData d = loaded.get(name);
        if (d != null || dir == null) return d;
        java.nio.file.Path f = dir.resolve(name + ".dat");
        if (!java.nio.file.Files.exists(f)) return null;
        try (var in = java.nio.file.Files.newInputStream(f)) {
            d = (WorldSavedData) clazz.getConstructor(String.class).newInstance(name);
            d.func_76184_a(CompressedStreamTools.func_74796_a(in).func_74775_l("data"));
        } catch (Exception e) {
            org.apache.logging.log4j.LogManager.getLogger("LegacyBridge").error("Could not load legacy saved data {} from {}", name, f, e);
            return null;
        }
        loaded.put(name, d);
        return d;
    }

    /** setData */
    public synchronized void func_75745_a(String name, WorldSavedData data) { loaded.put(name, data); }

    /** saveAllData: write each changed entry */
    public synchronized void func_75744_a() {
        if (dir == null) return;
        for (WorldSavedData d : loaded.values()) {
            if (!d.func_76188_b()) continue;
            java.nio.file.Path f = dir.resolve(d.field_76190_i + ".dat"), tmp = dir.resolve(d.field_76190_i + ".dat.tmp");
            try {
                java.nio.file.Files.createDirectories(dir);
                NBTTagCompound root = new NBTTagCompound();
                root.func_74782_a("data", d.func_189551_b(new NBTTagCompound()));
                try (var out = java.nio.file.Files.newOutputStream(tmp)) { CompressedStreamTools.func_74799_a(root, out); }
                java.nio.file.Files.move(tmp, f, java.nio.file.StandardCopyOption.REPLACE_EXISTING, java.nio.file.StandardCopyOption.ATOMIC_MOVE);
                d.func_76186_a(false);
            } catch (Exception e) {
                org.apache.logging.log4j.LogManager.getLogger("LegacyBridge").error("Could not save legacy saved data {} to {}", d.field_76190_i, f, e);
            }
        }
    }
}
