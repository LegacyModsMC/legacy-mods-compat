package legacybridge.backend;

import com.mojang.datafixers.util.Pair;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import legacybridge.v1122.net.minecraftforge.common.BiomeManager;
import legacybridge.v1122.net.minecraftforge.common.BiomeManager.BiomeType;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Climate;
import net.minecraft.world.level.biome.MultiNoiseBiomeSourceParameterList;
import net.minecraft.world.level.biome.MultiNoiseBiomeSourceParameterLists;

/**
 * Puts mods' own biomes ({@code BiomeManager.addBiome}) into the overworld (K25): each gets a slice of the climate its 1.12.2
 * lists stand for, cut out of the vanilla biomes on the same list. The table is replaced inside its registry object before the
 * levels load; a save names only the preset, so nothing new is stored and existing worlds get the biomes in new chunks.
 */
final class LegacyBiomePlacement {
    private LegacyBiomePlacement() {}

    /** A climate box: which biome takes it over, from the biomes of which list. */
    record Slice(String biome, BiomeType type, Climate.Parameter temperature, Climate.Parameter humidity) {}
    record Wish(String biome, int weight, float rainfall) {}

    private static final float[] HUMIDITY = {-1F, -0.35F, -0.1F, 0.1F, 0.3F, 1F}; // OverworldBiomeBuilder's bands

    static void onServerAboutToStart(MinecraftServer server) {
        List<Slice> slices = new ArrayList<>();
        for (BiomeType t : BiomeType.values()) {
            List<Wish> wishes = new ArrayList<>();
            for (var e : BiomeManager.legacyBridgeAdded(t))
                if (e.biome != null && e.biome.getRegistryName() != null && !(e.biome instanceof legacybridge.v1122.net.minecraft.world.biome.BridgedBiome))
                    wishes.add(new Wish(e.biome.getRegistryName().toString(), e.field_76292_a, e.biome.func_76727_i()));
            slices.addAll(slices(t, wishes));
        }
        if (slices.isEmpty()) return;
        try {
            var list = server.registryAccess().lookupOrThrow(Registries.MULTI_NOISE_BIOME_SOURCE_PARAMETER_LIST).getOrThrow(MultiNoiseBiomeSourceParameterLists.OVERWORLD).value();
            var biomes = server.registryAccess().lookupOrThrow(Registries.BIOME);
            var values = list.parameters().values();
            int before = values.size();
            for (Slice s : slices) {
                var holder = biomes.get(ResourceKey.create(Registries.BIOME, Identifier.parse(s.biome())));
                if (holder.isEmpty()) { LegacyBridgeMod.LOG.error("legacy biome {} has no modern biome; not placed", s.biome()); continue; }
                Set<String> from = BiomeManager.VANILLA.get(s.type()).stream().map(v -> v.substring(0, v.indexOf('*'))).collect(Collectors.toSet());
                values = LegacyBiomePlacement.<Holder<Biome>>carve(values, s, h -> h.unwrapKey().map(k -> from.contains(k.identifier().toString())).orElse(false), holder.get());
            }
            // shortcut: reflection on a private final field; an access transformer when Java forbids it
            var f = MultiNoiseBiomeSourceParameterList.class.getDeclaredField("parameters");
            f.setAccessible(true);
            f.set(list, new Climate.ParameterList<>(values));
            refresh(server, values.stream().map(Pair::getSecond).collect(Collectors.toSet()));
            LegacyBridgeMod.LOG.info("legacy biomes placed in the overworld: {} ({} climate boxes, were {})", slices, values.size(), before);
        } catch (ReflectiveOperationException | RuntimeException e) {
            LegacyBridgeMod.LOG.error("legacy biomes could not be placed in the overworld", e);
        }
    }

