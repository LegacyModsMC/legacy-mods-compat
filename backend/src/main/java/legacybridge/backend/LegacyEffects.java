package legacybridge.backend;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.registries.RegisterEvent;

/**
 * D20 effects: a mod's own 1.12.2 Potion is a modern status effect that runs the mod's performEffect/isReady;
 * vanilla ones map by name. Legacy code adds effects through EntityLivingBase.addPotionEffect.
 */
final class LegacyEffects {
    private LegacyEffects() {}

    /** The modern effect standing for a mod's Potion. */
    static final class Effect extends MobEffect {
        private final legacybridge.v1122.net.minecraft.potion.Potion legacy;
        Effect(legacybridge.v1122.net.minecraft.potion.Potion legacy) {
            super(legacy.func_76398_f() ? MobEffectCategory.HARMFUL : MobEffectCategory.BENEFICIAL, legacy.func_76401_j());
            this.legacy = legacy;
            legacy.field_111188_I.forEach((attribute, m) -> { // what it does to speed, health...: Tinkers' piggyback pack slows its carrier
                var a = LegacyAttributes.BY_NAME.get(attribute.func_111108_a());
                if (a != null) addAttributeModifier(a, NeoForgeBackend.modifierId(m.func_111167_a()), m.func_111164_d(), net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation.values()[m.func_111169_c()]);
            });
        }
        @Override public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) {
            try { return legacy.func_76397_a(duration, amplifier); } catch (RuntimeException | LinkageError e) { return false; }
        }
        @Override public boolean applyEffectTick(ServerLevel level, LivingEntity entity, int amplifier) {
            try {
                var le = entity instanceof Player p ? LegacyMenus.player(p) : LegacyDamage.legacy(entity);
                if (le instanceof legacybridge.v1122.net.minecraft.entity.EntityLivingBase living) legacy.func_76394_a(living, amplifier);
            }
            catch (RuntimeException | LinkageError e) { LegacyBridgeMod.LOG.debug("legacy effect {} failed", legacy.getRegistryName(), e); }
            return true;
        }
    }

    @SuppressWarnings("unchecked")
    static void register(RegisterEvent event) {
        var reg = (legacybridge.facade.registry.LegacyRegistry<legacybridge.v1122.net.minecraft.potion.Potion>) legacybridge.v1122.net.minecraftforge.fml.common.registry.ForgeRegistries.POTIONS;
        int n = 0;
        for (var e : reg.freeze("modern effect registration").entrySet()) {
            if (e.getKey().func_110624_b().equals("minecraft")) continue;
            var legacy = e.getValue();
            event.register(Registries.MOB_EFFECT, LegacyRegistration.modernId(e.getKey()), () -> new Effect(legacy));
            n++;
        }
        LegacyBridgeMod.LOG.info("legacy effects: {} registered", n);
    }

    /** A splash potion also reaches the mods' mobs, which the game doesn't count as living (ThrownSplashPotion.onHitAsPotion's sums). shortcut: no lingering clouds or tipped arrows */
    static void splash(net.neoforged.neoforge.event.entity.ProjectileImpactEvent event) {
        if (!(event.getProjectile() instanceof net.minecraft.world.entity.projectile.throwableitemprojectile.ThrownSplashPotion thrown) || thrown.level().isClientSide()) return;
        var item = thrown.getItem();
        var contents = item.getOrDefault(net.minecraft.core.component.DataComponents.POTION_CONTENTS, net.minecraft.world.item.alchemy.PotionContents.EMPTY);
        var box = thrown.getBoundingBox().move(event.getRayTraceResult().getLocation().subtract(thrown.position()));
        for (var b : thrown.level().getEntitiesOfClass(LegacyBridgeEntity.class, box.inflate(4, 2, 4))) {
            double dist = box.distanceToSqr(b.getBoundingBox());
            if (!(b.legacy() instanceof legacybridge.v1122.net.minecraft.entity.EntityLivingBase mob) || dist >= 16) continue;
            double scale = 1 - Math.sqrt(dist) / 4;
            for (var e : contents.getAllEffects()) {
                var potion = (legacybridge.v1122.net.minecraft.potion.Potion) legacybridge.v1122.net.minecraft.potion.Potion.field_188414_b.func_82594_a(new legacybridge.v1122.net.minecraft.util.ResourceLocation(e.getEffect().unwrapKey().orElseThrow().identifier().toString()));
                if (potion == null) continue; // newer than 1.12.2
                int duration = e.mapDuration(d -> (int) (scale * d * item.getOrDefault(net.minecraft.core.component.DataComponents.POTION_DURATION_SCALE, 1F) + 0.5));
                if (e.getEffect().value().isInstantaneous()) potion.legacyBridgeInstant(mob, e.getAmplifier(), scale);
                else if (duration > 20) mob.func_70690_d(new legacybridge.v1122.net.minecraft.potion.PotionEffect(potion, duration, e.getAmplifier()));
            }
        }
    }

    static void add(net.minecraft.world.entity.LivingEntity p, String effect, int duration, int amplifier, boolean ambient, boolean particles) {
        var id = Identifier.tryParse(effect);
        var holder = id == null ? null : BuiltInRegistries.MOB_EFFECT.get(id).orElse(null);
        if (holder == null) { LegacyBridgeMod.LOG.debug("legacy effect {} has no modern effect", effect); return; }
        p.addEffect(new MobEffectInstance(holder, duration, amplifier, ambient, particles));
    }
}
