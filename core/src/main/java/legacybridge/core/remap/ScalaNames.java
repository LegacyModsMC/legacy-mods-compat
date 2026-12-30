package legacybridge.core.remap;

import org.objectweb.asm.tree.AnnotationNode;

import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

/**
 * A Scala class says its types a second time, packed into its {@code @ScalaSignature}: Forge Multipart reads them to combine
 * traits while playing, and compares them with the class file. So they get the same new names.
 *
 * <p>The text is bytes in groups of seven bits (each plus one). The bytes are numbered entries (tag, length, body); a class or
 * package from elsewhere is a reference to its name's entry and, unless at the top, to its owner's.
 */
final class ScalaNames {
    private ScalaNames() {}

    private static final int TERM_NAME = 1, EXT_REF = 9, EXT_MOD_CLASS_REF = 10;

    static void relocate(AnnotationNode a) {
        if (a.values == null || !(a.desc.equals("Lscala/reflect/ScalaSignature;") || a.desc.equals("Lscala/reflect/ScalaLongSignature;"))) return;
        for (int i = 0; i + 1 < a.values.size(); i += 2) {
            if (!"bytes".equals(a.values.get(i))) continue;
            Object v = a.values.get(i + 1);
            var text = new StringBuilder();
            if (v instanceof List<?> l) l.forEach(text::append); else text.append(v);
            byte[] old = decode(text.toString()), renamed = rename(old);
            if (renamed == old) continue;
            String s = encode(renamed);
            if (v instanceof List<?>) {
                var parts = new ArrayList<Object>();
                for (int at = 0; at < s.length(); at += 30000) parts.add(s.substring(at, Math.min(s.length(), at + 30000)));
                a.values.set(i + 1, parts);
            } else if (s.chars().map(c -> c == 0 ? 2 : 1).sum() <= 65535) a.values.set(i + 1, s); // shortcut: a signature just under a string constant's limit keeps its old names, split it if a mod needs it
        }
    }

    /** The entries with the outside packages and classes that moved under their new names; the same array when there are none. */
    static byte[] rename(byte[] sig) {
        int[] at = {0};
        int major = nat(sig, at), minor = nat(sig, at), count = nat(sig, at);
        int[] tags = new int[count];
        byte[][] bodies = new byte[count][];
        for (int i = 0; i < count; i++) {
            tags[i] = sig[at[0]++];
            int len = nat(sig, at);
            bodies[i] = java.util.Arrays.copyOfRange(sig, at[0], at[0] += len);
        }
        var added = new ArrayList<byte[]>();
        byte[][] changed = bodies.clone();
        for (int i = 0; i < count; i++) {
            if (tags[i] != EXT_REF && tags[i] != EXT_MOD_CLASS_REF) continue;
            String path = path(i, tags, bodies);
            int slash = path.lastIndexOf('/');
            // the outermost that moved; what is inside follows by its owner
            if (moved(path) == null || slash >= 0 && moved(path.substring(0, slash)) != null) continue;
            changed[i] = nat(count + added.size());
            added.add(moved(path).replace('/', '.').getBytes(StandardCharsets.UTF_8));
        }
        if (added.isEmpty()) return sig;
        var out = new ByteArrayOutputStream();
        out.writeBytes(nat(major)); out.writeBytes(nat(minor)); out.writeBytes(nat(count + added.size()));
        for (int i = 0; i < count; i++) entry(out, tags[i], changed[i]);
        for (byte[] name : added) entry(out, TERM_NAME, name);
        return out.toByteArray();
    }

    private static void entry(ByteArrayOutputStream out, int tag, byte[] body) { out.write(tag); out.writeBytes(nat(body.length)); out.writeBytes(body); }

    /** The new name of that package or class, null when it stays. */
    private static String moved(String path) {
        String pack = LegacyRelocator.relocate(path + "/"), cls = LegacyRelocator.relocate(path);
        return !pack.equals(path + "/") ? pack.substring(0, pack.length() - 1) : cls.equals(path) ? null : cls;
    }

    /** An outside symbol's full name; one owned by something else than such a symbol stands alone. */
    private static String path(int entry, int[] tags, byte[][] bodies) {
        int[] at = {0};
        String name = new String(bodies[nat(bodies[entry], at)], StandardCharsets.UTF_8);
        if (at[0] >= bodies[entry].length) return name;
        int owner = nat(bodies[entry], at);
        return tags[owner] == EXT_REF || tags[owner] == EXT_MOD_CLASS_REF ? path(owner, tags, bodies) + "/" + name : name;
    }

    private static int nat(byte[] b, int[] at) {
        int v = 0, c;
        do { c = b[at[0]++]; v = v << 7 | c & 0x7F; } while ((c & 0x80) != 0);
        return v;
    }
    private static byte[] nat(int v) {
        var out = new ByteArrayOutputStream();
        for (int shift = 28; shift > 0; shift -= 7) if (v >>> shift != 0) out.write(v >>> shift & 0x7F | 0x80);
        out.write(v & 0x7F);
        return out.toByteArray();
    }

    static byte[] decode(String s) {
        byte[] out = new byte[s.length() * 7 / 8];
        int have = 0, bits = 0, n = 0;
        for (int i = 0; i < s.length(); i++) {
            bits |= (s.charAt(i) - 1 & 0x7F) << have;
            if ((have += 7) >= 8) { out[n++] = (byte) bits; bits >>>= 8; have -= 8; }
        }
        return out;
    }
    static String encode(byte[] b) {
        var out = new StringBuilder();
        int have = 0, bits = 0;
        for (byte x : b) {
            bits |= (x & 0xFF) << have;
            for (have += 8; have >= 7; have -= 7) { out.append((char) ((bits & 0x7F) + 1 & 0x7F)); bits >>>= 7; }
        }
        if (have > 0) out.append((char) ((bits & 0x7F) + 1 & 0x7F));
        return out.toString();
    }
}
