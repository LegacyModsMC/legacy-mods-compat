package legacybridge.backend;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Collection;
import java.util.List;
import java.util.Locale;

/** Fixes to 1.12.2 model files that 26.3 rejects (D15). Plain Java + Gson, so it's unit-tested on real jars. */
final class LegacyModelFixes {
    private LegacyModelFixes() {}

    /**
     * 1.12.2 allowed upper case in texture names (GraviSuite: "gravisuite:items/AdvancedDrill"); 26.3
     * rejects them. For each such model, write a copy with lower-cased texture names into the generated
     * pack (it overrides the jar's), plus the texture under the lower-case name if the jar only has it
     * in upper case (1.12.2 lower-cased lookups, so mods often ship lower-case files already). Returns models fixed.
     */
    static int lowerCaseTextures(Path dir, Collection<String> jars) throws IOException {
        int fixed = 0;
        for (String jar : jars) {
            try (java.util.zip.ZipFile z = new java.util.zip.ZipFile(jar)) {
                for (var e : java.util.Collections.list(z.entries())) {
                    String n = e.getName();
                    if (!n.startsWith("assets/") || !n.contains("/models/") || !n.endsWith(".json")) continue;
                    JsonObject model;
                    try (var r = new java.io.InputStreamReader(z.getInputStream(e), StandardCharsets.UTF_8)) {
                        model = com.google.gson.JsonParser.parseReader(r).getAsJsonObject();
                    } catch (RuntimeException bad) { continue; } // not a JSON object: leave it to the game's own error
                    JsonObject tex = model.getAsJsonObject("textures");
                    boolean changed = fixOverflowingUvs(model);
                    if (tex == null) { if (changed) { Files.createDirectories(dir.resolve(n).getParent()); Files.writeString(dir.resolve(n), model.toString(), StandardCharsets.UTF_8); fixed++; } continue; }
                    // a model with its own shape and no particle texture (Thaumcraft's vis crystals): 1.12.2 broke it with its first texture
                    if (!tex.has("particle") && model.has("elements") && !tex.isEmpty()) { tex.addProperty("particle", "#" + tex.keySet().iterator().next()); changed = true; }
                    for (var t : List.copyOf(tex.entrySet())) {
                        if (!t.getValue().isJsonPrimitive()) continue;
                        String v = t.getValue().getAsString(), lower = v.toLowerCase(Locale.ROOT), fixedName = vanillaTexture(lower);
                        if (v.startsWith("#") || v.equals(fixedName)) continue;
                        tex.addProperty(t.getKey(), fixedName);
                        changed = true;
                        if (v.equals(lower)) continue; // only a vanilla rename: no texture to copy
                        int colon = v.indexOf(':');
                        String ns = colon < 0 ? "minecraft" : v.substring(0, colon), path = colon < 0 ? v : v.substring(colon + 1);
                        for (String ext : new String[]{".png", ".png.mcmeta"}) {
                            var src = z.getEntry("assets/" + ns + "/textures/" + path + ext);
                            if (src == null) continue;
                            Path dst = dir.resolve("assets/" + ns + "/textures/" + path.toLowerCase(Locale.ROOT) + ext);
                            Files.createDirectories(dst.getParent());
                            try (var in = z.getInputStream(src)) { Files.copy(in, dst, java.nio.file.StandardCopyOption.REPLACE_EXISTING); }
                        }
                    }
                    if (changed) { Files.createDirectories(dir.resolve(n).getParent()); Files.writeString(dir.resolve(n), model.toString(), StandardCharsets.UTF_8); fixed++; }
                }
            }
        }
        return fixed;
    }

    /**
     * The block model a 1.12.2 blockstate file names for a variant ({@code variantName}, e.g. "rubber"),
     * else its first model, as a 26.3 model id: "birch_leaves" -> "minecraft:block/birch_leaves".
     * Handles Forge's format ("variants": {"type": {"rubber": {"model": ...}}}) and vanilla's.
     */
    static String blockstateModel(String json, String variantName) {
        com.google.gson.JsonElement root;
        try { root = com.google.gson.JsonParser.parseString(json); } catch (RuntimeException bad) { return null; }
        if (!root.isJsonObject() || !root.getAsJsonObject().has("variants")) return null;
        String[] found = new String[2]; // [0] first model, [1] the named variant's model
        collect(root.getAsJsonObject().get("variants"), null, variantName, found);
        return modelId(found[1] != null ? found[1] : found[0]);
    }

    /**
     * The model a blockstate gives one 1.12.2 model variant ("type=copper,facing=north", "inventory"): the vanilla
     * entry of that exact name, else Forge's defaults and per-property entries combined. Null when the variant names
     * no model of its own. Forge variants that give textures get a generated model with those textures (TEXTURED).
     */
    static String variantModel(String json, String variant) {
        JsonObject e = variantEntry(json, variant);
        return e == null ? null : e.get("model").getAsString();
    }

    /** The file a mod's own model loader answers for, or null: a blockstate's "roost:roost" is models/block/roost (Roost's loader accepts that path); "block/wiring/cable" is spelled out. */
    private static legacybridge.v1122.net.minecraft.util.ResourceLocation loaderLocation(String model) {
        int colon = model.indexOf(':');
        if (colon > 0) for (String dir : new String[]{"models/", "models/block/"}) {
            var at = new legacybridge.v1122.net.minecraft.util.ResourceLocation(model.substring(0, colon), dir + model.substring(colon + 1));
            if (legacybridge.v1122.net.minecraftforge.client.model.ModelLoaderRegistry.legacyBridgeLoaderFor(at) != null) return at;
        }
        return null;
    }

