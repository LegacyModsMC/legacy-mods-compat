package legacybridge.backend;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Smoke test for mod entities (D20 note "mod entities"): a player throws IC2 dynamite at a dirt floor (required: the
 * bridged entity exists, moves, and after its fuse is gone, with dirt blown out of the floor), and fires a charged
 * mining laser at a dirt wall (reported: the shot flies and breaks blocks). Only in smoke mode.
 */
final class LegacySmokeEntities {
    private LegacySmokeEntities() {}

    static final Map<String, String> RESULT = new LinkedHashMap<>();
    private static ServerLevel level;
    private static LegacyBridgeEntity dynamite, laser;
    private static net.minecraft.world.phys.Vec3 dynamiteStart;
    private static double maxMoved;
    private static boolean laserSeen;
    private static BlockPos floor, wall;
    private static int ticks;
    private static final int SIZE = 7;

    static void start(ServerLevel l) {
        level = l;
        int y = l.getMaxY() - 30;
        floor = new BlockPos(64, y, 96);
        wall = new BlockPos(64, y + 1, 112);
        l.setChunkForced(4, 6, true);
        l.setChunkForced(4, 7, true);
        var dirt = net.minecraft.world.level.block.Blocks.DIRT.defaultBlockState();
        for (int dx = 0; dx < SIZE; dx++) for (int dz = 0; dz < SIZE; dz++) {
            l.setBlock(floor.offset(dx, 0, dz), dirt, 3);
            for (int dy = 1; dy < 6; dy++) l.setBlock(floor.offset(dx, dy, dz), net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(), 3);
        }
        for (int dx = 0; dx < SIZE; dx++) for (int dy = 0; dy < 3; dy++) for (int dz = 0; dz < 3; dz++) l.setBlock(wall.offset(dx, dy, dz), dirt, 3);
        var fake = net.neoforged.neoforge.common.util.FakePlayerFactory.getMinecraft(l);
        try {
            pens();
            // dynamite: thrown down at the floor from above its middle
            fake.snapTo(floor.getX() + 3.5, y + 3, floor.getZ() + 3.5, 0F, 88F);
            fake.setItemInHand(InteractionHand.MAIN_HAND, stack("ic2", "dynamite", null));
            fake.getMainHandItem().use(l, fake, InteractionHand.MAIN_HAND);
            dynamite = newest("ic2:dynamite");
            RESULT.put("dynamiteSpawned", String.valueOf(dynamite == null ? null : dynamite.legacy()));
            if (dynamite != null) dynamiteStart = dynamite.position();
            // a dispenser with dynamite, powered: IC2's dispenser behaviour throws it (1.12.2's BehaviorProjectileDispense)
            BlockPos disp = floor.offset(-2, 1, 3);
            l.setBlock(disp.west(), net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(), 3); // the world is kept between runs: power it afresh
            l.setBlock(disp, net.minecraft.world.level.block.Blocks.DISPENSER.defaultBlockState().setValue(net.minecraft.world.level.block.DispenserBlock.FACING, net.minecraft.core.Direction.EAST), 3);
            if (l.getBlockEntity(disp) instanceof net.minecraft.world.level.block.entity.DispenserBlockEntity d) d.setItem(0, stack("ic2", "dynamite", null));
            l.setBlock(disp.west(), net.minecraft.world.level.block.Blocks.REDSTONE_BLOCK.defaultBlockState(), 3);
            // mining laser: fired level at the wall, 6 blocks away
            var nbt = new legacybridge.v1122.net.minecraft.nbt.NBTTagCompound();
            nbt.func_74780_a("charge", 300000);
            fake.snapTo(wall.getX() + 3.5, y + 1, wall.getZ() - 6.5, 0F, 0F);
            fake.setItemInHand(InteractionHand.MAIN_HAND, stack("ic2", "mining_laser", nbt));
            fake.getMainHandItem().use(l, fake, InteractionHand.MAIN_HAND);
            laser = newest("ic2:mining_laser");
            RESULT.put("laserSpawned", String.valueOf(laser == null ? null : laser.legacy()));
        } catch (Throwable t) {
            RESULT.put("error", t.toString());
            LegacyBridgeMod.LOG.error("SMOKE entities: setup failed", t);
        } finally {
            fake.setItemInHand(InteractionHand.MAIN_HAND, net.minecraft.world.item.ItemStack.EMPTY);
        }
    }

