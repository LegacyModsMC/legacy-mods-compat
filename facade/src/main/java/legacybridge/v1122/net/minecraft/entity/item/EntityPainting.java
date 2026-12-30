package legacybridge.v1122.net.minecraft.entity.item;

/** What mods see a painting as. shortcut: one block big, whatever its picture. */
public class EntityPainting extends legacybridge.v1122.net.minecraft.entity.EntityHanging {
    public EntityPainting(legacybridge.v1122.net.minecraft.world.World p0) {
        super(p0);
    }
    protected EntityPainting() {}
    @Override public int func_82329_d() { return 16; }
    @Override public int func_82330_g() { return 16; }
    @Override public void func_110128_b(legacybridge.v1122.net.minecraft.entity.Entity breaker) {}
    @Override public void func_184523_o() {}
}
