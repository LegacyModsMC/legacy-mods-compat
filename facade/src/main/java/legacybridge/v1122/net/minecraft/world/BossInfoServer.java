package legacybridge.v1122.net.minecraft.world;

public class BossInfoServer extends BossInfo {
    public BossInfoServer(legacybridge.v1122.net.minecraft.util.text.ITextComponent p0, BossInfo.Color p1, BossInfo.Overlay p2) { bar = legacybridge.facade.backend.Backend.Holder.get().bossBar(p0.func_150254_d(), p1.name(), p2.name()); }
    /** setPercent */
    public void func_186735_a(float p0) { if (bar != null) bar.progress(p0); }
    /** setDarkenSky */
    public BossInfo func_186741_a(boolean p0) {
        if (bar != null) bar.darkenSky(p0);
        return this;
    }
    /** setName */
    public void func_186739_a(legacybridge.v1122.net.minecraft.util.text.ITextComponent p0) { if (bar != null) bar.name(p0.func_150254_d()); }
    /** addPlayer */
    public void func_186760_a(legacybridge.v1122.net.minecraft.entity.player.EntityPlayerMP p0) { if (bar != null) bar.player(p0.func_110124_au(), true); }
    /** removePlayer */
    public void func_186761_b(legacybridge.v1122.net.minecraft.entity.player.EntityPlayerMP p0) { if (bar != null) bar.player(p0.func_110124_au(), false); }
    protected BossInfoServer() {}
    private legacybridge.facade.backend.Backend.BossBar bar;
}
