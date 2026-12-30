// Forge 1.12.2's time values (hand-written), and how animation files write them.
package legacybridge.v1122.net.minecraftforge.common.animation;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonParseException;
import java.util.function.Function;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public final class TimeValues {
    protected TimeValues() {}

    public enum IdentityValue implements ITimeValue {
        INSTANCE;
        @Override public float apply(float input) { return input; }
    }
    public static final class ConstValue implements ITimeValue {
        private final float output;
        public ConstValue(float output) { this.output = output; }
        @Override public float apply(float input) { return output; }
    }
    /** a number the mod sets */
    public static final class VariableValue implements ITimeValue {
        private float output;
        public VariableValue(float initial) { output = initial; }
        protected VariableValue() {}
        public void setValue(float value) { output = value; }
        @Override public float apply(float input) { return output; }
    }

    /**
     * A number, "#name" (another parameter, "#identity" the time itself), ["compose", outer, inner], or [operators, argument...]: each operator
     * works on the result so far. + - * /, m and M the lesser and greater, r and R down and up to a multiple, f and F how far from those.
     */
    public static ITimeValue legacyBridgeRead(JsonElement json, Function<String, ITimeValue> parameters) {
        if (json.isJsonPrimitive() && json.getAsJsonPrimitive().isNumber()) return new ConstValue(json.getAsFloat());
        if (json.isJsonPrimitive() && json.getAsString().startsWith("#")) {
            String name = json.getAsString().substring(1);
            // looked up when used: parameters may name later ones
            return name.equals("identity") ? IdentityValue.INSTANCE : input -> {
                var value = parameters.apply(name);
                if (value == null) throw new IllegalArgumentException("Couldn't resolve parameter " + name);
                return value.apply(input);
            };
        }
        if (!(json instanceof JsonArray list) || list.size() < 2) throw new JsonParseException("expected TimeValue, got " + json);
        String ops = list.get(0).getAsString();
        var args = new ITimeValue[list.size() - 1];
        for (int i = 0; i < args.length; i++) args[i] = legacyBridgeRead(list.get(i + 1), parameters);
        if (ops.equals("compose") && args.length == 2) return input -> args[0].apply(args[1].apply(input));
        if (!ops.matches("[-+*/mMrRfF]+") || ops.length() != args.length) throw new JsonParseException("Unknown TimeValue type \"" + ops + "\"");
        return input -> {
            float ret = input;
            for (int i = 0; i < args.length; i++) {
                float by = args[i].apply(input);
                ret = switch (ops.charAt(i)) {
                    case '+' -> ret + by;
                    case '-' -> ret - by;
                    case '*' -> ret * by;
                    case '/' -> ret / by;
                    case 'm' -> Math.min(ret, by);
                    case 'M' -> Math.max(ret, by);
                    case 'r' -> (float) Math.floor(ret / by) * by;
                    case 'R' -> (float) Math.ceil(ret / by) * by;
                    case 'f' -> ret - (float) Math.floor(ret / by) * by;
                    default -> (float) Math.ceil(ret / by) * by - ret;
                };
            }
            return ret;
        };
    }
}
