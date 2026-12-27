package legacybridge.core.remap;

import org.objectweb.asm.Opcodes;
import org.objectweb.asm.Type;
import org.objectweb.asm.tree.*;

/**
 * Narrow, named rewrites for legacy code that relies on JDK behaviour Java 25 no longer allows
 * (KNOWN_ISSUES K1...), or on a library method that changed shape since 1.12.2 (authlib's GameProfile
 * became a record). Each fix targets exact classes or members, so it can never touch anything else.
 */
final class Java25Fixes {
    private Java25Fixes() {}

    /** authlib GameProfile (a record since 2025): 1.12.2 getter -> record accessor, same descriptor. */
    private static final java.util.Map<String, String> GAME_PROFILE = java.util.Map.of("getName", "name", "getId", "id", "getProperties", "properties");

    static void apply(ClassNode node) {
        for (MethodNode m : node.methods)
            for (var insn : m.instructions)
                // a mod asking for its own file by name: through the facade, which also finds names the modern loader fails on
                if (insn instanceof MethodInsnNode call && call.getOpcode() == Opcodes.INVOKEVIRTUAL && (call.owner.equals("java/lang/ClassLoader") || call.owner.equals("java/lang/Class"))
                        && (call.name.equals("getResource") || call.name.equals("getResourceAsStream")) && call.desc.startsWith("(Ljava/lang/String;)")) {
                    call.setOpcode(Opcodes.INVOKESTATIC);
                    call.desc = "(L" + call.owner + ";" + call.desc.substring(1);
                    call.owner = "legacybridge/facade/Compat";
                }
                // authlib's UUIDTypeAdapter lost its static helpers (ProjectEX's sharing book); UndashedUuid is their replacement
                else if (insn instanceof MethodInsnNode call && call.owner.equals("com/mojang/util/UUIDTypeAdapter") && call.getOpcode() == Opcodes.INVOKESTATIC
                        && (call.name.equals("fromUUID") || call.name.equals("fromString"))) {
                    call.owner = "com/mojang/util/UndashedUuid";
                    if (call.name.equals("fromUUID")) call.name = "toString";
                }
                // Guava's CharMatcher constants became methods (Forge's own config code, copied by mods, reads JAVA_LETTER_OR_DIGIT)
                else if (insn instanceof FieldInsnNode get && get.getOpcode() == Opcodes.GETSTATIC && get.owner.equals("com/google/common/base/CharMatcher")) {
                    String n = java.util.Arrays.stream(get.name.toLowerCase(java.util.Locale.ROOT).split("_")).map(w -> Character.toUpperCase(w.charAt(0)) + w.substring(1)).collect(java.util.stream.Collectors.joining());
                    m.instructions.set(insn, new MethodInsnNode(Opcodes.INVOKESTATIC, get.owner, Character.toLowerCase(n.charAt(0)) + n.substring(1), "()" + get.desc, false));
                }
                // Thread.stop(Throwable) is gone in Java 25 (CodeChickenLib's ThreadOperationTimer): the facade interrupts instead
                else if (insn instanceof MethodInsnNode call && call.owner.equals("java/lang/Thread") && call.name.equals("stop") && call.desc.equals("(Ljava/lang/Throwable;)V")) {
                    call.setOpcode(Opcodes.INVOKESTATIC);
                    call.owner = "legacybridge/facade/Compat";
                    call.name = "threadStop";
                    call.desc = "(Ljava/lang/Thread;Ljava/lang/Throwable;)V";
                }
                else if (insn instanceof MethodInsnNode call && call.owner.equals("com/mojang/authlib/GameProfile") && call.desc.startsWith("()")) {
                    if (GAME_PROFILE.containsKey(call.name)) call.name = GAME_PROFILE.get(call.name);
                    else if (call.name.equals("isComplete") && call.desc.equals("()Z")) { // gone: same test in the facade
                        call.setOpcode(Opcodes.INVOKESTATIC);
                        call.owner = "legacybridge/facade/Compat";
                        call.name = "gameProfileComplete";
                        call.desc = "(Lcom/mojang/authlib/GameProfile;)Z";
                    }
                }
        // Forge's EnumHelper.addEnum appends to an enum's values array (javac's $VALUES, Eclipse's ENUM$VALUES), a
        // static final field; Java 25 can't write a final field, so legacy enums get it non-final (the facade appends).
        if ((node.access & Opcodes.ACC_ENUM) != 0)
            for (FieldNode f : node.fields)
                if ((f.access & Opcodes.ACC_STATIC) != 0 && (f.access & Opcodes.ACC_SYNTHETIC) != 0 && f.desc.equals("[L" + node.name + ";")) f.access &= ~Opcodes.ACC_FINAL;
        // Forge's @ObjectHolder fills `public static final Item X = null` (BuildCraft's BCItems) through Unsafe; Java 25 can't
        // write a final field, so a holder class's static fields (or a field's own @ObjectHolder) lose FINAL (the facade injects).
        boolean holderClass = holder(node.visibleAnnotations);
        for (FieldNode f : node.fields)
            if ((f.access & Opcodes.ACC_STATIC) != 0 && f.value == null && (holderClass || holder(f.visibleAnnotations))) f.access &= ~Opcodes.ACC_FINAL;
        switch (node.name) {
            // K1: GraviSuite appends its keys to IC2's Keyboard.Key.keys, a static final array, by
            // clearing FINAL through Field.modifiers (gone since JDK 12). Make the field non-final instead...
            case "ic2/core/util/Keyboard$Key" -> {
                for (FieldNode f : node.fields)
                    if (f.name.equals("keys") && (f.access & Opcodes.ACC_STATIC) != 0) f.access &= ~Opcodes.ACC_FINAL;
            }
            // ...and have getKeysField() just return that field (IC2's ReflectionUtil makes it accessible).
            case "com/chocohead/gravisuite/GraviKeys$GraviKey" -> {
                for (MethodNode m : node.methods)
                    if (m.name.equals("getKeysField") && m.desc.equals("()Ljava/lang/reflect/Field;")) returnKeysField(m);
            }
            // CodeChickenLib's removeFinal clears FINAL through Field.modifiers (gone since JDK 12) before reading or writing a
            // field; reads (all it is used for) need no such thing. shortcut: writing a static final field still fails; upgrade if a mod needs that.
            case "codechicken/lib/reflect/ReflectionManager" -> {
                for (MethodNode m : node.methods)
                    if (m.name.equals("removeFinal") && m.desc.equals("(Ljava/lang/reflect/Field;)V")) {
                        InsnList i = new InsnList();
                        i.add(new InsnNode(Opcodes.RETURN));
                        m.instructions = i;
                        m.tryCatchBlocks.clear();
                        if (m.localVariables != null) m.localVariables.clear();
                        m.maxStack = 0;
                        m.maxLocals = 1;
                    }
            }
            // iChunUtil world portals (Portal Gun) find travellers with getEntitiesWithinAABB, which shows 1.12.2 mods no
            // vanilla mob or working dropped item. Only the portal asks the facade for those too (with itself: the facade
            // needs its face), and tells it when something was moved.
            case "me/ichun/mods/ichunutil/common/module/worldportals/common/portal/WorldPortal" -> {
                for (MethodNode m : node.methods) {
                    if (m.name.equals("updateWorldPortal")) {
                        for (var insn : m.instructions)
                            if (insn instanceof MethodInsnNode call && call.name.equals("func_72872_a")) {
                                m.instructions.insertBefore(call, new VarInsnNode(Opcodes.ALOAD, 0));
                                call.setOpcode(Opcodes.INVOKESTATIC);
                                call.desc = "(L" + call.owner + ";" + call.desc.substring(1, call.desc.indexOf(')')) + "Ljava/lang/Object;)Ljava/util/List;";
                                call.owner = "legacybridge/facade/Compat";
                                call.name = "portalEntities";
                                call.itf = false;
                            }
                        m.maxStack++;
                    } else if (m.name.equals("handleSpecialEntities")) {
                        InsnList i = new InsnList();
                        i.add(new VarInsnNode(Opcodes.ALOAD, 0));
                        i.add(new VarInsnNode(Opcodes.ALOAD, 1));
                        i.add(new MethodInsnNode(Opcodes.INVOKESTATIC, "legacybridge/facade/Compat", "portalTeleported", "(Ljava/lang/Object;Ljava/lang/Object;)V", false));
                        m.instructions.insert(i);
                        m.maxStack = Math.max(m.maxStack, 2);
                    }
                }
            }
            // Thaumcraft's thaumometer (the only caller of getPointedEntity; the wand foci have their own trace) looks for its
            // target with getEntitiesWithinAABBExcludingEntity, which shows no vanilla mob: only it asks the facade for those too.
            case "thaumcraft/common/lib/utils/EntityUtils" -> {
                for (MethodNode m : node.methods)
                    if (m.name.equals("getPointedEntity") && m.desc.contains("DDFZ)"))
                        for (var insn : m.instructions)
                            if (insn instanceof MethodInsnNode call && call.name.equals("func_72839_b")) {
                                call.setOpcode(Opcodes.INVOKESTATIC);
                                call.desc = "(L" + call.owner + ";" + call.desc.substring(1);
                                call.owner = "legacybridge/facade/Compat";
                                call.name = "scanTargets";
                                call.itf = false;
                            }
            }
            default -> {}
        }
    }

