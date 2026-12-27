package legacybridge.core.remap;

import org.junit.jupiter.api.Test;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.LdcInsnNode;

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
    void graviSuiteNoLongerTouchesFieldModifiers() throws Exception {
        ClassNode gk = relocated("Gravitation Suite-3.1.1.jar", "com/chocohead/gravisuite/GraviKeys$GraviKey.class");
        var m = gk.methods.stream().filter(x -> x.name.equals("getKeysField")).findFirst().orElseThrow();
        boolean mentionsModifiers = false;
        for (var insn : m.instructions) if (insn instanceof LdcInsnNode l && "modifiers".equals(l.cst)) mentionsModifiers = true;
        assertFalse(mentionsModifiers);
        assertTrue(m.tryCatchBlocks.isEmpty());
    }

    @Test
    void gameProfileGettersBecomeRecordAccessors() {
        ClassNode n = new ClassNode();
        n.name = "some/LegacyClass";
        var m = new org.objectweb.asm.tree.MethodNode(Opcodes.ACC_PUBLIC, "f", "(Lcom/mojang/authlib/GameProfile;)Ljava/lang/String;", null, null);
        m.instructions.add(new org.objectweb.asm.tree.MethodInsnNode(Opcodes.INVOKEVIRTUAL, "com/mojang/authlib/GameProfile", "getName", "()Ljava/lang/String;", false));
        m.instructions.add(new org.objectweb.asm.tree.MethodInsnNode(Opcodes.INVOKEVIRTUAL, "other/Owner", "getName", "()Ljava/lang/String;", false));
        n.methods.add(m);
        Java25Fixes.apply(n);
        var calls = new java.util.ArrayList<String>();
        for (var i : m.instructions) if (i instanceof org.objectweb.asm.tree.MethodInsnNode c) calls.add(c.owner + "." + c.name);
        assertEquals(java.util.List.of("com/mojang/authlib/GameProfile.name", "other/Owner.getName"), calls);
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
}
