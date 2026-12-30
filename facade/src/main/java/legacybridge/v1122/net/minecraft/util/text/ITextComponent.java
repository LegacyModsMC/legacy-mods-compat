// GENERATED STUB by tools/stubgen from the 1.12.2 API surface used by the target mods.
// Edit freely: stubgen never overwrites an existing file. Unimplemented members call Stub.hit(...).
package legacybridge.v1122.net.minecraft.util.text;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public interface ITextComponent extends java.lang.Iterable<legacybridge.v1122.net.minecraft.util.text.ITextComponent> {
    /** setStyle */
    legacybridge.v1122.net.minecraft.util.text.ITextComponent func_150255_a(legacybridge.v1122.net.minecraft.util.text.Style style);
    /** getUnformattedText: the plain text */
    java.lang.String func_150260_c();
    /** getFormattedText: with 1.12.2 formatting codes */
    java.lang.String func_150254_d();
    // ---- added by tools/stubgen --merge
    default legacybridge.v1122.net.minecraft.util.text.ITextComponent func_150257_a(legacybridge.v1122.net.minecraft.util.text.ITextComponent p0) {
        legacybridge.facade.Stub.hit("ITextComponent.func_150257_a(Lnet/minecraft/util/text/ITextComponent;)Lnet/minecraft/util/text/ITextComponent;");
        return this;
    }
    // ---- added by tools/stubgen --merge
    default legacybridge.v1122.net.minecraft.util.text.Style func_150256_b() {
        legacybridge.facade.Stub.hit("ITextComponent.func_150256_b()Lnet/minecraft/util/text/Style;");
        return null;
    }
    // ---- added by tools/stubgen --merge
    default legacybridge.v1122.net.minecraft.util.text.ITextComponent func_150259_f() {
        legacybridge.facade.Stub.hit("ITextComponent.func_150259_f()Lnet/minecraft/util/text/ITextComponent;");
        return this;
    }
    public static class Serializer implements com.google.gson.JsonDeserializer<legacybridge.v1122.net.minecraft.util.text.ITextComponent>, com.google.gson.JsonSerializer<legacybridge.v1122.net.minecraft.util.text.ITextComponent> {
        public legacybridge.v1122.net.minecraft.util.text.ITextComponent deserialize(com.google.gson.JsonElement p0, java.lang.reflect.Type p1, com.google.gson.JsonDeserializationContext p2) { return legacyBridgeRead(p0); }
        public com.google.gson.JsonElement serialize(legacybridge.v1122.net.minecraft.util.text.ITextComponent p0, java.lang.reflect.Type p1, com.google.gson.JsonSerializationContext p2) { return legacyBridgeWrite(p0); }
        /** componentToJson */
        public static java.lang.String func_150696_a(legacybridge.v1122.net.minecraft.util.text.ITextComponent p0) { return legacyBridgeWrite(p0).toString(); }
        /** jsonToComponent */
        public static legacybridge.v1122.net.minecraft.util.text.ITextComponent func_150699_a(java.lang.String p0) { return p0 == null ? null : legacyBridgeRead(com.google.gson.JsonParser.parseString(p0)); }
        public Serializer() {}
        // shortcut: text, translations, colour and bold (all Style keeps); scores, selectors, clicks and hovers are left out
        private static com.google.gson.JsonElement legacyBridgeWrite(ITextComponent c) {
            var out = new com.google.gson.JsonObject();
            if (c instanceof TextComponentTranslation t) {
                out.addProperty("translate", t.key);
                var with = new com.google.gson.JsonArray();
                for (Object a : t.args) with.add(a instanceof ITextComponent x ? legacyBridgeWrite(x) : new com.google.gson.JsonPrimitive(String.valueOf(a)));
                if (!with.isEmpty()) out.add("with", with);
            } else out.addProperty("text", c.func_150260_c());
            var style = c.func_150256_b();
            if (style.color != null) out.addProperty("color", style.color.func_96297_d());
            if (style.bold != null) out.addProperty("bold", style.bold);
            var extra = new com.google.gson.JsonArray();
            if (c instanceof TextComponentBase b) for (var s : b.legacyBridgeSiblings()) extra.add(legacyBridgeWrite(s));
            if (!extra.isEmpty()) out.add("extra", extra);
            return out;
        }
        private static ITextComponent legacyBridgeRead(com.google.gson.JsonElement in) {
            if (in.isJsonPrimitive()) return new TextComponentString(in.getAsString());
            if (in instanceof com.google.gson.JsonArray list && !list.isEmpty()) {
                var first = legacyBridgeRead(list.get(0));
                for (int i = 1; i < list.size(); i++) first.func_150257_a(legacyBridgeRead(list.get(i)));
                return first;
            }
            if (!(in instanceof com.google.gson.JsonObject o)) throw new com.google.gson.JsonParseException("Don't know how to turn " + in + " into a Component");
            var with = new java.util.ArrayList<Object>();
            if (o.has("with")) for (var a : o.getAsJsonArray("with")) with.add(legacyBridgeRead(a));
            ITextComponent out = o.has("translate") ? new TextComponentTranslation(o.get("translate").getAsString(), with.toArray()) : new TextComponentString(o.has("text") ? o.get("text").getAsString() : "");
            if (o.has("color")) out.func_150256_b().func_150238_a(TextFormatting.func_96300_b(o.get("color").getAsString()));
            if (o.has("bold")) out.func_150256_b().func_150227_a(o.get("bold").getAsBoolean());
            if (o.has("extra")) for (var s : o.getAsJsonArray("extra")) out.func_150257_a(legacyBridgeRead(s));
            return out;
        }
    }
}