    // here, not in LegacyLooks: a server makes looks too (the smoke) and can't load that class
    /** Suffix of a custom look whose blockstate variant gives the model values or textures: "@p" and their number in GIVEN. */
    private static final String PARAMS = "@p";
    private static final java.util.List<JsonObject> GIVEN = new java.util.ArrayList<>();
    /** The suffix for a variant's "custom" values and "textures" ("" without any); equal ones share a number, so they share a baked model. */
    static String given(JsonObject entry) {
        JsonObject own = new JsonObject();
        for (String k : new String[]{"custom", "textures"}) if (entry.has(k)) own.add(k, entry.get(k));
        if (own.isEmpty()) return "";
        synchronized (GIVEN) {
            if (!GIVEN.contains(own)) GIVEN.add(own);
            return PARAMS + GIVEN.indexOf(own);
        }
    }
    /** What given() stored for this look: Forge's strings, a custom value as its JSON text. */
    static com.google.common.collect.ImmutableMap<String, String> given(String look, String kind) {
        int at = look.indexOf(PARAMS), turn = look.indexOf(LegacyLooks.TURN);
        if (at < 0) return com.google.common.collect.ImmutableMap.of();
        JsonObject own;
        synchronized (GIVEN) { own = GIVEN.get(Integer.parseInt(look.substring(at + PARAMS.length(), turn < 0 ? look.length() : turn))); }
        var out = com.google.common.collect.ImmutableMap.<String, String>builder();
        if (own.get(kind) instanceof JsonObject o) o.entrySet().forEach(e -> { if (!e.getValue().isJsonNull()) out.put(e.getKey(), kind.equals("textures") ? e.getValue().getAsString() : e.getValue().toString()); });
        return out.build();
    }

    /** The look of a variantEntry whose model a mod's loader makes, with the variant's own values, textures and turn; null for any other model. */
    static String customLook(JsonObject e) {
        var at = loaderLocation(e.get("model").getAsString());
        if (at == null) return null;
        int y = e.has("y") ? e.get("y").getAsInt() : 0; // the variant's turn (Roost's facing) is applied to the loader's quads
        return LegacyLooks.CUSTOM + at + given(e) + (y == 0 ? "" : LegacyLooks.TURN + y);
    }

    /** As variantModel, with the variant's x/y rotation: {"model": id, "x"?: n, "y"?: n}, or null. */
    static JsonObject variantEntry(String json, String variant) {
        com.google.gson.JsonElement root;
        try { root = com.google.gson.JsonParser.parseString(json); } catch (RuntimeException bad) { return null; }
        if (!root.isJsonObject() || !(root.getAsJsonObject().get("variants") instanceof JsonObject variants)) return null;
        java.util.List<com.google.gson.JsonElement> parts = new java.util.ArrayList<>();
        parts.add(root.getAsJsonObject().get("defaults"));
        if (variants.has(variant)) parts.add(variants.get(variant));
        else for (String kv : variant.split(",")) {
            int eq = kv.indexOf('=');
            if (eq > 0 && variants.get(kv.substring(0, eq)) instanceof JsonObject prop) parts.add(prop.get(kv.substring(eq + 1)));
        }
        JsonObject out = new JsonObject(), textures = new JsonObject(), custom = new JsonObject();
        com.google.gson.JsonElement transform = null;
        JsonArray submodels = new JsonArray();
        for (var part : parts) {
            if (part != null && part.isJsonArray() && !part.getAsJsonArray().isEmpty()) part = part.getAsJsonArray().get(0);
            if (part == null || !part.isJsonObject()) continue;
            var o = part.getAsJsonObject();
            if (o.has("submodel")) { // Forge: a model added by this property value (BuildCraft's frame arm); x/y beside it turn the submodel, not the block
                JsonObject sub = new JsonObject();
                var sm = o.get("submodel");
                if (sm.isJsonPrimitive()) { sub.addProperty("model", modelId(sm.getAsString())); for (String k : new String[]{"x", "y"}) if (o.get(k) instanceof com.google.gson.JsonPrimitive v) sub.add(k, v); }
                else if (sm.isJsonObject() && sm.getAsJsonObject().get("model") instanceof com.google.gson.JsonPrimitive m) {
                    sub.addProperty("model", modelId(m.getAsString()));
                    for (String k : new String[]{"x", "y"}) if (sm.getAsJsonObject().get(k) instanceof com.google.gson.JsonPrimitive v) sub.add(k, v);
                }
                if (sub.has("model")) submodels.add(sub);
                if (o.get("model") instanceof com.google.gson.JsonPrimitive v) out.add("model", v);
                continue;
            }
            for (String k : new String[]{"model", "x", "y"}) if (o.get(k) instanceof com.google.gson.JsonPrimitive v) out.add(k, v);
            if (o.get("textures") instanceof JsonObject t) t.entrySet().forEach(en -> textures.add(en.getKey(), en.getValue()));
            if (o.has("transform")) transform = o.get("transform");
            if (o.get("custom") instanceof JsonObject c) c.entrySet().forEach(en -> custom.add(en.getKey(), en.getValue()));
        }
        if (!submodels.isEmpty()) out.add("submodels", submodels); // shortcut: a submodel's own textures are not applied; add when a mod's submodel names some
        String model = out.has("model") ? modelId(out.get("model").getAsString()) : null;
        if (model == null) return null;
        if (model.endsWith(".obj")) { // Forge's OBJ loader (Thaumcraft's pillars, thaumometer): NeoForge's own OBJ loader draws it
            model = objModel(model, textures, custom.get("flip-v") instanceof com.google.gson.JsonPrimitive f && f.getAsBoolean());
            if (model == null) return null;
            JsonObject display = displayOf(transform); // the blockstate places the item (thaumometer flat and low without it)
            out.addProperty("model", display == null ? model : textured(model, new JsonObject(), display));
            return out;
        }
        // a mod's own model loader draws this model: keep its name (lookOf asks the loader), the blockstate's textures are not for a JSON copy
        if (loaderLocation(model) != null) {
            out.addProperty("model", model);
            if (!custom.isEmpty()) out.add("custom", custom); // Forge gave the model both (IModel.process and retexture)
            if (!textures.isEmpty()) out.add("textures", textures);
            return out;
        }
        JsonObject display = displayOf(transform);
        if (display != null && !modelExists(model)) display = null; // (a model it doesn't ship stays unlisted) // Forge's blockstate "transform": how the item sits in the gui, hand and on the ground
        out.addProperty("model", textures.isEmpty() && display == null ? model : textured(model, textures, display)); // Forge's blockstate gives the textures (cube_all + all=...)
        return out;
    }

