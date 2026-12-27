package legacybridge.vanilladump;
import java.io.*;
import java.lang.reflect.*;
import java.nio.file.*;
import java.util.*;

/** Runs vanilla 1.12.2 registration from the original obfuscated client jar and dumps every block and item to a TSV (args: joined.tsrg, out.tsv). */
public class VanillaDump {
    static Map<String, String> clsObfToMcp = new HashMap<>(), clsMcpToObf = new HashMap<>();
    static Map<String, String> memberSrgToObf = new HashMap<>(); // "mcpClass.srgName" -> obf
    public static void main(String[] a) throws Exception {
        String cur = null;
        for (String line : Files.readAllLines(Path.of(a[0]))) {
            line = line.replace("\r", "");
            if (!line.startsWith("\t")) { String[] p = line.split(" "); cur = p[1]; clsObfToMcp.put(p[0], p[1]); clsMcpToObf.put(p[1], p[0]); }
            else { String[] p = line.trim().split(" "); memberSrgToObf.put(cur + "." + p[p.length - 1], p[0]); }
        }
        field(cls("net/minecraft/init/Bootstrap"), "net/minecraft/init/Bootstrap", "field_151355_a").set(null, true); // alreadyRegistered
        // Only the registration steps needed (full Bootstrap.register() wants old netty).
        method(cls("net/minecraft/util/SoundEvent"), "net/minecraft/util/SoundEvent", "func_187504_b").invoke(null);
        method(cls("net/minecraft/block/Block"), "net/minecraft/block/Block", "func_149671_p").invoke(null);
        method(cls("net/minecraft/potion/Potion"), "net/minecraft/potion/Potion", "func_188411_k").invoke(null);
        method(cls("net/minecraft/enchantment/Enchantment"), "net/minecraft/enchantment/Enchantment", "func_185257_f").invoke(null);
        method(cls("net/minecraft/item/Item"), "net/minecraft/item/Item", "func_150900_l").invoke(null);
        Class<?> block = cls("net/minecraft/block/Block"), item = cls("net/minecraft/item/Item"), mat = cls("net/minecraft/block/material/Material"), snd = cls("net/minecraft/block/SoundType");
        Map<Object, String> materials = statics(mat, "net/minecraft/block/material/Material"), sounds = statics(snd, "net/minecraft/block/SoundType");
        Object breg = field(block, "net/minecraft/block/Block", "field_149771_c").get(null);
        Method getId = method(block, "net/minecraft/block/Block", "func_149682_b");
        Method nameOf = breg.getClass().getMethod(memberSrg(breg.getClass(), "func_177774_c"), Object.class);
        Path target = Path.of(a[1]), tmp = Path.of(a[1] + ".tmp"); // only replace the table once the whole dump worked
        try (PrintWriter out = new PrintWriter(new FileWriter(tmp.toFile()))) {
            out.println("kind\tid\tname\tclass\tmaterial\thardness\tresistance\tlight\topacity\tsound\ttranslationKey\tstates\tproperties\tmetaToState\tstateToMeta");
            for (Object b : (Iterable<?>) breg) {
                Object state = method(block, "net/minecraft/block/Block", "func_176223_P").invoke(b);
                Object container = method(block, "net/minecraft/block/Block", "func_176194_O").invoke(b);
                List<?> valid = (List<?>) method(container.getClass(), "net/minecraft/block/state/BlockStateContainer", "func_177619_a").invoke(container);
                out.println(String.join("\t", "block", "" + getId.invoke(null, b), "" + nameOf.invoke(breg, b), mcpName(b.getClass()),
                        materials.getOrDefault(f(block, b, "field_149764_J"), "?"), "" + f(block, b, "field_149782_v"), "" + f(block, b, "field_149781_w"),
                        "" + f(block, b, "field_149784_t"), "" + f(block, b, "field_149786_r"), sounds.getOrDefault(f(block, b, "field_149762_H"), "?"),
                        "" + f(block, b, "field_149770_b"), valid.size() + ":" + state, properties(b, container), metaToState(b), stateToMeta(b, valid)));
            }
            Object ireg = field(item, "net/minecraft/item/Item", "field_150901_e").get(null);
            Method iId = method(item, "net/minecraft/item/Item", "func_150891_b");
            Method iName = ireg.getClass().getMethod(memberSrg(ireg.getClass(), "func_177774_c"), Object.class);
            out.println("kind\tid\tname\tclass\tmaxStack\tmaxDamage\thasSubtypes\tblock\t-\t-\ttranslationKey\t-");
            Class<?> itemBlock = cls("net/minecraft/item/ItemBlock");
            for (Object i : (Iterable<?>) ireg) {
                String blk = itemBlock.isInstance(i) ? "" + nameOf.invoke(breg, method(itemBlock, "net/minecraft/item/ItemBlock", "func_179223_d").invoke(i)) : "";
                out.println(String.join("\t", "item", "" + iId.invoke(null, i), "" + iName.invoke(ireg, i), mcpName(i.getClass()),
                        "" + f(item, i, "field_77777_bU"), "" + f(item, i, "field_77699_b"), "" + f(item, i, "field_77787_bX"), blk, "-", "-",
                        "" + f(item, i, "field_77774_bZ"), "-"));
            }
            // Vanilla smelting: input item/meta (32767 = any) -> output item/meta/count, experience.
            out.println("kind\tinput\tinputMeta\toutput\toutputMeta\toutputCount\txp");
            Class<?> fr = cls("net/minecraft/item/crafting/FurnaceRecipes"), st = cls("net/minecraft/item/ItemStack");
            Object furnace = method(fr, "net/minecraft/item/crafting/FurnaceRecipes", "func_77602_a").invoke(null);
            Map<?, ?> smelting = (Map<?, ?>) method(fr, "net/minecraft/item/crafting/FurnaceRecipes", "func_77599_b").invoke(furnace);
            Method xp = null;
            for (Method m : fr.getDeclaredMethods()) if (m.getName().equals(memberSrgToObf.get("net/minecraft/item/crafting/FurnaceRecipes.func_151398_b")) && m.getParameterCount() == 1) xp = m;
            Method getItem = method(st, "net/minecraft/item/ItemStack", "func_77973_b"), meta = method(st, "net/minecraft/item/ItemStack", "func_77960_j"), count = method(st, "net/minecraft/item/ItemStack", "func_190916_E");
            for (Map.Entry<?, ?> e : smelting.entrySet())
                out.println(String.join("\t", "smelt", "" + iName.invoke(ireg, getItem.invoke(e.getKey())), "" + meta.invoke(e.getKey()),
                        "" + iName.invoke(ireg, getItem.invoke(e.getValue())), "" + meta.invoke(e.getValue()), "" + count.invoke(e.getValue()), "" + xp.invoke(furnace, e.getValue())));
            // Furnace burn times (vanilla's own TileEntityFurnace.getItemBurnTime) for every item and metadata 0..15.
            out.println("kind\titem\tmeta\tticks");
            Class<?> furnaceTe = cls("net/minecraft/tileentity/TileEntityFurnace");
            Method burn = null;
            for (Method m : furnaceTe.getDeclaredMethods())
                if (m.getName().equals(memberSrgToObf.get("net/minecraft/tileentity/TileEntityFurnace.func_145952_a")) && m.getParameterCount() == 1 && m.getParameterTypes()[0] == st) burn = m;
            var stackCtor = st.getConstructor(item, int.class, int.class);
            for (Object i : (Iterable<?>) ireg) {
                boolean subtypes = (boolean) f(item, i, "field_77787_bX");
                for (int m = 0; m < (subtypes ? 16 : 1); m++) {
                    int ticks = (int) burn.invoke(null, stackCtor.newInstance(i, 1, m));
                    if (ticks > 0) out.println(String.join("\t", "burn", "" + iName.invoke(ireg, i), "" + m, "" + ticks));
                }
            }
            // Dye colours: constant name -> colorValue (RGB int).
            out.println("kind\tname\tcolorValue");
            Class<?> dye = cls("net/minecraft/item/EnumDyeColor");
            for (Object c : dye.getEnumConstants())
                out.println(String.join("\t", "dye", ((Enum<?>) c).name(), "" + f(dye, c, "field_193351_w")));
            // Forge's own vanilla ore dictionary entries (OreDictionary.initVanillaEntries, run from the Forge jar): name, item, meta.
            if (a.length > 2) {
                out.println("kind\tname\titem\tmeta");
                for (String[] o : vanillaOres(Path.of(a[2]), ireg, iName, item, st)) out.println(String.join("\t", "ore", o[0], o[1], o[2]));
            }
            // Which Blocks.X / Items.X constant holds which registry entry.
            out.println("kind\tfield\tname");
            for (String holder : new String[]{"net/minecraft/init/Blocks", "net/minecraft/init/Items"}) {
                Object reg = holder.endsWith("Blocks") ? breg : ireg;
                Method name = holder.endsWith("Blocks") ? nameOf : iName;
                Map<String, String> obfToSrg = new HashMap<>();
                memberSrgToObf.forEach((k, v) -> { if (k.startsWith(holder + ".field_")) obfToSrg.put(v, k.substring(holder.length() + 1)); });
                for (Field fl : cls(holder).getDeclaredFields()) {
                    if (!Modifier.isStatic(fl.getModifiers())) continue;
                    fl.setAccessible(true);
                    out.println(String.join("\t", holder.endsWith("Blocks") ? "blocksField" : "itemsField", obfToSrg.get(fl.getName()), "" + name.invoke(reg, fl.get(null))));
                }
            }
        }
        Files.move(tmp, target, StandardCopyOption.REPLACE_EXISTING);
    }
    /** Each state property as "constant|name|value/value/...": constant is the static field holding it ("net/minecraft/block/BlockLog.field_176299_a"), empty if none. */
    static String properties(Object b, Object container) throws Exception {
        List<String> out = new ArrayList<>();
        Collection<?> props = (Collection<?>) method(container.getClass(), "net/minecraft/block/state/BlockStateContainer", "func_177623_d").invoke(container);
        for (Object prop : props) {
            String found = null;
            for (Class<?> k = b.getClass(); k != null && found == null; k = k.getSuperclass()) {
                String mcp = clsObfToMcp.get(k.getName().replace('.', '/'));
                for (Field fl : k.getDeclaredFields()) {
                    if (!Modifier.isStatic(fl.getModifiers())) continue;
                    fl.setAccessible(true);
                    if (fl.get(null) == prop) {
                        for (Map.Entry<String, String> e : memberSrgToObf.entrySet())
                            if (e.getKey().startsWith(mcp + ".field_") && e.getValue().equals(fl.getName())) found = e.getKey();
                        break;
                    }
                }
            }
            Class<?> ip = cls("net/minecraft/block/properties/IProperty");
            List<String> vals = new ArrayList<>();
            Method valueName = ip.getMethod(memberSrgToObf.get("net/minecraft/block/properties/IProperty.func_177702_a"), Comparable.class);
            for (Object v : (Collection<?>) ip.getMethod(memberSrgToObf.get("net/minecraft/block/properties/IProperty.func_177700_c")).invoke(prop))
                vals.add((String) valueName.invoke(prop, v));
            String name = (String) ip.getMethod(memberSrgToObf.get("net/minecraft/block/properties/IProperty.func_177701_a")).invoke(prop);
            out.add((found != null ? found : "") + "|" + name + "|" + String.join("/", vals));
        }
        return String.join(",", out);
    }
    /** "name=value" pairs of a state, sorted: "axis=y,variant=oak" (empty for a block without properties). */
    static String key(Object state) {
        String s = state.toString();
        int i = s.indexOf('[');
        if (i < 0) return "";
        String[] parts = s.substring(i + 1, s.length() - 1).split(",");
        Arrays.sort(parts);
        return String.join(",", parts);
    }
    /** getStateFromMeta for metadata 0..15: "0>axis=y,variant=oak;1>..." */
    static String metaToState(Object b) throws Exception {
        Method m = null;
        for (Class<?> k = b.getClass(); k != null && m == null; k = k.getSuperclass())
            for (Method x : k.getDeclaredMethods()) if (x.getName().equals(memberSrg(k, "func_176203_a")) && x.getParameterCount() == 1 && x.getParameterTypes()[0] == int.class) { m = x; break; }
        m.setAccessible(true);
        List<String> out = new ArrayList<>();
        for (int meta = 0; meta < 16; meta++) {
            try { out.add(meta + ">" + key(m.invoke(b, meta))); } catch (InvocationTargetException e) { out.add(meta + ">!"); } // vanilla rejects this meta
        }
        return String.join(";", out);
    }
    /** getMetaFromState for every valid state: "axis=y,variant=oak>0;..." */
    static String stateToMeta(Object b, List<?> valid) throws Exception {
        Method m = null;
        Class<?> stateIface = cls("net/minecraft/block/state/IBlockState");
        for (Class<?> k = b.getClass(); k != null && m == null; k = k.getSuperclass())
            for (Method x : k.getDeclaredMethods()) if (x.getName().equals(memberSrg(k, "func_176201_c")) && x.getParameterCount() == 1 && x.getParameterTypes()[0] == stateIface) { m = x; break; }
        m.setAccessible(true);
        List<String> out = new ArrayList<>();
        for (Object st : valid) {
            try { out.add(key(st) + ">" + m.invoke(b, st)); } catch (InvocationTargetException e) { out.add(key(st) + ">!"); }
        }
        return String.join(";", out);
    }
    static Class<?> cls(String mcp) throws Exception { return Class.forName(clsMcpToObf.get(mcp).replace('/', '.')); }
    /** The class and its named ancestors, nearest first, e.g. "net/minecraft/block/BlockOldLeaf>net/minecraft/block/BlockLeaves>net/minecraft/block/Block". */
    static String mcpName(Class<?> c) {
        List<String> chain = new ArrayList<>();
        for (; c != null; c = c.getSuperclass()) { String m = clsObfToMcp.get(c.getName().replace('.', '/')); if (m != null) chain.add(m); }
        return chain.isEmpty() ? "?" : String.join(">", chain);
    }
    /** srg member name -> obf name for the (obf) class c, walking up the hierarchy. */
    static String memberSrg(Class<?> c, String srg) {
        for (Class<?> k = c; k != null; k = k.getSuperclass()) {
            String m = clsObfToMcp.get(k.getName().replace('.', '/'));
            if (m != null && memberSrgToObf.containsKey(m + "." + srg)) return memberSrgToObf.get(m + "." + srg);
        }
        throw new IllegalArgumentException(srg + " on " + c);
    }
    static Field field(Class<?> c, String mcp, String srg) throws Exception { Field f = c.getDeclaredField(memberSrgToObf.get(mcp + "." + srg)); f.setAccessible(true); return f; }
    static Object f(Class<?> c, Object o, String srg) throws Exception { return field(c, clsObfToMcp.get(c.getName().replace('.', '/')), srg).get(o); }
    static Method method(Class<?> c, String mcp, String srg) throws Exception {
        String obf = memberSrgToObf.get(mcp + "." + srg);
        // Obf names are shared by overloads: the id lookups take (own type), everything else takes no arguments.
        boolean idLookup = srg.equals("func_149682_b") || srg.equals("func_150891_b");
        for (Method m : c.getDeclaredMethods())
            if (m.getName().equals(obf) && (idLookup ? m.getParameterCount() == 1 && m.getParameterTypes()[0] == c : m.getParameterCount() == 0)) { m.setAccessible(true); return m; }
        throw new NoSuchMethodException(srg);
    }
    /** static fields of type c -> their SRG name */
    static Map<Object, String> statics(Class<?> c, String mcp) throws Exception {
        Map<Object, String> out = new IdentityHashMap<>();
        Map<String, String> obfToSrg = new HashMap<>();
        memberSrgToObf.forEach((k, v) -> { if (k.startsWith(mcp + ".field_")) obfToSrg.put(v, k.substring(mcp.length() + 1)); });
        for (Field f : c.getDeclaredFields()) if (Modifier.isStatic(f.getModifiers()) && f.getType() == c) { f.setAccessible(true); out.put(f.get(null), obfToSrg.getOrDefault(f.getName(), f.getName())); }
        return out;
    }

