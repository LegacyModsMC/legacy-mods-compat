package legacybridge.backend;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import net.minecraft.network.chat.Component;
import net.minecraft.server.packs.PackLocationInfo;
import net.minecraft.server.packs.PackSelectionConfig;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.PathPackResources;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.repository.PackCompatibility;
import net.minecraft.server.packs.repository.PackSource;
import net.minecraft.world.flag.FeatureFlagSet;
import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.neoforge.event.AddPackFindersEvent;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import java.util.function.Consumer;

/**
 * Client resources for bridged legacy content (DECISIONS D15). NeoForge already serves each legacy
 * jar's own assets as a mod pack (1.12.2 models and textures mostly load in 26.3 unchanged); this adds one
 * generated pack with what 26.3 needs and 1.12.2 jars lack: blockstates per metadata, item model definitions
 * that pick the variant from the stack's custom model data, and atlas sources for 1.12.2's
 * "blocks/" and "items/" texture folders. The generated files live in the game directory, never the repo.
 */
final class LegacyClientAssets {
    private LegacyClientAssets() {}

    static void onAddPackFinders(AddPackFindersEvent event) {
        if (event.getPackType() != PackType.CLIENT_RESOURCES) return;
        event.addRepositorySource(LegacyClientAssets::addPacks);
    }

    private static boolean generated; // made once per game start: mods' jars and registrations don't change after it, and it takes 20+ s

    private static void addPacks(Consumer<Pack> out) {
        PackSelectionConfig required = new PackSelectionConfig(true, Pack.Position.TOP, false);
        Pack.Metadata meta = new Pack.Metadata(Component.literal("Legacy Mods Compat"), PackCompatibility.COMPATIBLE, FeatureFlagSet.of(), List.of(), true);
        Path dir = FMLPaths.GAMEDIR.get().resolve("legacybridge").resolve("generated-assets");
        try {
            postModelRegistry();
            if (!generated || !Files.isDirectory(dir)) generate(dir);
            generated = true;
        } catch (IOException e) {
            LegacyBridgeMod.LOG.error("couldn't write legacy client assets to {}", dir, e);
            return;
        }
        out.accept(new Pack(new PackLocationInfo("legacybridge/generated", Component.literal("Legacy Mods Compat (generated)"), PackSource.BUILT_IN, Optional.empty()),
                new PathPackResources.PathResourcesSupplier(dir), meta, required));
    }

    /** Empty a generated folder (only our generated files live there), so files from earlier runs can't linger. */
    static void clear(Path dir) throws IOException {
        if (Files.exists(dir)) try (var old = Files.walk(dir)) {
            for (Path f : old.sorted(Comparator.reverseOrder()).toList()) Files.delete(f);
        }
    }

