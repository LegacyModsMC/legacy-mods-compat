package legacybridge.backend;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;

import java.util.LinkedHashMap;
import java.util.Map;
import com.mojang.authlib.GameProfile;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.UUID;
import legacybridge.v1122.net.minecraft.nbt.NBTTagCompound;
import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.common.util.FakePlayer;

/**
 * Fixes from the play test of 5 Dec 2026, each with an assertion: pick block of IC2 ores gives the right variant (Jade named them basalt),
 * and 1.12 harvest tool + level (Iridium Source platina ore needs an iron pickaxe, IC2 copper a stone one, a block with no level drops by hand).
 */
final class LegacySmokeFixes {
    private LegacySmokeFixes() {}

    static final Map<String, String> RESULT = new LinkedHashMap<>();
    private static final BlockPos BASE = new BlockPos(1024, 0, 1024);

    static void finish(ServerLevel level) {
        try {
            var fake = net.neoforged.neoforge.common.util.FakePlayerFactory.getMinecraft(level);
            fake.setGameMode(net.minecraft.world.level.GameType.SURVIVAL);
            BlockPos origin = BASE.offset(0, level.getMaxY() - 6, 0);
            for (var e : level.getEntitiesOfClass(net.minecraft.world.entity.Entity.class, new AABB(origin).inflate(24), e -> !(e instanceof net.minecraft.world.entity.player.Player))) e.discard(); // the world is kept: an earlier run cut short leaves its mobs
            for (var p : BlockPos.betweenClosed(origin.offset(-2, -1, -2), origin.offset(8, 4, 6))) level.setBlock(p, Blocks.AIR.defaultBlockState(), 3);
            for (var p : BlockPos.betweenClosed(origin.offset(-2, -1, -2), origin.offset(8, -1, 6))) level.setBlock(p, Blocks.STONE.defaultBlockState(), 3);
            fake.snapTo(origin.getX() + 0.5, origin.getY(), origin.getZ() + 3.5, 0F, 0F);
            var pos = origin.offset(0, 0, 0);
            pickBlock(level, pos);
            pickMachines(level, pos);
            var res = block("ic2", "resource");
            var platina = block("iridiumsource", "ore_overworld");
            if (platina != null) {
                RESULT.put("platinaWood", drops(level, fake, pos, platina, 0, Items.WOODEN_PICKAXE) == 0 ? "ok" : "FAIL drops with a wooden pickaxe");
                RESULT.put("platinaHand", drops(level, fake, pos, platina, 0, null) == 0 ? "ok" : "FAIL drops by hand");
                RESULT.put("platinaStone", drops(level, fake, pos, platina, 0, Items.STONE_PICKAXE) == 0 ? "ok" : "FAIL drops with a stone pickaxe (needs iron)");
                RESULT.put("platinaIron", drops(level, fake, pos, platina, 0, Items.IRON_PICKAXE) > 0 ? "ok" : "FAIL no drop with an iron pickaxe" + why(platina, 0, Items.IRON_PICKAXE));
            }
            if (res != null) {
                RESULT.put("copperWood", drops(level, fake, pos, res, 1, Items.WOODEN_PICKAXE) == 0 ? "ok" : "FAIL drops with a wooden pickaxe");
                RESULT.put("copperStone", drops(level, fake, pos, res, 1, Items.STONE_PICKAXE) > 0 ? "ok" : "FAIL no drop with a stone pickaxe" + why(res, 1, Items.STONE_PICKAXE));
            }
            noLevel(level, fake, pos);
            craftingStation(level);
            generatorBattery(level);
            livePlayer(level);
            newerItems(level, pos);
            playerStats(level, pos);
            nothingLost(level, pos);
            serverApi(level, pos);
            packRescan(level.getServer());
            slotFollowsNbt();
            blockReads(level, pos);
            farChunk(level, pos);
            chunkProvider(level);
            dungeonChest(level, pos);
            cauldron(level, pos);
            hooks(level, fake, pos);
            remembered(level);
            failedSave(level, pos);
            silentHooks(level, pos);
            if (legacybridge.v1122.net.minecraftforge.fml.common.Loader.isModLoaded("thaumcraft")) { // a map showed "biome.thaumcraft.magical_forest"
                var name = LegacyClientAssets.biomeNames().get("biome.thaumcraft.magical_forest");
                RESULT.put("biomeName", name != null && name.getAsString().equals("Magical Forest") ? "ok" : "FAIL " + name);
            }
            LegacySmokeCombat.run(level, pos, RESULT);
        } catch (Throwable t) {
            RESULT.put("error", t.toString());
            LegacyBridgeMod.LOG.error("SMOKE fixes failed", t);
        }
        RESULT.put("status", RESULT.containsKey("error") || RESULT.values().stream().anyMatch(v -> v.startsWith("FAIL")) ? "failed" : "ok");
    }

    /** 1.12.2 hooks nothing called (K84): special armour's points on the bar, a mod's axe on a raised shield, isPassable in a mob's path. */
    private static void silentHooks(ServerLevel level, BlockPos pos) {
        var bad = new ArrayList<String>();
        int axes = 0, armours = 0;
        for (var b : LegacyRegistration.bridgedItems()) {
            var weapon = new ItemStack(b.modern()).get(DataComponents.WEAPON);
            boolean axe = b.legacy() instanceof legacybridge.v1122.net.minecraft.item.ItemAxe;
            if (axe && b.modern() instanceof LegacyBridgeItem) { axes++; if (weapon == null || weapon.disableBlockingForSeconds() != 5F || weapon.itemDamagePerAttack() != 0) bad.add(b.id() + " has " + weapon); }
            else if (b.legacy() instanceof legacybridge.v1122.net.minecraft.item.ItemSword && weapon != null) bad.add("a sword, " + b.id() + ", has " + weapon);
        }
        var p = new LegacySmokeCombat.Victim(level, pos, 7);
        var zombie = LegacySmokeCombat.spawn(level, pos.offset(0, 0, 1), EntityTypes.ZOMBIE); // in front: the player looks south
        for (String name : new String[] {"zanite_sword", "zanite_axe"}) {
            var held = BuiltInRegistries.ITEM.getOptional(Identifier.fromNamespaceAndPath("aether_legacy", name)).orElse(null);
            if (held == null) continue;
            zombie.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(held));
            p.raiseShield();
            p.damageCooldownTime = 0;
            p.hurtServer(level, level.damageSources().mobAttack(zombie), 4F);
            boolean down = p.getCooldowns().isOnCooldown(new ItemStack(Items.SHIELD));
            if (down != name.endsWith("_axe") || p.getHealth() != 20F) bad.add(name + " on a raised shield: disabled " + down + ", health " + p.getHealth());
            p.stopUsingItem();
        }
        zombie.discard();
        RESULT.put("axesBreakShields", bad.isEmpty() && axes > 0 ? "ok (" + axes + " axes)" : "FAIL " + axes + " axes, " + bad);

