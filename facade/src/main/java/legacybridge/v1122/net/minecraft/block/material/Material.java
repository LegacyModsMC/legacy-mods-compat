// Started as a GENERATED STUB (tools/stubgen); hand-implemented to 1.12.2 semantics. Constant table
// GENERATED from the 1.12.2 reference jar (class, map colour, setter chain; DECISIONS D7) by a one-off script.
package legacybridge.v1122.net.minecraft.block.material;

/** 1.12.2 block material: physical flags shared by many blocks. */
@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class Material {
    /** AIR */
    public static final Material field_151579_a = new MaterialTransparent(MapColor.field_151660_b);
    /** GRASS */
    public static final Material field_151577_b = new Material(MapColor.field_151661_c);
    /** GROUND */
    public static final Material field_151578_c = new Material(MapColor.field_151664_l);
    /** WOOD */
    public static final Material field_151575_d = new Material(MapColor.field_151663_o).func_76226_g();
    /** ROCK */
    public static final Material field_151576_e = new Material(MapColor.field_151665_m).func_76221_f();
    /** IRON */
    public static final Material field_151573_f = new Material(MapColor.field_151668_h).func_76221_f();
    /** ANVIL */
    public static final Material field_151574_g = new Material(MapColor.field_151668_h).func_76221_f().func_76225_o();
    /** WATER */
    public static final Material field_151586_h = new MaterialLiquid(MapColor.field_151662_n).func_76219_n();
    /** LAVA */
    public static final Material field_151587_i = new MaterialLiquid(MapColor.field_151656_f).func_76219_n();
    /** LEAVES */
    public static final Material field_151584_j = new Material(MapColor.field_151669_i).func_76226_g().func_76223_p().func_76219_n();
    /** PLANTS */
    public static final Material field_151585_k = new MaterialLogic(MapColor.field_151669_i).func_76219_n();
    /** VINE */
    public static final Material field_151582_l = new MaterialLogic(MapColor.field_151669_i).func_76226_g().func_76219_n().func_76231_i();
    /** SPONGE */
    public static final Material field_151583_m = new Material(MapColor.field_151673_t);
    /** CLOTH */
    public static final Material field_151580_n = new Material(MapColor.field_151659_e).func_76226_g();
    /** FIRE */
    public static final Material field_151581_o = new MaterialTransparent(MapColor.field_151660_b).func_76219_n();
    /** SAND */
    public static final Material field_151595_p = new Material(MapColor.field_151658_d);
    /** CIRCUITS */
    public static final Material field_151594_q = new MaterialLogic(MapColor.field_151660_b).func_76219_n();
    /** CARPET */
    public static final Material field_151593_r = new MaterialLogic(MapColor.field_151659_e).func_76226_g();
    /** GLASS */
    public static final Material field_151592_s = new Material(MapColor.field_151660_b).func_76223_p().func_85158_p();
    /** REDSTONE_LIGHT */
    public static final Material field_151591_t = new Material(MapColor.field_151660_b).func_85158_p();
    /** TNT */
    public static final Material field_151590_u = new Material(MapColor.field_151656_f).func_76226_g().func_76223_p();
    /** CORAL */
    public static final Material field_151589_v = new Material(MapColor.field_151669_i).func_76219_n();
    /** ICE */
    public static final Material field_151588_w = new Material(MapColor.field_151657_g).func_76223_p().func_85158_p();
    /** PACKED_ICE */
    public static final Material field_151598_x = new Material(MapColor.field_151657_g).func_85158_p();
    /** SNOW */
    public static final Material field_151597_y = new MaterialLogic(MapColor.field_151666_j).func_76231_i().func_76223_p().func_76221_f().func_76219_n();
    /** CRAFTED_SNOW */
    public static final Material field_151596_z = new Material(MapColor.field_151666_j).func_76221_f();
    /** CACTUS */
    public static final Material field_151570_A = new Material(MapColor.field_151669_i).func_76223_p().func_76219_n();
    /** CLAY */
    public static final Material field_151571_B = new Material(MapColor.field_151667_k);
    /** GOURD */
    public static final Material field_151572_C = new Material(MapColor.field_151669_i).func_76219_n();
    /** DRAGON_EGG */
    public static final Material field_151566_D = new Material(MapColor.field_151669_i).func_76219_n();
    /** PORTAL */
    public static final Material field_151567_E = new MaterialPortal(MapColor.field_151660_b).func_76225_o();
    /** CAKE */
    public static final Material field_151568_F = new Material(MapColor.field_151660_b).func_76219_n();
    /** WEB */
    public static final Material field_151569_G = new Material(MapColor.field_151659_e) { @Override public boolean func_76230_c() { return false; } }.func_76221_f().func_76219_n();
    /** PISTON */
    public static final Material field_76233_E = new Material(MapColor.field_151665_m).func_76225_o();
    /** BARRIER */
    public static final Material field_175972_I = new Material(MapColor.field_151660_b).func_76221_f().func_76225_o();
    /** STRUCTURE_VOID */
    public static final Material field_189963_J = new MaterialTransparent(MapColor.field_151660_b);

    private boolean canBurn, replaceable, isTranslucent, isAdventureModeExempt;
    private boolean requiresNoTool = true;
    private EnumPushReaction mobilityFlag = EnumPushReaction.NORMAL;
    private final MapColor materialMapColor;

    public Material(MapColor p0) { this.materialMapColor = p0; }
    protected Material() { this(MapColor.field_151660_b); }

    /** isLiquid */
    public boolean func_76224_d() { return false; }
    /** isSolid */
    public boolean func_76220_a() { return true; }
    /** blocksLight */
    public boolean func_76228_b() { return true; }
    /** blocksMovement */
    public boolean func_76230_c() { return true; }

    /** setTranslucent (private in 1.12.2) */
    private Material func_76223_p() { isTranslucent = true; return this; }
    /** setRequiresTool */
    protected Material func_76221_f() { requiresNoTool = false; return this; }
    /** setBurning */
    protected Material func_76226_g() { canBurn = true; return this; }
    /** getCanBurn */
    public boolean func_76217_h() { return canBurn; }
    /** setReplaceable */
    public Material func_76231_i() { replaceable = true; return this; }
    /** isReplaceable */
    public boolean func_76222_j() { return replaceable; }
    /** isOpaque */
    public boolean func_76218_k() { return !isTranslucent && func_76230_c(); }
    /** isToolNotRequired */
    public boolean func_76229_l() { return requiresNoTool; }
    /** getPushReaction */
    public EnumPushReaction func_186274_m() { return mobilityFlag; }
    /** setNoPushMobility */
    protected Material func_76219_n() { mobilityFlag = EnumPushReaction.DESTROY; return this; }
    /** setImmovableMobility */
    protected Material func_76225_o() { mobilityFlag = EnumPushReaction.BLOCK; return this; }
    /** setAdventureModeExempt */
    protected Material func_85158_p() { isAdventureModeExempt = true; return this; }
    /** isAdventureModeExempt */
    public boolean func_85157_q() { return isAdventureModeExempt; }
    /** getMaterialMapColor */
    public MapColor func_151565_r() { return materialMapColor; }
}
