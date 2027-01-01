package legacybridge.backend;

import com.mojang.brigadier.CommandDispatcher;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.neoforged.fml.ModList;
import net.neoforged.fml.loading.FMLPaths;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Collection;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.TreeSet;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

/**
 * /legacymods report: one zip to attach to a bug report, with the mod list, what failed, the log and the newest crash report.
 * Player names, chat, addresses, UUIDs and the folders above the game's are taken out.
 */
final class LegacyReport {
    private LegacyReport() {}

    static final String FILE = "legacy-mods-report.zip";

    /** A client's own command (it works on any server), and on a dedicated server one for operators. */
    static void register(CommandDispatcher<CommandSourceStack> d, boolean client) {
        d.register(Commands.literal("legacymods")
                .requires(s -> client || s.permissions().hasPermission(net.minecraft.server.permissions.Permissions.COMMANDS_GAMEMASTER))
                .then(Commands.literal("report").executes(ctx -> run(ctx.getSource(), client))));
    }

    private static int run(CommandSourceStack source, boolean client) {
        Path zip = FMLPaths.GAMEDIR.get().resolve(FILE);
        try {
            write(zip, source.getOnlinePlayerNames());
        } catch (IOException | RuntimeException e) {
            LegacyBridgeMod.LOG.error("could not write {}", FILE, e);
            source.sendFailure(Component.literal("Could not write " + FILE + ": " + e.getClass().getSimpleName()));
            return 0;
        }
        var name = Component.literal(FILE);
        if (client) name.withStyle(s -> s.withUnderlined(true).withColor(ChatFormatting.AQUA).withClickEvent(new ClickEvent.OpenFile(zip.toAbsolutePath().getParent())));
        source.sendSystemMessage(Component.literal("Saved ").append(name).append(client ? " in the game folder (click to open it)." : " in the server folder.")
                .append(" Names and addresses are taken out, but look through it before you post it."));
        return 1;
    }

    static void write(Path zip, Collection<String> players) throws IOException {
        Path game = FMLPaths.GAMEDIR.get().toAbsolutePath().normalize();
        var texts = new LinkedHashMap<String, String>();
        texts.put("mods.txt", summary());
        Path log = game.resolve("logs/latest.log"), crash = newest(game.resolve("crash-reports"));
        if (Files.isRegularFile(log)) texts.put("latest.log", read(log));
        if (crash != null) texts.put("newest-crash.txt", read(crash)); // its own name holds only a date
        var names = new TreeSet<>(players);
        for (String t : texts.values()) names.addAll(names(t));
        try (var out = new ZipOutputStream(Files.newOutputStream(zip))) {
            for (var t : texts.entrySet()) {
                out.putNextEntry(new ZipEntry(t.getKey()));
                out.write(clean(t.getValue(), game.toString(), System.getProperty("user.home", ""), names).getBytes(StandardCharsets.UTF_8));
                out.closeEntry();
            }
        }
    }

    /** shortcut: the whole file at once and on the game's thread, cut it when a log of 100 MB turns up. Bad bytes (a mod's own encoding) become '?'-marks. */
    private static String read(Path p) throws IOException { return new String(Files.readAllBytes(p), StandardCharsets.UTF_8); }

    private static Path newest(Path dir) throws IOException {
        if (!Files.isDirectory(dir)) return null;
        try (var files = Files.list(dir)) {
            return files.filter(p -> p.toString().endsWith(".txt")).max(Comparator.comparingLong(p -> p.toFile().lastModified())).orElse(null);
        }
    }

    private static String summary() {
        var b = new StringBuilder("Java " + System.getProperty("java.version") + ", " + System.getProperty("os.name") + " " + System.getProperty("os.arch")
                + ", " + Runtime.getRuntime().maxMemory() / (1 << 20) + " MB for the game\n\nMods that did not load properly:\n");
        LegacyStatus.failures().forEach((id, why) -> b.append("  ").append(id).append(": ").append(why).append('\n'));
        if (LegacyStatus.failures().isEmpty()) b.append("  none\n");
        b.append("\nMods:\n");
        for (var m : ModList.get().getMods())
            b.append("  ").append(m.getModId()).append(' ').append(m.getVersion()).append(LegacyStatus.snapshot().keySet().stream().anyMatch(id -> id.replace('-', '_').equals(m.getModId())) ? " (1.12.2)" : "")
                    .append(" - ").append(m.getOwningFile().getFile().getFileName()).append('\n');
        return b.toString();
    }

    private static final Pattern NAMES = Pattern.compile("Setting user: (\\w+)|UUID of player (\\w+) is|\\b(\\w{1,16}) ?\\[/|: (\\w+) (?:joined|left) the game|\\[CHAT\\] (\\w+) (?:joined|left) the game");

    /** The players a log speaks of. */
    static Collection<String> names(String text) {
        var out = new TreeSet<String>();
        for (Matcher m = NAMES.matcher(text); m.find();)
            for (int i = 1; i <= m.groupCount(); i++) if (m.group(i) != null) out.add(m.group(i));
        return out;
    }

    /** What players wrote: "<name> hello", in a server's log or a client's. */
    private static final Pattern CHAT = Pattern.compile("(?m)^(\\[.*?\\]: (?:\\[[^\\]\\n]+\\] )*)<[^>\\n]+> .*$");
    private static final Pattern ACCOUNT = Pattern.compile("(?i)([/\\\\](?:users|home)[/\\\\]+)[^/\\\\\\s:\"']+");
    /** Of bounded length, or a long run of hex would take minutes. After a slash and before a port or bracket, as Java writes an address: 26.3.0.101 in a jar's path is a version. */
    private static final Pattern ADDRESS = Pattern.compile("/(?:\\d{1,3}(?:\\.\\d{1,3}){3}|\\[?(?:[0-9a-fA-F]{0,4}:){2,8}[0-9a-fA-F%]{0,20}\\]?)(?=[:\\]])(?::\\d+)?");
    private static final Pattern SERVER = Pattern.compile("Connecting to [^\\n]+");
    private static final Pattern UUID = Pattern.compile("\\b[0-9a-fA-F]{8}(?:-[0-9a-fA-F]{4}){3}-[0-9a-fA-F]{12}\\b");

    static String clean(String text, String game, String home, Collection<String> players) {
        text = CHAT.matcher(text).replaceAll("$1<chat left out>");
        for (var folder : Map.of(game, "<game>", home, "<home>").entrySet().stream().sorted(Comparator.comparingInt(e -> -e.getKey().length())).toList()) {
            String path = folder.getKey();
            if (path.length() < 4) continue; // "/" or "C:\" is nobody's name
            for (String form : new String[] {path, path.replace("\\", "\\\\"), path.replace('\\', '/'), path.replace('\\', '/').replace(" ", "%20")})
                text = text.replace(form, folder.getValue());
        }
        text = ACCOUNT.matcher(text).replaceAll("$1<user>");
        text = SERVER.matcher(text).replaceAll("Connecting to <address>");
        text = ADDRESS.matcher(text).replaceAll("/<address>");
        text = UUID.matcher(text).replaceAll("<uuid>");
        for (String p : players) if (!p.isEmpty()) text = text.replaceAll("(?<!\\w)" + Pattern.quote(p) + "(?!\\w)", "<player>");
        return text;
    }
}
