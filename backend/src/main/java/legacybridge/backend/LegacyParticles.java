package legacybridge.backend;

import java.util.Map;
import legacybridge.facade.client.LegacyWorldRender;
import legacybridge.v1122.net.minecraft.block.Block;
import legacybridge.v1122.net.minecraft.client.particle.Particle;
import legacybridge.v1122.net.minecraft.client.particle.ParticleDigging;
import legacybridge.v1122.net.minecraft.client.renderer.ActiveRenderInfo;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.state.BlockState;

/**
 * 1.12.2 particles (World.spawnParticle) as modern ones (D20): legacy code spawns them on its client world (IC2's
 * machine smoke and flames); the 1.12.2 name maps to today's particle. shortcut: the
 * uncoloured spell swirls now need options and are skipped; add them when a mod's look depends on one.
 */
final class LegacyParticles {
    private LegacyParticles() {}

    static final Map<String, String> MODERN = Map.ofEntries(
            Map.entry("EXPLOSION_NORMAL", "poof"), Map.entry("EXPLOSION_LARGE", "explosion"), Map.entry("EXPLOSION_HUGE", "explosion_emitter"),
            Map.entry("FIREWORKS_SPARK", "firework"), Map.entry("WATER_BUBBLE", "bubble"), Map.entry("WATER_SPLASH", "splash"),
            Map.entry("WATER_WAKE", "fishing"), Map.entry("SUSPENDED", "underwater"), Map.entry("SUSPENDED_DEPTH", "underwater"),
            Map.entry("CRIT", "crit"), Map.entry("CRIT_MAGIC", "enchanted_hit"), Map.entry("SMOKE_NORMAL", "smoke"),
            Map.entry("SMOKE_LARGE", "large_smoke"), Map.entry("SPELL_WITCH", "witch"), Map.entry("DRIP_WATER", "dripping_water"),
            Map.entry("DRIP_LAVA", "dripping_lava"), Map.entry("VILLAGER_ANGRY", "angry_villager"), Map.entry("VILLAGER_HAPPY", "happy_villager"),
            Map.entry("TOWN_AURA", "mycelium"), Map.entry("NOTE", "note"), Map.entry("PORTAL", "portal"),
            Map.entry("ENCHANTMENT_TABLE", "enchant"), Map.entry("FLAME", "flame"), Map.entry("LAVA", "lava"), Map.entry("CLOUD", "cloud"),
            Map.entry("SNOWBALL", "item_snowball"), Map.entry("SNOW_SHOVEL", "item_snowball"), Map.entry("SLIME", "item_slime"),
            Map.entry("HEART", "heart"), Map.entry("WATER_DROP", "rain"), Map.entry("END_ROD", "end_rod"),
            Map.entry("DAMAGE_INDICATOR", "damage_indicator"), Map.entry("SWEEP_ATTACK", "sweep_attack"), Map.entry("TOTEM", "totem_of_undying"),
            Map.entry("SPIT", "spit"), Map.entry("MOB_APPEARANCE", "elder_guardian"));

    /** Today's particle for a 1.12.2 one, its colour and texture included; null if there is none. */
    static net.minecraft.core.particles.ParticleOptions options(String type, double dx, double dy, double dz, int[] args) {
        if (type.equals("REDSTONE")) { // 1.12.2 took the speeds as the colour (0 = red)
            float r = dx == 0 && dy == 0 && dz == 0 ? 1F : (float) dx;
            return new net.minecraft.core.particles.DustParticleOptions(net.minecraft.util.ARGB.colorFromFloat(1F, r, (float) dy, (float) dz), 1F);
        }
        if (type.startsWith("SPELL_MOB")) // the speeds are the colour here too
            return net.minecraft.core.particles.ColorParticleOption.create(ParticleTypes.ENTITY_EFFECT, (float) dx, (float) dy, (float) dz);
        if (type.equals("ITEM_CRACK")) { // the arguments are the 1.12.2 item id and metadata (an egg's shell)
            var legacy = args == null || args.length == 0 ? null : legacybridge.v1122.net.minecraft.item.Item.func_150899_d(args[0]);
            if (legacy == null) return null;
            var item = LegacyStacks.toModern(new legacybridge.v1122.net.minecraft.item.ItemStack(legacy, 1, args.length > 1 ? args[1] : 0));
            return item.isEmpty() ? null : new net.minecraft.core.particles.ItemParticleOption(ParticleTypes.ITEM, item.getItem());
        }
        if (type.equals("BLOCK_CRACK") || type.equals("BLOCK_DUST")) { // the argument is the 1.12.2 state id (the Aether's mimic: chest crumbs)
            var state = args == null || args.length == 0 ? null : NeoForgeWorldAccess.modernState(Block.func_176220_d(args[0]));
            return state == null || state.isAir() ? null : new net.minecraft.core.particles.BlockParticleOption(ParticleTypes.BLOCK, state);
        }
        String id = MODERN.get(type);
        return id != null && net.minecraft.core.registries.BuiltInRegistries.PARTICLE_TYPE.getValue(Identifier.withDefaultNamespace(id))
                instanceof net.minecraft.core.particles.SimpleParticleType simple ? simple : null;
    }