    static void generate(Path dir) throws IOException {
        long started = System.nanoTime();
        clear(dir);
        int items = 0, missing = 0;
        registeredUsed = 0;
        Set<net.minecraft.resources.Identifier> blockstatesWritten = new HashSet<>();
        StringBuilder report = new StringBuilder("id\tmeta\tunlocalized\tname\tmodel\n");
        for (LegacyRegistration.Bridged b : LegacyRegistration.bridgedItems()) {
            String ns = b.id().getNamespace(), path = b.id().getPath();
            if (b.legacy() instanceof legacybridge.v1122.net.minecraft.item.ItemMonsterPlacer) { spawnEgg(dir); items++; continue; }
            List<LegacyContent.Variant> placed = LegacyContent.variants(b.legacy(), ns, path);
            List<LegacyContent.Variant> variants = placed.stream().map(v -> registered(b.legacy(), v)).toList(); // the item models the mod registered (blocks keep theirs)
            for (LegacyContent.Variant v : variants) report.append(b.id()).append('\t').append(v.meta()).append('\t').append(v.key()).append('\t').append(v.name()).append('\t').append(v.model()).append('\n');
            String fallback = variants.stream().map(LegacyContent.Variant::model).filter(Objects::nonNull).findFirst().orElse(null);
            if (fallback == null || (placed.size() == 1 && registeredMeshModels(b.legacy()).size() > 1)) { // a mesh definition that names models only for real stacks (IC2's booze mug): all it can name, chosen per stack
                JsonObject mesh = meshDefinition(b.legacy());
                if (mesh != null) { write(dir.resolve("assets/" + ns + "/items/" + path + ".json"), mesh); items++; continue; }
            }
            if (fallback == null) { missing++; continue; } // no model in the jar: the game shows its missing-model cube
            List<String> levels = LegacyContent.levelModels(ns, path);
            JsonObject def = levels.size() > 1 ? levelDefinition(levels) : itemDefinition(variants, fallback);
            if (LegacyContent.nbtKeyed(b.legacy(), ns, path)) def = keyDefinition(b.legacy(), ns, path, def);
            def = withOverrides(b.legacy(), fallback, def);
            write(dir.resolve("assets/" + ns + "/items/" + path + ".json"), def);
            if (b.modern() instanceof net.minecraft.world.item.BlockItem bi && bi.getBlock() instanceof LegacyBridgeBlock lb) {
                var blockId = net.minecraft.core.registries.BuiltInRegistries.BLOCK.getKey(lb); // looked up by block id, not item id
                List<LegacyContent.Variant> withExtras = new ArrayList<>(placed);
                if (blockId.toString().equals("ic2:te")) { // shortcut: IC2 by name; generalise if another mod has tiles with no item variant. IC2 cables are te tiles with none (D17): a copper node in the middle
                    write(dir.resolve("assets/ic2/models/block/legacybridge/cable.json"), cableNode("ic2:blocks/wiring/cable/copper_cable_0"));
                    withExtras.add(new LegacyContent.Variant(IC2_CABLE, "ic2.te.cable", "Cable", "ic2:block/legacybridge/cable"));
                }
                JsonObject bs = blockstate(withExtras, placed.stream().map(LegacyContent.Variant::model).filter(Objects::nonNull).findFirst().orElse(fallback), lb.maxMeta());
                forgeStates(lb, blockId.getNamespace(), blockId.getPath(), bs.getAsJsonObject("variants"));
                write(dir.resolve("assets/" + blockId.getNamespace() + "/blockstates/" + blockId.getPath() + ".json"),
                        lb.connects() ? cableMultipart(dir, bs) : bs);
                blockstatesWritten.add(blockId);
            }
            items++;
        }
        // Each 1.12.2 folder into its own atlas only: 26.3 looks textures up in the item atlas first, and a
        // block texture baked from the item atlas draws as the missing texture in the world.
        JsonObject blocksAtlas = atlasSource("blocks"), spritesSource = new JsonObject();
        spritesSource.addProperty("type", "minecraft:directory");
        spritesSource.addProperty("source", SPRITE_FOLDER);
        spritesSource.addProperty("prefix", "");
        blocksAtlas.getAsJsonArray("sources").add(spritesSource);
        var singles = new java.util.TreeSet<>(LegacyModelFixes.otherFolderTextures(LegacyContent.jarEntries().keySet()));
        singles.addAll(OTHER_FOLDER_SPRITES);
        for (String tex : singles) { // BuildCraft's addons/, plugs/; Thaumcraft's entity/: just those files
            JsonObject single = new JsonObject();
            single.addProperty("type", "minecraft:single");
            single.addProperty("resource", tex);
            blocksAtlas.getAsJsonArray("sources").add(single);
        }
        write(dir.resolve("assets/minecraft/atlases/blocks.json"), blocksAtlas);
        writeSprites(dir);
        // the block model behind a mod's code-made model: a cube with no texture (the missing texture shows only if the mod's own quads fail)
        write(dir.resolve("assets/legacybridge/models/block/code_model.json"), com.google.gson.JsonParser.parseString(
                "{\"parent\":\"minecraft:block/cube_all\",\"textures\":{\"all\":\"legacybridge:block/code_model\"}}").getAsJsonObject());
        write(dir.resolve("assets/minecraft/atlases/items.json"), atlasSource("items"));
        // the one equipment asset all 1.12.2 armour shares; its texture is chosen per item (LegacyArmorLooks)
        write(dir.resolve("assets/legacybridge/equipment/legacy_armor.json"), com.google.gson.JsonParser.parseString(
                "{\"layers\":{\"humanoid\":[{\"texture\":\"legacybridge:legacy_armor\"},{\"texture\":\"legacybridge:legacy_armor_overlay\"}],\"humanoid_leggings\":[{\"texture\":\"legacybridge:legacy_armor\"},{\"texture\":\"legacybridge:legacy_armor_overlay\"}]}}").getAsJsonObject());
        pigSaddle(dir);
        for (var alias : LegacyModelFixes.vanillaAliases().entrySet()) // parents 26.3 renamed, still named by 1.12.2 models
            write(dir.resolve("assets/minecraft/models/" + alias.getKey() + ".json"), alias.getValue());
        // bridged blocks no block item places (IC2 dynamite is placed by its own item): model from the block's own name
        for (var e : LegacyRegistration.blocks().entrySet()) {
            if (!(e.getValue() instanceof LegacyBridgeBlock lb)) continue;
            var blockId = net.minecraft.core.registries.BuiltInRegistries.BLOCK.getKey(lb);
            if (blockstatesWritten.contains(blockId)) continue;
            String model = LegacyContent.blockModel(lb.legacy(), blockId.getNamespace(), blockId.getPath());
            if (model == null && lb.legacy() instanceof legacybridge.v1122.net.minecraftforge.fluids.IFluidBlock fb && fb.getFluid() != null) {
                // 1.12.2 drew fluid blocks with Forge's fluid renderer, no model file: a still-liquid block, tinted with the fluid's colour (LegacyScreen)
                // shortcut: no sloped flowing surface or flow animation; render them through the modern fluid renderer if that matters in play
                JsonObject m = box(LegacyFluids.sprite(fb.getFluid().getStill()).toString(), new int[]{0, 0, 0, 16, 14, 16});
                for (var face : m.getAsJsonArray("elements").get(0).getAsJsonObject().getAsJsonObject("faces").entrySet()) face.getValue().getAsJsonObject().addProperty("tintindex", 0);
                model = blockId.getNamespace() + ":block/legacybridge/fluid/" + blockId.getPath();
                write(dir.resolve("assets/" + blockId.getNamespace() + "/models/block/legacybridge/fluid/" + blockId.getPath() + ".json"), m);
            }
            if (model == null) { // no item model to start from (Tinkers' congealed slime): the mod's Forge blockstate alone
                JsonObject vs = new JsonObject();
                forgeStates(lb, blockId.getNamespace(), blockId.getPath(), vs);
                if (vs.isEmpty()) continue;
                var first = vs.entrySet().iterator().next().getValue();
                for (int meta = 0; meta <= lb.maxMeta(); meta++) if (!vs.has("meta=" + meta)) vs.add("meta=" + meta, first);
                JsonObject bs = new JsonObject();
                bs.add("variants", vs);
                write(dir.resolve("assets/" + blockId.getNamespace() + "/blockstates/" + blockId.getPath() + ".json"), bs);
                blockstatesWritten.add(blockId);
                continue;
            }
            write(dir.resolve("assets/" + blockId.getNamespace() + "/blockstates/" + blockId.getPath() + ".json"),
                    blockstate(List.of(), model, lb.maxMeta()));
            blockstatesWritten.add(blockId);
        }
        // Hide the mods' own 1.12.2 blockstate files: they name properties bridge blocks don't have, and one
        // bad file makes the game drop a block's whole definition, ours included.
        JsonArray hidden = new JsonArray();
        for (String ns : new TreeSet<>(blockstatesWritten.stream().map(net.minecraft.resources.Identifier::getNamespace).toList())) {
            JsonObject pattern = new JsonObject();
            pattern.addProperty("namespace", java.util.regex.Pattern.quote(ns));
            pattern.addProperty("path", "blockstates/.*");
            hidden.add(pattern);
        }
        JsonObject filter = new JsonObject(), mcmeta = new JsonObject();
        filter.add("block", hidden);
        mcmeta.add("filter", filter);
        write(dir.resolve("pack.mcmeta"), mcmeta);
        // tile-entity blocks' looks are worked out now, so the models their Forge blockstates' textures make exist on disk
        for (var block : LegacyRegistration.blocks().values()) {
            if (!(block instanceof LegacyBridgeEntityBlock b)) continue;
            for (Object st : b.legacy().func_176194_O().func_177619_a())
                try { LegacyModelFixes.lookOf(b.legacy(), (legacybridge.v1122.net.minecraft.block.state.IBlockState) st); } catch (RuntimeException ignored) { }
        }
        for (var m : LegacyModelFixes.TEXTURED.entrySet())
            write(dir.resolve("assets/legacybridge/models/" + m.getKey().substring("legacybridge:".length()) + ".json"), m.getValue());
        for (var m : LegacyModelFixes.OBJ_MATERIALS.entrySet()) { Files.createDirectories(dir.resolve(m.getKey()).getParent()); Files.writeString(dir.resolve(m.getKey()), m.getValue(), StandardCharsets.UTF_8); }
        for (var m : LegacyContent.generatedModels().entrySet()) { // cubes for blocks the mod drew in code (IC2 machines)
            JsonObject model = new JsonObject(), textures = new JsonObject();
            model.addProperty("parent", "minecraft:block/orientable_with_bottom");
            m.getValue().forEach(textures::addProperty);
            model.add("textures", textures);
            String ns = m.getKey().substring(0, m.getKey().indexOf(':')), path = m.getKey().substring(m.getKey().indexOf(':') + 1);
            write(dir.resolve("assets/" + ns + "/models/" + path + ".json"), model);
        }
        if (net.neoforged.fml.loading.FMLEnvironment.getDist() == net.neoforged.api.distmarker.Dist.CLIENT) { effectIcons(dir); legacyWidgets(dir); blueWater(dir); jpgTextures(dir); } // reads vanilla's client resources
        int lowered = LegacyModelFixes.lowerCaseTextures(dir, LegacyContent.jarEntries().keySet());
        // shortcut: Roost by name; label more here only if another mod's own loader needs a stand-in. Roost draws its chicken through its own ICustomModelLoader (LegacyLooks custom look, extended state from the tile entity); this box JSON is only the stand-in the modern model manager loads for the state
        if (LegacyContent.hasEntry("assets/roost/models/block/roost_box.json") && !LegacyContent.hasEntry("assets/roost/models/block/roost.json")) {
            JsonObject alias = new JsonObject();
            alias.addProperty("parent", "roost:block/roost_box");
            write(dir.resolve("assets/roost/models/block/roost.json"), alias);
        }
        Files.writeString(dir.resolve("variants.tsv"), report, StandardCharsets.UTF_8); // what was matched, for diagnosing missing models
        LegacyBridgeMod.LOG.info("legacy client assets: {} items with models, {} without, {} variants with the mod's registered model, {} models with upper-case textures fixed, in {} ({} ms)", items, missing, registeredUsed, lowered, dir, (System.nanoTime() - started) / 1_000_000);
    }


