// Started as a GENERATED STUB (tools/stubgen); hand-implemented to Forge 1.12.2 semantics.
package legacybridge.v1122.net.minecraftforge.common.crafting;

/** Forge 1.12.2: the mod a recipe JSON belongs to, and its _constants.json ingredients ("#name"). */
@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class JsonContext {
    private final String modId;
    private final java.util.Map<String, legacybridge.v1122.net.minecraft.item.crafting.Ingredient> constants = new java.util.HashMap<>();

    public JsonContext(String modId) { this.modId = modId; }
    public String getModId() { return modId; }
    /** A name without a domain gets this mod's. */
    public String appendModId(String data) { return data.indexOf(':') == -1 ? modId + ":" + data : data; }
    public legacybridge.v1122.net.minecraft.item.crafting.Ingredient getConstant(String name) { return constants.get(name); }

    void loadConstants(com.google.gson.JsonObject[] jsons) {
        for (com.google.gson.JsonObject json : jsons) {
            if (json.has("conditions") && !CraftingHelper.processConditions(json.getAsJsonArray("conditions"), this)) continue;
            if (!json.has("ingredient")) throw new com.google.gson.JsonSyntaxException("Constant entry must contain 'ingredient' value");
            constants.put(legacybridge.v1122.net.minecraft.util.JsonUtils.func_151200_h(json, "name"), CraftingHelper.getIngredient(json.get("ingredient"), this));
        }
    }
}
