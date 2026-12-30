// Forge 1.12.2's animation event (hand-written): its name, and how far before the asked time it happened.
package legacybridge.v1122.net.minecraftforge.common.animation;

public final class Event implements Comparable<Event> {
    private final String event;
    private final float offset;
    public Event(String event, float offset) { this.event = event; this.offset = offset; }
    public String event() { return event; }
    public float offset() { return offset; }
    @Override public int compareTo(Event other) { return Float.compare(offset, other.offset); }
    @Override public String toString() { return "Event(" + event + ", " + offset + ")"; }
}
