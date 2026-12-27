// GENERATED STUB by tools/stubgen from the 1.12.2 API surface used by the target mods.
// Edit freely: stubgen never overwrites an existing file. Unimplemented members call Stub.hit(...).
package legacybridge.v1122.net.minecraftforge.client.model;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class ForgeBlockStateV1 extends legacybridge.v1122.net.minecraftforge.client.model.BlockStateLoader.Marker {
    protected ForgeBlockStateV1() {}

    /** Forge's transform JSON: "identity", or an object with translation (3 numbers), rotation / post-rotation (3 degrees x,y,z, or a list of single-axis {"x":90} objects) and scale (a number or 3 numbers). */
    public static class TRSRDeserializer implements com.google.gson.JsonDeserializer<legacybridge.v1122.net.minecraftforge.common.model.TRSRTransformation> {
        public static final legacybridge.v1122.net.minecraftforge.client.model.ForgeBlockStateV1.TRSRDeserializer INSTANCE = new TRSRDeserializer();
        public legacybridge.v1122.net.minecraftforge.common.model.TRSRTransformation deserialize(com.google.gson.JsonElement json, java.lang.reflect.Type type, com.google.gson.JsonDeserializationContext ctx) {
            if (json.isJsonPrimitive() && json.getAsString().equals("identity")) return legacybridge.v1122.net.minecraftforge.common.model.TRSRTransformation.identity();
            if (!json.isJsonObject()) throw new com.google.gson.JsonParseException("TRSR: expected \"identity\" or an object, got " + json);
            var o = json.getAsJsonObject();
            return new legacybridge.v1122.net.minecraftforge.common.model.TRSRTransformation(
                    o.has("translation") ? vec(o.get("translation"), 0F) : null, o.has("rotation") ? rot(o.get("rotation")) : null,
                    o.has("scale") ? (o.get("scale").isJsonArray() ? vec(o.get("scale"), 1F) : scalar(o.get("scale").getAsFloat())) : null, o.has("post-rotation") ? rot(o.get("post-rotation")) : null);
        }
        private static javax.vecmath.Vector3f scalar(float f) { return new javax.vecmath.Vector3f(f, f, f); }
        private static javax.vecmath.Vector3f vec(com.google.gson.JsonElement e, float dflt) {
            var a = e.getAsJsonArray();
            if (a.size() != 3) throw new com.google.gson.JsonParseException("TRSR: expected 3 numbers, got " + e);
            return new javax.vecmath.Vector3f(a.get(0).getAsFloat(), a.get(1).getAsFloat(), a.get(2).getAsFloat());
        }
        private static javax.vecmath.Quat4f rot(com.google.gson.JsonElement e) {
            var a = e.getAsJsonArray();
            if (a.size() == 3 && a.get(0).isJsonPrimitive()) return legacybridge.v1122.net.minecraftforge.common.model.TRSRTransformation.quatFromXYZDegrees(vec(e, 0F));
            var q = new javax.vecmath.Quat4f(0, 0, 0, 1); // each {"x":deg} turns about its axis, in order
            for (var el : a) for (var en : el.getAsJsonObject().entrySet()) {
                float r = (float) Math.toRadians(en.getValue().getAsFloat());
                var t = new javax.vecmath.Quat4f();
                switch (en.getKey()) {
                    case "x" -> t.set((float) Math.sin(r / 2), 0, 0, (float) Math.cos(r / 2));
                    case "y" -> t.set(0, (float) Math.sin(r / 2), 0, (float) Math.cos(r / 2));
                    case "z" -> t.set(0, 0, (float) Math.sin(r / 2), (float) Math.cos(r / 2));
                    default -> throw new com.google.gson.JsonParseException("TRSR: unknown rotation axis " + en.getKey());
                }
                q.mul(t);
            }
            return q;
        }
        protected TRSRDeserializer() {}
    }
}
