// Started as a GENERATED STUB (tools/stubgen); Forge 1.12.2's interface.
package legacybridge.v1122.net.minecraftforge.common.crafting;

/** Forge 1.12.2: makes a recipe condition from its JSON (registered per type, or by a mod's _factories.json). */
public interface IConditionFactory {
    java.util.function.BooleanSupplier parse(JsonContext context, com.google.gson.JsonObject json);
}
