package legacybridge.v1122.net.minecraft.block.state.pattern;

import com.google.common.cache.LoadingCache;
import legacybridge.v1122.net.minecraft.block.state.BlockWorldState;
import legacybridge.v1122.net.minecraft.util.EnumFacing;
import legacybridge.v1122.net.minecraft.util.math.BlockPos;

/** 1.12.2 BlockPattern: the cache and PatternHelper that portals use to find their frame (the Aether's teleporter). shortcut: no pattern matching (match()); add it when a mod builds one with FactoryBlockPattern. */
public class BlockPattern {
    /** createLoadingCache */
    public static LoadingCache func_181627_a(legacybridge.v1122.net.minecraft.world.World world, boolean forceLoad) {
        return com.google.common.cache.CacheBuilder.newBuilder().build(new com.google.common.cache.CacheLoader<BlockPos, BlockWorldState>() {
            @Override public BlockWorldState load(BlockPos pos) { return new BlockWorldState(world, pos, forceLoad); }
        });
    }
    /** translateOffset: palm/thumb/finger offsets from a corner, the hand facing finger with thumb up (1.12.2) */
    protected static BlockPos func_177683_a(BlockPos pos, EnumFacing finger, EnumFacing thumb, int palm, int thumbOff, int fingerOff) {
        if (finger == thumb || finger == thumb.func_176734_d()) throw new IllegalArgumentException("Invalid forwards & up combination");
        int fx = finger.func_82601_c(), fy = finger.func_96559_d(), fz = finger.func_82599_e();
        int tx = thumb.func_82601_c(), ty = thumb.func_96559_d(), tz = thumb.func_82599_e();
        int cx = fy * tz - fz * ty, cy = fz * tx - fx * tz, cz = fx * ty - fy * tx; // finger x thumb
        return pos.func_177982_a(tx * -thumbOff + cx * palm + fx * fingerOff, ty * -thumbOff + cy * palm + fy * fingerOff, tz * -thumbOff + cz * palm + fz * fingerOff);
    }
    protected BlockPattern() {}

    public static class PatternHelper {
        private final BlockPos frontTopLeft;
        private final EnumFacing forwards, up;
        private final LoadingCache cache;
        private final int width, height, depth;
        public PatternHelper(BlockPos p0, EnumFacing p1, EnumFacing p2, LoadingCache p3, int p4, int p5, int p6) {
            frontTopLeft = p0; forwards = p1; up = p2; cache = p3; width = p4; height = p5; depth = p6;
        }
        /** getFrontTopLeft */
        public BlockPos func_181117_a() { return frontTopLeft; }
        /** getForwards */
        public EnumFacing func_177669_b() { return forwards; }
        /** getUp */
        public EnumFacing func_177668_c() { return up; }
        /** getWidth */
        public int func_181118_d() { return width; }
        /** getHeight */
        public int func_181119_e() { return height; }
        /** translateOffset */
        public BlockWorldState func_177670_a(int p0, int p1, int p2) {
            return (BlockWorldState) cache.getUnchecked(BlockPattern.func_177683_a(frontTopLeft, forwards, up, p0, p1, p2));
        }
        protected PatternHelper() { frontTopLeft = null; forwards = up = null; cache = null; width = height = depth = 0; }
    }
}
