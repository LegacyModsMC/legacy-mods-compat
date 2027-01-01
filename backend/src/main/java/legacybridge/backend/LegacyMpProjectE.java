package legacybridge.backend;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.level.block.Blocks;

import java.util.Map;
import java.util.List;
import legacybridge.v1122.net.minecraft.nbt.NBTTagCompound;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Screenshot;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

/**
 * Multiplayer, ProjectE by a real client (play test of 12 Dec): the Gem of Eternal Density does its 1.12.2 right-click (sneak toggles
 * Active, plain opens its window); a player in the full gem armour falls 31 blocks unhurt; quantum boots fall 21 blocks (sounds
 * as 1.12.2: the damage is cancelled and charge paid; IC2 cancels only on the server, so its client still plays the fall sound, reported). Steps run t ticks after the other checks; skipped without ProjectE.
 */
final class LegacyMpProjectE {
    private LegacyMpProjectE() {}

    static final BlockPos SPOT = LegacyMultiplayerTest.BASE.offset(14, 0, -14);
    static final int LENGTH = 720;
    private static final EquipmentSlot[] WORN = {EquipmentSlot.FEET, EquipmentSlot.LEGS, EquipmentSlot.CHEST, EquipmentSlot.HEAD};

    static boolean loaded() { return BuiltInRegistries.ITEM.containsKey(Identifier.fromNamespaceAndPath("projecte", "item.pe_gem_density")); }

    private static ItemStack stack(String ns, String path) { return new ItemStack(BuiltInRegistries.ITEM.getValue(Identifier.fromNamespaceAndPath(ns, path))); }

    private static void tpTo(ServerPlayer sp, double up) { sp.connection.teleport(SPOT.getX() + 0.5, SPOT.getY() + up, SPOT.getZ() + 0.5, 0F, 0F); }

    private static void dress(ServerPlayer sp, ItemStack... worn) {
        for (int i = 0; i < 4; i++) sp.setItemSlot(WORN[i], i < worn.length ? worn[i] : ItemStack.EMPTY);
        sp.setHealth(20F);
    }

