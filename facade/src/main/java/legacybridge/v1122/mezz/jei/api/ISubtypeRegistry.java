package legacybridge.v1122.mezz.jei.api;

public interface ISubtypeRegistry {
    void registerSubtypeInterpreter(legacybridge.v1122.net.minecraft.item.Item item, ISubtypeInterpreter interpreter);
    /** The item's whole tag tells its variants apart. */
    default void useNbtForSubtypes(legacybridge.v1122.net.minecraft.item.Item... items) {
        for (var item : items) registerSubtypeInterpreter(item, stack -> stack.func_77978_p() == null ? "" : stack.func_77978_p().toString());
    }

    /** The item's variant key; equal keys are the same JEI entry. */
    interface ISubtypeInterpreter extends java.util.function.Function<legacybridge.v1122.net.minecraft.item.ItemStack, String> {}
}