    /** Client only. */
    static final class Client {
        private static final java.util.Set<String> SEEN = java.util.concurrent.ConcurrentHashMap.newKeySet();

        /** Blocks that make their own crumbs when hit or broken (Forge's addHitEffects, addDestroyEffects: pipes, chests, machines); false: the game's. */
        static void registerCrumbs(net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent e) {
            for (var entry : LegacyRegistration.blocks().entrySet())
                if (legacybridge.facade.Overrides.has(entry.getKey().getClass(), Block.class, "addHitEffects", "addDestroyEffects")) e.registerBlock(CRUMBS, entry.getValue());
        }

        /** Mods' own particles made since a test set it to 0. */
        static int added;
        private interface Crumbs { boolean make(Block block, legacybridge.v1122.net.minecraft.client.particle.ParticleManager manager); }

        private static final net.neoforged.neoforge.client.extensions.common.IClientBlockExtensions CRUMBS = new net.neoforged.neoforge.client.extensions.common.IClientBlockExtensions() {
            @Override public boolean addHitEffects(BlockState state, net.minecraft.world.level.Level level, BlockPos pos, net.minecraft.core.Direction face, net.minecraft.client.particle.ParticleEngine engine) {
                var target = LegacyWorldLast.target(Minecraft.getInstance().hitResult);
                return target != null && target.func_178782_a() != null && make("hit", state, (block, manager) -> block.addHitEffects(((LegacyBridgeBlock) state.getBlock()).legacyState(state), LegacyWorlds.get(level), target, manager));
            }
            @Override public boolean addDestroyEffects(BlockState state, net.minecraft.world.level.Level level, BlockPos pos, net.minecraft.client.particle.ParticleEngine engine) {
                return make("break", state, (block, manager) -> block.addDestroyEffects(LegacyWorlds.get(level), new legacybridge.v1122.net.minecraft.util.math.BlockPos(pos.getX(), pos.getY(), pos.getZ()), manager));
            }
            private boolean make(String what, BlockState state, Crumbs crumbs) {
                var block = ((LegacyBridgeBlock) state.getBlock()).legacy();
                try {
                    return crumbs.make(block, legacybridge.v1122.net.minecraft.client.Minecraft.func_71410_x().field_71452_i);
                } catch (RuntimeException | LinkageError t) {
                    if (SEEN.add(what + " " + block.getRegistryName())) LegacyBridgeMod.LOG.error("legacy {} crumbs of {} failed (logged once)", what, block.getRegistryName(), t);
                    return false;
                }
            }
        };

        /** A mod's own particle: its 1.12.2 motion, drawn with today's copy of 1.12.2's particle sheet. */
        static void add(Particle legacy) {
            if (SEEN.add("own " + legacy.getClass().getName())) LegacyBridgeMod.LOG.info("legacy particle class {} drawn (logged once)", legacy.getClass().getName());
            var mc = Minecraft.getInstance();
            added++;
            if (mc.level != null) mc.particleEngine.add(new Own(mc.level, legacy));
        }

        /** Particles that draw a shape of many quads; weak, so a level left behind takes its own along. */
        private static final java.util.Set<Own> SHAPES = java.util.Collections.newSetFromMap(new java.util.WeakHashMap<>());
        /** Quads those drew last frame (the showcase logs it). */
        static int shapeQuads;

        /** Each frame, inside LegacyWorldLast's pass: the matrix starts at the viewer's feet, which 1.12.2's particles subtract. */
        static void shapes(net.minecraft.world.phys.Vec3 feet, float partial) {
            shapeQuads = 0;
            if (SHAPES.isEmpty()) return;
            int before = LegacyWorldRender.count();
            var level = Minecraft.getInstance().level;
            SHAPES.removeIf(p -> !p.isAlive() || p.level() != level);
            Particle.field_70556_an = feet.x;
            Particle.field_70554_ao = feet.y;
            Particle.field_70555_ap = feet.z;
            for (var p : SHAPES) {
                LegacyWorldRender.push();
                try {
                    p.draw(partial, ActiveRenderInfo.func_178808_b(), ActiveRenderInfo.func_178809_c(),
                            ActiveRenderInfo.func_178803_d(), ActiveRenderInfo.func_178805_e(), ActiveRenderInfo.func_178807_f());
                } catch (RuntimeException | LinkageError e) {
                    if (SEEN.add("shape " + p.legacy.getClass().getName())) LegacyBridgeMod.LOG.error("legacy particle {} failed to draw its shape (logged once)", p.legacy.getClass().getName(), e);
                } finally { LegacyWorldRender.pop(); }
            }
            shapeQuads = LegacyWorldRender.count() - before;
        }

