package legacybridge.backend;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;

import java.util.LinkedHashMap;
import java.util.Map;

import static legacybridge.backend.LegacySmokeTools.call;
import static legacybridge.backend.LegacySmokeTools.field;

/**
 * ProjectE 1.4.1 and ProjectEX 1.2.0.40 through their own code (docs/PROJECTE-COMPLETION.md): EMC values from the recipe graph
 * (cobblestone 1, iron ingot 256), a player's knowledge as a capability that is saved, the transmutation table's own window
 * burning an item into EMC and giving it back for EMC, an energy collector making EMC over ticks, a condenser making a
 * diamond from gold, the philosopher's stone turning cobblestone into stone, and ProjectEX's EMC link and collector.
 * Skipped (ok) without ProjectE. The checks that need ticks are read in finish().
 */
final class LegacySmokeProjectE {
    private LegacySmokeProjectE() {}

    static final Map<String, String> RESULT = new LinkedHashMap<>();
    private static final BlockPos BASE = new BlockPos(768, 0, 768); // y from the world's top: open sky
    private static final int FROM = 40, TO = 340;

    private static ServerLevel level;
    private static ClassLoader cl;
    private static String failed;
    private static int ticks;
    private static Object collector, condenser, exCollector, link;
    private static net.minecraft.server.level.ServerPlayer owner;
    private static long collectorFrom;
    private static BlockPos condenserPos, linkPos;

    private static BlockPos at(int dx, int dz) { return BASE.offset(dx, level.getMaxY() - 6, dz); }
    private static Identifier id(String ns, String path) { return Identifier.fromNamespaceAndPath(ns, path); }

    private static Class<?> cls(String name) throws ClassNotFoundException { return Class.forName(name, true, cl); }

    private static legacybridge.v1122.net.minecraft.item.ItemStack legacy(ItemStack modern) { return LegacyStacks.toLegacy(modern); }

    static void run(ServerLevel l) {
        var stone = BuiltInRegistries.ITEM.getOptional(id("projecte", "item.pe_philosophers_stone")).orElse(null);
        if (!(stone instanceof LegacyBridgeItem li)) { RESULT.put("status", "ok"); RESULT.put("note", "skipped: ProjectE not loaded"); return; }
        level = l;
        cl = li.legacy().getClass().getClassLoader();
        try {
            level.setChunkForced(BASE.getX() >> 4, BASE.getZ() >> 4, true);
            LegacySmokeMachines.command(level.getServer(), "time set 6000");
            LegacySmokeMachines.command(level.getServer(), "weather clear 6000");
            for (var p : BlockPos.betweenClosed(at(-1, -1).below(), at(24, 8).above(3))) level.setBlock(p, Blocks.AIR.defaultBlockState(), 3);
            for (var p : BlockPos.betweenClosed(at(-1, -1).below(), at(24, 8).below())) level.setBlock(p, Blocks.STONE.defaultBlockState(), 3);
            step("emc", LegacySmokeProjectE::emc);
            step("emcCoverage", LegacySmokeProjectE::emcCoverage);
            step("transmutation", LegacySmokeProjectE::transmutation);
            step("transmutationClicks", LegacySmokeProjectE::transmutationClicks);
            step("mindStone", LegacySmokeProjectE::mindStone);
            step("alchChest", LegacySmokeProjectE::alchChest);
            step("arcaneTablet", LegacySmokeProjectE::arcaneTablet);
            step("powerFlowerTooltip", LegacySmokeProjectE::powerFlowerTooltip);
            step("placeSound", LegacySmokeProjectE::placeSound);
            step("collector", LegacySmokeProjectE::startCollector);
            step("condenser", LegacySmokeProjectE::startCondenser);
            step("philosophersStone", LegacySmokeProjectE::philosophersStone);
            step("projectex", LegacySmokeProjectE::startProjectEX);
            step("throwable", LegacySmokeProjectE::startThrowable);
        } catch (Throwable t) {
            error("setup", t);
        }
    }

    private interface Check { String run() throws Throwable; }

    /** One check: its note goes into the report, a reason it failed marks the section. */
    private static void step(String name, Check c) {
        try {
            String r = c.run();
            if (r != null) { RESULT.put(name + "Failed", r); if (failed == null) failed = name; }
        } catch (Throwable t) { error(name, t); }
    }

    private static void error(String name, Throwable t) {
        Throwable c = t;
        while (c instanceof ExceptionInInitializerError && c.getCause() != null) c = c.getCause();
        while ((c instanceof java.lang.reflect.InvocationTargetException || c instanceof RuntimeException && c.getCause() != null && c.getClass() == RuntimeException.class) && c.getCause() != null) c = c.getCause();
        RESULT.put(name + "Error", c.toString());
        LegacyBridgeMod.LOG.error("SMOKE projecte: {} failed", name, c);
        if (failed == null) failed = name;
    }

    // ---- 1. EMC values from ProjectE's own recipe-graph mapping
    private static long emcOf(Object proxy, ItemStack modern) throws ReflectiveOperationException { return ((Number) call(proxy, "getValue", legacy(modern))).longValue(); }

    private static String emc() throws Throwable {
        Object proxy = call(cls("moze_intel.projecte.api.ProjectEAPI"), "getEMCProxy");
        long cobble = emcOf(proxy, new ItemStack(Items.COBBLESTONE)), iron = emcOf(proxy, new ItemStack(Items.IRON_INGOT)),
                gold = emcOf(proxy, new ItemStack(Items.GOLD_INGOT)), diamond = emcOf(proxy, new ItemStack(Items.DIAMOND)), dirt = emcOf(proxy, new ItemStack(Items.DIRT));
        RESULT.put("emc", "cobblestone " + cobble + ", iron ingot " + iron + ", gold ingot " + gold + ", diamond " + diamond + ", dirt " + dirt);
        return cobble == 1 && iron == 256 && gold == 2048 && diamond == 8192 && dirt == 1 ? null : "emc values";
    }

