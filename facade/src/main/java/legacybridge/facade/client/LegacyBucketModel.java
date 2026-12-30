package legacybridge.facade.client;

import legacybridge.v1122.net.minecraft.client.renderer.block.model.BakedQuad;
import legacybridge.v1122.net.minecraft.client.renderer.block.model.IBakedModel;
import legacybridge.v1122.net.minecraft.client.renderer.block.model.ItemOverrideList;
import legacybridge.v1122.net.minecraft.client.renderer.texture.TextureAtlasSprite;
import legacybridge.v1122.net.minecraft.util.EnumFacing;
import legacybridge.v1122.net.minecraft.util.ResourceLocation;
import legacybridge.v1122.net.minecraftforge.client.model.IModel;
import legacybridge.v1122.net.minecraftforge.client.model.ItemLayerModel;
import legacybridge.v1122.net.minecraftforge.fluids.FluidRegistry;
import legacybridge.v1122.net.minecraftforge.fluids.FluidStack;

import com.google.common.collect.ImmutableMap;

import java.util.*;

/**
 * Forge's built-in "forge:forgebucket": the "base" picture, and in the shape of the "fluid" picture the still texture of the fluid the
 * stack holds (the custom value "fluid" names the one of an empty stack). BuildCraft's spilled-fluid shard is one.
 * shortcut: no "cover" picture and no upside-down gases ("flipGas"); add when a mod's item needs them.
 */
public final class LegacyBucketModel implements legacybridge.v1122.net.minecraftforge.client.model.ICustomModelLoader, IModel {
    private final String base, mask, fluid;
    public LegacyBucketModel() { this(null, null, null); }
    private LegacyBucketModel(String base, String mask, String fluid) { this.base = base; this.mask = mask; this.fluid = fluid; }

    @Override public boolean accepts(ResourceLocation at) { return at.func_110624_b().equals("forge") && at.func_110623_a().endsWith("forgebucket"); }
    @Override public IModel loadModel(ResourceLocation at) { return this; }
    @Override public void func_110549_a(legacybridge.v1122.net.minecraft.client.resources.IResourceManager manager) {}
    @Override public IModel process(ImmutableMap custom) {
        return custom.get("fluid") instanceof String json ? new LegacyBucketModel(base, mask, com.google.gson.JsonParser.parseString(json).getAsString()) : this;
    }
    @Override public IModel retexture(ImmutableMap with) { return new LegacyBucketModel((String) with.getOrDefault("base", base), (String) with.getOrDefault("fluid", mask), fluid); }
    @Override public Collection getTextures() { var out = new ArrayList<ResourceLocation>(); for (String t : new String[] {base, mask}) if (t != null) out.add(new ResourceLocation(t)); return out; }

    @Override public IBakedModel bake(legacybridge.v1122.net.minecraftforge.common.model.IModelState state, legacybridge.v1122.net.minecraft.client.renderer.vertex.VertexFormat format, java.util.function.Function getter) {
        var own = FluidRegistry.getFluid(fluid);
        var filled = new HashMap<String, IBakedModel>(); // per fluid and colour
        var overrides = new ItemOverrideList(List.of()) {
            @Override public IBakedModel handleItemState(IBakedModel model, legacybridge.v1122.net.minecraft.item.ItemStack stack, legacybridge.v1122.net.minecraft.world.World world, legacybridge.v1122.net.minecraft.entity.EntityLivingBase holder) {
                var held = legacybridge.v1122.net.minecraftforge.fluids.FluidUtil.getFluidContained(stack);
                return held == null ? model : filled.computeIfAbsent(held.getFluid().getName() + held.getFluid().getColor(held), k -> with(held, format, getter, this));
            }
        };
        return with(own == null ? null : new FluidStack(own, 1000), format, getter, overrides);
    }

    private IBakedModel with(FluidStack held, legacybridge.v1122.net.minecraft.client.renderer.vertex.VertexFormat format, java.util.function.Function getter, ItemOverrideList overrides) {
        var quads = new ArrayList<Object>();
        var picture = base == null ? null : (TextureAtlasSprite) getter.apply(new ResourceLocation(base));
        if (picture != null) quads.addAll(ItemLayerModel.getQuadsForSprite(-1, picture, format, Optional.empty()));
        var still = held == null || mask == null || held.getFluid().getStill(held) == null ? null : (TextureAtlasSprite) getter.apply(held.getFluid().getStill(held));
        if (still != null) quads.addAll(shaped((TextureAtlasSprite) getter.apply(new ResourceLocation(mask)), still, held.getFluid().getColor(held), format, 7.498F / 16, 8.502F / 16, EnumFacing.NORTH, EnumFacing.SOUTH));
        return new IBakedModel() {
            @Override public List func_188616_a(legacybridge.v1122.net.minecraft.block.state.IBlockState s, EnumFacing side, long rand) { return side == null ? quads : List.of(); }
            @Override public boolean func_177555_b() { return false; }
            @Override public boolean func_177556_c() { return false; }
            @Override public boolean func_188618_c() { return false; }
            @Override public TextureAtlasSprite func_177554_e() { return picture != null ? picture : still; }
            @Override public ItemOverrideList func_188617_f() { return overrides; }
        };
    }

    /** The still texture wherever the mask is opaque, on those faces (north and south: how deep each lies): one quad per run of pixels in a row. */
    public static List<BakedQuad> shaped(TextureAtlasSprite mask, TextureAtlasSprite still, int argb, legacybridge.v1122.net.minecraft.client.renderer.vertex.VertexFormat format, float northZ, float southZ, EnumFacing... faces) {
        var out = new ArrayList<BakedQuad>();
        boolean[] px = legacybridge.facade.backend.Backend.Holder.get().spriteOpaque(mask.func_94215_i());
        int w = mask.func_94211_a(), h = mask.func_94216_b();
        if (px == null || w <= 0 || px.length != w * h) return out;
        if (argb >>> 24 == 0) argb |= 0xFF000000; // colours given as plain RGB
        int abgr = argb & 0xFF00FF00 | (argb & 255) << 16 | argb >> 16 & 255;
        for (int y = 0; y < h; y++) for (int x = 0; x < w; x++) {
            if (!px[y * w + x]) continue;
            int from = x;
            while (x + 1 < w && px[y * w + x + 1]) x++;
            float[] box = {(float) from / w, 1 - (y + 1F) / h, northZ, (x + 1F) / w, 1 - (float) y / h, southZ};
            float left = 16F * from / w, right = 16F * (x + 1) / w, top = 16F * y / h, bottom = 16F * (y + 1) / h;
            for (var face : faces) { // seen from the north, left is the high x
                boolean south = face == EnumFacing.SOUTH;
                var q = LegacyJsonModel.quad(box, face, still, new float[] {south ? left : right, top, south ? right : left, bottom}, -1, format);
                for (int v = 0; v < 4; v++) q.func_178209_a()[v * 7 + 3] = abgr;
                out.add(q);
            }
        }
        return out;
    }
}