        private static final class Own extends net.minecraft.client.particle.SingleQuadParticle {
            private final Particle legacy;
            private boolean ownSheet; // it may draw from its mod's own sheet
            private boolean shape; // it draws more than one quad: see shapes()
            private final boolean crumb; // of a block or an item: a quarter of its texture
            private String texture; private float[] uv; // of a particle that draws from its mod's own sheet
            private int look; // the colour it drew itself in, 0 for none
            private float[] tint = {1F, 1F, 1F};

            private static final String SHEET = "minecraft:textures/particle/particles.png";
            /** Particle classes with drawing code of their own (renderParticle overridden outside the facade). */
            private static final ClassValue<Boolean> DRAWS = new ClassValue<>() {
                @Override protected Boolean computeValue(Class<?> c) {
                    return legacybridge.facade.Overrides.has(c, null, "func_180434_a");
                }
            };

            /**
             * A particle may bind its own texture as it draws (Tinkers' hearts of damage): draw it to see which, where on it and in what colour. On layers 0-2 the
             * game had begun the shared buffer and draws it afterwards. More quads (Thaumcraft's bolts) are a shape of its own, drawn in the world each frame ({@link #shapes}).
             * shortcut: one quad is never turned or mirrored on its texture
             */
            private void sheet() {
                java.util.List<LegacyWorldRender.Quad> quads = java.util.List.of();
                if (LegacyWorldRender.active()) return; // spawned from drawing code: the next tick looks
                LegacyWorldRender.begin();
                legacybridge.facade.client.LegacyRender.texture = SHEET;
                try { draw(1F, 1F, 1F, 0F, 0F, 0F); }
                catch (RuntimeException | LinkageError e) { ownSheet = false; if (SEEN.add("draw " + legacy.getClass().getName())) LegacyBridgeMod.LOG.error("legacy particle {} failed to draw (logged once)", legacy.getClass().getName(), e); }
                finally { quads = LegacyWorldRender.end(); }
                shape |= quads.size() > 1 && quads.get(0).texture() != null && !quads.get(0).texture().endsWith("textures/particle/particles.png");
                if (shape) { SHAPES.add(this); return; }
                if (quads.size() != 1 || quads.get(0).texture() == null || quads.get(0).texture().endsWith("minecraft:textures/particle/particles.png") || quads.get(0).texture().equals("textures/particle/particles.png")) return;
                texture = quads.get(0).texture();
                look = quads.get(0).additive() ? 0 : quads.get(0).argb(); // 0: its fields'
                float[] a = quads.get(0).uv();
                uv = new float[] {Math.min(a[0], a[4]), Math.max(a[0], a[4]), Math.min(a[1], a[5]), Math.max(a[1], a[5])};
                if (SEEN.add("sheet " + texture)) LegacyBridgeMod.LOG.info("legacy particle {} draws from {} at {} (logged once)", legacy.getClass().getName(), texture, java.util.Arrays.toString(uv));
            }

            private ClientLevel level() { return level; }

            private void draw(float partial, float x, float xz, float z, float yz, float xy) {
                var tessellator = legacybridge.v1122.net.minecraft.client.renderer.Tessellator.func_178181_a();
                boolean shared = legacy.func_70537_b() != 3;
                if (shared) tessellator.func_178180_c().func_181668_a(7, legacybridge.v1122.net.minecraft.client.renderer.vertex.DefaultVertexFormats.field_181704_d);
                legacy.func_180434_a(tessellator.func_178180_c(), legacybridge.v1122.net.minecraft.client.Minecraft.func_71410_x().field_71439_g, partial, x, xz, z, yz, xy);
                if (shared) tessellator.func_78381_a();
            }

            /** Leaves and grass: the place's colour, as the game tints the crumbs of its own blocks (not a grass block's: most of it is dirt). */
            private void tint(ClientLevel level, ParticleDigging d) {
                var state = NeoForgeWorldAccess.modernState(d.legacyBridgeState());
                if (state == null || state.is(net.minecraft.world.level.block.Blocks.GRASS_BLOCK)) return;
                var source = Minecraft.getInstance().getBlockColors().getTintSource(state, 0);
                if (source == null) return;
                int c = source.colorInWorld(state, level, new BlockPos(d.legacyBridgePos().func_177958_n(), d.legacyBridgePos().func_177956_o(), d.legacyBridgePos().func_177952_p()));
                tint = new float[] {(c >> 16 & 255) / 255F, (c >> 8 & 255) / 255F, (c & 255) / 255F};
            }

