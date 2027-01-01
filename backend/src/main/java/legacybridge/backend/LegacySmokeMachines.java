package legacybridge.backend;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.List;
import legacybridge.v1122.net.minecraft.entity.player.EntityPlayer;
import legacybridge.v1122.net.minecraft.item.ItemBlock;
import legacybridge.v1122.net.minecraft.item.ItemStack;
import legacybridge.v1122.net.minecraft.tileentity.TileEntity;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EquipmentSlot;
import net.neoforged.neoforge.common.util.FakePlayerFactory;

/**
 * Smoke test for D16: an IC2 generator with coal next to an IC2 macerator with copper ore, placed
 * the legacy way; after some ticks the macerator should have made crushed copper. Only in smoke mode.
 */
final class LegacySmokeMachines {
    private LegacySmokeMachines() {}

    static final int TICKS = 600;
    private static Object generator, macerator;
    private static ServerLevel level;
    static final Map<String, String> RESULT = new LinkedHashMap<>();

    /** Place both machines and fill them; returns false (with RESULT filled) if that already failed. */
    static boolean start(ServerLevel level) {
        return start(level, new BlockPos(0, level.getMaxY() - 8, 4));
    }

    /** The macerator's position after start(). */
    static BlockPos maceratorPos, generatorPos;

    static boolean start(ServerLevel level, BlockPos gpos) {
        LegacySmokeMachines.level = level;
        try {
            var te = (LegacyBridgeBlockItem) BuiltInRegistries.ITEM.getValue(Identifier.fromNamespaceAndPath("ic2", "te"));
            var legacyItem = (ItemBlock) te.legacy();
            int gen = variant(legacyItem, "ic2.te.generator"), mac = variant(legacyItem, "ic2.te.macerator");
            BlockPos mpos = gpos.east();
            maceratorPos = mpos;
            generatorPos = gpos;
            level.setChunkForced(gpos.getX() >> 4, gpos.getZ() >> 4, true); // no player here: keep the machines' chunk loaded
            generator = place(level, gpos, te, legacyItem, gen);
            macerator = place(level, mpos, te, legacyItem, mac);
            RESULT.put("generatorTileEntity", String.valueOf(generator));
            RESULT.put("maceratorTileEntity", String.valueOf(macerator));
            if (generator == null || macerator == null) return false;
            slot(generator, "fuelSlot").getClass().getMethod("put", ItemStack.class)
                    .invoke(slot(generator, "fuelSlot"), new ItemStack(legacybridge.v1122.net.minecraft.init.Items.field_151044_h, 8));
            var copperOre = (legacybridge.v1122.net.minecraft.item.Item) legacybridge.v1122.net.minecraftforge.fml.common.registry.ForgeRegistries.ITEMS
                    .getValue(new legacybridge.v1122.net.minecraft.util.ResourceLocation("ic2:resource"));
            slot(macerator, "inputSlot").getClass().getMethod("put", ItemStack.class)
                    .invoke(slot(macerator, "inputSlot"), new ItemStack(copperOre, 4, 1));
            return true;
        } catch (Throwable t) {
            RESULT.put("error", t.toString());
            LegacyBridgeMod.LOG.error("SMOKE machines: setup failed", t);
            return false;
        }
    }

