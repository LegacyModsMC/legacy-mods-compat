// GENERATED STUB by tools/stubgen from the 1.12.2 API surface used by the target mods.
// Edit freely: stubgen never overwrites an existing file. Unimplemented members call Stub.hit(...).
package legacybridge.v1122.net.minecraft.entity.passive;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class EntitySheep extends legacybridge.v1122.net.minecraft.entity.passive.EntityAnimal implements legacybridge.v1122.net.minecraftforge.common.IShearable {
    public legacybridge.v1122.net.minecraft.item.EnumDyeColor func_175509_cj() {
        legacybridge.facade.Stub.hit("EntitySheep.func_175509_cj()Lnet/minecraft/item/EnumDyeColor;");
        return null;
    }
    public void func_175512_b(legacybridge.v1122.net.minecraft.item.EnumDyeColor p0) {
        legacybridge.facade.Stub.hit("EntitySheep.func_175512_b(Lnet/minecraft/item/EnumDyeColor;)V");
    }
    protected EntitySheep() {}
    // ---- added by tools/stubgen --merge
    /** getDyeRgb, as 1.12.2: white wool a little grey, the others at three quarters of the dye (the Aether's sheepuff) */
    public static float[] func_175513_a(legacybridge.v1122.net.minecraft.item.EnumDyeColor p0) {
        if (p0 == legacybridge.v1122.net.minecraft.item.EnumDyeColor.WHITE) return new float[] {0.9019608F, 0.9019608F, 0.9019608F};
        float[] c = p0.func_193349_f();
        return new float[] {c[0] * 0.75F, c[1] * 0.75F, c[2] * 0.75F};
    }
    // ---- added by tools/stubgen --merge
    public boolean func_70892_o() {
        legacybridge.facade.Stub.hit("EntitySheep.func_70892_o()Z");
        return false;
    }
}
