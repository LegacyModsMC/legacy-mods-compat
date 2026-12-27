package legacybridge.backend;

import java.util.Map;
import java.util.WeakHashMap;
import legacybridge.v1122.net.minecraft.block.Block;
import legacybridge.v1122.net.minecraft.block.state.IBlockState;
import legacybridge.v1122.net.minecraft.nbt.NBTTagCompound;
import legacybridge.v1122.net.minecraft.nbt.NBTTagList;
import legacybridge.v1122.net.minecraft.util.math.BlockPos;
import legacybridge.v1122.net.minecraft.world.gen.feature.WorldGenerator;
import legacybridge.v1122.net.minecraft.world.storage.WorldSavedData;
import net.minecraft.server.level.ServerLevel;

/**
 * Blocks a mod dimension's generator planned for chunks that don't exist yet (the Aether's bronze dungeons place themselves piece by
 * piece, from Map&lt;BlockPos, IBlockState&gt; fields of the generator's WorldGenerator): kept with the world, so a dungeon is finished after
 * a restart. 1.12.2 forgot them; a dungeon cut off there stayed cut off.
 */
public final class LegacyPendingBlocks extends WorldSavedData {
    private static final String NAME = "legacybridge_pendingblocks";
    private NBTTagCompound maps = new NBTTagCompound();
    /** The worlds whose maps have been filled from disk: only those may be written back. */
    private static final Map<legacybridge.facade.world.BridgedWorld, Boolean> RESTORED = new WeakHashMap<>();

    public LegacyPendingBlocks(String name) { super(name); }

    @Override public void func_76184_a(NBTTagCompound nbt) { maps = nbt.func_74775_l("maps"); }
    @Override public NBTTagCompound func_189551_b(NBTTagCompound nbt) { nbt.func_74782_a("maps", maps); return nbt; }

    private interface Visitor { void map(String key, Map<Object, Object> map); }

    /** Every map of a WorldGenerator the chunk generator holds, named "field.field". */
    private static void visit(Object generator, Visitor v) {
        try {
            for (var f : generator.getClass().getDeclaredFields()) {
                f.setAccessible(true);
                if (!(f.get(generator) instanceof WorldGenerator part)) continue;
                for (Class<?> c = part.getClass(); c != WorldGenerator.class; c = c.getSuperclass())
                    for (var m : c.getDeclaredFields()) {
                        m.setAccessible(true);
                        @SuppressWarnings("unchecked") var map = m.get(part) instanceof Map<?, ?> found ? (Map<Object, Object>) found : null;
                        if (map != null) v.map(f.getName() + "." + m.getName(), map);
                    }
            }
        } catch (ReflectiveOperationException e) { throw new IllegalStateException(e); }
    }

    private static LegacyPendingBlocks data(legacybridge.facade.world.BridgedWorld w) {
        var store = w.getPerWorldStorage();
        var d = (LegacyPendingBlocks) store.func_75742_a(LegacyPendingBlocks.class, NAME);
        if (d == null) { d = new LegacyPendingBlocks(NAME); store.func_75745_a(NAME, d); }
        return d;
    }

    /** Before the mod populates: what was waiting when the server stopped goes back into its maps. */
    static void restore(ServerLevel level) {
        if (LegacyDimensions.idOf(level.dimension()) == null) return;
        var w = LegacyWorlds.get(level);
        var generator = w.legacyBridgeChunkGenerator();
        if (generator == null || RESTORED.put(w, true) != null) return;
        var saved = data(w).maps;
        visit(generator, (key, map) -> {
            var list = saved.func_150295_c(key, 10);
            for (int i = 0; i < list.func_74745_c(); i++) {
                var t = list.func_150305_b(i);
                var block = legacybridge.v1122.net.minecraftforge.fml.common.registry.ForgeRegistries.BLOCKS.getValue(new legacybridge.v1122.net.minecraft.util.ResourceLocation(t.func_74779_i("b")));
                if (block instanceof Block b) map.putIfAbsent(new BlockPos(t.func_74762_e("x"), t.func_74762_e("y"), t.func_74762_e("z")), b.func_176203_a(t.func_74762_e("m")));
            }
        });
    }

    /** The world saves. */
    static void save(ServerLevel level) {
        if (LegacyDimensions.idOf(level.dimension()) == null) return;
        var w = LegacyWorlds.get(level);
        if (!RESTORED.containsKey(w)) return; // nothing populated yet: the file still says what waits
        var out = new NBTTagCompound();
        visit(w.legacyBridgeChunkGenerator(), (key, map) -> {
            var list = new NBTTagList();
            map.forEach((k, value) -> {
                if (!(k instanceof BlockPos p) || !(value instanceof IBlockState s)) return;
                var t = new NBTTagCompound();
                t.func_74768_a("x", p.func_177958_n());
                t.func_74768_a("y", p.func_177956_o());
                t.func_74768_a("z", p.func_177952_p());
                t.func_74778_a("b", s.func_177230_c().getRegistryName().toString());
                t.func_74768_a("m", s.func_177230_c().func_176201_c(s));
                list.func_74742_a(t);
            });
            if (list.func_74745_c() > 0) out.func_74782_a(key, list);
        });
        var d = data(w);
        d.maps = out;
        d.func_76185_a();
    }
}
