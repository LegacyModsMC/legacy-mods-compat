package legacybridge.backend;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.RecipeType;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Smoke test of legacy recipes (D19), through the modern recipe manager as a crafting table would use it:
 * IC2's generator recipe (grid rebuilt from IC2's own recipe data), a shapeless recipe with a tool
 * (what stays in the grid), and IC2 copper ore smelting.
 */
final class LegacySmokeRecipes {
    private LegacySmokeRecipes() {}

    static final Map<String, String> RESULT = new LinkedHashMap<>();

    static void run(MinecraftServer server) {
        try {
            var level = server.overworld();
            long ours = server.getRecipeManager().getRecipes().stream().filter(h -> h.value() instanceof LegacyCraftingRecipe).count();
            RESULT.put("legacyCraftingRecipes", String.valueOf(ours));
            boolean generator = false, tool = false, jei = false, treetap = false;
            for (Object r : legacybridge.v1122.net.minecraftforge.fml.common.registry.ForgeRegistries.RECIPES.getValues()) {
                String cls = r.getClass().getName();
                var out = (legacybridge.v1122.net.minecraft.item.ItemStack) field(r, "output");
                if (out == null || out.func_190926_b()) continue;
                Object[] inputs = (Object[]) field(r, "input");
                if (!generator && cls.endsWith("AdvRecipe") && name(out).startsWith("ic2:te@3x")) {
                    for (boolean reversed : new boolean[]{false, true}) {
                        String got = craft(level, shaped(inputs, ((int[]) field(r, "masks"))[0], reversed), null);
                        if (got.startsWith("ic2:te@3x")) {
                            RESULT.put("generator", got);
                            // place the crafted generator as a player would: it must be a generator in the world
                            var gridIn = shaped(inputs, ((int[]) field(r, "masks"))[0], reversed);
                            var crafted = level.getServer().getRecipeManager().getRecipeFor(RecipeType.CRAFTING, gridIn, level).get().value().assemble(gridIn);
                            var fake = net.neoforged.neoforge.common.util.FakePlayerFactory.getMinecraft(level);
                            var at = new net.minecraft.core.BlockPos(40, level.getMaxY() - 30, 40);
                            level.setBlock(at.below(), net.minecraft.world.level.block.Blocks.STONE.defaultBlockState(), 3);
                            level.setBlock(at, net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(), 3);
                            fake.snapTo(at.getX() + 0.5, at.getY() + 1, at.getZ() + 3.5, 180F, 30F);
                            fake.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, crafted.copy());
                            var res = crafted.copy().useOn(new net.minecraft.world.item.context.UseOnContext(fake, net.minecraft.world.InteractionHand.MAIN_HAND,
                                    new net.minecraft.world.phys.BlockHitResult(net.minecraft.world.phys.Vec3.atCenterOf(at.below()).add(0, 0.5, 0), net.minecraft.core.Direction.UP, at.below(), false)));
                            var te = level.getBlockEntity(at) instanceof LegacyBridgeBlockEntity be ? be.legacy() : null;
                            RESULT.put("placedGenerator", "item " + crafted.get(net.minecraft.core.component.DataComponents.CUSTOM_MODEL_DATA) + " " + crafted.getHoverName().getString()
                                    + " -> " + res + " " + level.getBlockState(at) + " te " + te);
                            // a wrenched-up BatBox keeps its energy in the item's NBT; placing it must restore it
                            var teItem = (LegacyBridgeBlockItem) crafted.getItem();
                            var batbox = LegacyContent.variants(teItem.legacy(), "ic2", "te").stream().filter(v -> "ic2.te.batbox".equals(v.key())).findFirst().orElseThrow();
                            var box = LegacyContent.stack(teItem, batbox.meta());
                            var tag = new net.minecraft.nbt.CompoundTag();
                            tag.putDouble("energy", 1234);
                            box.set(net.minecraft.core.component.DataComponents.CUSTOM_DATA, net.minecraft.world.item.component.CustomData.of(tag));
                            var boxAt = at.east(2);
                            level.setBlock(boxAt.below(), net.minecraft.world.level.block.Blocks.STONE.defaultBlockState(), 3);
                            level.setBlock(boxAt, net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(), 3);
                            fake.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, box.copy());
                            box.copy().useOn(new net.minecraft.world.item.context.UseOnContext(fake, net.minecraft.world.InteractionHand.MAIN_HAND,
                                    new net.minecraft.world.phys.BlockHitResult(net.minecraft.world.phys.Vec3.atCenterOf(boxAt.below()).add(0, 0.5, 0), net.minecraft.core.Direction.UP, boxAt.below(), false)));
                            var boxTe = level.getBlockEntity(boxAt) instanceof LegacyBridgeBlockEntity be ? be.legacy() : null;
                            RESULT.put("placedBatBoxEnergy", boxTe == null ? "no tile" : String.valueOf(LegacyMenus.method(boxTe, "getStored").invoke(boxTe)));
                            generator = true;
                            var grid = shaped(inputs, ((int[]) field(r, "masks"))[0], reversed);
                            var displays = LegacyJeiRecipes.crafting();
                            long matching = displays.stream().filter(h -> h.value().matches(grid, level)).count();
                            RESULT.put("jeiDisplays", displays.size() + " display recipes, " + matching + " show the generator grid");
                            jei = matching > 0 && displays.size() > 400;
                            break;
                        }
                        RESULT.put("generator", got);
                    }
                }
                if (!treetap && cls.endsWith("AdvRecipe") && name(out).startsWith("ic2:treetap@")) { // planks: a renamed vanilla item (the flattening)
                    for (boolean reversed : new boolean[]{false, true}) {
                        String got = craft(level, shaped(inputs, ((int[]) field(r, "masks"))[0], reversed), null);
                        RESULT.put("treetap", got);
                        if (got.startsWith("ic2:treetap@")) { treetap = true; break; }
                    }
                }
                if (!tool && cls.endsWith("AdvShapelessRecipe")) {
                    List<ItemStack> items = new ArrayList<>();
                    boolean hasTool = false;
                    for (Object in : inputs) {
                        var first = first(in);
                        items.add(first);
                        if (BuiltInRegistries.ITEM.getKey(first.getItem()).getPath().contains("hammer") || BuiltInRegistries.ITEM.getKey(first.getItem()).getPath().contains("cutter")) hasTool = true;
                    }
                    if (!hasTool) continue;
                    while (items.size() < 9) items.add(ItemStack.EMPTY);
                    StringBuilder left = new StringBuilder();
                    String got = craft(level, CraftingInput.of(3, 3, items), left);
                    var inv = LegacyCraftingRecipe.grid(CraftingInput.of(3, 3, items));
                    RESULT.put("toolRecipe", name(out) + " <- " + got + "; left in grid: " + left + "; legacy says " + (inv == null ? "no grid" : ((legacybridge.v1122.net.minecraft.item.crafting.IRecipe) r).func_179532_b(inv)));
                    tool = got.startsWith(name(out));
                }
                if (generator && tool && treetap) break;
            }
            // bars, by the mod's own methods: IC2's manager keeps the charge as damage, so an empty drill shows an empty bar, a half full one half, a full one none (1.12.2); the used cutter its wear
            var drillItem = BuiltInRegistries.ITEM.getValue(net.minecraft.resources.Identifier.fromNamespaceAndPath("ic2", "drill"));
            var drill = new ItemStack(drillItem);
            var ld = LegacyStacks.toLegacy(drill);
            Class<?> ei = Class.forName("ic2.api.item.ElectricItem", true, ((LegacyBridgeItem) drillItem).legacy().getClass().getClassLoader());
            Object manager = ei.getField("manager").get(null);
            var charge = manager.getClass().getMethod("charge", legacybridge.v1122.net.minecraft.item.ItemStack.class, double.class, int.class, boolean.class, boolean.class);
            charge.invoke(manager, ld, 1.0, Integer.MAX_VALUE, true, false);
            drill = LegacyStacks.toModern(ld);
            charge.invoke(manager, ld, 15000.0, Integer.MAX_VALUE, true, false);
            var half = LegacyStacks.toModern(ld);
            charge.invoke(manager, ld, 1.0E9, Integer.MAX_VALUE, true, false);
            var charged = LegacyStacks.toModern(ld);
            var cutter = LegacyContent.stack(BuiltInRegistries.ITEM.getValue(net.minecraft.resources.Identifier.fromNamespaceAndPath("ic2", "cutter")), 1);
            RESULT.put("bars", "empty drill " + bar(drill) + ", half " + bar(half) + ", charged drill " + bar(charged) + ", used cutter " + bar(cutter));
            boolean bars = drill.isBarVisible() && drill.getBarWidth() == 0 && half.getBarWidth() > 4 && half.getBarWidth() < 9 && !charged.isBarVisible() && cutter.isBarVisible();
            // NBT variants: cable kinds are told apart (names), tin plate + cutter -> tin cable, cable + rubber -> insulated
            var cableItem = BuiltInRegistries.ITEM.getValue(net.minecraft.resources.Identifier.fromNamespaceAndPath("ic2", "cable"));
            var subs = LegacyContent.subItems(((LegacyBridgeItem) cableItem).legacy()).stream().map(LegacyStacks::toModern).toList();
            RESULT.put("cableKinds", subs.stream().map(c -> c.getHoverName().getString()).distinct().toList().toString());
            ItemStack copper0 = subs.stream().filter(c -> "ic2.cable.copper_cable_0".equals(LegacyContent.keyOf(c))).findFirst().orElse(ItemStack.EMPTY);
            ItemStack rubber = LegacyContent.stack(BuiltInRegistries.ITEM.getValue(net.minecraft.resources.Identifier.fromNamespaceAndPath("ic2", "crafting")), 0);
            String insulated = craft(level, CraftingInput.of(2, 1, List.of(copper0, rubber)), null);
            var insulatedStack = server.getRecipeManager().getRecipeFor(RecipeType.CRAFTING, CraftingInput.of(2, 1, List.of(copper0, rubber)), level).map(h -> h.value().assemble(CraftingInput.of(2, 1, List.of(copper0, rubber)))).orElse(ItemStack.EMPTY);
            RESULT.put("insulate", insulated + " = " + insulatedStack.getHoverName().getString());
            ItemStack tinPlate = LegacyContent.stack(BuiltInRegistries.ITEM.getValue(net.minecraft.resources.Identifier.fromNamespaceAndPath("ic2", "plate")), 8);
            ItemStack newCutter = LegacyContent.stack(BuiltInRegistries.ITEM.getValue(net.minecraft.resources.Identifier.fromNamespaceAndPath("ic2", "cutter")), 0);
            var tinIn = CraftingInput.of(2, 1, List.of(tinPlate, newCutter));
            var tinStack = server.getRecipeManager().getRecipeFor(RecipeType.CRAFTING, tinIn, level).map(h -> h.value().assemble(tinIn)).orElse(ItemStack.EMPTY);
            RESULT.put("tinCable", tinStack.getCount() + "x " + tinStack.getHoverName().getString());
            // JEI's rubber slot: only rubber, not any ic2:crafting
            var circuit = LegacyContent.stack(BuiltInRegistries.ITEM.getValue(net.minecraft.resources.Identifier.fromNamespaceAndPath("ic2", "crafting")), 1);
            long rubberSlots = 0, looseSlots = 0;
            for (var h : LegacyJeiRecipes.crafting()) for (var ing : h.value().placementInfo().ingredients()) {
                if (!ing.test(rubber)) continue;
                rubberSlots++;
                if (ing.test(circuit)) looseSlots++;
            }
            RESULT.put("jeiRubberSlots", rubberSlots + " slots take rubber, " + looseSlots + " of them also a circuit");
            // vanilla copper counts as IC2 copper
            var vanillaCopper = LegacyStacks.toLegacy(new ItemStack(net.minecraft.world.item.Items.COPPER_INGOT));
            RESULT.put("vanillaCopper", vanillaCopper == null ? "no legacy form" : String.valueOf(vanillaCopper));
            boolean nbt = insulatedStack.getHoverName().getString().toLowerCase().contains("insulated") && tinStack.getHoverName().getString().toLowerCase().contains("tin")
                    && looseSlots == 0 && rubberSlots > 0 && vanillaCopper != null;
            // smelting IC2 copper ore (ic2:resource variant 1)
            var ore = LegacyContent.stack(BuiltInRegistries.ITEM.getValue(net.minecraft.resources.Identifier.fromNamespaceAndPath("ic2", "resource")), 1);
            var smelt = server.getRecipeManager().getRecipeFor(RecipeType.SMELTING, new net.minecraft.world.item.crafting.SingleRecipeInput(ore), level);
            String ingot = smelt.map(h -> stackName(h.value().assemble(new net.minecraft.world.item.crafting.SingleRecipeInput(ore)))).orElse("none");
            RESULT.put("copperOreSmelts", ingot);
            // the mods' own JEI 4.x plugins (@JEIPlugin), recorded through the facade's JEI bridge: IC2's macerator category lays out a recipe.
            // (Modern JEI shows them only in the client; the showcase with -PshowcaseJei=true opens it.)
            var jeiLegacy = legacybridge.facade.jei.LegacyJei.load();
            var macerator = jeiLegacy.recipes().stream().filter(r -> "macerator".equals(r.category().getUid())).toList();
            String maceratorLayout = macerator.isEmpty() ? "none" : legacybridge.facade.jei.LegacyJei.layout(macerator.get(0)).items.values().stream()
                    .map(sl -> (sl.input ? "in " : "out ") + sl.x + "," + sl.y + " " + sl.all.stream().map(st -> stackName(LegacyStacks.toModern(st))).distinct().limit(2).toList()).toList().toString();
            RESULT.put("jeiLegacyPlugins", jeiLegacy.plugins.size() + " plugins, categories " + jeiLegacy.categories.keySet() + "; " + macerator.size() + " macerator recipes, first: " + maceratorLayout);
            // every plugin's recipes placed where it put them: Tinkers' four categories, and a "+" for the slot-range windows
            var perCategory = new java.util.TreeMap<String, Integer>();
            jeiLegacy.recipes().forEach(r -> perCategory.merge(r.category().getUid(), 1, Integer::sum));
            // every page lays out (JEI drops one that throws). BuildCraft's water and lava have no output fluid: its own category fails on them in 1.12.2 too
            var broken = new java.util.TreeMap<String, String>();
            for (var r : jeiLegacy.recipes()) {
                String uid = r.category().getUid();
                try {
                    var layout = legacybridge.facade.jei.LegacyJei.layout(r);
                    layout.fluids.forEach((i, sl) -> { if (sl.getDisplayedIngredient() != null) sl.tooltip(i, sl.getDisplayedIngredient(), java.util.List.of("name", "mod")); });
                } catch (RuntimeException | LinkageError e) {
                    if (!(e instanceof IndexOutOfBoundsException && uid.matches("buildcraft:category_(cool|heat)able"))) broken.merge(uid, "1x " + e, (o, n) -> (Integer.parseInt(o.substring(0, o.indexOf('x'))) + 1) + o.substring(o.indexOf('x')));
                }
            }
            RESULT.put("jeiPages", perCategory + (broken.isEmpty() ? "" : ", BROKEN " + broken));
            RESULT.put("jeiVariantRules", jeiLegacy.subtypes.size() + " items");
            boolean roostPages = !net.neoforged.fml.ModList.get().isLoaded("roost") || perCategory.keySet().stream().filter(u -> u.startsWith("roost")).count() == 3;
            var emptyTinkers = jeiLegacy.categories.keySet().stream().filter(u -> u.startsWith("tconstruct.") && !perCategory.containsKey(u)).toList();
            var plus = new java.util.TreeMap<String, java.util.List<String>>();
            jeiLegacy.transferHandlers.forEach((uid, hs) -> plus.put(uid, hs.stream().map(h -> String.valueOf(h.getContainerClass() == null ? null : h.getContainerClass().getSimpleName())).toList()));
            RESULT.put("jeiPlusHandlers", plus.toString());
            RESULT.put("jeiTinkers", jeiLegacy.categories.keySet().stream().filter(u -> u.startsWith("tconstruct.")).map(u -> u + "=" + perCategory.get(u)).toList().toString());
            var planks = LegacyDataPack.anyVariant(new legacybridge.v1122.net.minecraft.item.ItemStack(legacybridge.v1122.net.minecraft.init.Blocks.field_150344_f, 1, 32767)).toString();
            RESULT.put("anyPlanksSmeltingIngredient", planks);
            boolean jeiAll = emptyTinkers.isEmpty() && broken.isEmpty() && roostPages && planks.contains("minecraft:spruce_planks") && planks.contains("minecraft:dark_oak_planks")
                    && (!net.neoforged.fml.ModList.get().isLoaded("projecte") || plus.getOrDefault("minecraft.crafting", java.util.List.of()).contains("PhilosStoneContainer"))
                    && (!net.neoforged.fml.ModList.get().isLoaded("tconstruct") || plus.getOrDefault("minecraft.crafting", java.util.List.of()).contains("ContainerCraftingStation"));
            boolean jeiPlugin = jeiAll && macerator.size() > 0 && maceratorLayout.contains("in ") && maceratorLayout.contains("out ") && !maceratorLayout.contains("[]");
            boolean placed = RESULT.getOrDefault("placedGenerator", "").contains("TileEntityGenerator") && "1234".equals(RESULT.get("placedBatBoxEnergy"));
            boolean survival = survivalChain(level);
            RESULT.put("status", !survival ? "the quarry setup can't be crafted: " + RESULT.get("survivalChain") : placed && nbt && treetap && jei && bars && generator && tool && !RESULT.get("toolRecipe").contains("left in grid: ;") && (ingot.startsWith("ic2:ingot") || ingot.startsWith("minecraft:copper_ingot")) && jeiPlugin ? "ok" : "generator " + generator + ", tool recipe " + tool + ", smelting " + ingot + ", legacy JEI plugin " + jeiPlugin);
        } catch (Throwable t) {
            RESULT.put("status", "error: " + t);
            LegacyBridgeMod.LOG.error("SMOKE recipes failed", t);
        }
    }

    /** What a survival player needs for a quarry setup, each crafted from its mod's own recipe at a modern crafting table. Skipped without BuildCraft or Energy Converters. */
    private static final String[] SURVIVAL = {"buildcraftcore:gear_wood", "buildcraftcore:gear_stone", "buildcraftcore:gear_iron", "buildcraftcore:gear_gold", "buildcraftcore:gear_diamond",
            "buildcraftbuilders:quarry", "buildcraftcore:engine@1", "buildcrafttransport:pipe_wood_item", "energyconverters:energy_bridge",
            "energyconverters:energy_producer_eu@0", "energyconverters:energy_consumer_eu@0", "energyconverters:energy_producer_mj",
            "buildcrafttransport:waterproof", "buildcraftfactory:water_gel_spawn"}; // the last two take a universal bucket of oil residue

    private static boolean survivalChain(net.minecraft.server.level.ServerLevel level) {
        if (!BuiltInRegistries.ITEM.containsKey(net.minecraft.resources.Identifier.parse("buildcraftbuilders:quarry"))
                || !BuiltInRegistries.ITEM.containsKey(net.minecraft.resources.Identifier.parse("energyconverters:energy_bridge"))) { RESULT.put("survivalChain", "skipped"); return true; }
        Map<String, String> out = new LinkedHashMap<>();
        boolean all = true;
        for (String want : SURVIVAL) {
            String got = "no recipe";
            for (Object o : legacybridge.v1122.net.minecraftforge.fml.common.registry.ForgeRegistries.RECIPES.getValues()) {
                if (!(o instanceof legacybridge.v1122.net.minecraft.item.crafting.IRecipe r)) continue;
                var res = r.func_77571_b();
                if (res == null || res.func_190926_b() || !(want.contains("@") ? name(res).startsWith(want + "x") : name(res).startsWith(want + "@"))) continue;
                try { got = craft(level, grid(r), null); } catch (RuntimeException | ReflectiveOperationException e) { got = "error " + e; }
                if (got.startsWith(want.contains("@") ? want : want + "@")) break;
            }
            boolean ok = got.startsWith(want.contains("@") ? want : want + "@");
            all &= ok;
            out.put(want, ok ? "ok" : got);
        }
        RESULT.put("survivalChain", out.toString());
        // Forge's universal bucket: an empty bucket filled with oil residue through the bucket's fluid handler (as a BuildCraft tank does)
        String bucket;
        try {
            var residue = legacybridge.v1122.net.minecraftforge.fluids.FluidRegistry.getFluid("oil_residue");
            var empty = legacybridge.v1122.net.minecraftforge.fluids.UniversalBucket.emptyBucketStack();
            var handler = legacybridge.v1122.net.minecraftforge.fluids.FluidUtil.getFluidHandler(empty);
            int filled = residue == null || handler == null ? 0 : handler.fill(new legacybridge.v1122.net.minecraftforge.fluids.FluidStack(residue, 1000), true);
            var got = handler == null ? null : handler.getContainer();
            String shown = got == null ? null : LegacyStacks.toModern(got).getHoverName().getString();
            // crafting with it leaves the empty bucket in the grid (its container item), as 1.12.2
            StringBuilder left = new StringBuilder();
            for (Object o : legacybridge.v1122.net.minecraftforge.fml.common.registry.ForgeRegistries.RECIPES.getValues())
                if (o instanceof legacybridge.v1122.net.minecraft.item.crafting.IRecipe r && name(r.func_77571_b()).startsWith("buildcrafttransport:waterproof@")) { craft(level, grid(r), left); break; }
            bucket = filled == 1000 && got != null && name(got).startsWith("forge:bucketfilled@") && shown != null && shown.endsWith("Bucket") && !shown.startsWith("item.")
                    && left.toString().contains("minecraft:bucket@") ? "ok: " + name(got) + " " + got.func_77978_p() + ", named " + shown + ", leaves " + left.toString().trim()
                    : "fill gave " + filled + " -> " + (got == null ? null : name(got)) + ", named " + shown + ", leaves " + left;
        } catch (RuntimeException | ReflectiveOperationException e) { bucket = "error " + e; }
        RESULT.put("universalBucket", bucket);
        return all && bucket.startsWith("ok");
    }

    /** A 1.12.2 recipe's crafting grid: each ingredient's first matching stack, in its shape (shapeless: in order). */
    static CraftingInput grid(legacybridge.v1122.net.minecraft.item.crafting.IRecipe r) throws ReflectiveOperationException {
        var ingredients = r.func_192400_c();
        int w = r instanceof legacybridge.v1122.net.minecraftforge.common.crafting.IShapedRecipe sr ? sr.getRecipeWidth() : 3;
        if (w <= 0 || ingredients.size() > w * 3) w = 3; // a recipe listing its whole 3x3 grid
        List<ItemStack> items = new ArrayList<>(java.util.Collections.nCopies(9, ItemStack.EMPTY));
        for (int i = 0; i < ingredients.size() && i < 9; i++) {
            var stacks = ((legacybridge.v1122.net.minecraft.item.crafting.Ingredient) ingredients.get(i)).func_193365_a();
            if (stacks.length == 0) continue;
            var l = stacks[0].func_77946_l();
            if (l.func_77952_i() == legacybridge.v1122.net.minecraftforge.oredict.OreDictionary.WILDCARD_VALUE) l.func_77964_b(0);
            // "any damage" that the item doesn't take as damage (IC2's electric items): one as a player has it (its first creative-tab form)
            if (LegacyContent.metaOf(LegacyStacks.toModern(l)) == legacybridge.v1122.net.minecraftforge.oredict.OreDictionary.WILDCARD_VALUE) {
                var subs = LegacyContent.subItems(l.func_77973_b());
                l = subs.isEmpty() ? new legacybridge.v1122.net.minecraft.item.ItemStack(l.func_77973_b()) : subs.get(0).func_77946_l();
            }
            items.set(i / w * 3 + i % w, LegacyStacks.toModern(l));
        }
        return CraftingInput.of(3, 3, items);
    }

    private static String bar(ItemStack s) { return s.isBarVisible() ? s.getBarWidth() + "/13 #" + Integer.toHexString(s.getBarColor()) : "no bar"; }

    static CraftingInput shaped(Object[] inputs, int mask, boolean reversed) throws ReflectiveOperationException {
        return CraftingInput.of(3, 3, shapedItems(inputs, mask, reversed));
    }

    /** The full 3x3 grid (9 stacks, empties included) for a 1.12.2 recipe shape. {@link #shaped} trims it to the bounding box; keep the full grid when a stack must be edited in place and re-matched. */
    static List<ItemStack> shapedItems(Object[] inputs, int mask, boolean reversed) throws ReflectiveOperationException {
        List<ItemStack> items = new ArrayList<>();
        int k = 0;
        for (int pos = 0; pos < 9; pos++) {
            int bit = reversed ? 8 - pos : pos;
            items.add((mask >>> bit & 1) != 0 && k < inputs.length ? first(inputs[k++]) : ItemStack.EMPTY);
        }
        return items;
    }

    static String craft(net.minecraft.server.level.ServerLevel level, CraftingInput input, StringBuilder left) {
        var holder = level.getServer().getRecipeManager().getRecipeFor(RecipeType.CRAFTING, input, level);
        if (holder.isEmpty()) return "no recipe matched " + input.items().stream().map(LegacySmokeRecipes::stackName).toList();
        if (left != null) for (var s : holder.get().value().getRemainingItems(input)) if (!s.isEmpty()) left.append(stackName(s)).append(" damage ").append(LegacyContent.metaOf(s)).append(' ');
        return stackName(holder.get().value().assemble(input)) + " (" + holder.get().id().identifier() + ")";
    }

    private static ItemStack first(Object recipeInput) throws ReflectiveOperationException {
        var list = (List<?>) recipeInput.getClass().getMethod("getInputs").invoke(recipeInput);
        if (list.isEmpty()) return ItemStack.EMPTY;
        var l = ((legacybridge.v1122.net.minecraft.item.ItemStack) list.get(0)).func_77946_l();
        if (l.func_77952_i() == legacybridge.v1122.net.minecraftforge.oredict.OreDictionary.WILDCARD_VALUE) l.func_77964_b(0); // "any damage" in recipe data: a fresh one
        return LegacyStacks.toModern(l);
    }

    private static String name(legacybridge.v1122.net.minecraft.item.ItemStack s) { return stackName(LegacyStacks.toModern(s)); }

    static String stackName(ItemStack s) { return s.isEmpty() ? "empty" : BuiltInRegistries.ITEM.getKey(s.getItem()) + "@" + LegacyContent.metaOf(s) + "x" + s.getCount(); }

    static Object field(Object o, String name) throws ReflectiveOperationException {
        try { var f = o.getClass().getField(name); return f.get(o); } catch (NoSuchFieldException e) { return null; }
    }
}
