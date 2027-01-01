package legacybridge.backend;

import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;

import legacybridge.facade.registry.LegacyRegistry;
import legacybridge.v1122.net.minecraft.item.ItemBlock;
import legacybridge.v1122.net.minecraft.util.ResourceLocation;
import legacybridge.v1122.net.minecraftforge.fml.common.registry.ForgeRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.neoforged.neoforge.registries.RegisterEvent;

import java.util.*;
import legacybridge.v1122.net.minecraftforge.fml.common.registry.EntityRegistry;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.level.block.SoundType;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

/**
 * Tier 3 half of registration (DECISIONS D12): when NeoForge registers blocks and items, freeze the
 * matching legacy registry and register one modern bridge object per legacy entry, under the legacy
 * id. Legacy entries in the "minecraft" namespace are vanilla 1.12.2 content: not bridged (yet).
 */
public final class LegacyRegistration {
    private LegacyRegistration() {}

    /** legacy block -> its modern bridge (identity: legacy objects don't define equals). */
    private static final Map<Object, Block> BLOCKS = new IdentityHashMap<>();
    private static final Map<Object, Item> ITEMS = new IdentityHashMap<>();
    /** modId -> number of entries bridged, for the smoke report. */
    private static final Map<String, Integer> BRIDGED = new TreeMap<>();

    /** Forge 1.12.2's Item.canDisableShield. shortcut: asked once, for the plain item; ask per stack if a mod's answer depends on it. */
    private static boolean disablesShields(legacybridge.v1122.net.minecraft.item.Item legacy) {
        try { return legacy.canDisableShield(new legacybridge.v1122.net.minecraft.item.ItemStack(legacy), legacybridge.v1122.net.minecraft.item.ItemStack.field_190927_a, null, null); }
        catch (RuntimeException | LinkageError e) { return legacy instanceof legacybridge.v1122.net.minecraft.item.ItemAxe; }
    }

    public static Map<Object, Block> blocks() { return Collections.unmodifiableMap(BLOCKS); }
    public static Map<String, Integer> bridgedCounts() { return Collections.unmodifiableMap(BRIDGED); }
    /** The modern bridge item for a legacy item, or null (vanilla or unbridged). */
    static Item modernItem(Object legacy) { return ITEMS.get(legacy); }

    /** A bridged legacy item: its modern id, the legacy object and the modern item. */
    public record Bridged(Identifier id, legacybridge.v1122.net.minecraft.item.Item legacy, Item modern) {}
    private static final List<Bridged> BRIDGED_ITEMS = new ArrayList<>();
    public static synchronized List<Bridged> bridgedItems() { return List.copyOf(BRIDGED_ITEMS); }

    static void onRegister(RegisterEvent event) {
        LegacyFluids.register(event); // fluid types and fluids (D20 fluid bridge)
        LegacyDimensions.register(event); // the chunk generator and biome source of mod dimensions (D22)
        if (event.getRegistryKey().equals(Registries.BLOCK)) registerBlocks(event);
        else if (event.getRegistryKey().equals(Registries.ITEM)) registerItems(event);
        else if (event.getRegistryKey().equals(Registries.MOB_EFFECT)) LegacyEffects.register(event);
        else if (event.getRegistryKey().equals(Registries.CREATIVE_MODE_TAB)) registerTabs(event);
        else if (event.getRegistryKey().equals(Registries.BLOCK_ENTITY_TYPE)) registerBlockEntityType(event);
        else if (event.getRegistryKey().equals(Registries.ENTITY_TYPE)) registerEntityTypes(event);
        else if (event.getRegistryKey().equals(NeoForgeRegistries.Keys.ATTACHMENT_TYPES)) {
            event.register(NeoForgeRegistries.Keys.ATTACHMENT_TYPES, Identifier.fromNamespaceAndPath("legacybridge", "legacy_worldgen_pending"),
                    () -> LegacyWorldGen.PENDING = AttachmentType.builder(() -> false).serialize(com.mojang.serialization.Codec.BOOL.fieldOf("pending")).build());
            event.register(NeoForgeRegistries.Keys.ATTACHMENT_TYPES, Identifier.fromNamespaceAndPath("legacybridge", "mob_attributes"),
                    () -> LegacyMobEvents.ATTRIBUTES = AttachmentType.builder(() -> new CompoundTag())
                            .serialize(CompoundTag.CODEC.fieldOf("attributes")).sync(net.minecraft.network.codec.ByteBufCodecs.TRUSTED_COMPOUND_TAG).build());
            event.register(NeoForgeRegistries.Keys.ATTACHMENT_TYPES, Identifier.fromNamespaceAndPath("legacybridge", "player_caps"),
                    () -> LegacyPlayerCaps.SAVED = AttachmentType.builder(() -> new CompoundTag())
                            .serialize(CompoundTag.CODEC.fieldOf("caps")).copyOnDeath().build());
        }
        else if (event.getRegistryKey().equals(Registries.RECIPE_SERIALIZER))
            event.register(Registries.RECIPE_SERIALIZER, Identifier.fromNamespaceAndPath("legacybridge", "legacy_crafting"), () -> LegacyCraftingRecipe.SERIALIZER);
        else if (event.getRegistryKey().equals(Registries.MENU))
            event.register(Registries.MENU, Identifier.fromNamespaceAndPath("legacybridge", "legacy_container"),
                    () -> LegacyMenu.TYPE = net.neoforged.neoforge.common.extensions.IMenuTypeExtension.create(LegacyMenu::new));
    }

