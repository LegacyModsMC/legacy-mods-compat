package legacybridge.v1122.net.minecraftforge.fml.relauncher;

/** 1.12.2 FML: a plugin's set-up step (getSetupClass). */
public interface IFMLCallHook extends java.util.concurrent.Callable<Void> {
    void injectData(java.util.Map<String, Object> data);
}
