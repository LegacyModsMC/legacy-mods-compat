// Started as a GENERATED STUB (tools/stubgen); hand-implemented to 1.12.2's EntityDataManager as plain per-entity storage.
// values live on each side's legacy entity; the bridge entity sends a snapshot (legacyBridgeSnapshot, plain values, stacks, positions, facings, owners) to its client copy, which applies it (legacyBridgeApply, by registration order). shortcut: other value types (ItemStack, BlockPos, Optional) are not sent, and values are not saved here (mods save their own NBT).
package legacybridge.v1122.net.minecraft.network.datasync;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class EntityDataManager {
    private final java.util.Map<DataParameter, Object> values = java.util.Collections.synchronizedMap(new java.util.LinkedHashMap<>());
    public EntityDataManager() {}
    public EntityDataManager(legacybridge.v1122.net.minecraft.entity.Entity owner) {}
    /** createKey: a fresh key (identity), whatever its serializer */
    public static legacybridge.v1122.net.minecraft.network.datasync.DataParameter func_187226_a(java.lang.Class p0, legacybridge.v1122.net.minecraft.network.datasync.DataSerializer p1) {
        return new DataParameter();
    }
    /** register */
    public void func_187214_a(legacybridge.v1122.net.minecraft.network.datasync.DataParameter p0, java.lang.Object p1) { values.put(p0, p1); }
    /** get */
    public java.lang.Object func_187225_a(legacybridge.v1122.net.minecraft.network.datasync.DataParameter p0) { return values.get(p0); }
    /** set */
    public void func_187227_b(legacybridge.v1122.net.minecraft.network.datasync.DataParameter p0, java.lang.Object p1) { values.put(p0, p1); }

    private static final String SEP = "\u0001";

    /** The plain-valued parameters in registration order, as one string (a type letter and the value each; N = not sent). */
    public String legacyBridgeSnapshot() {
        StringBuilder sb = new StringBuilder();
        int n = 0;
        synchronized (values) {
            for (Object v : values.values()) {
                if (n++ > 0) sb.append(SEP);
                sb.append(v instanceof String x ? "S" + x : v instanceof Integer x ? "I" + x : v instanceof Boolean x ? "B" + x : v instanceof Float x ? "F" + x : v instanceof Byte x ? "Y" + x : v instanceof Long x ? "L" + x : v instanceof Double x ? "D" + x : other(v));
            }
        }
        return sb.toString();
    }

    private static String other(Object v) {
        if (v instanceof legacybridge.v1122.net.minecraft.item.ItemStack s) return s.func_190926_b() ? "K" : "K" + s.func_77955_b(new legacybridge.v1122.net.minecraft.nbt.NBTTagCompound());
        if (v instanceof legacybridge.v1122.net.minecraft.util.math.BlockPos p) return "P" + p.func_177986_g();
        if (v instanceof legacybridge.v1122.net.minecraft.util.EnumFacing f) return "G" + f.func_176745_a();
        if (v instanceof com.google.common.base.Optional o && (!o.isPresent() || o.get() instanceof java.util.UUID)) return "U" + (o.isPresent() ? o.get() : "");
        return "N";
    }

    /** Set the values a snapshot carries, by registration order (the client's entity registered the same keys in its constructor). */
    public void legacyBridgeApply(String snapshot) {
        String[] parts = snapshot.split(SEP, -1);
        synchronized (values) {
            int i = 0;
            for (var e : values.entrySet()) {
                if (i >= parts.length) break;
                String p = parts[i++];
                if (p.isEmpty() || p.charAt(0) == 'N') continue;
                String t = p.substring(1);
                try {
                    e.setValue(switch (p.charAt(0)) { case 'S' -> t; case 'I' -> Integer.valueOf(t); case 'B' -> Boolean.valueOf(t); case 'F' -> Float.valueOf(t); case 'Y' -> Byte.valueOf(t); case 'L' -> Long.valueOf(t);
                        case 'K' -> t.isEmpty() ? legacybridge.v1122.net.minecraft.item.ItemStack.field_190927_a : new legacybridge.v1122.net.minecraft.item.ItemStack(legacybridge.v1122.net.minecraft.nbt.JsonToNBT.func_180713_a(t));
                        case 'P' -> legacybridge.v1122.net.minecraft.util.math.BlockPos.func_177969_a(Long.parseLong(t)); case 'G' -> legacybridge.v1122.net.minecraft.util.EnumFacing.func_82600_a(Integer.parseInt(t));
                        case 'U' -> t.isEmpty() ? com.google.common.base.Optional.absent() : com.google.common.base.Optional.of(java.util.UUID.fromString(t)); case 'D' -> Double.valueOf(t); default -> e.getValue(); });
                } catch (IllegalArgumentException | legacybridge.v1122.net.minecraft.nbt.NBTException ignored) { /* keep the default */ }
            }
        }
    }
}
