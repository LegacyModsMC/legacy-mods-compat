// Started as a GENERATED STUB (tools/stubgen); hand-implemented to Forge 1.12.2 semantics.
package legacybridge.v1122.net.minecraftforge.fml.common.gameevent;

/** Forge 1.12.2 tick events: posted on the Forge bus at the START and END of each tick (D16). */
@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class TickEvent extends legacybridge.v1122.net.minecraftforge.fml.common.eventhandler.Event {
    public enum Type { WORLD, PLAYER, CLIENT, SERVER, RENDER }
    public enum Phase { START, END }

    public Type type;
    public legacybridge.v1122.net.minecraftforge.fml.relauncher.Side side;
    public Phase phase;

    public TickEvent(Type type, legacybridge.v1122.net.minecraftforge.fml.relauncher.Side side, Phase phase) { this.type = type; this.side = side; this.phase = phase; }
    protected TickEvent() {}

    public static class ServerTickEvent extends TickEvent {
        public ServerTickEvent(Phase phase) { super(Type.SERVER, legacybridge.v1122.net.minecraftforge.fml.relauncher.Side.SERVER, phase); }
        protected ServerTickEvent() {}
    }

    public static class ClientTickEvent extends TickEvent {
        public ClientTickEvent(Phase phase) { super(Type.CLIENT, legacybridge.v1122.net.minecraftforge.fml.relauncher.Side.CLIENT, phase); }
        protected ClientTickEvent() {}
    }

    public static class WorldTickEvent extends TickEvent {
        public legacybridge.v1122.net.minecraft.world.World world;
        public WorldTickEvent(legacybridge.v1122.net.minecraftforge.fml.relauncher.Side side, Phase phase, legacybridge.v1122.net.minecraft.world.World world) { super(Type.WORLD, side, phase); this.world = world; }
        protected WorldTickEvent() {}
    }

    public static class PlayerTickEvent extends TickEvent {
        public legacybridge.v1122.net.minecraft.entity.player.EntityPlayer player;
        public PlayerTickEvent(Phase phase, legacybridge.v1122.net.minecraft.entity.player.EntityPlayer player) { this(phase, player, legacybridge.v1122.net.minecraftforge.fml.relauncher.Side.SERVER); }
        /** Legacy Mods Compat: the client side ticks its own player too, as 1.12.2 */
        public PlayerTickEvent(Phase phase, legacybridge.v1122.net.minecraft.entity.player.EntityPlayer player, legacybridge.v1122.net.minecraftforge.fml.relauncher.Side side) { super(Type.PLAYER, side, phase); this.player = player; }
        protected PlayerTickEvent() {}
    }

    public static class RenderTickEvent extends TickEvent {
        public float renderTickTime;
        public RenderTickEvent(Phase phase, float renderTickTime) { super(Type.RENDER, legacybridge.v1122.net.minecraftforge.fml.relauncher.Side.CLIENT, phase); this.renderTickTime = renderTickTime; }
        protected RenderTickEvent() {}
    }
}