    /** Material files for OBJ models (path in the generated pack -> text), written by LegacyClientAssets.generate. */
    static final java.util.Map<String, String> OBJ_MATERIALS = new java.util.concurrent.ConcurrentHashMap<>();

    /**
     * A 1.12.2 OBJ model ("thaumcraft:block/pillar.obj") as a NeoForge "neoforge:obj" model, or null if the jar lacks it.
     * 1.12.2 .mtl files name texture files ("thaumcraft:items\\scanner.png") and the blockstate can replace a material's
     * texture ("#body"); NeoForge reads map_Kd as a texture slot, so a copy of the .mtl names each material's own slot.
     */
    static String objModel(String model, JsonObject overrides, boolean flipV) {
        int colon = model.indexOf(':');
        String ns = model.substring(0, colon), name = model.substring(colon + 1).replaceFirst("^block/", "");
        String obj = null;
        for (String dir : new String[]{"models/block/", "models/item/", "models/"})
            if (LegacyContent.hasEntry("assets/" + ns + "/" + dir + name)) { obj = dir + name; break; }
        if (obj == null) return null;
        String objText = LegacyContent.jarText("assets/" + ns + "/" + obj), lib = null;
        if (objText != null) for (String line : objText.split("\\R")) if (line.trim().startsWith("mtllib ")) { lib = line.trim().substring(7).trim(); break; }
        String mtl = lib == null ? null : LegacyContent.jarText("assets/" + ns + "/" + obj.substring(0, obj.lastIndexOf('/') + 1) + lib);
        java.util.Map<String, String> named = new java.util.LinkedHashMap<>();
        for (var en : overrides.entrySet()) if (en.getValue().isJsonPrimitive()) named.put(en.getKey(), en.getValue().getAsString());
        String id = objModel(ns, obj, mtl, named, flipV);
        for (var texture : TEXTURED.get(id).getAsJsonObject("textures").entrySet()) // a .mtl names any folder (textures/models/): the atlas reads only blocks/ and items/ whole
            LegacyClientAssets.addPlainFile(texture.getValue().getAsString());
        return id;
    }

    /** objModel's work, given the .obj's path in its jar ("models/item/scanner.obj") and its .mtl's text (null if none). */
    static String objModel(String ns, String obj, String mtl, java.util.Map<String, String> overrides, boolean flipV) {
        JsonObject json = new JsonObject(), tex = new JsonObject();
        json.addProperty("loader", "neoforge:obj");
        json.addProperty("model", ns + ":" + obj);
        json.addProperty("flip_v", flipV);
        StringBuilder copy = new StringBuilder();
        if (mtl != null) {
            String material = null;
            for (String line : mtl.split("\\R")) {
                String t = line.trim();
                if (t.startsWith("newmtl ")) material = t.substring(7).trim();
                if (t.startsWith("map_Kd ") && material != null) {
                    String file = t.substring(t.lastIndexOf(' ') + 1).replace('\\', '/').replaceFirst("\\.png$", "").replaceFirst("^(.*:)?textures/", "$1");
                    tex.addProperty(material, vanillaTexture((file.contains(":") ? file : ns + ":" + file).toLowerCase(Locale.ROOT)));
                    copy.append("map_Kd #").append(material).append('\n');
                    continue;
                }
                copy.append(line).append('\n');
            }
        }
        overrides.forEach((k, v) -> tex.addProperty(k.replaceFirst("^#", ""), vanillaTexture(v.toLowerCase(Locale.ROOT))));
        if (!tex.has("particle") && !tex.isEmpty()) tex.add("particle", tex.entrySet().iterator().next().getValue());
        json.add("textures", tex);
        String hash = java.util.UUID.nameUUIDFromBytes(json.toString().getBytes(StandardCharsets.UTF_8)).toString();
        if (mtl != null) {
            OBJ_MATERIALS.put("assets/legacybridge/models/obj/" + hash + ".mtl", copy.toString());
            json.addProperty("mtl_override", "legacybridge:models/obj/" + hash + ".mtl");
        }
        String id = "legacybridge:block/forge_state/" + hash;
        TEXTURED.putIfAbsent(id, json);
        return id;
    }

    /** Models Forge blockstates' textures make: their model with those textures (written by LegacyClientAssets.generate). */
    static final java.util.Map<String, JsonObject> TEXTURED = new java.util.concurrent.ConcurrentHashMap<>();

