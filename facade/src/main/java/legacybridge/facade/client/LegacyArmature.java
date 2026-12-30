package legacybridge.facade.client;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import javax.vecmath.AxisAngle4f;
import javax.vecmath.Matrix4f;
import javax.vecmath.Quat4f;
import javax.vecmath.Vector3f;
import legacybridge.v1122.net.minecraft.util.ResourceLocation;
import legacybridge.v1122.net.minecraftforge.common.animation.Event;
import legacybridge.v1122.net.minecraftforge.common.animation.ITimeValue;
import legacybridge.v1122.net.minecraftforge.common.model.IModelState;
import legacybridge.v1122.net.minecraftforge.common.model.TRSRTransformation;
import legacybridge.v1122.net.minecraftforge.common.model.animation.AnimationStateMachine;
import legacybridge.v1122.net.minecraftforge.common.model.animation.IAnimationStateMachine;
import legacybridge.v1122.net.minecraftforge.common.model.animation.IClip;
import legacybridge.v1122.net.minecraftforge.common.model.animation.IJoint;
import legacybridge.v1122.net.minecraftforge.common.model.animation.IJointClip;

/** Forge 1.12.2's "armatures/" file of a JSON model: which boxes belong to which joint, and the clips that move the joints. */
public final class LegacyArmature {
    private record Joint(String name) implements IJoint {}
    /** offset 0-2, scale 3-5, axis 6-8, angle 9, origin 10-12, overall scale 13 */
    private static final List<String> VARIABLES = List.of("offset_x", "offset_y", "offset_z", "scale_x", "scale_y", "scale_z", "axis_x", "axis_y", "axis_z", "angle", "origin_x", "origin_y", "origin_z", "scale");
    private record Curve(int variable, boolean linear, float[] samples) {
        float at(float time, boolean loop) {
            float t = time * (samples.length - (loop ? 0 : 1));
            int before = (int) Math.floor(t);
            float past = t - before;
            float a = samples[pick(before, loop)], b = samples[pick(before + 1, loop)];
            return linear ? a + (b - a) * past : past < 0.5F ? a : b;
        }
        private int pick(int i, boolean loop) { return loop ? Math.floorMod(i, samples.length) : Math.clamp(i, 0, samples.length - 1); }
    }

    /** box number -> joint -> weight */
    private final Map<Integer, Map<Joint, Float>> boxes = new HashMap<>();
    private final Map<String, IClip> clips = new HashMap<>();

    public LegacyArmature(JsonObject file) {
        if (file.has("joints")) for (var j : file.getAsJsonObject("joints").entrySet())
            for (var box : j.getValue().getAsJsonObject().entrySet()) {
                var weights = box.getValue().getAsJsonArray();
                if (!weights.isEmpty()) boxes.computeIfAbsent(Integer.valueOf(box.getKey()), k -> new java.util.LinkedHashMap<>()).put(new Joint(j.getKey()), weights.get(0).getAsFloat());
            }
        if (file.has("clips")) for (var c : file.getAsJsonObject("clips").entrySet()) clips.put(c.getKey(), clip(c.getValue().getAsJsonObject()));
    }

    public Optional<IClip> clip(String name) { return Optional.ofNullable(clips.get(name)); }