    private static net.minecraft.world.item.ItemStack stack(String ns, String path, legacybridge.v1122.net.minecraft.nbt.NBTTagCompound nbt) {
        var item = net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(net.minecraft.resources.Identifier.fromNamespaceAndPath(ns, path));
        var l = LegacyStacks.toLegacy(new net.minecraft.world.item.ItemStack(item));
        if (nbt != null) l.func_77982_d(nbt);
        return LegacyStacks.toModern(l);
    }

    private static LegacyBridgeEntity newest(String type) {
        var last = NeoForgeWorldAccess.LAST_SPAWNED;
        if (last != null && net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.getKey(last.getType()).toString().equals(type)) return last;
        LegacyBridgeEntity best = null;
        for (var e : level.getAllEntities())
            if (e instanceof LegacyBridgeEntity b && net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.getKey(b.getType()).toString().equals(type) && (best == null || b.getId() > best.getId())) best = b;
        return best;
    }

    // ---- the game acts on mod mobs as 1.12.2 did: falls, fire, water, a hit's push, armour, experience
    private static final BlockPos PENS = new BlockPos(81, 0, 98);
    private static final legacybridge.v1122.net.minecraft.entity.EntityLiving[] PENNED = new legacybridge.v1122.net.minecraft.entity.EntityLiving[4];
    private static float fallHealth, burnHealth;
    private static boolean flames, effectsWrong;
    private static float beforeHarm, chickenHealth;
    private static double slowBefore, slowDuring;
    private static double chickenLow = 1000;

    private static BlockPos pen(int i) { return PENS.offset(i * 5, level.getMaxY() - 40, 0); }

    private static void pens() throws ReflectiveOperationException {
        for (int cx = 5; cx <= 6; cx++) level.setChunkForced(cx, 6, true);
        for (var e : level.getEntities((net.minecraft.world.entity.Entity) null, new net.minecraft.world.phys.AABB(pen(0)).expandTowards(20, 16, 0).inflate(4), e -> !(e instanceof net.minecraft.world.entity.player.Player))) e.discard();
        for (int i = 0; i < 4; i++) for (int dx = -2; dx <= 2; dx++) for (int dz = -2; dz <= 2; dz++) for (int dy = 0; dy <= 15; dy++) {
            boolean wall = Math.abs(dx) == 2 || Math.abs(dz) == 2;
            var b = dy == 0 ? net.minecraft.world.level.block.Blocks.STONE : (dy < 6 && wall || dy == 15) ? net.minecraft.world.level.block.Blocks.GLASS /* the roof keeps rain off the burning one */ : i == 2 && dy <= 3 ? net.minecraft.world.level.block.Blocks.WATER : net.minecraft.world.level.block.Blocks.AIR;
            level.setBlock(pen(i).offset(dx, dy, dz), b.defaultBlockState(), 2);
        }
        var types = new String[] {"thaumcraft:brainyzombie", "thaumcraft:brainyzombie", "chickens:chickenschicken", "thaumcraft:brainyzombie"};
        for (int i = 0; i < 4; i++) {
            var key = net.minecraft.resources.Identifier.parse(types[i]);
            var type = LegacyBridgeEntity.types().stream().filter(x -> net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.getKey(x).equals(key)).findFirst().orElse(null);
            if (type == null) { RESULT.put("pens", "no " + key + " among " + LegacyBridgeEntity.types().stream().map(x -> net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.getKey(x).toString()).sorted().toList()); return; }
            var mob = (legacybridge.v1122.net.minecraft.entity.EntityLiving) new LegacyBridgeEntity(type, level).create();
            if (i != 2) mob.func_184201_a(legacybridge.v1122.net.minecraft.inventory.EntityEquipmentSlot.HEAD, new legacybridge.v1122.net.minecraft.item.ItemStack(legacybridge.v1122.net.minecraft.init.Items.field_151028_Y)); // no burning in the sun
            mob.func_110163_bv();
            mob.func_70107_b(pen(i).getX() + 0.5, pen(i).getY() + (i == 0 ? 11 : 1), pen(i).getZ() + 0.5);
            LegacyWorlds.get(level).func_72838_d(mob);
            PENNED[i] = mob;
        }
        fallHealth = PENNED[0].func_110143_aJ();
        burnHealth = PENNED[1].func_110143_aJ();
    }

