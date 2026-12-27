package legacybridge.v1122.net.minecraftforge.common.crafting;

/** Forge 1.12.2: makes an ingredient from its JSON (registered per type, or by a mod's _factories.json). */
public interface IIngredientFactory {
    legacybridge.v1122.net.minecraft.item.crafting.Ingredient parse(JsonContext context, com.google.gson.JsonObject json);
}
