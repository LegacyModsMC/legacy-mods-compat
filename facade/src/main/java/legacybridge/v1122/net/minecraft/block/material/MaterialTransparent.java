// Hand-written to 1.12.2 semantics (constructor calls verified against the 1.12.2 reference jar).
package legacybridge.v1122.net.minecraft.block.material;

/** Air-like: not solid, lets light through, doesn't block movement, replaceable. */
public class MaterialTransparent extends Material {
    public MaterialTransparent(MapColor color) {
        super(color);
        func_76231_i();
    }
    @Override public boolean func_76220_a() { return false; }
    @Override public boolean func_76228_b() { return false; }
    @Override public boolean func_76230_c() { return false; }
}