    /** The models of an item's mesh definition that its mod listed with registerItemVariants, by 1.12.2 location, that we have. */
    static java.util.Map<String, String> registeredMeshModels(legacybridge.v1122.net.minecraft.item.Item item) {
        var out = new java.util.TreeMap<String, String>();
        if (!legacybridge.v1122.net.minecraftforge.client.model.ModelLoader.legacyBridgeMeshes().containsKey(item)) return out;
        var set = legacybridge.v1122.net.minecraft.client.renderer.block.model.ModelBakery.legacyBridgeItemVariants().get(item);
        if (set == null) return out;
        for (var rl : set) {
            if (!(rl instanceof legacybridge.v1122.net.minecraft.client.renderer.block.model.ModelResourceLocation mrl)) continue;
            String model = modelOf(mrl);
            if (model != null) out.put(mrl.toString(), model);
        }
        return out;
    }

    /**
     * An item whose model only a mesh definition names, per stack (ModelLoader.setCustomMeshDefinition; IC2's booze mug encodes
     * the brew in its metadata): every model the mesh names for metadata 0..32767, in a legacybridge:legacy_mesh definition
     * that asks the mesh for the stack drawn (LegacyItemModel.Mesh). Null if it names none.
     * shortcut: models that depend on NBT rather than metadata aren't found; probe NBT variants when a mod needs that.
     */
    private static JsonObject meshDefinition(legacybridge.v1122.net.minecraft.item.Item item) {
        var mesh = legacybridge.v1122.net.minecraftforge.client.model.ModelLoader.legacyBridgeMeshes().get(item);
        if (mesh == null) return null;
        JsonObject models = new JsonObject();
        for (int meta = 0; meta < 32768; meta++) {
            legacybridge.v1122.net.minecraft.client.renderer.block.model.ModelResourceLocation mrl;
            try { mrl = mesh.func_178113_a(new legacybridge.v1122.net.minecraft.item.ItemStack(item, 1, meta)); } catch (RuntimeException e) { continue; }
            if (mrl == null || models.has(mrl.toString())) continue;
            String model = modelOf(mrl);
            if (model != null) models.add(mrl.toString(), plain(model));
        }
        // models a mesh picks by NBT (IC2's nano saber "active") aren't found by metadata: the mod lists them with registerItemVariants
        registeredMeshModels(item).forEach((k, v) -> { if (!models.has(k)) models.add(k, plain(v)); });
        if (models.isEmpty()) return null;
        JsonObject def = new JsonObject(), m = new JsonObject();
        m.addProperty("type", LegacyItemModel.MESH_TYPE.toString());
        m.add("models", models);
        def.add("model", m);
        return def;
    }

    /** 1.12.2's effect icon sheet (inventory.png), by index: today's vanilla effect sprites in those places. */
    private static final String[] ICONS = {"speed", "slowness", "haste", "mining_fatigue", "strength", "weakness", "poison", "regeneration",
            "invisibility", "hunger", "jump_boost", "nausea", "night_vision", "blindness", "resistance", "fire_resistance",
            "water_breathing", "wither", "absorption", "levitation", "glowing", "luck", "unluck"};

    /**
     * A mod effect that pointed at an icon in vanilla's 1.12.2 sheet (Potion.setIconIndex; IC2's radiation uses poison's place)
     * gets that vanilla icon as its own sprite (textures/mob_effect/<its name>, the gui atlas), which today's game looks up by the effect's id.
     * shortcut: an icon drawn by the mod's own renderInventoryEffect isn't used; draw it when a mod's effect needs that.
     */
    @SuppressWarnings("unchecked")
    private static void effectIcons(Path dir) throws IOException {
        var reg = (legacybridge.facade.registry.LegacyRegistry<legacybridge.v1122.net.minecraft.potion.Potion>) legacybridge.v1122.net.minecraftforge.fml.common.registry.ForgeRegistries.POTIONS;
        for (Object k : reg.getKeys()) {
            var key = (legacybridge.v1122.net.minecraft.util.ResourceLocation) k;
            if (key.func_110624_b().equals("minecraft")) continue;
            int index = ((legacybridge.v1122.net.minecraft.potion.Potion) reg.getValue(key)).func_76392_e();
            if (index < 0 || index >= ICONS.length) continue;
            var icon = net.minecraft.client.Minecraft.getInstance().getVanillaPackResources().fullResources().getResource(net.minecraft.server.packs.PackType.CLIENT_RESOURCES,
                    net.minecraft.resources.Identifier.withDefaultNamespace("textures/mob_effect/" + ICONS[index] + ".png"));
            if (icon == null) { LegacyBridgeMod.LOG.warn("no vanilla effect icon {} for {}", ICONS[index], key); continue; }
            try (var in = icon.get()) {
                var id = LegacyRegistration.modernId(key);
                Path out = dir.resolve("assets/" + id.getNamespace() + "/textures/mob_effect/" + id.getPath() + ".png");
                Files.createDirectories(out.getParent());
                Files.write(out, in.readAllBytes());
            }
        }
    }

    /**
     * 1.12.2's vanilla button sheet (textures/gui/widgets.png), which mods bind to draw vanilla-style buttons (IC2's
     * VanillaButton), rebuilt from today's sprites at its old places: hotbar 0,0; selection 0,22; disabled, normal and
     * hovered button at y 46, 66 and 86. shortcut: only this sheet; rebuild icons.png the same way when a mod draws from it.
     */
    private static void legacyWidgets(Path dir) throws IOException {
        var res = net.minecraft.client.Minecraft.getInstance().getVanillaPackResources().fullResources();
        var sheet = new java.awt.image.BufferedImage(256, 256, java.awt.image.BufferedImage.TYPE_INT_ARGB);
        var g = sheet.createGraphics();
        String[][] parts = {{"hud/hotbar", "0", "0"}, {"hud/hotbar_selection", "0", "22"}, {"widget/button_disabled", "0", "46"}, {"widget/button", "0", "66"}, {"widget/button_highlighted", "0", "86"}};
        for (String[] part : parts) {
            var png = res.getResource(net.minecraft.server.packs.PackType.CLIENT_RESOURCES, net.minecraft.resources.Identifier.withDefaultNamespace("textures/gui/sprites/" + part[0] + ".png"));
            if (png == null) { LegacyBridgeMod.LOG.warn("no vanilla sprite {} for the legacy widgets sheet", part[0]); continue; }
            try (var in = png.get()) { g.drawImage(javax.imageio.ImageIO.read(in), Integer.parseInt(part[1]), Integer.parseInt(part[2]), null); }
        }
        g.dispose();
        Path out = dir.resolve("assets/minecraft/textures/gui/widgets.png");
        Files.createDirectories(out.getParent());
        javax.imageio.ImageIO.write(sheet, "png", out.toFile());
    }

