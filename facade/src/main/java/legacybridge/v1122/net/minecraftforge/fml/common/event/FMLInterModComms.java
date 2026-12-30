// Started as a GENERATED STUB (tools/stubgen); hand-implemented to Forge 1.12.2's inter-mod messages.
package legacybridge.v1122.net.minecraftforge.fml.common.event;

import com.google.common.collect.ImmutableList;
import legacybridge.facade.lifecycle.LegacyModContainer;
import legacybridge.v1122.net.minecraft.item.ItemStack;
import legacybridge.v1122.net.minecraft.nbt.NBTTagCompound;
import legacybridge.v1122.net.minecraft.util.ResourceLocation;
import legacybridge.v1122.net.minecraftforge.fml.common.Loader;
import legacybridge.v1122.net.minecraftforge.fml.common.ModContainer;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Messages one mod queues for another. Each mod receives what was sent before the IMC step in one IMCEvent (after init,
 * before postInit); messages sent later wait until the receiver calls fetchRuntimeMessages, as in 1.12.2.
 */
@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class FMLInterModComms {
    private static final Map<String, List<IMCMessage>> QUEUE = new HashMap<>();

    protected FMLInterModComms() {}

    public static boolean sendMessage(String modId, String key, NBTTagCompound value) { return enqueue(modId, key, value); }
    public static boolean sendMessage(String modId, String key, ItemStack value) { return enqueue(modId, key, value); }
    public static boolean sendMessage(String modId, String key, ResourceLocation value) { return enqueue(modId, key, value); }
    public static boolean sendMessage(String modId, String key, String value) { return enqueue(modId, key, value); }
    /** The value names a class implementing Function; receivers ask for it with getFunctionValue. */
    public static boolean sendFunctionMessage(String modId, String key, String functionClassName) {
        return enqueue(modId, key, new FunctionName(functionClassName));
    }

    public static void sendRuntimeMessage(Object sender, String modId, String key, NBTTagCompound value) { enqueue(modId, key, value); }
    public static void sendRuntimeMessage(Object sender, String modId, String key, String value) { enqueue(modId, key, value); }
    public static void sendRuntimeMessage(Object sender, String modId, String key, ItemStack value) { enqueue(modId, key, value); }

    /** Messages for this mod (its @Mod instance) that arrived since its IMCEvent or its last fetch. */
    public static ImmutableList fetchRuntimeMessages(Object modInstance) {
        for (Object c : Loader.instance().getModList())
            if (c instanceof LegacyModContainer lc && lc.mod() == modInstance) return drain(lc.getModId());
        return ImmutableList.of();
    }

    /** Legacy Mods Compat internal: the IMCEvent for one mod, taking its queued messages. */
    public static IMCEvent imcEventFor(String modId) { return new IMCEvent(drain(modId)); }

    /** Legacy Mods Compat internal: forget all queued messages (tests). */
    public static synchronized void resetForTests() { QUEUE.clear(); }

    private static synchronized boolean enqueue(String modId, String key, Object value) {
        if (modId == null || key == null || value == null || !Loader.isModLoaded(modId)) return false;
        ModContainer active = Loader.instance().activeModContainer();
        String sender = active == null ? "minecraft" : active.getModId();
        QUEUE.computeIfAbsent(modId, k -> new ArrayList<>()).add(new IMCMessage(sender, key, value));
        return true;
    }

    private static synchronized ImmutableList drain(String modId) {
        List<IMCMessage> q = QUEUE.remove(modId);
        return q == null ? ImmutableList.of() : ImmutableList.copyOf(q);
    }

    record FunctionName(String className) {}

    public static class IMCEvent extends FMLEvent {
        private final ImmutableList messages;
        protected IMCEvent() { this(ImmutableList.of()); }
        IMCEvent(ImmutableList messages) { this.messages = messages; }
        public ImmutableList getMessages() { return messages; }
    }

    public static class IMCMessage {
        public final String key;
        private final String sender;
        private final Object value;

        protected IMCMessage() { this("minecraft", "", ""); }
        IMCMessage(String sender, String key, Object value) { this.sender = sender; this.key = key; this.value = value; }

        public String getSender() { return sender; }
        public Class getMessageType() { return value instanceof FunctionName ? java.util.function.Function.class : value.getClass(); }
        public boolean isStringMessage() { return value instanceof String; }
        public boolean isItemStackMessage() { return value instanceof ItemStack; }
        public boolean isNBTMessage() { return value instanceof NBTTagCompound; }
        public boolean isResourceLocationMessage() { return value instanceof ResourceLocation; }
        public boolean isFunctionMessage() { return value instanceof FunctionName; }
        public String getStringValue() { return (String) value; }
        public ItemStack getItemStackValue() { return (ItemStack) value; }
        public NBTTagCompound getNBTValue() { return (NBTTagCompound) value; }
        public ResourceLocation getResourceLocationValue() { return (ResourceLocation) value; }
        /** The sender's Function, loaded by class name and created with its no-argument constructor. */
        public java.util.Optional getFunctionValue(Class from, Class to) {
            try {
                LegacyModContainer src = Loader.instance().legacyContainer(sender); // the class lives in the sender's jar
                ClassLoader cl = src != null && src.mod() != null ? src.mod().getClass().getClassLoader() : FMLInterModComms.class.getClassLoader();
                Class<?> c = Class.forName(((FunctionName) value).className(), true, cl);
                return java.util.Optional.of(c.getDeclaredConstructor().newInstance());
            } catch (ReflectiveOperationException | ClassCastException e) {
                return java.util.Optional.empty();
            }
        }
        @Override public String toString() { return sender; }
    }
}
