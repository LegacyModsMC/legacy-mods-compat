package legacybridge.v1122.net.minecraft.tileentity;

import legacybridge.v1122.net.minecraft.util.ResourceLocation;

public abstract class TileEntityLockableLoot extends TileEntityLockable implements legacybridge.v1122.net.minecraft.world.storage.loot.ILootContainer {
    public TileEntityLockableLoot() {}
    protected String field_190577_o; // customName
    /** setCustomName */
    public void func_190575_a(String p0) { field_190577_o = p0; }
    /** setLootTable */
    public void func_189404_a(ResourceLocation p0, long p1) { field_184284_m = p0; field_184285_n = p1; }
    /** checkLootAndRead: an unopened chest keeps its table name, not items */
    protected boolean func_184283_b(legacybridge.v1122.net.minecraft.nbt.NBTTagCompound tag) {
        if (!tag.func_150297_b("LootTable", 8)) return false;
        field_184284_m = new ResourceLocation(tag.func_74779_i("LootTable"));
        field_184285_n = tag.func_74763_f("LootTableSeed");
        return true;
    }
    /** checkLootAndWrite */
    protected boolean func_184282_c(legacybridge.v1122.net.minecraft.nbt.NBTTagCompound tag) {
        if (field_184284_m == null) return false;
        tag.func_74778_a("LootTable", field_184284_m.toString());
        if (field_184285_n != 0L) tag.func_74772_a("LootTableSeed", field_184285_n);
        return true;
    }
    public ResourceLocation field_184284_m;
    public long field_184285_n;
    /** fillWithLoot, on the first look inside (server) */
    public void func_184281_d(legacybridge.v1122.net.minecraft.entity.player.EntityPlayer p0) {
        if (field_184284_m == null || field_145850_b == null || field_145850_b.field_72995_K) return;
        var table = field_145850_b.func_184146_ak().func_186521_a(field_184284_m);
        field_184284_m = null;
        table.func_186460_a(this, field_184285_n == 0L ? new java.util.Random() : new java.util.Random(field_184285_n), null);
    }
}