    private static String textured(String parent, JsonObject textures, JsonObject display) {
        JsonObject m = new JsonObject(), t = new JsonObject();
        m.addProperty("parent", parent);
        if (display != null) m.add("display", display);
        for (var en : textures.entrySet()) {
            if (!en.getValue().isJsonPrimitive()) continue;
            String v = en.getValue().getAsString();
            if (!v.startsWith("#") && v.indexOf(':') < 0) v = "minecraft:" + v;
            v = vanillaTexture(v);
            t.addProperty(en.getKey(), v);
        }
        m.add("textures", t);
        String id = "legacybridge:block/forge_state/" + java.util.UUID.nameUUIDFromBytes(m.toString().getBytes(java.nio.charset.StandardCharsets.UTF_8));
        TEXTURED.putIfAbsent(id, m);
        return id;
    }

    private static JsonObject view(double rx, double ry, double rz, double tx, double ty, double tz, double sc) {
        JsonObject v = new JsonObject();
        v.add("rotation", arr(rx, ry, rz)); v.add("translation", arr(tx, ty, tz)); v.add("scale", arr(sc, sc, sc));
        return v;
    }

    private static JsonArray arr(double... d) { JsonArray a = new JsonArray(); for (double x : d) a.add(x); return a; }

    /**
     * 1.12.2's per-view item placement from a Forge blockstate "transform" as a model "display" block: "forge:default-block"
     * (vanilla's block/block) and "forge:default-item", or an object with gui/ground/fixed/head/thirdperson/firstperson (+ _righthand/_lefthand)
     * (Forge's "scale" may be one number). Null when it names nothing known (then the parent's own display applies).
     * shortcut: "forge:default-tool" and mirrored left-hand views aren't built; add when a mod's item looks wrong in the other hand.
     */
    static JsonObject displayOf(com.google.gson.JsonElement t) {
        if (t == null) return null;
        JsonObject d = new JsonObject();
        if (t.isJsonPrimitive()) {
            switch (t.getAsString()) {
                case "forge:default-block" -> {
                    d.add("gui", view(30, 225, 0, 0, 0, 0, 0.625)); d.add("ground", view(0, 0, 0, 0, 3, 0, 0.25)); d.add("fixed", view(0, 0, 0, 0, 0, 0, 0.5));
                    d.add("thirdperson_righthand", view(75, 45, 0, 0, 2.5, 0, 0.375)); d.add("thirdperson_lefthand", view(75, 45, 0, 0, 2.5, 0, 0.375));
                    d.add("firstperson_righthand", view(0, 45, 0, 0, 0, 0, 0.4)); d.add("firstperson_lefthand", view(0, 225, 0, 0, 0, 0, 0.4));
                }
                case "forge:default-item" -> {
                    d.add("ground", view(0, 0, 0, 0, 2, 0, 0.5)); d.add("head", view(0, 180, 0, 0, 13, 7, 1)); d.add("fixed", view(0, 180, 0, 0, 0, 0, 1));
                    d.add("thirdperson_righthand", view(0, 0, 0, 0, 3, 1, 0.55)); d.add("thirdperson_lefthand", view(0, 0, 0, 0, 3, 1, 0.55));
                    d.add("firstperson_righthand", view(0, -90, 25, 1.13, 3.2, 1.13, 0.68)); d.add("firstperson_lefthand", view(0, -90, 25, 1.13, 3.2, 1.13, 0.68));
                }
                default -> { return null; }
            }
            return d;
        }
        if (!t.isJsonObject()) return null;
        for (var en : t.getAsJsonObject().entrySet()) {
            if (!(en.getValue() instanceof JsonObject v)) continue;
            JsonObject o = new JsonObject();
            // Forge's blockstate translation is in blocks, a model's display translation in 1/16ths
            if (v.get("translation") instanceof JsonArray a && a.size() == 3) o.add("translation", arr(a.get(0).getAsDouble() * 16, a.get(1).getAsDouble() * 16, a.get(2).getAsDouble() * 16));
            var rotation = rotationOf(v.get("rotation"));
            if (rotation != null) o.add("rotation", rotation);
            if (v.get("scale") instanceof JsonArray a && a.size() == 3) o.add("scale", a);
            else if (v.get("scale") instanceof com.google.gson.JsonPrimitive n && n.isNumber()) o.add("scale", arr(n.getAsDouble(), n.getAsDouble(), n.getAsDouble()));
            if (o.isEmpty()) continue;
            String k = en.getKey();
            if (k.equals("thirdperson") || k.equals("firstperson")) { d.add(k + "_righthand", o); d.add(k + "_lefthand", o); } else d.add(k, o);
        }
        return d.isEmpty() ? null : d;
    }

    /** Forge's rotation: [x, y, z], or turns applied in order ([{"x": 90}, {"y": 45}] or one such object), as a display block's x, y, z. */
    private static JsonArray rotationOf(com.google.gson.JsonElement r) {
        if (r instanceof JsonArray a && a.size() == 3 && a.get(0).isJsonPrimitive()) return a;
        if (r instanceof JsonObject one) { JsonArray a = new JsonArray(); a.add(one); r = a; }
        if (!(r instanceof JsonArray turns)) return null;
        var q = new org.joml.Quaternionf();
        for (var turn : turns) {
            if (!(turn instanceof JsonObject o)) return null;
            for (var en : o.entrySet()) {
                float rad = (float) Math.toRadians(en.getValue().getAsDouble());
                if (en.getKey().equals("x")) q.rotateX(rad); else if (en.getKey().equals("y")) q.rotateY(rad); else q.rotateZ(rad);
            }
        }
        var e = q.getEulerAnglesXYZ(new org.joml.Vector3f());
        return arr(Math.toDegrees(e.x), Math.toDegrees(e.y), Math.toDegrees(e.z));
    }

