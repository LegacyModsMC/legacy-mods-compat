package legacybridge.backend;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/**
 * Which parts of a game test run: all of them (the merge check), or the few named on the command line while a fix is being worked on.
 * The multiplayer parts keep their places in the schedule; the clock of both sides jumps over the parts left out.
 */
final class LegacyMpTimeline {
    /** -Pparts=combat,... (multiplayer) and -Psections=drops,... (smoke); empty: everything. */
    static final Set<String> PARTS = names("legacybridge.mpParts"), SECTIONS = names("legacybridge.smokeSections");

    /** The first ticks (the scene is built, the client sets its clock) and the last (both reports) always run. */
    static final int LEAD = 60, TAIL = 10;

    private final Set<String> chosen;
    private final List<int[]> skipped = new ArrayList<>(); // {from, to}, in order

    LegacyMpTimeline(Set<String> chosen) { this.chosen = chosen; }

    static Set<String> names(String property) {
        String v = System.getProperty(property, "");
        return v.isBlank() ? Set.of() : Set.of(v.split(","));
    }

    static boolean section(String name) { return SECTIONS.isEmpty() || SECTIONS.contains(name); }

    boolean on(String part) { return chosen.isEmpty() || chosen.contains(part); }

    /** Adds a part, in schedule order; {@code end} is the end of the whole schedule. */
    LegacyMpTimeline part(String name, int start, int length, int end) {
        int from = Math.max(start, LEAD), to = Math.min(start + length, end - TAIL);
        if (!on(name) && from < to) skipped.add(new int[] {from, to});
        return this;
    }

    /** The schedule's tick after {@code played} ticks of play. */
    int tick(int played) {
        int t = played;
        for (int[] s : skipped) if (t >= s[0]) t += s[1] - s[0];
        return t;
    }

    boolean skips(int tick) {
        for (int[] s : skipped) if (tick >= s[0] && tick < s[1]) return true;
        return false;
    }
}
