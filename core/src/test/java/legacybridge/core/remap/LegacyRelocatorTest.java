package legacybridge.core.remap;

import org.junit.jupiter.api.Test;
import org.objectweb.asm.ClassWriter;
import org.objectweb.asm.MethodVisitor;
import org.objectweb.asm.Type;

import java.lang.classfile.ClassFile;
import java.lang.classfile.ClassModel;
import java.lang.classfile.constantpool.PoolEntry;
import java.lang.classfile.constantpool.StringEntry;
import java.lang.classfile.constantpool.Utf8Entry;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.objectweb.asm.Opcodes.*;

class LegacyRelocatorTest {

    @Test
    void relocatesLegacyApiNamesOnly() {
        assertEquals("legacybridge/v1122/net/minecraft/block/Block", LegacyRelocator.relocate("net/minecraft/block/Block"));
        assertEquals("legacybridge/v1122/net/minecraftforge/fml/common/Mod", LegacyRelocator.relocate("net/minecraftforge/fml/common/Mod"));
        assertEquals("legacybridge/v1122/org/lwjgl/opengl/GL11", LegacyRelocator.relocate("org/lwjgl/opengl/GL11"));
        assertEquals("legacybridge/v1122/paulscode/sound/SoundSystem", LegacyRelocator.relocate("paulscode/sound/SoundSystem"));
        assertEquals("legacybridge/v1122/mezz/jei/api/IModPlugin", LegacyRelocator.relocate("mezz/jei/api/IModPlugin"));
        assertEquals("legacybridge/v1122/mezz/jei/startup/StackHelper", LegacyRelocator.relocate("mezz/jei/startup/StackHelper"));
        // Trove4j is bundled as-is (DECISIONS D4 amendment), so it must NOT be relocated
        assertEquals("gnu/trove/map/TIntObjectMap", LegacyRelocator.relocate("gnu/trove/map/TIntObjectMap"));
        // untouched: JDK, still-shipped libraries, LWJGL3-compatible core, mod code, already relocated
        assertEquals("java/lang/String", LegacyRelocator.relocate("java/lang/String"));
        assertEquals("com/google/common/collect/ImmutableList", LegacyRelocator.relocate("com/google/common/collect/ImmutableList"));
        assertEquals("org/lwjgl/system/MemoryUtil", LegacyRelocator.relocate("org/lwjgl/system/MemoryUtil"));
        assertEquals("ic2/core/IC2", LegacyRelocator.relocate("ic2/core/IC2"));
        assertEquals("legacybridge/v1122/net/minecraft/block/Block", LegacyRelocator.relocate("legacybridge/v1122/net/minecraft/block/Block"));
        // look-alike prefix that is NOT the legacy package
        assertEquals("net/minecraftx/Foo", LegacyRelocator.relocate("net/minecraftx/Foo"));
    }

    @Test
    void relocatesOnlyStringsThatAreClassNames() {
        assertEquals("legacybridge.v1122.net.minecraft.client.Minecraft", LegacyRelocator.relocateClassNameString("net.minecraft.client.Minecraft"));
        assertEquals("legacybridge/v1122/net/minecraft/item/Item", LegacyRelocator.relocateClassNameString("net/minecraft/item/Item"));
        assertEquals("minecraft:stone", LegacyRelocator.relocateClassNameString("minecraft:stone"));
        assertEquals("net.minecraft is great", LegacyRelocator.relocateClassNameString("net.minecraft is great"));
        assertEquals("func_149663_c", LegacyRelocator.relocateClassNameString("func_149663_c"));
        assertEquals("ic2.core.IC2", LegacyRelocator.relocateClassNameString("ic2.core.IC2"));
        assertEquals("()Llegacybridge/v1122/net/minecraftforge/client/model/ModelLoader;", LegacyRelocator.relocateClassNameString("()Lnet/minecraftforge/client/model/ModelLoader;"));
        assertEquals("(Love;", LegacyRelocator.relocateClassNameString("(Love;"));
    }

    /** A synthetic legacy class touching the legacy API in every structural position we care about. */
    static byte[] syntheticLegacyBlock() {
        ClassWriter cw = new ClassWriter(ClassWriter.COMPUTE_FRAMES | ClassWriter.COMPUTE_MAXS) {
            @Override protected String getCommonSuperClass(String a, String b) { return "java/lang/Object"; }
        };
        cw.visit(V1_8, ACC_PUBLIC, "test/MyBlock", null, "net/minecraft/block/Block",
                new String[]{"net/minecraftforge/common/IPlantable"});
        cw.visitAnnotation("Lnet/minecraftforge/fml/relauncher/SideOnly;", true).visitEnd();
        cw.visitField(ACC_PRIVATE, "pos", "Lnet/minecraft/util/math/BlockPos;", null, null).visitEnd();
        MethodVisitor mv = cw.visitMethod(ACC_PUBLIC, "go", "(Lnet/minecraft/world/World;)Lnet/minecraft/item/Item;", null, null);
        mv.visitCode();
        mv.visitVarInsn(ALOAD, 0);
        mv.visitLdcInsn("tile.example");
        mv.visitMethodInsn(INVOKEVIRTUAL, "test/MyBlock", "func_149663_c", "(Ljava/lang/String;)Lnet/minecraft/block/Block;", false);
        mv.visitInsn(POP);
        mv.visitLdcInsn(Type.getObjectType("net/minecraft/init/Blocks"));
        mv.visitInsn(POP);
        mv.visitLdcInsn("net.minecraft.client.Minecraft");
        mv.visitMethodInsn(INVOKESTATIC, "java/lang/Class", "forName", "(Ljava/lang/String;)Ljava/lang/Class;", false);
        mv.visitInsn(POP);
        mv.visitFieldInsn(GETSTATIC, "net/minecraft/init/Items", "field_151055_y", "Lnet/minecraft/item/Item;");
        mv.visitInsn(ARETURN);
        mv.visitMaxs(0, 0);
        mv.visitEnd();
        cw.visitEnd();
        return cw.toByteArray();
    }