    // ---- 2. a player's knowledge (a capability that saves) and the transmutation table's own window
    private static String transmutation() throws Throwable {
        var api = cls("moze_intel.projecte.api.ProjectEAPI");
        var cap = api.getField("KNOWLEDGE_CAPABILITY").get(null);
        var fake = net.neoforged.neoforge.common.util.FakePlayerFactory.get(level, new com.mojang.authlib.GameProfile(java.util.UUID.fromString("1e9ac4b0-0b0a-4b0a-9b0a-0b0a0b0a0d01"), "[LegacyBridgeEMC]"));
        fake.getInventory().clearContent();
        var lp = LegacyMenus.player(fake);
        Object kp = lp.getCapability((legacybridge.v1122.net.minecraftforge.common.capabilities.Capability) cap, null);
        if (kp == null) return "no knowledge capability on the player";
        call(kp, "setEmc", 0L);
        // the table is a block without a tile entity: its window comes from onBlockActivated
        BlockPos pos = at(0, 0);
        var tableItem = (LegacyBridgeBlockItem) BuiltInRegistries.ITEM.getValue(id("projecte", "transmutation_table"));
        LegacySmokeMachines.place(level, pos, tableItem, (legacybridge.v1122.net.minecraft.item.ItemBlock) tableItem.legacy(), 0);
        fake.getInventory().setItem(0, new ItemStack(Items.IRON_INGOT, 4));
        fake.setPos(pos.getX() + 0.5, pos.getY() + 1, pos.getZ() + 0.5);
        boolean opened = LegacyMenus.open(fake, pos, Direction.UP, net.minecraft.world.phys.Vec3.atCenterOf(pos));
        if (!opened || !(lp.field_71070_bA instanceof legacybridge.v1122.net.minecraft.inventory.Container legacy) || legacy == lp.field_71069_bz) return "table window: opened " + opened + ", container " + lp.field_71070_bA;
        var menu = new LegacyMenu(0, fake.getInventory(), legacy, lp.field_71071_by, pos, () -> {});
        // the burn slot (SlotConsume) turns what is put into it into EMC and learns it; the other input slots only learn and charge items
        int burn = -1;
        for (int i = 0; i < menu.machineSlots; i++) if (field(menu.slots.get(i), "legacy").getClass().getSimpleName().equals("SlotConsume")) burn = i;
        if (burn < 0) return "no burn slot in the table window";
        fake.getInventory().setItem(0, ItemStack.EMPTY);
        menu.slots.get(burn).set(new ItemStack(Items.IRON_INGOT, 4));
        long emcAfterBurn = ((Number) call(kp, "getEmc")).longValue();
        boolean learned = (boolean) call(kp, "hasKnowledge", legacy(new ItemStack(Items.IRON_INGOT)));
        int left = menu.slots.get(burn).getItem().getCount();
        // take the learned ingots back out of the table: each costs 256 EMC
        menu.broadcastChanges(); // the menu fills the output slots with what is learned and affordable (ProjectE computes them client-side)
        int out = -1;
        for (int i = 0; i < menu.machineSlots; i++) if (menu.slots.get(i).getItem().is(Items.IRON_INGOT)) { out = i; break; }
        long emcBefore = emcAfterBurn;
        if (out >= 0) menu.quickMoveStack(fake, out);
        long emcAfterTake = ((Number) call(kp, "getEmc")).longValue();
        int gotBack = 0;
        for (int i = 0; i < 36; i++) if (fake.getInventory().getItem(i).is(Items.IRON_INGOT)) gotBack += fake.getInventory().getItem(i).getCount();
        RESULT.put("transmutation", "table window with " + menu.machineSlots + " slots; 4 iron ingots burned: EMC " + emcAfterBurn + ", learned " + learned + ", ingots left " + left
                + "; output slot " + out + " taken: EMC " + emcAfterTake + ", ingots in inventory " + gotBack);
        legacy.func_75134_a(lp);
        lp.field_71070_bA = lp.field_71069_bz;
        // the knowledge is saved with the player
        LegacyPlayerCaps.save(fake);
        boolean saved = LegacyPlayerCaps.SAVED != null && fake.hasData(LegacyPlayerCaps.SAVED) && !fake.getData(LegacyPlayerCaps.SAVED).isEmpty();
        RESULT.put("knowledgeSaved", String.valueOf(saved));
        // and where 1.12.2 mods look for a logged-out player's caps: playerdata/<uuid>.dat, "ForgeCaps" (ProjectEX links of absent owners)
        var side = new java.io.File(legacybridge.v1122.net.minecraftforge.common.DimensionManager.getCurrentSaveRootDirectory(), "playerdata/" + fake.getUUID() + ".dat");
        String offline;
        try (var in = new java.io.FileInputStream(side)) { offline = String.valueOf(legacybridge.v1122.net.minecraft.nbt.CompressedStreamTools.func_74796_a(in).func_74775_l("ForgeCaps").func_150296_c().contains("projecte:knowledge")); }
        catch (java.io.IOException e) { offline = "unreadable " + e; }
        RESULT.put("offlineCaps", "playerdata file has projecte:knowledge: " + offline);
        if (!offline.equals("true")) return "offline caps file: " + offline;
        if (emcAfterBurn != 1024 || !learned || left != 0) return "burning iron ingots into EMC";
        if (out < 0 || gotBack < 1 || emcAfterTake != emcBefore - 256L * gotBack) return "taking a learned item for EMC";
        return saved ? null : "knowledge not saved";
    }

