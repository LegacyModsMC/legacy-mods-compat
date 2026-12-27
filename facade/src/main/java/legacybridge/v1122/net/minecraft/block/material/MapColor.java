// Started as a GENERATED STUB (tools/stubgen); hand-implemented. Constant table GENERATED from the
// 1.12.2 reference jar (index + RGB per colour; DECISIONS D7) by a one-off script, then committed.
package legacybridge.v1122.net.minecraft.block.material;

/** 1.12.2 map colours. Index and colour value are save-format data (maps store the index). */
@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class MapColor {
    /** COLORS, by index (64 slots, unused ones null). Declared first: the constructors fill it. */
    public static final MapColor[] field_76281_a = new MapColor[64];
    /** AIR */
    public static final MapColor field_151660_b = new MapColor(0, 0);
    /** GRASS */
    public static final MapColor field_151661_c = new MapColor(1, 8368696);
    /** SAND */
    public static final MapColor field_151658_d = new MapColor(2, 16247203);
    /** CLOTH */
    public static final MapColor field_151659_e = new MapColor(3, 13092807);
    /** TNT */
    public static final MapColor field_151656_f = new MapColor(4, 16711680);
    /** ICE */
    public static final MapColor field_151657_g = new MapColor(5, 10526975);
    /** IRON */
    public static final MapColor field_151668_h = new MapColor(6, 10987431);
    /** FOLIAGE */
    public static final MapColor field_151669_i = new MapColor(7, 31744);
    /** SNOW */
    public static final MapColor field_151666_j = new MapColor(8, 16777215);
    /** CLAY */
    public static final MapColor field_151667_k = new MapColor(9, 10791096);
    /** DIRT */
    public static final MapColor field_151664_l = new MapColor(10, 9923917);
    /** STONE */
    public static final MapColor field_151665_m = new MapColor(11, 7368816);
    /** WATER */
    public static final MapColor field_151662_n = new MapColor(12, 4210943);
    /** WOOD */
    public static final MapColor field_151663_o = new MapColor(13, 9402184);
    /** QUARTZ */
    public static final MapColor field_151677_p = new MapColor(14, 16776437);
    /** ADOBE */
    public static final MapColor field_151676_q = new MapColor(15, 14188339);
    /** MAGENTA */
    public static final MapColor field_151675_r = new MapColor(16, 11685080);
    /** LIGHT_BLUE */
    public static final MapColor field_151674_s = new MapColor(17, 6724056);
    /** YELLOW */
    public static final MapColor field_151673_t = new MapColor(18, 15066419);
    /** LIME */
    public static final MapColor field_151672_u = new MapColor(19, 8375321);
    /** PINK */
    public static final MapColor field_151671_v = new MapColor(20, 15892389);
    /** GRAY */
    public static final MapColor field_151670_w = new MapColor(21, 5000268);
    /** SILVER */
    public static final MapColor field_151680_x = new MapColor(22, 10066329);
    /** CYAN */
    public static final MapColor field_151679_y = new MapColor(23, 5013401);
    /** PURPLE */
    public static final MapColor field_151678_z = new MapColor(24, 8339378);
    /** BLUE */
    public static final MapColor field_151649_A = new MapColor(25, 3361970);
    /** BROWN */
    public static final MapColor field_151650_B = new MapColor(26, 6704179);
    /** GREEN */
    public static final MapColor field_151651_C = new MapColor(27, 6717235);
    /** RED */
    public static final MapColor field_151645_D = new MapColor(28, 10040115);
    /** BLACK */
    public static final MapColor field_151646_E = new MapColor(29, 1644825);
    /** GOLD */
    public static final MapColor field_151647_F = new MapColor(30, 16445005);
    /** DIAMOND */
    public static final MapColor field_151648_G = new MapColor(31, 6085589);
    /** LAPIS */
    public static final MapColor field_151652_H = new MapColor(32, 4882687);
    /** EMERALD */
    public static final MapColor field_151653_I = new MapColor(33, 55610);
    /** OBSIDIAN */
    public static final MapColor field_151654_J = new MapColor(34, 8476209);
    /** NETHERRACK */
    public static final MapColor field_151655_K = new MapColor(35, 7340544);
    /** WHITE_STAINED_HARDENED_CLAY */
    public static final MapColor field_193561_M = new MapColor(36, 13742497);
    /** ORANGE_STAINED_HARDENED_CLAY */
    public static final MapColor field_193562_N = new MapColor(37, 10441252);
    /** MAGENTA_STAINED_HARDENED_CLAY */
    public static final MapColor field_193563_O = new MapColor(38, 9787244);
    /** LIGHT_BLUE_STAINED_HARDENED_CLAY */
    public static final MapColor field_193564_P = new MapColor(39, 7367818);
    /** YELLOW_STAINED_HARDENED_CLAY */
    public static final MapColor field_193565_Q = new MapColor(40, 12223780);
    /** LIME_STAINED_HARDENED_CLAY */
    public static final MapColor field_193566_R = new MapColor(41, 6780213);
    /** PINK_STAINED_HARDENED_CLAY */
    public static final MapColor field_193567_S = new MapColor(42, 10505550);
    /** GRAY_STAINED_HARDENED_CLAY */
    public static final MapColor field_193568_T = new MapColor(43, 3746083);
    /** SILVER_STAINED_HARDENED_CLAY */
    public static final MapColor field_193569_U = new MapColor(44, 8874850);
    /** CYAN_STAINED_HARDENED_CLAY */
    public static final MapColor field_193570_V = new MapColor(45, 5725276);
    /** PURPLE_STAINED_HARDENED_CLAY */
    public static final MapColor field_193571_W = new MapColor(46, 8014168);
    /** BLUE_STAINED_HARDENED_CLAY */
    public static final MapColor field_193572_X = new MapColor(47, 4996700);
    /** BROWN_STAINED_HARDENED_CLAY */
    public static final MapColor field_193573_Y = new MapColor(48, 4993571);
    /** GREEN_STAINED_HARDENED_CLAY */
    public static final MapColor field_193574_Z = new MapColor(49, 5001770);
    /** RED_STAINED_HARDENED_CLAY */
    public static final MapColor field_193559_aa = new MapColor(50, 9321518);
    /** BLACK_STAINED_HARDENED_CLAY */
    public static final MapColor field_193560_ab = new MapColor(51, 2430480);

    /** colorValue (RGB) */
    public final int field_76291_p;
    /** colorIndex */
    public final int field_76290_q;

    private MapColor(int index, int color) {
        if (index < 0 || index > 63) throw new IndexOutOfBoundsException("Map colour ID must be between 0 and 63 (inclusive)");
        this.field_76290_q = index;
        this.field_76291_p = color;
        field_76281_a[index] = this;
    }

    protected MapColor() { field_76290_q = 0; field_76291_p = 0; }
    /** getBlockColor: a dye's colour on maps, in the dyes' order */
    public static legacybridge.v1122.net.minecraft.block.material.MapColor func_193558_a(legacybridge.v1122.net.minecraft.item.EnumDyeColor p0) {
        return new MapColor[] {field_151666_j, field_151676_q, field_151675_r, field_151674_s, field_151673_t, field_151672_u, field_151671_v, field_151670_w,
                field_151680_x, field_151679_y, field_151678_z, field_151649_A, field_151650_B, field_151651_C, field_151645_D, field_151646_E}[p0.ordinal()];
    }
}
