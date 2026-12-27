package legacybridge.backend;

import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

import java.util.Map;

/** Damage between the two worlds: a 1.12.2 DamageSource as the game's own (legacy code hurts a player or a vanilla mob), and the other way round with both entities. */
final class LegacyDamage {
    private LegacyDamage() {}

    /** Names several damage types share, or that changed. */
    private static final Map<String, ResourceKey<DamageType>> BY_NAME = Map.of("mob", DamageTypes.MOB_ATTACK, "player", DamageTypes.PLAYER_ATTACK, "arrow", DamageTypes.ARROW, "thrown", DamageTypes.THROWN,
            "explosion", DamageTypes.EXPLOSION, "explosion.player", DamageTypes.PLAYER_EXPLOSION, "onFire", DamageTypes.ON_FIRE, "magic", DamageTypes.MAGIC, "generic", DamageTypes.GENERIC, "outOfWorld", DamageTypes.FELL_OUT_OF_WORLD);

    /** A mod's own name has no damage type: the nearest by its flags. */
    private static Holder<DamageType> type(ServerLevel level, legacybridge.v1122.net.minecraft.util.DamageSource s, boolean attacked, boolean byPlayer) {
        var types = level.registryAccess().lookupOrThrow(Registries.DAMAGE_TYPE);
        String name = s.func_76355_l();
        var key = BY_NAME.get(name);
        Holder<DamageType> h = key != null ? types.getOrThrow(key) : types.listElements().filter(t -> t.value().msgId().equals(name)).findFirst().orElse(null);
        if (h != null && (!s.func_76363_c() || h.is(DamageTypeTags.BYPASSES_ARMOR))) return h;
        return types.getOrThrow(s.func_94541_c() ? byPlayer ? DamageTypes.PLAYER_EXPLOSION : DamageTypes.EXPLOSION
                : s.func_76363_c() || s.func_82725_o() ? attacked ? DamageTypes.INDIRECT_MAGIC : DamageTypes.MAGIC
                : s.func_76347_k() ? DamageTypes.IN_FIRE
                : s.func_76352_a() ? DamageTypes.THROWN
                : byPlayer ? DamageTypes.PLAYER_ATTACK : attacked ? DamageTypes.MOB_ATTACK : DamageTypes.GENERIC);
    }

    /** attackEntityFrom on a creature the game runs. */
    static boolean hurt(LivingEntity victim, legacybridge.v1122.net.minecraft.util.DamageSource s, float amount) {
        if (!(victim.level() instanceof ServerLevel level) || s == null) return false;
        var by = s.func_76346_g();
        Entity attacker = by == null ? null : LegacyTeleport.modern(by), direct = s.func_76364_f() == null ? null : LegacyTeleport.modern(s.func_76364_f());
        var source = new DamageSource(type(level, s, by != null, attacker instanceof Player), direct == null ? attacker : direct, attacker) {
            /** The mod's own words ("was corrupted by Taint"), by 1.12.2's rules, when its language file has them. */
            @Override public net.minecraft.network.chat.Component getLocalizedDeathMessage(LivingEntity victim) {
                String key = "death.attack." + s.func_76355_l();
                if (!known(key) || BY_NAME.containsKey(s.func_76355_l())) return super.getLocalizedDeathMessage(victim);
                var killer = getEntity() != null ? getEntity() : getDirectEntity() != null ? getDirectEntity() : victim.getKillCredit();
                if (killer == null) return net.minecraft.network.chat.Component.translatable(key, victim.getDisplayName());
                if (getEntity() == null && getDirectEntity() == null) // nobody's blow, but in a fight
                    return net.minecraft.network.chat.Component.translatable(known(key + ".player") ? key + ".player" : key, victim.getDisplayName(), killer.getDisplayName());
                var held = killer instanceof LivingEntity l ? l.getMainHandItem() : net.minecraft.world.item.ItemStack.EMPTY;
                return held.has(net.minecraft.core.component.DataComponents.CUSTOM_NAME) && known(key + ".item")
                        ? net.minecraft.network.chat.Component.translatable(key + ".item", victim.getDisplayName(), killer.getDisplayName(), held.getDisplayName())
                        : net.minecraft.network.chat.Component.translatable(key, victim.getDisplayName(), killer.getDisplayName());
            }
            private static boolean known(String key) { return legacybridge.v1122.net.minecraft.util.text.translation.I18n.func_94522_b(key); }
        };
        // the game scales a living attacker's damage to a player by difficulty; a bridged mob isn't one to it, so as 1.12.2's EntityPlayer did
        if (victim instanceof Player && !source.scalesWithDifficulty() && attacker instanceof LegacyBridgeEntity && by instanceof legacybridge.v1122.net.minecraft.entity.EntityLivingBase)
            amount = switch (level.getDifficulty()) { case PEACEFUL -> 0F; case EASY -> Math.min(amount / 2F + 1F, amount); case NORMAL -> amount; case HARD -> amount * 1.5F; };
        if (amount <= 0F && victim instanceof Player) return false;
        LegacyMobView.commit(victim);
        boolean hurt = victim.hurtServer(level, source, amount);
        LegacyMobView.refresh(victim);
        return hurt;
    }

    /** The legacy entity for any modern one on the server: a bridged entity's own, a player's, a dropped item's, a vanilla one's stand-in; null if 1.12.2 had none such. */
    static legacybridge.v1122.net.minecraft.entity.Entity legacy(Entity e) {
        if (e == null) return null;
        if (e instanceof LegacyBridgeEntity || e instanceof Player) return LegacyBridgeEntity.legacyOf(e);
        if (e.level().isClientSide()) return null;
        if (e instanceof net.minecraft.world.entity.item.ItemEntity i) return LegacyItemEntityView.of(LegacyWorlds.get(e.level()), i);
        var living = LegacyMobView.of(e);
        return living != null ? living : LegacyMobView.standIn(e);
    }

    /** The modern damage in 1.12.2 terms, with who did it (a zombie) and what hit (its arrow). */
    static legacybridge.v1122.net.minecraft.util.DamageSource source(DamageSource s) {
        var by = legacy(s.getEntity());
        var direct = s.getDirectEntity() == s.getEntity() ? by : legacy(s.getDirectEntity());
        if (by == null && direct == null) return LegacyArmor.legacySource(s);
        return LegacyArmor.flags(s, direct == by ? new legacybridge.v1122.net.minecraft.util.EntityDamageSource(s.getMsgId(), by)
                : new legacybridge.v1122.net.minecraft.util.EntityDamageSourceIndirect(s.getMsgId(), direct, by));
    }
}
