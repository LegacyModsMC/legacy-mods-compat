// GENERATED STUB by tools/stubgen from the 1.12.2 API surface used by the target mods.
// Edit freely: stubgen never overwrites an existing file. Unimplemented members call Stub.hit(...).
package legacybridge.v1122.net.minecraft.entity.passive;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class EntitySheep extends legacybridge.v1122.net.minecraft.entity.passive.EntityAnimal implements legacybridge.v1122.net.minecraftforge.common.IShearable {
    /** getFleeceColor */
    public legacybridge.v1122.net.minecraft.item.EnumDyeColor func_175509_cj() { return legacybridge.v1122.net.minecraft.item.EnumDyeColor.func_176764_b((Byte) field_70180_af.func_187225_a(field_184774_bv) & 15); }
    /** setFleeceColor. shortcut: a sheep of the game that a mod spawns doesn't take it over */
    public void func_175512_b(legacybridge.v1122.net.minecraft.item.EnumDyeColor p0) { field_70180_af.func_187227_b(field_184774_bv, (byte) ((Byte) field_70180_af.func_187225_a(field_184774_bv) & 240 | p0.func_176765_a() & 15)); }
    public EntitySheep(legacybridge.v1122.net.minecraft.world.World p0) {
        super(p0);
        func_70105_a(0.9F, 1.3F);
    }
    private static final legacybridge.v1122.net.minecraft.network.datasync.DataParameter field_184774_bv = legacybridge.v1122.net.minecraft.network.datasync.EntityDataManager.func_187226_a(EntitySheep.class, legacybridge.v1122.net.minecraft.network.datasync.DataSerializers.field_187191_a); // DYE_COLOR, and 16 when shorn
    @Override protected void func_70088_a() { super.func_70088_a(); field_70180_af.func_187214_a(field_184774_bv, (byte) 0); }
    protected EntitySheep() {}
    // ---- added by tools/stubgen --merge
    /** getDyeRgb, as 1.12.2: white wool a little grey, the others at three quarters of the dye (the Aether's sheepuff) */
    public static float[] func_175513_a(legacybridge.v1122.net.minecraft.item.EnumDyeColor p0) {
        if (p0 == legacybridge.v1122.net.minecraft.item.EnumDyeColor.WHITE) return new float[] {0.9019608F, 0.9019608F, 0.9019608F};
        float[] c = p0.func_193349_f();
        return new float[] {c[0] * 0.75F, c[1] * 0.75F, c[2] * 0.75F};
    }
    // ---- added by tools/stubgen --merge
    /** getSheared */
    public boolean func_70892_o() { return ((Byte) field_70180_af.func_187225_a(field_184774_bv) & 16) != 0; }
}
