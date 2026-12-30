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
    protected MapStorage() { this((java.nio.file.Path) null); }

    /** The store for a save folder (one per folder; null: in memory). */
    public static MapStorage forDir(java.nio.file.Path dir) { return dir == null ? new MapStorage((java.nio.file.Path) null) : STORES.computeIfAbsent(dir, d -> new MapStorage(d)); }
    /** Write every store's changed data (the world saves). */
    public static void saveAll() { for (MapStorage s : STORES.values()) s.func_75744_a(); }
    /** Save and forget all stores (the server stops; the next world gets its own). */
    public static void closeAll() { saveAll(); STORES.clear(); }

    /** Save and forget one store (its dimension unloads). */
    public static void close(MapStorage store) { store.func_75744_a(); STORES.values().remove(store); }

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

    /** getMapFileFromName; null in a client's world */
    public java.io.File legacyBridgeFile(String name) {
        if (dir == null) return null;
        dir.toFile().mkdirs();
        return dir.resolve(name + ".dat").toFile();
    }

    /** getUniqueDataId: 0, 1, 2... for each name, never given twice in a world */
    public synchronized int func_75743_a(String key) {
        var ids = (Ids) func_75742_a(Ids.class, "idcounts");
        if (ids == null) func_75745_a("idcounts", ids = new Ids("idcounts"));
        int id = ids.last.func_74764_b(key) ? ids.last.func_74762_e(key) + 1 : 0;
        ids.last.func_74768_a(key, id);
        ids.func_76185_a();
        return id;
    }
    public static class Ids extends WorldSavedData {
        NBTTagCompound last = new NBTTagCompound();
        public Ids(String name) { super(name); }
        @Override public void func_76184_a(NBTTagCompound nbt) { last = nbt; }
        @Override public NBTTagCompound func_189551_b(NBTTagCompound nbt) { return last; }
    }

    /** setData */
    public synchronized void func_75745_a(String name, WorldSavedData data) { loaded.put(name, data); }

    /** saveAllData: write each changed entry */
    public synchronized void func_75744_a() {
        if (dir == null) return;
        for (WorldSavedData d : loaded.values()) if (d.func_76188_b()) func_75747_a(d);
    }
    /** saveData: write one now */
    public synchronized void func_75747_a(WorldSavedData d) {
        if (dir == null) return;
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
    // ---- added by tools/stubgen --merge
    public MapStorage(legacybridge.v1122.net.minecraft.world.storage.ISaveHandler p0) {
        this((java.nio.file.Path) null); // a mod's own store (a client's copy): in memory
    }
}
