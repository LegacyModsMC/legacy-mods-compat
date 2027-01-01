package legacybridge.backend;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import legacybridge.v1122.net.minecraft.util.DamageSource;
import legacybridge.v1122.net.minecraftforge.common.ISpecialArmor;

/**
 * Forge 1.12.2's ISpecialArmor (D20 armour): worn armour whose mod decides how much damage it takes away and how it
 * wears for it (IC2's nano and quantum suits use energy). Forge's ArmorProperties.applyArmor, for a player.
 */
final class LegacyArmor {
    private LegacyArmor() {}

    /** The modern damage in 1.12.2 terms: its name and the flags armour code reads. */
    static DamageSource legacySource(net.minecraft.world.damagesource.DamageSource s) {
        var attacker = s.getEntity() instanceof Player p ? LegacyMenus.player(p) : null;
        // 1.12.2 code compares the shared sources by identity (IC2's quantum boots: source == DamageSource.FALL)
        if (s.getEntity() == null && s.getDirectEntity() == null && SHARED.containsKey(s.getMsgId())) return SHARED.get(s.getMsgId());
        var l = attacker != null ? new legacybridge.v1122.net.minecraft.util.EntityDamageSource(s.getMsgId(), attacker) : new DamageSource(s.getMsgId());
        return flags(s, l);
    }

    static DamageSource flags(net.minecraft.world.damagesource.DamageSource s, DamageSource l) {
        if (s.is(DamageTypeTags.BYPASSES_ARMOR)) l.func_76348_h();
        if (s.is(DamageTypeTags.IS_FIRE)) l.func_76361_j();
        if (s.is(DamageTypeTags.IS_PROJECTILE)) l.func_76349_b();
        if (s.is(DamageTypeTags.IS_EXPLOSION)) l.func_94540_d();
        if (s.is(DamageTypeTags.WITCH_RESISTANT_TO)) l.func_82726_p();
        if (s.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) l.func_76359_i();
        return l;
    }

    private static final java.util.Map<String, DamageSource> SHARED = new java.util.HashMap<>();
    static {
        for (var f : DamageSource.class.getFields())
            if (java.lang.reflect.Modifier.isStatic(f.getModifiers()) && f.getType() == DamageSource.class)
                try { var d = (DamageSource) f.get(null); SHARED.putIfAbsent(d.field_76373_n, d); } catch (IllegalAccessException ignored) { }
    }

    private static final EquipmentSlot[] ARMOR = {EquipmentSlot.FEET, EquipmentSlot.LEGS, EquipmentSlot.CHEST, EquipmentSlot.HEAD}; // 1.12.2's armour slot order

    /** Forge's ForgeHooks.getTotalArmorValue: what special armour adds to the bar, over the armour points the player's attribute has (it has none of these pieces'). */
    static int display(Player player) {
        int sum = 0;
        for (int i = 0; i < ARMOR.length; i++) {
            var stack = player.getItemBySlot(ARMOR[i]);
            if (!(stack.getItem() instanceof LegacyBridgeItem item) || !(item.legacy() instanceof ISpecialArmor special)) continue;
            if (item.legacy() instanceof legacybridge.v1122.net.minecraft.item.ItemArmor a) sum += a.field_77879_b;
            try { sum += special.getArmorDisplay(LegacyMenus.player(player), LegacyStacks.toLegacy(stack), i); }
            catch (RuntimeException | LinkageError ex) { LegacyBridgeMod.LOG.debug("legacy armour {} failed to say what it shows", item.legacy().getRegistryName(), ex); }
        }
        return sum;
    }

    static void onIncomingDamage(LivingIncomingDamageEvent e) {
        if (!(e.getEntity() instanceof Player player) || !(player.level() instanceof ServerLevel)) return;
        record Worn(EquipmentSlot slot, LegacyBridgeItem item, legacybridge.v1122.net.minecraft.item.ItemStack stack, ISpecialArmor.ArmorProperties props) {}
        java.util.List<Worn> worn = new java.util.ArrayList<>();
        DamageSource source = null;
        var lp = LegacyMenus.player(player);
        double damage = e.getAmount();
        for (int i = 0; i < ARMOR.length; i++) {
            var stack = player.getItemBySlot(ARMOR[i]);
            if (!(stack.getItem() instanceof LegacyBridgeItem item) || !(item.legacy() instanceof ISpecialArmor special)) continue;
            var l = LegacyStacks.toLegacy(stack);
            if (l == null) continue;
            if (source == null) source = legacySource(e.getSource());
            try {
                var props = special.getProperties(lp, l, source, damage, i);
                if (props == null) continue;
                props = props.copy();
                props.Slot = i;
                worn.add(new Worn(ARMOR[i], item, l, props));
            } catch (RuntimeException | LinkageError ex) {
                LegacyBridgeMod.LOG.error("legacy armour {} failed to say what it absorbs", item.legacy().getRegistryName(), ex);
            }
        }
        if (worn.isEmpty()) return;
        worn.sort((a, b) -> a.props().compareTo(b.props()));
        // Forge: per priority group the ratios add up (at most 1); each piece absorbs its share, at most AbsorbMax
        double left = damage;
        int k = 0;
        while (k < worn.size() && left > 0) {
            int priority = worn.get(k).props().Priority;
            int end = k;
            double total = 0;
            while (end < worn.size() && worn.get(end).props().Priority == priority) total += worn.get(end++).props().AbsorbRatio;
            double scale = total > 1 ? 1 / total : 1;
            double groupStart = left;
            for (int j = k; j < end; j++) {
                var w = worn.get(j);
                double absorb = Math.min(groupStart * w.props().AbsorbRatio * scale, w.props().AbsorbMax);
                if (absorb <= 0) continue;
                left -= absorb;
                var before = w.stack().func_77946_l();
                try {
                    ((ISpecialArmor) w.item().legacy()).damageArmor(lp, w.stack(), source, Math.max(1, (int) absorb), w.props().Slot);
                } catch (RuntimeException | LinkageError ex) {
                    LegacyBridgeMod.LOG.error("legacy armour {} failed to wear", w.item().legacy().getRegistryName(), ex);
                }
                if (!legacybridge.v1122.net.minecraft.item.ItemStack.func_77989_b(before, w.stack())) player.setItemSlot(w.slot(), LegacyStacks.toModern(w.stack()));
            }
            k = end;
        }
        e.setAmount((float) Math.max(0, left));
    }
}
