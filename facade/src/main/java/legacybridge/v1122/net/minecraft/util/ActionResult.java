package legacybridge.v1122.net.minecraft.util;

public class ActionResult<T> {
    private final EnumActionResult type;
    private final Object result;
    public ActionResult(EnumActionResult type, Object result) { this.type = type; this.result = result; }
    protected ActionResult() { this(null, null); }
    /** getType */
    public EnumActionResult func_188397_a() { return type; }
    /** getResult */
    public Object func_188398_b() { return result; }
    public static ActionResult newResult(EnumActionResult p0, Object p1) { return new ActionResult(p0, p1); }
}
