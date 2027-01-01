package legacybridge.v1122.net.minecraft.client.multiplayer;

public class PlayerControllerMP {
    public float field_78770_f; // curBlockDamageMP: GraviSuite finds it by reflection
    /** getIsHittingBlock */
    public boolean func_181040_m() { return field_78778_j; }
    protected PlayerControllerMP() {}
    public legacybridge.v1122.net.minecraft.util.math.BlockPos field_178895_c;
    public boolean field_78778_j;
    /** getBlockReachDistance */
    public float func_78757_d() {
        var p = legacybridge.v1122.net.minecraft.client.Minecraft.func_71410_x().field_71439_g;
        return p != null && p.func_184812_l_() ? 5.0F : 4.5F;
    }
    /** sendEnchantPacket: a window's button, for its container on the server (enchantItem) */
    public void func_78756_a(int p0, int p1) { legacybridge.facade.backend.Backend.Holder.get().clickWindowButton(p1); }
    public void func_78767_c() {
        // syncCurrentPlayItem: 26.3 sends the held slot itself
    }
    /** shouldDrawHUD: survival or adventure */
    public boolean func_78755_b() {
        var p = legacybridge.v1122.net.minecraft.client.Minecraft.func_71410_x().field_71439_g;
        return p != null && !p.func_184812_l_() && !p.func_175149_v();
    }
    /** windowClick. shortcut: the answer (1.12.2: the slot's stack) is empty */
    public legacybridge.v1122.net.minecraft.item.ItemStack func_187098_a(int window, int slot, int button, legacybridge.v1122.net.minecraft.inventory.ClickType type, legacybridge.v1122.net.minecraft.entity.player.EntityPlayer player) {
        legacybridge.facade.backend.Backend.Holder.get().clickWindowSlot(slot, button, type.name());
        return legacybridge.v1122.net.minecraft.item.ItemStack.field_190927_a;
    }
}