    /** One block entity type for every bridge block whose legacy block has a tile entity (D16). */
    private static void registerBlockEntityType(RegisterEvent event) {
        Set<Block> blocks = new HashSet<>();
        for (Block b : BLOCKS.values()) if (b instanceof LegacyBridgeEntityBlock) blocks.add(b);
        event.register(Registries.BLOCK_ENTITY_TYPE, Identifier.fromNamespaceAndPath("legacybridge", "legacy_tile_entity"),
                () -> LegacyBridgeBlockEntity.TYPE = new net.minecraft.world.level.block.entity.BlockEntityType<>(LegacyBridgeBlockEntity::new, blocks));
    }

    /**
     * One modern entity type per legacy mod entity (EntityRegistry.registerModEntity), under the legacy id (D20 note "mod entities").
     * 1.12.2's tracking range is in blocks, the modern one in chunks. shortcut: the type's own size is 0.5 (each entity's comes from its legacy width/height)
     */
    private static void registerEntityTypes(RegisterEvent event) {
        for (var r : EntityRegistry.legacyBridgeRegistered())
            event.register(Registries.ENTITY_TYPE, modernId(r.id()), () -> entityType(r));
    }

    private static EntityType<LegacyBridgeEntity> entityType(EntityRegistry.Registration r) {
        Identifier id = modernId(r.id());
        var builder = EntityType.Builder.<LegacyBridgeEntity>of(LegacyBridgeEntity::new, net.minecraft.world.entity.MobCategory.MISC)
                .sized(0.5F, 0.5F).clientTrackingRange(Math.max(1, (r.trackingRange() + 15) / 16)).updateInterval(Math.max(1, r.updateFrequency()));
        // not setShouldReceiveVelocityUpdates(false): NeoForge 26.3 reads that as "never send its position", and the mob stood still on every screen
        if (!r.sendsVelocity()) builder.dontTrackDeltas();
        var type = builder.build(ResourceKey.create(Registries.ENTITY_TYPE, id));
        LegacyBridgeEntity.bind(type, r.type());
        return type;
    }