    /** A model a variant may name: vanilla's, one generated from a Forge blockstate's textures, or one in a mod's jar. */
    static boolean modelExists(String model) {
        int colon = model.indexOf(':');
        return model.startsWith("minecraft:") || TEXTURED.containsKey(model)
                || LegacyContent.hasEntry("assets/" + model.substring(0, colon) + "/models/" + model.substring(colon + 1) + ".json");
    }

    /** A 1.12.2 blockstate model name as a 26.3 model id (relative to models/block/ unless it says item/). */
    private static String modelId(String m) {
        if (m == null) return null;
        if (m.equals("forge:item-layer")) return "minecraft:item/generated"; // Forge's flat item (layer0..n); Thaumcraft saplings, curios, plates
        int colon = m.indexOf(':');
        String ns = colon < 0 ? "minecraft" : m.substring(0, colon), path = colon < 0 ? m : m.substring(colon + 1);
        path = path.startsWith("block/") || path.startsWith("item/") ? path : "block/" + path; // 1.12.2: relative to models/block/
        path = path.toLowerCase(Locale.ROOT); // as 1.12.2 read every name (Tinkers' glass asks for "connected_3_T1")
        if (ns.equals("minecraft")) path = RENAMED.getOrDefault(path, path);
        return ns + ":" + path;
    }

    /** The png in a mod jar for a 1.12.2 sprite name ("buildcraftcore:lasers/power_low" -> "assets/buildcraftcore/textures/lasers/power_low.png"). */
    static String spriteFile(String name) { int c = name.indexOf(':'); return "assets/" + name.substring(0, c) + "/textures/" + name.substring(c + 1) + ".png"; }

    /** True for a sprite whose folder the atlas doesn't read whole (anything but blocks/ and items/): it needs its own single-file source. */
    static boolean outsideAtlasFolders(String name) { String path = name.substring(name.indexOf(':') + 1); return !path.startsWith("blocks/") && !path.startsWith("items/"); }

    /** Textures mods' models name outside their blocks/ and items/ folders (1.12.2 had one atlas for all), present in their jar. */
    static java.util.Set<String> otherFolderTextures(Collection<String> jars) throws IOException {
        java.util.Set<String> out = new java.util.TreeSet<>();
        for (String jar : jars) {
            try (java.util.zip.ZipFile z = new java.util.zip.ZipFile(jar)) {
                for (var e : java.util.Collections.list(z.entries())) {
                    String n = e.getName();
                    if (!n.startsWith("assets/") || !n.contains("/models/") || !n.endsWith(".json")) continue;
                    JsonObject tex;
                    try (var r = new java.io.InputStreamReader(z.getInputStream(e), StandardCharsets.UTF_8)) {
                        tex = com.google.gson.JsonParser.parseReader(r).getAsJsonObject().getAsJsonObject("textures");
                    } catch (RuntimeException bad) { continue; }
                    if (tex == null) continue;
                    for (var t : tex.entrySet()) {
                        if (!t.getValue().isJsonPrimitive()) continue;
                        String v = t.getValue().getAsString().toLowerCase(Locale.ROOT);
                        int colon = v.indexOf(':');
                        if (colon < 0 || v.startsWith("minecraft:") || v.indexOf('/', colon) < 0) continue;
                        String ns = v.substring(0, colon), path = v.substring(colon + 1);
                        if (path.startsWith("blocks/") || path.startsWith("items/") || path.startsWith("block/") || path.startsWith("item/")) continue;
                        if (z.getEntry("assets/" + ns + "/textures/" + path + ".png") != null) out.add(v);
                    }
                }
            }
        }
        return out;
    }

    /** A 1.12.2 vanilla texture name as 26.3's: blocks/ and items/ became block/ and item/, and some files were renamed. Other names unchanged. */
    static String vanillaTexture(String v) {
        if (v.equals("forge:items/bucket_base")) return "minecraft:item/bucket"; // Forge's own picture, in no mod's jar
        if (v.startsWith("#") || (v.indexOf(':') >= 0 && !v.startsWith("minecraft:"))) return v;
        String p = v.substring(v.indexOf(':') + 1), folder = p.startsWith("blocks/") ? "block/" : p.startsWith("items/") ? "item/" : null;
        if (folder == null) return v.startsWith("minecraft:") ? "minecraft:" + TEXTURE_RENAMED.getOrDefault(p, p) : v;
        String name = folder + p.substring(p.indexOf('/') + 1);
        return "minecraft:" + TEXTURE_RENAMED.getOrDefault(name, name);
    }

    /**
     * 1.12.2 let a face with no "uv" read outside its texture when its element sticks out of the 0..16 cube (Tinkers' tank
     * knob, y 16..17: default v -1..0); 26.3 throws "Cannot compute translucency out of bounds" and drops the whole model.
     * Gives such a face the explicit uv, moved into the texture by whole 16s. True if any face changed.
     */
    static String fixOverflowingUvsJson(String json) {
        JsonObject m = com.google.gson.JsonParser.parseString(json).getAsJsonObject();
        return fixOverflowingUvs(m) ? m.toString() : null;
    }