    private static void penTick() {
        if (PENNED[3] == null) return;
        if (ticks == 40) { // it fell ten blocks; the second is set alight; the last is hit by the first, then killed for a player
            RESULT.put("fall", String.format(java.util.Locale.ROOT, "%.1f -> %.1f", fallHealth, PENNED[0].func_110143_aJ()));
            ((LegacyBridgeEntity) PENNED[1].legacyBridgeModern).igniteForSeconds(4);
            var z = PENNED[3];
            float was = z.func_110143_aJ();
            z.field_70159_w = z.field_70179_y = 0;
            z.func_70097_a(legacybridge.v1122.net.minecraft.util.DamageSource.func_76358_a(PENNED[0]), 10F);
            RESULT.put("hit", String.format(java.util.Locale.ROOT, "%.2f of 10 damage through armour %d, pushed %.2f", was - z.func_110143_aJ(), z.func_70658_aO(), z.field_70159_w));
        }
        if (ticks == 60) {
            var z = PENNED[3];
            z.field_70717_bb = LegacyMenus.player(net.neoforged.neoforge.common.util.FakePlayerFactory.getMinecraft(level)); z.field_70718_bc = 100;
            z.func_70097_a(legacybridge.v1122.net.minecraft.util.DamageSource.field_76380_i, 1000F);
        }
        if (ticks == 41) { // a harming splash at the first (undead: heals), slowness and poison on the chicken, wither on the first; all worn off or working by tick 140
            var harm = new net.minecraft.world.entity.projectile.throwableitemprojectile.ThrownSplashPotion(level, pen(0).getX() + 0.5, pen(0).getY() + 4, pen(0).getZ() + 0.5,
                    net.minecraft.world.item.alchemy.PotionContents.createItemStack(net.minecraft.world.item.Items.SPLASH_POTION, net.minecraft.world.item.alchemy.Potions.HARMING));
            harm.setDeltaMovement(0, -0.5, 0);
            level.addFreshEntity(harm);
            beforeHarm = PENNED[0].func_110143_aJ();
            var c = PENNED[2];
            slowBefore = c.func_110148_a(legacybridge.v1122.net.minecraft.entity.SharedMonsterAttributes.field_111263_d).func_111126_e();
            c.func_70690_d(new legacybridge.v1122.net.minecraft.potion.PotionEffect(legacybridge.v1122.net.minecraft.init.MobEffects.field_76421_d, 40, 1));
            c.func_70690_d(new legacybridge.v1122.net.minecraft.potion.PotionEffect(legacybridge.v1122.net.minecraft.init.MobEffects.field_76436_u, 60, 0));
            slowDuring = c.func_110148_a(legacybridge.v1122.net.minecraft.entity.SharedMonsterAttributes.field_111263_d).func_111126_e();
            chickenHealth = c.func_110143_aJ();
        }
        if (ticks == 130) RESULT.put("effects", String.format(java.util.Locale.ROOT, "harming splash on the undead %.1f -> %.1f; slowness II speed %.4f -> %.4f -> %.4f; poison 3 s %.1f -> %.1f, effects left %d", beforeHarm, PENNED[0].func_110143_aJ(),
                slowBefore, slowDuring, PENNED[2].func_110148_a(legacybridge.v1122.net.minecraft.entity.SharedMonsterAttributes.field_111263_d).func_111126_e(), chickenHealth, PENNED[2].func_110143_aJ(), PENNED[2].func_70651_bq().size()));
        if (ticks == 130 && (PENNED[0].func_110143_aJ() <= beforeHarm || Math.abs(slowDuring - slowBefore * 0.7) > 1e-6 || PENNED[2].func_110143_aJ() > chickenHealth - 2 || PENNED[2].func_70651_bq().size() != 0
                || PENNED[2].func_110148_a(legacybridge.v1122.net.minecraft.entity.SharedMonsterAttributes.field_111263_d).func_111126_e() != slowBefore)) effectsWrong = true;
        if (ticks > 40 && ticks < 130) flames |= ((LegacyBridgeEntity) PENNED[1].legacyBridgeModern).isOnFire();
        if (ticks == 100) RESULT.put("xp", String.valueOf(level.getEntitiesOfClass(net.minecraft.world.entity.ExperienceOrb.class, new net.minecraft.world.phys.AABB(pen(3)).inflate(4)).stream().mapToInt(net.minecraft.world.entity.ExperienceOrb::getValue).sum()));
        if (ticks == 140) RESULT.put("burn", String.format(java.util.Locale.ROOT, "%.1f -> %.1f, flames %s, still burning %s", burnHealth, PENNED[1].func_110143_aJ(), flames, PENNED[1].func_70027_ad()));
        if (ticks > 60 && ticks <= 140) chickenLow = Math.min(chickenLow, PENNED[2].field_70163_u - pen(2).getY());
        if (ticks == 140) {
            RESULT.put("swim", String.format(java.util.Locale.ROOT, "chicken in 3 deep water: lowest %.2f above the bottom, alive %s", chickenLow - 1, PENNED[2].func_70089_S()));
            for (var m : PENNED) m.func_70106_y();
        }
    }