    /**
     * Entities a mod registers in init or later (the Aether's mobs) missed RegisterEvent: add them to the frozen
     * entity-type registry now (NeoForge keeps intrusive holders open across freezes), then retake NeoForge's frozen
     * snapshot so a disconnect's revert keeps them. Client and server run the same init, so the synced names match.
     */
    static void registerLateEntityTypes() {
        var late = EntityRegistry.legacyBridgeRegistered().stream()
                .filter(r -> LegacyBridgeEntity.typeOf(r.type()) == null).toList();
        if (late.isEmpty()) return;
        var reg = (net.minecraft.core.MappedRegistry<EntityType<?>>) net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE;
        reg.unfreeze(false);
        try {
            for (var r : late) {
                if (reg.containsKey(modernId(r.id()))) { LegacyBridgeMod.LOG.warn("late legacy entity {}: id already taken", r.id()); continue; }
                var type = net.minecraft.core.Registry.register(reg, modernId(r.id()), entityType(r));
                // RegisterRenderers has fired already: give the client's renderer list this type too, before its first resource reload
                if (net.neoforged.fml.loading.FMLEnvironment.getDist() == net.neoforged.api.distmarker.Dist.CLIENT) LegacyEntityRenderer.registerLate(type);
            }
        } finally { reg.freeze(); }
        try {
            var m = net.neoforged.neoforge.registries.RegistryManager.class.getDeclaredMethod("takeFrozenSnapshot");
            m.setAccessible(true);
            m.invoke(null);
        } catch (ReflectiveOperationException e) { LegacyBridgeMod.LOG.warn("late legacy entities: frozen snapshot not retaken", e); }
        LegacyBridgeMod.LOG.info("late legacy entity types: {}", late.size());
    }

    /** The icon of the mod's own creative tab (the one most of its items are on, vanilla's first twelve aside), as the mod chose it; empty if none. */
    private static ItemStack modTabIcon(String ns) {
        try {
            var counts = new java.util.HashMap<legacybridge.v1122.net.minecraft.creativetab.CreativeTabs, Integer>();
            for (Bridged b : bridgedItems())
                if (b.id().getNamespace().equals(ns) && b.legacy().func_77640_w() != null && b.legacy().func_77640_w().func_78021_a() >= 12) counts.merge(b.legacy().func_77640_w(), 1, Integer::sum);
            var tab = counts.entrySet().stream().max(java.util.Map.Entry.comparingByValue()).map(java.util.Map.Entry::getKey).orElse(null);
            var icon = tab == null ? null : tab.func_151244_d();
            if (icon != null && icon.func_77978_p() == null) { // an item that is only ever listed with data (Roost's chicken without a breed draws as a broken one)
                var listed = LegacyContent.subItems(icon.func_77973_b());
                if (!listed.isEmpty() && listed.stream().allMatch(st -> st.func_77978_p() != null)) icon = listed.getFirst();
            }
            var modern = icon == null || icon.func_190926_b() ? ItemStack.EMPTY : LegacyStacks.toModern(icon);
            // a mod that put its items on another mod's tab (GraviSuite on IC2's) keeps an icon of its own
            return net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(modern.getItem()).getNamespace().equals(ns) ? modern : ItemStack.EMPTY;
        } catch (RuntimeException | LinkageError e) {
            LegacyBridgeMod.LOG.warn("legacy creative tab icon for {} failed: {}", ns, e.toString());
            return ItemStack.EMPTY;
        }
    }

    /** Fallback icon: the mod's first item variant with a model. */
    private static ItemStack firstWithModel(String ns) {
        return bridgedItems().stream().filter(b -> b.id().getNamespace().equals(ns))
                .flatMap(b -> LegacyContent.variants(b.legacy(), ns, b.id().getPath()).stream()
                        .filter(v -> v.model() != null).limit(1).map(v -> LegacyContent.stack(b.modern(), v.meta())))
                .findFirst().orElseGet(() -> bridgedItems().stream().filter(b -> b.id().getNamespace().equals(ns)) // a model only its registration names (Forge's bucket, iChunUtil's porkchop)
                        .findFirst().map(b -> new ItemStack(b.modern())).orElse(ItemStack.EMPTY));
    }

