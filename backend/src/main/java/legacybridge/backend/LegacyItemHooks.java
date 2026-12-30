package legacybridge.backend;

import legacybridge.v1122.net.minecraft.item.Item;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/** Forge's 1.12.2 item hooks that block items (OpenBlocks' tank) and plain items share. */
final class LegacyItemHooks {
    private LegacyItemHooks() {}

    static boolean overrides(Item item, String method) { return legacybridge.facade.Overrides.has(item.getClass(), Item.class, method); }

    /** isValidArmor: the item's own rule for an armour slot; null where it has none. */
    static Boolean validArmor(Item item, ItemStack stack, EquipmentSlot slot, net.minecraft.world.entity.LivingEntity entity) {
        if (!overrides(item, "isValidArmor") || !slot.isArmor() || slot == EquipmentSlot.BODY) return null;
        try {
            var l = LegacyStacks.toLegacy(stack);
            legacybridge.v1122.net.minecraft.entity.Entity wearer = !(entity instanceof Player p) ? LegacyDamage.legacy(entity)
                    : p.level().isClientSide() ? legacybridge.v1122.net.minecraft.client.Minecraft.func_71410_x().field_71439_g : LegacyMenus.player(p);
            return l == null || wearer == null ? null : item.isValidArmor(l, legacybridge.v1122.net.minecraft.inventory.EntityEquipmentSlot.valueOf(slot.name()), wearer);
        } catch (RuntimeException | LinkageError e) {
            LegacyBridgeMod.LOG.debug("legacy isValidArmor of {} failed", item.getRegistryName(), e);
            return null;
        }
    }

    /** onEntityItemUpdate, every tick it lies on the ground; true ends the game's own tick. shortcut: server side only, add the client's if a mod animates its dropped item there */
    static boolean droppedTick(Item item, ItemEntity entity) {
        if (!overrides(item, "onEntityItemUpdate") || !(entity.level() instanceof net.minecraft.server.level.ServerLevel level)) return false;
        var view = LegacyItemEntityView.of(LegacyWorlds.get(level), entity);
        if (view == null) return false;
        try {
            return item.onEntityItemUpdate(view);
        } catch (RuntimeException | LinkageError e) {
            LegacyBridgeMod.LOG.debug("legacy onEntityItemUpdate of {} failed", item.getRegistryName(), e);
            return false;
        } finally { view.commit(); }
    }
}
