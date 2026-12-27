// GENERATED STUB by tools/stubgen from the 1.12.2 API surface used by the target mods.
// Edit freely: stubgen never overwrites an existing file. Unimplemented members call Stub.hit(...).
package legacybridge.v1122.net.minecraft.util;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class ActionResult<T> {
    private final legacybridge.v1122.net.minecraft.util.EnumActionResult type;
    private final Object result;
    public ActionResult(legacybridge.v1122.net.minecraft.util.EnumActionResult type, java.lang.Object result) { this.type = type; this.result = result; }
    protected ActionResult() { this(null, null); }
    /** getType */
    public legacybridge.v1122.net.minecraft.util.EnumActionResult func_188397_a() { return type; }
    /** getResult */
    public java.lang.Object func_188398_b() { return result; }
    // ---- added by tools/stubgen --merge
    public static ActionResult newResult(legacybridge.v1122.net.minecraft.util.EnumActionResult p0, java.lang.Object p1) { return new ActionResult(p0, p1); }
}
