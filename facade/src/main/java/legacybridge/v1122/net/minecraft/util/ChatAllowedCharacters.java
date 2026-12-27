// GENERATED STUB by tools/stubgen from the 1.12.2 API surface used by the target mods.
// Edit freely: stubgen never overwrites an existing file. Unimplemented members call Stub.hit(...).
package legacybridge.v1122.net.minecraft.util;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class ChatAllowedCharacters {
    /** isAllowedCharacter: no control characters, no section sign */
    public static boolean func_71566_a(char p0) { return p0 != 167 && p0 >= ' ' && p0 != 127; }
    /** filterAllowedCharacters */
    public static java.lang.String func_71565_a(java.lang.String p0) {
        var out = new StringBuilder();
        for (char c : p0.toCharArray()) if (func_71566_a(c)) out.append(c);
        return out.toString();
    }
    protected ChatAllowedCharacters() {}
}
