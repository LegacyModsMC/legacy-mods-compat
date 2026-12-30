package legacybridge.facade.lifecycle;

import legacybridge.facade.backend.Backend;
import legacybridge.v1122.net.minecraft.launchwrapper.IClassTransformer;
import legacybridge.v1122.net.minecraft.launchwrapper.Launch;
import legacybridge.v1122.net.minecraftforge.fml.common.DummyModContainer;
import legacybridge.v1122.net.minecraftforge.fml.common.LoadController;
import legacybridge.v1122.net.minecraftforge.fml.common.Loader;
import legacybridge.v1122.net.minecraftforge.fml.common.event.FMLConstructionEvent;
import legacybridge.v1122.net.minecraftforge.fml.relauncher.IFMLCallHook;
import legacybridge.v1122.net.minecraftforge.fml.relauncher.IFMLLoadingPlugin;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.File;
import java.util.*;
import java.util.function.BiFunction;

/**
 * 1.12.2 FML's loading plugins ("coremods"): started before any mod, in the game's own class loader as FML did, so the plugin a mod
 * asks about later is the same one. Their transformers get every mod class (already relocated, like their own name constants).
 * They never get Minecraft's classes: ours have other method bodies, so injection points would not match.
 * shortcut: getAccessTransformerClass and @DependsOn are ignored; add them when a mod needs one.
 */
public final class LegacyCoremods {
    private LegacyCoremods() {}
    private static final Logger LOG = LogManager.getLogger("LegacyBridge");

    /** Plugin class -> its jar. A plugin that can't start is logged and left out. */
    public static void start(Map<String, String> plugins) {
        ClassLoader game = LegacyCoremods.class.getClassLoader();
        File gameDir = Backend.Holder.get().configDir().toAbsolutePath().getParent().toFile();
        record Started(IFMLLoadingPlugin plugin, String jar, int order) {}
        List<Started> started = new ArrayList<>();
        plugins.forEach((name, jar) -> attempt(name, () -> {
            Class<?> c = Class.forName(name, true, game);
            var out = c.getAnnotation(IFMLLoadingPlugin.TransformerExclusions.class);
            if (out != null) for (String p : out.value()) if (!p.isEmpty()) Launch.classLoader.addTransformerExclusion(p);
            var index = c.getAnnotation(IFMLLoadingPlugin.SortingIndex.class);
            started.add(new Started((IFMLLoadingPlugin) c.getDeclaredConstructor().newInstance(), jar, index == null ? 0 : index.value()));
        }));
        started.sort(Comparator.comparingInt(Started::order));
        for (Started s : started) attempt(s.plugin.getClass().getName(), () -> {
            String[] transformers = s.plugin.getASMTransformerClass();
            if (transformers != null) for (String t : transformers) Launch.classLoader.registerTransformer(t);
            Map<String, Object> data = new HashMap<>();
            data.put("mcLocation", gameDir);
            data.put("coremodList", started.stream().map(Started::plugin).toList());
            data.put("runtimeDeobfuscationEnabled", true); // mods use SRG names, as in a player's 1.12.2 game
            data.put("coremodLocation", new File(s.jar));
            s.plugin.injectData(data);
            if (s.plugin.getSetupClass() != null) {
                data.put("classLoader", Launch.classLoader);
                var hook = (IFMLCallHook) Class.forName(s.plugin.getSetupClass(), true, game).getDeclaredConstructor().newInstance();
                hook.injectData(data);
                hook.call();
            }
            String container = s.plugin.getModContainerClass();
            if (container != null) {
                var c = (DummyModContainer) Class.forName(container, true, game).getDeclaredConstructor().newInstance();
                var mod = new LegacyModContainer(c.getModId(), c.getName(), c.getVersion(), new File(s.jar));
                mod.setMod(c);
                Loader.instance().registerLegacyMod(mod);
                if (c.registerBus(mod.bus(), new LoadController())) mod.postToBus(new FMLConstructionEvent());
            }
            LOG.info("started loading plugin {} ({} class transformers in all)", s.plugin.getClass().getName(), Launch.classLoader.getTransformers().size());
        });
    }

    /** What the loader runs each mod class through: dotted name, bytes -> bytes. */
    public static BiFunction<String, byte[], byte[]> transformer() {
        return (name, bytes) -> {
            if (Launch.classLoader.excluded(name)) return bytes;
            for (IClassTransformer t : Launch.classLoader.getTransformers()) {
                try {
                    byte[] now = t.transform(name, name, bytes);
                    if (now != null) bytes = now;
                } catch (Throwable e) { LOG.error("class transformer {} failed on {}; the class keeps what it had", t.getClass().getName(), name, e); }
            }
            return bytes;
        };
    }

    private interface Step { void run() throws Throwable; }
    private static void attempt(String plugin, Step step) {
        try { step.run(); } catch (Throwable e) { LOG.error("loading plugin {} failed", plugin, e); }
    }
}
