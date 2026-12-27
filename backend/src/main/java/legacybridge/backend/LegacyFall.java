package legacybridge.backend;

import legacybridge.v1122.net.minecraftforge.common.ForgeHooks;
import legacybridge.v1122.net.minecraftforge.event.entity.living.LivingFallEvent;
import net.minecraft.server.level.ServerLevel;

/** NeoForge's fall event told to legacy mods as Forge 1.12.2's: IC2's quantum boots cancel it (and pay energy), ProjectE's gem armour reads it. */
final class LegacyFall {
    private LegacyFall() {}

    static void onFall(net.neoforged.neoforge.event.entity.living.LivingFallEvent e) {
        if (!(e.getEntity().level() instanceof ServerLevel)) return;
        if (!(LegacyDamage.legacy(e.getEntity()) instanceof legacybridge.v1122.net.minecraft.entity.EntityLivingBase living)) return;
        var legacy = new LivingFallEvent(living, (float) e.getDistance(), e.getDamageMultiplier());
        var inv = living instanceof legacybridge.v1122.net.minecraft.entity.player.EntityPlayer ep ? ep.field_71071_by.field_70460_b : null;
        var before = new legacybridge.v1122.net.minecraft.item.ItemStack[4];
        if (inv != null) for (int i = 0; i < 4; i++) before[i] = ((legacybridge.v1122.net.minecraft.item.ItemStack) inv.get(i)).func_77946_l();
        ForgeHooks.legacyBridgePost(legacy);
        if (inv != null && e.getEntity() instanceof net.minecraft.world.entity.player.Player p) // quantum boots pay energy from the worn stack
            for (int i = 0; i < 4; i++) LegacyPlayerTick.back(p.getItemBySlot(LegacyPlayerTick.WORN[i]), before[i], (legacybridge.v1122.net.minecraft.item.ItemStack) inv.get(i));
        e.setDistance(legacy.getDistance());
        e.setDamageMultiplier(legacy.getDamageMultiplier());
        if (legacy.isCanceled()) e.setCanceled(true);
    }
}
