// GENERATED STUB by tools/stubgen from the 1.12.2 API surface used by the target mods.
// Edit freely: stubgen never overwrites an existing file. Unimplemented members call Stub.hit(...).
package legacybridge.v1122.net.minecraft.advancements;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public interface ICriterionTrigger<T> {
    default legacybridge.v1122.net.minecraft.util.ResourceLocation func_192163_a() {
        legacybridge.facade.Stub.hit("ICriterionTrigger.func_192163_a()Lnet/minecraft/util/ResourceLocation;");
        return null;
    }
    default void func_192165_a(legacybridge.v1122.net.minecraft.advancements.PlayerAdvancements p0, legacybridge.v1122.net.minecraft.advancements.ICriterionTrigger.Listener p1) {
        legacybridge.facade.Stub.hit("ICriterionTrigger.func_192165_a(Lnet/minecraft/advancements/PlayerAdvancements;Lnet/minecraft/advancements/ICriterionTrigger$Listener;)V");
    }
    default void func_192164_b(legacybridge.v1122.net.minecraft.advancements.PlayerAdvancements p0, legacybridge.v1122.net.minecraft.advancements.ICriterionTrigger.Listener p1) {
        legacybridge.facade.Stub.hit("ICriterionTrigger.func_192164_b(Lnet/minecraft/advancements/PlayerAdvancements;Lnet/minecraft/advancements/ICriterionTrigger$Listener;)V");
    }
    default void func_192167_a(legacybridge.v1122.net.minecraft.advancements.PlayerAdvancements p0) {
        legacybridge.facade.Stub.hit("ICriterionTrigger.func_192167_a(Lnet/minecraft/advancements/PlayerAdvancements;)V");
    }
    default legacybridge.v1122.net.minecraft.advancements.ICriterionInstance func_192166_a(com.google.gson.JsonObject p0, com.google.gson.JsonDeserializationContext p1) {
        legacybridge.facade.Stub.hit("ICriterionTrigger.func_192166_a(Lcom/google/gson/JsonObject;Lcom/google/gson/JsonDeserializationContext;)Lnet/minecraft/advancements/ICriterionInstance;");
        return null;
    }

    public static class Listener<T> {
        private ICriterionInstance instance;
        private Runnable grant;
        public legacybridge.v1122.net.minecraft.advancements.ICriterionInstance func_192158_a() { return instance; }
        /** grantCriterion */
        public void func_192159_a(legacybridge.v1122.net.minecraft.advancements.PlayerAdvancements p0) { if (grant != null) grant.run(); }
        public Listener(ICriterionInstance instance, Runnable grant) { this.instance = instance; this.grant = grant; }
        protected Listener() {}
    }
}
