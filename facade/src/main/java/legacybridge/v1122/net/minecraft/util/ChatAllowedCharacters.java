package legacybridge.v1122.net.minecraft.util;

public class ChatAllowedCharacters {
    /** isAllowedCharacter: no control characters, no section sign */
    public static boolean func_71566_a(char p0) { return p0 != 167 && p0 >= ' ' && p0 != 127; }
    /** filterAllowedCharacters */
    public static String func_71565_a(String p0) {
        var out = new StringBuilder();
        for (char c : p0.toCharArray()) if (func_71566_a(c)) out.append(c);
        return out.toString();
    }
    public ChatAllowedCharacters() {}
}
