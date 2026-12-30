package legacybridge.backend;

import legacybridge.v1122.net.minecraft.entity.EntityLiving;
import legacybridge.v1122.net.minecraft.entity.ai.EntityAIBase;
import legacybridge.v1122.net.minecraft.entity.ai.EntityAIMate;
import legacybridge.v1122.net.minecraft.entity.ai.EntityAITasks;
import legacybridge.v1122.net.minecraft.entity.ai.EntityJumpHelper;
import legacybridge.v1122.net.minecraft.entity.ai.EntityLookHelper;
import legacybridge.v1122.net.minecraft.entity.ai.EntityMoveHelper;
import legacybridge.v1122.net.minecraft.entity.passive.EntityAnimal;
import legacybridge.v1122.net.minecraft.pathfinding.Path;
import legacybridge.v1122.net.minecraft.pathfinding.PathNavigateGround;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.BreedGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.GoalSelector;

import java.util.EnumSet;
import java.util.IdentityHashMap;
import java.util.Map;
import java.util.Set;
import java.util.function.BooleanSupplier;

/**
 * AI tasks a mod gives to one of the game's own mobs (Hatchery's chickens mate with its roosters): the stand-in's task lists put each on the real
 * mob as a goal of the same priority, and what the task asks of the stand-in's helpers (walk, look, jump) the real mob does.
 * shortcut: of the game's own goals a mod only sees, and can take out, breeding; add others to {@link Tasks} when a mod looks for them.
 */
final class LegacyMobGoals {
    private LegacyMobGoals() {}

    private static final Set<String> FAILED = java.util.concurrent.ConcurrentHashMap.newKeySet();

    static void mind(Mob mob, EntityLiving l) {
        l.legacyBridgeMind(new Look(mob, l), new Move(mob, l), new Jump(mob, l), new Walk(mob, l), new Tasks(mob, l, false), new Tasks(mob, l, true));
    }

    /** The mob left its level: its stand-in is dropped, and the mods' tasks with it (they hear of it again when it joins one). */
    static void clear(Mob mob) {
        mob.goalSelector.removeAllGoals(g -> g instanceof Task);
        mob.targetSelector.removeAllGoals(g -> g instanceof Task);
    }

    private static final class Tasks extends EntityAITasks {
        private final Mob mob;
        private final boolean targets;
        private final Map<EntityAIBase, Goal> goals = new IdentityHashMap<>();

        Tasks(Mob mob, EntityLiving l, boolean targets) {
            this.mob = mob;
            this.targets = targets;
            if (l instanceof EntityAnimal animal) for (var g : selector().getAvailableGoals()) if (g.getGoal() instanceof BreedGoal) {
                var mate = new EntityAIMate(animal, 1.0D);
                goals.put(mate, g.getGoal());
                super.func_75776_a(g.getPriority(), mate);
            }
        }

        private GoalSelector selector() { return targets ? mob.targetSelector : mob.goalSelector; }

        /** addTask */
        @Override public void func_75776_a(int priority, EntityAIBase task) {
            super.func_75776_a(priority, task);
            var goal = new Task(mob, task, targets);
            goals.put(task, goal);
            selector().addGoal(priority, goal);
        }

        /** removeTask */
        @Override public void func_85156_a(EntityAIBase task) {
            super.func_85156_a(task);
            var goal = goals.remove(task);
            if (goal != null) selector().removeGoal(goal);
        }
    }

    private static final class Task extends Goal {
        private final Mob mob;
        private final EntityAIBase task;
        private boolean dead;

        Task(Mob mob, EntityAIBase task, boolean targets) {
            this.mob = mob;
            this.task = task;
            int bits = task.func_75247_h(); // getMutexBits: 1 walks, 2 looks, 4 swims or jumps; a target task's only say it picks a target
            var flags = EnumSet.noneOf(Flag.class);
            if (targets) { if (bits != 0) flags.add(Flag.TARGET); }
            else {
                if ((bits & 1) != 0) flags.add(Flag.MOVE);
                if ((bits & 2) != 0) flags.add(Flag.LOOK);
                if ((bits & 4) != 0) flags.add(Flag.JUMP);
            }
            setFlags(flags);
        }

