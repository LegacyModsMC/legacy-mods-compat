package legacybridge.forgepatch;

import org.apache.commons.compress.compressors.pack200.Pack200CompressorInputStream;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.ClassWriter;
import org.objectweb.asm.commons.ClassRemapper;
import org.objectweb.asm.commons.SimpleRemapper;
import org.tukaani.xz.LZMAInputStream;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import java.util.jar.JarInputStream;
import java.util.zip.*;

/**
 * Developer tool (analysis only; output stays in git-ignored .cache/, never shipped):
 * rebuilds the Forge-patched 1.12.2 game classes exactly as Forge produced them at runtime,
 * so our reference data includes every method/field Forge patched into vanilla classes.
 *
 * Steps (mirroring Forge 1.12.2's ClassPatchManager):
 *  1. binpatches.pack.lzma -> LZMA -> Pack200 -> jar of binpatch/{client,server}/*.binpatch
 *  2. each binpatch is a GDiff patch over the obfuscated vanilla class (or a brand-new class)
 *  3. remap obfuscated names -> MCP class names + SRG member names via joined.tsrg
 *     (names Forge added are already deobfuscated and pass through unchanged)
 * Output: .cache/mc-1.12.2-forge-patched.jar containing client classes, plus server-only classes.
 */
public final class ForgePatch {

    record Patch(String name, String source, String target, boolean exists, int checksum, byte[] gdiff) {}

    public static void main(String[] args) throws IOException {
        Path cache = Path.of(args.length > 0 ? args[0] : ".cache");
        Map<String, List<Patch>> patches = readPatches(cache.resolve("forge-universal.jar"));
        Map<String, String> mapping = readTsrg(cache.resolve("config/joined.tsrg"));
        SimpleRemapper remapper = new SimpleRemapper(mapping);

        Map<String, byte[]> out = new TreeMap<>();
        int[] client = apply(cache.resolve("mc-1.12.2-client.jar"), patches.get("client"), remapper, out, false);
        int[] server = apply(cache.resolve("mc-1.12.2-server.jar"), patches.get("server"), remapper, out, true);

        Path dest = cache.resolve("mc-1.12.2-forge-patched.jar");
        try (ZipOutputStream zos = new ZipOutputStream(Files.newOutputStream(dest))) {
            for (var e : out.entrySet()) {
                zos.putNextEntry(new ZipEntry(e.getKey() + ".class"));
                zos.write(e.getValue());
                zos.closeEntry();
            }
        }
        System.out.printf("client: %d classes, %d patched, %d added; server-only: %d classes (%d patched); wrote %d classes to %s%n",
                client[0], client[1], client[2], server[0], server[1], out.size(), dest);
    }

    /** Patch + remap one vanilla jar into {@code out}. serverOnly: keep only classes the client didn't have. */
    static int[] apply(Path jar, List<Patch> patchList, SimpleRemapper remapper, Map<String, byte[]> out, boolean serverOnly) throws IOException {
        Map<String, Patch> byName = new HashMap<>();
        for (Patch p : patchList) byName.put(p.name(), p);
        int classes = 0, patched = 0, added = 0;
        Set<String> seen = new HashSet<>();
        try (ZipFile z = new ZipFile(jar.toFile())) {
            for (var e : Collections.list(z.entries())) {
                String n = e.getName();
                if (!n.endsWith(".class")) continue;
                // the server jar bundles libraries; only game classes (obfuscated root names or net/minecraft) matter
                if (n.contains("/") && !n.startsWith("net/minecraft/")) continue;
                String obf = n.substring(0, n.length() - 6);
                byte[] bytes = z.getInputStream(e).readAllBytes();
                Patch p = byName.get(obf.replace('/', '.'));
                if (p != null) { bytes = applyGDiff(bytes, p); patched++; }
                seen.add(obf.replace('/', '.'));
                if (emit(bytes, remapper, out, serverOnly)) classes++;
            }
        }
        for (Patch p : patchList) {          // classes Forge adds outright
            if (p.exists() || seen.contains(p.name())) continue;
            if (emit(applyGDiff(new byte[0], p), remapper, out, serverOnly)) { classes++; added++; }
        }
        return new int[]{classes, patched, added};
    }

    static boolean emit(byte[] bytes, SimpleRemapper remapper, Map<String, byte[]> out, boolean onlyIfAbsent) {
        ClassReader cr = new ClassReader(bytes);
        ClassWriter cw = new ClassWriter(0);
        cr.accept(new ClassRemapper(cw, remapper), 0);
        String name = new ClassReader(cw.toByteArray()).getClassName();
        if (onlyIfAbsent && out.containsKey(name)) return false;
        out.put(name, cw.toByteArray());
        return true;
    }

