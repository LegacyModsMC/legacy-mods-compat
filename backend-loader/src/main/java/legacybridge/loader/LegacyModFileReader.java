package legacybridge.loader;

import com.electronwill.nightconfig.core.Config;
import legacybridge.core.scan.LegacyModScanner;
import legacybridge.core.scan.LegacyModScanner.ModDeclaration;
import legacybridge.core.scan.LegacyModScanner.ScanResult;
import net.neoforged.fml.jarcontents.JarContents;
import net.neoforged.fml.loading.moddiscovery.ModFile;
import net.neoforged.fml.loading.moddiscovery.ModFileInfo;
import net.neoforged.fml.loading.moddiscovery.NightConfigWrapper;
import net.neoforged.neoforgespi.language.IModFileInfo;
import net.neoforged.neoforgespi.locating.IModFile;
import net.neoforged.neoforgespi.locating.IModFileReader;
import net.neoforged.neoforgespi.locating.ModFileDiscoveryAttributes;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * Claims Forge 1.12.2 mod jars (mcmod.info and no modern metadata) dropped into mods/.
 * Serves the ORIGINAL jar, minus its signature files, as a mod file whose metadata is generated
 * in memory from mcmod.info / @Mod. Nothing is written to disk (hard constraint 1).
 */
public final class LegacyModFileReader implements IModFileReader {
    static final Logger LOG = LoggerFactory.getLogger("LegacyBridge/Loader");
    public static final String LANGUAGE = "legacybridge";

    @Override
    public int getPriority() {
        return 100; // ahead of FML's own reader (0), which would only warn "old Forge mod"
    }

    @Override
    public IModFile read(JarContents jar, ModFileDiscoveryAttributes attributes) {
        // IC2 Classic ships no mcmod.info, only FML's annotation cache; its @Mod is found by the scan below
        if (!(jar.containsFile("mcmod.info") || jar.containsFile("META-INF/fml_cache_annotation.json")) || jar.containsFile("META-INF/neoforge.mods.toml")) return null;
        Path path = jar.getPrimaryPath();
        ScanResult scan;
        try {
            scan = LegacyModScanner.scan(path, d -> path.equals(LegacyJars.CONTAINED.computeIfAbsent(d, k -> path)));
        } catch (IOException e) {
            LOG.error("Could not scan legacy jar {}", path, e);
            return null;
        }
        if (scan.mods().isEmpty()) return null;

        try {
            // Signed jars (IC2): drop signature files so in-memory rewriting can't trip JAR verification. Java's own classes: see inJava.
            var parts = new ArrayList<JarContents.FilteredPath>();
            parts.add(new JarContents.FilteredPath(path,
                    rel -> !(rel.startsWith("META-INF/") && (rel.endsWith(".SF") || rel.endsWith(".DSA") || rel.endsWith(".RSA") || rel.endsWith(".EC"))) && !inJava(rel)));
            if (!scan.contained().isEmpty()) {
                var outer = java.nio.file.FileSystems.newFileSystem(path); // read in place, open as long as the game runs
                for (String d : scan.contained())
                    parts.add(new JarContents.FilteredPath(java.nio.file.FileSystems.newFileSystem(outer.getPath("/" + d)).getPath("/"), rel -> !rel.startsWith("META-INF/") && !inJava(rel)));
            }
            JarContents filtered = JarContents.ofFilteredPaths(parts);
            IModFile file = IModFile.create(filtered, f -> buildInfo(f, scan), IModFile.Type.MOD, attributes);
            jar.close(); // we replaced it; FML owns `filtered` from here on
            LegacyJars.PACKAGES.addAll(scan.packages());
            scan.accessTransformers().forEach(LegacyJars.ACCESS::add);
            for (ModDeclaration m : scan.mods()) LegacyJars.BY_MOD_ID.put(m.modId(), scan);
            LOG.info("Claimed legacy 1.12.2 jar {} ({} classes, mods {})", path.getFileName(), scan.classCount(),
                    scan.mods().stream().map(ModDeclaration::modId).toList());
            return file;
        } catch (Exception e) {
            LOG.error("Failed to create legacy mod file for {}", path, e);
            return null;
        }
    }

    /** Java's own packages: a jar's copy of one (Mo' Creatures: javax.xml.namespace) stops the module system; Java's is used, as 1.12.2's class loader did. */
    private static final java.util.Set<String> JAVA = ModuleLayer.boot().modules().stream().filter(m -> m.getName().startsWith("java.") || m.getName().startsWith("jdk."))
            .flatMap(m -> m.getPackages().stream()).map(n -> n.replace('.', '/')).collect(java.util.stream.Collectors.toUnmodifiableSet());

    static boolean inJava(String path) { return path.endsWith(".class") && path.indexOf('/') > 0 && JAVA.contains(path.substring(0, path.lastIndexOf('/'))); }

    static String modern(String legacyId) { return legacyId.replace('-', '_'); }

    /** Same approach as FML's MinecraftModInfo: an in-memory config instead of neoforge.mods.toml. */
    static IModFileInfo buildInfo(IModFile file, ScanResult scan) {
        Config conf = Config.inMemory();
        conf.set("modLoader", LANGUAGE);
        conf.set("loaderVersion", "[1,)");
        conf.set("license", "See the original mod");
        List<Config> mods = new ArrayList<>();
        for (ModDeclaration m : scan.mods()) {
            Config mc = Config.inMemory();
            var info = scan.infoFor(m.modId());
            mc.set("modId", modern(m.modId()));
            // FML requires a valid version; 1.12 versions like "2.8.222-ex112" are fine as Maven versions
            mc.set("version", m.string("version").or(() -> info.map(i -> i.has("version") ? i.get("version").getAsString() : null)).orElse("0.0.0"));
            mc.set("displayName", m.string("name").orElse(m.modId()) + " (1.12.2 via Legacy Mods Compat)");
            mc.set("description", info.map(i -> i.has("description") ? i.get("description").getAsString() : "").orElse(""));
            mods.add(mc);
        }
        conf.set("mods", mods);
        // 1.12.2 dependency strings -> modern dependency entries, so NeoForge orders and validates them.
        // forge/minecraft/FML/mcp were implicit in 1.12.2 and are provided by Legacy Mods Compat itself.
        Config deps = Config.inMemory();
        for (ModDeclaration m : scan.mods()) {
            List<Config> list = new ArrayList<>();
            for (var d : m.dependencies()) {
                if (java.util.Set.of("forge", "minecraft", "FML", "mcp").contains(d.modId()) || scan.madeByPlugin(d.modId())) continue;
                Config dc = Config.inMemory();
                dc.set("modId", modern(d.modId()));
                dc.set("type", d.required() ? "required" : "optional");
                dc.set("versionRange", d.versionRange().isEmpty() ? "*" : d.versionRange());
                dc.set("ordering", d.ordering().equals("after") ? "AFTER" : d.ordering().equals("before") ? "BEFORE" : "NONE");
                dc.set("side", "BOTH");
                list.add(dc);
            }
            if (!list.isEmpty()) deps.set(modern(m.modId()), list);
        }
        conf.set("dependencies", deps);
        NightConfigWrapper wrapper = new NightConfigWrapper(conf);
        return new ModFileInfo((ModFile) file, wrapper, wrapper::setFile, List.of());
    }
}
