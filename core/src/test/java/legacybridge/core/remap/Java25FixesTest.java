package legacybridge.core.remap;

import org.junit.jupiter.api.Test;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.tree.ClassNode;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.zip.ZipFile;

import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

/** K1 against the real jars (skipped if they're absent). */
class Java25FixesTest {
    private static ClassNode relocated(String jar, String entry) throws Exception {
        Path p = Path.of(System.getProperty("legacybridge.modsDir", "."), jar);
        assumeTrue(Files.exists(p), "no " + jar);
        try (ZipFile z = new ZipFile(p.toFile())) {
            ClassNode n = new ClassNode();
            new ClassReader(LegacyRelocator.transform(z.getInputStream(z.getEntry(entry)).readAllBytes())).accept(n, 0);
            return n;
        }
    }

    @Test
    void ic2KeysArrayIsNoLongerFinal() throws Exception {
        ClassNode key = relocated("industrialcraft-2-2.8.222-ex112.jar", "ic2/core/util/Keyboard$Key.class");
        var keys = key.fields.stream().filter(f -> f.name.equals("keys")).findFirst().orElseThrow();
        assertEquals(0, keys.access & Opcodes.ACC_FINAL);
        assertNotEquals(0, keys.access & Opcodes.ACC_STATIC);
    }

    @Test
    void objectHolderFieldsAreWritable() throws Exception { // BuildCraft's chipset recipes read BCItems.Silicon.REDSTONE_CHIPSET
        ClassNode silicon = relocated("buildcraft-all-8.0.0.jar", "buildcraft/api/BCItems$Silicon.class");
        var chipset = silicon.fields.stream().filter(f -> f.name.equals("REDSTONE_CHIPSET")).findFirst().orElseThrow();
        assertEquals(0, chipset.access & Opcodes.ACC_FINAL);
    }

    @Test
    void legacyEnumValuesArrayIsWritable() throws Exception { // EnumHelper.addEnum appends GraviSuite's fly key to it
        ClassNode key = relocated("industrialcraft-2-2.8.222-ex112.jar", "ic2/core/util/Keyboard$Key.class");
        var values = key.fields.stream().filter(f -> f.desc.equals("[L" + key.name + ";") && (f.access & Opcodes.ACC_SYNTHETIC) != 0).findFirst().orElseThrow();
        assertEquals(0, values.access & Opcodes.ACC_FINAL);
    }

    @Test
    void onlyWritableStaticsLoseFinal() {
        int sf = Opcodes.ACC_STATIC | Opcodes.ACC_FINAL;
        for (String kind : new String[] {"class", "interface", "config"}) {
            ClassNode n = new ClassNode();
            n.name = "some/LegacyClass";
            if (kind.equals("interface")) n.access = Opcodes.ACC_INTERFACE;
            if (kind.equals("config")) n.visibleAnnotations = java.util.List.of(new org.objectweb.asm.tree.AnnotationNode("Llegacybridge/v1122/net/minecraftforge/common/config/Config;"));
            n.fields.add(new org.objectweb.asm.tree.FieldNode(sf, "list", "Ljava/util/List;", null, null));
            n.fields.add(new org.objectweb.asm.tree.FieldNode(sf, "constant", "I", null, 5));
            n.fields.add(new org.objectweb.asm.tree.FieldNode(sf | Opcodes.ACC_ENUM, "ONE", "Lsome/LegacyClass;", null, null));
            n.fields.add(new org.objectweb.asm.tree.FieldNode(Opcodes.ACC_FINAL, "own", "I", null, null));
            Java25Fixes.apply(n);
            var open = n.fields.stream().filter(f -> (f.access & Opcodes.ACC_FINAL) == 0).map(f -> f.name).toList();
            assertEquals(kind.equals("class") ? java.util.List.of("list") : java.util.List.of(), open, kind);
        }
    }

    @Test
    void fieldLookupsGoThroughTheFacade() throws Exception { // CodeChickenLib and IC2 (for GraviSuite) unlock final fields with Field's hidden "modifiers"
        for (String[] c : new String[][] {{"CodeChickenLib-1.12.2-3.2.3.358-universal.jar", "codechicken/lib/reflect/ReflectionManager.class"}, {"industrialcraft-2-2.8.222-ex112.jar", "ic2/core/util/ReflectionUtil.class"}}) {
            int viaFacade = 0;
            for (var m : relocated(c[0], c[1]).methods)
                for (var i : m.instructions)
                    if (i instanceof org.objectweb.asm.tree.MethodInsnNode call && call.name.equals("getDeclaredField")) { assertEquals("legacybridge/facade/Compat", call.owner); viaFacade++; }
            assertTrue(viaFacade > 0, c[1]);
        }
    }

