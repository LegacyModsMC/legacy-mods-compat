// Started as a GENERATED STUB (tools/stubgen); hand-implemented.
package legacybridge.v1122.net.minecraftforge.fml.common.registry;

import legacybridge.facade.registry.LegacyRegistry;

/** The 1.12.2 registries the target mods use, holding legacy objects (DECISIONS D12). */
@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class ForgeRegistries {
    public static final legacybridge.v1122.net.minecraftforge.registries.IForgeRegistry BLOCKS =
            new LegacyRegistry<>("minecraft:blocks", legacybridge.v1122.net.minecraft.block.Block.class);
    public static final legacybridge.v1122.net.minecraftforge.registries.IForgeRegistry ITEMS =
            new LegacyRegistry<>("minecraft:items", legacybridge.v1122.net.minecraft.item.Item.class, item -> {
                // Forge's ItemCallbacks.onAdd: an ItemBlock becomes its block's item.
                if (item instanceof legacybridge.v1122.net.minecraft.item.ItemBlock ib && ib.func_179223_d() != null)
                    legacybridge.v1122.net.minecraft.item.Item.legacyBridgeRegisterBlockItem(ib.func_179223_d(), item);
            });
    public static final legacybridge.v1122.net.minecraftforge.registries.IForgeRegistry POTIONS =
            new LegacyRegistry<>("minecraft:potions", legacybridge.v1122.net.minecraft.potion.Potion.class);
    // shortcut: holds only EntityEntry objects a mod registers itself (none of the targets do); those aren't bridged to modern
    // entities. Its event fires so RegistryEvent.Register<EntityEntry> listeners run; they register via EntityRegistry.registerModEntity.
    public static final legacybridge.v1122.net.minecraftforge.registries.IForgeRegistry ENTITIES =
            new LegacyRegistry<>("minecraft:entities", EntityEntry.class);
    public static final legacybridge.v1122.net.minecraftforge.registries.IForgeRegistry RECIPES =
            new LegacyRegistry<>("minecraft:recipes", legacybridge.v1122.net.minecraft.item.crafting.IRecipe.class);

    /** Registry-event order, as 1.12.2: blocks, items, then the rest by registry name. */
    public static java.util.List<LegacyRegistry<?>> inEventOrder() {
        var all = new java.util.ArrayList<LegacyRegistry<?>>(java.util.List.of((LegacyRegistry<?>) BLOCKS, (LegacyRegistry<?>) ITEMS, (LegacyRegistry<?>) POTIONS, (LegacyRegistry<?>) SOUND_EVENTS, (LegacyRegistry<?>) ENTITIES, (LegacyRegistry<?>) RECIPES, (LegacyRegistry<?>) BIOMES, (LegacyRegistry<?>) ENCHANTMENTS));
        all.addAll(MOD_REGISTRIES);
        return all;
    }

    /** Registries mods made with RegistryBuilder (in RegistryEvent.NewRegistry): their Register events come after the vanilla ones. */
    public static final java.util.List<LegacyRegistry<?>> MOD_REGISTRIES = new java.util.concurrent.CopyOnWriteArrayList<>();

    /** shortcut: holds the professions mods register (IC2 Classic's electrician) so their code runs; villagers themselves aren't bridged. */
    public static final legacybridge.v1122.net.minecraftforge.registries.IForgeRegistry VILLAGER_PROFESSIONS =
            new LegacyRegistry<>("minecraft:villagerprofessions", VillagerRegistry.VillagerProfession.class);

    protected ForgeRegistries() {}
    // Vanilla 1.12.2 content exists before anything reads these (DECISIONS D13).
    static { legacybridge.facade.vanilla.VanillaContent.bootstrap(); }
    // ---- added by tools/stubgen --merge
    /** shortcut: holds only the biomes mods register (the backend writes them as data-pack biomes); vanilla biomes aren't listed, add them when a mod looks one up here. */
    public static final legacybridge.v1122.net.minecraftforge.registries.IForgeRegistry BIOMES =
            new LegacyRegistry<>("minecraft:biomes", legacybridge.v1122.net.minecraft.world.biome.Biome.class, legacybridge.v1122.net.minecraft.world.biome.BridgedBiome::legacyBridgeRegister);
    // ---- added by tools/stubgen --merge
    /** shortcut: holds the sounds mods register; they aren't bridged to modern sound events (playback goes by name), vanilla sounds aren't listed. */
    public static final legacybridge.v1122.net.minecraftforge.registries.IForgeRegistry SOUND_EVENTS =
            new LegacyRegistry<>("minecraft:sound_events", legacybridge.v1122.net.minecraft.util.SoundEvent.class);
    /** 1.12.2's enchantments and the mods' own (the backend writes those as data-pack enchantments). */
    public static final legacybridge.v1122.net.minecraftforge.registries.IForgeRegistry ENCHANTMENTS =
            new LegacyRegistry<>("minecraft:enchantments", legacybridge.v1122.net.minecraft.enchantment.Enchantment.class, legacybridge.v1122.net.minecraft.enchantment.Enchantment::legacyBridgeRegister);
    static { for (Object e : legacybridge.v1122.net.minecraft.enchantment.Enchantment.field_185264_b) ENCHANTMENTS.register((legacybridge.v1122.net.minecraftforge.registries.IForgeRegistryEntry) e); }
}
