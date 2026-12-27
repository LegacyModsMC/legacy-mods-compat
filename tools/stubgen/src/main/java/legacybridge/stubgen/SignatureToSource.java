package legacybridge.stubgen;

import org.objectweb.asm.Opcodes;
import org.objectweb.asm.signature.SignatureReader;
import org.objectweb.asm.signature.SignatureVisitor;

import java.util.ArrayList;
import java.util.List;

/**
 * Converts the supertypes in a class generic signature to Java source.
 * Legacy MC types become their relocated facade names and are always raw (stubs declare no type
 * parameters). A type variable is written as "?TV" so callers can detect that it can't be expressed.
 */
final class SignatureToSource {
    private SignatureToSource() {}

    static List<String> supertypes(String classSignature) {
        List<String> out = new ArrayList<>();
        new SignatureReader(classSignature).accept(new SignatureVisitor(Opcodes.ASM9) {
            @Override public SignatureVisitor visitSuperclass() { return typeInto(out); }
            @Override public SignatureVisitor visitInterface() { return typeInto(out); }
        });
        return out;
    }

    private static SignatureVisitor typeInto(List<String> out) {
        StringBuilder sb = new StringBuilder();
        out.add(null);
        int idx = out.size() - 1;
        return new TypeWriter(sb, () -> out.set(idx, sb.toString()));
    }

    /**
     * Writes one type signature as source; calls onEnd when the outermost class type ends.
     * Type arguments of legacy MC types are suppressed (our stubs declare no type parameters).
     */
    private static final class TypeWriter extends SignatureVisitor {
        final StringBuilder sb; final Runnable onEnd;
        final List<Boolean> hasArgs = new ArrayList<>();
        final List<Boolean> isMc = new ArrayList<>();
        int suppress = 0;            // >0 while inside an MC type's (dropped) argument list
        int arrayDims = 0;

        TypeWriter(StringBuilder sb, Runnable onEnd) { super(Opcodes.ASM9); this.sb = sb; this.onEnd = onEnd; }

        private void out(String s) { if (suppress == 0) sb.append(s); }

        @Override public void visitBaseType(char d) { out(switch (d) { case 'Z' -> "boolean"; case 'B' -> "byte"; case 'C' -> "char";
            case 'S' -> "short"; case 'I' -> "int"; case 'J' -> "long"; case 'F' -> "float"; case 'D' -> "double"; default -> "void"; }); }
        @Override public void visitTypeVariable(String name) { out("?TV"); }
        @Override public SignatureVisitor visitArrayType() { if (suppress == 0) arrayDims++; return this; }
        @Override public void visitClassType(String name) {
            out(StubGen.javaType(name));
            hasArgs.add(false); isMc.add(legacybridge.core.remap.LegacyRelocator.isLegacyApi(name));
        }
        @Override public void visitInnerClassType(String name) { out("." + name); }
        @Override public void visitTypeArgument() { if (arg()) out("?"); }
        @Override public SignatureVisitor visitTypeArgument(char wildcard) {
            if (arg()) {
                if (wildcard == EXTENDS) out("? extends "); else if (wildcard == SUPER) out("? super ");
            }
            return this;
        }
        /** Opens/continues the argument list of the innermost class type. Returns false if suppressed. */
        private boolean arg() {
            int i = hasArgs.size() - 1;
            boolean first = !hasArgs.get(i);
            hasArgs.set(i, true);
            if (isMc.get(i)) { if (first) suppress++; return false; }
            out(first ? "<" : ", ");
            return suppress == 0;
        }
        @Override public void visitEnd() {
            int i = hasArgs.size() - 1;
            if (hasArgs.get(i)) { if (isMc.get(i)) suppress--; else out(">"); }
            hasArgs.remove(i); isMc.remove(i);
            if (hasArgs.isEmpty()) { sb.append("[]".repeat(arrayDims)); arrayDims = 0; onEnd.run(); }
        }
    }
}