    static void server(ServerPlayer sp, int t, Map<String, Object> out) throws Throwable {
        var l = sp.level();
        if (t == 0) {
            sp.setGameMode(net.minecraft.world.level.GameType.SURVIVAL);
            out.put("peAbilitiesBefore", "mayfly " + sp.getAbilities().mayfly + " flying " + sp.getAbilities().flying);
            sp.getAbilities().mayfly = false; // GraviSuite's flight test left it on: a flyer takes no fall damage
            sp.getAbilities().flying = false;
            sp.onUpdateAbilities();
            dress(sp);
            for (int dx = -4; dx <= 4; dx++) for (int dz = -4; dz <= 14; dz++) { // the floor to land on, and to walk along in the Traveller boots
                if (l.getBlockState(SPOT.offset(dx, -1, dz)).isAir()) l.setBlockAndUpdate(SPOT.offset(dx, -1, dz), Blocks.STONE.defaultBlockState());
            }
            tpTo(sp, 0);
            sp.setItemInHand(InteractionHand.MAIN_HAND, stack("projecte", "item.pe_gem_density"));
            out.put("peGiven", true);
        }
        if (t == 10) out.put("densitySneakAtUse", sp.isShiftKeyDown());
        if (t == 20) out.put("densityAfterSneak", String.valueOf(LegacyStacks.toLegacy(sp.getMainHandItem()).func_77978_p()));
        if (t == 50) {
            out.put("densityAfterOpen", String.valueOf(LegacyStacks.toLegacy(sp.getMainHandItem()).func_77978_p()));
            sp.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
        }
        // falls, one after the other (the software-rendered client falls slowly, so each waits for the landing): the full gem set, gem boots alone,
        // charged quantum boots, no armour (the control: it must hurt; last, so its sounds can't reach the quantum window through the client's lag)
        // gem boots: the real armour key toggles step assist on the server (the client presses it at 62 and 85); the interdiction torch placed standing and on a wall
        if (t == 55) { dress(sp, gem(0)); out.put("armourBefore", bootsNbt(sp)); }
        if (t == 80 || t == 102) { out.put(t == 80 ? "armourOn" : "armourOff", bootsNbt(sp)); out.put(t == 80 ? "armourStepOn" : "armourStepOff", sp.getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.STEP_HEIGHT)); }
        if (t == 104) placeTorches(sp, out);
        // Thaumcraft's Boots of the Traveller (charged), walked forward (key held by the client, 145-180; the step height is read on the client while walking, 160-177): they only act while the player moves forward (Entity moveForward)
        if (t == 140 && BuiltInRegistries.ITEM.containsKey(Identifier.fromNamespaceAndPath("thaumcraft", "traveller_boots"))) {
            var lb = LegacyStacks.toLegacy(stack("thaumcraft", "traveller_boots"));
            var nbt = new NBTTagCompound();
            nbt.func_74768_a("tc.charge", 100);
            lb.func_77982_d(nbt);
            dress(sp, LegacyStacks.toModern(lb));
            out.put("travellerFrom", sp.getY());
        }
        if (t == 150 && BuiltInRegistries.ITEM.getValue(Identifier.fromNamespaceAndPath("thaumcraft", "hungry_chest")) instanceof LegacyBridgeBlockItem bi) { // the hungry chest opens (vanilla's chest window)
            var pos = STAGE.offset(3, 0, -2);
            LegacySmokeMachines.place((net.minecraft.server.level.ServerLevel) l, pos, bi, (legacybridge.v1122.net.minecraft.item.ItemBlock) bi.legacy(), 0);
            boolean used = LegacyMenus.open(sp, pos, Direction.UP, Vec3.atCenterOf(pos));
            out.put("hungryChest", used + " " + sp.containerMenu.getClass().getSimpleName() + " slots " + sp.containerMenu.slots.size());
            sp.closeContainer();
        }
        if (t == 190 && out.containsKey("travellerFrom")) dress(sp);
        if (t < 200 || phase >= FALLS.length) return;
        String name = FALLS[phase];
        if (phaseStart < 0) {
            switch (phase) {
                case 0 -> dress(sp, gem(0), gem(1), gem(2), gem(3));
                case 1 -> dress(sp, gem(0));
                case 3 -> dress(sp);
                default -> {
                    var lb = LegacyStacks.toLegacy(stack("ic2", "quantum_boots"));
                    var nbt = new NBTTagCompound();
                    nbt.func_74780_a("charge", 1.0e7);
                    lb.func_77982_d(nbt);
                    dress(sp, LegacyStacks.toModern(lb));
                }
            }
            tpTo(sp, HEIGHT[phase]);
            sp.fallDistance = 0;
            phaseStart = t;
            out.put(name + "From", sp.getY());
            return;
        }
        out.merge(name + "MinHealth", (double) sp.getHealth(), (x, y) -> Math.min((Double) x, (Double) y));
        if (!out.containsKey(name + "End") && (t - phaseStart > 5 && sp.onGround() || t - phaseStart > 250)) {
            out.put(name + "End", sp.getY());
            landedAt = t;
            // the landing itself, as the game does it (the harness client hovers just above the floor, so no packet lands it): the fall distance the armour left
            out.put(name + "FallDistance", sp.fallDistance);
            sp.causeFallDamage(sp.fallDistance, 1F, sp.damageSources().fall());
            sp.fallDistance = 0;
        }
        if (out.containsKey(name + "End") && t - landedAt >= 10) { // the landing's damage and sounds have come
            var after = LegacyStacks.toLegacy(sp.getItemBySlot(EquipmentSlot.FEET));
            if (phase == 2) out.put("quantumFallCharge", after == null || after.func_77978_p() == null ? -1.0 : after.func_77978_p().func_74769_h("charge"));
            phase++;
            phaseStart = -1;
            if (phase == FALLS.length) dress(sp);
        }
    }

    private static String bootsNbt(ServerPlayer sp) { return String.valueOf(LegacyStacks.toLegacy(sp.getItemBySlot(EquipmentSlot.FEET)).func_77978_p()); }

    static final BlockPos STAGE = SPOT.offset(6, 0, 0);

    /** A stone floor with a two-high column behind it; the torch item is used as a player does, on the floor's top (standing) and on the column's near face (wall). */
    private static void placeTorches(ServerPlayer sp, Map<String, Object> out) {
        var l = sp.level();
        for (int dx = -3; dx <= 3; dx++) for (int dz = -3; dz <= 3; dz++) {
            l.setBlockAndUpdate(STAGE.offset(dx, -1, dz), Blocks.STONE.defaultBlockState());
            for (int dy = 0; dy <= 3; dy++) l.setBlockAndUpdate(STAGE.offset(dx, dy, dz), Blocks.AIR.defaultBlockState());
        }
        for (int dy = 0; dy <= 1; dy++) l.setBlockAndUpdate(STAGE.offset(0, dy, 2), Blocks.STONE.defaultBlockState());
        sp.setItemInHand(InteractionHand.MAIN_HAND, stack("projecte", "interdiction_torch"));
        var up = sp.gameMode.useItemOn(sp, l, sp.getMainHandItem(), InteractionHand.MAIN_HAND, new net.minecraft.world.phys.BlockHitResult(Vec3.atCenterOf(STAGE.offset(-1, -1, 0)).add(0, 0.5, 0), Direction.UP, STAGE.offset(-1, -1, 0), false));
        sp.setItemInHand(InteractionHand.MAIN_HAND, stack("projecte", "interdiction_torch"));
        var wall = sp.gameMode.useItemOn(sp, l, sp.getMainHandItem(), InteractionHand.MAIN_HAND, new net.minecraft.world.phys.BlockHitResult(Vec3.atCenterOf(STAGE.offset(0, 0, 2)).add(0, 0, -0.5), Direction.NORTH, STAGE.offset(0, 0, 2), false));
        sp.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
        var world = LegacyWorlds.get(l);
        out.put("torchStanding", up + " meta " + meta(world, STAGE.getX() - 1, STAGE.getY(), STAGE.getZ()));
        out.put("torchWall", wall + " meta " + meta(world, STAGE.getX(), STAGE.getY(), STAGE.getZ() + 1));
        sp.setItemSlot(EquipmentSlot.FEET, ItemStack.EMPTY);
        sp.connection.teleport(STAGE.getX() + 0.5, STAGE.getY() + 0.1, STAGE.getZ() - 2.5, 0F, 22F); // south: the standing torch on the left, the wall torch on the column ahead
    }

    /** The legacy block's metadata at a spot: BlockTorch 5 = standing, 1-4 = east, west, south, north wall. */
    private static String meta(legacybridge.v1122.net.minecraft.world.World w, int x, int y, int z) {
        var st = w.func_180495_p(new legacybridge.v1122.net.minecraft.util.math.BlockPos(x, y, z));
        return st.func_177230_c().getRegistryName() + " " + st.func_177230_c().func_176201_c(st);
    }

    private static int phase, phaseStart = -1, landedAt;
    static final String[] FALLS = {"gemFull", "gemBoots", "quantum", "bare"};
    static final int[] HEIGHT = {60, 40, 15, 15};

    private static ItemStack gem(int slot) { return stack("projecte", "item.pe_gem_armor_" + slot); }

    /** Separate class: the client's classes exist only in the client. */
    static final class Client {
    static void client(net.minecraft.client.Minecraft mc, int t, Map<String, Object> out) throws Throwable {
        var shift = mc.options.keyShift.getKey();
        boolean holdsDensity = BuiltInRegistries.ITEM.getKey(mc.player.getMainHandItem().getItem()).getPath().equals("item.pe_gem_density");
        if (t == 3) Screenshot.grab(mc, false); // the gem inactive
        if (t == 5) KeyMapping.set(shift, true);
        if (t >= 10 && t < 14 && holdsDensity && !out.containsKey("densitySneakClick")) out.put("densitySneakClick", String.valueOf(mc.gameMode.useItem(mc.player, InteractionHand.MAIN_HAND)));
        if (t == 14) KeyMapping.set(shift, false);
        if (t >= 25 && t < 30 && holdsDensity && !out.containsKey("densityClick")) out.put("densityClick", String.valueOf(mc.gameMode.useItem(mc.player, InteractionHand.MAIN_HAND)));
        if (t == 22) Screenshot.grab(mc, false); // the gem Active: its other model
        if (t == 45) {
            var s = mc.gui.screen();
            out.put("densityWindow", s instanceof LegacyScreen ls ? ls.legacyGuiName() : String.valueOf(s));
            mc.player.closeContainer();
        }
        if (t == 58) { // gem boots on: the hint as the client renders it, then the real key press (the full GLFW path: KeyMapping + Forge's KeyInputEvent)
            var boots = mc.player.getItemBySlot(EquipmentSlot.FEET);
            var lines = boots.getTooltipLines(net.minecraft.world.item.Item.TooltipContext.of(mc.level), mc.player, net.minecraft.world.item.TooltipFlag.NORMAL);
            out.put("armourTooltip", lines.stream().map(net.minecraft.network.chat.Component::getString).toList());
            for (var km : mc.options.keyMappings) if (km.getName().equals("pe.key.armor_toggle")) out.put("armourKey", km.getTranslatedKeyMessage().getString());
        }
        if (t >= 64 && t < 84) { // standing in gem boots: double speed zooms to 1.5, ProjectE takes 0.4 off; every tick the same, or the view flickers
            float fov = mc.player.getFieldOfViewModifier(true, 1F);
            out.merge("gemFovMin", fov, (a, b) -> Math.min((Float) a, (Float) b));
            out.merge("gemFovMax", fov, (a, b) -> Math.max((Float) a, (Float) b));
        }
        if ((t == 62 || t == 85) && out.putIfAbsent("armourPressedAt" + t, true) == null) pressArmourKey(mc, out); // once: the client clock can repeat a tick
        if (t >= 145 && t < 180) KeyMapping.set(mc.options.keyUp.getKey(), true); // every tick: the hungry chest window (server tick 150) lets go of all keys
        if (t == 150) { // Thaumcraft's bellows and hungry chest are INVISIBLE blocks drawn by their tile-entity renderer: no block model under it
            var shape = new StringBuilder();
            for (String b : new String[]{"bellows", "hungry_chest"}) {
                var blk = BuiltInRegistries.BLOCK.getValue(Identifier.fromNamespaceAndPath("thaumcraft", b));
                if (blk != Blocks.AIR) shape.append(b).append(' ').append(blk.defaultBlockState().getRenderShape()).append("; ");
            }
            out.put("tcRenderShapes", shape.toString());
        }
        if (t >= 160 && t < 178 && mc.player.zza > 0) out.put("travellerStep", mc.player.getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.STEP_HEIGHT));
        if (t >= 160 && t < 178) out.merge("travellerWalked", mc.player.zza > 0 ? 1 : 0, (a, b) -> (Integer) a + (Integer) b); // ticks walked: 0 = the test failed, not the boots
        if (t >= 180 && t < 190) KeyMapping.set(mc.options.keyUp.getKey(), false);
        if (t == 120 || t == 130) Screenshot.grab(mc, false); // the torches, standing and on the wall
        var feet = BuiltInRegistries.ITEM.getKey(mc.player.getItemBySlot(EquipmentSlot.FEET).getItem()).getPath();
        out.merge("armourBar_" + feet, LegacyHud.armourShown, (a, b) -> feet.equals("air") ? b : Math.max((Integer) a, (Integer) b)); // the points on the armour bar, by the boots worn; bare feet: at the end, as the bar is a frame behind
        if (feet.equals("quantum_boots") && LegacyHud.armourShown > 0 && out.putIfAbsent("armourBarShot", true) == null) Screenshot.grab(mc, false);
        if (t == 49) LegacySounds.SEEN.clear();
        if (t == 50) LegacySounds.SEEN.clear();
        if (BuiltInRegistries.ITEM.getKey(mc.player.getItemBySlot(EquipmentSlot.FEET).getItem()).getPath().equals("quantum_boots")) { // the quantum fall: every fall/hurt sound heard while they are worn
            var heard = (java.util.Set<String>) out.computeIfAbsent("quantumSounds", k -> new java.util.TreeSet<String>());
            heard.addAll(fallSounds());
            LegacySounds.SEEN.clear();
        }
    }

    private static void pressArmourKey(net.minecraft.client.Minecraft mc, Map<String, Object> out) {
        for (var km : mc.options.keyMappings) if (km.getName().equals("pe.key.armor_toggle")) {
            int key = km.getKey().getValue();
            mc.keyboardHandler.keyPress(mc.getWindow().handle(), 1, new KeyEvent(key, 0, 0));
            mc.keyboardHandler.keyPress(mc.getWindow().handle(), 0, new KeyEvent(key, 0, 0));
            out.merge("armourPresses", 1, (a, b) -> (Integer) a + 1);
            return;
        }
        out.put("armourPresses", "no key mapping");
    }

    private static List<String> fallSounds() { return LegacySounds.SEEN.stream().filter(x -> x.contains("fall") || x.contains("hurt") || x.contains("damage")).toList(); }
    }

    /**
     * Test aid (ProjectE's transmutation window): the learned-items list the client built (diamond must be in it), then the page buttons clicked with
     * mouse events: next must raise the window's search page and previous lower it.
     */
    static String knowledgeCheck(LegacyScreen screen) {
        try {
            var gui = screen.legacyGui();
            var inv = LegacySmokeMachines.slot(gui, "inv");
            var known = (List<?>) LegacySmokeMachines.slot(inv, "knowledge");
            boolean diamond = known.stream().anyMatch(o -> o.toString().contains("diamond"));
            var out = new StringBuilder("knowledge " + known.size() + (diamond ? " with diamond" : " WITHOUT diamond"));
            var provider = LegacySmokeMachines.slot(inv, "provider"); // the client's synced ProjectE data: empty here means the sync never arrived
            var api = Class.forName("moze_intel.projecte.api.capabilities.IKnowledgeProvider", true, provider.getClass().getClassLoader()); // the impl class is private
            out.append(" (client data: ").append(((List<?>) api.getMethod("getKnowledge").invoke(provider)).size()).append(" known, emc ").append(api.getMethod("getEmc").invoke(provider));
            var dia = LegacyStacks.toLegacy(new ItemStack(net.minecraft.world.item.Items.DIAMOND));
            var emcHelper = Class.forName("moze_intel.projecte.utils.EMCHelper", true, api.getClassLoader());
            out.append(", client diamond emc ").append(emcHelper.getMethod("getEmcValue", legacybridge.v1122.net.minecraft.item.ItemStack.class).invoke(null, dia));
            out.append(", client emc map ").append(((Map<?, ?>) Class.forName("moze_intel.projecte.emc.EMCMapper", true, api.getClassLoader()).getField("emc").get(null)).size())
               .append(", client diamond id ").append(legacybridge.v1122.net.minecraft.item.Item.func_150891_b(dia.func_77973_b()));
            var tag = dia.func_77955_b(new NBTTagCompound());
            out.append(", nbt ").append(tag).append(" -> ").append(new legacybridge.v1122.net.minecraft.item.ItemStack(tag)).append(")");
            int page0 = (Integer) LegacySmokeMachines.slot(inv, "searchpage");
            int after = page0;
            for (String label : new String[] {">", "<"}) {
                for (Object o : ((List<?>) gui.field_146292_n)) {
                    var b = (legacybridge.v1122.net.minecraft.client.gui.GuiButton) o;
                    if (!label.equals(b.field_146126_j)) continue;
                    screen.mouseClicked(new net.minecraft.client.input.MouseButtonEvent(b.field_146128_h + b.field_146120_f / 2.0, b.field_146129_i + b.field_146121_g / 2.0, new net.minecraft.client.input.MouseButtonInfo(com.mojang.blaze3d.platform.InputConstants.MOUSE_BUTTON_LEFT, 0)), false);
                    int now = (Integer) LegacySmokeMachines.slot(inv, "searchpage");
                    out.append("; ").append(label).append(" page ").append(after).append("->").append(now);
                    after = now;
                }
            }
            boolean paged = out.indexOf("> page " + page0 + "->" + (page0 + 1)) >= 0 && after == page0;
            return (diamond && paged ? "ok " : "FAIL ") + out;
        } catch (ReflectiveOperationException | RuntimeException ex) { return "FAIL " + ex; }
    }

    /** The table's search box ends on "diamond" as typed; then only such items are offered, one is taken with a click and burned again. */
    static void searchFor(LegacyScreen screen, String text) throws ReflectiveOperationException {
        var box = (legacybridge.v1122.net.minecraft.client.gui.GuiTextField) LegacySmokeMachines.slot(screen.legacyGui(), "textBoxFilter");
        box.func_146195_b(true);
        box.func_146180_a(text.substring(0, text.length() - 1));
        char last = text.charAt(text.length() - 1);
        screen.keyPressed(new KeyEvent(4 + last - 'a', 0, 0)); // USB HID number of a letter
        screen.charTyped(new net.minecraft.client.input.CharacterEvent(last));
    }

    static int tableSlot(LegacyMenu menu, legacybridge.v1122.net.minecraft.inventory.Container c, String kind, net.minecraft.world.item.Item item) {
        for (int i = 0; i < menu.machineSlots; i++)
            if (c.func_75139_a(menu.legacySlots[i]).getClass().getSimpleName().equals(kind) && (item == null || menu.slots.get(i).getItem().is(item))) return i;
        return -1;
    }

    static String offered(LegacyMenu menu, legacybridge.v1122.net.minecraft.inventory.Container c) {
        var out = new java.util.TreeSet<String>();
        for (int i = 0; i < menu.machineSlots; i++)
            if (c.func_75139_a(menu.legacySlots[i]).getClass().getSimpleName().equals("SlotOutput") && menu.slots.get(i).hasItem()) out.add(BuiltInRegistries.ITEM.getKey(menu.slots.get(i).getItem().getItem()).getPath());
        return out.toString();
    }
}
