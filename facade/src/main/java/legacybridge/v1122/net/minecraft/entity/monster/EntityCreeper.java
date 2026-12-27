// GENERATED STUB by tools/stubgen from the 1.12.2 API surface used by the target mods.
// Edit freely: stubgen never overwrites an existing file. Unimplemented members call Stub.hit(...).
package legacybridge.v1122.net.minecraft.entity.monster;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class EntityCreeper extends legacybridge.v1122.net.minecraft.entity.monster.EntityMob {
    protected EntityCreeper() {}
    public EntityCreeper(legacybridge.v1122.net.minecraft.world.World world) { super(world); }
    public boolean legacyBridgePowered;
    /** writeEntityToNBT: charged, as 1.12.2 (Thaumcraft tells a charged creeper by it) */
    @Override protected void func_70014_b(legacybridge.v1122.net.minecraft.nbt.NBTTagCompound nbt) { super.func_70014_b(nbt); if (legacyBridgePowered) nbt.func_74757_a("powered", true); }
    // ---- added by tools/stubgen --merge
    public void func_70829_a(int p0) {
        legacybridge.facade.Stub.hit("EntityCreeper.func_70829_a(I)V");
    }
}
