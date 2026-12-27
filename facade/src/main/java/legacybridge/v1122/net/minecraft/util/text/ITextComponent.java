// GENERATED STUB by tools/stubgen from the 1.12.2 API surface used by the target mods.
// Edit freely: stubgen never overwrites an existing file. Unimplemented members call Stub.hit(...).
package legacybridge.v1122.net.minecraft.util.text;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public interface ITextComponent extends java.lang.Iterable<legacybridge.v1122.net.minecraft.util.text.ITextComponent> {
    /** setStyle */
    legacybridge.v1122.net.minecraft.util.text.ITextComponent func_150255_a(legacybridge.v1122.net.minecraft.util.text.Style style);
    /** getUnformattedText: the plain text */
    java.lang.String func_150260_c();
    /** getFormattedText: with 1.12.2 formatting codes */
    java.lang.String func_150254_d();
    // ---- added by tools/stubgen --merge
    default legacybridge.v1122.net.minecraft.util.text.ITextComponent func_150257_a(legacybridge.v1122.net.minecraft.util.text.ITextComponent p0) {
        legacybridge.facade.Stub.hit("ITextComponent.func_150257_a(Lnet/minecraft/util/text/ITextComponent;)Lnet/minecraft/util/text/ITextComponent;");
        return this;
    }
    // ---- added by tools/stubgen --merge
    default legacybridge.v1122.net.minecraft.util.text.Style func_150256_b() {
        legacybridge.facade.Stub.hit("ITextComponent.func_150256_b()Lnet/minecraft/util/text/Style;");
        return null;
    }
}