    // ------------------------------------------------------------------ binpatch archive

    static Map<String, List<Patch>> readPatches(Path universal) throws IOException {
        byte[] lzma;
        try (ZipFile z = new ZipFile(universal.toFile())) {
            lzma = z.getInputStream(z.getEntry("binpatches.pack.lzma")).readAllBytes();
        }
        // LZMA -> Pack200 -> jar bytes
        ByteArrayOutputStream jarBytes = new ByteArrayOutputStream();
        try (InputStream unpacked = new Pack200CompressorInputStream(new LZMAInputStream(new ByteArrayInputStream(lzma)))) {
            unpacked.transferTo(jarBytes);
        }
        Map<String, List<Patch>> out = new HashMap<>();
        out.put("client", new ArrayList<>());
        out.put("server", new ArrayList<>());
        try (JarInputStream jis = new JarInputStream(new ByteArrayInputStream(jarBytes.toByteArray()))) {
            for (ZipEntry e; (e = jis.getNextEntry()) != null; ) {
                String n = e.getName();
                if (!n.endsWith(".binpatch")) continue;
                String side = n.startsWith("binpatch/client/") ? "client" : n.startsWith("binpatch/server/") ? "server" : null;
                if (side == null) continue;
                DataInputStream in = new DataInputStream(new ByteArrayInputStream(jis.readAllBytes()));
                String name = in.readUTF(), source = in.readUTF(), target = in.readUTF();
                boolean exists = in.readBoolean();
                int checksum = exists ? in.readInt() : 0;
                int len = in.readInt();
                byte[] diff = new byte[len];
                in.readFully(diff);
                out.get(side).add(new Patch(name, source, target, exists, checksum, diff));
            }
        }
        return out;
    }

    static Map<String, String> readTsrg(Path tsrg) throws IOException {
        Map<String, String> m = new HashMap<>();
        String cur = null;
        for (String line : Files.readAllLines(tsrg)) {
            if (line.isBlank()) continue;
            if (!line.startsWith("\t")) { String[] p = line.split(" "); cur = p[0]; m.put(p[0], p[1]); }
            else {
                String[] p = line.trim().split(" ");
                if (p.length == 2) m.put(cur + "." + p[0], p[1]);
                else m.put(cur + "." + p[0] + p[1], p[2]);
            }
        }
        return m;
    }

    // ------------------------------------------------------------------ GDiff (as used by Forge's javaxdelta)

    static byte[] applyGDiff(byte[] source, Patch p) {
        if (p.exists()) {
            Adler32 a = new Adler32();
            a.update(source);
            if ((int) a.getValue() != p.checksum())
                throw new IllegalStateException("checksum mismatch patching " + p.name() + " (wrong vanilla jar?)");
        }
        try {
            DataInputStream in = new DataInputStream(new ByteArrayInputStream(p.gdiff()));
            if (in.readInt() != 0xd1ffd1ff || in.readUnsignedByte() != 4) throw new IOException("not a GDiff v4 patch: " + p.name());
            ByteArrayOutputStream out = new ByteArrayOutputStream(source.length + 1024);
            while (true) {
                int cmd = in.readUnsignedByte();
                if (cmd == 0) break;
                if (cmd <= 246) { out.write(in.readNBytes(cmd)); continue; }
                switch (cmd) {
                    case 247 -> out.write(in.readNBytes(in.readUnsignedShort()));
                    case 248 -> out.write(in.readNBytes(in.readInt()));
                    case 249 -> copy(source, out, in.readUnsignedShort(), in.readUnsignedByte());
                    case 250 -> copy(source, out, in.readUnsignedShort(), in.readUnsignedShort());
                    case 251 -> copy(source, out, in.readUnsignedShort(), in.readInt());
                    case 252 -> copy(source, out, in.readInt(), in.readUnsignedByte());
                    case 253 -> copy(source, out, in.readInt(), in.readUnsignedShort());
                    case 254 -> copy(source, out, in.readInt(), in.readInt());
                    case 255 -> copy(source, out, in.readLong(), in.readInt());
                    default -> throw new IOException("bad GDiff command " + cmd);
                }
            }
            return out.toByteArray();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    static void copy(byte[] src, ByteArrayOutputStream out, long offset, int len) {
        out.write(src, (int) offset, len);
    }
}
