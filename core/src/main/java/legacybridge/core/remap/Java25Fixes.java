package legacybridge.core.remap;

import org.objectweb.asm.Opcodes;
import org.objectweb.asm.tree.*;

/**
 * Narrow, named rewrites for legacy code that relies on JDK behaviour Java 25 no longer allows
 * (KNOWN_ISSUES K1...), or on a library method that changed shape since 1.12.2 (authlib's GameProfile
 * became a record). Each fix targets exact classes or members, so it can never touch anything else.
 */
final class Java25Fixes {
    private Java25Fixes() {}


    private static final String LAUNCH_LOADER = LegacyRelocator.FACADE_ROOT + "net/minecraft/launchwrapper/LaunchClassLoader";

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
                // mods unlock final fields through Field's own "modifiers" field (hidden since JDK 12): the facade answers with one that takes it and does nothing
                else if (insn instanceof MethodInsnNode call && call.getOpcode() == Opcodes.INVOKEVIRTUAL && call.owner.equals("java/lang/Class") && call.name.equals("getDeclaredField")) {
                    call.setOpcode(Opcodes.INVOKESTATIC);
                    call.desc = "(Ljava/lang/Class;" + call.desc.substring(1);
                    call.owner = "legacybridge/facade/Compat";
                }
                // a mod that makes classes reflects on ClassLoader.defineClass, closed since JDK 16: the facade answers with its own
                else if (insn instanceof MethodInsnNode call && call.getOpcode() == Opcodes.INVOKEVIRTUAL && call.owner.equals("java/lang/Class") && call.name.equals("getDeclaredMethod")) {
                    call.setOpcode(Opcodes.INVOKESTATIC);
                    call.desc = "(Ljava/lang/Class;" + call.desc.substring(1);
                    call.owner = "legacybridge/facade/Compat";
                }
                // ASM 5 took any text for a type's descriptor, today's throws (Forge Multipart asks with bare class names)
                else if (insn instanceof MethodInsnNode call && call.getOpcode() == Opcodes.INVOKESTATIC && call.owner.equals("org/objectweb/asm/Type") && call.name.equals("getType") && call.desc.startsWith("(Ljava/lang/String;)")) {
                    call.owner = "legacybridge/facade/Compat";
                    call.name = "asmType";
                }
                // 1.12.2's loader called every failed load "class not found", which mods catch when trying for an optional class
                else if (insn instanceof MethodInsnNode call && call.getOpcode() == Opcodes.INVOKESTATIC && call.owner.equals("java/lang/Class") && call.name.equals("forName")
                        && (call.desc.startsWith("(Ljava/lang/String;)") || call.desc.startsWith("(Ljava/lang/String;ZLjava/lang/ClassLoader;)"))) {
                    call.owner = "legacybridge/facade/Compat";
                }
                // 1.12.2's class loader was a LaunchClassLoader; mods cast theirs to it
                else if (insn instanceof TypeInsnNode cast && cast.getOpcode() == Opcodes.CHECKCAST && cast.desc.equals(LAUNCH_LOADER))
                    m.instructions.set(insn, new MethodInsnNode(Opcodes.INVOKESTATIC, "legacybridge/facade/Compat", "launchLoader", "(Ljava/lang/Object;)L" + LAUNCH_LOADER + ";", false));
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
                else if (insn instanceof MethodInsnNode call && call.owner.equals("com/mojang/authlib/properties/Property") && call.desc.equals("()Ljava/lang/String;") && call.name.startsWith("get"))
                    call.name = call.name.substring(3).toLowerCase(java.util.Locale.ROOT); // a record now: getValue -> value
                else if (insn instanceof MethodInsnNode call && call.owner.equals("com/mojang/authlib/GameProfile") && call.desc.startsWith("()")) {
                    // a record since 2025 that refuses a missing name or id; the facade gives 1.12.2's answers
                    if (call.name.equals("getProperties")) call.name = "properties";
                    else if (call.name.equals("isComplete") || call.name.equals("getName") || call.name.equals("getId")) {
                        call.setOpcode(Opcodes.INVOKESTATIC);
                        call.owner = "legacybridge/facade/Compat";
                        call.name = "gameProfile" + call.name.replaceFirst("^(get|is)", "");
                        call.desc = "(Lcom/mojang/authlib/GameProfile;" + call.desc.substring(1);
                    }
                }
                else if (insn instanceof MethodInsnNode call && call.owner.equals("com/mojang/authlib/GameProfile") && call.name.equals("<init>") && call.desc.equals("(Ljava/util/UUID;Ljava/lang/String;)V")) {
                    InsnList i = new InsnList(); // id, name -> neither null
                    i.add(new MethodInsnNode(Opcodes.INVOKESTATIC, "legacybridge/facade/Compat", "someName", "(Ljava/lang/String;)Ljava/lang/String;", false));
                    i.add(new org.objectweb.asm.tree.InsnNode(Opcodes.SWAP));
                    i.add(new MethodInsnNode(Opcodes.INVOKESTATIC, "legacybridge/facade/Compat", "someId", "(Ljava/util/UUID;)Ljava/util/UUID;", false));
                    i.add(new org.objectweb.asm.tree.InsnNode(Opcodes.SWAP));
                    m.instructions.insertBefore(call, i);
                }
        // 1.12.2 code writes static final fields by reflection, which Java 25 refuses: Forge's EnumHelper (an enum's values array) and @ObjectHolder,
        // GraviSuite (IC2's list of keys), any mod that unlocks another's. So they lose FINAL, but for constants (inlined by javac), enum constants,
        // interfaces (must be final) and @Config classes, where Forge takes only what isn't final as a setting.
        // shortcut: instance fields need nothing (reflection may write them); static finals of the facade itself stay locked, open one there if a mod needs it.
        boolean holderClass = has(node.visibleAnnotations, HOLDERS), config = has(node.visibleAnnotations, CONFIG);
        if ((node.access & Opcodes.ACC_INTERFACE) == 0)
            for (FieldNode f : node.fields)
                if ((f.access & Opcodes.ACC_STATIC) != 0 && (f.access & Opcodes.ACC_ENUM) == 0 && f.value == null && (!config || holderClass || has(f.visibleAnnotations, HOLDERS))) f.access &= ~Opcodes.ACC_FINAL;
        switch (node.name) {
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

    private static final String[] HOLDERS = {"net/minecraftforge/fml/common/registry/GameRegistry$ObjectHolder;", "net/minecraftforge/common/capabilities/CapabilityInject;"};
    private static final String[] CONFIG = {"net/minecraftforge/common/config/Config;"};

    private static boolean has(java.util.List<AnnotationNode> annotations, String[] names) {
        if (annotations != null) for (var a : annotations) for (String n : names) if (a.desc.endsWith(n)) return true;
        return false;
    }
}
