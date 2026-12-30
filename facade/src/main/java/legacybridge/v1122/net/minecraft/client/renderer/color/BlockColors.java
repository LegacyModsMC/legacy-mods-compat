package legacybridge.v1122.net.minecraft.client.renderer.color;

import legacybridge.v1122.net.minecraft.init.Blocks;

/** 1.12.2's block tint handlers, registered by the mods (D20). shortcut: not yet asked by the modern renderer; drawing (D20 step 2) hooks them into modern block tinting. */
@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class BlockColors {
    private final java.util.Map<legacybridge.v1122.net.minecraftforge.registries.IRegistryDelegate, IBlockColor> handlers = new java.util.IdentityHashMap<>(); // first field and keyed by delegate, as Forge's: Mystcraft reads it by index

    public BlockColors() {}

    /** The game's own handlers (1.12.2 BlockColors.init), before the mods': Mystcraft wraps them and falls back to them. shortcut: redstone wire and stems left out, until a mod asks */
    public void legacyBridgeVanilla() {
        IBlockColor grass = (s, w, p, i) -> w != null && p != null ? legacybridge.v1122.net.minecraft.world.biome.BiomeColorHelper.func_180286_a(w, p) : legacybridge.v1122.net.minecraft.world.ColorizerGrass.func_77480_a(0.5, 1);
        IBlockColor foliage = (s, w, p, i) -> w != null && p != null ? legacybridge.v1122.net.minecraft.world.biome.BiomeColorHelper.func_180287_b(w, p) : legacybridge.v1122.net.minecraft.world.ColorizerFoliage.func_77468_c();
        IBlockColor leaves = (s, w, p, i) -> switch (s.func_177230_c().func_176201_c(s) & 3) { case 1 -> 0x619961; case 2 -> legacybridge.v1122.net.minecraft.world.ColorizerFoliage.func_77469_b(); default -> foliage.func_186720_a(s, w, p, i); };
        put(grass, Blocks.field_150349_c, Blocks.field_150329_H, Blocks.field_150398_cm, Blocks.field_150436_aH);
        put(leaves, Blocks.field_150362_t);
        put(foliage, Blocks.field_150361_u, Blocks.field_150395_bd);
        put((s, w, p, i) -> w != null && p != null ? 0x208030 : 0x71C35C, Blocks.field_150392_bi);
        put((s, w, p, i) -> -1, Blocks.field_150355_j, Blocks.field_150358_i); // shortcut: water in one colour, as its sprite has (LegacyClientAssets.BLUE_WATER)
        put((s, w, p, i) -> { int age = s.func_177230_c().func_176201_c(s) & 7; return age * 32 << 16 | 255 - age * 8 << 8 | age * 4; }, Blocks.field_150394_bc, Blocks.field_150393_bb);
    }
    private void put(IBlockColor handler, legacybridge.v1122.net.minecraft.block.Block... blocks) {
        for (var b : blocks) if (b != null) handlers.putIfAbsent(b.delegate, handler);
    }

    /** Whether a mod registered a handler for it (the bridge asks it from modern tinting). */
    public boolean legacyBridgeHas(legacybridge.v1122.net.minecraft.block.Block block) { return handlers.containsKey(block.delegate); }

    /** registerBlockColorHandler */
    public void func_186722_a(IBlockColor handler, legacybridge.v1122.net.minecraft.block.Block[] blocks) {
        for (var b : blocks) handlers.put(b.delegate, handler);
    }

    /** colorMultiplier: the block's handler for this tint index, -1 (no tint) without one. */
    public int func_186724_a(legacybridge.v1122.net.minecraft.block.state.IBlockState state, legacybridge.v1122.net.minecraft.world.IBlockAccess world, legacybridge.v1122.net.minecraft.util.math.BlockPos pos, int tintIndex) {
        IBlockColor h = handlers.get(state.func_177230_c().delegate);
        return h == null ? -1 : h.func_186720_a(state, world, pos, tintIndex);
    }

    /** getColor (particles, maps): the handler's colour for tint 0. */
    public int func_189991_a(legacybridge.v1122.net.minecraft.block.state.IBlockState state, legacybridge.v1122.net.minecraft.world.World world, legacybridge.v1122.net.minecraft.util.math.BlockPos pos) {
        return func_186724_a(state, world, pos, 0);
    }
}
