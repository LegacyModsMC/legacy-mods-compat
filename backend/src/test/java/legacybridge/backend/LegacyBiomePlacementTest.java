package legacybridge.backend;

import static org.junit.jupiter.api.Assertions.*;

import com.mojang.datafixers.util.Pair;
import java.util.List;
import legacybridge.backend.LegacyBiomePlacement.Wish;
import legacybridge.v1122.net.minecraftforge.common.BiomeManager.BiomeType;
import net.minecraft.world.level.biome.Climate;
import org.junit.jupiter.api.Test;

/** K25: a mod biome's slice of the overworld climate is cut out of the vanilla boxes without gaps, overlaps or ties. */
class LegacyBiomePlacementTest {
    private static final Climate.Parameter ANY = Climate.Parameter.span(-1F, 1F);

    private static Pair<Climate.ParameterPoint, String> box(float t0, float t1, float h0, float h1, String biome) {
        return Pair.of(Climate.parameters(Climate.Parameter.span(t0, t1), Climate.Parameter.span(h0, h1), ANY, ANY, ANY, ANY, 0F), biome);
    }
    private static String at(List<Pair<Climate.ParameterPoint, String>> v, float t, float h) { return new Climate.ParameterList<>(v).findValue(Climate.target(t, h, 0F, 0F, 0F, 0F)); }

    @Test void coolAndWarmSlicesMeet() {
        var wish = List.of(new Wish("m:magic", 5, 0.4F));
        var warm = LegacyBiomePlacement.slices(BiomeType.WARM, wish).get(0);
        var cool = LegacyBiomePlacement.slices(BiomeType.COOL, wish).get(0);
        assertEquals(-1500, warm.temperature().min());
        assertEquals(-1500, cool.temperature().max());
        assertEquals(-1500 + 7000 * 5 * 5 / 65, warm.temperature().max(), 2);
        assertEquals(-1500 - 3000 * 5 * 5 / 45, cool.temperature().min(), 2);
        assertEquals(new Climate.Parameter(-1000, 1000), warm.humidity()); // rainfall 0.4: vanilla forest's band
    }

    @Test void severalBiomesStackAndNoWeightIsNoBiome() {
        var s = LegacyBiomePlacement.slices(BiomeType.WARM, List.of(new Wish("m:a", 5, 0.4F), new Wish("m:off", 0, 0.4F), new Wish("m:b", 500, 1F)));
        assertEquals(2, s.size());
        assertEquals(s.get(0).temperature().max(), s.get(1).temperature().min());
        assertEquals(5500, s.get(1).temperature().max(), 1); // never past the band, however heavy
        assertEquals(new Climate.Parameter(3000, 10000), s.get(1).humidity());
    }

    @Test void carveSplitsOnlyAcceptedBiomes() {
        var values = List.of(box(-0.15F, 0.55F, -0.35F, 0.3F, "forest"), box(-0.15F, 0.55F, 0.3F, 1F, "jungle"));
        var slice = LegacyBiomePlacement.slices(BiomeType.WARM, List.of(new Wish("m:magic", 5, 0.4F))).get(0);
        var out = LegacyBiomePlacement.carve(values, slice, "forest"::equals, "magic");
        assertEquals("magic", at(out, 0F, 0F));
        assertEquals("forest", at(out, 0.4F, 0F));
        assertEquals("forest", at(out, 0F, -0.2F));
        assertEquals("forest", at(out, 0F, 0.2F));
        assertEquals("jungle", at(out, 0F, 0.6F));
        long area = 0;
        for (var v : out) area += (v.getFirst().temperature().max() - v.getFirst().temperature().min()) * (v.getFirst().humidity().max() - v.getFirst().humidity().min());
        assertEquals(7000L * 6500 + 7000L * 7000, area); // the pieces add up to the old boxes
        assertEquals(values, LegacyBiomePlacement.carve(values, slice, b -> false, "magic"));
    }
}
