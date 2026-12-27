// Hand-written to 1.12.2's ModifiableAttributeInstance: an entity's value of one attribute.
package legacybridge.v1122.net.minecraft.entity.ai.attributes;

import legacybridge.facade.backend.Backend;
import legacybridge.v1122.net.minecraft.entity.Entity;

public class ModifiableAttributeInstance implements IAttributeInstance {
    private final IAttribute attribute;
    private double base;
    private final java.util.Map<java.util.UUID, AttributeModifier> modifiers = new java.util.LinkedHashMap<>();
    /** The real player these stand for: its modifiers go to the real attribute, whose value (modifiers included) is then the base here. */
    private Entity real;

    public ModifiableAttributeInstance(AbstractAttributeMap map, IAttribute attribute) {
        this.attribute = attribute;
        this.base = attribute.func_111110_b();
    }

    public ModifiableAttributeInstance legacyBridgeReal(Entity e) { real = e; return this; }

    private Runnable changed = () -> {};
    /** Told of every change made by a mod (a mod's own attribute is kept with the real creature, and its clients see it) */
    public ModifiableAttributeInstance legacyBridgeOnChange(Runnable r) { changed = r; return this; }
    /** Not as it was made */
    public boolean legacyBridgeSet() { return base != attribute.func_111110_b() || !modifiers.isEmpty(); }
    public void legacyBridgeReload(legacybridge.v1122.net.minecraft.nbt.NBTTagCompound nbt) { modifiers.clear(); legacyBridgeLoad(nbt); }

    /** As 1.12.2's SharedMonsterAttributes wrote it: base value and the modifiers meant to be saved */
    public legacybridge.v1122.net.minecraft.nbt.NBTTagCompound legacyBridgeSave() {
        var nbt = new legacybridge.v1122.net.minecraft.nbt.NBTTagCompound();
        nbt.func_74778_a("Name", attribute.func_111108_a());
        nbt.func_74780_a("Base", base);
        var list = new legacybridge.v1122.net.minecraft.nbt.NBTTagList();
        for (var m : modifiers.values()) if (m.func_111165_e()) {
            var j = new legacybridge.v1122.net.minecraft.nbt.NBTTagCompound();
            j.func_74778_a("Name", m.func_111166_b());
            j.func_74780_a("Amount", m.func_111164_d());
            j.func_74768_a("Operation", m.func_111169_c());
            j.func_74772_a("UUIDMost", m.func_111167_a().getMostSignificantBits());
            j.func_74772_a("UUIDLeast", m.func_111167_a().getLeastSignificantBits());
            list.func_74742_a(j);
        }
        nbt.func_74782_a("Modifiers", list);
        return nbt;
    }
    public ModifiableAttributeInstance legacyBridgeLoad(legacybridge.v1122.net.minecraft.nbt.NBTTagCompound nbt) {
        base = nbt.func_74769_h("Base");
        var list = nbt.func_150295_c("Modifiers", 10);
        for (int i = 0; i < list.func_74745_c(); i++) {
            var j = list.func_150305_b(i);
            var id = new java.util.UUID(j.func_74763_f("UUIDMost"), j.func_74763_f("UUIDLeast"));
            modifiers.put(id, new AttributeModifier(id, j.func_74779_i("Name"), j.func_74769_h("Amount"), j.func_74762_e("Operation")));
        }
        return this;
    }

    @Override public IAttribute func_111123_a() { return attribute; }
    @Override public double func_111125_b() { return base; }
    @Override public void func_111128_a(double v) { if (base == v) return; base = v; changed.run(); }
    /** getAttributeValue, as 1.12.2's computeValue */
    @Override public double func_111126_e() {
        double start = base, value;
        if (real == null) for (var m : modifiers.values()) if (m.func_111169_c() == 0) start += m.func_111164_d();
        value = start;
        if (real == null) {
            for (var m : modifiers.values()) if (m.func_111169_c() == 1) value += start * m.func_111164_d();
            for (var m : modifiers.values()) if (m.func_111169_c() == 2) value *= 1 + m.func_111164_d();
        }
        return attribute instanceof RangedAttribute r ? r.func_111109_a(value) : value;
    }
    @Override public boolean func_180374_a(AttributeModifier m) { return func_111127_a(m.func_111167_a()) != null; }
    @Override public AttributeModifier func_111127_a(java.util.UUID id) {
        if (real != null) {
            var there = Backend.Holder.get().hasModifier(real, attribute.func_111108_a(), id);
            if (there != null && !there) return null; // gone with a death or a relog
            if (there != null && !modifiers.containsKey(id)) return new AttributeModifier(id, "legacybridge", 0, 0); // saved with the player
        }
        return modifiers.get(id);
    }
    @Override public void func_111121_a(AttributeModifier m) {
        modifiers.put(m.func_111167_a(), m); // shortcut: 1.12.2 threw on a second apply; here it replaces
        if (real != null) Backend.Holder.get().setModifier(real, attribute.func_111108_a(), m.func_111167_a(), m.func_111164_d(), m.func_111169_c(), m.func_111165_e());
        changed.run();
    }
    @Override public void func_111124_b(AttributeModifier m) {
        boolean had = modifiers.remove(m.func_111167_a()) != null;
        if (real != null) Backend.Holder.get().removeModifier(real, attribute.func_111108_a(), m.func_111167_a());
        if (had) changed.run();
    }
}
