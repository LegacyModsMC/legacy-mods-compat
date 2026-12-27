package legacybridge.backend;

import java.util.List;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;

/**
 * Mo' Creatures by a real client: a lion cub is tamed with a medallion, its naming window opens and the typed name reaches the server; grown, its
 * chest opens with a sneaking click and keeps what is put in, it is ridden with the forward key and left with sneak; a pet amulet catches and
 * releases it (one pet, one amulet), and a lead holds it, pulls it and comes off. Then the portal staff to the Wyvern Lair and back.
 */
final class LegacyMpMoCreatures {
    private LegacyMpMoCreatures() {}

    static final BlockPos FLOOR = LegacyMultiplayerTest.BASE.offset(-60, 0, -40);
    static final int LENGTH = 780;
    private static final String PET = "Leo", LION = "drzhark.mocreatures.entity.passive.MoCEntityLion";

    static boolean loaded() { return legacybridge.v1122.net.minecraftforge.fml.common.Loader.isModLoaded("mocreatures"); }

    private static LegacyBridgeEntity lion;
    private static double from;

    static net.minecraft.world.phys.AABB scene() { return new net.minecraft.world.phys.AABB(FLOOR).inflate(6, 8, 30); }
    private static List<LegacyBridgeEntity> lions(net.minecraft.world.level.Level l) { return l.getEntitiesOfClass(LegacyBridgeEntity.class, scene(), e -> e.legacy() != null && e.legacy().getClass().getName().equals(LION) && !e.legacy().field_70128_L); }
    private static Object get(String method) throws ReflectiveOperationException { return lion.legacy().getClass().getMethod(method).invoke(lion.legacy()); }
    private static void set(String method, Class<?> type, Object value) throws ReflectiveOperationException { lion.legacy().getClass().getMethod(method, type).invoke(lion.legacy(), value); }
    private static ItemStack item(String name) { return new ItemStack(BuiltInRegistries.ITEM.getValue(Identifier.fromNamespaceAndPath("mocreatures", name))); }
    private static int count(ServerPlayer sp, ItemStack like) { return sp.getInventory().countItem(like.getItem()); }

    /** The player at the floor's near end with just this in hand, the lion two blocks before it and without a mind of its own. */
    private static void place(ServerPlayer sp, ItemStack held) {
        sp.getInventory().clearContent();
        sp.getInventory().setSelectedSlot(0);
        sp.getInventory().setItem(0, held);
        sp.connection.teleport(FLOOR.getX() + 0.5, FLOOR.getY() + 1, FLOOR.getZ() - 20.5, 0F, 20F);
        if (lion == null) return;
        var l = (legacybridge.v1122.net.minecraft.entity.EntityLiving) lion.legacy();
        l.field_70714_bg.field_75782_a.clear();
        l.field_70715_bh.field_75782_a.clear();
        l.field_70159_w = l.field_70181_x = l.field_70179_y = 0;
        l.func_70012_b(FLOOR.getX() + 0.5, FLOOR.getY() + 1, FLOOR.getZ() - 18, 0F, 0F);
    }