    /** Opening a singleplayer world already asked the overworld for its biomes (WorldOpenFlows validates each generator), and both answers are kept: without this a mod biome gets no ores and locate does not know it. */
    private static void refresh(MinecraftServer server, Set<Holder<Biome>> all) throws ReflectiveOperationException {
        var possible = net.minecraft.world.level.biome.BiomeSource.class.getDeclaredField("possibleBiomes");
        possible.setAccessible(true);
        java.util.function.Supplier<Set<Holder<Biome>>> known = () -> all;
        for (var stem : server.registryAccess().lookupOrThrow(Registries.LEVEL_STEM)) {
            var generator = stem.generator();
            if (!(generator.getBiomeSource() instanceof net.minecraft.world.level.biome.MultiNoiseBiomeSource m) || !m.stable(MultiNoiseBiomeSourceParameterLists.OVERWORLD)) continue;
            possible.set(m, known);
            generator.refreshFeaturesPerStep();
        }
    }

    /**
     * Weight over the list's total is the share of that climate; the rainfall picks one of five humidity bands, so the slice of the
     * temperature band is five times the share. Cool and warm slices start at their common edge: a biome on both lists is one area.
     * shortcut: counts each humidity band as a fifth of the land; sample the noise if a biome must match its weight closely.
     */
    static List<Slice> slices(BiomeType type, List<Wish> wishes) {
        float from = switch (type) { case ICY -> -0.45F; case COOL, WARM -> -0.15F; case DESERT -> 0.55F; };
        float width = switch (type) { case ICY -> -0.55F; case COOL -> -0.3F; case WARM -> 0.7F; case DESERT -> 0.45F; }; // negative: grows downward
        double total = BiomeManager.VANILLA.get(type).stream().mapToInt(v -> Integer.parseInt(v.substring(v.indexOf('*') + 1))).sum() + wishes.stream().mapToInt(w -> Math.max(0, w.weight())).sum();
        List<Slice> out = new ArrayList<>();
        double used = 0;
        for (Wish w : wishes) {
            double next = Math.min(1, used + 5 * w.weight() / total);
            if (w.weight() <= 0 || next <= used) continue;
            float a = (float) (from + width * used), b = (float) (from + width * next);
            int band = Math.clamp((int) (w.rainfall() * 5), 0, 4);
            out.add(new Slice(w.biome(), type, Climate.Parameter.span(Math.min(a, b), Math.max(a, b)), Climate.Parameter.span(HUMIDITY[band], HUMIDITY[band + 1])));
            used = next;
        }
        return out;
    }

    /** Every box of a biome {@code from} accepts is split: the part inside the slice goes to {@code to}, the rest keeps its biome. */
    static <T> List<Pair<Climate.ParameterPoint, T>> carve(List<Pair<Climate.ParameterPoint, T>> values, Slice s, Predicate<T> from, T to) {
        List<Pair<Climate.ParameterPoint, T>> out = new ArrayList<>();
        for (var v : values) {
            var p = v.getFirst();
            var t = p.temperature();
            var h = p.humidity();
            long t0 = Math.max(t.min(), s.temperature().min()), t1 = Math.min(t.max(), s.temperature().max());
            long h0 = Math.max(h.min(), s.humidity().min()), h1 = Math.min(h.max(), s.humidity().max());
            if (t0 >= t1 || h0 >= h1 || !from.test(v.getSecond())) { out.add(v); continue; }
            var mid = new Climate.Parameter(t0, t1);
            out.add(Pair.of(with(p, mid, new Climate.Parameter(h0, h1)), to));
            if (t.min() < t0) out.add(Pair.of(with(p, new Climate.Parameter(t.min(), t0), h), v.getSecond()));
            if (t1 < t.max()) out.add(Pair.of(with(p, new Climate.Parameter(t1, t.max()), h), v.getSecond()));
            if (h.min() < h0) out.add(Pair.of(with(p, mid, new Climate.Parameter(h.min(), h0)), v.getSecond()));
            if (h1 < h.max()) out.add(Pair.of(with(p, mid, new Climate.Parameter(h1, h.max())), v.getSecond()));
        }
        return out;
    }

    private static Climate.ParameterPoint with(Climate.ParameterPoint p, Climate.Parameter temperature, Climate.Parameter humidity) {
        return new Climate.ParameterPoint(temperature, humidity, p.continentalness(), p.erosion(), p.depth(), p.weirdness(), p.offset());
    }
}
