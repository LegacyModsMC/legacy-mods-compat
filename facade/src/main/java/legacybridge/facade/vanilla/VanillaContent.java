package legacybridge.facade.vanilla;

import legacybridge.v1122.net.minecraft.block.Block;
import legacybridge.v1122.net.minecraft.block.SoundType;
import legacybridge.v1122.net.minecraft.block.material.Material;
import legacybridge.v1122.net.minecraft.block.properties.IProperty;
import legacybridge.v1122.net.minecraft.block.state.BlockStateContainer;
import legacybridge.v1122.net.minecraft.block.state.IBlockState;
import legacybridge.v1122.net.minecraft.init.Blocks;
import legacybridge.v1122.net.minecraft.init.Items;
import legacybridge.v1122.net.minecraft.item.Item;
import legacybridge.v1122.net.minecraft.item.ItemBlock;
import legacybridge.v1122.net.minecraft.util.ResourceLocation;
import legacybridge.v1122.net.minecraftforge.fml.common.registry.ForgeRegistries;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Vanilla 1.12.2 blocks and items (DECISIONS D13), standing in for 1.12.2's Bootstrap.register().
 * Built from the table tools/vanilladump extracts from the original 1.12.2 jar: each entry is made
 * from the nearest facade class in its vanilla class chain, given its real properties, registered
 * under "minecraft:*" (Tier 3 doesn't bridge that namespace) and put into Blocks.X / Items.X.
 *
 * <p>Runs once, on first use of ForgeRegistries, Blocks or Items (as 1.12.2 bootstrapped before mods).
 */
@SuppressWarnings({"unchecked", "rawtypes"})
public final class VanillaContent {
    private static final Logger LOG = LogManager.getLogger("LegacyBridge");
    private static final String PKG = "legacybridge.v1122.";
    private static boolean started;
    /** modern vanilla item id, ore dictionary name; add rows here for more (shortcut: copper only, no c: tag scan because tags are not loaded yet when legacy mods start). */
    private static final String[][] MODERN_ORES = {
        {"minecraft:copper_ingot", "ingotCopper"}, {"minecraft:copper_nugget", "nuggetCopper"}, {"minecraft:copper_block", "blockCopper"},
        {"minecraft:copper_ore", "oreCopper"}, {"minecraft:deepslate_copper_ore", "oreCopper"}};

    private VanillaContent() {}

    private static final Map<Item, int[]> BURN = new java.util.IdentityHashMap<>();

    /** Vanilla 1.12.2's furnace burn time for an item and metadata; 0 if it isn't fuel. */
    public static int burnTime(Item item, int meta) {
        bootstrap();
        int[] t = BURN.get(item);
        return t == null ? 0 : t[meta >= 0 && meta < 16 ? meta : 0];
    }

    public static synchronized void bootstrap() {
        if (started) return; // also guards re-entry from the Blocks/Items/ForgeRegistries static initialisers
        started = true;
        List<String[]> rows = new ArrayList<>();
        try (BufferedReader r = new BufferedReader(new InputStreamReader(
                VanillaContent.class.getResourceAsStream("/legacybridge/vanilla-1.12.2.tsv"), StandardCharsets.UTF_8))) {
            for (String line; (line = r.readLine()) != null; ) rows.add(line.split("\t", -1));
        } catch (Exception e) {
            throw new IllegalStateException("Legacy Mods Compat: vanilla 1.12.2 content table missing from the facade jar", e);
        }
        int failed = 0;
        for (String[] row : rows) {
            if (!row[0].equals("block") && !row[0].equals("item")) continue;
            try {
                if (row[0].equals("block")) ForgeRegistries.BLOCKS.register(block(row));
                else ForgeRegistries.ITEMS.register(item(row));
            } catch (Throwable t) {
                failed++;
                LOG.warn("Legacy Mods Compat: vanilla {} {} not created: {}", row[0], row[2], t.toString());
            }
        }
        for (String[] row : rows)
            if (row[0].equals("blocksField") || row[0].equals("itemsField")) fill(row);
        for (String[] row : rows) { // kind item meta ticks: vanilla furnace burn times
            if (!row[0].equals("burn")) continue;
            Item item = (Item) ForgeRegistries.ITEMS.getValue(new ResourceLocation(row[1]));
            if (item != null) BURN.computeIfAbsent(item, k -> new int[16])[Integer.parseInt(row[2])] = Integer.parseInt(row[3]);
        }
        for (String[] row : rows) {
            if (!row[0].equals("smelt")) continue; // kind input inputMeta output outputMeta outputCount xp
            Item in = (Item) ForgeRegistries.ITEMS.getValue(new ResourceLocation(row[1])), out = (Item) ForgeRegistries.ITEMS.getValue(new ResourceLocation(row[3]));
            legacybridge.v1122.net.minecraft.item.crafting.FurnaceRecipes.func_77602_a().func_151394_a(
                    new legacybridge.v1122.net.minecraft.item.ItemStack(in, 1, Integer.parseInt(row[2])),
                    new legacybridge.v1122.net.minecraft.item.ItemStack(out, Integer.parseInt(row[5]), Integer.parseInt(row[4])), Float.parseFloat(row[6]));
        }
        int ores = 0;
        for (String[] row : rows) { // kind name item meta: Forge's own vanilla ore dictionary entries (initVanillaEntries, K15)
            if (!row[0].equals("ore")) continue;
            Item item = (Item) ForgeRegistries.ITEMS.getValue(new ResourceLocation(row[2]));
            if (item == null) continue;
            legacybridge.v1122.net.minecraftforge.oredict.OreDictionary.registerOre(row[1], new legacybridge.v1122.net.minecraft.item.ItemStack(item, 1, Integer.parseInt(row[3])));
            ores++;
        }
        // Modern vanilla materials 1.12.2 never had, as plain legacy items under their modern ids (toModern/toLegacy map them 1:1)
        // and in the ore dictionary under the name a 1.12.2 mod would use: modern copper unifies with IC2's, Thaumcraft's, Tinkers'.
        // Decided 2026-12-05: vanilla copper IS part of unification. UniDict puts "minecraft" first by default (ownerOfEveryThing).
        for (String[] m : MODERN_ORES) {
            Item item = new Item();
            item.setRegistryName(m[0]);
            ForgeRegistries.ITEMS.register(item);
            legacybridge.v1122.net.minecraftforge.oredict.OreDictionary.registerOre(m[1], new legacybridge.v1122.net.minecraft.item.ItemStack(item));
            ores++;
        }
        LOG.info("Legacy Mods Compat: vanilla ore dictionary: {} entries", ores);
        LOG.info("Legacy Mods Compat: vanilla 1.12.2 content ready ({} blocks, {} items, {} failed)",
                ForgeRegistries.BLOCKS.getValues().size(), ForgeRegistries.ITEMS.getValues().size(), failed);
    }

    // block row: kind id name classChain material hardness resistance light opacity sound translationKey states
    private static Block block(String[] r) throws Exception {
        Material material = (Material) Material.class.getField(r[4]).get(null);
        Block b = (Block) construct(r[3], Material.class, material);
        set(Block.class, b, "field_149764_J", material);
        set(Block.class, b, "field_149782_v", Float.parseFloat(r[5]));
        set(Block.class, b, "field_149781_w", Float.parseFloat(r[6]));
        set(Block.class, b, "field_149784_t", Integer.parseInt(r[7]));
        set(Block.class, b, "field_149786_r", Integer.parseInt(r[8]));
        set(Block.class, b, "field_149762_H", SoundType.class.getField(r[9]).get(null));
        b.func_149663_c(r[10]);
        b.setRegistryName(r[2]);
        states(b, r);
        return b;
    }

    /** Give a vanilla block its vanilla properties, default state and metadata tables (columns 11-14). */
    private static void states(Block b, String[] r) throws Exception {
        if (r[12].isEmpty()) return;
        List<IProperty> props = new ArrayList<>();
        for (String p : r[12].split(",")) {
            String[] d = p.split("\\|", 3); // constant|name|values
            props.add(property(d[0], d[1], List.of(d[2].split("/"))));
        }
        BlockStateContainer container = new BlockStateContainer(b, props.toArray(new IProperty[0]));
        Map<String, IBlockState> byKey = new HashMap<>();
        for (Object s : container.func_177619_a()) byKey.put(key((IBlockState) s), (IBlockState) s);
        String def = r[11].substring(r[11].indexOf(':') + 1);
        int bracket = def.indexOf('[');
        IBlockState defaultState = byKey.get(bracket < 0 ? "" : sortedPairs(def.substring(bracket + 1, def.length() - 1)));
        IBlockState[] metaToState = new IBlockState[16];
        for (String e : r[13].split(";")) {
            String[] kv = e.split(">", 2);
            if (!kv[1].equals("!")) metaToState[Integer.parseInt(kv[0])] = byKey.get(kv[1]);
        }
        Map<IBlockState, Integer> stateToMeta = new HashMap<>();
        for (String e : r[14].split(";")) {
            String[] kv = e.split(">", 2);
            stateToMeta.put(byKey.get(kv[0]), Integer.parseInt(kv[1]));
        }
        if (defaultState == null || stateToMeta.containsKey(null))
            throw new IllegalStateException("vanilla states of " + r[2] + " don't match the facade's properties");
        set(Block.class, b, "field_176227_L", container);
        set(Block.class, b, "field_176228_M", defaultState);
        b.legacyBridgeMetaToState = metaToState;
        b.legacyBridgeStateToMeta = stateToMeta;
    }

    /** A bool/integer/direction property from its vanilla name and values; null for other kinds (enums need their class). */
    private static Object build(Class<?> type, String name, List<String> values) {
        if (type == legacybridge.v1122.net.minecraft.block.properties.PropertyBool.class)
            return legacybridge.v1122.net.minecraft.block.properties.PropertyBool.func_177716_a(name);
        if (type == legacybridge.v1122.net.minecraft.block.properties.PropertyInteger.class) {
            int min = Integer.MAX_VALUE, max = Integer.MIN_VALUE;
            for (String v : values) { int i = Integer.parseInt(v); min = Math.min(min, i); max = Math.max(max, i); }
            return legacybridge.v1122.net.minecraft.block.properties.PropertyInteger.func_177719_a(name, min, max);
        }
        if (type == legacybridge.v1122.net.minecraft.block.properties.PropertyDirection.class) {
            List<legacybridge.v1122.net.minecraft.util.EnumFacing> facings = new ArrayList<>();
            for (String v : values) facings.add(legacybridge.v1122.net.minecraft.util.EnumFacing.valueOf(v.toUpperCase(java.util.Locale.ROOT)));
            return legacybridge.v1122.net.minecraft.block.properties.PropertyDirection.func_177713_a(name, facings);
        }
        return null;
    }

    /** The facade's own constant (so mods' references match), else an equivalent string property. */
    private static IProperty property(String constant, String name, List<String> values) throws Exception {
        if (!constant.isEmpty()) {
            int dot = constant.lastIndexOf('.');
            try {
                Field f = Class.forName(PKG + constant.substring(0, dot).replace('/', '.')).getDeclaredField(constant.substring(dot + 1));
                f.setAccessible(true);
                Object v = f.get(null);
                if (v == null) { // a generated stub constant: build the vanilla property and give it to the constant, so mods share it
                    v = build(f.getType(), name, values);
                    if (v != null && !Modifier.isFinal(f.getModifiers())) f.set(null, v);
                }
                if (v != null) return (IProperty) v;
            } catch (ClassNotFoundException | NoSuchFieldException e) { /* no mod names it */ }
        }
        return new VanillaStringProperty(name, values);
    }

    /** "name=value" pairs, sorted, as the dump writes them. */
    private static String key(IBlockState s) {
        List<String> parts = new ArrayList<>();
        for (Map.Entry<IProperty, Comparable> e : ((Map<IProperty, Comparable>) s.func_177228_b()).entrySet())
            parts.add(e.getKey().func_177701_a() + "=" + e.getKey().func_177702_a(e.getValue()));
        java.util.Collections.sort(parts);
        return String.join(",", parts);
    }

    private static String sortedPairs(String csv) {
        String[] parts = csv.split(",");
        java.util.Arrays.sort(parts);
        return String.join(",", parts);
    }

    // item row: kind id name classChain maxStack maxDamage hasSubtypes block - - translationKey -
    private static Item item(String[] r) throws Exception {
        // tools, swords and hoes made with their own material (the no-arg constructor is wood: every pickaxe would harvest at level 0)
        var m = java.util.regex.Pattern.compile("minecraft:(wooden|stone|iron|golden|diamond)_(pickaxe|axe|shovel|sword|hoe)").matcher(r[2]);
        Item.ToolMaterial material = !m.matches() ? null : switch (m.group(1)) {
            case "stone" -> Item.ToolMaterial.STONE; case "iron" -> Item.ToolMaterial.IRON; case "golden" -> Item.ToolMaterial.GOLD;
            case "diamond" -> Item.ToolMaterial.DIAMOND; default -> Item.ToolMaterial.WOOD; };
        // armour too: without its material and slot it protected no mod mob and couldn't be enchanted
        var worn = java.util.regex.Pattern.compile("minecraft:(leather|chainmail|iron|diamond|golden)_(helmet|chestplate|leggings|boots)").matcher(r[2]);
        Item i = worn.matches() ? armor(worn.group(1), worn.group(2)) : material != null ? (Item) construct(r[3], Item.ToolMaterial.class, material) : r[7].isEmpty() ? (Item) construct(r[3], null, null)
                : (Item) construct(r[3], Block.class, ForgeRegistries.BLOCKS.getValue(new ResourceLocation(r[7])));
        // a block item class with only a no-arg stub constructor (e.g. ItemMultiTexture) comes back without its block
        if (i instanceof ItemBlock ib && ib.field_150939_a == null && !r[7].isEmpty())
            ib.field_150939_a = (Block) ForgeRegistries.BLOCKS.getValue(new ResourceLocation(r[7]));
        set(Item.class, i, "field_77777_bU", Integer.parseInt(r[4]));
        set(Item.class, i, "field_77699_b", Integer.parseInt(r[5]));
        set(Item.class, i, "field_77787_bX", Boolean.parseBoolean(r[6]));
        set(Item.class, i, "field_77774_bZ", r[10].equals("null") ? null : r[10]);
        i.setRegistryName(r[2]);
        return i;
    }

    private static Item armor(String material, String piece) {
        int kind = java.util.List.of("leather", "chainmail", "iron", "diamond", "golden").indexOf(material); // renderIndex
        var m = legacybridge.v1122.net.minecraft.item.ItemArmor.ArmorMaterial.valueOf(new String[] {"LEATHER", "CHAIN", "IRON", "DIAMOND", "GOLD"}[kind]);
        return new legacybridge.v1122.net.minecraft.item.ItemArmor(m, kind, legacybridge.v1122.net.minecraft.inventory.EntityEquipmentSlot.valueOf(switch (piece) { case "helmet" -> "HEAD"; case "chestplate" -> "CHEST"; case "leggings" -> "LEGS"; default -> "FEET"; }));
    }

    /** The nearest concrete facade class in the chain, via its (argType) constructor if it has one, else its no-arg one. */
    private static Object construct(String chain, Class<?> argType, Object arg) throws Exception {
        for (String name : chain.split(">")) {
            Class<?> c;
            try { c = Class.forName(PKG + name.replace('/', '.')); } catch (ClassNotFoundException e) { continue; }
            if (Modifier.isAbstract(c.getModifiers())) continue;
            if (argType != null) {
                try {
                    Constructor<?> k = c.getDeclaredConstructor(argType);
                    k.setAccessible(true);
                    return k.newInstance(arg);
                } catch (NoSuchMethodException ignored) { }
            }
            try {
                Constructor<?> k = c.getDeclaredConstructor();
                k.setAccessible(true);
                return k.newInstance();
            } catch (NoSuchMethodException ignored) { }
        }
        throw new IllegalStateException("no constructible facade class in " + chain);
    }

    // row: blocksField|itemsField srgField registryName
    private static void fill(String[] r) {
        Class<?> holder = r[0].equals("blocksField") ? Blocks.class : Items.class;
        Field f;
        try { f = holder.getField(r[1]); } catch (NoSuchFieldException e) { return; } // not used by any target mod
        Object v = (holder == Blocks.class ? ForgeRegistries.BLOCKS : ForgeRegistries.ITEMS).getValue(new ResourceLocation(r[2]));
        try {
            if (v == null) LOG.warn("Legacy Mods Compat: {}.{} ({}) stays null: entry not created", holder.getSimpleName(), r[1], r[2]);
            else if (!f.getType().isInstance(v)) LOG.warn("Legacy Mods Compat: {}.{} ({}) stays null: built as {}, field needs {}",
                    holder.getSimpleName(), r[1], r[2], v.getClass().getSimpleName(), f.getType().getSimpleName());
            else f.set(null, v);
        } catch (IllegalAccessException e) {
            throw new IllegalStateException(e);
        }
    }

    private static void set(Class<?> owner, Object o, String field, Object v) throws Exception {
        Field f = owner.getDeclaredField(field);
        f.setAccessible(true);
        f.set(o, v);
    }
}