    // ---- the Mind Stone takes the player's experience into itself and gives it back, none lost or made (it writes the player's fields itself)
    private static String mindStone() throws Throwable {
        var item = BuiltInRegistries.ITEM.getOptional(id("projecte", "item.pe_mind_stone")).orElse(null);
        if (item == null) return "no mind stone item";
        var fake = net.neoforged.neoforge.common.util.FakePlayerFactory.get(level, new com.mojang.authlib.GameProfile(java.util.UUID.fromString("1e9ac4b0-0b0a-4b0a-9b0a-0b0a0b0a0d02"), "[LegacyBridgeMind]"));
        fake.getInventory().clearContent();
        fake.setExperienceLevels(10); // 160 points
        fake.setExperiencePoints(0);
        fake.totalExperience = 160;
        var on = legacy(new ItemStack(item));
        var tag = new legacybridge.v1122.net.minecraft.nbt.NBTTagCompound();
        tag.func_74757_a("Active", true);
        on.func_77982_d(tag);
        fake.setItemInHand(InteractionHand.MAIN_HAND, LegacyStacks.toModern(on));
        for (int i = 0; i < 6; i++) fake.getMainHandItem().inventoryTick(level, fake, net.minecraft.world.entity.EquipmentSlot.MAINHAND);
        LegacyMenus.player(fake); // the next player tick: what the mod wrote goes to the real player
        int stored = storedXp(fake.getMainHandItem()), afterStore = fake.totalExperience, levelAfterStore = fake.experienceLevel;
        var off = legacy(fake.getMainHandItem());
        off.func_77978_p().func_74757_a("Active", false);
        fake.setItemInHand(InteractionHand.MAIN_HAND, LegacyStacks.toModern(off));
        for (int i = 0; i < 6; i++) { fake.getMainHandItem().use(level, fake, InteractionHand.MAIN_HAND); LegacyMenus.player(fake); }
        int stillStored = storedXp(fake.getMainHandItem());
        RESULT.put("mindStone", "from 160 points (level 10): storing left the player " + afterStore + " (level " + levelAfterStore + "), stone " + stored
                + "; taken back: player " + fake.totalExperience + " (level " + fake.experienceLevel + " + " + fake.experienceProgress + "), stone " + stillStored);
        fake.getInventory().clearContent();
        return stored == 160 && afterStore == 0 && levelAfterStore == 0 && fake.totalExperience == 160 && fake.experienceLevel == 10 && fake.experienceProgress < 0.001F && stillStored == 0 ? null : "experience not moved exactly: " + RESULT.get("mindStone");
    }

    private static int storedXp(ItemStack stack) {
        var tag = legacy(stack).func_77978_p();
        return tag == null ? 0 : tag.func_74762_e("StoredXP");
    }

