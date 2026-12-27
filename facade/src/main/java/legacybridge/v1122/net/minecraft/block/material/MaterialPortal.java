// Hand-written to 1.12.2 semantics (constructor calls verified against the 1.12.2 reference jar).
package legacybridge.v1122.net.minecraft.block.material;

/** Portals: not solid, no light blocking, no movement blocking. */
public class MaterialPortal extends Material {
    public MaterialPortal(MapColor color) {
        super(color);

    }
    @Override public boolean func_76220_a() { return false; }
    @Override public boolean func_76228_b() { return false; }
    @Override public boolean func_76230_c() { return false; }
}