    /** 1.12.2 loaded .jpg textures (Thaumcraft's research backgrounds); today only png is read, whatever the name: the same file as png content. */
    private static void jpgTextures(Path dir) throws IOException {
        for (var jar : LegacyContent.jarEntries().entrySet()) {
            var names = jar.getValue().stream().filter(n -> n.startsWith("assets/") && n.contains("/textures/") && n.endsWith(".jpg")).toList();
            if (names.isEmpty()) continue;
            try (var zip = new java.util.zip.ZipFile(jar.getKey())) {
                for (String n : names) {
                    var image = javax.imageio.ImageIO.read(zip.getInputStream(zip.getEntry(n)));
                    if (image == null) continue;
                    Path out = dir.resolve(n);
                    Files.createDirectories(out.getParent());
                    javax.imageio.ImageIO.write(image, "png", out.toFile());
                }
            }
        }
    }

    /** The old mods' spawn egg: a pale shell and its spots, each tinted with the mob's colour. Own drawing. */
    private static void spawnEgg(Path dir) throws IOException {
        JsonObject def = new JsonObject();
        def.add("model", plain("legacybridge:item/spawn_egg"));
        write(dir.resolve("assets/legacybridge/items/spawn_egg.json"), def);
        write(dir.resolve("assets/legacybridge/models/item/spawn_egg.json"), com.google.gson.JsonParser.parseString(
                "{\"parent\":\"minecraft:item/generated\",\"textures\":{\"layer0\":\"legacybridge:items/spawn_egg\",\"layer1\":\"legacybridge:items/spawn_egg_spots\"}}").getAsJsonObject());
        var shell = new java.awt.image.BufferedImage(16, 16, java.awt.image.BufferedImage.TYPE_INT_ARGB);
        var spots = new java.awt.image.BufferedImage(16, 16, java.awt.image.BufferedImage.TYPE_INT_ARGB);
        int[][] at = {{6, 4}, {9, 6}, {5, 8}, {8, 10}, {11, 10}, {6, 12}, {10, 13}}; // each spot's corner, 2x2
        for (int y = 1; y < 15; y++) for (int x = 2; x < 14; x++) {
            double dx = (x - 7.5) / 5.5, dy = y < 9 ? (y - 9) / 8.0 : (y - 9) / 5.8; // an egg: tall above its middle, round below
            double r = dx * dx + dy * dy;
            if (r > 1) continue;
            int light = r > 0.72 ? 0x90 : (int) (0xFF - 0x30 * Math.max(0, dx + dy)); // a dark rim, lit from the top left
            int argb = 0xFF000000 | light << 16 | light << 8 | light;
            shell.setRGB(x, y, argb);
            for (int[] s : at) if (r <= 0.72 && x >= s[0] && x < s[0] + 2 && y >= s[1] && y < s[1] + 2) spots.setRGB(x, y, argb);
        }
        Path textures = dir.resolve("assets/legacybridge/textures/items");
        Files.createDirectories(textures);
        javax.imageio.ImageIO.write(shell, "png", textures.resolve("spawn_egg.png").toFile());
        javax.imageio.ImageIO.write(spots, "png", textures.resolve("spawn_egg_spots.png").toFile());
    }

    /** 1.12.2's water sprite was blue; today's is grey (tinted per biome). Mods that draw the water block's own sprite (Thaumcraft's crucible) get this copy in vanilla's default water colour. */
    static final String BLUE_WATER = "legacybridge:blocks/water_still";

    private static void blueWater(Path dir) throws IOException {
        var res = net.minecraft.client.Minecraft.getInstance().getVanillaPackResources().fullResources();
        Path out = dir.resolve("assets/legacybridge/textures/blocks/water_still.png");
        Files.createDirectories(out.getParent());
        for (String ext : new String[] {"", ".mcmeta"}) {
            var in = res.getResource(net.minecraft.server.packs.PackType.CLIENT_RESOURCES, net.minecraft.resources.Identifier.withDefaultNamespace("textures/block/water_still.png" + ext));
            if (in == null) { LegacyBridgeMod.LOG.warn("no vanilla water texture{}", ext); return; }
            try (var s = in.get()) {
                if (!ext.isEmpty()) { Files.write(out.resolveSibling("water_still.png.mcmeta"), s.readAllBytes()); continue; }
                var grey = javax.imageio.ImageIO.read(s);
                var blue = new java.awt.image.BufferedImage(grey.getWidth(), grey.getHeight(), java.awt.image.BufferedImage.TYPE_INT_ARGB);
                for (int x = 0; x < grey.getWidth(); x++) for (int y = 0; y < grey.getHeight(); y++) blue.setRGB(x, y, tint(grey.getRGB(x, y), 0x3F76E4));
                javax.imageio.ImageIO.write(blue, "png", out.toFile());
            }
        }
    }

    /** An ARGB pixel multiplied by an RGB colour, alpha kept. */
    static int tint(int argb, int rgb) {
        int out = argb & 0xFF000000;
        for (int shift = 0; shift <= 16; shift += 8) out |= ((argb >> shift & 255) * (rgb >> shift & 255) / 255) << shift;
        return out;
    }

    /** select on custom model data string 0 (the legacy metadata); metadata 0 has no data, so it's the fallback. */
    private static JsonObject itemDefinition(List<LegacyContent.Variant> variants, String fallback) {
        JsonObject root = new JsonObject();
        JsonObject select = new JsonObject();
        select.addProperty("type", "minecraft:select");
        select.addProperty("property", "minecraft:custom_model_data");
        select.addProperty("index", 0);
        JsonArray cases = new JsonArray();
        for (LegacyContent.Variant v : variants) {
            if (v.meta() == 0 || v.model() == null) continue;
            JsonObject c = new JsonObject();
            c.addProperty("when", Integer.toString(v.meta()));
            c.add("model", plain(v.model()));
            cases.add(c);
        }
        select.add("cases", cases);
        LegacyContent.Variant zero = variants.stream().filter(v -> v.meta() == 0 && v.model() != null).findFirst().orElse(null);
        select.add("fallback", plain(zero != null ? zero.model() : fallback));
        root.add("model", cases.isEmpty() ? plain(zero != null ? zero.model() : fallback) : select);
        return root;
    }

