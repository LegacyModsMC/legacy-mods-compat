// Started as a GENERATED STUB (tools/stubgen); a port of Forge 14.23.5's CraftingHelper.
package legacybridge.v1122.net.minecraftforge.common.crafting;

import com.google.gson.*;
import legacybridge.v1122.net.minecraft.item.Item;
import legacybridge.v1122.net.minecraft.item.ItemStack;
import legacybridge.v1122.net.minecraft.item.crafting.IRecipe;
import legacybridge.v1122.net.minecraft.item.crafting.Ingredient;
import legacybridge.v1122.net.minecraft.util.JsonUtils;
import legacybridge.v1122.net.minecraft.util.NonNullList;
import legacybridge.v1122.net.minecraft.util.ResourceLocation;
import legacybridge.v1122.net.minecraftforge.fml.common.ModContainer;
import legacybridge.v1122.net.minecraftforge.fml.common.registry.ForgeRegistries;

import java.nio.file.*;
import java.util.*;
import java.util.function.BiFunction;
import java.util.function.BooleanSupplier;
import java.util.function.Function;

/**
 * Forge 1.12.2's recipe helpers: ingredients from objects and JSON, the shaped-recipe argument parser, and
 * loading each mod's assets/&lt;modid&gt;/recipes/*.json (with _constants.json and _factories.json) into the recipe registry.
 */
