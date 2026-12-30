// GENERATED STUB by tools/stubgen from the 1.12.2 API surface used by the target mods.
// Edit freely: stubgen never overwrites an existing file. Unimplemented members call Stub.hit(...).
package legacybridge.v1122.net.minecraft.entity.player;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public abstract class EntityPlayer extends legacybridge.v1122.net.minecraft.entity.EntityLivingBase {
    public legacybridge.v1122.net.minecraft.entity.player.InventoryPlayer field_71071_by;
    public legacybridge.v1122.net.minecraft.inventory.Container field_71069_bz;
    public legacybridge.v1122.net.minecraft.inventory.Container field_71070_bA;
    public legacybridge.v1122.net.minecraft.entity.player.PlayerCapabilities field_71075_bZ;
    public void func_71053_j() {
        legacybridge.facade.Stub.hit("EntityPlayer.func_71053_j()V");
    }
    /** dropItem(stack, unused) */
    public legacybridge.v1122.net.minecraft.entity.item.EntityItem func_71019_a(legacybridge.v1122.net.minecraft.item.ItemStack stack, boolean unused) { return func_146097_a(stack, false, false); }
    /** canHarvestBlock, as 1.12.2's InventoryPlayer: no tool needed, else the main-hand stack must harvest it. shortcut: Forge's PlayerEvent.HarvestCheck isn't posted; add when a mod listens to it. */
    public boolean func_184823_b(legacybridge.v1122.net.minecraft.block.state.IBlockState state) {
        if (state.func_185904_a().func_76229_l()) return true;
        var held = func_184586_b(legacybridge.v1122.net.minecraft.util.EnumHand.MAIN_HAND);
        return held != null && held.func_150998_b(state);
    }
    public com.mojang.authlib.GameProfile func_146103_bH() {
        legacybridge.facade.Stub.hit("EntityPlayer.func_146103_bH()Lcom/mojang/authlib/GameProfile;");
        return null;
    }
    public void func_71064_a(legacybridge.v1122.net.minecraft.stats.StatBase p0, int p1) {} // addStat with an amount. shortcut: legacy stats are not kept
    /** addExhaustion: the real player's hunger (BridgedPlayer); a mod's fake player has none */
    public void func_71020_j(float exhaustion) {}
    private legacybridge.v1122.net.minecraft.util.FoodStats legacyBridgeFood;
    /** getFoodStats: the modern player's food, through the legacy player's id */
    public legacybridge.v1122.net.minecraft.util.FoodStats func_71024_bL() {
        if (legacyBridgeFood == null) legacyBridgeFood = new legacybridge.v1122.net.minecraft.util.FoodStats(this instanceof legacybridge.facade.world.BridgedPlayer bp ? bp.legacyBridgeId() : null);
        return legacyBridgeFood;
    }
    /** canPlayerEdit. shortcut: always (no adventure mode or spawn protection for legacy code) */
    public boolean func_175151_a(legacybridge.v1122.net.minecraft.util.math.BlockPos p0, legacybridge.v1122.net.minecraft.util.EnumFacing p1, legacybridge.v1122.net.minecraft.item.ItemStack p2) { return true; }
    /** Forge's getDisplayNameString: the player's name */
    public java.lang.String getDisplayNameString() { return func_70005_c_(); }
    /** getName */
    public java.lang.String func_70005_c_() { return func_146103_bH() == null ? "" : func_146103_bH().name(); }
    /** getItemStackFromSlot: hands and armour from the player's inventory */
    public legacybridge.v1122.net.minecraft.item.ItemStack func_184582_a(legacybridge.v1122.net.minecraft.inventory.EntityEquipmentSlot slot) {
        if (field_71071_by == null || slot == null) return legacybridge.v1122.net.minecraft.item.ItemStack.field_190927_a;
        return switch (slot) {
            case MAINHAND -> func_184586_b(legacybridge.v1122.net.minecraft.util.EnumHand.MAIN_HAND);
            case OFFHAND -> func_184586_b(legacybridge.v1122.net.minecraft.util.EnumHand.OFF_HAND);
            default -> (legacybridge.v1122.net.minecraft.item.ItemStack) field_71071_by.field_70460_b.get(slot.func_188454_b());
        };
    }
    /** setItemStackToSlot */
    public void func_184201_a(legacybridge.v1122.net.minecraft.inventory.EntityEquipmentSlot slot, legacybridge.v1122.net.minecraft.item.ItemStack stack) {
        if (field_71071_by == null || slot == null) return;
        if (stack == null) stack = legacybridge.v1122.net.minecraft.item.ItemStack.field_190927_a;
        switch (slot) {
            case MAINHAND -> func_184611_a(legacybridge.v1122.net.minecraft.util.EnumHand.MAIN_HAND, stack);
            case OFFHAND -> func_184611_a(legacybridge.v1122.net.minecraft.util.EnumHand.OFF_HAND, stack);
            default -> field_71071_by.field_70460_b.set(slot.func_188454_b(), stack);
        }
    }
    /** getHeldEquipment */
    public java.lang.Iterable func_184214_aD() { return java.util.Arrays.asList(func_184586_b(legacybridge.v1122.net.minecraft.util.EnumHand.MAIN_HAND), func_184586_b(legacybridge.v1122.net.minecraft.util.EnumHand.OFF_HAND)); }
    /** isCreative */
    public boolean func_184812_l_() { return field_71075_bZ != null && field_71075_bZ.field_75098_d; }
    /** getDisplayName */
    public legacybridge.v1122.net.minecraft.util.text.ITextComponent func_145748_c_() { return new legacybridge.v1122.net.minecraft.util.text.TextComponentString(func_70005_c_()); }
    /** getEyeHeight: the modern player's (BridgedPlayer: 1.62, as 1.12.2) */
    public float func_70047_e() { return super.func_70047_e(); }
    /** openGui: recorded for Tier 3, which opens the mod's IGuiHandler window after the click (D17). */
    public void openGui(java.lang.Object mod, int id, legacybridge.v1122.net.minecraft.world.World world, int x, int y, int z) {
        legacyBridgeGui = new Object[] {mod, id, world, x, y, z};
        if (legacyBridgeOpenNow != null) legacyBridgeOpenNow.accept(this); // 1.12.2 opened the window here: callers use openContainer right after (Tinkers' syncOnOpen)
    }
    /** Set by the backend: opens the window of the pending openGui request at once. */
    public static java.util.function.Consumer<EntityPlayer> legacyBridgeOpenNow;
    /** The container the backend last opened as a window for this player (so a later check does not open it twice). */
    public Object legacyBridgeShown;
    /** What the held, off hand and armour stacks were last copied from (LegacyMenus.worn). */
    public final Object[] legacyBridgeWorn = new Object[6];
    /** The last openGui request {mod, id, world, x, y, z}, or null; Tier 3 takes and clears it. */
    public Object[] legacyBridgeGui;
    private legacybridge.v1122.net.minecraftforge.items.IItemHandler legacyBridgeMainInv;
    /** Forge 1.12.2 gave every player an item handler over the main inventory and hotbar (PlayerMainInvWrapper): ProjectE's fuel and bag code asks for it. */
    @Override public java.lang.Object getCapability(legacybridge.v1122.net.minecraftforge.common.capabilities.Capability cap, legacybridge.v1122.net.minecraft.util.EnumFacing side) {
        if (cap == legacybridge.v1122.net.minecraftforge.items.CapabilityItemHandler.ITEM_HANDLER_CAPABILITY && field_71071_by != null) {
            if (legacyBridgeMainInv == null) legacyBridgeMainInv = new legacybridge.v1122.net.minecraftforge.items.wrapper.InvWrapper(field_71071_by) { @Override public int getSlots() { return 36; } };
            return legacyBridgeMainInv;
        }
        return super.getCapability(cap, side);
    }
    protected EntityPlayer() {}
    /** getYOffset: a seated player sits this far below the seat */
    @Override public double func_70033_W() { return -0.35D; }
    /** isUser: whether this is the player of this game's own client (only EntityPlayerSP) */
    public boolean func_175144_cb() { return false; }
    /** dropItem: from the eyes, the way the player looks (1.12.2: speed 0.3, pickup delay 40), or thrown around at random (a death); traceItem: remembers who threw it */
    public legacybridge.v1122.net.minecraft.entity.item.EntityItem func_146097_a(legacybridge.v1122.net.minecraft.item.ItemStack stack, boolean dropAround, boolean traceItem) {
        if (stack == null || stack.func_190926_b() || field_70170_p == null || field_70170_p.field_72995_K) return null;
        var item = new legacybridge.v1122.net.minecraft.entity.item.EntityItem(field_70170_p, field_70165_t, field_70163_u + func_70047_e() - 0.3, field_70161_v, stack);
        item.func_174867_a(40);
        if (traceItem) item.func_145799_b(func_70005_c_());
        if (dropAround) {
            float speed = field_70146_Z.nextFloat() * 0.5F, dir = field_70146_Z.nextFloat() * (float) (Math.PI * 2);
            item.field_70159_w = -Math.sin(dir) * speed;
            item.field_70179_y = Math.cos(dir) * speed;
            item.field_70181_x = 0.2;
        } else {
            float yaw = field_70177_z * 0.017453292F, pitch = field_70125_A * 0.017453292F;
            item.field_70159_w = -Math.sin(yaw) * Math.cos(pitch) * 0.3;
            item.field_70179_y = Math.cos(yaw) * Math.cos(pitch) * 0.3;
            item.field_70181_x = -Math.sin(pitch) * 0.3 + 0.1;
        }
        field_70170_p.func_72838_d(item);
        return item;
    }
    public legacybridge.v1122.net.minecraft.util.EnumActionResult func_190775_a(legacybridge.v1122.net.minecraft.entity.Entity p0, legacybridge.v1122.net.minecraft.util.EnumHand p1) {
        legacybridge.facade.Stub.hit("EntityPlayer.func_190775_a(Lnet/minecraft/entity/Entity;Lnet/minecraft/util/EnumHand;)Lnet/minecraft/util/EnumActionResult;");
        return null;
    }
    /** sendStatusMessage */
    public void func_146105_b(legacybridge.v1122.net.minecraft.util.text.ITextComponent text, boolean actionBar) { legacybridge.facade.backend.Backend.Holder.get().chat(func_110124_au(), text.func_150260_c(), actionBar); }
    // shortcut: statistics are not recorded; bridge to the modern stats if a mod reads them
    public void func_71029_a(legacybridge.v1122.net.minecraft.stats.StatBase p0) { }
    public boolean func_175140_cp() {
        legacybridge.facade.Stub.hit("EntityPlayer.func_175140_cp()Z");
        return false;
    }

    // 1.12.2: a player's hands are its inventory's selected slot and off-hand slot (mods read either)
    /** getHeldItem */
    @Override public legacybridge.v1122.net.minecraft.item.ItemStack func_184586_b(legacybridge.v1122.net.minecraft.util.EnumHand hand) {
        if (field_71071_by == null) return super.func_184586_b(hand);
        return hand == legacybridge.v1122.net.minecraft.util.EnumHand.OFF_HAND ? (legacybridge.v1122.net.minecraft.item.ItemStack) field_71071_by.field_184439_c.get(0) : field_71071_by.func_70448_g();
    }
    /** setHeldItem */
    @Override public void func_184611_a(legacybridge.v1122.net.minecraft.util.EnumHand hand, legacybridge.v1122.net.minecraft.item.ItemStack stack) {
        if (field_71071_by == null) { super.func_184611_a(hand, stack); return; }
        if (stack == null) stack = legacybridge.v1122.net.minecraft.item.ItemStack.field_190927_a;
        if (hand == legacybridge.v1122.net.minecraft.util.EnumHand.OFF_HAND) field_71071_by.field_184439_c.set(0, stack);
        else if (field_71071_by.field_70461_c >= 0 && field_71071_by.field_70461_c < 9) field_71071_by.field_70462_a.set(field_71071_by.field_70461_c, stack);
    }
    /** getHeldItemOffhand */
    @Override public legacybridge.v1122.net.minecraft.item.ItemStack func_184592_cb() { return func_184586_b(legacybridge.v1122.net.minecraft.util.EnumHand.OFF_HAND); }
    /** canEat: hungry, or allowed anyway, or in creative */
    public boolean func_71043_e(boolean ignoreHunger) { return (ignoreHunger || func_71024_bL().func_75121_c()) && !(field_71075_bZ != null && field_71075_bZ.field_75102_a); }
    // ---- added by tools/stubgen --merge
    public int field_71068_ca;
    public float getDigSpeed(legacybridge.v1122.net.minecraft.block.state.IBlockState p0, legacybridge.v1122.net.minecraft.util.math.BlockPos p1) {
        // the main-hand item's digging speed. shortcut: no Efficiency, Haste, water or in-air slow-down; add when a mod's mining depends on them
        var held = func_184586_b(legacybridge.v1122.net.minecraft.util.EnumHand.MAIN_HAND);
        return held == null || held.func_190926_b() ? 1.0F : held.func_77973_b().func_150893_a(held, p0);
    }
    /** canAttackPlayer. shortcut: scoreboard teams aren't asked */
    public boolean func_96122_a(legacybridge.v1122.net.minecraft.entity.player.EntityPlayer p0) { return true; }
    /** displayGUIChest: vanilla's chest window over the inventory. A client waits for the server's, as openGui */
    public void func_71007_a(legacybridge.v1122.net.minecraft.inventory.IInventory inv) {
        if (field_70170_p != null && field_70170_p.field_72995_K) return;
        field_71070_bA = inv instanceof legacybridge.v1122.net.minecraft.tileentity.TileEntityHopper ? new legacybridge.v1122.net.minecraft.inventory.ContainerHopper(field_71071_by, inv, this)
                : new legacybridge.v1122.net.minecraft.inventory.ContainerChest(field_71071_by, inv, this);
        legacyBridgeGui = null;
        if (legacyBridgeOpenNow != null) legacyBridgeOpenNow.accept(this);
    }
    /** openGuiHorseInventory. shortcut: a chest window's full rows of 9; no mod can make an AbstractHorse here, give it the horse's window when one can */
    public void func_184826_a(legacybridge.v1122.net.minecraft.entity.passive.AbstractHorse horse, legacybridge.v1122.net.minecraft.inventory.IInventory inv) { func_71007_a(inv); }
    /**
     * What 1.12.2 did with the hand after an item's onItemRightClick: the result goes there only if it is another stack or this one changed
     * (an item that put something else in the hand and returned its old stack keeps both apart), and creative gets this stack's count and wear back.
     */
    public void legacyBridgeUsed(legacybridge.v1122.net.minecraft.util.EnumHand hand, legacybridge.v1122.net.minecraft.item.ItemStack stack, int count, int meta, legacybridge.v1122.net.minecraft.item.ItemStack out, boolean failed) {
        if (out == null) return;
        boolean overTime = !out.func_190926_b() && out.func_77988_m() > 0;
        if (out == stack && out.func_190916_E() == count && !overTime && out.func_77960_j() == meta) return;
        if (failed && overTime && !func_184587_cr()) return;
        func_184611_a(hand, out);
        if (func_184812_l_() && out != legacybridge.v1122.net.minecraft.item.ItemStack.field_190927_a) {
            out.func_190920_e(count);
            if (out.func_77984_f()) out.func_77964_b(meta);
        }
        if (out.func_190926_b()) func_184611_a(hand, legacybridge.v1122.net.minecraft.item.ItemStack.field_190927_a);
    }
    public void func_71009_b(legacybridge.v1122.net.minecraft.entity.Entity p0) {
        legacybridge.facade.Stub.hit("EntityPlayer.func_71009_b(Lnet/minecraft/entity/Entity;)V");
    }
    public void func_71047_c(legacybridge.v1122.net.minecraft.entity.Entity p0) {
        legacybridge.facade.Stub.hit("EntityPlayer.func_71047_c(Lnet/minecraft/entity/Entity;)V");
    }
    public void func_184810_cG() {
        legacybridge.facade.Stub.hit("EntityPlayer.func_184810_cG()V");
    }
    /** onEnchant: takes the levels */
    public void func_192024_a(legacybridge.v1122.net.minecraft.item.ItemStack p0, int p1) { func_82242_a(-p1); }
    /** getAbsorptionAmount (BridgedPlayer: the real player's) */
    public float func_110139_bj() { return super.func_110139_bj(); }
    /** getPrimaryHand. shortcut: always right; ask the modern player when a left-handed one looks wrong */
    public legacybridge.v1122.net.minecraft.util.EnumHandSide func_184591_cq() { return legacybridge.v1122.net.minecraft.util.EnumHandSide.RIGHT; }
    /** getCooledAttackStrength (BridgedPlayer: the real player's) */
    public float func_184825_o(float p0) { return 1F; }
    /** resetCooldown (BridgedPlayer: the real player's) */
    public void func_184821_cY() {}
    private final legacybridge.v1122.net.minecraft.util.CooldownTracker legacyBridgeCooldowns = new legacybridge.v1122.net.minecraft.util.CooldownTracker();
    /** getCooldownTracker */
    public legacybridge.v1122.net.minecraft.util.CooldownTracker func_184811_cZ() { return legacyBridgeCooldowns; }
    /** Set by Tier 3 from the modern player's game mode. */
    public boolean legacyBridgeSpectator;
    /** isSpectator (abstract in 1.12.2) */
    public boolean func_175149_v() { return legacyBridgeSpectator; }
    // ---- added by tools/stubgen --merge
    public int field_71067_cb;
    public float field_71106_cc;
    /** xpBarCap: the points from this level to the next */
    public int func_71050_bK() {
        int l = field_71068_ca;
        return l >= 30 ? 112 + (l - 30) * 9 : l >= 15 ? 37 + (l - 15) * 5 : 7 + l * 2;
    }
    private static final legacybridge.v1122.net.minecraft.scoreboard.Scoreboard SCOREBOARD = new legacybridge.v1122.net.minecraft.scoreboard.Scoreboard();
    /** getWorldScoreboard */
    public legacybridge.v1122.net.minecraft.scoreboard.Scoreboard func_96123_co() { return SCOREBOARD; }
    /** Forge */
    public float getDefaultEyeHeight() { return 1.62F; }
    // ---- added by tools/stubgen --merge
    public void func_192021_a(java.util.List p0) {
        legacybridge.facade.Stub.hit("EntityPlayer.func_192021_a(Ljava/util/List;)V");
    }
    /** addExperience (points): as addExhaustion */
    public void func_71023_q(int points) {}
    /** getTeam. shortcut: scoreboard teams aren't asked (canAttackPlayer) */
    public legacybridge.v1122.net.minecraft.scoreboard.Team func_96124_cp() { return null; }
    /** getUUID: the profile's, else the offline one */
    public static java.util.UUID func_146094_a(com.mojang.authlib.GameProfile p0) { return legacybridge.facade.Compat.gameProfileId(p0) != null ? p0.id() : java.util.UUID.nameUUIDFromBytes(("OfflinePlayer:" + p0.name()).getBytes(java.nio.charset.StandardCharsets.UTF_8)); }
    // ---- added by tools/stubgen --merge
    public int field_71090_bL;
    /** getArmorVisibility: the part of the armour slots in use */
    public float func_82243_bO() {
        int n = 0;
        if (field_71071_by != null) for (Object s : field_71071_by.field_70460_b) if (s instanceof legacybridge.v1122.net.minecraft.item.ItemStack i && !i.func_190926_b()) n++;
        return n / 4F;
    }
    /** addExperienceLevel (negative takes them): as addExhaustion */
    public void func_82242_a(int levels) {}
    /** setAbsorptionAmount */
    public void func_110149_m(float p0) { super.func_110149_m(p0); }
    public boolean func_189808_dh() {
        legacybridge.facade.Stub.hit("EntityPlayer.func_189808_dh()Z");
        return false;
    }
    // ---- added by tools/stubgen --merge
    /** isPlayerSleeping */
    public boolean func_70608_bn() { return legacybridge.facade.backend.Backend.Holder.get().sleepTimer(this) >= 0; }
    // ---- added by tools/stubgen --merge
    /** Forge 1.12.2's reach attribute (the Aether's tools extend it). shortcut: kept on the legacy player only; the modern block reach doesn't follow it */
    public static final legacybridge.v1122.net.minecraft.entity.ai.attributes.IAttribute REACH_DISTANCE = new legacybridge.v1122.net.minecraft.entity.ai.attributes.RangedAttribute(null, "generic.reachDistance", 5.0D, 0.0D, 1024.0D);
    public float field_71107_bF;
    public float field_71109_bG;
    public double field_71091_bM;
    public double field_71096_bN;
    public double field_71097_bO;
    public double field_71094_bP;
    public double field_71095_bQ;
    public double field_71085_bR;
    public legacybridge.v1122.net.minecraft.util.math.BlockPos field_71081_bT;
    /** getMaxInPortalTime: 80 ticks, 1 when invulnerable (creative) */
    public int func_82145_z() { return field_71075_bZ != null && field_71075_bZ.field_75102_a ? 1 : 80; }
    /** getPortalCooldown */
    public int func_82147_ab() { return 10; }
    public void func_71059_n(legacybridge.v1122.net.minecraft.entity.Entity p0) {
        if (p0 != null) legacybridge.facade.backend.Backend.Holder.get().playerAttack(this, p0);
    }
    /** trySleep, as Forge 1.12.2 (server side; the game's own sleeping does the lying down and the night skip). */
    public legacybridge.v1122.net.minecraft.entity.player.EntityPlayer.SleepResult func_180469_a(legacybridge.v1122.net.minecraft.util.math.BlockPos pos) {
        legacybridge.v1122.net.minecraft.world.World world = field_70170_p;
        if (world.field_72995_K) return SleepResult.OK;
        if (func_70608_bn() || !func_70089_S()) return SleepResult.OTHER_PROBLEM;
        if (!world.field_73011_w.func_76569_d()) return SleepResult.NOT_POSSIBLE_HERE;
        if (world.func_72935_r()) return SleepResult.NOT_POSSIBLE_NOW;
        var state = world.func_180495_p(pos);
        var foot = state.func_177230_c() instanceof legacybridge.v1122.net.minecraft.block.BlockBed
                ? pos.func_177972_a(((legacybridge.v1122.net.minecraft.util.EnumFacing) state.func_177229_b(legacybridge.v1122.net.minecraft.block.BlockHorizontal.field_185512_D)).func_176734_d()) : pos;
        if (!inBedRange(pos) && !inBedRange(foot)) return SleepResult.TOO_FAR_AWAY;
        if (!legacybridge.facade.backend.Backend.Holder.get().lieDown(this, pos.func_177958_n(), pos.func_177956_o(), pos.func_177952_p())) return SleepResult.NOT_SAFE;
        field_71081_bT = pos;
        return SleepResult.OK;
    }
    private boolean inBedRange(legacybridge.v1122.net.minecraft.util.math.BlockPos p) {
        return Math.abs(field_70165_t - p.func_177958_n() - 0.5) <= 3 && Math.abs(field_70163_u - p.func_177956_o()) <= 2 && Math.abs(field_70161_v - p.func_177952_p() - 0.5) <= 3;
    }
    /** getBedSpawnLocation: the bed if it is still there (or the point was forced) */
    public static legacybridge.v1122.net.minecraft.util.math.BlockPos func_180467_a(legacybridge.v1122.net.minecraft.world.World world, legacybridge.v1122.net.minecraft.util.math.BlockPos pos, boolean forced) {
        if (pos == null) return null;
        return forced || world.func_180495_p(pos).func_177230_c() instanceof legacybridge.v1122.net.minecraft.block.BlockBed ? pos : null;
    }
    /** isPlayerFullyAsleep */
    public boolean func_71026_bH() { return legacybridge.facade.backend.Backend.Holder.get().sleepTimer(this) >= 100; }
    public boolean func_70996_bM() {
        legacybridge.facade.Stub.hit("EntityPlayer.func_70996_bM()Z");
        return false;
    }
    /** addItemStackToInventory */
    public boolean func_191521_c(legacybridge.v1122.net.minecraft.item.ItemStack p0) { return field_71071_by != null && field_71071_by.func_70441_a(p0); }
    public boolean func_175148_a(legacybridge.v1122.net.minecraft.entity.player.EnumPlayerModelParts p0) {
        legacybridge.facade.Stub.hit("EntityPlayer.func_175148_a(Lnet/minecraft/entity/player/EnumPlayerModelParts;)Z");
        return false;
    }
    public float func_184817_da() {
        legacybridge.facade.Stub.hit("EntityPlayer.func_184817_da()F");
        return 0F;
    }
    public legacybridge.v1122.net.minecraft.util.math.BlockPos getBedLocation(int dimension) {
        int[] at = legacybridge.facade.backend.Backend.Holder.get().spawnPoint(this, dimension);
        return at == null ? null : new legacybridge.v1122.net.minecraft.util.math.BlockPos(at[0], at[1], at[2]);
    }
    public void setSpawnChunk(legacybridge.v1122.net.minecraft.util.math.BlockPos pos, boolean forced, int dimension) {
        if (pos != null) legacybridge.facade.backend.Backend.Holder.get().setSpawnPoint(this, dimension, pos.func_177958_n(), pos.func_177956_o(), pos.func_177952_p(), forced);
    }
    public enum SleepResult {
        OK, NOT_POSSIBLE_HERE, NOT_POSSIBLE_NOW, TOO_FAR_AWAY, OTHER_PROBLEM, NOT_SAFE;
    }
    /** getAIMoveSpeed: walking speed, 30% more while sprinting */
    @Override public float func_70689_ay() { return func_70051_ag() ? 0.13F : 0.1F; }
    // ---- added by tools/stubgen --merge
    public legacybridge.v1122.net.minecraft.entity.projectile.EntityFishHook field_71104_cf;
    // ---- added by tools/stubgen --merge
    public float field_71082_cx;
}
