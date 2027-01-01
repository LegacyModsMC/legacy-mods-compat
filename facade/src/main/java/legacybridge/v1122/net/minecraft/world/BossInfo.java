package legacybridge.v1122.net.minecraft.world;

public abstract class BossInfo {
    protected BossInfo() {}

    public enum Color {
        PINK, BLUE, RED, GREEN, YELLOW, PURPLE, WHITE;
    }

    public enum Overlay {
        PROGRESS, NOTCHED_6, NOTCHED_10, NOTCHED_12, NOTCHED_20;
    }
}