    private static String penned() {
        if (!RESULT.containsKey("swim")) return "the pens didn't run: " + RESULT.get("pens");
        var bad = new java.util.ArrayList<String>();
        float lost = fallHealth - Float.parseFloat(RESULT.get("fall").split(" -> ")[1]);
        if (lost < 5 || lost > 8) bad.add("fall of 10 took " + lost + " (want 7)");
        var hit = RESULT.get("hit").split(" ");
        if (Double.parseDouble(hit[0]) >= 9.9 || Double.parseDouble(hit[0]) <= 5 || Math.abs(Double.parseDouble(hit[hit.length - 1])) < 0.3) bad.add("hit: " + RESULT.get("hit"));
        if (Integer.parseInt(RESULT.get("xp")) < 5) bad.add("xp " + RESULT.get("xp"));
        if (!flames || !RESULT.get("burn").endsWith("burning false") || Float.parseFloat(RESULT.get("burn").split(" -> |,")[1]) > burnHealth - 3) bad.add("burn: " + RESULT.get("burn"));
        if (chickenLow < 2.5 || !RESULT.get("swim").endsWith("true")) bad.add(RESULT.get("swim"));
        if (effectsWrong) bad.add("effects: " + RESULT.get("effects"));
        return bad.isEmpty() ? "ok" : bad.toString();
    }

    /** Every server tick: how far the dynamite got, whether the laser shot is still flying. */
    static void tick() {
        ticks++;
        penTick();
        if (dynamite != null && dynamiteStart != null && !dynamite.isRemoved()) maxMoved = Math.max(maxMoved, dynamite.position().distanceTo(dynamiteStart));
        if (laser != null && !laser.isRemoved() && ticks > 1) laserSeen = true;
        if (dynamite != null && ticks == 20) RESULT.put("dynamiteAt20Ticks", dynamite.isRemoved() ? "removed" : dynamite.position() + ", in the level: " + (level.getEntity(dynamite.getId()) == dynamite));
    }

