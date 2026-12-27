package legacybridge.v1122.net.minecraftforge.event.terraingen;

import legacybridge.v1122.net.minecraft.world.gen.NoiseGeneratorOctaves;
import legacybridge.v1122.net.minecraft.world.gen.NoiseGeneratorSimplex;

/** A chunk generator's noise, before it is used: a handler may put its own in its place. */
@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class InitNoiseGensEvent<T extends InitNoiseGensEvent.Context> extends legacybridge.v1122.net.minecraftforge.event.world.WorldEvent {
    private java.util.Random rand;
    private T original, newValues;
    public InitNoiseGensEvent(legacybridge.v1122.net.minecraft.world.World world, java.util.Random rand, T original) { super(world); this.rand = rand; this.original = original; newValues = (T) original.clone(); }
    protected InitNoiseGensEvent() {}
    public java.util.Random getRandom() { return rand; }
    public T getOriginal() { return original; }
    public T getNewValues() { return newValues; }

    public static class Context implements Cloneable {
        private NoiseGeneratorOctaves lperlin1, lperlin2, perlin, scale, depth;
        public Context(NoiseGeneratorOctaves lperlin1, NoiseGeneratorOctaves lperlin2, NoiseGeneratorOctaves perlin, NoiseGeneratorOctaves scale, NoiseGeneratorOctaves depth) {
            this.lperlin1 = lperlin1; this.lperlin2 = lperlin2; this.perlin = perlin; this.scale = scale; this.depth = depth;
        }
        protected Context() {}
        public NoiseGeneratorOctaves getLPerlin1() { return lperlin1; }
        public NoiseGeneratorOctaves getLPerlin2() { return lperlin2; }
        public NoiseGeneratorOctaves getPerlin() { return perlin; }
        public NoiseGeneratorOctaves getScale() { return scale; }
        public NoiseGeneratorOctaves getDepth() { return depth; }
        public void setLPerlin1(NoiseGeneratorOctaves v) { lperlin1 = v; }
        public void setLPerlin2(NoiseGeneratorOctaves v) { lperlin2 = v; }
        public void setPerlin(NoiseGeneratorOctaves v) { perlin = v; }
        public void setScale(NoiseGeneratorOctaves v) { scale = v; }
        public void setDepth(NoiseGeneratorOctaves v) { depth = v; }
        @Override public Context clone() { try { return (Context) super.clone(); } catch (CloneNotSupportedException e) { throw new AssertionError(e); } }
    }

    public static class ContextEnd extends Context {
        private NoiseGeneratorSimplex island;
        public ContextEnd(NoiseGeneratorOctaves lperlin1, NoiseGeneratorOctaves lperlin2, NoiseGeneratorOctaves perlin, NoiseGeneratorOctaves scale, NoiseGeneratorOctaves depth, NoiseGeneratorSimplex island) {
            super(lperlin1, lperlin2, perlin, scale, depth); this.island = island;
        }
        protected ContextEnd() {}
        public NoiseGeneratorSimplex getIsland() { return island; }
        public void setIsland(NoiseGeneratorSimplex v) { island = v; }
    }
}
