package legacybridge.backend;

import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import legacybridge.v1122.net.minecraft.client.util.ITooltipFlag;

/**
 * 1.12.2 tooltips (client): the legacy item's addInformation, then Forge's ItemTooltipEvent to legacy handlers (IC2's
 * "x / y EU" and tier lines, Tinkers' material lines). Lines keep their § codes: the modern font still draws them.
 */
final class LegacyTooltips {
    private LegacyTooltips() {}

    /** Items or handlers whose tooltip code threw: logged once, then skipped (one bad tooltip must not crash the client). */
    private static final java.util.Set<String> FAILED = java.util.concurrent.ConcurrentHashMap.newKeySet();

    private static ITooltipFlag flag(TooltipFlag f) {
        return f.isAdvanced() ? ITooltipFlag.TooltipFlags.ADVANCED : ITooltipFlag.TooltipFlags.NORMAL;
    }

    /** The local legacy player, or null (no client world yet, or a dedicated server). */
    private static legacybridge.v1122.net.minecraft.entity.player.EntityPlayer player() {
        if (net.neoforged.fml.loading.FMLEnvironment.getDist() != net.neoforged.api.distmarker.Dist.CLIENT) return null;
        var lp = legacybridge.v1122.net.minecraft.client.Minecraft.func_71410_x().field_71439_g;
        if (lp != null && lp.field_70170_p == null) lp.field_70170_p = Client.world(); // JEI reads every tooltip while the player is still joining
        return lp == null || lp.field_70170_p == null ? null : lp;
    }

    private static final class Client { // a dedicated server has no such class
        static legacybridge.v1122.net.minecraft.world.World world() { var l = net.minecraft.client.Minecraft.getInstance().level; return l == null ? null : LegacyWorlds.get(l); }
    }

    /** From the bridged items' appendHoverText: the legacy item's own addInformation. */
    static void append(legacybridge.v1122.net.minecraft.item.Item legacy, ItemStack stack, java.util.function.Consumer<Component> out, TooltipFlag f) {
        String id = String.valueOf(legacy.getRegistryName());
        if (FAILED.contains(id)) return;
        try {
            var l = LegacyStacks.toLegacy(stack);
            if (l == null) return;
            var lp = player();
            java.util.List<String> lines = new java.util.ArrayList<>();
            String name = stack.getHoverName().getString();
            lines.add(name); // 1.12.2's list already held the item's name: IC2 Classic's armour inserts at index 1
            legacy.func_77624_a(l, lp == null ? null : lp.field_70170_p, lines, flag(f)); // 1.12.2 passed the client world, null outside one
            int from = !lines.isEmpty() && name.equals(lines.get(0)) ? 1 : 0;
            for (int i = from; i < lines.size(); i++) out.accept(Component.literal(String.valueOf(lines.get(i))));
        } catch (RuntimeException | LinkageError e) {
            if (FAILED.add(id)) LegacyBridgeMod.LOG.error("legacy tooltip of {} failed; it shows no more lines", id, e);
        }
    }

    /** NeoForge's tooltip event (every item, vanilla too, as 1.12.2) to legacy handlers; the lines they add are appended. */
    static void onTooltip(net.neoforged.neoforge.event.entity.player.ItemTooltipEvent e) {
        ItemStack stack = e.getItemStack();
        if (stack.isEmpty()) return;
        String id = String.valueOf(net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(stack.getItem()));
        if (FAILED.contains("event " + id)) return;
        try {
            var l = LegacyStacks.toLegacy(stack);
            if (l == null || l.func_190926_b()) return;
            var modern = e.getToolTip();
            java.util.List<String> lines = new java.util.ArrayList<>();
            for (Component c : modern) lines.add(c.getString());
            int before = lines.size();
            var event = new legacybridge.v1122.net.minecraftforge.event.entity.player.ItemTooltipEvent(l, player(), lines, flag(e.getFlags()));
            if (net.neoforged.fml.loading.FMLEnvironment.getDist() == net.neoforged.api.distmarker.Dist.CLIENT) LegacyTooltipDraw.inWindow(() -> legacybridge.v1122.net.minecraftforge.common.ForgeHooks.legacyBridgePost(event));
            else legacybridge.v1122.net.minecraftforge.common.ForgeHooks.legacyBridgePost(event);
            // shortcut: only lines added at the end are taken (every handler in the target mods appends); edits to earlier lines are ignored
            for (int i = before; i < lines.size(); i++) modern.add(Component.literal(String.valueOf(lines.get(i))));
        } catch (RuntimeException | LinkageError ex) {
            if (FAILED.add("event " + id)) LegacyBridgeMod.LOG.error("legacy tooltip event for {} failed; skipped from now on", id, ex);
        }
    }
}
