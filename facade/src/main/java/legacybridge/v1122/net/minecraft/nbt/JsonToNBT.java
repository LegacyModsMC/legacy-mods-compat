package legacybridge.v1122.net.minecraft.nbt;

/**
 * 1.12.2's JsonToNBT: SNBT text -> tags ({id:1b,list:[1,2],name:"x"}, typed number suffixes b s l f d, true/false as bytes,
 * [B;..] and [I;..] arrays). shortcut: no [L;..] arrays (1.12.2 has none); the list's element type is the first element's, as 1.12.2.
 */
@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class JsonToNBT {
    private final String s;
    private int i;

    private JsonToNBT(String s) { this.s = s; }

    /** getTagFromJson */
    public static NBTTagCompound func_180713_a(String text) throws NBTException {
        JsonToNBT p = new JsonToNBT(text.trim());
        NBTBase tag = p.value();
        p.ws();
        if (p.i != p.s.length()) throw p.error("Trailing data");
        if (!(tag instanceof NBTTagCompound)) throw new NBTException("Document does not start with an object tag");
        return (NBTTagCompound) tag;
    }

    private NBTException error(String m) { return new NBTException(m + " at " + i + " in " + s); }

    private void ws() { while (i < s.length() && Character.isWhitespace(s.charAt(i))) i++; }

    private void expect(char c) throws NBTException {
        ws();
        if (i >= s.length() || s.charAt(i) != c) throw error("Expected '" + c + "'");
        i++;
    }

    private boolean eat(char c) {
        ws();
        if (i < s.length() && s.charAt(i) == c) { i++; return true; }
        return false;
    }

    private NBTBase value() throws NBTException {
        ws();
        if (i >= s.length()) throw error("Unexpected end");
        char c = s.charAt(i);
        if (c == '{') return compound();
        if (c == '[') return list();
        return scalar();
    }

    private NBTTagCompound compound() throws NBTException {
        expect('{');
        NBTTagCompound out = new NBTTagCompound();
        if (eat('}')) return out;
        do {
            String key = word();
            if (key.isEmpty()) throw error("Expected a key");
            expect(':');
            out.func_74782_a(key, value());
        } while (eat(','));
        expect('}');
        return out;
    }

    private NBTBase list() throws NBTException {
        expect('[');
        ws();
        if (i + 1 < s.length() && s.charAt(i + 1) == ';' && "BIL".indexOf(s.charAt(i)) >= 0) { // typed array
            char type = s.charAt(i);
            i += 2;
            java.util.List<Integer> v = new java.util.ArrayList<>();
            if (!eat(']')) {
                do { NBTBase n = scalar(); v.add(((NBTPrimitive) n).func_150287_d()); } while (eat(','));
                expect(']');
            }
            if (type == 'B') { byte[] b = new byte[v.size()]; for (int k = 0; k < b.length; k++) b[k] = (byte) (int) v.get(k); return new NBTTagByteArray(b); }
            int[] a = new int[v.size()]; for (int k = 0; k < a.length; k++) a[k] = v.get(k); return new NBTTagIntArray(a);
        }
        NBTTagList out = new NBTTagList();
        if (eat(']')) return out;
        do { out.func_74742_a(value()); } while (eat(','));
        expect(']');
        return out;
    }

    /** A key or an unquoted value: letters, digits and + - . _ ; or a quoted string. */
    private String word() throws NBTException {
        ws();
        if (i < s.length() && (s.charAt(i) == '"' || s.charAt(i) == '\'')) return quoted();
        int st = i;
        while (i < s.length() && (Character.isLetterOrDigit(s.charAt(i)) || "+-._".indexOf(s.charAt(i)) >= 0)) i++;
        return s.substring(st, i);
    }

    private String quoted() throws NBTException {
        char q = s.charAt(i++);
        StringBuilder b = new StringBuilder();
        while (i < s.length() && s.charAt(i) != q) {
            if (s.charAt(i) == '\\' && i + 1 < s.length()) i++;
            b.append(s.charAt(i++));
        }
        if (i >= s.length()) throw error("Unterminated string");
        i++;
        return b.toString();
    }

    private NBTBase scalar() throws NBTException {
        ws();
        if (i < s.length() && (s.charAt(i) == '"' || s.charAt(i) == '\'')) return new NBTTagString(quoted());
        String w = word();
        if (w.isEmpty()) throw error("Expected a value");
        if (w.equalsIgnoreCase("true")) return new NBTTagByte((byte) 1);
        if (w.equalsIgnoreCase("false")) return new NBTTagByte((byte) 0);
        char last = w.charAt(w.length() - 1);
        String num = w.substring(0, w.length() - 1);
        try {
            switch (Character.toLowerCase(last)) {
                case 'b': return new NBTTagByte(Byte.parseByte(num));
                case 's': return new NBTTagShort(Short.parseShort(num));
                case 'l': return new NBTTagLong(Long.parseLong(num));
                case 'f': return new NBTTagFloat(Float.parseFloat(num));
                case 'd': return new NBTTagDouble(Double.parseDouble(num));
                default: break;
            }
        } catch (NumberFormatException e) { return new NBTTagString(w); }
        try { return new NBTTagInt(Integer.parseInt(w)); } catch (NumberFormatException e) { }
        if (w.matches("[+-]?[0-9]*\\.[0-9]*")) try { return new NBTTagDouble(Double.parseDouble(w)); } catch (NumberFormatException e) { }
        return new NBTTagString(w);
    }

    protected JsonToNBT() { this(""); }
}