    @Test
    void gameProfilesMayLackANameOrId() {
        ClassNode n = new ClassNode();
        n.name = "some/LegacyClass";
        var m = new org.objectweb.asm.tree.MethodNode(Opcodes.ACC_PUBLIC, "f", "(Lcom/mojang/authlib/GameProfile;)Ljava/lang/String;", null, null);
        m.instructions.add(new org.objectweb.asm.tree.MethodInsnNode(Opcodes.INVOKEVIRTUAL, "com/mojang/authlib/GameProfile", "getName", "()Ljava/lang/String;", false));
        m.instructions.add(new org.objectweb.asm.tree.MethodInsnNode(Opcodes.INVOKEVIRTUAL, "other/Owner", "getName", "()Ljava/lang/String;", false));
        m.instructions.add(new org.objectweb.asm.tree.MethodInsnNode(Opcodes.INVOKESPECIAL, "com/mojang/authlib/GameProfile", "<init>", "(Ljava/util/UUID;Ljava/lang/String;)V", false));
        n.methods.add(m);
        Java25Fixes.apply(n);
        var calls = new java.util.ArrayList<String>();
        for (var i : m.instructions) if (i instanceof org.objectweb.asm.tree.MethodInsnNode c) calls.add(c.owner + "." + c.name);
        assertEquals(java.util.List.of("legacybridge/facade/Compat.gameProfileName", "other/Owner.getName", "legacybridge/facade/Compat.someName", "legacybridge/facade/Compat.someId", "com/mojang/authlib/GameProfile.<init>"), calls);
    }

    @Test
    void portalScanAndTeleportGoThroughTheFacade() throws Exception {
        ClassNode portal = relocated("iChunUtil-1.12.2-7.2.2.jar", "me/ichun/mods/ichunutil/common/module/worldportals/common/portal/WorldPortal.class");
        var calls = new java.util.ArrayList<String>();
        for (var m : portal.methods)
            for (var i : m.instructions)
                if (i instanceof org.objectweb.asm.tree.MethodInsnNode c && c.owner.equals("legacybridge/facade/Compat")) calls.add(m.name + ">" + c.name);
        assertEquals(java.util.List.of("updateWorldPortal>portalEntities", "handleSpecialEntities>portalTeleported"), calls);
    }

    @Test
    void onlyTheThaumometersScanGoesThroughTheFacade() throws Exception {
        ClassNode utils = relocated("Thaumcraft-1.12.2-6.1.BETA26.jar", "thaumcraft/common/lib/utils/EntityUtils.class");
        var calls = new java.util.ArrayList<String>();
        for (var m : utils.methods)
            for (var i : m.instructions)
                if (i instanceof org.objectweb.asm.tree.MethodInsnNode c && c.owner.equals("legacybridge/facade/Compat")) calls.add(m.name + ">" + c.name + c.desc);
        assertEquals(java.util.List.of("getPointedEntity>scanTargets(Llegacybridge/v1122/net/minecraft/world/World;Llegacybridge/v1122/net/minecraft/entity/Entity;Llegacybridge/v1122/net/minecraft/util/math/AxisAlignedBB;)Ljava/util/List;"), calls);
    }

    @Test
    void resourceLookupsGoThroughTheFacade() throws Exception {
        ClassNode audio = relocated("industrialcraft-2-2.8.222-ex112.jar", "ic2/core/audio/AudioManagerClient.class");
        var m = audio.methods.stream().filter(x -> x.name.equals("getSourceURL")).findFirst().orElseThrow();
        int direct = 0, viaFacade = 0;
        for (var insn : m.instructions)
            if (insn instanceof org.objectweb.asm.tree.MethodInsnNode call && call.name.equals("getResource")) {
                if (call.owner.equals("legacybridge/facade/Compat") && call.desc.equals("(Ljava/lang/ClassLoader;Ljava/lang/String;)Ljava/net/URL;")) viaFacade++;
                else direct++;
            }
        assertEquals(0, direct);
        assertTrue(viaFacade > 0);
    }

    /** Forge gave every event class an empty constructor; a class that is no event stays as it is. */
    @Test
    void eventsGetForgesConstructor() {
        LegacyRelocator.PARENTS.put("a/BaseEvent", "net/minecraftforge/fml/common/eventhandler/Event");
        for (String parent : new String[] {"a/BaseEvent", "net/minecraftforge/event/entity/EntityEvent", "a/Other"}) {
            ClassNode n = new ClassNode();
            n.visit(Opcodes.V1_8, Opcodes.ACC_PUBLIC, "a/Mine", null, parent, null);
            n.visitMethod(Opcodes.ACC_PUBLIC, "<init>", "(I)V", null, null);
            LegacyRelocator.transformInPlace(n);
            assertEquals(!parent.equals("a/Other"), n.methods.stream().anyMatch(m -> m.name.equals("<init>") && m.desc.equals("()V")), parent);
        }
    }
}