    /** After TICKS ticks: what the machines did. "ok" when the macerator produced something. */
    static void finish() {
        try {
            Object out = slot(macerator, "outputSlot").getClass().getMethod("get").invoke(slot(macerator, "outputSlot"));
            RESULT.put("maceratorOutput", String.valueOf(out));
            RESULT.put("maceratorInput", String.valueOf(slot(macerator, "inputSlot").getClass().getMethod("get").invoke(slot(macerator, "inputSlot"))));
            RESULT.put("generatorFuel", String.valueOf(slot(generator, "fuelSlot").getClass().getMethod("get").invoke(slot(generator, "fuelSlot"))));
            for (var e : Map.of("generator", generator, "macerator", macerator).entrySet()) {
                Object energy = slot(e.getValue(), "energy");
                RESULT.put(e.getKey() + "Energy", String.valueOf(energy.getClass().getMethod("getEnergy").invoke(energy)));
            }
            RESULT.put("maceratorProgress", String.valueOf(slot(macerator, "progress")));
            RESULT.put("generatorBurnLeft", String.valueOf(slot(generator, "fuel")));
            var world = LegacyWorlds.get(level);
            RESULT.put("tickableTileEntities", String.valueOf(world.field_175730_i.size()));
            boolean made = out instanceof ItemStack s && !s.func_190926_b();
            String saved = saveRoundTrip();
            String menu = saved == null && made ? menuTakeOutput() : null;
            if (menu == null && made) menu = drawWindow();
            if (menu == null && made) menu = solarWindow();
            if (menu == null && made) menu = ownClicks();
            windowSweep(); // report only: which IC2 machines' windows open and draw
            itemSweep();   // report only: every bridged item used once
            String eat = String.valueOf(RESULT.get("eating"));
            if (made && !eat.matches(".*using true, duration 32, food 10 -> .*left 1, legacy addStats\\(4\\) (\\d+) -> .*") || !eat.endsWith("-> " + (Math.min(20, Integer.parseInt(eat.replaceAll(".*addStats\\(4\\) (\\d+) -> .*", "$1")) + 4)))) { RESULT.put("status", "1.12.2 food: " + eat); return; }
            String pick = String.valueOf(RESULT.get("bronzePickaxe"));
            if (made && !pick.matches("speed on stone 5\\.0, drops stone true, on dirt 1\\.0")) { RESULT.put("status", "1.12.2 tools: " + pick); return; }
            String fx = String.valueOf(RESULT.get("effects"));
            if (made && !(fx.contains("minecraft:speed@1") && fx.contains("ic2:radiation@"))) { RESULT.put("status", "legacy effects didn't reach the player: " + fx); return; }
            String cmd = String.valueOf(RESULT.get("ic2Command"));
            if (made && (cmd.isEmpty() || cmd.contains("Unknown") || cmd.contains("Legacy command failed"))) { RESULT.put("status", "legacy command /ic2: " + cmd); return; }
            String flight = String.valueOf(RESULT.get("flightReset"));
            if (made && !flight.equals("bare 70, after IC2's reset 0")) { RESULT.put("status", "a jetpack's anti-kick reset: " + flight); return; }
            String suit = String.valueOf(RESULT.get("suitDamage"));
            if (made && (!suit.startsWith("damage left ") || suit.startsWith("damage left 10.0") || suit.contains("charge 1.0E7 "))) { RESULT.put("status", "the quantum suit absorbed nothing: " + suit); return; }
            RESULT.put("status", !made ? "macerator produced nothing" : saved != null ? saved : menu != null ? menu : "ok");
        } catch (Throwable t) {
            RESULT.put("status", "error: " + t);
        }
    }

    /** Save the macerator's block entity as the chunk would, load it into a fresh one, and rebuild its legacy tile entity: null if the output survived. */
    private static String saveRoundTrip() throws ReflectiveOperationException {
        var lpos = ((TileEntity) macerator).func_174877_v();
        BlockPos pos = new BlockPos(lpos.func_177958_n(), lpos.func_177956_o(), lpos.func_177952_p());
        var tag = level.getBlockEntity(pos).saveWithFullMetadata(level.registryAccess());
        RESULT.put("savedLegacyKeys", String.valueOf(tag.getCompound("legacy").map(net.minecraft.nbt.CompoundTag::keySet).orElse(null)));
        var fresh = net.minecraft.world.level.block.entity.BlockEntity.loadStatic(pos, level.getBlockState(pos), tag, level.registryAccess());
        var nbt = (legacybridge.v1122.net.minecraft.nbt.NBTTagCompound) LegacyNbt.toLegacy(tag.getCompound("legacy").orElseThrow());
        var rebuilt = TileEntity.func_190200_a(LegacyWorlds.get(level), nbt);
        if (!(fresh instanceof LegacyBridgeBlockEntity) || rebuilt == null) return "reload failed: " + fresh + " / " + rebuilt;
        String before = String.valueOf(slot(macerator, "outputSlot").getClass().getMethod("get").invoke(slot(macerator, "outputSlot")));
        String after = String.valueOf(slot(rebuilt, "outputSlot").getClass().getMethod("get").invoke(slot(rebuilt, "outputSlot")));
        RESULT.put("reloadedMaceratorOutput", after);
        return before.equals(after) ? null : "output lost on reload: " + before + " -> " + after;
    }