    // ---- the real click path (play test): burning, taking and shift-clicking in the table never makes items: value (items * 256 + EMC) only goes down
    /** i109: which items that exist in 1.12.2 (a legacy stand-in) have no EMC. The full list goes to backend/run-smoke/emc-missing.txt. */
    private static String emcCoverage() throws Throwable {
        Object proxy = call(cls("moze_intel.projecte.api.ProjectEAPI"), "getEMCProxy");
        var with = new java.util.TreeMap<String, Integer>(); var without = new java.util.TreeMap<String, Integer>();
        var missing = new java.util.ArrayList<String>(); int noLegacy = 0;
        for (var item : BuiltInRegistries.ITEM) {
            var key = BuiltInRegistries.ITEM.getKey(item);
            var stacks = new java.util.ArrayList<ItemStack>();
            if (item instanceof LegacyBridgeItem bi) for (var l : LegacyContent.subItems(bi.legacy())) { var m = LegacyStacks.toModern(l); if (m != null && !m.isEmpty()) stacks.add(m); }
            else if (item instanceof LegacyBridgeBlockItem bb) for (var l : LegacyContent.subItems(bb.legacy())) { var m = LegacyStacks.toModern(l); if (m != null && !m.isEmpty()) stacks.add(m); }
            if (stacks.isEmpty()) stacks.add(new ItemStack(item));
            for (var st : stacks) {
                var l = legacy(st);
                if (l == null) { noLegacy++; continue; } // newer than 1.12.2: no value, on purpose
                boolean has;
                try { has = ((Number) call(proxy, "getValue", l)).longValue() > 0; } catch (Throwable t) { has = false; }
                (has ? with : without).merge(key.getNamespace(), 1, Integer::sum);
                if (!has) missing.add(key + (stacks.size() > 1 ? " " + st.getComponents().get(net.minecraft.core.component.DataComponents.CUSTOM_MODEL_DATA) : ""));
            }
        }
        java.nio.file.Files.write(java.nio.file.Path.of("emc-missing.txt"), missing);
        var unvalued = new java.util.ArrayList<String>(); // goes to emc-unvalued.txt
        // raw materials: inputs without EMC that nothing we know of makes, and how many recipes each one holds up
        var all = LegacyEmcRecipes.conversions(); var made = new java.util.HashSet<String>(); var raw = new java.util.TreeMap<String, Integer>();
        for (var c : all) made.add(emcKey(c.out()));
        for (Object o : legacybridge.v1122.net.minecraftforge.fml.common.registry.ForgeRegistries.RECIPES.getValuesCollection()) { // the ones ProjectE reads itself
            var l = ((legacybridge.v1122.net.minecraft.item.crafting.IRecipe) o).func_77571_b();
            if (l != null && !l.func_190926_b()) made.add(emcKey(l));
            if (l == null || l.func_190926_b() || ((Number) call(proxy, "getValue", l)).longValue() > 0) continue;
            var r = (legacybridge.v1122.net.minecraft.item.crafting.IRecipe) o; // not valued: the recipe's class and inputs say why
            var in = new StringBuilder();
            for (Object i : r.func_192400_c()) {
                var alts = ((legacybridge.v1122.net.minecraft.item.crafting.Ingredient) i).func_193365_a();
                in.append(alts.length == 0 ? "-" : alts[0] == null ? "null" : emcKey(alts[0]) + (alts.length > 1 ? "+" + (alts.length - 1) : "")).append(' ');
            }
            unvalued.add(emcKey(l) + " <- " + r.getClass().getName() + (r.func_192399_d() ? " dynamic" : "") + " " + r.getRegistryName() + ": " + in);
        }
        for (var c : all) for (var in : c.in()) {
            boolean ok = false;
            for (var alt : in.getKey()) if (made.contains(emcKey(alt)) || ((Number) call(proxy, "getValue", alt)).longValue() > 0) { ok = true; break; }
            if (!ok && !emcKey(in.getKey().get(0)).endsWith("|32767")) raw.merge(emcKey(in.getKey().get(0)), 1, Integer::sum);
        }
        java.nio.file.Files.write(java.nio.file.Path.of("emc-unvalued.txt"), unvalued);
        RESULT.put("emcRaw", all.size() + " recipes handed to ProjectE; raw materials without EMC: " + raw);
        var ih = cls("moze_intel.projecte.utils.ItemHelper");
        RESULT.put("emcCoverageOd", "ProjectE's own ore lookups: plankWood " + ((java.util.List<?>) call(ih, "getODItems", "plankWood")).size() + ", logWood " + ((java.util.List<?>) call(ih, "getODItems", "logWood")).size() + ", woolLime " + ((java.util.List<?>) call(ih, "getODItems", "woolLime")).size() + ", treeSapling " + ((java.util.List<?>) call(ih, "getODItems", "treeSapling")).size());
        int w = with.values().stream().mapToInt(i -> i).sum(), wo = without.values().stream().mapToInt(i -> i).sum();
        RESULT.put("emcCoverage", "1.12 items with EMC " + w + " " + with + ", without " + wo + " " + without + ", newer than 1.12 (skipped) " + noLegacy + "; list in emc-missing.txt");
        // vanilla recipes (CraftingManager.REGISTRY lacked them) and ore dictionary wildcards (CreativeTabs.SEARCH was null) must reach ProjectE
        StringBuilder none = new StringBuilder();
        for (var it : new net.minecraft.world.item.Item[]{Items.TORCH, Items.WOODEN_SWORD, Items.TNT, Items.SPRUCE_PLANKS, Items.SPRUCE_LOG, Items.PAPER,
                BuiltInRegistries.ITEM.getValue(id("minecraft", "black_wool")), BuiltInRegistries.ITEM.getValue(id("minecraft", "lime_dye")), BuiltInRegistries.ITEM.getValue(id("minecraft", "white_concrete")), Items.PUMPKIN_PIE}) // dyes and pumpkins were other items in 1.12.2
            if (emcOf(proxy, new ItemStack(it)) <= 0) none.append(BuiltInRegistries.ITEM.getKey(it)).append(' ');
        // IC2 from resin up to the top armour (its recipes and machines reach ProjectE, raw materials have a starting value)
        var ic2Values = new java.util.TreeMap<String, Long>();
        for (var e : java.util.Map.of("crafting", 1, "re_battery", 0, "misc_resource", 1, "ingot", 5, "quantum_chestplate", 0).entrySet()) {
            var st = new legacybridge.v1122.net.minecraft.item.ItemStack(((LegacyBridgeItem) BuiltInRegistries.ITEM.getValue(id("ic2", e.getKey()))).legacy(), 1, e.getValue());
            long v = ((Number) call(proxy, "getValue", st)).longValue();
            ic2Values.put(e.getKey() + "|" + e.getValue(), v);
            if (v <= 0) none.append("ic2:").append(e.getKey()).append('|').append(e.getValue()).append(' ');
        }
        if (BuiltInRegistries.ITEM.getOptional(id("gravisuite", "gravichestplate")).orElse(null) instanceof LegacyBridgeItem g) { // the end of the longest chain
            long v = ((Number) call(proxy, "getValue", new legacybridge.v1122.net.minecraft.item.ItemStack(g.legacy(), 1, 0))).longValue();
            ic2Values.put("gravichestplate|0", v);
            if (v <= 0) none.append("gravisuite:gravichestplate ");
        }
        RESULT.put("emcIc2", ic2Values.toString());
        return none.length() == 0 ? null : "craftable items without EMC: " + none;
    }

    private static String emcKey(legacybridge.v1122.net.minecraft.item.ItemStack l) { return legacybridge.v1122.net.minecraftforge.fml.common.registry.ForgeRegistries.ITEMS.getKey(l.func_77973_b()) + "|" + (l.func_77973_b().func_77612_l() > 0 ? 0 : l.func_77960_j()); }

