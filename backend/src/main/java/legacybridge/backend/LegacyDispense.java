package legacybridge.backend;

import net.minecraft.core.dispenser.BlockSource;
import net.minecraft.core.dispenser.DefaultDispenseItemBehavior;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.DispenserBlock;

/**
 * 1.12.2 dispenser behaviours (BlockDispenser.DISPENSE_BEHAVIOR_REGISTRY: IC2's dynamite is thrown) run by the modern dispenser:
 * each registered legacy item's bridged item gets a behaviour that hands the legacy one a 1.12.2 block source and the stack.
 * The modern dispenser keeps its own sound and animation.
 */
final class LegacyDispense {
    private LegacyDispense() {}

    /** What legacy behaviours dispensed (the smoke reads it). */
    static final java.util.List<String> DISPENSED = new java.util.concurrent.CopyOnWriteArrayList<>();

    /** After the mods' loading: their registrations are in. */
    static void register() {
        var registry = legacybridge.v1122.net.minecraft.block.BlockDispenser.field_149943_a;
        int n = 0;
        for (Object key : registry.func_148742_b()) {
            if (!(key instanceof legacybridge.v1122.net.minecraft.item.Item legacyItem)) continue;
            var behaviour = (legacybridge.v1122.net.minecraft.dispenser.IBehaviorDispenseItem) registry.func_82594_a(key);
            for (var b : LegacyRegistration.bridgedItems()) {
                if (b.legacy() != legacyItem) continue;
                DispenserBlock.registerBehavior(b.modern(), new DefaultDispenseItemBehavior() {
                    @Override protected ItemStack execute(BlockSource source, ItemStack stack) {
                        var legacyStack = LegacyStacks.toLegacy(stack);
                        if (legacyStack == null) return super.execute(source, stack);
                        var p = source.pos();
                        var facing = legacybridge.v1122.net.minecraft.util.EnumFacing.values()[source.state().getValue(DispenserBlock.FACING).ordinal()];
                        var legacySource = new legacybridge.facade.world.LegacyBlockSource(LegacyWorlds.get(source.level()), new legacybridge.v1122.net.minecraft.util.math.BlockPos(p.getX(), p.getY(), p.getZ()), facing);
                        try {
                            int before = legacyStack.func_190916_E();
                            var left = behaviour.func_82482_a(legacySource, legacyStack);
                            DISPENSED.add(b.id() + " " + before + "->" + (left == null ? 0 : left.func_190916_E()));
                            return left == null || left.func_190926_b() ? ItemStack.EMPTY : LegacyStacks.toModern(left);
                        } catch (RuntimeException | LinkageError e) {
                            LegacyBridgeMod.LOG.error("legacy dispenser behaviour of {} failed", b.id(), e);
                            return stack;
                        }
                    }
                });
                n++;
            }
        }
        LegacyBridgeMod.LOG.info("legacy dispenser behaviours: {} registered", n);
    }
}