    /** Open the macerator's window as a fake player and shift-click its output into the inventory (D17): null if it arrived. */
    private static String menuTakeOutput() throws ReflectiveOperationException {
        var lpos = ((TileEntity) macerator).func_174877_v();
        BlockPos pos = new BlockPos(lpos.func_177958_n(), lpos.func_177956_o(), lpos.func_177952_p());
        var fake = FakePlayerFactory.getMinecraft(level);
        fake.setPos(pos.getX() + 0.5, pos.getY() + 1, pos.getZ() + 0.5);
        var lp = LegacyMenus.player(fake);
        var legacy = container(macerator, lp);
        if (legacy == null) return "no legacy container";
        var menu = new LegacyMenu(0, fake.getInventory(), legacy, lp.field_71071_by, pos, () -> {});
        RESULT.put("menuSlots", menu.slots.size() + " (" + menu.machineSlots + " machine)");
        Object outSlot = slot(macerator, "outputSlot");
        int index = -1;
        for (int i = 0; i < menu.machineSlots; i++) {
            var ms = (LegacySlot) menu.slots.get(i);
            if (!ms.getItem().isEmpty() && BuiltInRegistries.ITEM.getKey(ms.getItem().getItem()).getPath().equals("crushed")) index = i;
        }
        if (index < 0) {
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < menu.machineSlots; i++) sb.append(menu.slots.get(i).getItem()).append(' ');
            return "no output slot in menu: " + sb;
        }
        menu.quickMoveStack(fake, index);
        int got = 0;
        for (var st : fake.getInventory().getNonEquipmentItems()) if (BuiltInRegistries.ITEM.getKey(st.getItem()).getPath().equals("crushed")) got += st.getCount();
        var left = (ItemStack) outSlot.getClass().getMethod("get").invoke(outSlot);
        RESULT.put("menuShiftClick", "player got " + got + ", output slot " + (left.func_190926_b() ? "empty" : left));
        return got == 2 && left.func_190926_b() ? null : "shift-click failed";
    }

    /** Build the macerator's own IC2 window and draw it into a recorder (no game window needed): null if it drew its texture and title. */
    private static String drawWindow() { return drawWindow(macerator, null); }

    /** Draw a legacy window into a recorder (no client needed); returns the blit/text/item calls it made. */
    static List<String> drawCalls(legacybridge.v1122.net.minecraft.client.gui.inventory.GuiContainer gui) {
        List<String> calls = new java.util.ArrayList<>();
        legacybridge.facade.backend.Backend.GuiDraw rec = new legacybridge.facade.backend.Backend.GuiDraw() {
            public void blit(String t, double x0, double y0, double x1, double y1, double u0, double v0, double u1, double v1, int c) { calls.add("blit " + t + " " + (int) x0 + "," + (int) y0 + " " + (int) (x1 - x0) + "x" + (int) (y1 - y0)); }
            public void fill(double x0, double y0, double x1, double y1, int c) { calls.add("fill"); }
            public int text(String s, float x, float y, int c, boolean sh) { calls.add("text " + s); return (int) x + s.length() * 6; }
            public int textWidth(String s) { return s.length() * 6; }
            public void item(ItemStack st, int x, int y) { calls.add("item"); }
            public void itemDecorations(ItemStack st, int x, int y, String t) {}
            public void tooltip(List<String> l, int x, int y) { calls.add("tooltip"); }
            public void push() {} public void pop() {} public void translate(double x, double y) {} public void scale(double x, double y) {}
            public int guiWidth() { return 427; } public int guiHeight() { return 240; } public int guiScale() { return 2; }
            public boolean shiftDown() { return false; } public boolean ctrlDown() { return false; }
        };
        NeoForgeBackend.guiDraw = rec;
        try {
            gui.func_146280_a(legacybridge.v1122.net.minecraft.client.Minecraft.func_71410_x(), 427, 240);
            gui.legacyBridgeBackground(0F, 200, 100);
            gui.legacyBridgeForeground(200, 100);
        } finally {
            NeoForgeBackend.guiDraw = null;
        }
        return calls;
    }

    private static String drawWindow(Object target, String solar) {
        List<String> calls = new java.util.ArrayList<>();
        var fake = FakePlayerFactory.getMinecraft(level);
        try {
            Object g;
            if (solar == null) {
                var m = LegacyMenus.method(target, "getGui", EntityPlayer.class, boolean.class);
                g = m.invoke(target, LegacyMenus.player(fake), false);
            } else {
                var w = LegacyMenus.lastWindow(fake.getUUID());
                var lpos = ((TileEntity) macerator).func_174877_v();
                var pos = new BlockPos(lpos.func_177958_n(), lpos.func_177956_o(), lpos.func_177952_p()).east();
                g = w == null ? null : LegacyMenus.clientGui(LegacyWorlds.get(level).func_175625_s(lpos.func_177974_f()), LegacyMenus.player(fake), LegacyWorlds.get(level), pos, (String) w[0], (Integer) w[1]);
            }
            if (!(g instanceof legacybridge.v1122.net.minecraft.client.gui.inventory.GuiContainer gui)) return "no client window: " + g;
            calls.addAll(drawCalls(gui));
            RESULT.put(solar == null ? "windowClass" : "solarWindowClass", gui.getClass().getName() + " " + gui.getXSize() + "x" + gui.getYSize() + " at " + gui.getGuiLeft() + "," + gui.getGuiTop());
        } catch (Throwable t) {
            Throwable c = t instanceof java.lang.reflect.InvocationTargetException i ? i.getCause() : t;
            LegacyBridgeMod.LOG.error("SMOKE machines: window failed", c);
            return "window failed: " + c;
        }
        RESULT.put(solar == null ? "windowDrawCalls" : "solarWindowDrawCalls", String.join(" | ", calls.subList(0, Math.min(calls.size(), 30))) + (calls.size() > 30 ? " ... (" + calls.size() + ")" : ""));
        return calls.stream().anyMatch(c -> c.startsWith("blit " + (solar == null ? "ic2:textures/gui" : solar))) && calls.stream().anyMatch(c -> c.startsWith("text ")) ? null : "window drew no IC2 texture or no text";
    }

    /** CompactSolars opens its window FML's way (onBlockActivated -> openGui -> IGuiHandler): place a panel, click it, draw the window. */
    private static String solarWindow() {
        var item = (LegacyBridgeBlockItem) BuiltInRegistries.ITEM.getValue(Identifier.fromNamespaceAndPath("compactsolars", "compact_solar_block"));
        var lpos = ((TileEntity) macerator).func_174877_v();
        BlockPos pos = new BlockPos(lpos.func_177958_n(), lpos.func_177956_o(), lpos.func_177952_p()).east();
        Object te = place(level, pos, item, (ItemBlock) item.legacy(), 0);
        RESULT.put("solarTileEntity", String.valueOf(te));
        var fake = FakePlayerFactory.getMinecraft(level);
        fake.setPos(pos.getX() + 0.5, pos.getY() + 1, pos.getZ() + 0.5);
        boolean opened = LegacyMenus.open(fake, pos, Direction.UP, net.minecraft.world.phys.Vec3.atCenterOf(pos));
        RESULT.put("solarOpened", String.valueOf(opened));
        return opened ? drawWindow(null, "compactsolars:") : "solar panel window didn't open";
    }

    /** IC2's own click rules: a personal safe opens for its owner only. */
    private static String ownClicks() throws ReflectiveOperationException {
        var fake = FakePlayerFactory.getMinecraft(level);
        var lp = LegacyMenus.player(fake);
        var at = ((TileEntity) macerator).func_174877_v();
        BlockPos pos = new BlockPos(at.func_177958_n(), at.func_177956_o() + 3, at.func_177952_p());
        var te = (LegacyBridgeBlockItem) BuiltInRegistries.ITEM.getValue(Identifier.fromNamespaceAndPath("ic2", "te"));
        var ib = (ItemBlock) te.legacy();
        Object safe = place(level, pos, te, ib, variant(ib, "ic2.te.personal_chest"));
        var owner = safe.getClass().getMethod("setOwner", com.mojang.authlib.GameProfile.class);
        boolean[] opened = new boolean[2];
        for (int own = 0; own < 2; own++) {
            owner.invoke(safe, own == 1 ? lp.func_146103_bH() : new com.mojang.authlib.GameProfile(new java.util.UUID(1, 2), "Somebody"));
            LegacyMenus.closeLast(fake.getUUID());
            LegacyMenus.open(fake, pos, Direction.UP, net.minecraft.world.phys.Vec3.atCenterOf(pos));
            opened[own] = lp.field_71070_bA != lp.field_71069_bz;
        }
        LegacyMenus.closeLast(fake.getUUID());
        level.removeBlock(pos, false);
        String is = "safe opens for a stranger " + opened[0] + ", for its owner " + opened[1] ;
        RESULT.put("ownClicks", is);
        return !opened[0] && opened[1] ? null : is;
    }

    /** Every bridged item (each variant): a player right-clicks with it in the air, carries it one tick, digs stone with it. Reported, not asserted. */
    private static void itemSweep() {
        var fake = FakePlayerFactory.getMinecraft(level);
        fake.setPos(8.5, level.getMaxY() - 6, 40.5); // in the open air, away from the other checks
        var stone = net.minecraft.world.level.block.Blocks.STONE.defaultBlockState();
        BlockPos dug = new BlockPos(8, level.getMaxY() - 9, 40);
        int stacks = 0, clickers = 0, tickers = 0, diggers = 0, armour = 0;
        LegacyBridgeItem.FAILURES.clear();
        for (var b : LegacyRegistration.bridgedItems()) {
            if (!(b.modern() instanceof LegacyBridgeItem item)) continue;
            if (item.overrides("func_77659_a")) clickers++;
            if (item.overrides("func_77663_a")) tickers++;
            if (item.overrides("func_150893_a")) diggers++;
            for (var l : LegacyContent.subItems(b.legacy())) {
                var stack = LegacyStacks.toModern(l);
                if (stack.isEmpty()) continue;
                stacks++;
                try {
                    fake.setItemInHand(InteractionHand.MAIN_HAND, stack.copy());
                    fake.getMainHandItem().use(level, fake, InteractionHand.MAIN_HAND);
                    var held = fake.getMainHandItem();
                    if (!held.isEmpty()) held.inventoryTick(level, fake, EquipmentSlot.MAINHAND);
                    var worn = stack.get(net.minecraft.core.component.DataComponents.EQUIPPABLE); // right-click put it on, as in play: tick a copy as worn
                    if (worn != null && worn.slot().isArmor()) { armour++; stack.copy().inventoryTick(level, fake, worn.slot()); }
                    if (!held.isEmpty()) { held.getDestroySpeed(stone); held.isCorrectToolForDrops(stone); held.mineBlock(level, stone, dug, fake); }
                } catch (Throwable t) {
                    LegacyBridgeItem.FAILURES.putIfAbsent(b.id() + " (uncaught)", String.valueOf(t));
                }
            }
        }
        fake.setItemInHand(InteractionHand.MAIN_HAND, net.minecraft.world.item.ItemStack.EMPTY);
        var fails = new java.util.TreeMap<String, String>();
        LegacyBridgeItem.FAILURES.forEach((k, v) -> fails.put(k, v.length() > 160 ? v.substring(0, 160) : v));
        RESULT.put("itemSweep", stacks + " item stacks used; items with their own right-click " + clickers + ", tick " + tickers + ", dig speed " + diggers + "; " + armour + " armour stacks worn one tick; " + fails.size() + " failures");
        RESULT.put("itemSweepFailures", fails.toString());
        var pick = new net.minecraft.world.item.ItemStack(BuiltInRegistries.ITEM.getValue(Identifier.fromNamespaceAndPath("ic2", "bronze_pickaxe")));
        RESULT.put("bronzePickaxe", "speed on stone " + pick.getDestroySpeed(stone) + ", drops stone " + pick.isCorrectToolForDrops(stone) + ", on dirt " + pick.getDestroySpeed(net.minecraft.world.level.block.Blocks.DIRT.defaultBlockState()));
        RESULT.put("eating", eating(fake));
        RESULT.put("ic2Command", command(level.getServer(), "ic2"));
        RESULT.put("flightReset", flightReset(fake));
        RESULT.put("suitDamage", suitDamage(fake));
        RESULT.put("effects", effects(fake));
    }

    /** A legacy mod command run from the console (D20 commands): what it printed. */
    static String command(net.minecraft.server.MinecraftServer server, String line) {
        var said = new StringBuilder();
        var source = new net.minecraft.commands.CommandSource() {
            @Override public void sendSystemMessage(net.minecraft.network.chat.Component c) { said.append(c.getString()).append(" | "); }
            @Override public boolean acceptsSuccess() { return true; }
            @Override public boolean acceptsFailure() { return true; }
            @Override public boolean shouldInformAdmins() { return false; }
        };
        server.getCommands().performPrefixedCommand(server.createCommandSourceStack().withSource(source), line);
        return said.length() > 300 ? said.substring(0, 300) : said.toString();
    }

    /** A hungry player eats IC2's terra wart (a 1.12.2 ItemFood): the use starts (32 ticks) and the end eats one (terra wart fills no hunger in IC2). */
    private static String eating(ServerPlayer p) {
        try {
            p.getFoodData().setFoodLevel(10);
            p.setItemInHand(InteractionHand.MAIN_HAND, new net.minecraft.world.item.ItemStack(BuiltInRegistries.ITEM.getValue(Identifier.fromNamespaceAndPath("ic2", "terra_wart")), 2));
            var r = p.getMainHandItem().use(level, p, InteractionHand.MAIN_HAND);
            boolean using = p.isUsingItem();
            int duration = p.getMainHandItem().getUseDuration(p);
            var left = p.getMainHandItem().finishUsingItem(level, p);
            String out = "use " + r + ", using " + using + ", duration " + duration + ", food 10 -> " + p.getFoodData().getFoodLevel() + ", left " + left.getCount();
            p.stopUsingItem();
            int before = p.getFoodData().getFoodLevel();
            LegacyMenus.player(p).func_71024_bL().func_75122_a(4, 0.3F); // what any 1.12.2 ItemFood does when eaten
            out += ", legacy addStats(4) " + before + " -> " + p.getFoodData().getFoodLevel();
            p.setItemInHand(InteractionHand.MAIN_HAND, net.minecraft.world.item.ItemStack.EMPTY);
            p.getFoodData().setFoodLevel(20);
            return out;
        } catch (Throwable t) {
            return "error: " + t;
        }
    }

    /** Legacy code gives a player effects: vanilla speed by name, and the mod's own (IC2 radiation) as a modern effect. */
    private static String effects(ServerPlayer p) {
        try {
            p.removeAllEffects(); // the item sweep's uranium already gave radiation through IC2's own code
            var lp = LegacyMenus.player(p);
            lp.func_70690_d(new legacybridge.v1122.net.minecraft.potion.PotionEffect(legacybridge.v1122.net.minecraft.init.MobEffects.field_76424_c, 200, 1));
            var radiation = (legacybridge.v1122.net.minecraft.potion.Potion) legacybridge.v1122.net.minecraftforge.fml.common.registry.ForgeRegistries.POTIONS.getValue(new legacybridge.v1122.net.minecraft.util.ResourceLocation("ic2", "radiation"));
            if (radiation != null) lp.func_70690_d(new legacybridge.v1122.net.minecraft.potion.PotionEffect(radiation, 200, 0));
            String out = p.getActiveEffects().stream().map(e -> e.getEffect().getRegisteredName() + "@" + e.getAmplifier()).sorted().toList().toString();
            p.removeAllEffects();
            return out;
        } catch (Throwable t) {
            return "error: " + t;
        }
    }

    /** The server's flying-kick count over a player tick: left alone for a bare hover, cleared after IC2's own Platform.resetPlayerInAirTime. */
    private static String flightReset(ServerPlayer p) {
        try {
            var count = net.minecraft.server.network.ServerGamePacketListenerImpl.class.getDeclaredField("aboveGroundTickCount");
            count.setAccessible(true);
            LegacyPlayerTick.onServer(p, false); // clears anything an earlier section left
            count.setInt(p.connection, 70);
            LegacyPlayerTick.onServer(p, false);
            int bare = count.getInt(p.connection);
            Object platform = Class.forName("ic2.core.IC2", true, macerator.getClass().getClassLoader()).getField("platform").get(null);
            platform.getClass().getMethod("resetPlayerInAirTime", EntityPlayer.class).invoke(platform, LegacyMenus.player(p));
            LegacyPlayerTick.onServer(p, false);
            return "bare " + bare + ", after IC2's reset " + count.getInt(p.connection);
        } catch (Throwable t) {
            return "error: " + t;
        }
    }

    /** The quantum chestplate (Forge ISpecialArmor). */
    private static String suitDamage(ServerPlayer p) { return suitDamage(p, "quantum_chestplate", 1.0e7); }

    /** A player in a charged IC2 chestplate is hit for 10 points by a cactus (generic damage bypasses armour; IC2's nano suit honours that): how much is left after the suit, and its charge after. */
    static String suitDamage(ServerPlayer p, String id, double full) { return suitDamage(p, "ic2", id, full); }

    static String suitDamage(ServerPlayer p, String namespace, String id, double full) {
        try {
            var item = BuiltInRegistries.ITEM.getValue(Identifier.fromNamespaceAndPath(namespace, id));
            var l = LegacyStacks.toLegacy(new net.minecraft.world.item.ItemStack(item));
            var nbt = new legacybridge.v1122.net.minecraft.nbt.NBTTagCompound();
            nbt.func_74780_a("charge", full);
            l.func_77982_d(nbt);
            p.setItemSlot(EquipmentSlot.CHEST, LegacyStacks.toModern(l));
            // the damage event the game fires before armour (a fake player ignores real damage)
            var event = new net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent(p, new net.neoforged.neoforge.common.damagesource.DamageContainer(p.damageSources().cactus(), 10F));
            LegacyArmor.onIncomingDamage(event);
            float bare = event.getAmount();
            var after = LegacyStacks.toLegacy(p.getItemBySlot(EquipmentSlot.CHEST));
            double charge = after == null || after.func_77978_p() == null ? -1 : after.func_77978_p().func_74769_h("charge");
            p.setItemSlot(EquipmentSlot.CHEST, net.minecraft.world.item.ItemStack.EMPTY);
            return "damage left " + bare + " of 10, suit charge " + charge + " (was " + full + ")";
        } catch (Throwable t) {
            return "error: " + t;
        }
    }

    /** Every IC2 te variant: place it, open its container as a modern menu, draw its own window into a recorder. Reported, not asserted. */
    private static void windowSweep() {
        var te = (LegacyBridgeBlockItem) BuiltInRegistries.ITEM.getValue(Identifier.fromNamespaceAndPath("ic2", "te"));
        var legacyItem = (ItemBlock) te.legacy();
        var fake = FakePlayerFactory.getMinecraft(level);
        var lp = LegacyMenus.player(fake);
        Map<String, String> fails = new java.util.TreeMap<>();
        int ok = 0, none = 0, n = 0;
        for (var v : LegacyContent.variants(legacyItem, "ic2", "te")) {
            if (v.key() == null || v.key().endsWith(".invalid")) continue;
            String name = v.key().substring(v.key().lastIndexOf('.') + 1);
            BlockPos pos = new BlockPos(n % 16, level.getMaxY() - 12, n / 16);
            n++;
            try {
                Object t = place(level, pos, te, legacyItem, v.meta());
                if (t == null) { fails.put(name, "no tile entity"); continue; }
                var c = container(t, lp);
                if (c == null) { none++; continue; } // no window
                new LegacyMenu(0, fake.getInventory(), c, lp.field_71071_by, pos, () -> {});
                String r = drawWindow(t, null);
                if (r == null) ok++; else fails.put(name, r.length() > 120 ? r.substring(0, 120) : r);
            } catch (Throwable e) {
                fails.put(name, String.valueOf(e).substring(0, Math.min(120, String.valueOf(e).length())));
            }
        }
        RESULT.put("windowSweep", ok + " windows ok, " + none + " without a window, " + fails.size() + " failed");
        RESULT.put("windowSweepFailures", fails.toString());
    }

    static int variant(legacybridge.v1122.net.minecraft.item.Item item, String key) {
        for (var v : LegacyContent.variants(item, "ic2", "te")) if (key.equals(v.key())) return v.meta();
        throw new IllegalStateException("no IC2 te variant " + key);
    }

    static Object place(ServerLevel level, BlockPos pos, LegacyBridgeBlockItem item, ItemBlock legacy, int meta) { return place(level, pos, item, legacy, meta, null); }

    /** As a player placing it (blocks that remember their placer, ProjectEX's links). */
    static Object place(ServerLevel level, BlockPos pos, LegacyBridgeBlockItem item, ItemBlock legacy, int meta, net.minecraft.world.entity.player.Player placer) {
        var block = (LegacyBridgeBlock) item.getBlock();
        level.removeBlockEntity(pos); // the last run's machine still holds what it was given
        level.setBlock(pos, block.defaultBlockState().setValue(block.meta(), meta), 3);
        LegacyMachines.placeLegacy(level, pos, Direction.UP, legacy, new ItemStack(legacy, 1, meta), placer);
        return LegacyWorlds.get(level).func_175625_s(new legacybridge.v1122.net.minecraft.util.math.BlockPos(pos.getX(), pos.getY(), pos.getZ()));
    }

    static Object slot(Object te, String name) throws ReflectiveOperationException {
        for (Class<?> c = te.getClass(); c != null; c = c.getSuperclass()) {
            try { var f = c.getDeclaredField(name); f.setAccessible(true); return f.get(te); } catch (NoSuchFieldException ignored) { }
        }
        throw new NoSuchFieldException(name + " on " + te.getClass());
    }

    /** A tile entity's window as IC2 makes it (getGuiContainer), without the click, or null if it has none. */
    static legacybridge.v1122.net.minecraft.inventory.Container container(Object te, legacybridge.facade.world.BridgedPlayer lp) {
        var m = LegacyMenus.method(te, "getGuiContainer", EntityPlayer.class);
        if (m == null) return null;
        try {
            return (legacybridge.v1122.net.minecraft.inventory.Container) m.invoke(te, lp);
        } catch (ReflectiveOperationException | RuntimeException e) {
            LegacyBridgeMod.LOG.error("legacy container for {} failed", te, e instanceof java.lang.reflect.InvocationTargetException i ? i.getCause() : e);
            return null;
        }
    }
}
