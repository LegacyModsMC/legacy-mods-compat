package legacybridge.v1122.net.minecraft.world.storage;

/** 1.12.2's saved map. shortcut: the land is painted by ItemMap while it is held (LegacyMaps); it has no markers. */
public class MapData extends WorldSavedData {
    /** xCenter, zCenter, dimension, trackingPosition, unlimitedTracking, scale, colors */
    public int field_76201_a, field_76199_b, field_76200_c;
    public boolean field_186210_e, field_191096_f;
    public byte field_76197_d;
    public byte[] field_76198_e = new byte[16384];
    public MapData(String name) { super(name); }
    /** calculateMapCenter */
    public void func_176054_a(double x, double z, int scale) {
        int size = 128 * (1 << scale);
        field_76201_a = (int) Math.floor((x + 64) / size) * size + size / 2 - 64;
        field_76199_b = (int) Math.floor((z + 64) / size) * size + size / 2 - 64;
    }
    @Override public void func_76184_a(legacybridge.v1122.net.minecraft.nbt.NBTTagCompound t) {
        field_76200_c = t.func_74762_e("dimension"); field_76201_a = t.func_74762_e("xCenter"); field_76199_b = t.func_74762_e("zCenter");
        field_76197_d = t.func_74771_c("scale");
        field_186210_e = !t.func_150297_b("trackingPosition", 1) || t.func_74767_n("trackingPosition"); field_191096_f = t.func_74767_n("unlimitedTracking");
        byte[] c = t.func_74770_j("colors");
        if (c.length == 16384) field_76198_e = c;
    }
    @Override public legacybridge.v1122.net.minecraft.nbt.NBTTagCompound func_189551_b(legacybridge.v1122.net.minecraft.nbt.NBTTagCompound t) {
        t.func_74768_a("dimension", field_76200_c); t.func_74768_a("xCenter", field_76201_a); t.func_74768_a("zCenter", field_76199_b);
        t.func_74774_a("scale", field_76197_d); t.func_74773_a("colors", field_76198_e);
        t.func_74757_a("trackingPosition", field_186210_e); t.func_74757_a("unlimitedTracking", field_191096_f);
        return t;
    }
    public legacybridge.v1122.net.minecraft.world.storage.MapData.MapInfo func_82568_a(legacybridge.v1122.net.minecraft.entity.player.EntityPlayer p0) {
        legacybridge.facade.Stub.hit("MapData.func_82568_a(Lnet/minecraft/entity/player/EntityPlayer;)Lnet/minecraft/world/storage/MapData$MapInfo;");
        return null;
    }
    public static class MapInfo {
        protected MapInfo() {}
    }
}