    private static String transmutationClicks() throws Throwable {
        var cap = cls("moze_intel.projecte.api.ProjectEAPI").getField("KNOWLEDGE_CAPABILITY").get(null);
        var fake = net.neoforged.neoforge.common.util.FakePlayerFactory.get(level, new com.mojang.authlib.GameProfile(java.util.UUID.fromString("1e9ac4b0-0b0a-4b0a-9b0a-0b0a0b0a0d06"), "[LegacyBridgeTable2]"));
        fake.getInventory().clearContent();
        var lp = LegacyMenus.player(fake);
        Object kp = lp.getCapability((legacybridge.v1122.net.minecraftforge.common.capabilities.Capability) cap, null);
        call(kp, "setEmc", 0L);
        BlockPos pos = at(0, 3);
        var tableItem = (LegacyBridgeBlockItem) BuiltInRegistries.ITEM.getValue(id("projecte", "transmutation_table"));
        LegacySmokeMachines.place(level, pos, tableItem, (legacybridge.v1122.net.minecraft.item.ItemBlock) tableItem.legacy(), 0);
        fake.setPos(pos.getX() + 0.5, pos.getY() + 1, pos.getZ() + 0.5);
        if (!LegacyMenus.open(fake, pos, Direction.UP, net.minecraft.world.phys.Vec3.atCenterOf(pos))
                || !(lp.field_71070_bA instanceof legacybridge.v1122.net.minecraft.inventory.Container legacy) || legacy == lp.field_71069_bz) return "table window did not open";
        var menu = new LegacyMenu(0, fake.getInventory(), legacy, lp.field_71071_by, pos, () -> {});
        int burn = -1, input = -1;
        for (int i = 0; i < menu.machineSlots; i++) {
            String n = field(menu.slots.get(i), "legacy").getClass().getSimpleName();
            if (n.equals("SlotConsume")) burn = i;
            if (n.equals("SlotInput") && input < 0) input = i;
        }
        if (burn < 0 || input < 0) return "no burn/input slot";
        // 4 ingots in hand, put into the burn slot by a real click
        menu.setCarried(new ItemStack(Items.IRON_INGOT, 4));
        menu.clicked(burn, 0, net.minecraft.world.inventory.ContainerInput.PICKUP, fake);
        menu.broadcastChanges();
        StringBuilder log = new StringBuilder();
        long worst = -1;
        for (int round = 0; round < 6; round++) {
            // click every slot that holds iron: pick up, put back into the inventory, shift-click, right click
            for (int i = 0; i < menu.machineSlots; i++) {
                if (!menu.slots.get(i).getItem().is(Items.IRON_INGOT)) continue;
                int mode = round % 3;
                if (mode == 0) { menu.clicked(i, 0, net.minecraft.world.inventory.ContainerInput.PICKUP, fake); menu.clicked(menu.machineSlots + 5, 0, net.minecraft.world.inventory.ContainerInput.PICKUP, fake); }
                else if (mode == 1) menu.clicked(i, 0, net.minecraft.world.inventory.ContainerInput.QUICK_MOVE, fake);
                else { menu.clicked(i, 1, net.minecraft.world.inventory.ContainerInput.PICKUP, fake); menu.clicked(burn, 0, net.minecraft.world.inventory.ContainerInput.PICKUP, fake); }
                menu.broadcastChanges();
                long emc = ((Number) call(kp, "getEmc")).longValue();
                long items = menu.getCarried().is(Items.IRON_INGOT) ? menu.getCarried().getCount() : 0;
                for (int k = 0; k < 36; k++) if (fake.getInventory().getItem(k).is(Items.IRON_INGOT)) items += fake.getInventory().getItem(k).getCount();
                for (int k = 0; k < menu.machineSlots; k++) if (k == input || !field(menu.slots.get(k), "legacy").getClass().getSimpleName().equals("SlotOutput") && menu.slots.get(k).getItem().is(Items.IRON_INGOT)) items += menu.slots.get(k).getItem().getCount();
                long value = items * 256 + emc;
                worst = Math.max(worst, value);
                log.append(value).append(' ');
            }
        }
        legacy.func_75134_a(lp);
        lp.field_71070_bA = lp.field_71069_bz;
        RESULT.put("transmutationClicks", "4 ingots (1024 EMC) burned by click, then pick up / shift / split clicks: value after each click " + log);
        return worst > 1024 ? "table clicks made value: " + log : worst < 0 ? "no iron output slot to click" : null;
    }

    // ---- the alchemical chest's lid: opening and closing its window as a player keeps the tile's user count (the container does it),
    // and a block event reaches receiveClientEvent
    // i136: placing a relay / collector plays the block's place sound (stone), as it does for any block
    private static String placeSound() {
        StringBuilder sb = new StringBuilder();
        for (String n : new String[] {"relay_mk1", "collector_mk1", "alchemical_chest", "condenser_mk1"}) {
            var b = BuiltInRegistries.BLOCK.getValue(id("projecte", n));
            var st = b.defaultBlockState();
            sb.append(n).append('=').append(st.getSoundType().getPlaceSound().location()).append(' ');
        }
        RESULT.put("placeSound", sb.toString().trim());
        return null;
    }

    private static Object chestTile;
    private static String alchChest() throws Throwable {
        BlockPos pos = at(16, 0);
        var item = (LegacyBridgeBlockItem) BuiltInRegistries.ITEM.getValue(id("projecte", "alchemical_chest"));
        chestTile = LegacySmokeMachines.place(level, pos, item, (legacybridge.v1122.net.minecraft.item.ItemBlock) item.legacy(), 0);
        if (chestTile == null) return "no alchemical chest tile entity";
        var fake = net.neoforged.neoforge.common.util.FakePlayerFactory.get(level, new com.mojang.authlib.GameProfile(java.util.UUID.fromString("1e9ac4b0-0b0a-4b0a-9b0a-0b0a0b0a0d05"), "[LegacyBridgeChest]"));
        fake.setGameMode(net.minecraft.world.level.GameType.SURVIVAL);
        fake.setPos(pos.getX() + 0.5, pos.getY() + 1, pos.getZ() + 0.5);
        if (!LegacyMenus.open(fake, pos, Direction.UP, net.minecraft.world.phys.Vec3.atCenterOf(pos))) return "chest window did not open";
        int opened = ((Number) field(chestTile, "numPlayersUsing")).intValue();
        LegacyMenus.closeLast(fake.getUUID());
        int closed = ((Number) field(chestTile, "numPlayersUsing")).intValue();
        RESULT.put("alchChest", "users while open " + opened + ", after closing " + closed);
        if (opened != 1 || closed != 0) return "chest user count " + opened + " open, " + closed + " closed (want 1, 0)";
        // the block event, run now: the tile re-sends its real count every 20 ticks, so a queued event is overwritten before a later read
        boolean took = level.getBlockState(pos).triggerEvent(level, pos, 1, 5);
        int got = ((Number) field(chestTile, "numPlayersUsing")).intValue();
        level.getBlockState(pos).triggerEvent(level, pos, 1, 0);
        RESULT.put("alchChestEvent", "block event (1, 5) reached receiveClientEvent: handled " + took + ", count " + got);
        if (!took || got != 5) return "the block event did not reach the tile (handled " + took + ", count " + got + ", want 5)";
        return null;
    }