        bad.clear();
        for (var b : LegacyRegistration.bridgedItems()) {
            if (!(b.legacy() instanceof legacybridge.v1122.net.minecraftforge.common.ISpecialArmor special) || !(b.legacy() instanceof legacybridge.v1122.net.minecraft.item.ItemArmor armour)) continue;
            armours++;
            var slot = net.minecraft.world.entity.EquipmentSlot.valueOf(armour.field_77881_a.name());
            var stack = new ItemStack(b.modern());
            p.setItemSlot(slot, stack);
            int own;
            try { own = special.getArmorDisplay(LegacyMenus.player(p), LegacyStacks.toLegacy(stack), armour.field_77881_a.func_188454_b()); }
            catch (RuntimeException | LinkageError e) { bad.add(b.id() + " " + e); continue; }
            finally { p.setItemSlot(slot, ItemStack.EMPTY); }
            p.setItemSlot(slot, stack);
            int shown = LegacyArmor.display(p);
            if (shown != own + armour.field_77879_b) bad.add(b.id() + " shows " + shown + ", its own " + own + " and " + armour.field_77879_b);
            if (stack.getAttributeModifiers().modifiers().stream().anyMatch(m -> m.attribute().equals(net.minecraft.world.entity.ai.attributes.Attributes.ARMOR))) bad.add(b.id() + " has armour points of its own too: counted twice");
            p.setItemSlot(slot, ItemStack.EMPTY);
        }
        RESULT.put("armourPoints", bad.isEmpty() && armours > 0 ? "ok (" + armours + " pieces)" : "FAIL " + armours + " pieces, " + bad);

