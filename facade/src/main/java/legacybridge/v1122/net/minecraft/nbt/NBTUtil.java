// GENERATED STUB by tools/stubgen from the 1.12.2 API surface used by the target mods.
// Edit freely: stubgen never overwrites an existing file. Unimplemented members call Stub.hit(...).
package legacybridge.v1122.net.minecraft.nbt;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class NBTUtil {
    /** readGameProfileFromNBT: "Name" and "Id" (IC2's owned blocks). shortcut: a missing id becomes the nil UUID (today's profiles need one); profile properties aren't read. */
    public static com.mojang.authlib.GameProfile func_152459_a(legacybridge.v1122.net.minecraft.nbt.NBTTagCompound tag) {
        String name = tag.func_150297_b("Name", 8) ? tag.func_74779_i("Name") : null;
        java.util.UUID id = null;
        if (tag.func_150297_b("Id", 8)) { try { id = java.util.UUID.fromString(tag.func_74779_i("Id")); } catch (IllegalArgumentException ignored) { } }
        if (name == null && id == null) return null;
        return new com.mojang.authlib.GameProfile(id == null ? new java.util.UUID(0, 0) : id, name == null ? "" : name);
    }
    /** writeGameProfile: "Name" and "Id" */
    public static legacybridge.v1122.net.minecraft.nbt.NBTTagCompound func_180708_a(legacybridge.v1122.net.minecraft.nbt.NBTTagCompound tag, com.mojang.authlib.GameProfile profile) {
        if (profile.name() != null && !profile.name().isEmpty()) tag.func_74778_a("Name", profile.name());
        if (profile.id() != null) tag.func_74778_a("Id", profile.id().toString());
        return tag;
    }
    protected NBTUtil() {}
    /** createUUIDTag */
    public static legacybridge.v1122.net.minecraft.nbt.NBTTagCompound func_186862_a(java.util.UUID p0) {
        var tag = new NBTTagCompound();
        tag.func_74772_a("M", p0.getMostSignificantBits());
        tag.func_74772_a("L", p0.getLeastSignificantBits());
        return tag;
    }
    /** getUUIDFromTag */
    public static java.util.UUID func_186860_b(legacybridge.v1122.net.minecraft.nbt.NBTTagCompound p0) { return new java.util.UUID(p0.func_74763_f("M"), p0.func_74763_f("L")); }
    /** getPosFromTag: X, Y, Z */
    public static legacybridge.v1122.net.minecraft.util.math.BlockPos func_186861_c(legacybridge.v1122.net.minecraft.nbt.NBTTagCompound tag) {
        return new legacybridge.v1122.net.minecraft.util.math.BlockPos(tag.func_74762_e("X"), tag.func_74762_e("Y"), tag.func_74762_e("Z"));
    }
    /** createPosTag: X, Y, Z (BuildCraft's pump and mining well save their target with it) */
    public static legacybridge.v1122.net.minecraft.nbt.NBTTagCompound func_186859_a(legacybridge.v1122.net.minecraft.util.math.BlockPos pos) {
        var tag = new NBTTagCompound();
        tag.func_74768_a("X", pos.func_177958_n());
        tag.func_74768_a("Y", pos.func_177956_o());
        tag.func_74768_a("Z", pos.func_177952_p());
        return tag;
    }
    /** readBlockState: the block by "Name", with each "Properties" value it knows; air for an unknown block */
    public static legacybridge.v1122.net.minecraft.block.state.IBlockState func_190008_d(NBTTagCompound tag) {
        if (!tag.func_150297_b("Name", 8)) return legacybridge.v1122.net.minecraft.init.Blocks.field_150350_a.func_176223_P();
        var block = (legacybridge.v1122.net.minecraft.block.Block) legacybridge.v1122.net.minecraftforge.fml.common.registry.ForgeRegistries.BLOCKS.getValue(new legacybridge.v1122.net.minecraft.util.ResourceLocation(tag.func_74779_i("Name")));
        if (block == null) return legacybridge.v1122.net.minecraft.init.Blocks.field_150350_a.func_176223_P();
        var state = block.func_176223_P();
        if (!tag.func_150297_b("Properties", 10)) return state;
        NBTTagCompound props = tag.func_74775_l("Properties");
        for (Object o : block.func_176194_O().func_177623_d()) {
            var p = (legacybridge.v1122.net.minecraft.block.properties.IProperty) o;
            if (!props.func_74764_b(p.func_177701_a())) continue;
            String want = props.func_74779_i(p.func_177701_a());
            for (Object v : p.func_177700_c()) if (p.func_177702_a((Comparable) v).equals(want)) { state = state.func_177226_a(p, (Comparable) v); break; }
        }
        return state;
    }
    /** writeBlockState: the block's registry name and its property values by name */
    public static NBTTagCompound func_190009_a(NBTTagCompound tag, legacybridge.v1122.net.minecraft.block.state.IBlockState state) {
        tag.func_74778_a("Name", String.valueOf(state.func_177230_c().getRegistryName()));
        var values = state.func_177228_b();
        if (!values.isEmpty()) {
            NBTTagCompound props = new NBTTagCompound();
            for (Object e : values.entrySet()) {
                var en = (java.util.Map.Entry) e;
                var p = (legacybridge.v1122.net.minecraft.block.properties.IProperty) en.getKey();
                props.func_74778_a(p.func_177701_a(), p.func_177702_a((Comparable) en.getValue()));
            }
            tag.func_74782_a("Properties", props);
        }
        return tag;
    }
}