    // ---- ProjectEX's Arcane Transmutation Tablet: a right-click opens its window (openGui from the item, handler id 3)
    private static String arcaneTablet() {
        var item = BuiltInRegistries.ITEM.getOptional(id("projectex", "arcane_tablet")).orElse(null);
        if (item == null) { RESULT.put("arcaneTablet", "skipped: ProjectEX not loaded"); return null; }
        var fake = net.neoforged.neoforge.common.util.FakePlayerFactory.get(level, new com.mojang.authlib.GameProfile(java.util.UUID.fromString("1e9ac4b0-0b0a-4b0a-9b0a-0b0a0b0a0d07"), "[LegacyBridgeTablet]"));
        fake.setGameMode(net.minecraft.world.level.GameType.SURVIVAL);
        var stack = new ItemStack(item);
        fake.setItemInHand(InteractionHand.MAIN_HAND, stack);
        var r = stack.use(level, fake, InteractionHand.MAIN_HAND);
        var win = String.valueOf(LegacyMenus.player(fake).field_71070_bA.getClass().getSimpleName()); // a fake player has no connection: the legacy openContainer shows the window opened
        String gui;
        try {
            var w = LegacyMenus.lastWindow(fake.getUUID());
            var lp = LegacyMenus.player(fake);
            var g = LegacyMenus.clientGui(null, lp, lp.field_70170_p, BlockPos.ZERO, (String) w[0], (Integer) w[1]);
            gui = g == null ? "null" : g.getClass().getSimpleName();
        } catch (Throwable t) { gui = "threw " + t; }
        RESULT.put("arcaneTablet", "right-click " + r + ", window " + win + ", client screen " + gui);
        if (win.contains("ContainerArcaneTablet") && !gui.contains("GuiArcaneTablet")) return "the Arcane Tablet's client screen: " + gui;
        return win.contains("ContainerArcaneTablet") ? null : "the Arcane Tablet opened no window (" + r + ", " + win + ")";
    }

    // ---- ProjectEX's Power Flower: its tooltip names the EMC it makes per second (the only EMC number the block itself shows)
    private static String powerFlowerTooltip() {
        if (BuiltInRegistries.ITEM.getOptional(id("projectex", "power_flower")).orElse(null) instanceof LegacyBridgeBlockItem item) {
            var lines = new java.util.ArrayList<String>();
            item.legacy().func_77624_a(legacy(new ItemStack(item, 1)), null, lines, legacybridge.v1122.net.minecraft.client.util.ITooltipFlag.TooltipFlags.NORMAL);
            RESULT.put("powerFlowerTooltip", String.valueOf(lines));
            return lines.stream().anyMatch(l -> l.contains("EMC") && l.matches(".*\\d.*")) ? null : "no EMC number in the Power Flower tooltip: " + lines;
        }
        return null;
    }

    // ---- 3. an energy collector in the sun makes EMC (read in finish)
    private static String startCollector() throws Throwable {
        var item = (LegacyBridgeBlockItem) BuiltInRegistries.ITEM.getValue(id("projecte", "collector_mk1"));
        collector = LegacySmokeMachines.place(level, at(4, 0), item, (legacybridge.v1122.net.minecraft.item.ItemBlock) item.legacy(), 0);
        return collector == null ? "no collector tile entity" : null;
    }

    // ---- 4. a condenser with a diamond lock and gold in its input condenses (read in finish)
    private static String startCondenser() throws Throwable {
        condenserPos = at(8, 0);
        var item = (LegacyBridgeBlockItem) BuiltInRegistries.ITEM.getValue(id("projecte", "condenser_mk1"));
        condenser = LegacySmokeMachines.place(level, condenserPos, item, (legacybridge.v1122.net.minecraft.item.ItemBlock) item.legacy(), 0);
        if (condenser == null) return "no condenser tile entity";
        call(call(condenser, "getLock"), "setStackInSlot", 0, legacy(new ItemStack(Items.DIAMOND)));
        var input = call(condenser, "getInput");
        for (int i = 0; i < 4; i++) call(input, "setStackInSlot", i, legacy(new ItemStack(Items.GOLD_INGOT, 1)));
        return null;
    }

    // ---- 5. the philosopher's stone right-clicks cobblestone into stone
    private static String philosophersStone() {
        BlockPos pos = at(12, 0);
        level.setBlock(pos, Blocks.COBBLESTONE.defaultBlockState(), 3);
        var fake = net.neoforged.neoforge.common.util.FakePlayerFactory.get(level, new com.mojang.authlib.GameProfile(java.util.UUID.fromString("1e9ac4b0-0b0a-4b0a-9b0a-0b0a0b0a0d02"), "[LegacyBridgeStone]"));
        fake.setGameMode(net.minecraft.world.level.GameType.SURVIVAL);
        fake.snapTo(pos.getX() + 0.5, pos.getY() + 1, pos.getZ() + 3.5, 180, 0);
        var stack = new ItemStack(BuiltInRegistries.ITEM.getValue(id("projecte", "item.pe_philosophers_stone")));
        fake.setItemInHand(InteractionHand.MAIN_HAND, stack);
        var hit = new net.minecraft.world.phys.BlockHitResult(net.minecraft.world.phys.Vec3.atCenterOf(pos).add(0, 0.5, 0), Direction.UP, pos, false);
        var r = stack.useOn(new net.minecraft.world.item.context.UseOnContext(fake, InteractionHand.MAIN_HAND, hit));
        var now = BuiltInRegistries.BLOCK.getKey(level.getBlockState(pos).getBlock());
        RESULT.put("philosophersStone", "right-click on cobblestone: " + r + ", block is now " + now);
        return now.getPath().equals("stone") ? null : "cobblestone did not become stone";
    }