        /** The stand-in is up to date before the mod's code runs, and what it wrote goes to the real mob after. A task that fails is not asked again. */
        private boolean run(BooleanSupplier code) {
            if (dead) return false;
            try {
                LegacyMobView.of(mob);
                boolean r = code.getAsBoolean();
                LegacyMobView.commit(mob);
                return r;
            } catch (RuntimeException | LinkageError e) {
                dead = true;
                if (FAILED.add(task.getClass().getName())) LegacyBridgeMod.LOG.error("legacy AI task {} on {} failed; it stops (logged once)", task.getClass().getName(), mob, e);
                return false;
            }
        }
        private void run(Runnable code) { run(() -> { code.run(); return true; }); }

        @Override public boolean canUse() { return run(task::func_75250_a); }
        @Override public boolean canContinueToUse() { return run(task::func_75253_b); }
        @Override public boolean isInterruptable() { return dead || task.func_75252_g(); }
        @Override public boolean requiresUpdateEveryTick() { return true; }
        @Override public void start() { run(task::func_75249_e); }
        @Override public void stop() { run(task::func_75251_c); }
        @Override public void tick() { run(task::func_75246_d); }
        @Override public String toString() { return task.getClass().getSimpleName(); }
    }

    private static final class Look extends EntityLookHelper {
        private final Mob mob;
        Look(Mob mob, EntityLiving l) { super(l); this.mob = mob; }
        @Override public void func_75651_a(legacybridge.v1122.net.minecraft.entity.Entity target, float yaw, float pitch) {
            var t = LegacyTeleport.modern(target);
            if (t != null) mob.getLookControl().setLookAt(t, yaw, pitch);
        }
        @Override public void func_75650_a(double x, double y, double z, float yaw, float pitch) { mob.getLookControl().setLookAt(x, y, z, yaw, pitch); }
    }

    private static final class Move extends EntityMoveHelper {
        private final Mob mob;
        Move(Mob mob, EntityLiving l) { super(l); this.mob = mob; }
        @Override public boolean func_75640_a() { return mob.getMoveControl().hasWanted(); }
        @Override public void func_75642_a(double x, double y, double z, double speed) { mob.getMoveControl().setWantedPosition(x, y, z, speed); }
        @Override public void func_188488_a(float forward, float strafe) { mob.getMoveControl().strafe(forward, strafe); }
    }

    private static final class Jump extends EntityJumpHelper {
        private final Mob mob;
        Jump(Mob mob, EntityLiving l) { super(l); this.mob = mob; }
        @Override public void func_75660_a() { mob.getJumpControl().jump(); }
    }

    /** shortcut: getPath stays null, and a path the mod made is walked to its end by the mob's own way */
    private static final class Walk extends PathNavigateGround {
        private final Mob mob;
        Walk(Mob mob, EntityLiving l) { super(l, l.field_70170_p); this.mob = mob; }
        /** tryMoveToXYZ */
        @Override public boolean func_75492_a(double x, double y, double z, double speed) { return mob.getNavigation().moveTo(x, y, z, speed); }
        /** tryMoveToEntityLiving */
        @Override public boolean func_75497_a(legacybridge.v1122.net.minecraft.entity.Entity target, double speed) {
            var t = LegacyTeleport.modern(target);
            return t != null && mob.getNavigation().moveTo(t, speed);
        }
        /** setPath */
        @Override public boolean func_75484_a(Path path, double speed) {
            var end = path == null ? null : path.func_75870_c();
            return end != null && mob.getNavigation().moveTo(end.field_75839_a + 0.5, end.field_75837_b, end.field_75838_c + 0.5, speed);
        }
        /** noPath */
        @Override public boolean func_75500_f() { return mob.getNavigation().isDone(); }
        /** clearPath */
        @Override public void func_75499_g() { mob.getNavigation().stop(); }
        /** setSpeed */
        @Override public void func_75489_a(double speed) { mob.getNavigation().setSpeedModifier(speed); }
    }
}
