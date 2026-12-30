package legacybridge.core.remap;

import org.junit.jupiter.api.Test;
import org.objectweb.asm.tree.AnnotationNode;

import java.io.ByteArrayOutputStream;
import java.util.List;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;

class ScalaNamesTest {
    @Test
    void packingGoesBothWays() {
        for (int n = 0; n < 40; n++) {
            byte[] b = new byte[n];
            new Random(n).nextBytes(b);
            assertArrayEquals(b, java.util.Arrays.copyOf(ScalaNames.decode(ScalaNames.encode(b)), n));
        }
    }

    /** net.minecraft.util.Facing moves with its package; net.other stays, though both are in "net". */
    @Test
    void outsideNamesMove() {
        byte[] sig = sig("net", new int[] {10, 0}, "minecraft", new int[] {10, 2, 1}, "util", new int[] {10, 4, 3}, "Facing", new int[] {9, 6, 5}, "other", new int[] {10, 8, 1});
        assertEquals(List.of("net", "net/minecraft", "net/minecraft/util", "net/minecraft/util/Facing", "net/other"), names(sig));
        var a = new AnnotationNode("Lscala/reflect/ScalaSignature;");
        a.visit("bytes", ScalaNames.encode(sig));
        ScalaNames.relocate(a);
        assertEquals(List.of("net", "legacybridge/v1122/net/minecraft", "legacybridge/v1122/net/minecraft/util", "legacybridge/v1122/net/minecraft/util/Facing", "net/other"), names(ScalaNames.decode((String) a.values.get(1))));
    }

    private static byte[] sig(Object... entries) {
        var out = new ByteArrayOutputStream();
        out.write(5); out.write(0); out.write(entries.length);
        for (Object e : entries) {
            if (e instanceof String s) { out.write(1); out.write(s.length()); out.writeBytes(s.getBytes()); }
            else { int[] r = (int[]) e; out.write(r[0]); out.write(r.length - 1); for (int i = 1; i < r.length; i++) out.write(r[i]); }
        }
        return out.toByteArray();
    }

    /** Full names of the outside symbols, read as a mod would (all numbers here fit in one byte). */
    private static List<String> names(byte[] b) {
        int n = b[2], at = 3;
        byte[][] body = new byte[n][]; int[] tag = new int[n];
        for (int i = 0; i < n; i++) { tag[i] = b[at]; int len = b[at + 1]; body[i] = java.util.Arrays.copyOfRange(b, at + 2, at + 2 + len); at += 2 + len; }
        var out = new java.util.ArrayList<String>();
        for (int i = 0; i < n; i++) if (tag[i] != 1) out.add(name(i, body).replace('.', '/'));
        return out;
    }
    private static String name(int i, byte[][] body) { return (body[i].length > 1 ? name(body[i][1], body) + "." : "") + new String(body[body[i][0]]); }
}
