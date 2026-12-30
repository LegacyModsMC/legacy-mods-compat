// Forge 1.12.2's animation state machine from an "asms/" file (hand-written).
package legacybridge.v1122.net.minecraftforge.common.model.animation;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import legacybridge.v1122.net.minecraft.util.ResourceLocation;
import legacybridge.v1122.net.minecraftforge.common.animation.Event;
import legacybridge.v1122.net.minecraftforge.common.animation.ITimeValue;
import legacybridge.v1122.net.minecraftforge.common.animation.TimeValues;
import legacybridge.v1122.net.minecraftforge.common.model.IModelState;
import legacybridge.v1122.net.minecraftforge.common.model.TRSRTransformation;
import org.apache.commons.lang3.tuple.Pair;

public final class AnimationStateMachine implements IAnimationStateMachine {
    private final Map<String, ITimeValue> parameters = new HashMap<>();
    private final Map<String, IClip> clips = new HashMap<>();
    private final Map<String, Set<String>> transitions = new HashMap<>();
    private String current;
    private float lastPoll = Float.NEGATIVE_INFINITY;
    private boolean special = true;

    /** The file's machine; the mod's own values take the place of parameters of the same name. */
    public AnimationStateMachine(JsonObject file, Map<String, ITimeValue> custom, java.util.function.BiFunction<ResourceLocation, String, Optional<? extends IClip>> modelClips) {
        if (file.has("parameters")) for (var e : file.getAsJsonObject("parameters").entrySet()) parameters.put(e.getKey(), TimeValues.legacyBridgeRead(e.getValue(), parameters::get));
        parameters.putAll(custom);
        if (file.has("clips")) for (var e : file.getAsJsonObject("clips").entrySet()) clips.put(e.getKey(), clip(e.getValue(), modelClips));
        if (file.has("transitions")) for (var e : file.getAsJsonObject("transitions").entrySet()) {
            var to = new java.util.HashSet<String>();
            if (e.getValue() instanceof JsonArray list) list.forEach(t -> to.add(t.getAsString())); else to.add(e.getValue().getAsString());
            transitions.put(e.getKey(), to);
        }
        for (var s : file.getAsJsonArray("states")) if (!clips.containsKey(s.getAsString())) throw new JsonParseException("no clip for state " + s);
        current = file.get("start_state").getAsString();
        if (!clips.containsKey(current)) throw new JsonParseException("unknown state: " + current);
    }

    /** "#identity", "#clip", "ns:model@clip", ["apply", clip, time], ["slerp", from, to, input, progress] or ["trigger_positive", clip, value, event] */
    private IClip clip(JsonElement json, java.util.function.BiFunction<ResourceLocation, String, Optional<? extends IClip>> modelClips) {
        if (json instanceof JsonArray a) {
            var first = clip(a.get(1), modelClips);
            switch (a.get(0).getAsString()) {
                case "apply" -> {
                    var time = TimeValues.legacyBridgeRead(a.get(2), parameters::get);
                    return new IClip() {
                        @Override public IJointClip apply(IJoint joint) { var c = first.apply(joint); return t -> c.apply(time.apply(t)); }
                        @Override public Iterable<Event> pastEvents(float last, float now) { return first.pastEvents(time.apply(last), time.apply(now)); }
                    };
                }
                case "slerp" -> { // shortcut: turns to the second clip halfway instead of blending; blend the matrices when a mod uses it
                    var to = clip(a.get(2), modelClips);
                    var input = TimeValues.legacyBridgeRead(a.get(3), parameters::get);
                    var progress = TimeValues.legacyBridgeRead(a.get(4), parameters::get);
                    return joint -> { var x = first.apply(joint); var y = to.apply(joint); return t -> (progress.apply(t) < 0.5F ? x : y).apply(input.apply(t)); };
                }
                case "trigger_positive" -> {
                    var value = TimeValues.legacyBridgeRead(a.get(2), parameters::get);
                    String event = a.get(3).getAsString();
                    return new IClip() {
                        @Override public IJointClip apply(IJoint joint) { return first.apply(joint); }
                        @Override public Iterable<Event> pastEvents(float last, float now) {
                            if (!(value.apply(last) < 0 && value.apply(now) >= 0)) return first.pastEvents(last, now);
                            var out = new ArrayList<Event>(List.of(new Event(event, 0)));
                            first.pastEvents(last, now).forEach(out::add);
                            out.sort(null);
                            return out;
                        }
                    };
                }
                default -> throw new JsonParseException("Unknown Clip type " + a.get(0));
            }
        }
        String name = json.getAsString();
        if (name.equals("#identity")) return joint -> t -> TRSRTransformation.identity();
        if (name.startsWith("#")) {
            var other = new Object() { IClip get() { var c = clips.get(name.substring(1)); if (c == null) throw new IllegalArgumentException("Couldn't resolve clip " + name); return c; } };
            return new IClip() { // looked up when used: clips may name later ones
                @Override public IJointClip apply(IJoint joint) { return other.get().apply(joint); }
                @Override public Iterable<Event> pastEvents(float last, float now) { return other.get().pastEvents(last, now); }
            };
        }
        int at = name.lastIndexOf('@');
        if (at < 0) throw new JsonParseException("expected Clip, got " + json);
        var found = modelClips.apply(new ResourceLocation(name.substring(0, at)), name.substring(at + 1));
        if (found.isPresent()) return found.get();
        org.apache.logging.log4j.LogManager.getLogger("LegacyBridge").error("Unable to find clip {} in the model {}", name.substring(at + 1), name.substring(0, at));
        return joint -> t -> TRSRTransformation.identity();
    }

    @Override public synchronized Pair<IModelState, Iterable<Event>> apply(float time) {
        float last = lastPoll == Float.NEGATIVE_INFINITY ? time : lastPoll;
        var clip = clips.get(current);
        var events = new ArrayList<Event>();
        clip.pastEvents(last, time).forEach(events::add);
        lastPoll = time;
        if (special) {
            for (var e : events.reversed()) {
                if (e.event().startsWith("!transition:")) transition(e.event().substring("!transition:".length()));
                else if (e.event().startsWith("!")) org.apache.logging.log4j.LogManager.getLogger("LegacyBridge").error("Unknown special event \"{}\", ignoring.", e.event());
            }
            events.removeIf(e -> e.event().startsWith("!"));
        }
        IModelState state = new IModelState() {
            @Override public Optional apply(Optional part) { return part.isPresent() && part.get() instanceof IJoint joint ? Optional.of(clip.apply(joint).apply(time)) : Optional.empty(); }
        };
        return Pair.of(state, events);
    }
    @Override public synchronized void transition(String to) {
        if (!clips.containsKey(to)) throw new IllegalStateException("unknown state: " + to);
        if (!transitions.getOrDefault(current, Set.of()).contains(to)) throw new IllegalArgumentException("no transition from current clip \"" + current + "\" to the clip \"" + to + "\" found.");
        current = to;
    }
    @Override public String currentState() { return current; }
    @Override public void shouldHandleSpecialEvents(boolean value) { special = value; }
}
