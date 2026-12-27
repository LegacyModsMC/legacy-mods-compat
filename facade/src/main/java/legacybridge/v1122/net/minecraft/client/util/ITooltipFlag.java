// GENERATED STUB by tools/stubgen from the 1.12.2 API surface used by the target mods.
// Edit freely: stubgen never overwrites an existing file. Unimplemented members call Stub.hit(...).
package legacybridge.v1122.net.minecraft.client.util;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public interface ITooltipFlag {
    default boolean func_194127_a() {
        legacybridge.facade.Stub.hit("ITooltipFlag.func_194127_a()Z");
        return false;
    }
    // ---- added by tools/stubgen --merge
    public enum TooltipFlags implements legacybridge.v1122.net.minecraft.client.util.ITooltipFlag {
        NORMAL, ADVANCED;
        /** isAdvanced (F3+H) */
        @Override public boolean func_194127_a() { return this == ADVANCED; }
    }
}
