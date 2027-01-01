package legacybridge.backend;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;

import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import legacybridge.v1122.net.minecraft.entity.EntityLiving;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.AABB;

/** Multiplayer, what mods draw on the thing looked at: a jar's aspects through Thaumcraft's goggles, ProjectE's transmutation preview (DrawBlockHighlightEvent), and an item's aspects in the inventory's tooltip (RenderTooltipEvent). */
final class LegacyMpLabels {
    private LegacyMpLabels() {}

    private static final BlockPos AT = LegacyMultiplayerTest.BASE.offset(-20, 1, 45), JAR = AT.offset(0, 1, -2);
    static final int CRUMBS = 345, STAGE = 18;
    /** Blocks that make their own crumbs, each hit and broken in turn. */
    static final String[] CRUMBLY = {"buildcrafttransport:pipe_wood_item", "logisticspipes:pipe_basic", "enderstorage:ender_storage", "ic2:te"};
    static final int LENGTH = CRUMBS + STAGE * CRUMBLY.length + 5;

    static boolean loaded() { return BuiltInRegistries.ITEM.containsKey(Identifier.fromNamespaceAndPath("thaumcraft", "goggles")); }

    static void server(ServerPlayer sp, int t, Map<String, Object> out) throws Throwable {
        var l = sp.level();
        if (t == 0) {
            for (var p : BlockPos.betweenClosed(AT.offset(-3, -1, -5), AT.offset(3, 4, 3)))
                l.setBlock(p, (p.getY() < AT.getY() || p.getZ() < AT.getZ() - 3 ? Blocks.STONE : Blocks.AIR).defaultBlockState(), 2);
            l.setBlock(JAR.below(), Blocks.STONE.defaultBlockState(), 2);
            l.setBlock(JAR, BuiltInRegistries.BLOCK.getValue(Identifier.fromNamespaceAndPath("thaumcraft", "jar_normal")).defaultBlockState(), 3);
            sp.getInventory().clearContent();
            sp.setItemSlot(EquipmentSlot.HEAD, new ItemStack(BuiltInRegistries.ITEM.getValue(Identifier.fromNamespaceAndPath("thaumcraft", "goggles"))));
            sp.connection.teleport(AT.getX() + 0.5, AT.getY(), AT.getZ() + 0.5, 180F, 10F);
        }
        if (t == 5) {
            var te = ((LegacyBridgeBlockEntity) l.getBlockEntity(JAR)).legacy();
            var aspect = Class.forName("thaumcraft.api.aspects.Aspect", true, te.getClass().getClassLoader());
            out.put("labelLeft", String.valueOf(te.getClass().getMethod("addToContainer", aspect, int.class).invoke(te, aspect.getField("WATER").get(null), 37)));
        }
        if (t == 60) {
            l.setBlock(JAR, Blocks.COBBLESTONE.defaultBlockState(), 3);
            BuiltInRegistries.ITEM.getOptional(Identifier.fromNamespaceAndPath("projecte", "item.pe_philosophers_stone")).ifPresent(i -> { sp.getInventory().setSelectedSlot(0); sp.connection.send(new net.minecraft.network.protocol.game.ClientboundSetHeldSlotPacket(0)); sp.getInventory().setItem(0, new ItemStack(i)); });
        }
        if (t == 135 && BuiltInRegistries.BLOCK.containsKey(Identifier.fromNamespaceAndPath("tconstruct", "wooden_hopper"))) {
            var at = AT.offset(1, 0, -1);
            l.setBlock(at, BuiltInRegistries.BLOCK.getValue(Identifier.fromNamespaceAndPath("tconstruct", "wooden_hopper")).defaultBlockState(), 3);
        }
        if (t == 140) {
            var at = AT.offset(1, 0, -1);
            ((legacybridge.v1122.net.minecraft.tileentity.TileEntityHopper) ((LegacyBridgeBlockEntity) l.getBlockEntity(at)).legacy()).func_70299_a(0, LegacyStacks.toLegacy(new ItemStack(Items.IRON_INGOT, 3)));
            LegacyMenus.open(sp, at, Direction.UP, net.minecraft.world.phys.Vec3.atCenterOf(at));
        }
        if (t == 170) sp.closeContainer();
        if (t == 172) { // two Tinkers frames on the wall (one glass, which hides behind what it shows) and an arrow of cobalt: what they are goes along with their spawn
            for (int i = 0; i < 2; i++) {
                var hung = LegacySmokeEvents.hang(l, sp, AT.offset(i == 0 ? -1 : 1, 1, -4), Direction.SOUTH, i == 0 ? 3 : 6);
                ((legacybridge.v1122.net.minecraft.entity.item.EntityItemFrame) hung.legacy()).func_82334_a(LegacyStacks.toLegacy(new ItemStack(i == 0 ? Items.DIAMOND_SWORD : Items.GOLDEN_APPLE)));
            }
            sp.getInventory().clearContent();
            var stack = LegacySmokeTinkers.showcaseStack("tconstruct:arrow");
            var c = Class.forName("slimeknights.tconstruct.tools.common.entity.EntityArrow", true, ((LegacyBridgeItem) stack.getItem()).legacy().getClass().getClassLoader());
            var arrow = (legacybridge.v1122.net.minecraft.entity.projectile.EntityArrow) c.getConstructor(legacybridge.v1122.net.minecraft.world.World.class, double.class, double.class, double.class).newInstance(LegacyWorlds.get(l), AT.getX() + 0.5, AT.getY() + 1.2, AT.getZ() - 1.5);
            var projectile = c.getField("tinkerProjectile").get(arrow);
            projectile.getClass().getMethod("setItemStack", legacybridge.v1122.net.minecraft.item.ItemStack.class).invoke(projectile, LegacyStacks.toLegacy(stack));
            out.put("labelArrowSpawned", LegacyWorlds.get(l).func_72838_d(arrow));
        }
        if (t == 230) { // dressed mobs, a spider, and mods' armour on armour stands, all standing still
            for (var e : l.getEntitiesOfClass(LegacyBridgeEntity.class, new AABB(AT).inflate(6))) e.discard();
            for (var p : BlockPos.betweenClosed(AT.offset(-3, 0, -2), AT.offset(3, 2, 3))) l.setBlock(p, Blocks.AIR.defaultBlockState(), 2);
            sp.connection.teleport(AT.getX() + 0.5, AT.getY(), AT.getZ() + 2.5, 180F, 12F);
            String[] mobs = {"cultistknight", "pech", "mindspider", "cultistcleric"};
            for (int i = 0; i < mobs.length; i++) {
                var m = (LegacyBridgeEntity) BuiltInRegistries.ENTITY_TYPE.getValue(Identifier.fromNamespaceAndPath("thaumcraft", mobs[i])).create(l, net.minecraft.world.entity.EntitySpawnReason.COMMAND);
                m.snapTo(AT.getX() - 1.5 + i * 1.3, AT.getY(), AT.getZ() - 1.5, 0F, 0F);
                l.addFreshEntity(m);
                var living = (EntityLiving) m.legacy();
                living.field_70714_bg.field_75782_a.clear();
                living.field_70715_bh.field_75782_a.clear();
                if (i == 1) living.func_184611_a(legacybridge.v1122.net.minecraft.util.EnumHand.MAIN_HAND, LegacyStacks.toLegacy(new ItemStack(Items.BOW)));
                DRESSED[i] = living;
            }
            String[][] suits = {{"thaumcraft:fortress_helm", "thaumcraft:fortress_chest", "thaumcraft:fortress_legs", ""}, {"aether_legacy:zanite_helmet", "aether_legacy:zanite_chestplate", "aether_legacy:zanite_leggings", "aether_legacy:zanite_boots"}, {"", "thaumcraft:cloth_chest", "thaumcraft:cloth_legs", "thaumcraft:cloth_boots"}};
            var slots = new EquipmentSlot[] {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
            for (int i = 0; i < suits.length; i++) {
                var stand = new net.minecraft.world.entity.decoration.ArmorStand(l, AT.getX() - 1.5 + i * 2, AT.getY(), AT.getZ() - 0.4);
                for (int k = 0; k < 4; k++) if (!suits[i][k].isEmpty()) BuiltInRegistries.ITEM.getOptional(Identifier.parse(suits[i][k])).ifPresentOrElse(LegacyMpLabels.wear(stand, slots[k]), LegacyMpLabels.missing(out, suits[i][k]));
                l.addFreshEntity(stand);
            }
        }
        if (t == 262) DRESSED[0].func_184609_a(legacybridge.v1122.net.minecraft.util.EnumHand.MAIN_HAND);
        if (t == 332) for (var e : l.getEntitiesOfClass(net.minecraft.world.entity.Entity.class, new AABB(AT).inflate(6))) if (e instanceof LegacyBridgeEntity || e instanceof net.minecraft.world.entity.decoration.ArmorStand) e.discard();
        if (t == 296 || t == 332) { // up to the eyes in IC2's coolant: its own fog
            var fluid = t == 296 ? BuiltInRegistries.BLOCK.stream().filter(b -> b instanceof LegacyBridgeBlock && BuiltInRegistries.BLOCK.getKey(b).toString().matches("ic2:.*coolant")).findFirst().orElse(null) : null;
            if (fluid != null) out.put("labelFogIn", BuiltInRegistries.BLOCK.getKey(fluid).toString());
            for (var pos : BlockPos.betweenClosed(sp.blockPosition().offset(-1, 0, -1), sp.blockPosition().offset(1, 2, 1)))
                if (fluid != null ? l.getBlockState(pos).isAir() : l.getBlockState(pos).getBlock() instanceof LegacyBridgeBlock b && BuiltInRegistries.BLOCK.getKey(b).getNamespace().equals("ic2"))
                    l.setBlock(pos.immutable(), fluid != null ? fluid.defaultBlockState() : Blocks.AIR.defaultBlockState(), 2);
        }
        if (t == 335) sp.getInventory().clearContent();
        if (t == CRUMBS - 5) for (var p : BlockPos.betweenClosed(AT.offset(-3, 0, -3), AT.offset(3, 4, 3))) l.setBlock(p, Blocks.AIR.defaultBlockState(), 2); // the coolant spread
        if (t == CRUMBS - 5) sp.connection.teleport(AT.getX() + 0.5, AT.getY(), AT.getZ() + 0.5, 180F, 4F);
        if (t >= CRUMBS && (t - CRUMBS) % STAGE == 0) {
            l.setBlock(JAR, Blocks.AIR.defaultBlockState(), 3);
            l.setBlock(JAR.below(), Blocks.STONE.defaultBlockState(), 2);
            int i = (t - CRUMBS) / STAGE;
            if (i < CRUMBLY.length) BuiltInRegistries.ITEM.getOptional(Identifier.parse(CRUMBLY[i])).ifPresentOrElse(item -> {
                var stack = LegacyStacks.toModern(new legacybridge.v1122.net.minecraft.item.ItemStack(LegacyStacks.toLegacy(new ItemStack(item)).func_77973_b(), 1, CRUMBLY[i].equals("ic2:te") ? 3 : 0)); // te 3: a generator
                sp.getInventory().setSelectedSlot(0);
                sp.getInventory().setItem(0, stack);
                sp.gameMode.useItemOn(sp, l, stack, net.minecraft.world.InteractionHand.MAIN_HAND, new net.minecraft.world.phys.BlockHitResult(net.minecraft.world.phys.Vec3.atCenterOf(JAR.below()).add(0, 0.5, 0), Direction.UP, JAR.below(), false));
                sp.getInventory().setItem(0, ItemStack.EMPTY);
                out.put("labelCrumbs_" + CRUMBLY[i], BuiltInRegistries.BLOCK.getKey(l.getBlockState(JAR).getBlock()).toString());
            }, () -> out.put("labelNoCrumbs", CRUMBLY[i]));
        }
    }

    private static final EntityLiving[] DRESSED = new EntityLiving[4];
    private static java.util.function.Consumer<net.minecraft.world.item.Item> wear(net.minecraft.world.entity.LivingEntity who, EquipmentSlot slot) { return i -> who.setItemSlot(slot, new ItemStack(i)); }
    private static Runnable missing(Map<String, Object> out, String id) { return () -> out.merge("labelNoArmour", id, (a, b) -> a + ", " + b); }

    static final class Client {
        /** The game's own inventory with a tooltip where the pointer would be. */
        private static final class Hover extends net.minecraft.client.gui.screens.inventory.InventoryScreen {
            Hover(net.minecraft.world.entity.player.Player p) { super(p); }
            @Override public void extractRenderState(net.minecraft.client.gui.GuiGraphicsExtractor g, int mouseX, int mouseY, float a) {
                super.extractRenderState(g, mouseX, mouseY, a);
                g.setTooltipForNextFrame(minecraft.font, new ItemStack(Items.IRON_INGOT), 20, 60);
            }
        }

        private static String looked;
        private static int looking;
        private static java.lang.reflect.Field tags; // Thaumcraft's "aspects without holding shift": no key can be held here

        static void client(net.minecraft.client.Minecraft mc, int t, Map<String, Object> out) {
            if (t == 40) mc.gui.toastManager().clear();
            if (t >= CRUMBS && mc.level.getBlockState(JAR).getBlock() instanceof LegacyBridgeBlock b && mc.hitResult instanceof net.minecraft.world.phys.BlockHitResult hit && hit.getBlockPos().equals(JAR)) {
                String id = BuiltInRegistries.BLOCK.getKey(b).toString();
                if (id.equals(looked) ? ++looking == 5 : (looking = 0) > 0) { // as the game does for a block being dug and broken
                    LegacyParticles.Client.added = 0;
                    mc.level.addBreakingBlockEffects(JAR, hit.getDirection(), false);
                    int hits = LegacyParticles.Client.added;
                    mc.level.addDestroyBlockEffect(JAR, mc.level.getBlockState(JAR));
                    out.put("labelCrumbs_" + id, List.of(hits, LegacyParticles.Client.added - hits));
                } else if (looking == 7) LegacyMultiplayerTest.Client.shot(mc);
                looked = id;
            }
            if (t == 45) { out.put("labelJar", texts()); LegacyMultiplayerTest.Client.shot(mc); }
            if (t == 85) { out.put("labelPreview", LegacyWorldLast.highlightQuads); LegacyMultiplayerTest.Client.shot(mc); }
            if (t == 95) {
                try {
                    var cl = ((LegacyBridgeItem) BuiltInRegistries.ITEM.getValue(Identifier.fromNamespaceAndPath("thaumcraft", "goggles"))).legacy().getClass().getClassLoader();
                    tags = Class.forName("thaumcraft.common.config.ModConfig$CONFIG_GRAPHICS", true, cl).getField("showTags");
                    tags.setBoolean(null, true);
                } catch (ReflectiveOperationException e) { out.put("error@labels", e.toString()); return; }
                mc.gui.setScreen(new Hover(mc.player));
                try {
                    var cl = tags.getDeclaringClass().getClassLoader();
                    var list = Class.forName("thaumcraft.common.lib.crafting.ThaumcraftCraftingManager", true, cl).getMethod("getObjectTags", legacybridge.v1122.net.minecraft.item.ItemStack.class).invoke(null, LegacyStacks.toLegacy(new ItemStack(Items.IRON_INGOT)));
                    out.put("labelAspects", String.valueOf(list == null ? 0 : list.getClass().getMethod("size").invoke(list)));
                } catch (ReflectiveOperationException e) { out.put("labelAspects", e.toString()); }
            }
            if (t == 110) LegacyGuiDraw.RECENT_TEXT.clear();
            if (t == 120) { out.put("labelTooltip", new java.util.TreeSet<>(LegacyGuiDraw.RECENT_TEXT).toString()); LegacyMultiplayerTest.Client.shot(mc); }
            if (t == 130 && tags != null) {
                try { tags.setBoolean(null, false); } catch (IllegalAccessException e) { out.put("error@labels", e.toString()); }
                mc.gui.setScreen(null);
            }
            if (t == 215) {
                var all = new java.util.TreeSet<String>();
                for (var e : mc.level.getEntitiesOfClass(LegacyBridgeEntity.class, new AABB(AT).inflate(6)))
                    if (!(e.legacy() instanceof legacybridge.v1122.net.minecraft.entity.EntityLivingBase)) try { all.add(seen(mc, e)); } catch (ReflectiveOperationException | RuntimeException x) { all.add(e.getType() + " " + x); }
                out.put("labelSpawned", List.copyOf(all));
                LegacyMultiplayerTest.Client.shot(mc);
            }
            if (t == 250) out.put("labelFogBefore", LegacyClientEvents.fogDensity); // well before the coolant (296): a busy machine's client lags the server
            if (t == 315) { out.put("labelFog", LegacyClientEvents.fogDensity); LegacyMultiplayerTest.Client.shot(mc); }
            if (t == 250) {
                var all = new TreeMap<String, Object>();
                for (var e : mc.level.getEntitiesOfClass(LegacyBridgeEntity.class, new AABB(AT).inflate(6))) {
                    var state = (LegacyEntityRenderer.State) mc.getEntityRenderDispatcher().getRenderer(e).createRenderState(e, 1F);
                    all.put(e.legacy().getClass().getSimpleName(), state.quads.stream().collect(java.util.stream.Collectors.groupingBy(q -> q.texture(), TreeMap::new, java.util.stream.Collectors.counting())) + " items " + state.items.size());
                }
                out.put("labelDressed", all);
                out.put("labelArmour", new TreeMap<>(LegacyArmorLooks.DRAWN));
                LegacyMultiplayerTest.Client.shot(mc);
            }
            if (t >= 262 && t < 285) for (var e : mc.level.getEntitiesOfClass(LegacyBridgeEntity.class, new AABB(AT).inflate(6)))
                if (e.legacy() instanceof legacybridge.v1122.net.minecraft.entity.EntityLivingBase living && living.field_70733_aJ > 0) out.merge("labelSwing", e.legacy().getClass().getSimpleName(), (a, b) -> a.toString().contains(b.toString()) ? a : a + ", " + b);
            if (t == 160 && mc.gui.screen() instanceof LegacyScreen s) {
                out.put("labelHopper", (s.gui == null ? "no window" : s.gui.getClass().getSimpleName()) + " " + s.getMenu().slots.size() + " slots, first at " + s.getMenu().slots.get(0).x + " with " + s.getMenu().slots.get(0).getItem().getCount());
                LegacyMultiplayerTest.Client.shot(mc);
            }
        }

        /** What this client knows of the entity, and how much of it is drawn. */
        private static String seen(net.minecraft.client.Minecraft mc, LegacyBridgeEntity e) throws ReflectiveOperationException {
            var state = (LegacyEntityRenderer.State) mc.getEntityRenderDispatcher().getRenderer(e).createRenderState(e, 1F);
            String drawn = ", " + state.quads.size() + " quads " + state.quads.stream().map(q -> q.texture()).distinct().toList() + " and " + state.items.size() + " items";
            if (e.legacy() instanceof legacybridge.v1122.net.minecraft.entity.item.EntityItemFrame f) return f.getClass().getMethod("getType").invoke(f) + " " + f.func_174811_aO() + " " + f.func_82335_i().func_82833_r() + drawn;
            var projectile = e.legacy().getClass().getField("tinkerProjectile").get(e.legacy());
            var stack = (legacybridge.v1122.net.minecraft.item.ItemStack) projectile.getClass().getMethod("getItemStack").invoke(projectile);
            return "arrow " + stack.func_82833_r() + drawn;
        }

        private static List<String> texts() { return LegacyWorldLast.drawn; }
    }
}
