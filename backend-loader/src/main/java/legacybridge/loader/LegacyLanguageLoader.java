package legacybridge.loader;

import net.neoforged.fml.ModContainer;
import net.neoforged.fml.ModLoadingException;
import net.neoforged.neoforgespi.language.IModInfo;
import net.neoforged.neoforgespi.language.IModLanguageLoader;
import net.neoforged.neoforgespi.language.ModFileScanData;

/** modLoader="legacybridge": creates containers for 1.12.2 mods. */
public final class LegacyLanguageLoader implements IModLanguageLoader {
    @Override public String name() { return LegacyModFileReader.LANGUAGE; }
    @Override public String version() { return "1"; }

    @Override
    public ModContainer loadMod(IModInfo info, ModFileScanData scan, ModuleLayer layer) throws ModLoadingException {
        return new LegacyModContainer(info, layer);
    }
}