    /**
     * The model JSON's "overrides" (1.12.2 item properties: ProjectE's Gem of Eternal Density shows another model while Active):
     * a legacybridge:legacy_overrides definition that asks the item's property getters for the stack drawn (LegacyItemModel.Overrides).
     */
    private static JsonObject withOverrides(legacybridge.v1122.net.minecraft.item.Item item, String model, JsonObject def) {
        if (model == null || model.indexOf(':') < 0 || model.startsWith("minecraft:")) return def;
        String text = LegacyContent.jarText("assets/" + model.substring(0, model.indexOf(':')) + "/models/" + model.substring(model.indexOf(':') + 1) + ".json");
        if (text == null) return def;
        var list = new com.google.gson.Gson().fromJson(text, JsonObject.class).getAsJsonArray("overrides");
        if (list == null || list.isEmpty()) return def;
        JsonArray out = new JsonArray();
        for (var e : list) {
            if (!e.isJsonObject() || !(e.getAsJsonObject().get("model") instanceof com.google.gson.JsonPrimitive m) || !e.getAsJsonObject().has("predicate")) continue;
            String id = m.getAsString().contains(":") ? m.getAsString() : model.substring(0, model.indexOf(':')) + ":" + m.getAsString();
            if (!LegacyModelFixes.modelExists(id)) continue;
            JsonObject o = new JsonObject();
            o.add("predicates", e.getAsJsonObject().get("predicate"));
            o.add("model", plain(id));
            out.add(o);
        }
        if (out.isEmpty()) return def;
        JsonObject wrapped = new JsonObject(), m = new JsonObject();
        m.addProperty("type", "legacybridge:legacy_overrides"); // literal: LegacyItemModel is a client class, this runs on the dedicated server too
        m.add("base", def.get("model"));
        m.add("overrides", out);
        wrapped.add("model", m);
        return wrapped;
    }

    /** NBT variants (IC2 cable kinds): select on custom model data string 2, the variant's key; else the metadata definition. */
    private static JsonObject keyDefinition(legacybridge.v1122.net.minecraft.item.Item legacy, String ns, String path, JsonObject metaDefinition) {
        JsonArray cases = new JsonArray();
        Set<String> seen = new HashSet<>();
        for (var sub : LegacyContent.subItems(legacy)) {
            String key = LegacyContent.unlocalized(sub);
            if (key == null || !seen.add(key)) continue;
            String model = LegacyContent.keyModel(ns, key, path);
            if (model == null) continue;
            JsonObject c = new JsonObject();
            c.addProperty("when", key);
            c.add("model", plain(model));
            cases.add(c);
        }
        if (cases.isEmpty()) return metaDefinition;
        JsonObject select = new JsonObject();
        select.addProperty("type", "minecraft:select");
        select.addProperty("property", "minecraft:custom_model_data");
        select.addProperty("index", 2);
        select.add("cases", cases);
        select.add("fallback", metaDefinition.get("model"));
        JsonObject root = new JsonObject();
        root.add("model", select);
        return root;
    }

    /** Model by charge level: select on custom model data string 1 (LegacyStacks puts the level there). */
    private static JsonObject levelDefinition(List<String> levels) {
        JsonObject select = new JsonObject();
        select.addProperty("type", "minecraft:select");
        select.addProperty("property", "minecraft:custom_model_data");
        select.addProperty("index", 1);
        JsonArray cases = new JsonArray();
        for (int i = 0; i < levels.size(); i++) {
            JsonObject c = new JsonObject();
            c.addProperty("when", Integer.toString(i));
            c.add("model", plain(levels.get(i)));
            cases.add(c);
        }
        select.add("cases", cases);
        select.add("fallback", plain(levels.get(0)));
        JsonObject root = new JsonObject();
        root.add("model", select);
        return root;
    }

    private static JsonObject atlasSource(String folder) {
        JsonObject src = new JsonObject();
        src.addProperty("type", "minecraft:directory");
        src.addProperty("source", folder);
        src.addProperty("prefix", folder + "/");
        JsonArray sources = new JsonArray();
        sources.add(src);
        JsonObject atlas = new JsonObject();
        atlas.add("sources", sources);
        return atlas;
    }

    /** LegacyBuiltinItem's model type, here because the server writes these files too and that class needs client classes. */
    static final String BUILTIN_TYPE = "legacybridge:legacy_builtin";

    /** Whether the mod's model file says the item draws itself. */
    private static boolean isBuiltin(String model) {
        int colon = model.indexOf(':');
        if (colon < 0) return false;
        String text = LegacyContent.jarText("assets/" + model.substring(0, colon) + "/models/" + model.substring(colon + 1) + ".json");
        return text != null && text.replaceAll("\\s", "").contains("\"parent\":\"builtin/entity\"");
    }

    private static JsonObject plain(String model) {
        JsonObject m = new JsonObject();
        if (model.startsWith(LegacyLooks.CUSTOM)) { // a mod loader's model, drawn by LegacyItemModel
            m.addProperty("type", LegacyItemModel.TYPE.toString());
            m.addProperty("look", model);
            return m;
        }
        if (isBuiltin(model)) { // drawn by the mod's own item or tile entity renderer
            m.addProperty("type", BUILTIN_TYPE);
            m.addProperty("display", model);
            return m;
        }
        m.addProperty("type", "minecraft:model");
        m.addProperty("model", model);
        { // each tint index asks the item's 1.12.2 colour handler, if its mod registers one (LegacyScreen.LegacyItemTint; handlers come after these files are written)
            JsonArray tints = new JsonArray();
            for (int i = 0; i < 4; i++) {
                JsonObject t = new JsonObject();
                t.addProperty("type", "legacybridge:legacy");
                t.addProperty("index", i);
                tints.add(t);
            }
            m.add("tints", tints);
        }
        return m;
    }

    private static JsonObject blockstate(List<LegacyContent.Variant> variants, String fallback, int maxMeta) {
        Map<Integer, String> byMeta = new HashMap<>();
        for (LegacyContent.Variant v : variants) if (v.model() != null) byMeta.put(v.meta(), v.model());
        JsonObject vs = new JsonObject();
        for (int meta = 0; meta <= maxMeta; meta++) {
            JsonObject m = new JsonObject();
            m.addProperty("model", byMeta.getOrDefault(meta, byMeta.getOrDefault(0, fallback)));
            vs.add("meta=" + meta, m);
        }
        JsonObject root = new JsonObject();
        root.add("variants", vs);
        return root;
    }

    /**
     * The mod's own Forge-format blockstate ("forge_marker": 1, variants keyed by property then value, e.g. IC2
     * rubber wood's state=wet_north -> rubber_wood_wet turned 0 degrees) applied per metadata: each metadata's
     * legacy state picks its model and rotation. So resin spots, facing and the like show as in 1.12.2.
     */
    private static void forgeStates(LegacyBridgeBlock lb, String ns, String path, JsonObject variants) {
        if (lb instanceof LegacyBridgeEntityBlock && !metaIsState(lb)) return; // a machine's metadata is its item variant (IC2), not a legacy state
        // the mod's own state mapper, else 1.12.2's default (registry name, every property): state -> blockstate file and variant (D20)
        var mapper = legacybridge.v1122.net.minecraftforge.client.model.ModelLoader.legacyBridgeStateMappers()
                .getOrDefault(lb.legacy(), new legacybridge.v1122.net.minecraft.client.renderer.block.statemap.DefaultStateMapper());
        java.util.Map<?, ?> locations;
        try { locations = mapper.func_178130_a(lb.legacy()); } catch (RuntimeException e) { LegacyBridgeMod.LOG.debug("state mapper of {}:{} failed", ns, path, e); return; }
        int applied = 0;
        for (int meta = 0; meta <= Math.min(lb.maxMeta(), 15); meta++) {
            try {
                if (!(locations.get(lb.legacy().func_176203_a(meta)) instanceof legacybridge.v1122.net.minecraft.client.renderer.block.model.ModelResourceLocation mrl)) continue;
                String text = LegacyContent.jarText("assets/" + mrl.func_110624_b() + "/blockstates/" + mrl.func_110623_a() + ".json");
                JsonObject variant = text == null ? null : LegacyModelFixes.variantEntry(text, mrl.func_177518_c());
                if (variant == null) continue;
                String model = variant.get("model").getAsString();
                if (!LegacyModelFixes.modelExists(model)) continue; // a model it doesn't ship: the item-variant model stays
                variant.remove("submodels"); // drawn by looks (LegacyLooks); a blockstate variant has one model
                variants.add("meta=" + meta, variant);
                applied++;
            } catch (RuntimeException ignored) { } // not every metadata is a state
        }
        if (applied > 0) LegacyBridgeMod.LOG.debug("{}:{}: {} states from the mod's blockstate", ns, path, applied);
    }