    static boolean fixOverflowingUvs(JsonObject model) {
        boolean changed = false;
        if (!(model.get("elements") instanceof JsonArray elements)) return false;
        for (var el : elements) {
            if (!(el instanceof JsonObject o) || !(o.get("from") instanceof JsonArray f) || !(o.get("to") instanceof JsonArray t) || !(o.get("faces") instanceof JsonObject faces)) continue;
            if (f.size() < 3 || t.size() < 3) continue;
            double[] a, b;
            try { // Tinkers' tool models hold templates ("4 + progress_size") here: not ours
                a = new double[] {f.get(0).getAsDouble(), f.get(1).getAsDouble(), f.get(2).getAsDouble()};
                b = new double[] {t.get(0).getAsDouble(), t.get(1).getAsDouble(), t.get(2).getAsDouble()};
            } catch (RuntimeException notNumbers) { continue; }
            for (var face : faces.entrySet()) {
                if (!(face.getValue() instanceof JsonObject fo) || fo.has("uv")) continue;
                double[] uv = switch (face.getKey()) { // the 1.12.2 defaults
                    case "down" -> new double[] {a[0], b[2], b[0], a[2]};
                    case "up" -> new double[] {a[0], a[2], b[0], b[2]};
                    case "north" -> new double[] {b[0], 16 - b[1], a[0], 16 - a[1]};
                    case "south" -> new double[] {a[0], 16 - b[1], b[0], 16 - a[1]};
                    case "west" -> new double[] {a[2], 16 - b[1], b[2], 16 - a[1]};
                    case "east" -> new double[] {b[2], 16 - b[1], a[2], 16 - a[1]};
                    default -> null;
                };
                if (uv == null) continue;
                boolean out = false;
                for (int axis = 0; axis < 2; axis++) {
                    double lo = Math.min(uv[axis], uv[axis + 2]), hi = Math.max(uv[axis], uv[axis + 2]);
                    if (lo >= 0 && hi <= 16) continue;
                    out = true;
                    double shift = -Math.floor(lo / 16) * 16;
                    uv[axis] = Math.max(0, Math.min(16, uv[axis] + shift));
                    uv[axis + 2] = Math.max(0, Math.min(16, uv[axis + 2] + shift));
                }
                if (!out) continue;
                JsonArray arr = new JsonArray();
                for (double d : uv) arr.add(d);
                fo.add("uv", arr);
                changed = true;
            }
        }
        return changed;
    }

    /** A resource path "textures/blocks/x.png" as today's; any other path unchanged. */
    static String vanillaTexturePath(String path) {
        if (!path.startsWith("textures/") || !path.endsWith(".png")) return path;
        String name = path.substring(9, path.length() - 4);
        return "textures/" + vanillaTexture("minecraft:" + name).substring(10) + ".png";
    }

    /** 1.12.2's vanilla textures that have another name today, "block/planks_oak" -> "block/oak_planks": all of them. */
    private static final java.util.Map<String, String> TEXTURE_RENAMED = renamedTextures();

    private static java.util.Map<String, String> renamedTextures() {
        var out = new java.util.HashMap<String, String>();
        try (var in = legacybridge.facade.vanilla.VanillaContent.class.getResourceAsStream("/legacybridge/vanilla-textures.tsv")) {
            new String(in.readAllBytes(), java.nio.charset.StandardCharsets.UTF_8).lines().filter(l -> !l.startsWith("#")).map(l -> l.split("\t")).forEach(l -> out.put(l[0], l[1]));
        } catch (java.io.IOException e) { throw new java.io.UncheckedIOException(e); }
        return java.util.Map.copyOf(out);
    }

    /** Every name that table gives (the unit test looks for the files). */
    static java.util.Collection<String> texturesToday() { return TEXTURE_RENAMED.values(); }

    /** Vanilla block models 26.3 renamed (Tinkers' slime grass names "grass"); each keeps 1.12.2's texture slots. */
    private static final java.util.Map<String, String> RENAMED = java.util.Map.ofEntries(
            java.util.Map.entry("block/builtin/generated", "item/generated"), // Forge blockstates' flat "inventory" variants (ProjectE interdiction torch)
            java.util.Map.entry("block/grass", "block/grass_block"),
            java.util.Map.entry("block/grass_normal", "block/grass_block"), // Thaumcraft's ambient grass
            java.util.Map.entry("block/tall_grass", "block/tinted_cross"),
            java.util.Map.entry("block/slime", "block/slime_block"),
            java.util.Map.entry("block/torch_wall", "block/template_torch_wall"),
            java.util.Map.entry("block/normal_torch_wall", "block/wall_torch"),
            java.util.Map.entry("block/half_slab", "block/slab"),
            java.util.Map.entry("block/trapdoor_bottom", "block/template_trapdoor_bottom"),
            java.util.Map.entry("block/trapdoor_top", "block/template_trapdoor_top"),
            java.util.Map.entry("block/trapdoor_open", "block/template_trapdoor_open"),
            java.util.Map.entry("block/pane_post", "block/template_glass_pane_post"),
            java.util.Map.entry("block/pane_side", "block/template_glass_pane_side"),
            java.util.Map.entry("block/pane_side_alt", "block/template_glass_pane_side_alt"),
            java.util.Map.entry("block/pane_noside", "block/template_glass_pane_noside"),
            java.util.Map.entry("block/pane_noside_alt", "block/template_glass_pane_noside_alt"),
            java.util.Map.entry("block/upper_slab", "block/slab_top"),
            java.util.Map.entry("block/fence_gate_closed", "block/template_fence_gate"),
            java.util.Map.entry("block/fence_gate_open", "block/template_fence_gate_open"),
            java.util.Map.entry("block/wall_gate_closed", "block/template_fence_gate_wall"),
            java.util.Map.entry("block/wall_gate_open", "block/template_fence_gate_wall_open"),
            java.util.Map.entry("block/wall_post", "block/template_wall_post"),
            java.util.Map.entry("block/wall_side", "block/template_wall_side"),
            java.util.Map.entry("block/normal_torch", "block/template_torch"),
            java.util.Map.entry("block/door_bottom", "block/door_bottom_left"),
            java.util.Map.entry("block/door_top", "block/door_top_left"),
            java.util.Map.entry("block/door_bottom_rh", "block/door_bottom_right"),
            java.util.Map.entry("block/door_top_rh", "block/door_top_right"),
            java.util.Map.entry("block/normal_rail_flat", "block/rail_flat"),
            java.util.Map.entry("block/normal_rail_curved", "block/rail_curved"),
            java.util.Map.entry("block/normal_rail_raised_ne", "block/template_rail_raised_ne"),
            java.util.Map.entry("block/normal_rail_raised_sw", "block/template_rail_raised_sw"));

