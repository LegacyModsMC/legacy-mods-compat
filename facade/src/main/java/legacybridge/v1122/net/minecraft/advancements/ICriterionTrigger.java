package legacybridge.v1122.net.minecraft.advancements;

import legacybridge.facade.Stub;

public interface ICriterionTrigger<T> {
    default legacybridge.v1122.net.minecraft.util.ResourceLocation func_192163_a() {
        Stub.hit("ICriterionTrigger.func_192163_a()Lnet/minecraft/util/ResourceLocation;");
        return null;
    }
    default void func_192165_a(PlayerAdvancements p0, ICriterionTrigger.Listener p1) {
        Stub.hit("ICriterionTrigger.func_192165_a(Lnet/minecraft/advancements/PlayerAdvancements;Lnet/minecraft/advancements/ICriterionTrigger$Listener;)V");
    }
    default ICriterionInstance func_192166_a(com.google.gson.JsonObject p0, com.google.gson.JsonDeserializationContext p1) {
        Stub.hit("ICriterionTrigger.func_192166_a(Lcom/google/gson/JsonObject;Lcom/google/gson/JsonDeserializationContext;)Lnet/minecraft/advancements/ICriterionInstance;");
        return null;
    }

    public static class Listener<T> {
        private ICriterionInstance instance;
        private Runnable grant;
        public ICriterionInstance func_192158_a() { return instance; }
        /** grantCriterion */
        public void func_192159_a(PlayerAdvancements p0) { if (grant != null) grant.run(); }
        public Listener(ICriterionInstance instance, Runnable grant) { this.instance = instance; this.grant = grant; }
        protected Listener() {}
    }
}