    /** Every mod mob and arrow, saved and loaded again: health, a changed attribute with a modifier, armour, age, a slime's size, a stuck arrow's pickup. */
    private static String saves() throws ReflectiveOperationException {
        var bad = new java.util.ArrayList<String>();
        int mobs = 0, arrows = 0;
        for (var type : LegacyBridgeEntity.types()) {
            var name = net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.getKey(type).toString();
            var made = new LegacyBridgeEntity(type, level).create();
            if (made == null || name.equals("thaumcraft:spellbat")) continue; // a spell bat without its spell can't be saved, in 1.12.2 neither
            if (name.equals("mocreatures:kittybed") || name.equals("mocreatures:litterbox")) continue; // they save only their own data, no health or armour, in 1.12.2 neither
            made.func_70107_b(64.5, 100, 96.5);
            var speed = legacybridge.v1122.net.minecraft.entity.SharedMonsterAttributes.field_111263_d;
            var id = new java.util.UUID(1, 2);
            var hat = new legacybridge.v1122.net.minecraft.item.ItemStack(legacybridge.v1122.net.minecraft.init.Items.field_151028_Y); // iron helmet
            var head = legacybridge.v1122.net.minecraft.inventory.EntityEquipmentSlot.HEAD;
            if (made instanceof legacybridge.v1122.net.minecraft.entity.EntityLivingBase l) {
                if (l instanceof legacybridge.v1122.net.minecraft.entity.monster.EntitySlime s) s.func_70799_a(4, true);
                l.func_110148_a(speed).func_111121_a(new legacybridge.v1122.net.minecraft.entity.ai.attributes.AttributeModifier(id, "smoke", 0.5, 0));
                l.func_70606_j(l.func_110138_aP() * 0.6F);
                if (l instanceof legacybridge.v1122.net.minecraft.entity.EntityLiving) l.func_184201_a(head, hat);
                if (l instanceof legacybridge.v1122.net.minecraft.entity.EntityAgeable a) a.func_70873_a(-500);
            } else if (made instanceof legacybridge.v1122.net.minecraft.entity.projectile.EntityArrow a) {
                a.field_70254_i = true;
                a.field_70251_a = legacybridge.v1122.net.minecraft.entity.projectile.EntityArrow.PickupStatus.ALLOWED;
                a.func_70239_b(3.5);
            } else continue;
            var out = net.minecraft.world.level.storage.TagValueOutput.createWithContext(net.minecraft.util.ProblemReporter.DISCARDING, level.registryAccess());
            new LegacyBridgeEntity(type, level, made).saveWithoutId(out);
            var copy = new LegacyBridgeEntity(type, level);
            copy.load(net.minecraft.world.level.storage.TagValueInput.create(net.minecraft.util.ProblemReporter.DISCARDING, level.registryAccess(), out.buildResult()));
            if (made instanceof legacybridge.v1122.net.minecraft.entity.EntityLivingBase l) {
                mobs++;
                if (!(copy.legacy() instanceof legacybridge.v1122.net.minecraft.entity.EntityLivingBase c)) { bad.add(name + " not loaded"); continue; }
                if (Math.abs(c.func_110143_aJ() - l.func_110143_aJ()) > 0.01 && !name.equals("mocreatures:wildhorse") /* its setType, called while loading, heals it */) bad.add(name + " health " + l.func_110143_aJ() + " -> " + c.func_110143_aJ() + "/" + c.func_110138_aP());
                if (Math.abs(c.func_110148_a(speed).func_111126_e() - l.func_110148_a(speed).func_111126_e()) > 0.0001) bad.add(name + " speed " + l.func_110148_a(speed).func_111126_e() + " -> " + c.func_110148_a(speed).func_111126_e());
                if (c.func_184582_a(head).func_77973_b() != l.func_184582_a(head).func_77973_b()) bad.add(name + " helmet " + c.func_184582_a(head));
                if (c.func_70631_g_() != l.func_70631_g_()) bad.add(name + " baby " + l.func_70631_g_() + " -> " + c.func_70631_g_());
                if (l instanceof legacybridge.v1122.net.minecraft.entity.monster.EntitySlime s && ((legacybridge.v1122.net.minecraft.entity.monster.EntitySlime) c).func_70809_q() != s.func_70809_q()) bad.add(name + " size " + ((legacybridge.v1122.net.minecraft.entity.monster.EntitySlime) c).func_70809_q());
            } else {
                arrows++;
                if (!(copy.legacy() instanceof legacybridge.v1122.net.minecraft.entity.projectile.EntityArrow c)) { bad.add(name + " not loaded"); continue; }
                if (!c.field_70254_i || c.field_70251_a != legacybridge.v1122.net.minecraft.entity.projectile.EntityArrow.PickupStatus.ALLOWED || c.func_70242_d() != 3.5) bad.add(name + " in ground " + c.field_70254_i + " pickup " + c.field_70251_a + " damage " + c.func_70242_d());
            }
        }
        return (bad.isEmpty() ? "ok: " : bad.size() + " wrong " + bad + ": ") + mobs + " mobs and " + arrows + " arrows";
    }