    /** One creative tab per legacy mod namespace, listing every variant of its bridged items (D15). */
    private static void registerTabs(RegisterEvent event) {
        Set<String> namespaces = new TreeSet<>();
        for (Bridged b : bridgedItems()) namespaces.add(b.id().getNamespace());
        for (String ns : namespaces) {
            event.register(Registries.CREATIVE_MODE_TAB, Identifier.fromNamespaceAndPath("legacybridge", ns), () -> CreativeModeTab.builder()
                    .title(Component.literal(ns.equals("legacybridge") ? "Legacy: spawn eggs" : "Legacy: " + ns))
                    .icon(() -> { var own = modTabIcon(ns); return own.isEmpty() ? firstWithModel(ns) : own; })
                    .displayItems((params, out) -> {
                        for (Bridged b : bridgedItems()) {
                            if (!b.id().getNamespace().equals(ns)) continue;
                            var subs = LegacyContent.subItems(b.legacy());
                            if (b.legacy() instanceof legacybridge.v1122.net.minecraft.item.ItemMonsterPlacer || subs.stream().anyMatch(st -> st.func_77978_p() != null)) { // NBT variants (cable kinds, charged batteries): the item's own list
                                java.util.Set<String> seen = new java.util.HashSet<>();
                                for (var st : subs) {
                                    var m = LegacyStacks.toModern(st);
                                    if (!m.isEmpty() && seen.add(m.getComponentsPatch().toString())) out.accept(m);
                                }
                                continue;
                            }
                            // the variants the mod lists itself (getSubItems), as 1.12.2's creative tab did: IC2's hidden "invalid" tile isn't listed
                            var listed = new java.util.HashSet<Integer>();
                            for (var st : subs) listed.add(st.func_77960_j());
                            for (LegacyContent.Variant v : LegacyContent.variants(b.legacy(), ns, b.id().getPath()))
                                if (listed.isEmpty() || listed.contains(32767) || listed.contains(v.meta())) out.accept(LegacyContent.stack(b.modern(), v.meta()));
                        }
                    })
                    .build());
        }
    }

    /** Highest variant (item metadata) of the block's item, at least 15, so every variant can be placed as itself. */
    private static int maxVariant(legacybridge.v1122.net.minecraft.block.Block legacy) {
        int max = 15;
        var item = legacybridge.v1122.net.minecraft.item.Item.func_150898_a(legacy);
        var key = (ResourceLocation) ForgeRegistries.ITEMS.getKey(item);
        if (key != null && !isVanilla(key)) {
            Identifier id = modernId(key);
            for (LegacyContent.Variant v : LegacyContent.variants(item, id.getNamespace(), id.getPath())) max = Math.max(max, v.meta());
        }
        // shortcut: capped at 1023 to keep state counts sane (variants() probes 0..1023 anyway)
        return Math.min(max, 1023);
    }

    /** Legacy hardness/blast resistance (1.12.2 stored resistance x3 and divided by 5 when asked). */
    private static BlockBehaviour.Properties properties(legacybridge.v1122.net.minecraft.block.Block legacy) {
        BlockBehaviour.Properties p = BlockBehaviour.Properties.of();
        try {
            var h = legacybridge.v1122.net.minecraft.block.Block.class.getDeclaredField("field_149782_v");
            var r = legacybridge.v1122.net.minecraft.block.Block.class.getDeclaredField("field_149781_w");
            h.setAccessible(true);
            r.setAccessible(true);
            p = p.strength(h.getFloat(legacy), r.getFloat(legacy) / 5.0F);
        } catch (ReflectiveOperationException e) {
            LegacyBridgeMod.LOG.warn("no legacy hardness for {}: {}", legacy, e.toString());
        }
        p = p.sound(sound(legacy));
        // 1.12.2 asked the material whether a block is solid (farmland under a crop, what blocks fluids); modern asks the shape
        try { if (!legacy.func_149688_o(legacy.func_176223_P()).func_76220_a()) p = p.forceSolidOff(); } catch (RuntimeException ignored) {}
        // A block the legacy code says isn't an opaque cube (glass, scaffolds, leaves) mustn't hide its
        // neighbours' faces, or the world shows through it (x-ray holes).
        boolean opaque;
        try { opaque = legacy.func_149662_c(legacy.func_176223_P()); } catch (RuntimeException e) { opaque = true; }
        // 1.12.2's causesSuffocation: only a full cube that blocks movement (a taint crawler is not walled in by the fibre it stands in)
        boolean suffocates = opaque;
        try { suffocates = legacy.func_149686_d(legacy.func_176223_P()) && legacy.func_149688_o(legacy.func_176223_P()).func_76230_c(); } catch (RuntimeException ignored) {}
        if (!suffocates) p = p.isSuffocating((state, level, pos) -> false);
        return opaque ? p : p.noOcclusion();
    }

