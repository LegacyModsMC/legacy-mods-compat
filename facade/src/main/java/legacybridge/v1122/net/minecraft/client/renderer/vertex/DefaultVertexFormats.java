package legacybridge.v1122.net.minecraft.client.renderer.vertex;

/** 1.12.2's vertex formats, element by element (CodeChickenLib's CCRenderState writes whatever the format lists). */
@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class DefaultVertexFormats {
    public static final VertexFormatElement field_181713_m = new VertexFormatElement(0, VertexFormatElement.EnumType.FLOAT, VertexFormatElement.EnumUsage.POSITION, 3); // POSITION_3F
    public static final VertexFormatElement field_181714_n = new VertexFormatElement(0, VertexFormatElement.EnumType.UBYTE, VertexFormatElement.EnumUsage.COLOR, 4); // COLOR_4UB
    public static final VertexFormatElement field_181715_o = new VertexFormatElement(0, VertexFormatElement.EnumType.FLOAT, VertexFormatElement.EnumUsage.UV, 2); // TEX_2F
    public static final VertexFormatElement field_181716_p = new VertexFormatElement(1, VertexFormatElement.EnumType.SHORT, VertexFormatElement.EnumUsage.UV, 2); // TEX_2S
    public static final VertexFormatElement field_181717_q = new VertexFormatElement(0, VertexFormatElement.EnumType.BYTE, VertexFormatElement.EnumUsage.NORMAL, 3); // NORMAL_3B
    public static final VertexFormatElement field_181718_r = new VertexFormatElement(0, VertexFormatElement.EnumType.BYTE, VertexFormatElement.EnumUsage.PADDING, 1); // PADDING_1B
    public static final VertexFormat field_176600_a = new VertexFormat().func_181721_a(field_181713_m).func_181721_a(field_181714_n).func_181721_a(field_181715_o).func_181721_a(field_181716_p); // BLOCK
    public static final VertexFormat field_176599_b = new VertexFormat().func_181721_a(field_181713_m).func_181721_a(field_181714_n).func_181721_a(field_181715_o).func_181721_a(field_181717_q).func_181721_a(field_181718_r); // ITEM
    public static final VertexFormat field_181703_c = new VertexFormat().func_181721_a(field_181713_m).func_181721_a(field_181715_o).func_181721_a(field_181717_q).func_181721_a(field_181718_r); // OLDMODEL_POSITION_TEX_NORMAL
    public static final VertexFormat field_181704_d = new VertexFormat().func_181721_a(field_181713_m).func_181721_a(field_181715_o).func_181721_a(field_181714_n).func_181721_a(field_181716_p); // PARTICLE_POSITION_TEX_COLOR_LMAP
    public static final VertexFormat field_181705_e = new VertexFormat().func_181721_a(field_181713_m); // POSITION
    public static final VertexFormat field_181706_f = new VertexFormat().func_181721_a(field_181713_m).func_181721_a(field_181714_n); // POSITION_COLOR
    public static final VertexFormat field_181707_g = new VertexFormat().func_181721_a(field_181713_m).func_181721_a(field_181715_o); // POSITION_TEX
    public static final VertexFormat field_181708_h = new VertexFormat().func_181721_a(field_181713_m).func_181721_a(field_181717_q).func_181721_a(field_181718_r); // POSITION_NORMAL
    public static final VertexFormat field_181709_i = new VertexFormat().func_181721_a(field_181713_m).func_181721_a(field_181715_o).func_181721_a(field_181714_n); // POSITION_TEX_COLOR
    public static final VertexFormat field_181710_j = new VertexFormat().func_181721_a(field_181713_m).func_181721_a(field_181715_o).func_181721_a(field_181717_q).func_181721_a(field_181718_r); // POSITION_TEX_NORMAL
    public static final VertexFormat field_181711_k = new VertexFormat().func_181721_a(field_181713_m).func_181721_a(field_181715_o).func_181721_a(field_181716_p).func_181721_a(field_181714_n); // POSITION_TEX_LMAP_COLOR
    public static final VertexFormat field_181712_l = new VertexFormat().func_181721_a(field_181713_m).func_181721_a(field_181715_o).func_181721_a(field_181714_n).func_181721_a(field_181717_q).func_181721_a(field_181718_r); // POSITION_TEX_COLOR_NORMAL
    protected DefaultVertexFormats() {}
}
