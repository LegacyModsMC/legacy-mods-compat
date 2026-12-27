package legacybridge.v1122.net.minecraftforge.event.world;

/** Forge 1.12.2: a note block sounds. */
@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class NoteBlockEvent extends BlockEvent {
    private int note;
    protected NoteBlockEvent() {}
    protected NoteBlockEvent(legacybridge.v1122.net.minecraft.world.World world, legacybridge.v1122.net.minecraft.util.math.BlockPos pos, legacybridge.v1122.net.minecraft.block.state.IBlockState state, int note) { super(world, pos, state); this.note = note; }
    public int getVanillaNoteId() { return note; }

    public enum Instrument {
        PIANO, BASSDRUM, SNARE, CLICKS, BASSGUITAR, FLUTE, BELL, GUITAR, CHIME, XYLOPHONE;
    }

    @legacybridge.v1122.net.minecraftforge.fml.common.eventhandler.Cancelable
    public static class Play extends NoteBlockEvent {
        private Instrument instrument;
        protected Play() {}
        public Play(legacybridge.v1122.net.minecraft.world.World world, legacybridge.v1122.net.minecraft.util.math.BlockPos pos, legacybridge.v1122.net.minecraft.block.state.IBlockState state, int note, Instrument instrument) { super(world, pos, state, note); this.instrument = instrument; }
        public Instrument getInstrument() { return instrument; }
    }
}