        bad.clear();
        var type = net.minecraft.world.level.pathfinder.PathType.class;
        // the Aether's wall and IC2's fence extend neither BlockWall nor BlockFence, so 1.12.2 too called them blocked
        String[][] want = {{"hatchery:nest", "OPEN"}, {"hatchery:nursery_block", "BLOCKED"}, {"openblocks:path", "OPEN"}, {"aether_legacy:holystone_wall", "BLOCKED"}, {"aether_legacy:skyroot_fence", "FENCE"},
                {"aether_legacy:skyroot_fence_gate", "FENCE"}, {"ic2:fence", "BLOCKED"}, {"thaumcraft:paving_stone_travel", "BLOCKED"}, {"thaumcraft:hungry_chest", "BLOCKED"}, {"ic2:resource", "BLOCKED"}};
        int asked = 0;
        for (var w : want) {
            if (!(BuiltInRegistries.BLOCK.getOptional(Identifier.parse(w[0])).orElse(null) instanceof LegacyBridgeBlock block)) continue;
            asked++;
            level.setBlock(pos, block.defaultBlockState(), 2);
            var region = new net.minecraft.world.level.PathNavigationRegion(level, pos.offset(-1, -1, -1), pos.offset(1, 1, 1)); // what a mob's path search reads
            var got = level.getBlockState(pos).getBlockPathType(region, pos, null);
            if (got != Enum.valueOf(type, w[1])) bad.add(w[0] + " is " + got + ", want " + w[1]);
        }
        var gate = block("aether_legacy", "skyroot_fence_gate");
        if (gate != null) {
            level.setBlock(pos, gate.defaultBlockState().setValue(gate.meta(), 4), 2); // open
            if (level.getBlockState(pos).getBlockPathType(level, pos, null) != net.minecraft.world.level.pathfinder.PathType.OPEN) bad.add("an open gate is " + level.getBlockState(pos).getBlockPathType(level, pos, null));
        }
        level.setBlock(pos, Blocks.AIR.defaultBlockState(), 2);
        RESULT.put("blockPaths", bad.isEmpty() && asked > 0 ? "ok (" + asked + " blocks)" : "FAIL " + asked + " blocks, " + bad);
    }

    /** setWaterLevel (Thaumcraft's water jug and robes, ProjectE's Evertide amulet) on the game's own cauldron, which today is two blocks. */
    private static void cauldron(ServerLevel level, BlockPos pos) {
        level.setBlock(pos, Blocks.CAULDRON.defaultBlockState(), 3);
        var world = LegacyWorlds.get(level);
        var at = new legacybridge.v1122.net.minecraft.util.math.BlockPos(pos.getX(), pos.getY(), pos.getZ());
        var block = (legacybridge.v1122.net.minecraft.block.BlockCauldron) legacybridge.v1122.net.minecraft.init.Blocks.field_150383_bp;
        block.func_176590_a(world, at, world.func_180495_p(at), 3);
        var full = level.getBlockState(pos);
        Object read = world.func_180495_p(at).func_177229_b(legacybridge.v1122.net.minecraft.block.BlockCauldron.field_176591_a);
        block.func_176590_a(world, at, world.func_180495_p(at), 0);
        boolean ok = full.is(Blocks.WATER_CAULDRON) && full.getValue(net.minecraft.world.level.block.LayeredCauldronBlock.LEVEL) == 3 && Integer.valueOf(3).equals(read) && level.getBlockState(pos).is(Blocks.CAULDRON);
        RESULT.put("cauldron", ok ? "ok" : "FAIL filled " + full + ", read back " + read + ", emptied " + level.getBlockState(pos));
        level.setBlock(pos, Blocks.AIR.defaultBlockState(), 3);
    }

    /** A machine whose own save fails, also on a call the bridge lacks, keeps what it saved before (it was wiped, or the server stopped). */
    private static void failedSave(ServerLevel level, BlockPos pos) {
        var state = BuiltInRegistries.BLOCK.stream().map(net.minecraft.world.level.block.Block::defaultBlockState).filter(LegacyBridgeBlockEntity.TYPE::isValid).findFirst().orElseThrow();
        var be = new LegacyBridgeBlockEntity(pos, state);
        var fails = new Throwable[1];
        be.setLegacy(new legacybridge.v1122.net.minecraft.tileentity.TileEntity() {
            @Override public NBTTagCompound func_189515_b(NBTTagCompound tag) {
                if (fails[0] instanceof RuntimeException e) throw e;
                if (fails[0] instanceof Error e) throw e;
                tag.func_74768_a("energy", 42);
                return tag;
            }
        });
        var good = be.saveWithoutMetadata(level.registryAccess());
        var bad = new ArrayList<String>();
        if (!good.toString().contains("energy:42")) bad.add("a good save gives " + good);
        for (var t : new Throwable[] {new IllegalStateException("smoke test: a failing save"), new NoSuchMethodError("smoke test: a failing save")}) {
            fails[0] = t;
            var now = be.saveWithoutMetadata(level.registryAccess());
            if (!now.equals(good)) bad.add("after " + t + " " + now);
        }
        RESULT.put("failedSave", bad.isEmpty() ? "ok" : "FAIL " + bad);
    }

    /** A chest a mod's generator fills from 1.12.2's simple dungeon table (Thaumcraft's mounds, spider greatwoods) has loot in it. */
    private static void dungeonChest(ServerLevel level, BlockPos pos) {
        level.setBlock(pos, Blocks.CHEST.defaultBlockState(), 3);
        var chest = (ChestBlockEntity) level.getBlockEntity(pos);
        new LegacyModernChest(level, chest).func_189404_a(legacybridge.v1122.net.minecraft.world.storage.loot.LootTableList.field_186422_d, 26L);
        RESULT.put("dungeonChest", !chest.isEmpty() ? "ok" : "FAIL no loot in it");
        chest.clearContent();
        level.setBlock(pos, Blocks.AIR.defaultBlockState(), 3);
    }

    /** An item 1.12.2 never had, lying on the ground or in a chest, is "empty" to a mod (null stopped BuildCraft's quarry for good) and stays where it is. */
    private static void newerItems(ServerLevel level, BlockPos pos) {
        var item = new ItemEntity(level, pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, new ItemStack(Items.COBBLED_DEEPSLATE, 5));
        var seen = LegacyItemEntityView.of(LegacyWorlds.get(level), item); // null: not there at all
        level.setBlock(pos, Blocks.CHEST.defaultBlockState(), 3);
        var chest = (ChestBlockEntity) level.getBlockEntity(pos);
        chest.setItem(0, new ItemStack(Items.COBBLED_DEEPSLATE, 5));
        chest.setItem(1, new ItemStack(Items.COBBLESTONE, 5));
        var h = (legacybridge.v1122.net.minecraftforge.items.IItemHandler) LegacyWorlds.get(level).func_175625_s(new legacybridge.v1122.net.minecraft.util.math.BlockPos(pos.getX(), pos.getY(), pos.getZ()))
                .getCapability(legacybridge.v1122.net.minecraftforge.items.CapabilityItemHandler.ITEM_HANDLER_CAPABILITY, null);
        var in = h.getStackInSlot(0);
        var out = h.extractItem(0, 5, false);
        var old = h.extractItem(1, 2, false);
        boolean ok = seen == null && in != null && in.func_190926_b() && out != null && out.func_190926_b() && chest.getItem(0).getCount() == 5 && old.func_190916_E() == 2 && chest.getItem(1).getCount() == 3;
        RESULT.put("newerItems", ok ? "ok" : "FAIL dropped " + seen + ", in chest " + in + ", taken " + out + ", left " + chest.getItem(0) + "; cobblestone taken " + old + ", left " + chest.getItem(1));
        chest.clearContent();
        level.setBlock(pos, Blocks.AIR.defaultBlockState(), 3);
    }

    /** Experience both ways (Thaumcraft's focal manipulator takes levels, ProjectE's Mind Stone writes the fields), hunger, difficulty and entity ids. */
    private static void playerStats(ServerLevel level, BlockPos pos) {
        var p = new FakePlayer(level, new GameProfile(new UUID(0x1e9ac4b1L, 0), "[LegacyBridgeXp]"));
        p.setExperienceLevels(10);
        var lp = LegacyMenus.player(p);
        var bad = new ArrayList<String>();
        if (lp.field_71068_ca != 10) bad.add("level 10 seen as " + lp.field_71068_ca);
        lp.func_82242_a(-3);
        if (p.experienceLevel != 7 || lp.field_71068_ca != 7) bad.add("3 levels taken from 10: real " + p.experienceLevel + ", legacy " + lp.field_71068_ca);
        lp.func_71023_q(lp.func_71050_bK()); // exactly one level's worth
        if (p.experienceLevel != 8 || lp.field_71068_ca != 8) bad.add("a level's points given at 7: real " + p.experienceLevel + ", legacy " + lp.field_71068_ca);
        lp.field_71068_ca = 2; lp.field_71067_cb = 20; lp.field_71106_cc = 0.5F;
        LegacyMenus.player(p);
        if (p.experienceLevel != 2 || p.totalExperience != 20 || p.experienceProgress != 0.5F) bad.add("fields written 2/20/0.5: real " + p.experienceLevel + "/" + p.totalExperience + "/" + p.experienceProgress);
        lp.field_71068_ca = 5; lp.field_71106_cc = 0; lp.field_71067_cb = LegacyMenus.points(5, 0); // a mod gives points...
        int want = LegacyMenus.points(2, 0.5F) + 10 + LegacyMenus.points(5, 0) - LegacyMenus.points(2, 0.5F);
        p.giveExperiencePoints(10); // ...and an orb comes in before the next copy
        LegacyMenus.player(p);
        if (LegacyMenus.points(p.experienceLevel, p.experienceProgress) != want) bad.add("orb beside a mod's change: " + LegacyMenus.points(p.experienceLevel, p.experienceProgress) + " points, not " + want);
        p.getAbilities().invulnerable = false;
        p.getFoodData().setSaturation(0);
        p.getFoodData().setFoodLevel(20);
        lp.func_71020_j(4.5F); // more than 4 costs one food point at the next food tick
        p.getFoodData().tick(p);
        if (level.getDifficulty() != net.minecraft.world.Difficulty.PEACEFUL && p.getFoodData().getFoodLevel() != 19) bad.add("food after exhaustion 4.5: " + p.getFoodData().getFoodLevel());
        var world = LegacyWorlds.get(level);
        if (world.func_175659_aa().ordinal() != level.getDifficulty().getId()) bad.add("difficulty " + world.func_175659_aa() + ", real " + level.getDifficulty());
        var here = world.func_175649_E(new legacybridge.v1122.net.minecraft.util.math.BlockPos(pos.getX(), pos.getY(), pos.getZ())).func_180170_c();
        if (here != level.getCurrentDifficultyAt(pos).getSpecialMultiplier()) bad.add("local difficulty " + here);
        var box = new legacybridge.v1122.net.minecraft.util.math.AxisAlignedBB(pos.getX(), pos.getY(), pos.getZ(), pos.getX() + 1, pos.getY() + 1, pos.getZ() + 1);
        boolean dry = world.func_72953_d(box);
        level.setBlock(pos, Blocks.WATER.defaultBlockState(), 2);
        if (dry || !world.func_72953_d(box) || !world.func_72875_a(box, legacybridge.v1122.net.minecraft.block.material.Material.field_151586_h)) bad.add("liquid check: air " + dry + ", water " + world.func_72953_d(box));
        level.setBlock(pos, Blocks.AIR.defaultBlockState(), 2);
        var e = NeoForgeWorldAccess.LAST_SPAWNED;
        if (e != null && !e.getUUID().equals(e.legacy().func_110124_au())) bad.add("entity id " + e.legacy().func_110124_au() + ", real " + e.getUUID());
        RESULT.put("playerStats", bad.isEmpty() ? "ok" + (e == null ? " (no legacy entity yet)" : "") : "FAIL " + bad);
    }

    /** Modern data survives a trip through legacy code (it was wiped: a filled shulker box came out of a legacy chest empty), and a stack on the ground is live. */
    private static void nothingLost(ServerLevel level, BlockPos pos) {
        var bad = new ArrayList<String>();
        var enchantments = level.registryAccess().lookupOrThrow(net.minecraft.core.registries.Registries.ENCHANTMENT);
        var shulker = new ItemStack(BuiltInRegistries.ITEM.getValue(Identifier.withDefaultNamespace("white_shulker_box")));
        shulker.set(DataComponents.CONTAINER, net.minecraft.world.item.component.ItemContainerContents.fromItems(java.util.List.of(new ItemStack(Items.DIAMOND, 7), new ItemStack(Items.COBBLED_DEEPSLATE, 3))));
        var potion = net.minecraft.world.item.alchemy.PotionContents.createItemStack(Items.POTION, net.minecraft.world.item.alchemy.Potions.SWIFTNESS);
        var sword = new ItemStack(Items.DIAMOND_SWORD);
        sword.set(DataComponents.CUSTOM_NAME, net.minecraft.network.chat.Component.literal("Test"));
        sword.setDamageValue(5);
        sword.enchant(enchantments.getOrThrow(Enchantments.SHARPNESS), 3);
        sword.enchant(enchantments.getOrThrow(Enchantments.WIND_BURST), 1);
        var book = new ItemStack(Items.ENCHANTED_BOOK);
        var stored = new net.minecraft.world.item.enchantment.ItemEnchantments.Mutable(net.minecraft.world.item.enchantment.ItemEnchantments.EMPTY);
        stored.set(enchantments.getOrThrow(Enchantments.MENDING), 1);
        book.set(DataComponents.STORED_ENCHANTMENTS, stored.toImmutable());
        for (var s : new ItemStack[] {shulker, potion, sword, book, new ItemStack(Items.STONE, 12)}) {
            var l = LegacyStacks.toLegacy(s);
            var saved = l == null ? null : new legacybridge.v1122.net.minecraft.item.ItemStack(l.func_77955_b(new NBTTagCompound())); // as a chest saves it
            var back = LegacyStacks.toModern(saved);
            if (!ItemStack.matches(s, back)) bad.add(s + " came back as " + back + " " + back.getComponentsPatch() + ", was " + s.getComponentsPatch());
        }
        var ore = new ItemEntity(level, pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, new ItemStack(Items.IRON_ORE, 64));
        var view = LegacyItemEntityView.of(LegacyWorlds.get(level), ore);
        view.func_92059_d().func_190918_g(9); // shrink, no setItem: Tinkers' smeltery
        LegacyItemEntityView.commitAll();
        if (ore.getItem().getCount() != 55) bad.add("9 of 64 ore taken, left " + ore.getItem().getCount());
        view.func_92059_d();
        ore.getItem().shrink(5); // a player took some meanwhile: not undone
        LegacyItemEntityView.commitAll();
        if (ore.getItem().getCount() != 50) bad.add("50 ore expected, left " + ore.getItem().getCount());
        RESULT.put("nothingLost", bad.isEmpty() ? "ok" : "FAIL " + bad);
    }

    /** What mods ask of the server that used to do nothing: experience orbs, give-backs into the real inventory, time, weather, building checks, absorption, bone meal. */
    private static void serverApi(ServerLevel level, BlockPos pos) {
        var bad = new ArrayList<String>();
        var world = LegacyWorlds.get(level);
        var at = new legacybridge.v1122.net.minecraft.util.math.BlockPos(pos.getX(), pos.getY(), pos.getZ());
        var near = new AABB(pos).inflate(2);
        level.setBlock(pos, Blocks.AIR.defaultBlockState(), 2);

        legacybridge.v1122.net.minecraft.init.Blocks.field_150348_b.func_180637_b(world, at, 12);
        var orbs = level.getEntitiesOfClass(net.minecraft.world.entity.ExperienceOrb.class, near);
        int xp = 0;
        for (var o : orbs) { xp += o.getValue(); o.discard(); } // orbs of one size merge, so at least this much is there
        if (orbs.isEmpty() || xp < 7) bad.add("12 points dropped as " + orbs.size() + " orbs worth " + xp);

        var p = new FakePlayer(level, new GameProfile(new UUID(0x1e9ac4b2L, 0), "[LegacyBridgeApi]"));
        p.snapTo(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, 0F, 0F);
        var lp = LegacyMenus.player(p);
        var grid = new legacybridge.v1122.net.minecraft.inventory.InventoryBasic("", false, 2);
        grid.func_70299_a(1, new legacybridge.v1122.net.minecraft.item.ItemStack(legacybridge.v1122.net.minecraft.init.Items.field_151045_i, 3));
        lp.field_71071_by.func_191975_a(world, grid.func_70304_b(1));
        if (p.getInventory().countItem(Items.DIAMOND) != 3) bad.add("3 diamonds given back, the player has " + p.getInventory().countItem(Items.DIAMOND));

        lp.func_110149_m(6F);
        if (p.getAbsorptionAmount() != 6F || lp.func_110139_bj() != 6F) bad.add("absorption 6: real " + p.getAbsorptionAmount() + ", legacy " + lp.func_110139_bj());
        lp.func_110149_m(0F);
        if (p.getAbsorptionAmount() != 0F) bad.add("absorption 0: real " + p.getAbsorptionAmount());

        long time = level.getDefaultClockTime();
        world.func_72877_b(18000);
        if (level.getDefaultClockTime() != 18000 || world.func_175657_ab() != 11) bad.add("midnight: clock " + level.getDefaultClockTime() + ", sky darkness " + world.func_175657_ab());
        world.func_72877_b(time);
        var weather = level.getWeatherData();
        boolean rain = weather.isRaining();
        world.func_72912_H().func_76084_b(!rain);
        if (weather.isRaining() == rain) bad.add("setRaining did nothing");
        weather.setRaining(rain);

        var box = new legacybridge.v1122.net.minecraft.util.math.AxisAlignedBB(at);
        boolean free = world.func_72855_b(box);
        var cow = new net.minecraft.world.entity.animal.cow.Cow(EntityTypes.COW, level);
        cow.snapTo(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, 0F, 0F);
        level.addFreshEntity(cow);
        if (!free || world.func_72855_b(box)) bad.add("room to build: empty " + free + ", with a cow " + world.func_72855_b(box));
        cow.discard();

        level.setBlock(pos.below(), Blocks.FARMLAND.defaultBlockState(), 2);
        level.setBlock(pos, Blocks.WHEAT.defaultBlockState(), 2);
        var meal = new legacybridge.v1122.net.minecraft.item.ItemStack(legacybridge.v1122.net.minecraft.init.Items.field_151100_aR, 2, 15);
        boolean grew = legacybridge.v1122.net.minecraft.item.ItemDye.applyBonemeal(meal, world, at, lp, legacybridge.v1122.net.minecraft.util.EnumHand.MAIN_HAND);
        if (!grew || meal.func_190916_E() != 1 || level.getBlockState(pos).equals(Blocks.WHEAT.defaultBlockState())) bad.add("bone meal on wheat: " + grew + ", left " + meal + ", " + level.getBlockState(pos));
        level.setBlock(pos, Blocks.AIR.defaultBlockState(), 2);
        level.setBlock(pos.below(), Blocks.STONE.defaultBlockState(), 2);
        RESULT.put("serverApi", bad.isEmpty() ? "ok" : "FAIL " + bad);
    }

    /** After a death or rejoin a legacy player must lead to the live modern player, not the removed one (several pairs: the map's order is random). */
    private static void livePlayer(ServerLevel level) {
        int wrong = 0;
        var keep = new ArrayList<Object>(); // the old ones must not be collected before the check
        for (int i = 0; i < 16; i++) {
            var profile = new GameProfile(new UUID(0x1e9ac4b0L, i), "[LegacyBridgeLive]");
            var old = new FakePlayer(level, profile);
            LegacyMenus.player(old);
            old.setRemoved(net.minecraft.world.entity.Entity.RemovalReason.KILLED);
            var live = new FakePlayer(level, profile);
            live.setId(old.getId()); // as a respawn does: to a map the two are equal
            LegacyMenus.player(live);
            keep.add(old); keep.add(live);
            if (LegacyMenus.modern(profile.id()) != live) wrong++;
        }
        RESULT.put("livePlayer", wrong == 0 ? "ok" : "FAIL " + wrong + " of " + keep.size() / 2 + " lead to the removed player");
    }

    /** Hooks 1.12.2 called and the bridge didn't (found by tools/analyser Hooks): dust towards a chunk loader, a bounce on slime, beacons, the anvil, a tool in the hand. */
    private static void hooks(ServerLevel level, ServerPlayer fake, BlockPos pos) {
        var loader = block("chickenchunks", "chunk_loader");
        if (loader != null) {
            var st = loader.defaultBlockState();
            boolean is = st.shouldRedstoneWireConnectTo(level, pos, net.minecraft.core.Direction.NORTH);
            boolean want = loader.legacy().canConnectRedstone(loader.legacyState(st), LegacyWorlds.get(level), new legacybridge.v1122.net.minecraft.util.math.BlockPos(pos.getX(), pos.getY(), pos.getZ()), legacybridge.v1122.net.minecraft.util.EnumFacing.NORTH);
            RESULT.put("hookRedstone", is == want && want != st.isSignalSource() ? "ok" : "FAIL connects " + is + ", the mod says " + want + ", signal source " + st.isSignalSource());
        }
        var slime = block("tconstruct", "slime_congealed");
        if (slime != null) {
            level.setBlock(pos, slime.defaultBlockState(), 3);
            var cow = EntityTypes.COW.create(level, net.minecraft.world.entity.EntitySpawnReason.COMMAND);
            cow.setPos(pos.getX() + 0.5, pos.getY() + 1.5, pos.getZ() + 0.5);
            cow.setDeltaMovement(0, -0.8, 0);
            float up = slime.getBounceRestitution(level, pos, slime.defaultBlockState(), cow);
            cow.setDeltaMovement(0, -0.1, 0);
            float soft = slime.getBounceRestitution(level, pos, slime.defaultBlockState(), cow);
            RESULT.put("hookBounce", Math.abs(up - 1.2F) < 0.01F && soft == 0F ? "ok" : "FAIL thrown back " + up + ", a small step " + soft);
            float health = cow.getHealth();
            slime.fallOn(level, slime.defaultBlockState(), pos, cow, 8);
            boolean soaked = cow.getHealth() == health;
            Blocks.STONE.fallOn(level, Blocks.STONE.defaultBlockState(), pos, cow, 8);
            RESULT.put("hookFall", soaked && cow.getHealth() < health ? "ok" : "FAIL slime hurt: " + !soaked + ", health after stone " + cow.getHealth() + " of " + health);
            level.setBlock(pos, Blocks.AIR.defaultBlockState(), 3);
        }
        for (var name : new String[] {"thaumcraft:metal_brass", "tconstruct:metal", "aether_legacy:zanite_block"}) {
            var b = block(name.split(":")[0], name.split(":")[1]);
            if (b != null) RESULT.put("hookBeacon " + name, b.defaultBlockState().is(net.minecraft.tags.BlockTags.BEACON_BASE_BLOCKS) ? "ok" : "FAIL not in the tag");
        }
        var drill = BuiltInRegistries.ITEM.getOptional(Identifier.fromNamespaceAndPath("ic2", "drill")).orElse(null);
        if (drill instanceof LegacyBridgeItem) {
            var tool = new ItemStack(drill);
            var worn = LegacyStacks.toLegacy(tool);
            if (!worn.func_77942_o()) worn.func_77982_d(new NBTTagCompound());
            worn.func_77978_p().func_74780_a("charge", 5000D);
            RESULT.put("hookReequip", !drill.shouldCauseReequipAnimation(tool, LegacyStacks.toModern(worn), false) ? "ok" : "FAIL the drill bobs when its charge changes");
            RESULT.put("hookAnvilBook", !((LegacyBridgeItem) drill).legacy().isBookEnchantable(worn, worn) ? "ok" : "FAIL the drill takes books");
            fake.getInventory().clearContent();
            fake.setItemInHand(InteractionHand.MAIN_HAND, tool);
            RESULT.put("hookDrop", fake.getMainHandItem().onDroppedByPlayer(fake) && fake.getMainHandItem().getItem() == drill ? "ok" : "FAIL held " + fake.getMainHandItem());
            fake.getInventory().clearContent();
        }
    }

    private static LegacyBridgeBlock block(String ns, String path) {
        return BuiltInRegistries.BLOCK.getOptional(Identifier.fromNamespaceAndPath(ns, path)).filter(b -> b instanceof LegacyBridgeBlock).map(b -> (LegacyBridgeBlock) b).orElse(null);
    }

    /** An open window shows a tool charging: only its NBT changes, in the same stack. */
    private static void slotFollowsNbt() {
        var inv = new legacybridge.v1122.net.minecraft.inventory.InventoryBasic("smoke", false, 1);
        var stack = new legacybridge.v1122.net.minecraft.item.ItemStack(legacybridge.v1122.net.minecraft.init.Items.field_151055_y);
        inv.func_70299_a(0, stack);
        var slot = new LegacySlot(new legacybridge.v1122.net.minecraft.inventory.Slot(inv, 0, 0, 0));
        var before = slot.getItem();
        boolean steady = slot.getItem() == before;
        var tag = new NBTTagCompound();
        tag.func_74780_a("charge", 1);
        stack.func_77982_d(tag);
        var first = LegacyStacks.toLegacy(slot.getItem()).func_77978_p();
        tag.func_74780_a("charge", 2);
        var second = LegacyStacks.toLegacy(slot.getItem()).func_77978_p();
        RESULT.put("slotFollowsNbt", steady && first != null && first.func_74769_h("charge") == 1 && second != null && second.func_74769_h("charge") == 2 ? "ok" : "FAIL steady " + steady + ", then " + first + ", then " + second);
    }

    /** Reading a vanilla block: every state's remembered answer is the one worked out afresh, the one-read way is the three-read way, and how long each takes. */
    private static void blockReads(ServerLevel level, BlockPos pos) {
        var bad = new ArrayList<String>();
        int states = 0;
        long fresh = 0;
        for (var block : BuiltInRegistries.BLOCK) {
            if (block instanceof LegacyBridgeBlock) continue;
            for (var state : block.getStateDefinition().getPossibleStates()) {
                long from = System.nanoTime();
                var now = NeoForgeWorldAccess.Vanilla.of(state);
                fresh += System.nanoTime() - from;
                states++;
                if (!state.isAir() && !state.isSolid() && !state.is(net.minecraft.tags.BlockTags.MINEABLE_WITH_PICKAXE) && bad.size() < 5
                        && now.read().func_177230_c() == legacybridge.v1122.net.minecraft.init.Blocks.field_150348_b) bad.add(state + " isn't solid but reads as stone");
                if (!now.equals(NeoForgeWorldAccess.vanilla(state)) && bad.size() < 5) bad.add(state + ": " + NeoForgeWorldAccess.vanilla(state) + ", afresh " + now);
            }
        }
        var access = new NeoForgeWorldAccess(level);
        var ore = block("ic2", "resource");
        int x = pos.getX(), y = pos.getY(), z = pos.getZ();
        for (var state : new net.minecraft.world.level.block.state.BlockState[] {Blocks.AIR.defaultBlockState(), Blocks.TUFF.defaultBlockState(), Blocks.BIRCH_LOG.defaultBlockState(), Blocks.BARRIER.defaultBlockState(),
                Blocks.DISPENSER.defaultBlockState().setValue(net.minecraft.world.level.block.DispenserBlock.FACING, net.minecraft.core.Direction.WEST), ore == null ? Blocks.STONE.defaultBlockState() : ore.defaultBlockState().setValue(ore.meta(), 2)}) {
            level.setBlock(pos, state, 2);
            var three = access.isAir(x, y, z) ? legacybridge.v1122.net.minecraft.init.Blocks.field_150350_a.func_176223_P()
                    : legacybridge.facade.backend.Backend.WorldAccess.stateFrom(access.block(x, y, z), access.meta(x, y, z));
            if (!three.equals(access.blockState(x, y, z))) bad.add(state + " reads " + access.blockState(x, y, z) + ", by block and metadata " + three);
        }
        level.setBlock(pos, Blocks.TUFF.defaultBlockState(), 2);
        long from = System.nanoTime();
        for (int i = 0; i < 100_000; i++) access.blockState(x, y, z);
        long read = (System.nanoTime() - from) / 100_000;
        level.setBlock(pos, Blocks.AIR.defaultBlockState(), 2);
        RESULT.put("blockReads", bad.isEmpty() ? "ok (" + states + " states; afresh " + fresh / states + " ns, a whole read " + read + " ns)" : "FAIL " + bad);
    }

    /** What is remembered of a held stack and of an item's bar changes with the stack, whichever side changed it. */
    private static void remembered(ServerLevel level) {
        var bad = new ArrayList<String>();
        var p = new FakePlayer(level, new GameProfile(new UUID(0x1e9ac4b2L, 0), "[LegacyBridgeWorn]"));
        var pick = new ItemStack(Items.IRON_PICKAXE);
        p.setItemInHand(InteractionHand.MAIN_HAND, pick);
        var first = LegacyMenus.player(p).func_184614_ca();
        if (LegacyMenus.player(p).func_184614_ca() != first) bad.add("an unchanged held stack was copied again");
        pick.setDamageValue(7); // the real one, in place
        var second = LegacyMenus.player(p).func_184614_ca();
        if (second.func_77952_i() != 7) bad.add("real damage 7 seen as " + second.func_77952_i());
        second.func_77964_b(9); // the legacy one, by code whose changes don't count
        if (LegacyMenus.player(p).func_184614_ca().func_77952_i() != 7) bad.add("a stray legacy change stayed");
        p.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
        if (!LegacyMenus.player(p).func_184614_ca().func_190926_b()) bad.add("an emptied hand still holds " + LegacyMenus.player(p).func_184614_ca());
        var drill = BuiltInRegistries.ITEM.getOptional(Identifier.fromNamespaceAndPath("ic2", "drill")).filter(i -> i instanceof LegacyBridgeItem).orElse(null);
        if (drill != null) {
            var stack = LegacyContent.stack(drill, 26); // IC2 keeps the charge as damage too: 26 of 27 is empty
            int empty = stack.getBarWidth();
            stack.applyComponents(LegacyContent.stack(drill, 9).getComponentsPatch());
            if (stack.getBarWidth() <= empty) bad.add("drill's bar " + empty + " empty, " + stack.getBarWidth() + " charged");
            long from = System.nanoTime();
            for (int i = 0; i < 10_000; i++) stack.getBarWidth();
            LegacyBridgeMod.LOG.info("SMOKE a remembered bar takes {} ns", (System.nanoTime() - from) / 10_000);
        }
        RESULT.put("remembered", bad.isEmpty() ? "ok" : "FAIL " + bad);
    }

    /** getLoadedChunk says when a chunk isn't there; provideChunk always gives it (a BuildCraft heat exchanger at a chunk's edge stopped for good). */
    private static void chunkProvider(ServerLevel level) {
        var provider = ((legacybridge.v1122.net.minecraft.world.WorldServer) LegacyWorlds.get(level)).func_72863_F();
        int far = 90_000, here = BASE.getX() >> 4;
        boolean ok = provider.func_186026_b(far, far) == null && provider.func_186025_d(far, far) != null && !level.hasChunk(far, far) && provider.func_186026_b(here, here) != null
                && provider.field_73244_f.get(((long) far << 32) | far) == null && provider.field_73244_f.get(((long) here << 32) | here) != null;
        RESULT.put("chunkProvider", ok ? "ok" : "FAIL an unloaded chunk: getLoadedChunk " + provider.func_186026_b(far, far) + ", provideChunk " + provider.func_186025_d(far, far) + "; a loaded one: " + provider.func_186026_b(here, here));
    }

    /** Marking a far chunk as changed doesn't load it (a server froze making hundreds for Thaumcraft's aura); a mod chest with no loot table stays empty. */
    private static void farChunk(ServerLevel level, BlockPos pos) {
        var far = new legacybridge.v1122.net.minecraft.util.math.BlockPos(-20_000_000, 64, -20_000_000 + (int) (System.currentTimeMillis() / 1000 % 1_000_000) * 16);
        LegacyWorlds.get(level).func_175646_b(far, null);
        level.setBlock(pos, Blocks.CHEST.defaultBlockState(), 3);
        new LegacyModernChest(level, (ChestBlockEntity) level.getBlockEntity(pos)).func_189404_a(null, 1L);
        level.setBlock(pos, Blocks.AIR.defaultBlockState(), 3);
        RESULT.put("farChunk", LegacyWorlds.get(level).func_175667_e(far) || level.getChunkSource().hasChunk(far.func_177958_n() >> 4, far.func_177952_p() >> 4) ? "FAIL loaded by marking it" : "ok");
    }

    /** A pack rescan (/reload, opening a world) keeps the generated data, and makes it again once a mod changed the recipes. */
    @SuppressWarnings("unchecked")
    private static void packRescan(net.minecraft.server.MinecraftServer server) throws java.io.IOException {
        var marker = net.neoforged.fml.loading.FMLPaths.GAMEDIR.get().resolve("legacybridge").resolve("generated-data").resolve("smoke-marker");
        var smelting = (Map<Object, Object>) legacybridge.v1122.net.minecraft.item.crafting.FurnaceRecipes.func_77602_a().func_77599_b();
        var added = new legacybridge.v1122.net.minecraft.item.ItemStack(legacybridge.v1122.net.minecraft.init.Items.field_151055_y); // a stick
        Files.writeString(marker, "");
        long from = System.nanoTime();
        server.getPackRepository().reload();
        long ms = (System.nanoTime() - from) / 1_000_000;
        boolean kept = Files.exists(marker);
        smelting.put(added, new legacybridge.v1122.net.minecraft.item.ItemStack(legacybridge.v1122.net.minecraft.init.Items.field_151044_h));
        server.getPackRepository().reload();
        boolean remade = !Files.exists(marker);
        smelting.remove(added);
        server.getPackRepository().reload();
        RESULT.put("packRescan", kept && remade ? "ok (" + ms + " ms)" : "FAIL kept " + kept + ", made again after a recipe change " + remade);
    }

    /** Pick block of every variant of ic2:resource that is a block state: the item must be the same meta (ores), never meta 0 for a non-zero state. */
    private static void pickBlock(ServerLevel level, BlockPos pos) {
        var res = block("ic2", "resource");
        if (res == null) { RESULT.put("pickBlock", "skipped (no ic2:resource)"); return; }
        StringBuilder sb = new StringBuilder();
        boolean bad = false;
        for (int m = 0; m <= res.maxMeta() && m < 16; m++) {
            level.setBlock(pos, res.defaultBlockState().setValue(res.meta(), m), 3);
            ItemStack got = level.getBlockState(pos).getCloneItemStack(level, pos, false);
            int gotMeta = got.isEmpty() ? -1 : LegacyContent.metaOf(got);
            sb.append(m).append("->").append(got.isEmpty() ? "empty" : gotMeta + " " + got.getHoverName().getString()).append("; ");
            if (m >= 1 && m <= 4 && gotMeta != m) bad = true; // copper, lead, tin, uranium ore
        }
        RESULT.put("pickBlock", (bad ? "FAIL " : "") + sb);
    }

    /** Pick block of an IC2 machine (ic2:te): the item must exist and be named (Jade showed them as "Invalid" before getCloneItemStack was bridged). */
    private static void pickMachines(ServerLevel level, BlockPos pos) {
        var te = block("ic2", "te");
        if (te == null) { RESULT.put("pickMachines", "skipped (no ic2:te)"); return; }
        StringBuilder sb = new StringBuilder();
        boolean bad = false;
        for (int m = 0; m <= te.maxMeta() && m < 64; m++) {
            level.setBlock(pos, te.defaultBlockState().setValue(te.meta(), m), 3);
            ItemStack got = level.getBlockState(pos).getCloneItemStack(level, pos, false);
            int gotMeta = got.isEmpty() ? -1 : LegacyContent.metaOf(got);
            String name = got.isEmpty() ? "empty" : got.getHoverName().getString();
            if (got.isEmpty() || gotMeta != m) bad = true; // pick-block must give the variant it was asked for, never meta 0
            sb.append(m).append("->").append(gotMeta).append(" ").append(name).append("; ");
        }
        RESULT.put("pickMachines", (bad ? "FAIL " : "") + sb);
    }

    /** What the 1.12 harvest rule sees for this block and pickaxe (for a failing check's message). */
    private static String why(LegacyBridgeBlock block, int meta, net.minecraft.world.item.Item pick) {
        try {
            var st = block.legacy().func_176203_a(meta);
            var held = LegacyStacks.toLegacy(new ItemStack(pick));
            return " [rule tool " + block.legacy().getHarvestTool(st) + " level " + block.legacy().getHarvestLevel(st) + ", held " + (held == null ? null : held.func_77973_b().getClass().getSimpleName() + " level " + held.func_77973_b().getHarvestLevel(held, "pickaxe", null, st)) + "]";
        } catch (RuntimeException e) { return " [why failed " + e + "]"; }
    }

    private static int drops(ServerLevel level, ServerPlayer fake, BlockPos pos, LegacyBridgeBlock block, int meta, net.minecraft.world.item.Item pick) {
        level.setBlock(pos, block.defaultBlockState().setValue(block.meta(), meta), 3);
        fake.getInventory().clearContent();
        fake.setItemInHand(InteractionHand.MAIN_HAND, pick == null ? ItemStack.EMPTY : new ItemStack(pick));
        var box = new AABB(pos).inflate(3);
        for (var e : level.getEntitiesOfClass(ItemEntity.class, box)) e.discard();
        fake.gameMode.destroyBlock(pos);
        int n = 0;
        for (var e : level.getEntitiesOfClass(ItemEntity.class, box)) { n += e.getItem().getCount(); e.discard(); }
        return n;
    }

    /** A plain bridged block 1.12.2 let you break by hand (no harvest tool set, a material that needs no tool): still drops with an empty hand. */
    private static void noLevel(ServerLevel level, ServerPlayer fake, BlockPos pos) {
        for (var b : BuiltInRegistries.BLOCK) {
            if (!(b instanceof LegacyBridgeBlock lb) || b instanceof LegacyBridgeEntityBlock || BuiltInRegistries.BLOCK.getKey(b).getNamespace().equals("minecraft")) continue;
            try {
                var st = lb.legacy().func_176223_P();
                if (lb.legacy().legacyBridgeHasHarvestRule(st) || !lb.legacy().func_149688_o(st).func_76229_l()) continue;
                int n = drops(level, fake, pos, lb, 0, null);
                if (n == 0) continue; // drops nothing by design (glass...)
                RESULT.put("noHarvestLevelByHand", "ok " + BuiltInRegistries.BLOCK.getKey(b) + " dropped " + n);
                return;
            } catch (RuntimeException ignored) { }
        }
        RESULT.put("noHarvestLevelByHand", "FAIL no candidate block");
    }

    /**
     * Tinkers' Crafting Station recipe (shapeless, ore "workbench"): a vanilla crafting table in the grid crafts tconstruct:tooltables meta 0 and the
     * table is used up (nothing remains in the grid: no dupe), and the JEI display of that recipe has a real output and takes a crafting table.
     */
    private static void craftingStation(ServerLevel level) {
        var tables = BuiltInRegistries.ITEM.getOptional(Identifier.fromNamespaceAndPath("tconstruct", "tooltables")).orElse(null);
        if (tables == null) { RESULT.put("craftingStation", "skipped (no tconstruct)"); return; }
        var table = new ItemStack(Items.CRAFTING_TABLE);
        var input = net.minecraft.world.item.crafting.CraftingInput.of(1, 1, java.util.List.of(table));
        var found = level.getServer().getRecipeManager().getRecipeFor(net.minecraft.world.item.crafting.RecipeType.CRAFTING, input, level);
        if (found.isEmpty()) { RESULT.put("craftingStation", "FAIL no recipe takes a crafting table alone"); return; }
        var out = found.get().value().assemble(input);
        var left = found.get().value().getRemainingItems(input).stream().filter(x -> !x.isEmpty()).map(LegacySmokeRecipes::stackName).toList();
        boolean good = out.is(tables) && LegacyContent.metaOf(out) == 0 && left.isEmpty();
        var displays = LegacyJeiRecipes.crafting().stream().filter(h -> h.value().matches(input, level)).toList();
        var shown = displays.stream().map(h -> h.value().assemble(input)).filter(r -> r.is(tables) && LegacyContent.metaOf(r) == 0).count();
        RESULT.put("craftingStation", (good && shown > 0 ? "" : "FAIL ") + "crafting table -> " + LegacySmokeRecipes.stackName(out) + " (" + found.get().id().identifier() + "), left in grid " + left + ", JEI displays with a tooltables:0 output " + shown);
    }

    /**
     * IC2 generator recipes (battery + machine block + furnace) must craft with the battery empty, half full and full: a player's battery
     * is never the creative-tab stack the recipe was first tried with (play test of 5 Dec 2026: output stayed empty).
     */
    private static void generatorBattery(ServerLevel level) {
        try {
            StringBuilder sb = new StringBuilder();
            boolean bad = false;
            for (Object r : legacybridge.v1122.net.minecraftforge.fml.common.registry.ForgeRegistries.RECIPES.getValues()) {
                var rec = (legacybridge.v1122.net.minecraft.item.crafting.IRecipe) r;
                var out = LegacyStacks.toModern(rec.func_77571_b());
                if (!r.getClass().getName().endsWith("AdvRecipe") || out.isEmpty() || !LegacySmokeRecipes.stackName(out).startsWith("ic2:te@3x")) continue;
                var base = LegacySmokeRecipes.shapedItems((Object[]) LegacySmokeRecipes.field(r, "input"), ((int[]) LegacySmokeRecipes.field(r, "masks"))[0], false);
                for (double frac : new double[] {0, 0.5, 1}) {
                    var items = new ArrayList<>(base);
                    boolean any = false;
                    for (int i = 0; i < items.size(); i++) {
                        var it = items.get(i);
                        if (it.isEmpty() || !BuiltInRegistries.ITEM.getKey(it.getItem()).getPath().contains("battery")) continue;
                        var l = LegacyStacks.toLegacy(it);
                        Class<?> ei = Class.forName("ic2.api.item.ElectricItem", true, l.func_77973_b().getClass().getClassLoader());
                        Object manager = ei.getField("manager").get(null);
                        double max = (Double) manager.getClass().getMethod("getMaxCharge", legacybridge.v1122.net.minecraft.item.ItemStack.class).invoke(manager, l);
                        if (frac > 0) manager.getClass().getMethod("charge", legacybridge.v1122.net.minecraft.item.ItemStack.class, double.class, int.class, boolean.class, boolean.class)
                                .invoke(manager, l, max * frac, Integer.MAX_VALUE, true, false);
                        items.set(i, LegacyStacks.toModern(l));
                        any = true;
                    }
                    if (!any) continue;
                    var input = net.minecraft.world.item.crafting.CraftingInput.of(3, 3, items);
                    var found = level.getServer().getRecipeManager().getRecipeFor(net.minecraft.world.item.crafting.RecipeType.CRAFTING, input, level);
                    String got = found.isEmpty() ? "NO RECIPE" : LegacySmokeRecipes.stackName(found.get().value().assemble(input));
                    if (!got.startsWith("ic2:te@3x")) bad = true;
                    sb.append("charge ").append(frac).append(" ").append(items.stream().map(LegacySmokeRecipes::stackName).toList()).append(" -> ").append(got).append("; ");
                }
            }
            RESULT.put("generatorBattery", (bad || sb.length() == 0 ? "FAIL " : "") + sb);
        } catch (ReflectiveOperationException | RuntimeException e) {
            RESULT.put("generatorBattery", "FAIL " + e + " at " + java.util.Arrays.stream(e.getStackTrace()).limit(20).map(StackTraceElement::toString).toList());
        }
    }
}
