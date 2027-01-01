package legacybridge.v1122.net.minecraft.client.util;

public interface ITooltipFlag {
    default boolean func_194127_a() {
        legacybridge.facade.Stub.hit("ITooltipFlag.func_194127_a()Z");
        return false;
    }
    public enum TooltipFlags implements ITooltipFlag {
        NORMAL, ADVANCED;
        /** isAdvanced (F3+H) */
        @Override public boolean func_194127_a() { return this == ADVANCED; }
    }
}
