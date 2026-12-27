// GENERATED STUB by tools/stubgen from the 1.12.2 API surface used by the target mods.
// Edit freely: stubgen never overwrites an existing file. Unimplemented members call Stub.hit(...).
package legacybridge.v1122.net.minecraft.advancements.critereon;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class EntityPredicate {
    private String type;
    /** test. shortcut: the entity type only */
    public boolean func_192482_a(legacybridge.v1122.net.minecraft.entity.player.EntityPlayerMP p0, legacybridge.v1122.net.minecraft.entity.Entity p1) {
        if (type == null) return true;
        var key = p1 == null ? null : legacybridge.v1122.net.minecraft.entity.EntityList.func_191301_a(p1);
        return key != null && type.equals(key.toString());
    }
    /** deserialize */
    public static legacybridge.v1122.net.minecraft.advancements.critereon.EntityPredicate func_192481_a(com.google.gson.JsonElement p0) {
        var out = new EntityPredicate();
        if (p0 != null && p0.isJsonObject() && p0.getAsJsonObject().has("type")) {
            var t = p0.getAsJsonObject().get("type").getAsString();
            out.type = t.contains(":") ? t : "minecraft:" + t;
        }
        return out;
    }
    protected EntityPredicate() {}
}
