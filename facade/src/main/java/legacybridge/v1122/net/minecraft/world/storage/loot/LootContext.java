// GENERATED STUB by tools/stubgen from the 1.12.2 API surface used by the target mods.
// Edit freely: stubgen never overwrites an existing file. Unimplemented members call Stub.hit(...).
package legacybridge.v1122.net.minecraft.world.storage.loot;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class LootContext {
    protected LootContext() {}

    /** shortcut: the killer and luck aren't kept (luck only shifts weights of entries with a quality) */
    public static class Builder {
        public Builder(legacybridge.v1122.net.minecraft.world.WorldServer p0) {}
        public legacybridge.v1122.net.minecraft.world.storage.loot.LootContext.Builder func_186469_a(float p0) { return this; }
        public legacybridge.v1122.net.minecraft.world.storage.loot.LootContext.Builder func_186470_a(legacybridge.v1122.net.minecraft.entity.player.EntityPlayer p0) { return this; }
        public legacybridge.v1122.net.minecraft.world.storage.loot.LootContext func_186471_a() { return new LootContext(); }
        protected Builder() {}
    }
}