    /** Every metadata round-trips through the legacy block's state (BuildCraft's quarry: the facing), so it is a state, not an item variant. */
    static boolean metaIsState(LegacyBridgeBlock lb) {
        try {
            boolean all = true;
            for (int meta = 0; meta <= Math.min(lb.maxMeta(), 15) && all; meta++) all = lb.legacy().func_176201_c(lb.legacy().func_176203_a(meta)) == meta;
            if (!all && statesRoundTrip(lb.legacy())) { // a torch's facing: metadata 0 and 6+ name no state, the rest do
                LegacyBridgeMod.LOG.info("legacy block {}: its metadata is its state (every state round-trips through it)", lb.legacy().getRegistryName());
                return true;
            }
            return all;
        } catch (RuntimeException e) { return false; }
    }

    /** A torch: more than one state, each comes back from its own metadata, though not every metadata names a state (BlockTorch: 1-5). */
    static boolean statesRoundTrip(legacybridge.v1122.net.minecraft.block.Block block) {
        // shortcut: only torches (the one shape found so far); widening it to every block turned ~70 machine blocks' item variants into states and broke the arcane workbench window
        if (!(block instanceof legacybridge.v1122.net.minecraft.block.BlockTorch)) return false;
        var states = block.func_176194_O().func_177619_a();
        if (states.size() < 2) return false;
        for (Object o : states) {
            var st = (legacybridge.v1122.net.minecraft.block.state.IBlockState) o;
            if (!st.equals(block.func_176203_a(block.func_176201_c(st)))) return false;
        }
        return true;
    }

    /** The ic2:te variant cables show as: IC2 gives them no item id, and 95 is free (ids 0-94, 100+ are machines). See NeoForgeWorldAccess.ic2Variant. */
    static final int IC2_CABLE = 95;

    /**
     * A 6x6x6 cube in the block's middle. shortcut: no arms towards connected neighbours and one texture for
     * every cable kind; add connection state (or a block entity model) when cables should look joined up.
     */
    private static JsonObject cableNode(String texture) {
        JsonObject root = new JsonObject(), tex = new JsonObject(), el = new JsonObject(), faces = new JsonObject();
        tex.addProperty("particle", texture);
        tex.addProperty("c", texture);
        root.add("textures", tex);
        JsonArray from = new JsonArray(), to = new JsonArray();
        for (int i = 0; i < 3; i++) { from.add(5); to.add(11); }
        el.add("from", from);
        el.add("to", to);
        for (String f : new String[]{"north", "south", "east", "west", "up", "down"}) {
            JsonObject face = new JsonObject();
            face.addProperty("texture", "#c");
            JsonArray uv = new JsonArray();
            uv.add(5); uv.add(5); uv.add(11); uv.add(11);
            face.add("uv", uv);
            faces.add(f, face);
        }
        el.add("faces", faces);
        JsonArray els = new JsonArray();
        els.add(el);
        root.add("elements", els);
        return root;
    }

    /**
     * The same per-variant models as a multipart blockstate (the block also has join flags), plus, for the cable
     * variant, an arm towards each joined side.
     */
    private static JsonObject cableMultipart(Path dir, JsonObject variantsBlockstate) throws IOException {
        JsonArray parts = new JsonArray();
        for (var e : variantsBlockstate.getAsJsonObject("variants").entrySet()) {
            String meta = e.getKey().substring("meta=".length());
            JsonObject when = new JsonObject();
            when.addProperty("meta", meta);
            JsonObject part = new JsonObject();
            part.add("when", when);
            part.add("apply", e.getValue());
            parts.add(part);
        }
        String tex = "ic2:blocks/wiring/cable/copper_cable_0";
        int[][] arms = { // from, to for north, south, west, east, down, up
                {5, 5, 0, 11, 11, 5}, {5, 5, 11, 11, 11, 16}, {0, 5, 5, 5, 11, 11}, {11, 5, 5, 16, 11, 11}, {5, 0, 5, 11, 5, 11}, {5, 11, 5, 11, 16, 11}};
        String[] sides = {"north", "south", "west", "east", "down", "up"};
        for (int i = 0; i < 6; i++) {
            write(dir.resolve("assets/ic2/models/block/legacybridge/cable_" + sides[i] + ".json"), box(tex, arms[i]));
            JsonObject when = new JsonObject(), model = new JsonObject(), part = new JsonObject();
            when.addProperty("meta", Integer.toString(IC2_CABLE));
            when.addProperty(sides[i], "true");
            model.addProperty("model", "ic2:block/legacybridge/cable_" + sides[i]);
            part.add("when", when);
            part.add("apply", model);
            parts.add(part);
        }
        JsonObject root = new JsonObject();
        root.add("multipart", parts);
        return root;
    }

    private static JsonObject box(String texture, int[] b) {
        JsonObject root = new JsonObject(), tex = new JsonObject(), el = new JsonObject(), faces = new JsonObject();
        tex.addProperty("particle", texture);
        tex.addProperty("c", texture);
        root.add("textures", tex);
        JsonArray from = new JsonArray(), to = new JsonArray();
        for (int i = 0; i < 3; i++) { from.add(b[i]); to.add(b[i + 3]); }
        el.add("from", from);
        el.add("to", to);
        for (String f : new String[]{"north", "south", "east", "west", "up", "down"}) {
            JsonObject face = new JsonObject();
            face.addProperty("texture", "#c");
            faces.add(f, face);
        }
        el.add("faces", faces);
        JsonArray els = new JsonArray();
        els.add(el);
        root.add("elements", els);
        return root;
    }

    private static boolean modelRegistryPosted;