    private static boolean holder(java.util.List<AnnotationNode> annotations) {
        if (annotations != null) for (var a : annotations) if (a.desc.endsWith("net/minecraftforge/fml/common/registry/GameRegistry$ObjectHolder;") || a.desc.endsWith("net/minecraftforge/common/capabilities/CapabilityInject;")) return true; // @CapabilityInject fields are filled the same way (ProjectE's final ones)
        return false;
    }

    private static void returnKeysField(MethodNode m) {
        InsnList i = new InsnList();
        i.add(new LdcInsnNode(Type.getObjectType("ic2/core/util/Keyboard$Key")));
        i.add(new InsnNode(Opcodes.ICONST_1));
        i.add(new TypeInsnNode(Opcodes.ANEWARRAY, "java/lang/String"));
        i.add(new InsnNode(Opcodes.DUP));
        i.add(new InsnNode(Opcodes.ICONST_0));
        i.add(new LdcInsnNode("keys"));
        i.add(new InsnNode(Opcodes.AASTORE));
        i.add(new MethodInsnNode(Opcodes.INVOKESTATIC, "ic2/core/util/ReflectionUtil", "getField", "(Ljava/lang/Class;[Ljava/lang/String;)Ljava/lang/reflect/Field;", false));
        i.add(new InsnNode(Opcodes.ARETURN));
        m.instructions = i;
        m.tryCatchBlocks.clear();
        if (m.localVariables != null) m.localVariables.clear();
        m.maxStack = 5; // class, array, array, index, "keys"
        m.maxLocals = 0;
    }
}
