package legacybridge.backend;

import java.io.IOException;
import java.nio.file.Path;
import java.util.Optional;

import com.google.gson.JsonObject;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.neoforged.neoforge.common.loot.IGlobalLootModifier;
import net.neoforged.neoforge.common.loot.LootModifier;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

/**
 * What mods add to vanilla loot tables. 1.12.2 mods add pools on LootTableLoadEvent; the bridge's LootTableManager posts it for a
 * stand-in of the vanilla table, and this global loot modifier rolls that stand-in on top of the game's own chest or mob.
 */
final class LegacyLoot extends LootModifier {
    static final DeferredRegister<MapCodec<? extends IGlobalLootModifier>> MODIFIERS = DeferredRegister.create(NeoForgeRegistries.Keys.GLOBAL_LOOT_MODIFIER_SERIALIZERS, "legacybridge");
    private static final MapCodec<LegacyLoot> CODEC = RecordCodecBuilder.mapCodec(i -> codecStart(i).apply(i, LegacyLoot::new));
    static { MODIFIERS.register("mod_additions", () -> CODEC); }

    private LegacyLoot(Optional<Holder<LootItemCondition>> condition, int priority) { super(condition, priority); }

    static void write(Path dir) throws IOException {
        JsonObject modifier = new JsonObject();
        modifier.addProperty("type", "legacybridge:mod_additions");
        LegacyClientAssets.write(dir.resolve("data/legacybridge/loot_modifiers/mod_additions.json"), modifier);
    }

    /** 1.12.2's name for a vanilla table: the same, but for the blacksmith's chest */
    static String legacyName(String path) { return path.equals("chests/village/village_weaponsmith") ? "chests/village_blacksmith" : path; }

    @Override protected ObjectArrayList<ItemStack> doApply(ObjectArrayList<ItemStack> loot, LootContext context) {
        var id = context.getQueriedLootTableId();
        if (!id.getNamespace().equals("minecraft") || !id.getPath().startsWith("chests/") && !id.getPath().startsWith("entities/")) return loot;
        var table = legacybridge.v1122.net.minecraft.world.World.legacyBridgeLootTables()
                .legacyBridgeAdditions(new legacybridge.v1122.net.minecraft.util.ResourceLocation("minecraft", legacyName(id.getPath())));
        int looting = context.getOptional(LootContextParams.ATTACKING_ENTITY) instanceof LivingEntity killer
                ? EnchantmentHelper.getEnchantmentLevel(context.getLevel().registryAccess().lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(Enchantments.LOOTING), killer) : 0;
        var looted = context.getOptional(LootContextParams.THIS_ENTITY);
        var fire = legacybridge.v1122.net.minecraft.world.storage.loot.LootTable.ON_FIRE;
        fire.set(looted != null && looted.isOnFire());
        try {
            for (var stack : table.legacyBridgeGenerate(new java.util.Random(context.getRandom().nextLong()), context.hasParameter(LootContextParams.LAST_DAMAGE_PLAYER), looting)) {
                var modern = LegacyStacks.toModern(stack);
                if (!modern.isEmpty()) loot.add(modern);
            }
        } catch (RuntimeException | LinkageError e) { // a mod's entry must not stop a chest from filling
            LegacyBridgeMod.LOG.error("a mod's loot for {} failed", id, e);
        } finally { fire.set(false); }
        return loot;
    }

    @Override public MapCodec<? extends IGlobalLootModifier> codec() { return CODEC; }
}
