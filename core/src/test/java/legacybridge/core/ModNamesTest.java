package legacybridge.core;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import java.util.TreeMap;
import java.util.regex.Pattern;
import org.junit.jupiter.api.Test;

/**
 * The bridge fixes behaviour for every mod, so shipped code names a single mod only in the places listed here.
 * Comments don't count, nor do the in-game tests. A failure means: make the fix general, or add the place below with its reason.
 * shortcut: a fixed list of names, so a newly supported mod's name must be added to MOD.
 */
class ModNamesTest {
    private static final Pattern MOD = Pattern.compile("ic2|buildcraft|railcraft|thaumcraft|baubles|mystcraft|forestry|logisticspipes|openblocks|openmods"
        + "|chickens|aether|projecte(?![a-z])|codechicken|chickenbones|chickenchunks|wrcbe|enderstorage|translocators|hatchery|unidict|wanion|gildedgames"
        + "|setycz|gravisuite|gravitation|compactsolars|portalgun|ichunutil|iridium|slimeknights|mocreatures|drzhark|energyconverters|appliedenerg|cofh",
        Pattern.CASE_INSENSITIVE);
    /** Whole files that may name mods: the in-game tests, and ProjectE's values for other mods' recipes. */
    private static final Pattern FREE = Pattern.compile("Legacy(Smoke|Mp|Showcase|MultiplayerTest|IconCheck|EmcRecipes)\\w*\\.java");
    /** LegacyBridgeMod starts the in-game tests and writes their report. */
    private static final Pattern TEST_LINE = Pattern.compile("[sS]moke|SMOKE|LegacyMp|LegacyShowcase");
    /** File -> number of lines that name a mod. */
    private static final Map<String, Integer> ALLOWED = Map.of(
        "Java25Fixes.java", 1, // class patch: iChunUtil's portals
        "Compat.java", 1, // the same iChunUtil patch's error text
        "LegacyPortalView.java", 1); // finds the Portal Gun's own portal tile to draw through
    /** Text first, so that "//" inside it is not taken for a comment. */
    private static final Pattern TEXT_OR_COMMENT = Pattern.compile(
        "(\"\"\"[\\s\\S]*?\"\"\"|\"(?:\\\\.|[^\"\\\\\\n])*+\"|'(?:\\\\.|[^'\\\\\\n])++')|//[^\\n]*|/\\*[\\s\\S]*?\\*/");

    static String withoutComments(String source) {
        return TEXT_OR_COMMENT.matcher(source).replaceAll(m ->
            java.util.regex.Matcher.quoteReplacement(m.group(1) != null ? m.group() : "\n".repeat((int) m.group().chars().filter(c -> c == '\n').count())));
    }

    @Test void commentsAreLeftOutAndTextIsKept() {
        assertEquals("a \"http://ic2\" \n b '\"' ", withoutComments("a \"http://ic2\" /* ic2\n*/ b '\"' // ic2"));
    }

    @Test void modsAreNamedOnlyInAllowedPlaces() throws Exception {
        Path root = Path.of(System.getProperty("legacybridge.modsDir"));
        var found = new TreeMap<String, Integer>();
        var lines = new StringBuilder();
        for (String module : new String[] {"core", "facade", "backend", "backend-loader"}) {
            Path main = root.resolve(module).resolve("src/main");
            if (!Files.isDirectory(main)) continue;
            try (var files = Files.walk(main)) {
                for (Path f : (Iterable<Path>) files.filter(p -> p.toString().matches(".*\\.(java|json|toml|tsv|txt|cfg)")).sorted()::iterator) {
                    String name = f.getFileName().toString();
                    if (FREE.matcher(name).matches()) continue;
                    String text = Files.readString(f);
                    String[] code = (name.endsWith(".java") ? withoutComments(text) : text).split("\n", -1);
                    for (int i = 0; i < code.length; i++) {
                        if (!MOD.matcher(code[i]).find() || name.equals("LegacyBridgeMod.java") && TEST_LINE.matcher(code[i]).find()) continue;
                        found.merge(name, 1, Integer::sum);
                        lines.append('\n').append(root.relativize(f)).append(':').append(i + 1).append(": ").append(code[i].strip());
                    }
                }
            }
        }
        assertEquals(new TreeMap<>(ALLOWED), found, "lines that name a mod changed:" + lines + "\n");
    }
}