    // ---- 6. ProjectEX: its collector places and saves; an EMC link owned by a player burns what is put into it into the owner's EMC (read in finish)
    private static String startProjectEX() throws Throwable {
        if (BuiltInRegistries.ITEM.getOptional(id("projectex", "collector")).isEmpty()) { RESULT.put("projectex", "skipped: ProjectEX not loaded"); return null; }
        var coll = (LegacyBridgeBlockItem) BuiltInRegistries.ITEM.getValue(id("projectex", "collector"));
        exCollector = LegacySmokeMachines.place(level, at(16, 0), coll, (legacybridge.v1122.net.minecraft.item.ItemBlock) coll.legacy(), 0);
        owner = net.neoforged.neoforge.common.util.FakePlayerFactory.get(level, new com.mojang.authlib.GameProfile(java.util.UUID.fromString("1e9ac4b0-0b0a-4b0a-9b0a-0b0a0b0a0d03"), "[LegacyBridgeLink]"));
        var lp = LegacyMenus.player(owner);
        var lk = (LegacyBridgeBlockItem) BuiltInRegistries.ITEM.getValue(id("projectex", "personal_link"));
        linkPos = at(20, 0);
        link = LegacySmokeMachines.place(level, linkPos, lk, (legacybridge.v1122.net.minecraft.item.ItemBlock) lk.legacy(), 0, owner);
        if (exCollector == null || link == null) return "no ProjectEX tile entities";
        var cap = cls("moze_intel.projecte.api.ProjectEAPI").getField("KNOWLEDGE_CAPABILITY").get(null);
        var kp = lp.getCapability((legacybridge.v1122.net.minecraftforge.common.capabilities.Capability) cap, null);
        call(kp, "setEmc", 0L);
        // 3 gold ingots (2048 each) into the link's input slot; its tick burns them into the owner's EMC
        call(link, "setStackInSlot", 0, legacy(new ItemStack(Items.GOLD_INGOT, 3)));
        return null;
    }

    private static long stored(Object tile) throws ReflectiveOperationException { return ((Number) call(tile, "getStoredEmc")).longValue(); }

    static void tick() {
        if (level == null) return;
        ticks++;
        try {
            if (ticks == FROM) {
                collectorFrom = collector == null ? 0 : stored(collector);
            }
        } catch (Throwable t) { error("tick", t); }
    }

    /** Legacy listener for the crafting event (FML's PlayerEvent.ItemCraftedEvent shares Forge's bus). */
    public static final class CraftListener {
        static String seen;
        @legacybridge.v1122.net.minecraftforge.fml.common.eventhandler.SubscribeEvent
        public void onCrafted(legacybridge.v1122.net.minecraftforge.fml.common.gameevent.PlayerEvent.ItemCraftedEvent e) { seen = e.crafting.func_77973_b().getClass().getSimpleName() + " by " + (e.player != null); }
    }