    /** Stand-in models under the old vanilla names (a mod model's "parent"), for those the game no longer has; "builtin/entity" is empty (LegacyBuiltinItem draws). */
    static java.util.Map<String, JsonObject> vanillaAliases() {
        java.util.Map<String, JsonObject> out = new java.util.TreeMap<>();
        RENAMED.forEach((old, now) -> {
            if (old.startsWith("block/builtin/") || net.minecraft.world.level.Level.class.getResource("/assets/minecraft/models/" + old + ".json") != null) return;
            JsonObject m = new JsonObject();
            m.addProperty("parent", "minecraft:" + now);
            out.put(old, m);
        });
        JsonObject entity = new JsonObject();
        entity.addProperty("gui_light", "side");
        out.put("builtin/entity", entity);
        return out;
    }

    private static void collect(com.google.gson.JsonElement e, String key, String variantName, String[] found) {
        if (e.isJsonArray()) { for (var x : e.getAsJsonArray()) collect(x, key, variantName, found); return; }
        if (!e.isJsonObject()) return;
        var o = e.getAsJsonObject();
        if (o.has("model") && o.get("model").isJsonPrimitive()) {
            String m = o.get("model").getAsString();
            if (found[0] == null) found[0] = m;
            if (found[1] == null && variantName != null && variantName.equals(key)) found[1] = m;
            return;
        }
        for (var entry : o.entrySet()) collect(entry.getValue(), entry.getKey(), variantName, found);
    }

    // ---- looks (D20): the model and rotation a 1.12.2 state draws with

    private static final java.util.Map<legacybridge.v1122.net.minecraft.block.Block, legacybridge.v1122.net.minecraft.client.renderer.block.statemap.IStateMapper> MAPPERS = new java.util.concurrent.ConcurrentHashMap<>();
    /** A mapper's whole state -> model table per block: it builds the table for every state each call (IC2's machines: thousands of states, startup took minutes). */
    private static final java.util.Map<legacybridge.v1122.net.minecraft.block.Block, java.util.Map<?, ?>> STATE_MAPS = new java.util.concurrent.ConcurrentHashMap<>();
    private static final java.util.Map<String, String> LOOKS = new java.util.concurrent.ConcurrentHashMap<>(); // location -> look ("" for none): asked per block while drawing

    /**
     * A vanilla "multipart" blockstate (IC2's iron fence): every part whose "when" matches the variant's properties, as a
     * composite look ("model|x|y;model|x|y"), or "" when none matches. "when" values may list alternatives ("a|b"), and
     * {"OR": [...]} matches if any of its conditions does, as in 1.12.2. shortcut: "uvlock" is ignored (a rotated side's
     * texture turns with it); honour it when a mod's rotated part shows its texture turned.
     */
    static String multipartLook(String json, String variant) {
        com.google.gson.JsonElement root;
        try { root = com.google.gson.JsonParser.parseString(json); } catch (RuntimeException bad) { return ""; }
        if (!root.isJsonObject() || !(root.getAsJsonObject().get("multipart") instanceof JsonArray parts)) return "";
        java.util.Map<String, String> props = new java.util.HashMap<>();
        for (String kv : variant.split(",")) { int eq = kv.indexOf('='); if (eq > 0) props.put(kv.substring(0, eq), kv.substring(eq + 1)); }
        StringBuilder out = new StringBuilder();
        for (var part : parts) {
            if (!part.isJsonObject()) continue;
            var o = part.getAsJsonObject();
            if (o.has("when") && !matches(o.get("when"), props)) continue;
            var apply = o.get("apply");
            if (apply != null && apply.isJsonArray() && !apply.getAsJsonArray().isEmpty()) apply = apply.getAsJsonArray().get(0); // weighted choices: the first
            if (apply == null || !apply.isJsonObject() || !(apply.getAsJsonObject().get("model") instanceof com.google.gson.JsonPrimitive m)) continue;
            String model = modelId(m.getAsString());
            if (!modelExists(model)) continue;
            var a = apply.getAsJsonObject();
            if (out.length() > 0) out.append(';');
            out.append(model).append('|').append(a.has("x") ? a.get("x").getAsInt() : 0).append('|').append(a.has("y") ? a.get("y").getAsInt() : 0);
        }
        return out.toString();
    }

    private static boolean matches(com.google.gson.JsonElement when, java.util.Map<String, String> props) {
        if (!when.isJsonObject()) return false;
        var o = when.getAsJsonObject();
        if (o.get("OR") instanceof JsonArray any) { for (var c : any) if (matches(c, props)) return true; return false; }
        for (var en : o.entrySet()) {
            String have = props.get(en.getKey());
            if (have == null || !en.getValue().isJsonPrimitive()) return false;
            if (!java.util.Arrays.asList(en.getValue().getAsString().split("\\|")).contains(have)) return false;
        }
        return true;
    }