    /** The mods' slimes: they spawn in sizes 1, 2 and 4, and a small one's drops are 0 to 2 slime balls. */
    private static String slimes() {
        var bad = new java.util.ArrayList<String>();
        for (var type : LegacyBridgeEntity.types()) {
            if (!(new LegacyBridgeEntity(type, level).create() instanceof legacybridge.v1122.net.minecraft.entity.monster.EntitySlime s)) continue;
            var sizes = new java.util.TreeSet<Integer>();
            for (int i = 0; i < 200; i++) { s.func_180482_a(s.field_70170_p.func_175649_E(new legacybridge.v1122.net.minecraft.util.math.BlockPos(64, 100, 96)), null); sizes.add(s.func_70809_q()); }
            if (!sizes.equals(java.util.Set.of(1, 2, 4))) bad.add(s.getClass().getSimpleName() + " sizes " + sizes);
        }
        var table = LegacyWorlds.get(level).func_184146_ak().func_186521_a(new legacybridge.v1122.net.minecraft.util.ResourceLocation("minecraft", "entities/slime"));
        int balls = 0;
        for (int i = 0; i < 300; i++) for (var st : table.legacyBridgeGenerate(new java.util.Random(i), true, 0)) {
            balls += st.func_190916_E();
            if (st.func_77973_b() != legacybridge.v1122.net.minecraft.init.Items.field_151123_aH) bad.add("dropped " + st);
        }
        if (balls < 200 || balls > 400) bad.add(balls + " slime balls from 300 small slimes (want about 300)");
        return bad.isEmpty() ? "ok, " + balls + " slime balls from 300" : bad.toString();
    }

    static void finish() {
        try {
            int dirtGone = 0, wallGone = 0;
            for (int dx = 0; dx < SIZE; dx++) for (int dz = 0; dz < SIZE; dz++) if (level.getBlockState(floor.offset(dx, 0, dz)).isAir()) dirtGone++;
            for (int dx = 0; dx < SIZE; dx++) for (int dy = 0; dy < 3; dy++) for (int dz = 0; dz < 3; dz++) if (level.getBlockState(wall.offset(dx, dy, dz)).isAir()) wallGone++;
            RESULT.put("dispenser", String.valueOf(LegacyDispense.DISPENSED));
            RESULT.put("dynamiteMovedBlocks", String.format("%.2f", maxMoved));
            RESULT.put("dynamiteRemoved", String.valueOf(dynamite != null && dynamite.isRemoved()));
            RESULT.put("floorDirtBlownAway", dirtGone + " of " + SIZE * SIZE);
            RESULT.put("laser", laser == null ? "no shot" : "shot " + (laserSeen ? "flew" : "gone at once") + ", wall dirt broken " + wallGone + " of " + SIZE * 9);
            String fail = dynamite == null ? "no bridged dynamite entity spawned"
                    : maxMoved < 0.5 ? "the dynamite didn't move"
                    : !dynamite.isRemoved() ? "the dynamite never exploded"
                    : dirtGone == 0 ? "the dynamite exploded but broke no dirt"
                    : !String.valueOf(RESULT.get("dispenser")).contains("ic2:dynamite 1->0") ? "the dispenser didn't throw the dynamite: " + RESULT.get("dispenser") : null;
            RESULT.put("saves", saves());
            if (fail == null && !RESULT.get("saves").startsWith("ok")) fail = "saves: " + RESULT.get("saves");
            RESULT.put("mobPhysics", penned());
            if (fail == null && !RESULT.get("mobPhysics").equals("ok")) fail = "mobPhysics: " + RESULT.get("mobPhysics");
            RESULT.put("slimes", slimes());
            if (fail == null && !RESULT.get("slimes").startsWith("ok")) fail = "slimes: " + RESULT.get("slimes");
            RESULT.put("status", fail == null ? "ok" : fail);
        } catch (Throwable t) {
            RESULT.put("status", "error: " + t);
        }
    }
}