@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class CraftingHelper {
    private static final org.apache.logging.log4j.Logger LOG = org.apache.logging.log4j.LogManager.getLogger("LegacyBridge");
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create();
    private static final Map<ResourceLocation, IConditionFactory> conditions = new HashMap<>();
    private static final Map<ResourceLocation, IIngredientFactory> ingredients = new HashMap<>();
    private static final Map<ResourceLocation, IRecipeFactory> recipes = new HashMap<>();

    static {
        // Forge's built-in conditions
        registerC("forge:mod_loaded", (ctx, json) -> {
            String modid = JsonUtils.func_151200_h(json, "modid");
            return () -> legacybridge.v1122.net.minecraftforge.fml.common.Loader.isModLoaded(modid);
        });
        registerC("minecraft:item_exists", (ctx, json) -> {
            String itemName = ctx.appendModId(JsonUtils.func_151200_h(json, "item"));
            return () -> ForgeRegistries.ITEMS.containsKey(new ResourceLocation(itemName));
        });
        registerC("forge:not", (ctx, json) -> {
            BooleanSupplier child = getCondition(JsonUtils.func_152754_s(json, "value"), ctx);
            return () -> !child.getAsBoolean();
        });
        registerC("forge:or", (ctx, json) -> {
            List<BooleanSupplier> children = new ArrayList<>();
            for (JsonElement j : JsonUtils.func_151214_t(json, "values")) {
                if (!j.isJsonObject()) throw new JsonSyntaxException("Or condition values must be an array of JsonObjects");
                children.add(getCondition(j.getAsJsonObject(), ctx));
            }
            return () -> children.stream().anyMatch(BooleanSupplier::getAsBoolean);
        });
        registerC("forge:and", (ctx, json) -> {
            JsonArray values = JsonUtils.func_151214_t(json, "values");
            return () -> processConditions(values, ctx);
        });
        registerC("forge:false", (ctx, json) -> () -> false);

        // Forge's built-in recipe types
        registerR("minecraft:crafting_shaped", (ctx, json) -> {
            // the same pattern/key rules as forge:ore_shaped, as a vanilla (always mirrorable) recipe
            var parsed = legacybridge.v1122.net.minecraftforge.oredict.ShapedOreRecipe.factory(ctx, json);
            return new legacybridge.v1122.net.minecraft.item.crafting.ShapedRecipes(JsonUtils.func_151219_a(json, "group", ""),
                    parsed.getRecipeWidth(), parsed.getRecipeHeight(), parsed.func_192400_c(), parsed.func_77571_b());
        });
        registerR("minecraft:crafting_shapeless", (ctx, json) -> {
            String group = JsonUtils.func_151219_a(json, "group", "");
            NonNullList<Ingredient> ings = NonNullList.func_191196_a();
            for (JsonElement ele : JsonUtils.func_151214_t(json, "ingredients")) ings.add(getIngredient(ele, ctx));
            if (ings.isEmpty()) throw new JsonParseException("No ingredients for shapeless recipe");
            if (ings.size() > 9) throw new JsonParseException("Too many ingredients for shapeless recipe");
            ItemStack result = getItemStack(JsonUtils.func_152754_s(json, "result"), ctx);
            return new legacybridge.v1122.net.minecraft.item.crafting.ShapelessRecipes(group, result, ings);
        });
        registerR("forge:ore_shaped", legacybridge.v1122.net.minecraftforge.oredict.ShapedOreRecipe::factory);
        registerR("forge:ore_shapeless", legacybridge.v1122.net.minecraftforge.oredict.ShapelessOreRecipe::factory);

        // Forge's built-in ingredient types
        registerI("minecraft:item", (ctx, json) -> Ingredient.func_193369_a(getItemStackBasic(json, ctx)));
        registerI("minecraft:empty", (ctx, json) -> Ingredient.field_193370_a);
        registerI("minecraft:item_nbt", (ctx, json) -> new IngredientNBT(getItemStack(json, ctx)));
        registerI("forge:ore_dict", (ctx, json) -> new legacybridge.v1122.net.minecraftforge.oredict.OreIngredient(JsonUtils.func_151200_h(json, "ore")));
    }

    private static void registerC(String name, IConditionFactory f) { register(new ResourceLocation(name), f); }
    private static void registerR(String name, IRecipeFactory f) { register(new ResourceLocation(name), f); }
    private static void registerI(String name, IIngredientFactory f) { register(new ResourceLocation(name), f); }

    public static void register(ResourceLocation key, IConditionFactory factory) {
        if (conditions.containsKey(key)) throw new IllegalStateException("Duplicate recipe condition factory: " + key);
        conditions.put(key, factory);
    }
    public static void register(ResourceLocation key, IRecipeFactory factory) {
        if (recipes.containsKey(key)) throw new IllegalStateException("Duplicate recipe factory: " + key);
        recipes.put(key, factory);
    }
    public static void register(ResourceLocation key, IIngredientFactory factory) {
        if (ingredients.containsKey(key)) throw new IllegalStateException("Duplicate recipe ingredient factory: " + key);
        ingredients.put(key, factory);
    }

    // ---- ingredients from code

    /** An Ingredient as is; an ItemStack (copied); an Item (any metadata); a Block (any metadata); a String ore name. Else null. */
    public static Ingredient getIngredient(Object obj) {
        if (obj instanceof Ingredient i) return i;
        if (obj instanceof ItemStack s) return Ingredient.func_193369_a(s.func_77946_l());
        if (obj instanceof Item item) return Ingredient.func_193367_a(item);
        if (obj instanceof legacybridge.v1122.net.minecraft.block.Block b)
            return Ingredient.func_193369_a(new ItemStack(b, 1, legacybridge.v1122.net.minecraftforge.oredict.OreDictionary.WILDCARD_VALUE));
        if (obj instanceof String ore) return new legacybridge.v1122.net.minecraftforge.oredict.OreIngredient(ore);
        if (obj instanceof JsonElement) throw new IllegalArgumentException("JsonObjects must use getIngredient(JsonObject, JsonContext)");
        return null;
    }

    /** The 1.12.2 shaped-recipe arguments: [mirrored,] rows (Strings or a String[]), then char/ingredient pairs. */
    public static ShapedPrimer parseShaped(Object... recipe) {
        ShapedPrimer ret = new ShapedPrimer();
        StringBuilder shape = new StringBuilder();
        int idx = 0;
        if (recipe[idx] instanceof Boolean mirror) {
            ret.mirrored = mirror;
            if (recipe[idx + 1] instanceof Object[] nested) recipe = nested;
            else idx = 1;
        }
        if (recipe[idx] instanceof String[] parts) {
            idx++;
            for (String s : parts) { ret.width = s.length(); shape.append(s); }
            ret.height = parts.length;
        } else {
            while (recipe[idx] instanceof String s) {
                idx++;
                shape.append(s);
                ret.width = s.length();
                ret.height++;
            }
        }
        if (ret.width * ret.height != shape.length() || shape.length() == 0) {
            StringBuilder err = new StringBuilder("Invalid shaped recipe: ");
            for (Object tmp : recipe) err.append(tmp).append(", ");
            throw new RuntimeException(err.toString());
        }
        Map<Character, Ingredient> itemMap = new HashMap<>();
        itemMap.put(' ', Ingredient.field_193370_a);
        for (; idx < recipe.length; idx += 2) {
            Character chr = (Character) recipe[idx];
            Ingredient ing = getIngredient(recipe[idx + 1]);
            if (' ' == chr) throw new JsonSyntaxException("Invalid key entry: ' ' is a reserved symbol.");
            if (ing == null) {
                StringBuilder err = new StringBuilder("Invalid shaped ore recipe: ");
                for (Object tmp : recipe) err.append(tmp).append(", ");
                throw new RuntimeException(err.toString());
            }
            itemMap.put(chr, ing);
        }
        ret.input = NonNullList.func_191197_a(ret.width * ret.height, Ingredient.field_193370_a);
        Set<Character> keys = new HashSet<>(itemMap.keySet());
        keys.remove(' ');
        int x = 0;
        for (char chr : shape.toString().toCharArray()) {
            Ingredient ing = itemMap.get(chr);
            if (ing == null) throw new IllegalArgumentException("Pattern references symbol '" + chr + "' but it's not defined in the key");
            ret.input.set(x++, ing);
            keys.remove(chr);
        }
        if (!keys.isEmpty()) throw new IllegalArgumentException("Key defines symbols that aren't used in pattern: " + keys);
        return ret;
    }

    // ---- JSON

    public static Ingredient getIngredient(JsonElement json, JsonContext context) {
        if (json == null || json.isJsonNull()) throw new JsonSyntaxException("Json cannot be null");
        if (context == null) throw new IllegalArgumentException("getIngredient Context cannot be null");
        if (json.isJsonArray()) {
            List<Ingredient> parts = new ArrayList<>(), vanilla = new ArrayList<>();
            for (JsonElement ele : json.getAsJsonArray()) {
                Ingredient ing = getIngredient(ele, context);
                if (ing.getClass() == Ingredient.class) vanilla.add(ing); // plain item ingredients merge into one, as Forge
                else parts.add(ing);
            }
            if (!vanilla.isEmpty()) parts.add(Ingredient.merge(vanilla));
            if (parts.isEmpty()) throw new JsonSyntaxException("Item array cannot be empty, at least one item must be defined");
            return parts.size() == 1 ? parts.get(0) : new CompoundIngredient(parts);
        }
        if (!json.isJsonObject()) throw new JsonSyntaxException("Expcted ingredient to be a object or array of objects");
        JsonObject obj = (JsonObject) json;
        String type = context.appendModId(JsonUtils.func_151219_a(obj, "type", "minecraft:item"));
        if (type.isEmpty()) throw new JsonSyntaxException("Ingredient type can not be an empty string");
        if (type.equals("minecraft:item")) {
            String item = JsonUtils.func_151200_h(obj, "item");
            if (item.startsWith("#")) {
                Ingredient constant = context.getConstant(item.substring(1));
                if (constant == null) throw new JsonSyntaxException("Ingredient referenced invalid constant: " + item);
                return constant;
            }
        }
        IIngredientFactory factory = ingredients.get(new ResourceLocation(type));
        if (factory == null) throw new JsonSyntaxException("Unknown ingredient type: " + type);
        return factory.parse(context, obj);
    }

    /** A result stack: item, data (required for items with subtypes), count, nbt. */
    public static ItemStack getItemStack(JsonObject json, JsonContext context) {
        String itemName = context.appendModId(JsonUtils.func_151200_h(json, "item"));
        Item item = item(itemName, json);
        ItemStack stack = new ItemStack(item, JsonUtils.func_151208_a(json, "count", 1), JsonUtils.func_151208_a(json, "data", 0));
        if (json.has("nbt")) {
            JsonElement element = json.get("nbt");
            // shortcut: NBT given as a JSON object is converted directly (ints, doubles, strings, booleans as bytes, lists, compounds); SNBT text and "ForgeCaps" aren't parsed. Upgrade when a mod's recipe uses them (JsonToNBT is a stub).
            if (!element.isJsonObject()) throw new JsonSyntaxException("Invalid NBT Entry: only JSON object NBT is supported for " + itemName);
            stack.func_77982_d((legacybridge.v1122.net.minecraft.nbt.NBTTagCompound) nbt(element));
        }
        return stack;
    }

    /** An ingredient stack: item and data (required for items with subtypes), count 1. */
    public static ItemStack getItemStackBasic(JsonObject json, JsonContext context) {
        String itemName = context.appendModId(JsonUtils.func_151200_h(json, "item"));
        return new ItemStack(item(itemName, json), 1, JsonUtils.func_151208_a(json, "data", 0));
    }

    private static Item item(String itemName, JsonObject json) {
        Item item = (Item) ForgeRegistries.ITEMS.getValue(new ResourceLocation(itemName));
        if (item == null) throw new JsonSyntaxException("Unknown item '" + itemName + "'");
        if (item.func_77614_k() && !json.has("data")) throw new JsonParseException("Missing data for item '" + itemName + "'");
        return item;
    }

    private static legacybridge.v1122.net.minecraft.nbt.NBTBase nbt(JsonElement e) {
        if (e.isJsonObject()) {
            var tag = new legacybridge.v1122.net.minecraft.nbt.NBTTagCompound();
            for (var en : e.getAsJsonObject().entrySet()) tag.func_74782_a(en.getKey(), nbt(en.getValue()));
            return tag;
        }
        if (e.isJsonArray()) {
            var list = new legacybridge.v1122.net.minecraft.nbt.NBTTagList();
            for (JsonElement c : e.getAsJsonArray()) list.func_74742_a(nbt(c));
            return list;
        }
        JsonPrimitive p = e.getAsJsonPrimitive();
        if (p.isBoolean()) return new legacybridge.v1122.net.minecraft.nbt.NBTTagByte((byte) (p.getAsBoolean() ? 1 : 0));
        if (p.isNumber()) {
            double d = p.getAsDouble();
            return d == Math.rint(d) && !p.getAsString().contains(".") && Math.abs(d) <= Integer.MAX_VALUE
                    ? new legacybridge.v1122.net.minecraft.nbt.NBTTagInt((int) d) : new legacybridge.v1122.net.minecraft.nbt.NBTTagDouble(d);
        }
        return new legacybridge.v1122.net.minecraft.nbt.NBTTagString(p.getAsString());
    }

    public static boolean processConditions(JsonArray conditions, JsonContext context) {
        for (int x = 0; x < conditions.size(); x++) {
            if (!conditions.get(x).isJsonObject()) throw new JsonSyntaxException("Conditions must be an array of JsonObjects");
            if (!getCondition(conditions.get(x).getAsJsonObject(), context).getAsBoolean()) return false;
        }
        return true;
    }

    public static BooleanSupplier getCondition(JsonObject json, JsonContext context) {
        ResourceLocation type = new ResourceLocation(context.appendModId(JsonUtils.func_151200_h(json, "type")));
        IConditionFactory factory = conditions.get(type);
        if (factory == null) throw new JsonSyntaxException("Unknown condition type: " + type);
        return factory.parse(context, json);
    }

    public static IRecipe getRecipe(JsonObject json, JsonContext context) {
        if (json == null || json.isJsonNull()) throw new JsonSyntaxException("Json cannot be null");
        if (context == null) throw new IllegalArgumentException("getRecipe Context cannot be null");
        String type = context.appendModId(JsonUtils.func_151200_h(json, "type"));
        if (type.isEmpty()) throw new JsonSyntaxException("Recipe type can not be an empty string");
        IRecipeFactory factory = recipes.get(new ResourceLocation(type));
        if (factory == null) throw new JsonSyntaxException("Unknown recipe type: " + type);
        return factory.parse(context, json);
    }

    // ---- loading the mods' recipe files

    /**
     * Forge's loadRecipes: every mod's _factories.json, then every mod's recipes (registered as &lt;modid&gt;:&lt;path&gt;).
     * Forge fired the recipe RegistryEvent straight after; the bridge's lifecycle does (LegacyLifecycle).
     */
    public static void loadRecipes(boolean revertFrozen) {
        var loader = legacybridge.v1122.net.minecraftforge.fml.common.Loader.instance();
        ModContainer old = loader.activeModContainer();
        loader.setActiveModContainer(null);
        List<ModContainer> mods = new ArrayList<>();
        for (Object o : loader.getActiveModList())
            if (!(o instanceof legacybridge.facade.lifecycle.LegacyModContainer c) || !c.hasFailed()) mods.add((ModContainer) o);
        mods.forEach(CraftingHelper::loadFactories);
        mods.forEach(CraftingHelper::loadRecipes);
        loader.setActiveModContainer(old);
    }

    private static void loadFactories(ModContainer mod) {
        JsonContext ctx = new JsonContext(mod.getModId());
        findFiles(mod, "assets/" + mod.getModId() + "/recipes", root -> {
            Path file = root.resolve("_factories.json");
            if (!Files.exists(file)) return true;
            try (var reader = Files.newBufferedReader(file)) {
                JsonObject json = (JsonObject) JsonUtils.func_193839_a(GSON, reader, JsonObject.class);
                ClassLoader cl = mod instanceof legacybridge.facade.lifecycle.LegacyModContainer c && c.mod() != null ? c.mod().getClass().getClassLoader() : CraftingHelper.class.getClassLoader();
                for (String kind : new String[]{"ingredients", "recipes", "conditions"}) {
                    if (!json.has(kind)) continue;
                    for (var entry : JsonUtils.func_152754_s(json, kind).entrySet()) {
                        ResourceLocation key = new ResourceLocation(ctx.getModId(), entry.getKey());
                        Object factory = Class.forName(JsonUtils.func_151206_a(entry.getValue(), kind + "[" + entry.getValue() + "]"), true, cl).getDeclaredConstructor().newInstance();
                        if (kind.equals("ingredients")) register(key, (IIngredientFactory) factory);
                        else if (kind.equals("recipes")) register(key, (IRecipeFactory) factory);
                        else register(key, (IConditionFactory) factory);
                    }
                }
            } catch (Exception | LinkageError e) {
                LOG.error("Error loading _factories.json for: {}", mod.getModId(), e);
            }
            return true;
        }, null, true, false);
    }

    private static boolean loadRecipes(ModContainer mod) {
        JsonContext ctx = new JsonContext(mod.getModId());
        return findFiles(mod, "assets/" + mod.getModId() + "/recipes", root -> {
            Path constants = root.resolve("_constants.json");
            if (Files.exists(constants)) {
                try (var reader = Files.newBufferedReader(constants)) {
                    ctx.loadConstants((JsonObject[]) JsonUtils.func_193839_a(GSON, reader, JsonObject[].class));
                } catch (Exception e) {
                    LOG.error("Error loading _constants.json: ", e);
                    return false;
                }
            }
            return true;
        }, (root, file) -> {
            var loader = legacybridge.v1122.net.minecraftforge.fml.common.Loader.instance();
            loader.setActiveModContainer(mod);
            String relative = root.relativize(file).toString();
            if (!relative.endsWith(".json") || relative.startsWith("_")) return true;
            String name = relative.substring(0, relative.length() - ".json".length()).replace('\\', '/');
            ResourceLocation key = new ResourceLocation(ctx.getModId(), name);
            try (var reader = Files.newBufferedReader(file)) {
                JsonObject json = (JsonObject) JsonUtils.func_193839_a(GSON, reader, JsonObject.class);
                if (json.has("conditions") && !processConditions(JsonUtils.func_151214_t(json, "conditions"), ctx)) return true;
                IRecipe recipe = getRecipe(json, ctx);
                ForgeRegistries.RECIPES.register((legacybridge.v1122.net.minecraftforge.registries.IForgeRegistryEntry) recipe.setRegistryName(key));
            } catch (JsonParseException e) {
                LOG.error("Parsing error loading recipe {}", key, e);
                return false;
            } catch (Exception | LinkageError e) {
                LOG.error("Couldn't read recipe {} from {}", key, file, e);
                return false;
            }
            return true;
        }, true, true);
    }

    /**
     * Walk base inside the mod's jar or folder: preprocessor(root) first (false stops), then processor(root, file) for
     * every path. Returns defaultUnfoundRoot when base doesn't exist.
     */
    public static boolean findFiles(ModContainer mod, String base, Function<Path, Boolean> preprocessor, BiFunction<Path, Path, Boolean> processor,
                                    boolean defaultUnfoundRoot, boolean visitAllFiles) {
        java.io.File source = mod.getSource();
        FileSystem fs = null;
        boolean success = true;
        try {
            Path root = null;
            if (source.isFile()) {
                try {
                    fs = FileSystems.newFileSystem(source.toPath(), (ClassLoader) null);
                    root = fs.getPath("/" + base);
                } catch (java.io.IOException e) {
                    LOG.error("Error loading FileSystem from jar: ", e);
                    return false;
                }
            } else if (source.isDirectory()) {
                root = source.toPath().resolve(base);
            }
            if (root == null || !Files.exists(root)) return defaultUnfoundRoot;
            if (preprocessor != null) {
                Boolean cont = preprocessor.apply(root);
                if (cont == null || !cont) return false;
            }
            if (processor != null) {
                List<Path> files;
                try (var walk = Files.walk(root)) { files = walk.sorted().toList(); }
                catch (java.io.IOException e) {
                    LOG.error("Error iterating filesystem for: {}", mod.getModId(), e);
                    return false;
                }
                for (Path p : files) {
                    Boolean cont = processor.apply(root, p);
                    if (visitAllFiles) success &= cont != null && cont;
                    else if (cont == null || !cont) return false;
                }
            }
        } finally {
            if (fs != null) try { fs.close(); } catch (java.io.IOException ignored) {}
        }
        return success;
    }

    protected CraftingHelper() {}

    /** A shaped recipe's size, mirroring and slot ingredients (row by row). */
    public static class ShapedPrimer {
        public int height = 0;
        public int width = 0;
        public boolean mirrored = true;
        public NonNullList<Ingredient> input = null;
    }
}