    /** ProjectE items players hit with errors once (shears/katar: entity tracker; lens/swrg: the player's item handler): right-click and tick them with a fake player. */
    private static String playerItems() throws Throwable {
        var fake = net.neoforged.neoforge.common.util.FakePlayerFactory.getMinecraft(level);
        fake.setPos(BASE.getX() + 0.5, level.getMaxY() - 6, BASE.getZ() + 20.5);
        LegacyBridgeItem.FAILURES.clear();
        for (var name : new String[] {"item.pe_dm_shears", "item.pe_rm_katar", "item.pe_hyperkinetic_lens", "item.pe_swrg", "item.pe_repair_talisman", "item.pe_mercurial_eye"}) {
            var item = BuiltInRegistries.ITEM.getOptional(id("projecte", name)).orElse(null);
            if (item == null) continue;
            fake.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(item));
            fake.getMainHandItem().use(level, fake, InteractionHand.MAIN_HAND);
            fake.getMainHandItem().inventoryTick(level, fake, net.minecraft.world.entity.EquipmentSlot.MAINHAND);
        }
        fake.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
        // the repair talisman and gem armour read these from the player (ProjectE attaches them to server players)
        var lp = LegacyMenus.player(fake);
        for (var c : new String[] {"moze_intel.projecte.handlers.InternalTimers", "moze_intel.projecte.handlers.InternalAbilities"}) {
            var cap = (legacybridge.v1122.net.minecraftforge.common.capabilities.Capability) cls(c).getField("CAPABILITY").get(null);
            if (lp.getCapability(cap, null) == null) return c + " capability missing on a player";
        }
        var bad = new java.util.TreeMap<String, String>();
        LegacyBridgeItem.FAILURES.forEach((k, v) -> { if (k.startsWith("projecte:")) bad.put(k, v.length() > 100 ? v.substring(0, 100) : v); });
        RESULT.put("playerItems", bad.isEmpty() ? "shears, katar, lens, swrg, repair talisman, mercurial eye used and ticked without errors" : bad.toString());
        return bad.isEmpty() ? null : "items failed: " + bad.keySet();
    }

    private static String craftEvent() {
        var l = new CraftListener();
        legacybridge.v1122.net.minecraftforge.common.MinecraftForge.EVENT_BUS.register(l);
        var fake = net.neoforged.neoforge.common.util.FakePlayerFactory.getMinecraft(level);
        legacybridge.v1122.net.minecraftforge.fml.common.FMLCommonHandler.instance().firePlayerCraftingEvent(LegacyMenus.player(fake), new legacybridge.v1122.net.minecraft.item.ItemStack(legacybridge.v1122.net.minecraft.init.Items.field_151045_i), null);
        legacybridge.v1122.net.minecraftforge.common.MinecraftForge.EVENT_BUS.unregister(l);
        RESULT.put("craftEvent", String.valueOf(CraftListener.seen));
        return CraftListener.seen == null ? "ItemCraftedEvent not delivered" : null;
    }

    private static legacybridge.v1122.net.minecraft.entity.Entity projectile;
    private static double[] projectileFrom, homingFrom;
    private static legacybridge.v1122.net.minecraft.entity.Entity homing;

    /** A mob randomizer (a PEProjectile: 1.12.2's EntityThrowable) thrown upward from a player: it must fly (read in finish). */
    private static String startThrowable() throws Throwable {
        var fake = net.neoforged.neoforge.common.util.FakePlayerFactory.get(level, new com.mojang.authlib.GameProfile(java.util.UUID.fromString("1e9ac4b0-0b0a-4b0a-9b0a-0b0a0b0a0d03"), "[LegacyBridgeThrow]"));
        BlockPos p = at(6, 6);
        fake.snapTo(p.getX() + 0.5, p.getY(), p.getZ() + 0.5, 180, -40);
        var lp = LegacyMenus.player(fake);
        var world = LegacyWorlds.get(level);
        projectile = (legacybridge.v1122.net.minecraft.entity.Entity) cls("moze_intel.projecte.gameObjs.entity.EntityMobRandomizer")
                .getConstructor(legacybridge.v1122.net.minecraft.world.World.class, legacybridge.v1122.net.minecraft.entity.player.EntityPlayer.class).newInstance(world, lp);
        projectileFrom = new double[] {projectile.field_70165_t, projectile.field_70163_u, projectile.field_70161_v};
        world.func_72838_d(projectile);
        // ProjectE's homing arrow (EntityTippedArrow, entity data manager): shot level from the player, it must fly too
        var arrow = (legacybridge.v1122.net.minecraft.entity.projectile.EntityArrow) cls("moze_intel.projecte.gameObjs.entity.EntityHomingArrow")
                .getConstructor(legacybridge.v1122.net.minecraft.world.World.class, legacybridge.v1122.net.minecraft.entity.EntityLivingBase.class, float.class).newInstance(world, lp, 2.0F);
        arrow.func_184547_a(lp, 0F, lp.field_70177_z, 0F, 1.0F, 0F);
        homing = arrow;
        homingFrom = new double[] {arrow.field_70165_t, arrow.field_70163_u, arrow.field_70161_v};
        world.func_72838_d(arrow);
        return projectile.field_70159_w * projectile.field_70159_w + projectile.field_70181_x * projectile.field_70181_x > 0.5 ? null : "thrown with no speed";
    }

    static void finish() {
        if (level != null && projectile != null) step("throwableResult", () -> {
            double d = Math.sqrt(Math.pow(projectile.field_70165_t - projectileFrom[0], 2) + Math.pow(projectile.field_70163_u - projectileFrom[1], 2) + Math.pow(projectile.field_70161_v - projectileFrom[2], 2));
            RESULT.put("throwable", "mob randomizer thrown up from a player flew " + Math.round(d) + " blocks, age " + projectile.field_70173_aa + ", dead " + projectile.field_70128_L);
            return d > 5 && projectile.field_70173_aa > 3 ? null : "the projectile did not fly (" + d + " blocks)";
        });
        if (level != null && homing != null) step("homingResult", () -> {
            double d = Math.sqrt(Math.pow(homing.field_70165_t - homingFrom[0], 2) + Math.pow(homing.field_70163_u - homingFrom[1], 2) + Math.pow(homing.field_70161_v - homingFrom[2], 2));
            RESULT.put("homingArrow", "ProjectE homing arrow shot from a player flew " + Math.round(d) + " blocks, age " + homing.field_70173_aa + ", dead " + homing.field_70128_L);
            return d > 3 && homing.field_70173_aa > 3 ? null : "the homing arrow did not fly (" + d + " blocks)";
        });
        if (level != null) { step("craftEvent", LegacySmokeProjectE::craftEvent); step("playerItems", LegacySmokeProjectE::playerItems); }
        if (level == null) { RESULT.putIfAbsent("status", failed == null ? "ok" : failed + " failed"); return; }
        step("collectorResult", () -> {
            long made = stored(collector) - collectorFrom;
            RESULT.put("collector", "MK1 in daylight: " + made + " EMC in " + (ticks - FROM) + " ticks, sun level " + call(collector, "getSunLevel"));
            return made >= 20 ? null : "the collector made " + made + " EMC";
        });
        step("condenserResult", () -> {
            var output = call(condenser, "getOutput");
            int diamonds = 0;
            int slots = (int) call(output, "getSlots");
            for (int i = 0; i < slots; i++) { var s = (legacybridge.v1122.net.minecraft.item.ItemStack) call(output, "getStackInSlot", i); if (!s.func_190926_b() && s.func_77973_b() == legacybridge.v1122.net.minecraft.init.Items.field_151045_i) diamonds += s.func_190916_E(); }
            RESULT.put("condenser", "4 gold ingots + diamond lock: " + diamonds + " diamond in the output, stored " + stored(condenser));
            return diamonds >= 1 ? null : "no diamond condensed";
        });
        if (exCollector != null) {
            step("projectexResult", () -> {
                var tag = new legacybridge.v1122.net.minecraft.nbt.NBTTagCompound();
                ((legacybridge.v1122.net.minecraft.tileentity.TileEntity) exCollector).func_189515_b(tag);
                var cap = cls("moze_intel.projecte.api.ProjectEAPI").getField("KNOWLEDGE_CAPABILITY").get(null);
                var kp = LegacyMenus.player(owner).getCapability((legacybridge.v1122.net.minecraftforge.common.capabilities.Capability) cap, null);
                long emc = ((Number) call(kp, "getEmc")).longValue();
                RESULT.put("projectex", "collector saves " + tag + "; personal link with owner " + call(link, "hasOwner") + " burned 3 gold ingots into its owner's EMC " + emc + " (6144 expected)");
                if (!tag.func_74779_i("id").contains("collector")) return "the ProjectEX collector does not save";
                return emc == 6144 ? null : "the link did not give its owner the EMC";
            });
        }
        RESULT.put("status", failed == null ? "ok" : failed + " failed");
    }
}