    static void server(ServerPlayer sp, int t, Map<String, Object> out) throws Throwable {
        var l = sp.level();
        if (t == 0) {
            for (var p : BlockPos.betweenClosed(FLOOR.offset(-5, 0, -26), FLOOR.offset(5, 6, 26))) l.setBlock(p, (p.getY() == FLOOR.getY() ? Blocks.STONE : Blocks.AIR).defaultBlockState(), 2);
            sp.setGameMode(net.minecraft.world.level.GameType.SURVIVAL);
            place(sp, item("medallion"));
        }
        if (t == 20) {
            var w = LegacyWorlds.get(l);
            for (var r : legacybridge.v1122.net.minecraftforge.fml.common.registry.EntityRegistry.legacyBridgeRegistered()) if (r.type().getName().equals(LION)) {
                var e = (legacybridge.v1122.net.minecraft.entity.Entity) r.type().getConstructor(legacybridge.v1122.net.minecraft.world.World.class).newInstance(w);
                e.func_70012_b(FLOOR.getX() + 0.5, FLOOR.getY() + 1, FLOOR.getZ() - 18, 0F, 0F);
                w.func_72838_d(e);
                lion = (LegacyBridgeEntity) LegacyTeleport.modern(e);
            }
            if (lion == null) { out.put("mocStart", "no lion"); return; }
            out.put("mocStart", "ok");
            set("setType", int.class, 2);
            set("setAdult", boolean.class, false);
            set("setEdad", int.class, 45);
            set("setHasEaten", boolean.class, true);
            place(sp, item("medallion"));
        }
        if (lion == null) return;
        if (t == 60) out.put("mocTamed", get("getIsTamed") + ", medallions left " + count(sp, item("medallion")));
        if (t == 110) {
            out.put("mocName", get("getPetName"));
            set("setTamed", boolean.class, true); // the next steps are judged even if the taming failed
            set("setAdult", boolean.class, true);
            set("setEdad", int.class, 100);
            set("setRideable", boolean.class, true);
            set("setIsChested", boolean.class, true);
            place(sp, ItemStack.EMPTY);
            sp.getInventory().setItem(9, new ItemStack(Items.DIAMOND, 3));
        }
        if (t == 210) {
            var chest = (legacybridge.v1122.net.minecraft.inventory.IInventory) lion.legacy().getClass().getField("localchest").get(lion.legacy());
            out.put("mocChest", chest == null ? "no chest" : LegacyStacks.toModern(chest.func_70301_a(4)) + ", " + count(sp, new ItemStack(Items.DIAMOND)) + " with the player, window " + (sp.containerMenu == sp.inventoryMenu ? "closed" : "open"));
            sp.closeContainer();
            place(sp, ItemStack.EMPTY);
        }
        if (t == 235) { out.put("mocRiding", sp.getVehicle() == lion ? "ok" : "vehicle " + sp.getVehicle()); from = lion.getZ(); }
        if (t == 285) out.put("mocMoved", lion.getZ() - from);
        if (t == 310) {
            out.put("mocDown", sp.getVehicle() == null ? "ok" : "still on " + sp.getVehicle());
            sp.stopRiding();
            place(sp, item("petamulet"));
        }
        if (t == 345) {
            out.put("mocCaught", lions(l).size() + " lions, " + count(sp, item("petamulet")) + " empty, " + count(sp, item("petamuletfull")) + " full");
            for (int i = 1; i < sp.getInventory().getContainerSize(); i++) if (sp.getInventory().getItem(i).is(item("petamuletfull").getItem())) { // into the hand
                sp.getInventory().setItem(0, sp.getInventory().getItem(i));
                sp.getInventory().setItem(i, ItemStack.EMPTY);
            }
        }
        if (t == 375) {
            var now = lions(l);
            if (!now.isEmpty()) lion = now.get(0);
            out.put("mocReleased", now.size() + " lions, " + count(sp, item("petamulet")) + " empty, " + count(sp, item("petamuletfull")) + " full");
            sp.level().getServer().getPlayerList().op(sp.nameAndId()); // the mod asks MoCEntityAnimal.getOwnerId, which is always null in its 1.12.2 jar: only operators lead a tame pet
            place(sp, new ItemStack(Items.LEAD));
        }
        if (t == 405) {
            out.put("mocLead", (lion.getLeashHolder() == sp ? "ok" : "holder " + lion.getLeashHolder()) + ", leads left " + count(sp, new ItemStack(Items.LEAD)));
            sp.connection.teleport(FLOOR.getX() + 0.5, FLOOR.getY() + 1, lion.getZ() + 9, 180F, 20F);
        }
        if (t == 445) {
            out.put("mocLeadPull", lion.distanceTo(sp));
            sp.connection.teleport(lion.getX(), FLOOR.getY() + 1, lion.getZ() - 2, 0F, 20F);
        }
        if (t == 475) out.put("mocLeadOff", (lion.getLeashHolder() == null ? "ok" : "holder " + lion.getLeashHolder()) + ", leads "
                + (count(sp, new ItemStack(Items.LEAD)) + l.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, scene(), i -> i.getItem().is(Items.LEAD)).size()));
        if (t == 500) {
            sp.level().getServer().getPlayerList().deop(sp.nameAndId());
            place(sp, item("staffportal"));
            lion.discard();
        }
        if (t == 620) {
            var state = l.getBlockState(sp.blockPosition().below());
            out.put("mocLair", l.dimension().identifier() + " on " + BuiltInRegistries.BLOCK.getKey(state.getBlock()) + " at " + sp.blockPosition().toShortString());
        }
        if (t == LENGTH - 20) {
            out.put("mocHome", l.dimension().identifier() + ", " + (int) sp.position().distanceTo(net.minecraft.world.phys.Vec3.atBottomCenterOf(FLOOR.offset(0, 1, -21))) + " blocks from where it left, staff wear " + LegacyStacks.toLegacy(sp.getMainHandItem()).func_77952_i());
            if (l.dimension() != net.minecraft.world.level.Level.OVERWORLD) sp.teleportTo(l.getServer().overworld(), FLOOR.getX() + 0.5, FLOOR.getY() + 1, FLOOR.getZ() - 20.5, java.util.Set.of(), 0F, 20F, true);
        }
        if (t == LENGTH - 5) {
            sp.level().getServer().getPlayerList().deop(sp.nameAndId());
            sp.stopRiding();
            for (var e : l.getEntitiesOfClass(net.minecraft.world.entity.Entity.class, scene())) if (e instanceof LegacyBridgeEntity || e instanceof net.minecraft.world.entity.item.ItemEntity) e.discard();
            sp.getInventory().clearContent();
        }
    }

    static final class Client {
        private Client() {}

        private static void use(net.minecraft.client.Minecraft mc, String key, Map<String, Object> out) {
            var near = lions(mc.level);
            out.put(key, near.isEmpty() ? "no lion here" : String.valueOf(mc.gameMode.interact(mc.player, near.get(0), new net.minecraft.world.phys.EntityHitResult(near.get(0)), InteractionHand.MAIN_HAND)));
        }
        private static void hold(net.minecraft.client.KeyMapping k, boolean down) { net.minecraft.client.KeyMapping.set(k.getKey(), down); }
        private static String screen(net.minecraft.client.Minecraft mc) {
            var s = mc.gui.screen();
            return s == null ? "none" : s instanceof LegacyScreen ls ? ls.legacyGuiName() : s instanceof LegacyPlainScreen p && p.gui() != null ? p.gui().getClass().getSimpleName() : s.getClass().getSimpleName();
        }
        private static void press(net.minecraft.client.gui.screens.Screen s, int key, char typed) {
            s.keyPressed(new net.minecraft.client.input.KeyEvent(key, 0, 0));
            if (typed != 0) s.charTyped(new net.minecraft.client.input.CharacterEvent(typed));
        }

        static void client(net.minecraft.client.Minecraft mc, int t, Map<String, Object> out) {
            var options = mc.options;
            if (t == 40) use(mc, "mocTameClick", out);
            if (t == 70) {
                out.put("mocNaming", screen(mc));
                LegacyMultiplayerTest.Client.shot(mc);
                if (mc.gui.screen() instanceof LegacyPlainScreen s) {
                    for (char c : PET.toCharArray()) press(s, 4 + Character.toLowerCase(c) - 'a', c); // key codes: A is 4, Enter 40
                    press(s, 40, (char) 0);
                }
            }
            if (t == 95) {
                out.put("mocNamingAfter", screen(mc));
                if (mc.gui.screen() != null) mc.gui.setScreen(null);
            }
            if (t == 130) hold(options.keyShift, true);
            if (t == 140) use(mc, "mocChestClick", out);
            if (t == 145) hold(options.keyShift, false);
            if (t == 165) {
                out.put("mocChestWindow", screen(mc) + " " + (mc.player.containerMenu instanceof LegacyMenu m ? m.machineSlots : 0) + " slots");
                LegacyMultiplayerTest.Client.shot(mc);
                if (mc.player.containerMenu instanceof LegacyMenu m && m.machineSlots > 4) // the diamonds (first slot of the bag) into the chest's fifth slot
                    for (int slot : new int[] {m.machineSlots, 4}) mc.gameMode.handleContainerInput(m.containerId, slot, 0, net.minecraft.world.inventory.ContainerInput.PICKUP, mc.player);
            }
            if (t == 177) {
                out.put("mocChestClient", mc.player.containerMenu instanceof LegacyMenu m && m.machineSlots > 4 ? m.getSlot(4).getItem().toString() : "no window");
                if (mc.player.containerMenu != mc.player.inventoryMenu) mc.player.closeContainer();
            }
            if (t == 220) use(mc, "mocMountClick", out);
            if (t == 240) hold(options.keyUp, true);
            if (t == 280) hold(options.keyUp, false);
            if (t == 288) { out.put("mocClientRiding", String.valueOf(mc.player.getVehicle())); hold(options.keyShift, true); }
            if (t == 298) hold(options.keyShift, false);
            if (t == 330) use(mc, "mocCatchClick", out);
            if (t == 360) out.put("mocReleaseClick", String.valueOf(mc.gameMode.useItem(mc.player, InteractionHand.MAIN_HAND)));
            if (t == 390) use(mc, "mocLeadClick", out);
            if (t == 402) {
                var near = lions(mc.level);
                out.put("mocLeadClient", near.isEmpty() ? "no lion here" : near.get(0).getLeashHolder() == mc.player ? "ok" : "holder " + near.get(0).getLeashHolder());
                LegacyMultiplayerTest.Client.shot(mc);
            }
            if (t == 460) use(mc, "mocLeadOffClick", out);
            if (t == 520 || t == 660) { // the staff on the ground under the feet
                var under = mc.player.blockPosition().below();
                out.put("mocStaff" + t, String.valueOf(mc.gameMode.useItemOn(mc.player, InteractionHand.MAIN_HAND, new net.minecraft.world.phys.BlockHitResult(net.minecraft.world.phys.Vec3.atCenterOf(under), net.minecraft.core.Direction.UP, under, false))));
            }
            if (t == 640) {
                out.put("mocLairClient", mc.level.dimension().identifier() + ", window " + screen(mc));
                mc.player.setXRot(0F);
            }
            if (t == 645) LegacyMultiplayerTest.Client.shot(mc);
        }
    }
}