    private static IClip clip(JsonObject json) {
        boolean loop = json.has("loop") && json.get("loop").getAsBoolean();
        var moves = new HashMap<String, List<Curve>>();
        if (json.has("joint_clips")) for (var j : json.getAsJsonObject("joint_clips").entrySet()) {
            var curves = new ArrayList<Curve>();
            for (var e : j.getValue().getAsJsonArray()) {
                var o = e.getAsJsonObject();
                int variable = VARIABLES.indexOf(o.get("variable").getAsString());
                if (variable < 0) throw new com.google.gson.JsonParseException("Unknown variable " + o.get("variable"));
                JsonArray s = o.getAsJsonArray("samples");
                var samples = new float[s.size()];
                for (int i = 0; i < samples.length; i++) samples[i] = s.get(i).getAsFloat();
                curves.add(new Curve(variable, o.get("interpolation").getAsString().equals("linear"), samples));
            }
            moves.put(j.getKey(), curves);
        }
        var events = new ArrayList<Event>(); // here an event's offset is its place in the clip
        if (json.has("events")) for (var e : json.getAsJsonObject("events").entrySet()) events.add(new Event(e.getValue().getAsString(), Float.parseFloat(e.getKey())));
        return new IClip() {
            @Override public IJointClip apply(IJoint joint) {
                var curves = joint instanceof Joint j ? moves.get(j.name()) : null;
                if (curves == null) return t -> TRSRTransformation.identity();
                return t -> pose(curves, loop ? t - (float) Math.floor(t) : Math.clamp(t, 0F, 1F), loop);
            }
            @Override public Iterable<Event> pastEvents(float last, float now) {
                var out = new ArrayList<Event>();
                for (var e : events) { // the latest time it happened, if that is after the last look
                    float when = loop ? (float) Math.floor(now - e.offset()) + e.offset() : e.offset();
                    if (when > last && when <= now) out.add(new Event(e.event(), now - when));
                }
                out.sort(null);
                return out;
            }
        };
    }

    private static TRSRTransformation pose(List<Curve> curves, float time, boolean loop) {
        float[] v = {0, 0, 0, 1, 1, 1, 0, 0, 0, 0, 0.5F, 0.5F, 0.5F, 1};
        for (var c : curves) v[c.variable()] = c.at(time, loop);
        var turn = new Quat4f(0, 0, 0, 1);
        if (v[6] != 0 || v[7] != 0 || v[8] != 0) turn.set(new AxisAngle4f(v[6], v[7], v[8], (float) Math.toRadians(v[9])));
        var move = new TRSRTransformation(new Vector3f(v[0], v[1], v[2]), turn, new Vector3f(v[3] * v[13], v[4] * v[13], v[5] * v[13]), null);
        var origin = new Vector3f(v[10], v[11], v[12]);
        var back = new Vector3f(-v[10], -v[11], -v[12]);
        return new TRSRTransformation(origin, null, null, null).compose(move).compose(new TRSRTransformation(back, null, null, null));
    }

    /** Where the state puts a box, about the block's corner; null if it isn't moved. */
    Matrix4f place(IModelState state, int box) {
        if (state == null || !boxes.containsKey(box)) return null;
        var sum = new Matrix4f();
        float total = 0;
        for (var e : boxes.get(box).entrySet()) {
            Optional<?> at = state.apply(Optional.of(e.getKey()));
            if (!at.isPresent()) continue;
            var m = ((TRSRTransformation) at.get()).getMatrix();
            m.mul(e.getValue());
            sum.add(m);
            total += e.getValue();
        }
        if (total < 1e-5F) return null;
        sum.mul(1 / total);
        return sum;
    }

    /** ModelLoaderRegistry.loadASM: the machine of an "asms/" file; one that never moves if it can't be read. */
    public static IAnimationStateMachine machine(ResourceLocation location, Map<String, ITimeValue> parameters) {
        try {
            var json = LegacyJsonModel.json(location.func_110624_b(), location.func_110623_a());
            if (json == null) throw new java.io.FileNotFoundException(location.toString());
            return new AnimationStateMachine(json, parameters, (model, clip) -> {
                var found = legacybridge.v1122.net.minecraftforge.client.model.ModelLoaderRegistry.getModelOrMissing(model);
                return found.getClip(clip);
            });
        } catch (Exception e) {
            org.apache.logging.log4j.LogManager.getLogger("LegacyBridge").error("Exception loading Animation State Machine {}, skipping", location, e);
            return new AnimationStateMachine(com.google.gson.JsonParser.parseString("{\"clips\":{\"missingno\":\"#identity\"},\"states\":[\"missingno\"],\"start_state\":\"missingno\"}").getAsJsonObject(), Map.of(), (model, clip) -> Optional.empty());
        }
    }
}
