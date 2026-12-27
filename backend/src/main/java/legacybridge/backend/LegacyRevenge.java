package legacybridge.backend;

import legacybridge.v1122.net.minecraft.entity.EntityLivingBase;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.animal.golem.IronGolem;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.monster.skeleton.AbstractSkeleton;
import net.neoforged.bus.api.IEventBus;

import java.util.EnumSet;

/**
 * The game's own mobs fight mods' mobs: one that a mod's mob hurt goes after it, and iron golems hunt the hostile ones, as in 1.12.2.
 * The game's targets must be LivingEntity, which a bridged mob isn't, so this goal stands in for its target and attack goals.
 * shortcut: only melee fighters and skeletons with a bow (no creepers, crossbows, witches or brain-driven mobs), and nobody calls others for help.
 */
final class LegacyRevenge extends Goal {
    private final PathfinderMob mob;
    private LegacyBridgeEntity foe;
    private int wait, repath, unseen;

    private LegacyRevenge(PathfinderMob mob) {
        this.mob = mob;
        setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
    }

    static void register(IEventBus bus) {
        bus.addListener(net.neoforged.neoforge.event.entity.EntityJoinLevelEvent.class, e -> {
            if (!(e.getLevel() instanceof ServerLevel) || !(e.getEntity() instanceof PathfinderMob m) || m instanceof Creeper || of(m) != null
                    || m.targetSelector.getAvailableGoals().stream().noneMatch(g -> g.getGoal() instanceof HurtByTargetGoal)) return;
            // just ahead of its own attack, behind floating and the like; a skeleton with a bow (4) has no melee goal
            int own = m.goalSelector.getAvailableGoals().stream().filter(g -> g.getGoal() instanceof MeleeAttackGoal).mapToInt(g -> g.getPriority()).min().orElse(4);
            m.goalSelector.addGoal(Math.max(0, own - 1), new LegacyRevenge(m));
        });
        bus.addListener(net.neoforged.neoforge.event.entity.living.LivingDamageEvent.Post.class, e -> {
            if (e.getSource().getEntity() instanceof LegacyBridgeEntity by && e.getEntity() instanceof Mob m && of(m) instanceof LegacyRevenge r) r.foe = by;
        });
    }

    private static LegacyRevenge of(Mob m) {
        for (var g : m.goalSelector.getAvailableGoals()) if (g.getGoal() instanceof LegacyRevenge r) return r;
        return null;
    }

    private boolean bow() { return mob instanceof AbstractSkeleton && mob.isHolding(s -> s.getItem() instanceof net.minecraft.world.item.BowItem); }

    private boolean valid(LegacyBridgeEntity e) {
        return !e.isRemoved() && e.level() == mob.level() && e.legacy() instanceof EntityLivingBase l && l.func_70089_S()
                && mob.distanceToSqr(e) <= Math.pow(mob.getAttributeValue(Attributes.FOLLOW_RANGE), 2);
    }

    @Override public boolean canUse() {
        if (foe == null && mob instanceof IronGolem && mob.getTarget() == null && mob.getRandom().nextInt(5) == 0)
            foe = mob.level().getEntitiesOfClass(LegacyBridgeEntity.class, mob.getBoundingBox().inflate(16, 4, 16), e -> valid(e)
                    && e.legacy() instanceof legacybridge.v1122.net.minecraft.entity.monster.IMob && !(e.legacy() instanceof legacybridge.v1122.net.minecraft.entity.monster.EntityCreeper))
                    .stream().min(java.util.Comparator.comparingDouble(mob::distanceToSqr)).orElse(null);
        if (foe == null) return false;
        if (valid(foe) && (bow() || mob.goalSelector.getAvailableGoals().stream().anyMatch(g -> g.getGoal() instanceof MeleeAttackGoal))) return true;
        foe = null;
        return false;
    }

    @Override public boolean canContinueToUse() { return foe != null && valid(foe) && unseen < 60; }
    @Override public boolean requiresUpdateEveryTick() { return true; }
    @Override public void start() { mob.setAggressive(true); wait = repath = unseen = 0; }

    @Override public void stop() {
        if (foe != null && (!valid(foe) || unseen >= 60)) foe = null; // else something more urgent came first: go on later
        mob.setAggressive(false);
        mob.getNavigation().stop();
    }

    @Override public void tick() {
        mob.getLookControl().setLookAt(foe, 30F, 30F);
        boolean sees = mob.getSensing().hasLineOfSight(foe), bow = bow();
        unseen = sees ? 0 : unseen + 1;
        if (bow && sees && mob.distanceToSqr(foe) < 15 * 15) mob.getNavigation().stop();
        else if (--repath <= 0) {
            repath = 4 + mob.getRandom().nextInt(7);
            mob.getNavigation().moveTo(foe, 1.0);
        }
        if (--wait > 0 || !sees || !(mob.level() instanceof ServerLevel level)) return;
        if (bow) {
            if (mob.distanceToSqr(foe) >= 15 * 15) return;
            wait = level.getDifficulty() == net.minecraft.world.Difficulty.HARD ? 20 : 40;
            // the skeleton's own shot (a stray's slowing arrow too), aimed at something living that stands where the foe is, never in the world
            var aim = new net.minecraft.world.entity.decoration.ArmorStand(level, foe.getX(), 0, foe.getZ());
            aim.setPos(foe.getX(), foe.getY(1 / 3.0) - aim.getBbHeight() / 3.0, foe.getZ());
            ((AbstractSkeleton) mob).performRangedAttack(aim, 1F);
        } else if (mob.getBoundingBox().inflate(0.83, 0, 0.83).intersects(foe.getBoundingBox())) { // Mob.DEFAULT_ATTACK_REACH
            wait = 20;
            mob.swingForAttack(InteractionHand.MAIN_HAND);
            mob.doHurtTarget(level, foe);
        }
    }
}
