// Started as a GENERATED STUB (tools/stubgen); hand-implemented to 1.12.2 semantics.
package legacybridge.v1122.net.minecraft.util;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonSyntaxException;

/** Vanilla 1.12.2's typed JSON getters: a missing or wrongly typed member is a JsonSyntaxException. */
@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class JsonUtils {
    /** getString(element) */
    public static String func_151206_a(JsonElement json, String name) {
        if (json.isJsonPrimitive()) return json.getAsString();
        throw new JsonSyntaxException("Expected " + name + " to be a string, was " + json);
    }
    /** getString */
    public static String func_151200_h(JsonObject json, String name) {
        if (json.has(name)) return func_151206_a(json.get(name), name);
        throw new JsonSyntaxException("Missing " + name + ", expected to find a string");
    }
    /** getString with fallback */
    public static String func_151219_a(JsonObject json, String name, String fallback) {
        return json.has(name) ? func_151206_a(json.get(name), name) : fallback;
    }
    /** getItem */
    public static legacybridge.v1122.net.minecraft.item.Item func_188180_i(JsonObject json, String name) {
        if (!json.has(name)) throw new JsonSyntaxException("Missing " + name + ", expected to find an item");
        String id = func_151206_a(json.get(name), name);
        Object item = legacybridge.v1122.net.minecraftforge.fml.common.registry.ForgeRegistries.ITEMS.getValue(new ResourceLocation(id));
        if (item == null) throw new JsonSyntaxException("Expected " + name + " to be an item, was unknown string '" + id + "'");
        return (legacybridge.v1122.net.minecraft.item.Item) item;
    }
    /** getBoolean with fallback */
    public static boolean func_151209_a(JsonObject json, String name, boolean fallback) {
        if (!json.has(name)) return fallback;
        JsonElement e = json.get(name);
        if (e.isJsonPrimitive()) return e.getAsBoolean();
        throw new JsonSyntaxException("Expected " + name + " to be a Boolean, was " + e);
    }
    /** getInt */
    public static int func_151203_m(JsonObject json, String name) {
        if (!json.has(name)) throw new JsonSyntaxException("Missing " + name + ", expected to find a Int");
        JsonElement e = json.get(name);
        if (e.isJsonPrimitive() && e.getAsJsonPrimitive().isNumber()) return e.getAsInt();
        throw new JsonSyntaxException("Expected " + name + " to be a Int, was " + e);
    }
    /** getInt with fallback */
    public static int func_151208_a(JsonObject json, String name, int fallback) {
        return json.has(name) ? func_151203_m(json, name) : fallback;
    }
    /** getJsonObject(element) */
    public static JsonObject func_151210_l(JsonElement json, String name) {
        if (json.isJsonObject()) return json.getAsJsonObject();
        throw new JsonSyntaxException("Expected " + name + " to be a JsonObject, was " + json);
    }
    /** getJsonObject */
    public static JsonObject func_152754_s(JsonObject json, String name) {
        if (json.has(name)) return func_151210_l(json.get(name), name);
        throw new JsonSyntaxException("Missing " + name + ", expected to find a JsonObject");
    }
    /** getJsonArray */
    public static com.google.gson.JsonArray func_151214_t(JsonObject json, String name) {
        if (!json.has(name)) throw new JsonSyntaxException("Missing " + name + ", expected to find a JsonArray");
        JsonElement e = json.get(name);
        if (e.isJsonArray()) return e.getAsJsonArray();
        throw new JsonSyntaxException("Expected " + name + " to be a JsonArray, was " + e);
    }
    /** fromJson (strict) */
    public static Object func_193839_a(com.google.gson.Gson gson, java.io.Reader reader, Class type) {
        try {
            com.google.gson.stream.JsonReader in = new com.google.gson.stream.JsonReader(reader);
            in.setLenient(false);
            return gson.getAdapter(type).read(in);
        } catch (java.io.IOException e) {
            throw new com.google.gson.JsonParseException(e);
        }
    }
    // ---- added by tools/stubgen --merge
    public static float func_151220_d(com.google.gson.JsonElement p0, java.lang.String p1) {
        legacybridge.facade.Stub.hit("JsonUtils.func_151220_d(Lcom/google/gson/JsonElement;Ljava/lang/String;)F");
        return 0F;
    }
    // ---- added by tools/stubgen --merge
    public static boolean func_151204_g(com.google.gson.JsonObject p0, java.lang.String p1) {
        legacybridge.facade.Stub.hit("JsonUtils.func_151204_g(Lcom/google/gson/JsonObject;Ljava/lang/String;)Z");
        return false;
    }
    public static boolean func_151212_i(com.google.gson.JsonObject p0, java.lang.String p1) {
        return p0.get(p1).getAsBoolean(); // getBoolean
    }
    // ---- added by tools/stubgen --merge
    public static boolean func_151216_b(com.google.gson.JsonElement p0, java.lang.String p1) {
        legacybridge.facade.Stub.hit("JsonUtils.func_151216_b(Lcom/google/gson/JsonElement;Ljava/lang/String;)Z");
        return false;
    }
}
