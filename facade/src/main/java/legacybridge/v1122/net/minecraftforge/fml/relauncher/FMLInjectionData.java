package legacybridge.v1122.net.minecraftforge.fml.relauncher;

/** What FML's launch injected: version numbers, then the game folder at [6] (CodeChickenLib reads it). */
public class FMLInjectionData {
    public static Object[] data() {
        java.io.File home = legacybridge.facade.backend.Backend.Holder.get().configDir().toAbsolutePath().getParent().toFile();
        return new Object[] {14, 23, 5, 2860, "1.12.2", "snapshot_20171003", home, new java.util.ArrayList<String>()};
    }
    protected FMLInjectionData() {}
}