    /** The modern sound for the legacy block's 1.12.2 SoundType (leaves sound like plants, not stone). */
    private static SoundType sound(legacybridge.v1122.net.minecraft.block.Block legacy) {
        Object st;
        try {
            var f = legacybridge.v1122.net.minecraft.block.Block.class.getDeclaredField("field_149762_H");
            f.setAccessible(true);
            st = f.get(legacy);
        } catch (ReflectiveOperationException e) { return SoundType.STONE; }
        if (st == legacybridge.v1122.net.minecraft.block.SoundType.field_185848_a) return SoundType.WOOD;
        if (st == legacybridge.v1122.net.minecraft.block.SoundType.field_185849_b) return SoundType.GRAVEL;
        if (st == legacybridge.v1122.net.minecraft.block.SoundType.field_185850_c) return SoundType.GRASS;
        if (st == legacybridge.v1122.net.minecraft.block.SoundType.field_185852_e) return SoundType.METAL;
        if (st == legacybridge.v1122.net.minecraft.block.SoundType.field_185853_f) return SoundType.GLASS;
        if (st == legacybridge.v1122.net.minecraft.block.SoundType.field_185854_g) return SoundType.WOOL;
        if (st == legacybridge.v1122.net.minecraft.block.SoundType.field_185855_h) return SoundType.SAND;
        if (st == legacybridge.v1122.net.minecraft.block.SoundType.field_185856_i) return SoundType.SNOW;
        if (st == legacybridge.v1122.net.minecraft.block.SoundType.field_185857_j) return SoundType.LADDER;
        if (st == legacybridge.v1122.net.minecraft.block.SoundType.field_185858_k) return SoundType.ANVIL;
        if (st == legacybridge.v1122.net.minecraft.block.SoundType.field_185859_l) return SoundType.SLIME_BLOCK;
        return SoundType.STONE;
    }

    private static void registerBlocks(RegisterEvent event) {
        var reg = (LegacyRegistry<legacybridge.v1122.net.minecraft.block.Block>) ForgeRegistries.BLOCKS;
        Map<String, String> failures = new TreeMap<>();
        for (var e : reg.freeze("modern block registration").entrySet()) {
            if (isVanilla(e.getKey())) continue;
            String owner = reg.ownerOf(e.getKey());
            try {
                Identifier id = modernId(e.getKey());
                var legacy = e.getValue();
                event.register(Registries.BLOCK, id, () -> {
                    Block b = LegacyBridgeBlock.create(properties(legacy).setId(ResourceKey.create(Registries.BLOCK, id)), legacy, maxVariant(legacy));
                    BLOCKS.put(legacy, b);
                    return b;
                });
                BRIDGED.merge(owner, 1, Integer::sum);
            } catch (RuntimeException ex) {
                failures.putIfAbsent(owner, e.getKey() + ": " + ex);
            }
        }
        report(reg, "bridgeBlocks", failures);
    }

