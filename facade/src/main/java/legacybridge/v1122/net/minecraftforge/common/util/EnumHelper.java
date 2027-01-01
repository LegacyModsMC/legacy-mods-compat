// Started as a GENERATED STUB (tools/stubgen); hand-implemented (KNOWN_ISSUES K12).
package legacybridge.v1122.net.minecraftforge.common.util;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import java.util.HashMap;
import java.util.Map;
import legacybridge.v1122.net.minecraft.item.EnumRarity;
import legacybridge.v1122.net.minecraft.item.Item;
import legacybridge.v1122.net.minecraft.item.ItemArmor;

/**
 * Forge's runtime enum extension. 1.12.2 Forge rewrote the enum's internals with reflection, which
 * Java 25 forbids; here the enum's own constructor is called through a private method-handle lookup,
 * which the JVM allows (only javac and Constructor.newInstance refuse enums).
 */
public class EnumHelper {
    private static final Map<Class<?>, Integer> added = new HashMap<>();

    public static ItemArmor.ArmorMaterial addArmorMaterial(String name, String textureName, int durability,
            int[] reductionAmounts, int enchantability, legacybridge.v1122.net.minecraft.util.SoundEvent soundOnEquip, float toughness) {
        return (ItemArmor.ArmorMaterial) addEnum(ItemArmor.ArmorMaterial.class, name,
                new Class[]{String.class, int.class, int[].class, int.class, legacybridge.v1122.net.minecraft.util.SoundEvent.class, float.class},
                new Object[]{textureName, durability, reductionAmounts, enchantability, soundOnEquip, toughness});
    }

    public static Item.ToolMaterial addToolMaterial(String name, int harvestLevel, int maxUses, float efficiency, float damage, int enchantability) {
        return (Item.ToolMaterial) addEnum(Item.ToolMaterial.class, name,
                new Class[]{int.class, int.class, float.class, float.class, int.class},
                new Object[]{harvestLevel, maxUses, efficiency, damage, enchantability});
    }

    /**
     * As Forge 1.12.2: a new constant, appended to values() (so EnumSet and EnumMap, which size themselves by values(), hold it).
     * The core loader makes legacy enums' values field writable. shortcut: valueOf(name) doesn't find it, and an enum whose
     * values() Java already cached (EnumSet made before the addition) keeps the old size; revisit if a mod needs either.
     */
    public static Enum addEnum(Class enumType, String name, Class[] paramTypes, Object[] values) {
        try {
            EnumHelper.class.getModule().addReads(enumType.getModule());
            Class[] full = new Class[paramTypes.length + 2];
            full[0] = String.class;
            full[1] = int.class;
            System.arraycopy(paramTypes, 0, full, 2, paramTypes.length);
            MethodHandle ctor = MethodHandles.privateLookupIn(enumType, MethodHandles.lookup())
                    .findConstructor(enumType, MethodType.methodType(void.class, full));
            var lookup = MethodHandles.privateLookupIn(enumType, MethodHandles.lookup());
            java.lang.reflect.Field valuesField = null;
            for (var f : enumType.getDeclaredFields())
                if (f.isSynthetic() && java.lang.reflect.Modifier.isStatic(f.getModifiers()) && !java.lang.reflect.Modifier.isFinal(f.getModifiers()) && f.getType() == enumType.arrayType()) valuesField = f;
            Object[] args = new Object[values.length + 2];
            args[0] = name;
            System.arraycopy(values, 0, args, 2, values.length);
            synchronized (added) {
                if (valuesField != null) { // read the array directly: getEnumConstants() would cache the old size
                    var handle = lookup.unreflectVarHandle(valuesField);
                    Object[] old = (Object[]) handle.get();
                    args[1] = old.length;
                    Object constant = ctor.invokeWithArguments(args);
                    Object[] grown = java.util.Arrays.copyOf(old, old.length + 1);
                    grown[old.length] = constant;
                    handle.set(grown);
                    return (Enum) constant;
                }
                args[1] = enumType.getEnumConstants().length + added.merge(enumType, 1, Integer::sum) - 1; // a modern enum: next free ordinal only
            }
            return (Enum) ctor.invokeWithArguments(args);
        } catch (Throwable t) {
            throw new RuntimeException("Legacy Mods Compat: could not add enum constant " + name + " to " + enumType.getName(), t);
        }
    }

    protected EnumHelper() {}
    public static EnumRarity addRarity(String p0, legacybridge.v1122.net.minecraft.util.text.TextFormatting p1, String p2) {
        return (EnumRarity) addEnum(EnumRarity.class, p0, new Class[] {legacybridge.v1122.net.minecraft.util.text.TextFormatting.class}, new Object[] {p1}); // shortcut: the display name (p2) is not kept
    }
}
