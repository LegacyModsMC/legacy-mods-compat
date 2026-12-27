// Hand-written to 1.12.2 semantics (constructor calls verified against the 1.12.2 reference jar).
package legacybridge.v1122.net.minecraft.block.material;

/** Water/lava: liquid, replaceable, destroyed when pushed. */
public class MaterialLiquid extends Material {
    public MaterialLiquid(MapColor color) {
        super(color);
        func_76231_i();
        func_76219_n();
    }
    @Override public boolean func_76224_d() { return true; }
    @Override public boolean func_76230_c() { return false; }
    @Override public boolean func_76220_a() { return false; }
}
