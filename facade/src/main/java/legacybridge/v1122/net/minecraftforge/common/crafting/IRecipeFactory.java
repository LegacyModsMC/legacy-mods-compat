package legacybridge.v1122.net.minecraftforge.common.crafting;

/** Forge 1.12.2: makes a recipe from its JSON (registered per type, or by a mod's _factories.json). */
public interface IRecipeFactory {
    legacybridge.v1122.net.minecraft.item.crafting.IRecipe parse(JsonContext context, com.google.gson.JsonObject json);
}
