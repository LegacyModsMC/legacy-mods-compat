// GENERATED STUB by tools/stubgen from the 1.12.2 API surface used by the target mods.
// Edit freely: stubgen never overwrites an existing file. Unimplemented members call Stub.hit(...).
package legacybridge.v1122.net.minecraft.init;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class SoundEvents {
    public static legacybridge.v1122.net.minecraft.util.SoundEvent field_187745_eA;
    public static legacybridge.v1122.net.minecraft.util.SoundEvent field_187883_gR;
    public static legacybridge.v1122.net.minecraft.util.SoundEvent field_187885_gS;
    public static legacybridge.v1122.net.minecraft.util.SoundEvent field_187737_v;
    public static legacybridge.v1122.net.minecraft.util.SoundEvent field_187651_T;
    public static legacybridge.v1122.net.minecraft.util.SoundEvent field_187657_V;
    public static legacybridge.v1122.net.minecraft.util.SoundEvent field_187616_bj;
    public static legacybridge.v1122.net.minecraft.util.SoundEvent field_187646_bt;
    public static legacybridge.v1122.net.minecraft.util.SoundEvent field_187652_bv;
    public static legacybridge.v1122.net.minecraft.util.SoundEvent field_187658_bx;
    public static legacybridge.v1122.net.minecraft.util.SoundEvent field_187537_bA;
    public static legacybridge.v1122.net.minecraft.util.SoundEvent field_187539_bB;
    public static legacybridge.v1122.net.minecraft.util.SoundEvent field_187693_cj;
    public static legacybridge.v1122.net.minecraft.util.SoundEvent field_187771_eN; // item.shovel.flatten
    public static legacybridge.v1122.net.minecraft.util.SoundEvent field_187638_cR;
    public static legacybridge.v1122.net.minecraft.util.SoundEvent field_187904_gd;
    public static legacybridge.v1122.net.minecraft.util.SoundEvent field_187909_gi;
    protected SoundEvents() {}
    public static legacybridge.v1122.net.minecraft.util.SoundEvent field_187519_aI = new legacybridge.v1122.net.minecraft.util.SoundEvent(new legacybridge.v1122.net.minecraft.util.ResourceLocation("minecraft", "block.ender_chest.close")); // BLOCK_ENDERCHEST_CLOSE
    public static legacybridge.v1122.net.minecraft.util.SoundEvent field_187520_aJ = new legacybridge.v1122.net.minecraft.util.SoundEvent(new legacybridge.v1122.net.minecraft.util.ResourceLocation("minecraft", "block.ender_chest.open")); // BLOCK_ENDERCHEST_OPEN
    public static legacybridge.v1122.net.minecraft.util.SoundEvent field_193778_H; // entity.boat.paddle_land
    public static legacybridge.v1122.net.minecraft.util.SoundEvent field_193779_I; // entity.boat.paddle_water
    // ---- added by tools/stubgen --merge
    public static legacybridge.v1122.net.minecraft.util.SoundEvent field_187624_K;
    public static legacybridge.v1122.net.minecraft.util.SoundEvent field_187750_dc;
    public static legacybridge.v1122.net.minecraft.util.SoundEvent field_187712_dQ;
    public static legacybridge.v1122.net.minecraft.util.SoundEvent field_187715_dR;
    public static legacybridge.v1122.net.minecraft.util.SoundEvent field_187872_fl;
    public static legacybridge.v1122.net.minecraft.util.SoundEvent field_187876_fn;
    public static legacybridge.v1122.net.minecraft.util.SoundEvent field_187878_fo;
    public static legacybridge.v1122.net.minecraft.util.SoundEvent field_187884_fr;
    public static legacybridge.v1122.net.minecraft.util.SoundEvent field_187886_fs;
    public static legacybridge.v1122.net.minecraft.util.SoundEvent field_187888_ft;
    public static legacybridge.v1122.net.minecraft.util.SoundEvent field_187797_fA;

    // 1.12.2's sound constants by name (sounds-1.12.2.tsv, made from the 1.12.2 client jar): every field this class has gets its sound
    static {
        java.util.Map<String, String> ids = new java.util.HashMap<>();
        try (var in = new java.io.BufferedReader(new java.io.InputStreamReader(SoundEvents.class.getResourceAsStream("/legacybridge/sounds-1.12.2.tsv"), java.nio.charset.StandardCharsets.UTF_8))) {
            for (String line; (line = in.readLine()) != null; ) {
                String[] c = line.split("\t");
                if (c.length == 2 && !line.startsWith("#")) ids.put(c[0], c[1]);
            }
        } catch (java.io.IOException | RuntimeException e) {
            org.apache.logging.log4j.LogManager.getLogger("LegacyBridge").error("can't read the 1.12.2 sound table; vanilla sound constants stay empty", e);
        }
        for (var f : SoundEvents.class.getDeclaredFields()) {
            String id = ids.get(f.getName());
            if (id == null || f.getType() != legacybridge.v1122.net.minecraft.util.SoundEvent.class) continue;
            try {
                var name = new legacybridge.v1122.net.minecraft.util.ResourceLocation(id);
                var event = new legacybridge.v1122.net.minecraft.util.SoundEvent(name);
                event.setRegistryName(name);
                f.set(null, event);
            } catch (ReflectiveOperationException | RuntimeException e) {
                org.apache.logging.log4j.LogManager.getLogger("LegacyBridge").error("1.12.2 sound constant {} not set", f.getName(), e);
            }
        }
    }
    // ---- added by tools/stubgen --merge
    public static legacybridge.v1122.net.minecraft.util.SoundEvent field_187698_i;
    public static legacybridge.v1122.net.minecraft.util.SoundEvent field_187731_t;
    public static legacybridge.v1122.net.minecraft.util.SoundEvent field_187604_bf;
    public static legacybridge.v1122.net.minecraft.util.SoundEvent field_187635_cQ;
    public static legacybridge.v1122.net.minecraft.util.SoundEvent field_187659_cY;
    public static legacybridge.v1122.net.minecraft.util.SoundEvent field_187718_dS;
    public static legacybridge.v1122.net.minecraft.util.SoundEvent field_187724_dU;
    public static legacybridge.v1122.net.minecraft.util.SoundEvent field_187727_dV;
    public static legacybridge.v1122.net.minecraft.util.SoundEvent field_187730_dW;
    public static legacybridge.v1122.net.minecraft.util.SoundEvent field_187733_dX;
    public static legacybridge.v1122.net.minecraft.util.SoundEvent field_187739_dZ;
    // ---- added by tools/stubgen --merge
    public static legacybridge.v1122.net.minecraft.util.SoundEvent field_187597_B;
    public static legacybridge.v1122.net.minecraft.util.SoundEvent field_187534_aX;
    // ---- added by tools/stubgen --merge
    public static legacybridge.v1122.net.minecraft.util.SoundEvent field_187725_r;
    public static legacybridge.v1122.net.minecraft.util.SoundEvent field_187630_M;
    public static legacybridge.v1122.net.minecraft.util.SoundEvent field_187633_N;
    public static legacybridge.v1122.net.minecraft.util.SoundEvent field_187544_ad;
    public static legacybridge.v1122.net.minecraft.util.SoundEvent field_187769_eM;
    public static legacybridge.v1122.net.minecraft.util.SoundEvent field_187837_fU;
    public static legacybridge.v1122.net.minecraft.util.SoundEvent field_187839_fV;
    // ---- added by tools/stubgen --merge
    public static legacybridge.v1122.net.minecraft.util.SoundEvent field_187710_m;
    public static legacybridge.v1122.net.minecraft.util.SoundEvent field_187713_n;
    public static legacybridge.v1122.net.minecraft.util.SoundEvent field_187716_o;
    public static legacybridge.v1122.net.minecraft.util.SoundEvent field_187728_s;
    public static legacybridge.v1122.net.minecraft.util.SoundEvent field_187740_w;
    public static legacybridge.v1122.net.minecraft.util.SoundEvent field_187742_x;
    public static legacybridge.v1122.net.minecraft.util.SoundEvent field_187743_y;
    public static legacybridge.v1122.net.minecraft.util.SoundEvent field_187615_H;
    public static legacybridge.v1122.net.minecraft.util.SoundEvent field_187540_ab;
    public static legacybridge.v1122.net.minecraft.util.SoundEvent field_187542_ac;
    public static legacybridge.v1122.net.minecraft.util.SoundEvent field_187550_ag;
    public static legacybridge.v1122.net.minecraft.util.SoundEvent field_187572_ar;
    public static legacybridge.v1122.net.minecraft.util.SoundEvent field_187511_aA;
    public static legacybridge.v1122.net.minecraft.util.SoundEvent field_187514_aD;
    public static legacybridge.v1122.net.minecraft.util.SoundEvent field_190021_aL;
    public static legacybridge.v1122.net.minecraft.util.SoundEvent field_187523_aM;
    public static legacybridge.v1122.net.minecraft.util.SoundEvent field_187524_aN;
    public static legacybridge.v1122.net.minecraft.util.SoundEvent field_187598_bd;
    public static legacybridge.v1122.net.minecraft.util.SoundEvent field_187649_bu;
    public static legacybridge.v1122.net.minecraft.util.SoundEvent field_187543_bD;
    public static legacybridge.v1122.net.minecraft.util.SoundEvent field_187557_bK;
    public static legacybridge.v1122.net.minecraft.util.SoundEvent field_187596_cD;
    public static legacybridge.v1122.net.minecraft.util.SoundEvent field_187599_cE;
    public static legacybridge.v1122.net.minecraft.util.SoundEvent field_187602_cF;
    public static legacybridge.v1122.net.minecraft.util.SoundEvent field_187605_cG;
    public static legacybridge.v1122.net.minecraft.util.SoundEvent field_187662_cZ;
    public static legacybridge.v1122.net.minecraft.util.SoundEvent field_187748_db;
    public static legacybridge.v1122.net.minecraft.util.SoundEvent field_187676_dE;
    public static legacybridge.v1122.net.minecraft.util.SoundEvent field_187679_dF;
    public static legacybridge.v1122.net.minecraft.util.SoundEvent field_193807_ew;
    public static legacybridge.v1122.net.minecraft.util.SoundEvent field_193808_ex;
    public static legacybridge.v1122.net.minecraft.util.SoundEvent field_193809_ey;
    public static legacybridge.v1122.net.minecraft.util.SoundEvent field_193810_ez;
    public static legacybridge.v1122.net.minecraft.util.SoundEvent field_187682_dG;
    public static legacybridge.v1122.net.minecraft.util.SoundEvent field_187685_dH;
    public static legacybridge.v1122.net.minecraft.util.SoundEvent field_187688_dI;
    public static legacybridge.v1122.net.minecraft.util.SoundEvent field_193785_eE;
    public static legacybridge.v1122.net.minecraft.util.SoundEvent field_187802_ec;
    public static legacybridge.v1122.net.minecraft.util.SoundEvent field_187767_eL;
    public static legacybridge.v1122.net.minecraft.util.SoundEvent field_187793_eY;
    public static legacybridge.v1122.net.minecraft.util.SoundEvent field_187795_eZ;
    public static legacybridge.v1122.net.minecraft.util.SoundEvent field_187850_fa;
    public static legacybridge.v1122.net.minecraft.util.SoundEvent field_187852_fb;
    public static legacybridge.v1122.net.minecraft.util.SoundEvent field_187870_fk;
    public static legacybridge.v1122.net.minecraft.util.SoundEvent field_187823_fN;
    public static legacybridge.v1122.net.minecraft.util.SoundEvent field_187825_fO;
    public static legacybridge.v1122.net.minecraft.util.SoundEvent field_187903_gc;
    public static legacybridge.v1122.net.minecraft.util.SoundEvent field_187942_hp;
    // ---- added by tools/stubgen --merge
    public static legacybridge.v1122.net.minecraft.util.SoundEvent field_187661_by;
    public static legacybridge.v1122.net.minecraft.util.SoundEvent field_187697_dL;
    // ---- added by tools/stubgen --merge
    public static legacybridge.v1122.net.minecraft.util.SoundEvent field_187665_Y;
    public static legacybridge.v1122.net.minecraft.util.SoundEvent field_187666_Z;
    public static legacybridge.v1122.net.minecraft.util.SoundEvent field_187620_cL;
    public static legacybridge.v1122.net.minecraft.util.SoundEvent field_187623_cM;
    public static legacybridge.v1122.net.minecraft.util.SoundEvent field_187626_cN;
    public static legacybridge.v1122.net.minecraft.util.SoundEvent field_187632_cP;
    public static legacybridge.v1122.net.minecraft.util.SoundEvent field_187629_cO;
    // ---- added by tools/stubgen --merge
    public static legacybridge.v1122.net.minecraft.util.SoundEvent field_187674_a;
    public static legacybridge.v1122.net.minecraft.util.SoundEvent field_187719_p;
    public static legacybridge.v1122.net.minecraft.util.SoundEvent field_187722_q;
    public static legacybridge.v1122.net.minecraft.util.SoundEvent field_187564_an;
    public static legacybridge.v1122.net.minecraft.util.SoundEvent field_187566_ao;
    public static legacybridge.v1122.net.minecraft.util.SoundEvent field_187655_bw;
    public static legacybridge.v1122.net.minecraft.util.SoundEvent field_187541_bC;
    public static legacybridge.v1122.net.minecraft.util.SoundEvent field_187549_bG;
    public static legacybridge.v1122.net.minecraft.util.SoundEvent field_187561_bM;
    public static legacybridge.v1122.net.minecraft.util.SoundEvent field_187735_cx;
    public static legacybridge.v1122.net.minecraft.util.SoundEvent field_187738_cy;
    public static legacybridge.v1122.net.minecraft.util.SoundEvent field_187741_cz;
    public static legacybridge.v1122.net.minecraft.util.SoundEvent field_187589_cA;
    public static legacybridge.v1122.net.minecraft.util.SoundEvent field_187591_cB;
    public static legacybridge.v1122.net.minecraft.util.SoundEvent field_187593_cC;
    public static legacybridge.v1122.net.minecraft.util.SoundEvent field_187706_dO;
    public static legacybridge.v1122.net.minecraft.util.SoundEvent field_187709_dP;
    public static legacybridge.v1122.net.minecraft.util.SoundEvent field_187763_eJ;
    public static legacybridge.v1122.net.minecraft.util.SoundEvent field_187765_eK;
    public static legacybridge.v1122.net.minecraft.util.SoundEvent field_187882_fq;
    public static legacybridge.v1122.net.minecraft.util.SoundEvent field_187902_gb;
    public static legacybridge.v1122.net.minecraft.util.SoundEvent field_187881_gQ;
    public static legacybridge.v1122.net.minecraft.util.SoundEvent field_187874_fm;
    public static legacybridge.v1122.net.minecraft.util.SoundEvent field_187880_fp;
    public static legacybridge.v1122.net.minecraft.util.SoundEvent field_187896_fx;
    public static legacybridge.v1122.net.minecraft.util.SoundEvent field_187898_fy;
    public static legacybridge.v1122.net.minecraft.util.SoundEvent field_187900_fz;
    public static legacybridge.v1122.net.minecraft.util.SoundEvent field_189110_fE;
    // ---- added by tools/stubgen --merge
    public static legacybridge.v1122.net.minecraft.util.SoundEvent field_187700_dM;
    public static legacybridge.v1122.net.minecraft.util.SoundEvent field_187703_dN;
    public static legacybridge.v1122.net.minecraft.util.SoundEvent field_187816_ej;
    public static legacybridge.v1122.net.minecraft.util.SoundEvent field_187854_fc;
    public static legacybridge.v1122.net.minecraft.util.SoundEvent field_187856_fd;
    public static legacybridge.v1122.net.minecraft.util.SoundEvent field_187864_fh;
    public static legacybridge.v1122.net.minecraft.util.SoundEvent field_187868_fj;
    // ---- added by tools/stubgen --merge
    public static legacybridge.v1122.net.minecraft.util.SoundEvent field_187692_g;
    // ---- added by tools/stubgen --merge
    public static legacybridge.v1122.net.minecraft.util.SoundEvent field_187606_E;
    public static legacybridge.v1122.net.minecraft.util.SoundEvent field_187528_aR;
    public static legacybridge.v1122.net.minecraft.util.SoundEvent field_187533_aW;
    public static legacybridge.v1122.net.minecraft.util.SoundEvent field_187547_bF;
    public static legacybridge.v1122.net.minecraft.util.SoundEvent field_189105_bM;
    public static legacybridge.v1122.net.minecraft.util.SoundEvent field_191255_dF;
    public static legacybridge.v1122.net.minecraft.util.SoundEvent field_187936_hj;
    // ---- added by tools/stubgen --merge
    public static legacybridge.v1122.net.minecraft.util.SoundEvent field_187754_de = new legacybridge.v1122.net.minecraft.util.SoundEvent(new legacybridge.v1122.net.minecraft.util.ResourceLocation("minecraft", "entity.lightning_bolt.thunder")); // ENTITY_LIGHTNING_THUNDER
}
