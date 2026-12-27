package legacybridge.backend;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.List;
import java.util.Map;

/** Multiplayer, JEI's "+" by a real client: with IC2's industrial workbench open and JEI's recipe screen over it, planks move into the grid; the same in ProjectE's philosopher's stone window (JEI 4's slot-range form). */
final class LegacyMpJei {
    private LegacyMpJei() {}

    static final BlockPos BENCH = LegacyMultiplayerTest.BASE.offset(-20, 1, 27);
    static final int LENGTH = 160;

    static boolean loaded() { return LegacyMpAether.loaded() && BuiltInRegistries.ITEM.containsKey(Identifier.fromNamespaceAndPath("ic2", "te")); }

    static void server(ServerPlayer sp, int t, Map<String, Object> out) throws Throwable {
        if (t == 0) {
            var l = sp.level();
            for (var p : BlockPos.betweenClosed(BENCH.offset(-2, -1, -2), BENCH.offset(2, 3, 3)))
                l.setBlock(p, (p.getY() < BENCH.getY() ? net.minecraft.world.level.block.Blocks.STONE : net.minecraft.world.level.block.Blocks.AIR).defaultBlockState(), 2);
            var te = (LegacyBridgeBlockItem) BuiltInRegistries.ITEM.getValue(Identifier.fromNamespaceAndPath("ic2", "te"));
            var ib = (legacybridge.v1122.net.minecraft.item.ItemBlock) te.legacy();
            LegacySmokeMachines.place(l, BENCH, te, ib, LegacySmokeMachines.variant(ib, "ic2.te.industrial_workbench"));
            sp.connection.teleport(BENCH.getX() + 0.5, BENCH.getY(), BENCH.getZ() + 2.5, 180F, 30F);
            sp.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.RESISTANCE, LENGTH, 4)); // a passing creeper killed the player and shut the window
            for (var m : l.getEntitiesOfClass(net.minecraft.world.entity.monster.Monster.class, new net.minecraft.world.phys.AABB(BENCH).inflate(40))) m.discard();
            sp.getInventory().clearContent();
            sp.getInventory().setItem(5, new ItemStack(Items.OAK_PLANKS, 4));
        }
        if (t == 20) out.put("jeiBenchOpened", String.valueOf(LegacyMenus.open(sp, BENCH, net.minecraft.core.Direction.UP, net.minecraft.world.phys.Vec3.atCenterOf(BENCH))));
        if (t == 85) {
            var c = LegacyMenus.player(sp).field_71070_bA;
            int moved = 0;
            for (Object o : c.field_75151_b) {
                var slot = (legacybridge.v1122.net.minecraft.inventory.Slot) o;
                if (!(slot.field_75224_c instanceof legacybridge.v1122.net.minecraft.entity.player.InventoryPlayer) && LegacyStacks.toModern(slot.func_75211_c()).is(Items.OAK_PLANKS)) moved++;
            }
            out.put("jeiPlanksInGrid", moved);
            sp.closeContainer();
            sp.getInventory().clearContent();
        }
        var stone = BuiltInRegistries.ITEM.getOptional(Identifier.fromNamespaceAndPath("projecte", "item.pe_philosophers_stone")).orElse(null);
        if (stone == null) return;
        if (t == 95) {
            sp.getInventory().setSelectedSlot(0);
            sp.getInventory().setItem(0, new ItemStack(stone));
            sp.getInventory().setItem(5, new ItemStack(Items.OAK_PLANKS, 4));
        }
        if (t == 100) { // what the stone's extra-function key does
            var lp = LegacyMenus.player(sp);
            LegacyMenus.syncInventory(sp, lp);
            var core = Class.forName("moze_intel.projecte.PECore", true, ((LegacyBridgeItem) stone).legacy().getClass().getClassLoader()).getField("instance").get(null);
            lp.openGui(core, 13, lp.field_70170_p, 0, -1, -1);
        }
        if (t == 150) {
            var c = LegacyMenus.player(sp).field_71070_bA;
            int moved = 0;
            for (int i = 1; i <= 9 && i < c.field_75151_b.size(); i++) if (LegacyStacks.toModern(c.func_75139_a(i).func_75211_c()).is(Items.OAK_PLANKS)) moved++;
            out.put("jeiStoneWindow", c.getClass().getSimpleName());
            out.put("jeiStonePlanks", moved);
            sp.closeContainer();
            sp.getInventory().clearContent();
        }
    }

    static final class Client {
        static void client(net.minecraft.client.Minecraft mc, int t, Map<String, Object> out) {
            if (!net.neoforged.fml.ModList.get().isLoaded("jei")) return;
            if (t == 45) {
                out.put("jeiWindow", mc.gui.screen() == null ? "none" : mc.gui.screen().getClass().getSimpleName());
                out.put("jeiShown", LegacyJeiPlugin.showCategories(List.of("macerator")));
                out.put("jeiCounts", LegacyJeiPlugin.recipeCounts());
                out.put("jeiVariants", LegacyJeiPlugin.listed("roost:chicken", "chickens:spawn_egg", "tconstruct:pick_head"));
            }
            if (t == 55) {
                out.put("jeiScreen", mc.gui.screen() == null ? "none" : mc.gui.screen().getClass().getSimpleName());
                List<ItemStack> planks = List.of(new ItemStack(Items.OAK_PLANKS)), none = List.of();
                out.put("jeiTransfer", String.valueOf(LegacyJeiPlugin.showcaseCraftingTransfer(List.of(planks, none, none, planks, none, none, none, none, none), new ItemStack(Items.STICK, 4))));
            }
            if (t == 90 && mc.gui.screen() != null) mc.gui.setScreen(null);
            if (t == 125) {
                List<ItemStack> planks = List.of(new ItemStack(Items.OAK_PLANKS)), none = List.of();
                out.put("jeiStoneTransfer", String.valueOf(LegacyJeiPlugin.showcaseCraftingTransfer(List.of(planks, none, none, planks, none, none, none, none, none), new ItemStack(Items.STICK, 4))));
            }
            if (t == 155 && mc.gui.screen() != null) mc.gui.setScreen(null);
        }
    }
}
