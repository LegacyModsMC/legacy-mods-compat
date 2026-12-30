package legacybridge.v1122.net.minecraftforge.event.terraingen;

import legacybridge.v1122.net.minecraft.world.gen.IChunkGenerator;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class ChunkGeneratorEvent extends legacybridge.v1122.net.minecraftforge.fml.common.eventhandler.Event {
    private IChunkGenerator gen;
    public ChunkGeneratorEvent(IChunkGenerator gen) { this.gen = gen; }
    protected ChunkGeneratorEvent() {}
    public IChunkGenerator getGen() { return gen; }

    /** Posted by the generator itself: DENY means it takes the handler's noise field. */
    @legacybridge.v1122.net.minecraftforge.fml.common.eventhandler.Event.HasResult
    public static class InitNoiseField extends ChunkGeneratorEvent {
        private double[] noisefield;
        private int posX, posY, posZ, sizeX, sizeY, sizeZ;
        public InitNoiseField(IChunkGenerator gen, double[] noisefield, int posX, int posY, int posZ, int sizeX, int sizeY, int sizeZ) {
            super(gen); this.noisefield = noisefield;
            this.posX = posX; this.posY = posY; this.posZ = posZ; this.sizeX = sizeX; this.sizeY = sizeY; this.sizeZ = sizeZ;
        }
        protected InitNoiseField() {}
        public double[] getNoisefield() { return noisefield; }
        public void setNoisefield(double[] v) { noisefield = v; }
        public int getPosX() { return posX; }
        public int getPosY() { return posY; }
        public int getPosZ() { return posZ; }
        public int getSizeX() { return sizeX; }
        public int getSizeY() { return sizeY; }
        public int getSizeZ() { return sizeZ; }
    }
    // ---- added by tools/stubgen --merge
    public static class ReplaceBiomeBlocks extends legacybridge.v1122.net.minecraftforge.event.terraingen.ChunkGeneratorEvent {
        public ReplaceBiomeBlocks(legacybridge.v1122.net.minecraft.world.gen.IChunkGenerator p0, int p1, int p2, legacybridge.v1122.net.minecraft.world.chunk.ChunkPrimer p3, legacybridge.v1122.net.minecraft.world.World p4) {
            legacybridge.facade.Stub.hit("ChunkGeneratorEvent$ReplaceBiomeBlocks.<init>(Lnet/minecraft/world/gen/IChunkGenerator;IILnet/minecraft/world/chunk/ChunkPrimer;Lnet/minecraft/world/World;)V");
        }
        protected ReplaceBiomeBlocks() {}
    }
}
