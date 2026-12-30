package legacybridge.facade.client;

import static org.junit.jupiter.api.Assertions.*;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.util.Map;
import javax.vecmath.Point3f;
import legacybridge.v1122.net.minecraftforge.common.animation.TimeValues;
import legacybridge.v1122.net.minecraftforge.common.model.animation.AnimationStateMachine;
import org.junit.jupiter.api.Test;

/** Forge's animation files: a lid that rises over one second, and a machine that starts at the next whole cycle and goes on by itself. */
class LegacyArmatureTest {
    private static JsonObject json(String s) { return JsonParser.parseString(s.replace('\'', '"')).getAsJsonObject(); }
    private final LegacyArmature lid = new LegacyArmature(json("""
            {'joints': {'lid': {'1': [1.0]}}, 'clips': {
              'rise': {'loop': false, 'joint_clips': {'lid': [{'variable': 'offset_y', 'type': 'uniform', 'interpolation': 'linear', 'samples': [0, 1]}]}, 'events': {'0.5': 'half'}},
              'spin': {'loop': true, 'joint_clips': {'lid': [
                {'variable': 'axis_y', 'type': 'uniform', 'interpolation': 'nearest', 'samples': [1]},
                {'variable': 'angle', 'type': 'uniform', 'interpolation': 'linear', 'samples': [0, 120, 240]}]}, 'events': {}}}}"""));

    private AnimationStateMachine machine(String clips, String states, String transitions, Map<String, legacybridge.v1122.net.minecraftforge.common.animation.ITimeValue> own) {
        return new AnimationStateMachine(json("{'parameters': {'half': ['/', 2], 'end': ['-', '#start']}, 'clips': " + clips + ", 'states': " + states + ", 'transitions': " + transitions + ", 'start_state': 'a'}"), own, (model, clip) -> lid.clip(clip));
    }
    private Point3f corner(AnimationStateMachine m, float time) {
        var p = new Point3f(1, 0, 0.5F);
        lid.place(m.apply(time).getLeft(), 1).transform(p);
        return p;
    }

    @Test void movesOnlyItsBoxes() {
        var m = machine("{'a': ['apply', 'x:lid@rise', '#half']}", "['a']", "{}", Map.of());
        assertEquals(0.25F, corner(m, 0.5F).y, 1e-5);
        assertEquals(1, corner(m, 9).y, 1e-5); // stays up
        assertNull(lid.place(m.apply(1).getLeft(), 0));
    }
    @Test void turnsAboutTheMiddle() {
        var p = corner(machine("{'a': 'x:lid@spin'}", "['a']", "{}", Map.of()), 1.25F); // a quarter past the whole: 90 degrees
        assertEquals(0.5, p.x, 1e-5);
        assertEquals(0, p.z, 1e-5);
    }
    @Test void tellsWhatHappened() {
        var m = machine("{'a': 'x:lid@rise'}", "['a']", "{}", Map.of());
        assertFalse(m.apply(0.4F).getRight().iterator().hasNext());
        assertEquals("half", m.apply(0.6F).getRight().iterator().next().event());
    }
    @Test void goesOnByItself() {
        var start = new TimeValues.VariableValue(2);
        var m = machine("{'a': '#identity', 'b': ['trigger_positive', '#a', '#end', '!transition:c'], 'c': 'x:lid@spin'}", "['a', 'b', 'c']", "{'a': 'b', 'b': ['c']}", Map.of("start", start));
        assertThrows(IllegalArgumentException.class, () -> m.transition("c"));
        m.transition("b");
        m.apply(1);
        assertEquals("b", m.currentState());
        assertFalse(m.apply(2.1F).getRight().iterator().hasNext()); // its own signs aren't shown to the mod
        assertEquals("c", m.currentState());
    }
    @Test void sums() {
        var up = TimeValues.legacyBridgeRead(JsonParser.parseString("[\"compose\", [\"R\", 4], [\"+\", \"#identity\"]]"), n -> null);
        assertEquals(12, up.apply(5)); // 10, up to a multiple of 4
    }
}