    private static void registerItems(RegisterEvent event) {
        var reg = (LegacyRegistry<legacybridge.v1122.net.minecraft.item.Item>) ForgeRegistries.ITEMS;
        Map<String, String> failures = new TreeMap<>();
        var egg = new legacybridge.v1122.net.minecraft.item.ItemMonsterPlacer(); // the old mods' spawn eggs, one item as in 1.12.2
        egg.setRegistryName("legacybridge", "spawn_egg");
        reg.register(egg);
        legacybridge.v1122.net.minecraft.init.Items.field_151063_bx = egg;
        for (var e : reg.freeze("modern item registration").entrySet()) {
            if (isVanilla(e.getKey())) continue;
            String owner = reg.ownerOf(e.getKey());
            try {
                Identifier id = modernId(e.getKey());
                var legacy = e.getValue();
                event.register(Registries.ITEM, id, () -> {
                    Item.Properties props = new Item.Properties().setId(ResourceKey.create(Registries.ITEM, id));
                    Item item;
                    Block block = legacy instanceof ItemBlock ib ? BLOCKS.get(ib.func_179223_d()) : null;
                    if (legacy instanceof legacybridge.v1122.net.minecraft.item.ItemRecord) props.jukeboxPlayable(LegacyRecords.key(id)); // a jukebox plays it
                    if (block != null) item = new LegacyBridgeBlockItem(block, props.useBlockDescriptionPrefix(), legacy, id.getNamespace(), id.getPath());
                    else {
                        // 1.12.2 armour goes in its armour slot, drawn on the body with its 1.12.2 texture (LegacyArmorLooks)
                        if (legacy instanceof legacybridge.v1122.net.minecraft.item.ItemArmor armor && armor.field_77881_a != null) {
                            var slot = net.minecraft.world.entity.EquipmentSlot.valueOf(armor.field_77881_a.name());
                            props.component(net.minecraft.core.component.DataComponents.EQUIPPABLE, net.minecraft.world.item.equipment.Equippable.builder(slot)
                                    .setAsset(ResourceKey.create(net.minecraft.world.item.equipment.EquipmentAssets.ROOT_ID, LegacyArmorLooks.ASSET)).build());
                            // its armour points and toughness, as 1.12.2 gave them; special armour (Forge ISpecialArmor) decides alone in LegacyArmor
                            var group = net.minecraft.world.entity.EquipmentSlotGroup.bySlot(slot);
                            var key = Identifier.fromNamespaceAndPath("legacybridge", "armor." + slot.getName());
                            var mods = net.minecraft.world.item.component.ItemAttributeModifiers.builder();
                            if (armor.field_77879_b > 0) mods.add(net.minecraft.world.entity.ai.attributes.Attributes.ARMOR, new AttributeModifier(key, armor.field_77879_b, AttributeModifier.Operation.ADD_VALUE), group);
                            if (armor.field_189415_e > 0) mods.add(net.minecraft.world.entity.ai.attributes.Attributes.ARMOR_TOUGHNESS, new AttributeModifier(key, armor.field_189415_e, AttributeModifier.Operation.ADD_VALUE), group);
                            if (!(legacy instanceof legacybridge.v1122.net.minecraftforge.common.ISpecialArmor)) props.attributes(mods.build());
                        }
                        // a mod's axe knocks a shield down as the game's own do; it wears by its own hitEntity, so no wear from here
                        if (disablesShields(legacy)) props.component(net.minecraft.core.component.DataComponents.WEAPON, new net.minecraft.world.item.component.Weapon(0, net.minecraft.world.item.component.Weapon.AXE_DISABLES_BLOCKING_FOR_SECONDS));
                        item = new LegacyBridgeItem(props, legacy, id.getNamespace(), id.getPath());
                    }
                    ITEMS.put(legacy, item);
                    synchronized (LegacyRegistration.class) { BRIDGED_ITEMS.add(new Bridged(id, legacy, item)); }
                    return item;
                });
                BRIDGED.merge(owner, 1, Integer::sum);
            } catch (RuntimeException ex) {
                failures.putIfAbsent(owner, e.getKey() + ": " + ex);
            }
        }
        report(reg, "bridgeItems", failures);
    }

    /** One step result per mod that owns entries in this registry. */
    private static void report(LegacyRegistry<?> reg, String step, Map<String, String> failures) {
        Set<String> owners = new TreeSet<>();
        for (Object k : reg.getKeys()) {
            ResourceLocation rl = (ResourceLocation) k;
            if (!isVanilla(rl)) owners.add(reg.ownerOf(rl));
        }
        for (String o : owners) LegacyStatus.report(o, step, failures.get(o));
    }

    private static boolean isVanilla(ResourceLocation rl) { return rl.func_110624_b().equals("minecraft"); }

    /**
     * The legacy id, made valid for modern Minecraft. 1.12.2 lower-cased ids but allowed characters
     * modern ids reject; those become '_' (logged, since saved worlds and recipes refer to the id).
     */
    static Identifier modernId(ResourceLocation rl) {
        String ns = sanitize(rl.func_110624_b(), false), path = sanitize(rl.func_110623_a(), true);
        if (!ns.equals(rl.func_110624_b()) || !path.equals(rl.func_110623_a()))
            LegacyBridgeMod.LOG.warn("legacy id {} is not a valid modern id; registered as {}:{}", rl, ns, path);
        return Identifier.fromNamespaceAndPath(ns, path);
    }

    private static String sanitize(String s, boolean path) {
        StringBuilder sb = new StringBuilder(s.length());
        for (char c : s.toCharArray())
            sb.append(path ? (Identifier.validPathChar(c) ? c : '_') : (Identifier.validNamespaceChar(c) ? c : '_'));
        return sb.toString();
    }
}