    @Test
    void leftoverDetectorCatchesUnrelocatedClass() {
        // guards against the jar integration test passing vacuously
        List<String> left = leftoverLegacyReferences(syntheticLegacyBlock());
        assertTrue(left.contains("net/minecraft/block/Block"), left.toString());
        assertTrue(left.contains("Lnet/minecraft/util/math/BlockPos;"), left.toString());
    }

    @Test
    void transformRelocatesEveryPosition() {
        byte[] out = LegacyRelocator.transform(syntheticLegacyBlock());
        ClassModel cm = ClassFile.of().parse(out);
        assertEquals("test/MyBlock", cm.thisClass().asInternalName(), "mod class names are never renamed");
        assertEquals("legacybridge/v1122/net/minecraft/block/Block", cm.superclass().orElseThrow().asInternalName());
        assertEquals("legacybridge/v1122/net/minecraftforge/common/IPlantable", cm.interfaces().getFirst().asInternalName());
        assertEquals(List.of(), leftoverLegacyReferences(out));
        // SRG member names survive untouched
        assertTrue(poolStrings(out).contains("func_149663_c"));
        assertTrue(poolStrings(out).contains("field_151055_y"));
        // non-class string constants survive untouched
        assertTrue(poolStrings(out).contains("tile.example"));
        assertTrue(poolStrings(out).contains("legacybridge.v1122.net.minecraft.client.Minecraft"));
    }

    @Test
    void inPlaceTreeTransformMatchesByteTransform() {
        org.objectweb.asm.tree.ClassNode node = new org.objectweb.asm.tree.ClassNode();
        new org.objectweb.asm.ClassReader(syntheticLegacyBlock()).accept(node, 0);
        LegacyRelocator.transformInPlace(node);
        ClassWriter cw = new ClassWriter(0);
        node.accept(cw);
        assertArrayEquals(LegacyRelocator.transform(syntheticLegacyBlock()), cw.toByteArray());
    }

    @Test
    void transformIsIdempotent() {
        byte[] once = LegacyRelocator.transform(syntheticLegacyBlock());
        byte[] twice = LegacyRelocator.transform(once);
        assertArrayEquals(once, twice);
    }

    // ---- helpers shared with the jar integration test

    static List<String> poolStrings(byte[] classBytes) {
        List<String> out = new ArrayList<>();
        for (PoolEntry e : ClassFile.of().parse(classBytes).constantPool()) {
            if (e instanceof Utf8Entry u) out.add(u.stringValue());
            else if (e instanceof StringEntry s) out.add(s.stringValue());
        }
        return out;
    }

    /** Constant-pool strings that still name legacy API in slash form outside the facade root. */
    static List<String> leftoverLegacyReferences(byte[] classBytes) {
        List<String> bad = new ArrayList<>();
        for (String s : poolStrings(classBytes)) {
            for (String p : LegacyRelocator.RELOCATED_PREFIXES) {
                int i = s.indexOf(p);
                while (i >= 0) {
                    boolean relocated = i >= LegacyRelocator.FACADE_ROOT.length()
                            && s.startsWith(LegacyRelocator.FACADE_ROOT, i - LegacyRelocator.FACADE_ROOT.length());
                    // must be the start of a name: start of string or after 'L', '(' , ';', '<', '[' etc.
                    boolean nameStart = i == 0 || !Character.isJavaIdentifierPart(s.charAt(i - 1)) || s.charAt(i - 1) == 'L';
                    if (!relocated && nameStart) { bad.add(s); break; }
                    i = s.indexOf(p, i + 1);
                }
            }
        }
        return bad;
    }

    /** FMLAT: what a mod's file names is opened in the facade's class, the rest stays. */
    @Test
    void accessTransformersOpenTheFacade() {
        var at = new AccessTransforms();
        at.add("# comment\npublic net.minecraft.a.B func_1_a(Lnet/minecraft/a/C;)V # open\npublic-f net.minecraft.a.B field_1_b\n");
        var node = new org.objectweb.asm.tree.ClassNode();
        node.name = "legacybridge/v1122/net/minecraft/a/B";
        int hidden = org.objectweb.asm.Opcodes.ACC_PRIVATE | org.objectweb.asm.Opcodes.ACC_FINAL;
        node.visitMethod(hidden, "func_1_a", "(Llegacybridge/v1122/net/minecraft/a/C;)V", null, null);
        node.visitMethod(hidden, "func_2_a", "()V", null, null);
        node.visitField(hidden, "field_1_b", "I", null, null);
        assertTrue(at.handles(node.name));
        at.apply(node);
        assertEquals(org.objectweb.asm.Opcodes.ACC_PUBLIC | org.objectweb.asm.Opcodes.ACC_FINAL, node.methods.get(0).access);
        assertEquals(hidden, node.methods.get(1).access);
        assertEquals(org.objectweb.asm.Opcodes.ACC_PUBLIC, node.fields.get(0).access);
    }
}