    // ---- Forge's vanilla ore dictionary (KNOWN_ISSUES K15)

    static final List<Object[]> ORES = new ArrayList<>();
    /** Called by the copied initVanillaEntries instead of OreDictionary.registerOre (stack, block or item). */
    public static void record(String name, Object ore) { ORES.add(new Object[]{name, ore}); }

    /**
     * Copies Forge's OreDictionary.initVanillaEntries into a class of our own, with registerOre redirected to
     * record() and the method cut off where it sets hasInit (the rest rewrites vanilla recipes), and runs it
     * against the real 1.12.2 classes: Forge's list exactly, loops and all, without retyping it.
     */
    static List<String[]> vanillaOres(Path forgeJar, Object ireg, Method iName, Class<?> item, Class<?> stack) throws Exception {
        byte[] bytes;
        try (var z = new java.util.zip.ZipFile(forgeJar.toFile())) {
            bytes = z.getInputStream(z.getEntry("net/minecraftforge/oredict/OreDictionary.class")).readAllBytes();
        }
        var src = new org.objectweb.asm.tree.ClassNode();
        new org.objectweb.asm.ClassReader(bytes).accept(src, 0);
        var init = src.methods.stream().filter(m -> m.name.equals("initVanillaEntries")).findFirst().orElseThrow();
        String od = "net/minecraftforge/oredict/OreDictionary", me = "legacybridge/vanilladump/OreInit";
        var cn = new org.objectweb.asm.tree.ClassNode();
        cn.visit(org.objectweb.asm.Opcodes.V1_8, org.objectweb.asm.Opcodes.ACC_PUBLIC, me, null, "java/lang/Object", null);
        cn.fields.add(new org.objectweb.asm.tree.FieldNode(org.objectweb.asm.Opcodes.ACC_STATIC, "hasInit", "Z", null, null));
        Set<String> descs = new TreeSet<>();
        var it = init.instructions.iterator();
        boolean cut = false;
        while (it.hasNext()) {
            var insn = it.next();
            if (cut) { if (!(insn instanceof org.objectweb.asm.tree.LabelNode)) it.remove(); continue; }
            if (insn instanceof org.objectweb.asm.tree.FieldInsnNode f && f.owner.equals(od)) {
                f.owner = me;
                if (f.getOpcode() == org.objectweb.asm.Opcodes.PUTSTATIC && f.name.equals("hasInit")) {
                    init.instructions.insert(insn, new org.objectweb.asm.tree.InsnNode(org.objectweb.asm.Opcodes.RETURN));
                    it.next(); // the RETURN just inserted
                    cut = true;
                }
            } else if (insn instanceof org.objectweb.asm.tree.MethodInsnNode m && m.owner.equals(od) && m.name.equals("registerOre")) {
                m.owner = me;
                descs.add(m.desc);
            }
        }
        if (!cut) throw new IllegalStateException("initVanillaEntries no longer sets hasInit: check the Forge jar");
        init.tryCatchBlocks.clear();
        if (init.localVariables != null) init.localVariables.clear();
        init.name = "run";
        init.access = org.objectweb.asm.Opcodes.ACC_PUBLIC | org.objectweb.asm.Opcodes.ACC_STATIC;
        cn.methods.add(init);
        for (String d : descs) {
            var m = new org.objectweb.asm.tree.MethodNode(org.objectweb.asm.Opcodes.ACC_STATIC, "registerOre", d, null, null);
            m.instructions.add(new org.objectweb.asm.tree.VarInsnNode(org.objectweb.asm.Opcodes.ALOAD, 0));
            m.instructions.add(new org.objectweb.asm.tree.VarInsnNode(org.objectweb.asm.Opcodes.ALOAD, 1));
            m.instructions.add(new org.objectweb.asm.tree.MethodInsnNode(org.objectweb.asm.Opcodes.INVOKESTATIC, "legacybridge/vanilladump/VanillaDump", "record", "(Ljava/lang/String;Ljava/lang/Object;)V", false));
            m.instructions.add(new org.objectweb.asm.tree.InsnNode(org.objectweb.asm.Opcodes.RETURN));
            cn.methods.add(m);
        }
        var cw = new org.objectweb.asm.ClassWriter(org.objectweb.asm.ClassWriter.COMPUTE_FRAMES | org.objectweb.asm.ClassWriter.COMPUTE_MAXS) {
            @Override protected String getCommonSuperClass(String t1, String t2) { return "java/lang/Object"; }
        };
        cn.accept(cw);
        byte[] out = cw.toByteArray();
        ClassLoader parent = VanillaDump.class.getClassLoader();
        Class<?> oreInit = new ClassLoader(parent) { Class<?> def() { return defineClass(me.replace('/', '.'), out, 0, out.length); } }.def();
        oreInit.getMethod("run").invoke(null);
        // ItemStack(Block|Item, 1, 32767) is what registerOre(String, Block|Item) means in Forge
        Class<?> block = cls("net/minecraft/block/Block");
        Method getItem = method(stack, "net/minecraft/item/ItemStack", "func_77973_b"), meta = method(stack, "net/minecraft/item/ItemStack", "func_77960_j");
        Method itemOfBlock = null; // Item.getItemFromBlock(Block): static, one Block argument (method() only finds no-argument ones)
        for (Method x : item.getDeclaredMethods())
            if (x.getName().equals(memberSrgToObf.get("net/minecraft/item/Item.func_150898_a")) && x.getParameterCount() == 1 && x.getParameterTypes()[0] == block) itemOfBlock = x;
        List<String[]> rows = new ArrayList<>();
        for (Object[] o : ORES) {
            if (o[1] == null) { System.out.println("vanilladump: Forge registers ore " + o[0] + " with null (skipped)"); continue; }
            Object it2; int m;
            if (stack.isInstance(o[1])) { it2 = getItem.invoke(o[1]); m = (int) meta.invoke(o[1]); }
            else if (block.isInstance(o[1])) { it2 = itemOfBlock.invoke(null, o[1]); m = 32767; }
            else { it2 = o[1]; m = 32767; }
            if (it2 == null) { System.out.println("vanilladump: ore " + o[0] + " has no item (skipped)"); continue; }
            rows.add(new String[]{(String) o[0], "" + iName.invoke(ireg, it2), "" + m});
        }
        return rows;
    }
}
