package legacybridge.v1122.net.minecraft.init;

import legacybridge.v1122.net.minecraft.util.ResourceLocation;
import legacybridge.v1122.net.minecraft.util.SoundEvent;

public class SoundEvents {
    public static SoundEvent field_187745_eA;
    public static SoundEvent field_187883_gR;
    public static SoundEvent field_187885_gS;
    public static SoundEvent field_187737_v;
    public static SoundEvent field_187651_T;
    public static SoundEvent field_187657_V;
    public static SoundEvent field_187616_bj;
    public static SoundEvent field_187646_bt;
    public static SoundEvent field_187652_bv;
    public static SoundEvent field_187658_bx;
    public static SoundEvent field_187537_bA;
    public static SoundEvent field_187539_bB;
    public static SoundEvent field_187693_cj;
    public static SoundEvent field_187771_eN; // item.shovel.flatten
    public static SoundEvent field_187638_cR;
    public static SoundEvent field_187904_gd;
    public static SoundEvent field_187909_gi;
    protected SoundEvents() {}
    public static SoundEvent field_187519_aI = new SoundEvent(new ResourceLocation("minecraft", "block.ender_chest.close")); // BLOCK_ENDERCHEST_CLOSE
    public static SoundEvent field_187520_aJ = new SoundEvent(new ResourceLocation("minecraft", "block.ender_chest.open")); // BLOCK_ENDERCHEST_OPEN
    public static SoundEvent field_193778_H; // entity.boat.paddle_land
    public static SoundEvent field_193779_I; // entity.boat.paddle_water
    public static SoundEvent field_187624_K;
    public static SoundEvent field_187750_dc;
    public static SoundEvent field_187712_dQ;
    public static SoundEvent field_187715_dR;
    public static SoundEvent field_187872_fl;
    public static SoundEvent field_187876_fn;
    public static SoundEvent field_187878_fo;
    public static SoundEvent field_187884_fr;
    public static SoundEvent field_187886_fs;
    public static SoundEvent field_187888_ft;
    public static SoundEvent field_187797_fA;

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
            if (id == null || f.getType() != SoundEvent.class) continue;
            try {
                var name = new ResourceLocation(id);
                var event = new SoundEvent(name);
                event.setRegistryName(name);
                f.set(null, event);
            } catch (ReflectiveOperationException | RuntimeException e) {
                org.apache.logging.log4j.LogManager.getLogger("LegacyBridge").error("1.12.2 sound constant {} not set", f.getName(), e);
            }
        }
    }
    public static SoundEvent field_187698_i;
    public static SoundEvent field_187731_t;
    public static SoundEvent field_187604_bf;
    public static SoundEvent field_187635_cQ;
    public static SoundEvent field_187659_cY;
    public static SoundEvent field_187718_dS;
    public static SoundEvent field_187724_dU;
    public static SoundEvent field_187727_dV;
    public static SoundEvent field_187730_dW;
    public static SoundEvent field_187733_dX;
    public static SoundEvent field_187739_dZ;
    public static SoundEvent field_187597_B;
    public static SoundEvent field_187534_aX;
    public static SoundEvent field_187725_r;
    public static SoundEvent field_187630_M;
    public static SoundEvent field_187633_N;
    public static SoundEvent field_187544_ad;
    public static SoundEvent field_187769_eM;
    public static SoundEvent field_187837_fU;
    public static SoundEvent field_187839_fV;
    public static SoundEvent field_187710_m;
    public static SoundEvent field_187713_n;
    public static SoundEvent field_187716_o;
    public static SoundEvent field_187728_s;
    public static SoundEvent field_187740_w;
    public static SoundEvent field_187742_x;
    public static SoundEvent field_187743_y;
    public static SoundEvent field_187615_H;
    public static SoundEvent field_187540_ab;
    public static SoundEvent field_187542_ac;
    public static SoundEvent field_187550_ag;
    public static SoundEvent field_187572_ar;
    public static SoundEvent field_187511_aA;
    public static SoundEvent field_187514_aD;
    public static SoundEvent field_190021_aL;
    public static SoundEvent field_187523_aM;
    public static SoundEvent field_187524_aN;
    public static SoundEvent field_187598_bd;
    public static SoundEvent field_187649_bu;
    public static SoundEvent field_187543_bD;
    public static SoundEvent field_187557_bK;
    public static SoundEvent field_187596_cD;
    public static SoundEvent field_187599_cE;
    public static SoundEvent field_187602_cF;
    public static SoundEvent field_187605_cG;
    public static SoundEvent field_187662_cZ;
    public static SoundEvent field_187748_db;
    public static SoundEvent field_187676_dE;
    public static SoundEvent field_187679_dF;
    public static SoundEvent field_193807_ew;
    public static SoundEvent field_193808_ex;
    public static SoundEvent field_193809_ey;
    public static SoundEvent field_193810_ez;
    public static SoundEvent field_187682_dG;
    public static SoundEvent field_187685_dH;
    public static SoundEvent field_187688_dI;
    public static SoundEvent field_193785_eE;
    public static SoundEvent field_187802_ec;
    public static SoundEvent field_187767_eL;
    public static SoundEvent field_187793_eY;
    public static SoundEvent field_187795_eZ;
    public static SoundEvent field_187850_fa;
    public static SoundEvent field_187852_fb;
    public static SoundEvent field_187870_fk;
    public static SoundEvent field_187823_fN;
    public static SoundEvent field_187825_fO;
    public static SoundEvent field_187903_gc;
    public static SoundEvent field_187942_hp;
    public static SoundEvent field_187661_by;
    public static SoundEvent field_187697_dL;
    public static SoundEvent field_187665_Y;
    public static SoundEvent field_187666_Z;
    public static SoundEvent field_187620_cL;
    public static SoundEvent field_187623_cM;
    public static SoundEvent field_187626_cN;
    public static SoundEvent field_187632_cP;
    public static SoundEvent field_187629_cO;
    public static SoundEvent field_187674_a;
    public static SoundEvent field_187719_p;
    public static SoundEvent field_187722_q;
    public static SoundEvent field_187564_an;
    public static SoundEvent field_187566_ao;
    public static SoundEvent field_187655_bw;
    public static SoundEvent field_187541_bC;
    public static SoundEvent field_187549_bG;
    public static SoundEvent field_187561_bM;
    public static SoundEvent field_187735_cx;
    public static SoundEvent field_187738_cy;
    public static SoundEvent field_187741_cz;
    public static SoundEvent field_187589_cA;
    public static SoundEvent field_187591_cB;
    public static SoundEvent field_187593_cC;
    public static SoundEvent field_187706_dO;
    public static SoundEvent field_187709_dP;
    public static SoundEvent field_187763_eJ;
    public static SoundEvent field_187765_eK;
    public static SoundEvent field_187882_fq;
    public static SoundEvent field_187902_gb;
    public static SoundEvent field_187881_gQ;
    public static SoundEvent field_187874_fm;
    public static SoundEvent field_187880_fp;
    public static SoundEvent field_187896_fx;
    public static SoundEvent field_187898_fy;
    public static SoundEvent field_187900_fz;
    public static SoundEvent field_189110_fE;
    public static SoundEvent field_187700_dM;
    public static SoundEvent field_187703_dN;
    public static SoundEvent field_187816_ej;
    public static SoundEvent field_187854_fc;
    public static SoundEvent field_187856_fd;
    public static SoundEvent field_187864_fh;
    public static SoundEvent field_187868_fj;
    public static SoundEvent field_187692_g;
    public static SoundEvent field_187606_E;
    public static SoundEvent field_187528_aR;
    public static SoundEvent field_187533_aW;
    public static SoundEvent field_187547_bF;
    public static SoundEvent field_189105_bM;
    public static SoundEvent field_191255_dF;
    public static SoundEvent field_187936_hj;
    public static SoundEvent field_187754_de = new SoundEvent(new ResourceLocation("minecraft", "entity.lightning_bolt.thunder")); // ENTITY_LIGHTNING_THUNDER
}
