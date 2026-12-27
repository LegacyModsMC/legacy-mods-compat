package legacybridge.backend;

import legacybridge.v1122.net.minecraftforge.fluids.FluidRegistry;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.fluids.BaseFlowingFluid;
import net.neoforged.neoforge.fluids.FluidType;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import net.neoforged.neoforge.registries.RegisterEvent;
import net.neoforged.neoforge.transfer.fluid.FluidResource;

import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

/**
 * 1.12.2 fluids as modern fluids (D20 fluid bridge): each legacy Fluid (but water and lava, which are vanilla's) gets a
 * FluidType and a source and flowing fluid under its block's namespace, so modern code (JEI, other mods' tanks, the
 * modern fluid capability) sees them. shortcut: no modern fluid block or bucket; the mod's own 1.12.2 fluid block stays
 * the placed fluid, and its own cells are its containers. Add them when a modern mod needs to place or bucket one.
 */
final class LegacyFluids {
    private LegacyFluids() {}

    record Bridged(legacybridge.v1122.net.minecraftforge.fluids.Fluid legacy, Identifier id, FluidType[] type, BaseFlowingFluid[] source, BaseFlowingFluid[] flowing) {}

    private static final Map<String, Bridged> BY_LEGACY = new LinkedHashMap<>();
    private static final Map<Fluid, legacybridge.v1122.net.minecraftforge.fluids.Fluid> BY_MODERN = new java.util.HashMap<>();

    static synchronized java.util.Collection<Bridged> all() { return BY_LEGACY.values(); }

    private static synchronized void collect() {
        if (!BY_LEGACY.isEmpty()) return;
        java.util.Set<Identifier> taken = new java.util.HashSet<>();
        for (Object o : FluidRegistry.getRegisteredFluids().values()) {
            var f = (legacybridge.v1122.net.minecraftforge.fluids.Fluid) o;
            if (f == FluidRegistry.WATER || f == FluidRegistry.LAVA) continue;
            String ns = "legacybridge";
            if (f.getBlock() != null && f.getBlock().getRegistryName() != null) ns = f.getBlock().getRegistryName().func_110624_b();
            String path = f.getName().toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9_./-]", "_");
            if (path.startsWith(ns) && path.length() > ns.length()) path = path.substring(ns.length()).replaceFirst("^_", ""); // IC2's "ic2coolant" is ic2:coolant
            Identifier id = Identifier.fromNamespaceAndPath(ns, path);
            if (!taken.add(id)) continue;
            BY_LEGACY.put(f.getName(), new Bridged(f, id, new FluidType[1], new BaseFlowingFluid[1], new BaseFlowingFluid[1]));
        }
    }

    static void register(RegisterEvent event) {
        if (event.getRegistryKey().equals(NeoForgeRegistries.Keys.FLUID_TYPES)) {
            collect();
            for (Bridged b : all()) {
                var f = b.legacy();
                event.register(NeoForgeRegistries.Keys.FLUID_TYPES, b.id(), () -> b.type()[0] = new FluidType(FluidType.Properties.create()
                        .descriptionId(f.getUnlocalizedName()).density(f.getDensity()).viscosity(f.getViscosity())
                        .temperature(f.getTemperature()).lightLevel(Math.max(0, Math.min(15, f.getLuminosity())))));
            }
        } else if (event.getRegistryKey().equals(Registries.FLUID)) {
            collect();
            for (Bridged b : all()) {
                var props = new BaseFlowingFluid.Properties(() -> b.type()[0], () -> b.source()[0], () -> b.flowing()[0]);
                event.register(Registries.FLUID, b.id(), () -> b.source()[0] = new BaseFlowingFluid.Source(props));
                event.register(Registries.FLUID, b.id().withPrefix("flowing_"), () -> b.flowing()[0] = new BaseFlowingFluid.Flowing(props));
            }
        }
    }

    /** The modern fluid for a legacy one (water and lava are vanilla's); null if it has none. */
    static Fluid modern(legacybridge.v1122.net.minecraftforge.fluids.Fluid f) {
        if (f == null) return null;
        if (f == FluidRegistry.WATER) return Fluids.WATER;
        if (f == FluidRegistry.LAVA) return Fluids.LAVA;
        Bridged b;
        synchronized (LegacyFluids.class) { b = BY_LEGACY.get(f.getName()); }
        return b == null ? null : b.source()[0];
    }

    /** The legacy fluid for a modern one (its flowing form too); null if it isn't a bridged or vanilla fluid. */
    static legacybridge.v1122.net.minecraftforge.fluids.Fluid legacy(Fluid f) {
        if (f == null) return null;
        if (f.isSame(Fluids.WATER)) return FluidRegistry.WATER;
        if (f.isSame(Fluids.LAVA)) return FluidRegistry.LAVA;
        synchronized (LegacyFluids.class) {
            if (BY_MODERN.isEmpty()) for (Bridged b : BY_LEGACY.values()) { BY_MODERN.put(b.source()[0], b.legacy()); BY_MODERN.put(b.flowing()[0], b.legacy()); }
            return BY_MODERN.get(f);
        }
    }

    /** shortcut: the legacy stack's NBT tag isn't carried; carry it as a component when a mod's fluid depends on it. */
    static FluidResource resource(legacybridge.v1122.net.minecraftforge.fluids.FluidStack s) {
        Fluid m = s == null ? null : modern(s.getFluid());
        return m == null ? FluidResource.EMPTY : FluidResource.of(m);
    }

    static legacybridge.v1122.net.minecraftforge.fluids.FluidStack legacyStack(FluidResource r, int amount) {
        var f = r == null || r.isEmpty() ? null : legacy(r.getFluid());
        return f == null || amount <= 0 ? null : new legacybridge.v1122.net.minecraftforge.fluids.FluidStack(f, amount);
    }

    /** The legacy still/flowing texture as an atlas sprite name. */
    static Identifier sprite(legacybridge.v1122.net.minecraft.util.ResourceLocation rl) {
        if (rl == null) return Identifier.withDefaultNamespace("block/water_still");
        Identifier id = Identifier.tryParse(rl.toString());
        if (id == null) return Identifier.withDefaultNamespace("block/water_still");
        if (id.getNamespace().equals("minecraft") && id.getPath().startsWith("blocks/")) id = id.withPath(p -> p.replaceFirst("^blocks/", "block/"));
        // a sprite the mod paints at runtime (BuildCraft's fuels: a grey heat texture, coloured in code) isn't in its jar: grey water, tinted with the fluid's colour
        else if (!LegacyContent.hasEntry("assets/" + id.getNamespace() + "/textures/" + id.getPath() + ".png")) return Identifier.withDefaultNamespace("block/water_still");
        return id;
    }

    /** Client only: each bridged fluid draws with its 1.12.2 textures and colour. */
    static final class Client {
        static void register(net.neoforged.neoforge.client.event.RegisterFluidModelsEvent e) {
            for (Bridged b : all()) {
                var f = b.legacy();
                var still = new net.minecraft.client.resources.model.sprite.Material(sprite(f.getStill()));
                var flowing = new net.minecraft.client.resources.model.sprite.Material(sprite(f.getFlowing() != null ? f.getFlowing() : f.getStill()));
                int color = f.getColor();
                e.register(new net.minecraft.client.renderer.block.FluidModel.Unbaked(still, flowing, still, state -> color), b.source()[0], b.flowing()[0]);
            }
        }
    }
}