    /**
     * After each resource load the legacy reload listeners ran again, and Tinkers' CustomTextureCreator cleared the per-material sprites it
     * made at the first stitch (1.12.2 loaded the models and stitched after its listeners). Redo that part (the pixels are in the atlas already).
     */
    static void restitch() {
        if (!modelRegistryPosted) return;
        try {
            var map = legacybridge.v1122.net.minecraft.client.Minecraft.func_71410_x().func_147117_R();
            var old = map.legacyBridgeTakeSprites(); // an empty map as at a 1.12.2 stitch: BuildCraft's FluidRenderer threw "Failed to set the frozen variant" when its sprites were still there
            loadMeshModels();
            legacybridge.v1122.net.minecraftforge.common.ForgeHooks.legacyBridgePost(new legacybridge.v1122.net.minecraftforge.client.event.TextureStitchEvent.Pre(map));
            map.legacyBridgeRestoreSprites(old);
        } catch (RuntimeException e) {
            LegacyBridgeMod.LOG.error("legacy texture restitch failed", e);
        }
    }

    /**
     * 1.12.2 loaded every registered item model before the stitch, so a mod's own loader could register the textures it generates
     * (Tinkers' ".tmat"/".tcon" loaders make one sprite per material and part, in loadModel): load those the mesh definitions name.
     * shortcut: only the model a mesh definition gives for a default stack (Tinkers' name one model per item).
     */
    private static void loadMeshModels() {
        for (var e : legacybridge.v1122.net.minecraftforge.client.model.ModelLoader.legacyBridgeMeshes().entrySet()) {
            try {
                var mrl = e.getValue().func_178113_a(new legacybridge.v1122.net.minecraft.item.ItemStack(e.getKey(), 1, 0));
                if (mrl == null) continue;
                var custom = new legacybridge.v1122.net.minecraft.util.ResourceLocation(mrl.func_110624_b(), "models/item/" + mrl.func_110623_a());
                var loader = legacybridge.v1122.net.minecraftforge.client.model.ModelLoaderRegistry.legacyBridgeLoaderFor(custom);
                if (loader != null) loader.loadModel(custom);
            } catch (Exception | LinkageError ex) {
                LegacyBridgeMod.LOG.warn("legacy model of {} not loaded before the stitch: {}", e.getKey().getRegistryName(), ex.toString());
            }
        }
    }

    /** 1.12.2 Forge's ModelRegistryEvent and TextureStitchEvent, once: the mods register their models and sprites (D20). shortcut: not again on a resource reload. */
    private static synchronized void postModelRegistry() {
        if (modelRegistryPosted) return;
        modelRegistryPosted = true;
        try {
            var atlas = legacybridge.v1122.net.minecraft.client.Minecraft.func_71410_x().func_147117_R();
            legacybridge.v1122.net.minecraftforge.common.ForgeHooks.legacyBridgePost(new legacybridge.v1122.net.minecraftforge.client.event.ModelRegistryEvent());
            loadMeshModels();
            legacybridge.v1122.net.minecraftforge.common.ForgeHooks.legacyBridgePost(new legacybridge.v1122.net.minecraftforge.client.event.TextureStitchEvent.Pre(atlas)); // mods register their sprites by name
            customSprites(atlas);
            legacybridge.v1122.net.minecraftforge.common.ForgeHooks.legacyBridgePost(new legacybridge.v1122.net.minecraftforge.client.event.TextureStitchEvent.Post(atlas));
        } catch (RuntimeException e) {
            LegacyBridgeMod.LOG.error("legacy ModelRegistryEvent failed", e);
        }
        bake();
        LegacyBridgeMod.LOG.info("legacy model registrations: {} items by metadata, {} mesh definitions, {} state mappers; {} sprites registered, {} made by their mod's code; {} baked models",
                legacybridge.v1122.net.minecraftforge.client.model.ModelLoader.legacyBridgeItemModels().size(),
                legacybridge.v1122.net.minecraftforge.client.model.ModelLoader.legacyBridgeMeshes().size(),
                legacybridge.v1122.net.minecraftforge.client.model.ModelLoader.legacyBridgeStateMappers().size(),
                legacybridge.v1122.net.minecraft.client.Minecraft.func_71410_x().func_147117_R().legacyBridgeSpriteCount(), SPRITES.size(), legacybridge.v1122.net.minecraft.client.renderer.block.model.ModelManager.LEGACY_BRIDGE.legacyBridgeBaked().size());
    }

    /**
     * Forge's ModelBakeEvent: mods that make their models in code (IC2 Classic) put them in the registry, and name them for
     * their blocks and items with state mappers and mesh definitions; LegacyLooks draws them as a mod loader's models.
     * Posted before the assets are written (they name the models) and again on every resource reload, before the reload
     * listeners, as 1.12.2 did: the mods' listeners fill the fresh models (IC2 Classic's quads would pile up otherwise).
     */
    static synchronized void bake() {
        var registry = new legacybridge.v1122.net.minecraft.util.registry.RegistrySimple<Object, Object>();
        try {
            legacybridge.v1122.net.minecraftforge.common.ForgeHooks.legacyBridgePost(new legacybridge.v1122.net.minecraftforge.client.event.ModelBakeEvent(registry));
        } catch (RuntimeException | LinkageError e) {
            LegacyBridgeMod.LOG.error("legacy ModelBakeEvent failed", e);
        }
        for (Object k : registry.func_148742_b()) legacybridge.v1122.net.minecraft.client.renderer.block.model.ModelManager.LEGACY_BRIDGE.legacyBridgeBaked().put(k.toString(), (legacybridge.v1122.net.minecraft.client.renderer.block.model.IBakedModel) registry.func_82594_a(k));
    }

    /** A resource reload: the models again (once the first registrations ran). */
    static void rebake() { if (modelRegistryPosted) bake(); }

    /** Pixels of the sprites a mod's own loader makes (Forge's TextureAtlasSprite.load; IC2 Classic cuts its sprite sheets), as png files by sprite name. */
    private static final Map<String, byte[]> SPRITES = new java.util.LinkedHashMap<>();
    /** Sprites mods registered by name whose files sit outside blocks/ and items/: added to the block atlas one by one. */
    private static final Set<String> OTHER_FOLDER_SPRITES = new java.util.TreeSet<>();
    /** Where those pngs go: the block atlas reads this folder with no prefix, so a sprite keeps its 1.12.2 name ("ic2:replacements/b0/b0x0y0"). */
    static final String SPRITE_FOLDER = "legacybridge/sprites";

    private static void customSprites(legacybridge.v1122.net.minecraft.client.renderer.texture.TextureMap atlas) {
        var manager = legacybridge.v1122.net.minecraft.client.Minecraft.func_71410_x().func_110442_L();
        java.util.function.Function<Object, Object> getter = rl -> atlas.func_110572_b(rl.toString());
        int failed = 0;
        for (var sprite : atlas.legacyBridgeSprites()) {
            String name = sprite.func_94215_i();
            if (name == null || name.indexOf(':') < 0) continue;
            var location = new legacybridge.v1122.net.minecraft.util.ResourceLocation(name.substring(0, name.indexOf(':')), "textures/" + name.substring(name.indexOf(':') + 1) + ".png");
            try {
                if (!sprite.hasCustomLoader(manager, location)) { addPlainFile(name); continue; }
                // a loader that only reads that same png into another sprite (BuildCraft's swappable lasers and pipes: the pixels never sit in this one): the file joins the atlas by its folder
                if (!sprite.load(manager, location, getter) && sprite.field_110976_a.isEmpty() && addPlainFile(name)) continue;
                if (sprite.field_110976_a.isEmpty()) continue;
                int[] pixels = ((int[][]) sprite.field_110976_a.get(0))[0];
                int w = sprite.field_130223_c, h = sprite.field_130224_d;
                if (w <= 0 || h <= 0 || pixels == null || pixels.length < w * h) continue;
                var image = new java.awt.image.BufferedImage(w, h, java.awt.image.BufferedImage.TYPE_INT_ARGB);
                image.setRGB(0, 0, w, h, pixels, 0, w);
                var out = new java.io.ByteArrayOutputStream();
                javax.imageio.ImageIO.write(image, "png", out);
                SPRITES.put(name.toLowerCase(java.util.Locale.ROOT), out.toByteArray());
            } catch (Exception | LinkageError e) {
                if (failed++ < 5) LegacyBridgeMod.LOG.warn("legacy sprite {} from its mod's loader failed", name, e);
            }
        }
    }

