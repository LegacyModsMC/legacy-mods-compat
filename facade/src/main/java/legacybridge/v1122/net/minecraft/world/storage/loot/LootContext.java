package legacybridge.v1122.net.minecraft.world.storage.loot;

public class LootContext {
    protected LootContext() {}

    /** shortcut: the killer and luck aren't kept (luck only shifts weights of entries with a quality) */
    public static class Builder {
        public Builder(legacybridge.v1122.net.minecraft.world.WorldServer p0) {}
        public LootContext.Builder func_186469_a(float p0) { return this; }
        public LootContext.Builder func_186470_a(legacybridge.v1122.net.minecraft.entity.player.EntityPlayer p0) { return this; }
        public LootContext func_186471_a() { return new LootContext(); }
        protected Builder() {}
    }
}
