// Started as a GENERATED STUB (tools/stubgen); hand-implemented to 1.12.2 semantics.
package legacybridge.v1122.net.minecraft.util;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonSyntaxException;
import com.google.gson.JsonArray;

/** Vanilla 1.12.2's typed JSON getters: a missing or wrongly typed member is a JsonSyntaxException. */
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
    public static JsonArray func_151214_t(JsonObject json, String name) {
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
    public static float func_151220_d(JsonElement p0, String p1) { if (p0.isJsonPrimitive() && p0.getAsJsonPrimitive().isNumber()) return p0.getAsFloat(); throw new JsonSyntaxException("Expected " + p1 + " to be a Float, was " + p0); }
    /** hasField */
    public static boolean func_151204_g(JsonObject p0, String p1) { return p0 != null && p0.get(p1) != null; }
    /** isJsonPrimitive */
    public static boolean func_151201_f(JsonObject p0, String p1) { return func_151204_g(p0, p1) && p0.get(p1).isJsonPrimitive(); }
    /** isString */
    public static boolean func_151205_a(JsonObject p0, String p1) { return func_151204_g(p0, p1) && func_151211_a(p0.get(p1)); }
    public static boolean func_151211_a(JsonElement p0) { return p0.isJsonPrimitive() && p0.getAsJsonPrimitive().isString(); }
    /** isNumber */
    public static boolean func_188175_b(JsonElement p0) { return p0.isJsonPrimitive() && p0.getAsJsonPrimitive().isNumber(); }
    /** isBoolean */
    public static boolean func_180199_c(JsonObject p0, String p1) { return func_151204_g(p0, p1) && p0.get(p1).isJsonPrimitive() && p0.getAsJsonPrimitive(p1).isBoolean(); }
    /** isJsonArray */
    public static boolean func_151202_d(JsonObject p0, String p1) { return func_151204_g(p0, p1) && p0.get(p1).isJsonArray(); }
    /** getFloat, getJsonObject, getJsonArray with fallback */
    public static float func_151221_a(JsonObject p0, String p1, float p2) { return p0.has(p1) ? func_151220_d(p0.get(p1), p1) : p2; }
    public static JsonObject func_151218_a(JsonObject p0, String p1, JsonObject p2) { return p0.has(p1) ? func_151210_l(p0.get(p1), p1) : p2; }
    public static JsonArray func_151213_a(JsonObject p0, String p1, JsonArray p2) { return p0.has(p1) ? func_151207_m(p0.get(p1), p1) : p2; }
    public static boolean func_151212_i(JsonObject p0, String p1) {
        return p0.get(p1).getAsBoolean(); // getBoolean
    }
    public static boolean func_151216_b(JsonElement p0, String p1) {
        if (p0.isJsonPrimitive()) return p0.getAsBoolean(); // getBoolean(element)
        throw new JsonSyntaxException("Expected " + p1 + " to be a Boolean, was " + p0);
    }
    /** getFloat */
    public static float func_151217_k(JsonObject p0, String p1) { if (!p0.has(p1)) throw new JsonSyntaxException("Missing " + p1 + ", expected to find a Float"); JsonElement e = p0.get(p1); if (e.isJsonPrimitive() && e.getAsJsonPrimitive().isNumber()) return e.getAsFloat(); throw new JsonSyntaxException("Expected " + p1 + " to be a Float, was " + e); }
    /** getInt(element) */
    public static int func_151215_f(JsonElement p0, String p1) { if (p0.isJsonPrimitive() && p0.getAsJsonPrimitive().isNumber()) return p0.getAsInt(); throw new JsonSyntaxException("Expected " + p1 + " to be a Int, was " + p0); }
    /** getJsonArray(element) */
    public static JsonArray func_151207_m(JsonElement p0, String p1) { if (p0.isJsonArray()) return p0.getAsJsonArray(); throw new JsonSyntaxException("Expected " + p1 + " to be a JsonArray, was " + p0); }
    /** toString */
    public static String func_151222_d(JsonElement p0) { return String.valueOf(p0); }
}