    /** A sprite named "ns:path" whose png sits in a mod jar outside blocks/ and items/ (the atlas reads those two folders whole): queued as a single-file atlas source. True if the file exists. */
    static boolean addPlainFile(String name) {
        String n = name.toLowerCase(java.util.Locale.ROOT);
        if (n.indexOf(':') < 0 || !LegacyContent.hasEntry(LegacyModelFixes.spriteFile(n))) return false;
        if (LegacyModelFixes.outsideAtlasFolders(n)) OTHER_FOLDER_SPRITES.add(n);
        return true;
    }

    private static void writeSprites(Path dir) throws IOException {
        for (var e : SPRITES.entrySet()) {
            String ns = e.getKey().substring(0, e.getKey().indexOf(':')), path = e.getKey().substring(e.getKey().indexOf(':') + 1);
            Path f = dir.resolve("assets/" + ns + "/textures/" + SPRITE_FOLDER + "/" + path + ".png");
            Files.createDirectories(f.getParent());
            Files.write(f, e.getValue());
        }
    }

    private static final Set<String> UNRESOLVED = new HashSet<>();
    static int registeredUsed; // variants whose model came from the mod's own registration (report)

    /** The variant with the model its mod registered for it (ModelLoader location or mesh definition), if that names a model we have. */
    static LegacyContent.Variant registered(legacybridge.v1122.net.minecraft.item.Item item, LegacyContent.Variant v) {
        var byMeta = legacybridge.v1122.net.minecraftforge.client.model.ModelLoader.legacyBridgeItemModels().get(item);
        legacybridge.v1122.net.minecraft.client.renderer.block.model.ModelResourceLocation mrl = byMeta == null ? null : byMeta.get(v.meta());
        var mesh = legacybridge.v1122.net.minecraftforge.client.model.ModelLoader.legacyBridgeMeshes().get(item);
        if (mrl == null && mesh != null) {
            try { mrl = mesh.func_178113_a(new legacybridge.v1122.net.minecraft.item.ItemStack(item, 1, v.meta())); } catch (RuntimeException e) { LegacyBridgeMod.LOG.warn("mesh definition of {}@{} failed: {}", item.getRegistryName(), v.meta(), e.toString()); }
        }
        String model = mrl == null ? null : modelOf(mrl);
        if (model == null && mrl != null && UNRESOLVED.add(mrl.toString()) && UNRESOLVED.size() <= 60) LegacyBridgeMod.LOG.info("registered model {} for {}@{} not found", mrl, item.getRegistryName(), v.meta());
        if (model == null) return v;
        registeredUsed++;
        return new LegacyContent.Variant(v.meta(), v.key(), v.name(), model);
    }

    /** 1.12.2's lookup: "#inventory" is the item model; any other variant comes from the blockstate file. Null unless the model file exists. */
    static String modelOf(legacybridge.v1122.net.minecraft.client.renderer.block.model.ModelResourceLocation mrl) {
        String ns = mrl.func_110624_b(), path = mrl.func_110623_a(), variant = mrl.func_177518_c();
        String model = null;
        // 1.12.2 asked the mods' model loaders first (IC2's fluid cell and obscurator): drawn by LegacyItemModel
        if (legacybridge.v1122.net.minecraft.client.renderer.block.model.ModelManager.LEGACY_BRIDGE.legacyBridgeBaked().containsKey(mrl.toString())) return LegacyLooks.CUSTOM + mrl; // a model its mod baked in code (ModelBakeEvent)
        var custom = new legacybridge.v1122.net.minecraft.util.ResourceLocation(ns, "models/item/" + path);
        if (legacybridge.v1122.net.minecraftforge.client.model.ModelLoaderRegistry.legacyBridgeLoaderFor(custom) != null) return LegacyLooks.CUSTOM + custom;
        if (variant.equals("inventory") && LegacyContent.hasEntry("assets/" + ns + "/models/item/" + path + ".json")) model = ns + ":item/" + path;
        // a vanilla item model a mod (or Forge) named for its item: the game's own (Forge's universal bucket draws as the bucket).
        // shortcut: 1.12.2 names the flattening renamed (e.g. "fish") aren't mapped; map them through LegacyFlattening when a mod names one
        if (model == null && variant.equals("inventory") && ns.equals("minecraft")) model = "minecraft:item/" + path;
        if (model == null) {
            String bs = LegacyContent.jarText("assets/" + ns + "/blockstates/" + path + ".json");
            if (bs != null) model = LegacyModelFixes.variantModel(bs, variant);
        }
        // Forge 1.12.2: an item variant with no blockstate file falls back to the item model of that path (IC2's fuel rods, "#normal")
        if (model == null && LegacyContent.hasEntry("assets/" + ns + "/models/item/" + path + ".json")) model = ns + ":item/" + path;
        if (model == null) return null;
        return LegacyModelFixes.modelExists(model) ? model : null; // includes models made from a Forge blockstate's textures (Thaumcraft ores, ProjectE relays)
    }

    /** 1.12.2's pig saddle texture (64x32), which mods' saddled mobs draw: the top half of today's. */
    private static void pigSaddle(Path dir) throws IOException {
        try (var in = net.minecraft.world.level.Level.class.getResourceAsStream("/assets/minecraft/textures/entity/equipment/pig_saddle/saddle.png")) {
            if (in == null) return;
            var today = javax.imageio.ImageIO.read(in);
            Path out = dir.resolve("assets/minecraft/textures/entity/pig/pig_saddle.png");
            java.nio.file.Files.createDirectories(out.getParent());
            javax.imageio.ImageIO.write(today.getSubimage(0, 0, today.getWidth(), today.getWidth() / 2), "png", out.toFile());
        }
    }

    static void write(Path file, JsonObject json) throws IOException {
        Files.createDirectories(file.getParent());
        String text = json.toString();
        // a blockstate can't name a mod's code-made model (LookModel draws it over the block's model): a stand-in model name keeps the state's entry
        if (file.toString().contains("/blockstates/")) text = text.replaceAll("\"model\":\"" + java.util.regex.Pattern.quote(LegacyLooks.CUSTOM) + "[^\"]*\"", "\"model\":\"legacybridge:block/code_model\"");
        Files.writeString(file, text, StandardCharsets.UTF_8);
    }
}