    /** Drawn by its actual state's look: LegacyClientAssets writes those looks' models, registerStandalone bakes them. */
    static boolean drawsLook(LegacyBridgeBlock b) { return b instanceof LegacyBridgeEntityBlock || drawsActualState(b); }

    /**
     * A block without a tile entity whose 1.12.2 look depends on its surroundings: its code overrides getActualState
     * (BuildCraft's frame joins its neighbours; fences, walls). Its look is worked out when its chunk is drawn.
     */
    static boolean drawsActualState(LegacyBridgeBlock b) {
        return ACTUAL_STATE.computeIfAbsent(b, k -> {
            // a block its mod gave a state mapper (IC2 Classic's ores and casings, drawn by models it baked in code)
            if (legacybridge.v1122.net.minecraftforge.client.model.ModelLoader.legacyBridgeStateMappers().containsKey(k.legacy())) return true;
            return legacybridge.facade.Overrides.has(k.legacy().getClass(), legacybridge.v1122.net.minecraft.block.Block.class, "func_176221_a");
        });
    }
    private static final java.util.Map<LegacyBridgeBlock, Boolean> ACTUAL_STATE = new java.util.concurrent.ConcurrentHashMap<>();

    /**
     * The look of a 1.12.2 state, "model|x|y" (e.g. "ic2:block/generator/electric/generator_active|90|0"): the mod's
     * state mapper (else 1.12.2's default) names the blockstate file and variant, the blockstate the model and rotation.
     * Null when it names no model we have.
     */
    static String lookOf(legacybridge.v1122.net.minecraft.block.Block block, legacybridge.v1122.net.minecraft.block.state.IBlockState state) {
        var mapper = MAPPERS.computeIfAbsent(block, b -> legacybridge.v1122.net.minecraftforge.client.model.ModelLoader.legacyBridgeStateMappers()
                .getOrDefault(b, new legacybridge.v1122.net.minecraft.client.renderer.block.statemap.DefaultStateMapper()));
        Object location = mapper instanceof legacybridge.v1122.net.minecraft.client.renderer.block.statemap.StateMapperBase base
                ? base.legacyBridgeLocation(state) : STATE_MAPS.computeIfAbsent(block, b -> (java.util.Map<?, ?>) mapper.func_178130_a(b)).get(state);
        if (!(location instanceof legacybridge.v1122.net.minecraft.client.renderer.block.model.ModelResourceLocation mrl)) return null;
        String look = LOOKS.computeIfAbsent(mrl.toString(), k -> {
            if (legacybridge.v1122.net.minecraft.client.renderer.block.model.ModelManager.LEGACY_BRIDGE.legacyBridgeBaked().containsKey(k)) return LegacyLooks.CUSTOM + k; // a model its mod baked in code (ModelBakeEvent)
            if (legacybridge.v1122.net.minecraftforge.client.model.ModelLoaderRegistry.legacyBridgeLoaderFor(mrl) != null) return LegacyLooks.CUSTOM + k; // a mod loader's model for this state (1.12.2 asked the loaders before the blockstate)
            String text = LegacyContent.jarText("assets/" + mrl.func_110624_b() + "/blockstates/" + mrl.func_110623_a() + ".json");
            JsonObject e = text == null ? null : variantEntry(text, mrl.func_177518_c());
            if (e == null) return text == null ? "" : multipartLook(text, mrl.func_177518_c());
            String model = e.get("model").getAsString();
            String loaders = customLook(e); // 1.12.2 asked the mods' model loaders before the JSON files
            if (loaders != null) return loaders;
            if (!modelExists(model)) return "";
            StringBuilder parts = new StringBuilder(model + "|" + (e.has("x") ? e.get("x").getAsInt() : 0) + "|" + (e.has("y") ? e.get("y").getAsInt() : 0));
            if (e.get("submodels") instanceof JsonArray subs) for (var s : subs) { // further parts drawn with it: "model|x|y;model|x|y"
                var so = s.getAsJsonObject();
                String sm = so.get("model").getAsString();
                if (modelExists(sm)) parts.append(';').append(sm).append('|').append(so.has("x") ? so.get("x").getAsInt() : 0).append('|').append(so.has("y") ? so.get("y").getAsInt() : 0);
            }
            return parts.toString();
        });
        return look.isEmpty() ? null : look;
    }

    /** A Forge blockstate's texture names, best first: "particle" wherever it is given, then the rest in file order. */
    static List<String> blockstateTextures(String json) {
        var particle = new java.util.ArrayList<String>();
        var rest = new java.util.ArrayList<String>();
        if (json != null) try { collectTextures(com.google.gson.JsonParser.parseString(json), particle, rest); } catch (RuntimeException bad) { /* not JSON */ }
        particle.addAll(rest);
        return particle;
    }

    private static void collectTextures(com.google.gson.JsonElement e, List<String> particle, List<String> rest) {
        if (e.isJsonArray()) for (var x : e.getAsJsonArray()) collectTextures(x, particle, rest);
        if (!e.isJsonObject()) return;
        for (var en : e.getAsJsonObject().entrySet()) {
            if (en.getKey().equals("textures") && en.getValue().isJsonObject()) {
                for (var t : en.getValue().getAsJsonObject().entrySet())
                    if (t.getValue().isJsonPrimitive() && !t.getValue().getAsString().startsWith("#"))
                        (t.getKey().replaceFirst("^#", "").equals("particle") ? particle : rest).add(t.getValue().getAsString());
            } else collectTextures(en.getValue(), particle, rest);
        }
    }
}
