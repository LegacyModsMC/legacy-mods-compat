// Started as a GENERATED STUB (tools/stubgen); hand-implemented.
package legacybridge.v1122.net.minecraftforge.fml.common.registry;

import legacybridge.facade.registry.LegacyRegistry;
import java.util.List;
import legacybridge.v1122.net.minecraft.enchantment.Enchantment;
import legacybridge.v1122.net.minecraftforge.registries.IForgeRegistry;

/** The 1.12.2 registries the target mods use, holding legacy objects (DECISIONS D12). */
public class ForgeRegistries {
    public static final IForgeRegistry BLOCKS =
            new LegacyRegistry<>("minecraft:blocks", legacybridge.v1122.net.minecraft.block.Block.class);
    public static final IForgeRegistry ITEMS =
            new LegacyRegistry<>("minecraft:items", legacybridge.v1122.net.minecraft.item.Item.class, item -> {
                // Forge's ItemCallbacks.onAdd: an ItemBlock becomes its block's item.
                if (item instanceof legacybridge.v1122.net.minecraft.item.ItemBlock ib && ib.func_179223_d() != null)
                    legacybridge.v1122.net.minecraft.item.Item.legacyBridgeRegisterBlockItem(ib.func_179223_d(), item);
            });
    public static final IForgeRegistry POTIONS =
            new LegacyRegistry<>("minecraft:potions", legacybridge.v1122.net.minecraft.potion.Potion.class);
    // shortcut: holds only EntityEntry objects a mod registers itself (none of the targets do); those aren't bridged to modern
    // entities. Its event fires so RegistryEvent.Register<EntityEntry> listeners run; they register via EntityRegistry.registerModEntity.
    public static final IForgeRegistry ENTITIES =
            new LegacyRegistry<>("minecraft:entities", EntityEntry.class);
    public static final IForgeRegistry RECIPES =
            new LegacyRegistry<>("minecraft:recipes", legacybridge.v1122.net.minecraft.item.crafting.IRecipe.class);

    /** Registry-event order, as 1.12.2: blocks, items, then the rest by registry name. */
    public static List<LegacyRegistry<?>> inEventOrder() {
        var all = new java.util.ArrayList<LegacyRegistry<?>>(List.of((LegacyRegistry<?>) BLOCKS, (LegacyRegistry<?>) ITEMS, (LegacyRegistry<?>) POTIONS, (LegacyRegistry<?>) SOUND_EVENTS, (LegacyRegistry<?>) ENTITIES, (LegacyRegistry<?>) RECIPES, (LegacyRegistry<?>) BIOMES, (LegacyRegistry<?>) ENCHANTMENTS));
        all.addAll(MOD_REGISTRIES);
        return all;
    }

    /** Registries mods made with RegistryBuilder (in RegistryEvent.NewRegistry): their Register events come after the vanilla ones. */
    public static final List<LegacyRegistry<?>> MOD_REGISTRIES = new java.util.concurrent.CopyOnWriteArrayList<>();

    /** shortcut: holds the professions mods register (IC2 Classic's electrician) so their code runs; villagers themselves aren't bridged. */
    public static final IForgeRegistry VILLAGER_PROFESSIONS =
            new LegacyRegistry<>("minecraft:villagerprofessions", VillagerRegistry.VillagerProfession.class);

    protected ForgeRegistries() {}
    // Vanilla 1.12.2 content exists before anything reads these (DECISIONS D13).
    static { legacybridge.facade.vanilla.VanillaContent.bootstrap(); }
    /** shortcut: holds only the biomes mods register (the backend writes them as data-pack biomes); vanilla biomes aren't listed, add them when a mod looks one up here. */
    public static final IForgeRegistry BIOMES =
            new LegacyRegistry<>("minecraft:biomes", legacybridge.v1122.net.minecraft.world.biome.Biome.class, legacybridge.v1122.net.minecraft.world.biome.BridgedBiome::legacyBridgeRegister);
    /** shortcut: holds the sounds mods register; they aren't bridged to modern sound events (playback goes by name), vanilla sounds aren't listed. */
    public static final IForgeRegistry SOUND_EVENTS =
            new LegacyRegistry<>("minecraft:sound_events", legacybridge.v1122.net.minecraft.util.SoundEvent.class);
    /** 1.12.2's enchantments and the mods' own (the backend writes those as data-pack enchantments). */
    public static final IForgeRegistry ENCHANTMENTS =
            new LegacyRegistry<>("minecraft:enchantments", Enchantment.class, Enchantment::legacyBridgeRegister);
    static { for (Object e : Enchantment.field_185264_b) ENCHANTMENTS.register((legacybridge.v1122.net.minecraftforge.registries.IForgeRegistryEntry) e); }
}