            @Override protected float getU0() { return uv != null ? uv[0] : crumb ? sprite.getU((legacy.field_70548_b + 1F) / 4F) : super.getU0(); }
            @Override protected float getU1() { return uv != null ? uv[1] : crumb ? sprite.getU(legacy.field_70548_b / 4F) : super.getU1(); }
            @Override protected float getV0() { return uv != null ? uv[2] : crumb ? sprite.getV(legacy.field_70549_c / 4F) : super.getV0(); }
            @Override protected float getV1() { return uv != null ? uv[3] : crumb ? sprite.getV((legacy.field_70549_c + 1F) / 4F) : super.getV1(); }

            Own(ClientLevel level, Particle legacy) {
                super(level, legacy.field_187126_f, legacy.field_187127_g, legacy.field_187128_h, sprite(legacy));
                this.legacy = legacy;
                crumb = legacy instanceof ParticleDigging || legacy instanceof legacybridge.v1122.net.minecraft.client.particle.ParticleBreaking;
                ownSheet = legacy.func_70537_b() == 3 || legacy.field_187119_C == null && DRAWS.get(legacy.getClass());
                if (ownSheet) sheet();
                if (legacy instanceof ParticleDigging d && d.legacyBridgePos() != null) tint(level, d);
                follow();
            }

            /** 1.12.2's sheet indices 0..7 are today's generic_0..7. shortcut: any other index draws as the largest */
            private static net.minecraft.client.renderer.texture.TextureAtlasSprite sprite(Particle p) {
                if (p.field_187119_C != null && p.field_187119_C.func_94215_i() != null) return LegacyLooks.sprite(p.field_187119_C.func_94215_i());
                int index = p.field_94055_c == 0 ? Math.clamp(p.field_94054_b, 0, 7) : 7;
                return Minecraft.getInstance().getAtlasManager().getAtlasOrThrow(net.minecraft.data.AtlasIds.PARTICLES)
                        .getSprite(Identifier.withDefaultNamespace("generic_" + index));
            }

            private void follow() {
                setSprite(sprite(legacy));
                rCol = legacy.field_70552_h * tint[0];
                gCol = legacy.field_70553_i * tint[1];
                bCol = legacy.field_70551_j * tint[2];
                alpha = legacy.field_82339_as;
                if (texture != null && look != 0) { rCol = (look >> 16 & 255) / 255F; gCol = (look >> 8 & 255) / 255F; bCol = (look & 255) / 255F; alpha = (look >>> 24) / 255F; }
                quadSize = shape ? 0F : 0.1F * legacy.field_70544_f;
            }

            @Override public void tick() {
                xo = x;
                yo = y;
                zo = z;
                try { legacy.func_189213_a(); }
                catch (RuntimeException | LinkageError e) {
                    if (SEEN.add(legacy.getClass().getName())) LegacyBridgeMod.LOG.error("legacy particle {} failed (logged once)", legacy.getClass().getName(), e);
                    remove();
                    return;
                }
                if (!legacy.func_187113_k()) remove();
                else if (ownSheet) sheet(); // its frames and colour change
                setPos(legacy.field_187126_f, legacy.field_187127_g, legacy.field_187128_h);
                follow();
            }

            @Override protected Layer getLayer() {
                if (texture != null) return new Layer(true, Identifier.parse(texture), Layer.TRANSLUCENT.pipeline());
                return legacy.field_187119_C == null ? Layer.TRANSLUCENT : sprite.atlasLocation().equals(Layer.TRANSLUCENT_ITEMS.textureAtlasLocation()) ? Layer.TRANSLUCENT_ITEMS : Layer.TRANSLUCENT_TERRAIN;
            }
        }

        static void add(String type, double x, double y, double z, double dx, double dy, double dz, int[] args) {
            if (SEEN.add(type)) LegacyBridgeMod.LOG.info("legacy particle {} drawn (logged once per type)", type);
            var level = Minecraft.getInstance().level;
            if (level == null) return;
            var options = options(type, dx, dy, dz, args);
            if (options == null) return;
            if (type.equals("REDSTONE") || type.startsWith("SPELL_MOB")) dx = dy = dz = 0; // they were the colour
            level.addParticle(options, x, y, z, dx, dy, dz);
        }
    }
}
