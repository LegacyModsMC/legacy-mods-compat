package legacybridge.backend;

import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.texture.MissingTextureAtlasSprite;
import net.minecraft.client.model.geom.builders.UVPair;
import net.minecraft.client.resources.model.geometry.ItemQuads;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

/** Test, client: every stack on every legacy creative tab, and the tab's own icon, has a picture. Per tab: how many have none, with examples. */
final class LegacyIconCheck {
    private LegacyIconCheck() {}

    /** The mods' own: a model file that is empty (Thaumcraft's effects), a mesh that names none (IC2's empty booze mug), a png the jar lacks (Logistics Pipes), a hidden face of texture "#-1". */
    private static final String OWN = "blank (thaumcraft:(hole|barrier|effect_(shock|sap|glimmer))|ic2:booze_mug)|missing texture (logisticspipes:upgrade_logic_controller|hatchery:digester_generator|mystcraft:block(inkmixer|bookbinder))";

    /** Ours, in KNOWN_ISSUES.md: K79 (stencil), K83 (facades). */
    private static final String KNOWN = "openblocks:stencil .*|buildcraftsilicon:plug_facade Facade: (Logistics MJ Power Provider|Logistics Block Frame|Gelled Water|Warding Aura|Slime Block)";

    static Map<String, String> run(Minecraft mc) {
        var out = new TreeMap<String, String>();
        long from = System.nanoTime();
        int all = 0;
        for (CreativeModeTab tab : BuiltInRegistries.CREATIVE_MODE_TAB) {
            var id = BuiltInRegistries.CREATIVE_MODE_TAB.getKey(tab);
            if (!id.getNamespace().equals("legacybridge")) continue;
            tab.buildContents(new CreativeModeTab.ItemDisplayParameters(mc.player.connection.enabledFeatures(), true, mc.level.registryAccess()));
            var bad = new java.util.ArrayList<String>();
            String icon = fault(mc, tab.getIconItem());
            if (icon != null) bad.add("tab icon " + icon);
            for (ItemStack s : tab.getDisplayItems()) {
                all++;
                String why = fault(mc, s);
                if (why != null && !(why + " " + BuiltInRegistries.ITEM.getKey(s.getItem())).matches(OWN) && !(BuiltInRegistries.ITEM.getKey(s.getItem()) + " " + s.getHoverName().getString()).matches(KNOWN)) bad.add(why + " " + BuiltInRegistries.ITEM.getKey(s.getItem()).getPath() + " (" + s.getHoverName().getString() + ")");
            }
            if (!bad.isEmpty()) out.put(id.getPath(), bad.size() + " of " + tab.getDisplayItems().size() + ": " + bad.stream().limit(12).toList());
            LegacyBridgeMod.LOG.info("icon check {}: {} of {} without a picture {}", id.getPath(), bad.size(), tab.getDisplayItems().size(), bad);
        }
        LegacyBridgeMod.LOG.info("icon check: {} stacks in {} ms", all, (System.nanoTime() - from) / 1_000_000);
        return out;
    }

    /** "blank" (nothing would be drawn), "missing texture", or null when it has a picture. */
    private static String fault(Minecraft mc, ItemStack stack) {
        var state = new ItemStackRenderState();
        mc.getItemModelResolver().updateForTopItem(state, stack, ItemDisplayContext.GUI, mc.level, mc.player, 0);
        try {
            int count = (int) field(ItemStackRenderState.class, "activeLayerCount").get(state);
            Object[] layers = (Object[]) field(ItemStackRenderState.class, "layers").get(state);
            boolean drawn = false;
            for (int i = 0; i < count; i++) {
                var quads = (ItemQuads) field(layers[i].getClass(), "quads").get(layers[i]);
                for (var q : quads.all()) {
                    var sprite = q.materialInfo().sprite();
                    if (sprite.contents().name().equals(MissingTextureAtlasSprite.getLocation())) { // a mod may leave the sprite's name out (BuildCraft's pipes): what is drawn is where the corners point
                        var uv = new float[8];
                        for (int c = 0; c < 4; c++) { uv[c * 2] = UVPair.unpackU(q.packedUV(c)); uv[c * 2 + 1] = UVPair.unpackV(q.packedUV(c)); }
                        if (!onASprite(mc, uv)) return "missing texture";
                        drawn = true;
                        continue;
                    }
                    float u = 0, v = 0;
                    for (int c = 0; c < 4; c++) { u += UVPair.unpackU(q.packedUV(c)) / 4; v += UVPair.unpackV(q.packedUV(c)) / 4; }
                    if (u < sprite.getU0() - 1e-4F || u > sprite.getU1() + 1e-4F || v < sprite.getV0() - 1e-4F || v > sprite.getV1() + 1e-4F) return "outside its texture"; // made for an atlas that is gone
                }
                Object argument = field(layers[i].getClass(), "argumentForSpecialRendering").get(layers[i]);
                boolean special = field(layers[i].getClass(), "specialRenderer").get(layers[i]) != null;
                if (special && argument instanceof List<?> l)
                    for (Object o : l) if (o instanceof legacybridge.facade.client.LegacyWorldRender.Quad q && ATLAS.contains(String.valueOf(q.texture())) && !onASprite(mc, q.uv())) return "outside every texture";
                drawn |= !quads.isEmpty() || special && !(argument instanceof List<?> l && l.isEmpty());
            }
            return drawn ? null : "blank";
        } catch (ReflectiveOperationException e) { throw new IllegalStateException(e); }
    }

    private static final java.util.Set<String> ATLAS = java.util.Set.of("minecraft:textures/atlas/blocks.png");

    private static boolean onASprite(Minecraft mc, float[] uv) {
        float u = 0, v = 0;
        for (int c = 0; c < 4; c++) { u += uv[c * 2] / 4; v += uv[c * 2 + 1] / 4; }
        for (var s : mc.getAtlasManager().getAtlasOrThrow(net.minecraft.data.AtlasIds.BLOCKS).getTextures().values())
            if (!s.contents().name().equals(MissingTextureAtlasSprite.getLocation()) && u >= s.getU0() && u <= s.getU1() && v >= s.getV0() && v <= s.getV1()) return true;
        return false;
    }

    private static java.lang.reflect.Field field(Class<?> c, String name) throws NoSuchFieldException {
        var f = c.getDeclaredField(name);
        f.setAccessible(true);
        return f;
    }
}
