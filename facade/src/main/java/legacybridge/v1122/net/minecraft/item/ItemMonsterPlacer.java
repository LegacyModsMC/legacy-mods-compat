package legacybridge.v1122.net.minecraft.item;

/**
 * 1.12.2's one spawn egg item: which mob is in its NBT (EntityTag.id), its two colours come from the mob's registration.
 * The bridge registers it as legacybridge:spawn_egg and it holds the old mods' mobs; vanilla's have today's own eggs.
 * shortcut: used on blocks only (no spawners, water surface or babies from an egg on a grown mob).
 */
@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class ItemMonsterPlacer extends legacybridge.v1122.net.minecraft.item.Item {
    public ItemMonsterPlacer() { func_77627_a(true); func_77655_b("monsterPlacer"); func_77637_a(legacybridge.v1122.net.minecraft.creativetab.CreativeTabs.field_78026_f); }

    /** applyEntityIdToItemStack */
    public static void func_185078_a(legacybridge.v1122.net.minecraft.item.ItemStack stack, legacybridge.v1122.net.minecraft.util.ResourceLocation id) {
        var tag = stack.func_77942_o() ? stack.func_77978_p() : new legacybridge.v1122.net.minecraft.nbt.NBTTagCompound();
        var entity = new legacybridge.v1122.net.minecraft.nbt.NBTTagCompound();
        entity.func_74778_a("id", id.toString());
        tag.func_74782_a("EntityTag", entity);
        stack.func_77982_d(tag);
    }

    /** getNamedIdFrom: null for an egg of nothing */
    public static legacybridge.v1122.net.minecraft.util.ResourceLocation func_190908_h(legacybridge.v1122.net.minecraft.item.ItemStack stack) {
        var tag = stack.func_77978_p();
        if (tag == null || !tag.func_150297_b("EntityTag", 10)) return null;
        String id = tag.func_74775_l("EntityTag").func_74779_i("id");
        return id.isEmpty() ? null : new legacybridge.v1122.net.minecraft.util.ResourceLocation(id);
    }

    /** The egg of a mob, empty if its mod gave it no colours. */
    public static legacybridge.v1122.net.minecraft.item.ItemStack legacyBridgeEgg(legacybridge.v1122.net.minecraft.util.ResourceLocation id) {
        var item = legacybridge.v1122.net.minecraft.init.Items.field_151063_bx;
        if (id == null || !(item instanceof ItemMonsterPlacer) || registration(id) == null || registration(id).egg() == null) return legacybridge.v1122.net.minecraft.item.ItemStack.field_190927_a;
        var stack = new legacybridge.v1122.net.minecraft.item.ItemStack(item);
        func_185078_a(stack, id);
        return stack;
    }

    private static legacybridge.v1122.net.minecraftforge.fml.common.registry.EntityRegistry.Registration registration(legacybridge.v1122.net.minecraft.util.ResourceLocation id) {
        for (var r : legacybridge.v1122.net.minecraftforge.fml.common.registry.EntityRegistry.legacyBridgeRegistered()) if (r.id().equals(id)) return r;
        return null;
    }

    /** The colour of the shell (0) or the spots (1). */
    public int legacyBridgeColour(legacybridge.v1122.net.minecraft.item.ItemStack stack, int layer) {
        var id = func_190908_h(stack);
        var r = id == null ? null : registration(id);
        return r == null || r.egg() == null ? -1 : r.egg()[layer & 1];
    }

    /** getItemStackDisplayName */
    @Override public String func_77653_i(legacybridge.v1122.net.minecraft.item.ItemStack stack) {
        var id = func_190908_h(stack);
        var r = id == null ? null : registration(id);
        if (r == null) return "Spawn Egg";
        String key = "entity." + r.name() + ".name", name = legacybridge.v1122.net.minecraft.util.text.translation.I18n.func_74838_a(key);
        return "Spawn " + (name.equals(key) ? r.name().substring(r.name().indexOf(':') + 1) : name);
    }

    /** getSubItems: an egg for each mob that has one */
    @Override public void func_150895_a(legacybridge.v1122.net.minecraft.creativetab.CreativeTabs tab, legacybridge.v1122.net.minecraft.util.NonNullList items) {
        if (!func_194125_a(tab)) return;
        for (var r : legacybridge.v1122.net.minecraftforge.fml.common.registry.EntityRegistry.legacyBridgeRegistered()) if (r.egg() != null) items.add(legacyBridgeEgg(r.id()));
    }

    /** onItemUse: the mob appears against the clicked side */
    @Override public legacybridge.v1122.net.minecraft.util.EnumActionResult func_180614_a(legacybridge.v1122.net.minecraft.entity.player.EntityPlayer player, legacybridge.v1122.net.minecraft.world.World world, legacybridge.v1122.net.minecraft.util.math.BlockPos pos, legacybridge.v1122.net.minecraft.util.EnumHand hand, legacybridge.v1122.net.minecraft.util.EnumFacing side, float x, float y, float z) {
        if (world.field_72995_K) return legacybridge.v1122.net.minecraft.util.EnumActionResult.SUCCESS;
        var stack = player.func_184586_b(hand);
        var at = pos.func_177972_a(side);
        if (!player.func_175151_a(at, side, stack)) return legacybridge.v1122.net.minecraft.util.EnumActionResult.FAIL; // canPlayerEdit
        var made = func_77840_a(world, func_190908_h(stack), at.func_177958_n() + 0.5, at.func_177956_o(), at.func_177952_p() + 0.5);
        if (made == null) return legacybridge.v1122.net.minecraft.util.EnumActionResult.FAIL;
        if (made instanceof legacybridge.v1122.net.minecraft.entity.EntityLivingBase && stack.func_82837_s()) made.func_96094_a(stack.func_82833_r()); // a renamed egg names the mob
        if (!player.field_71075_bZ.field_75098_d) stack.func_190918_g(1);
        return legacybridge.v1122.net.minecraft.util.EnumActionResult.SUCCESS;
    }

    /** spawnCreature: null if there is no such mob or the world refused it */
    public static legacybridge.v1122.net.minecraft.entity.Entity func_77840_a(legacybridge.v1122.net.minecraft.world.World world, legacybridge.v1122.net.minecraft.util.ResourceLocation id, double x, double y, double z) {
        var made = id == null ? null : legacybridge.v1122.net.minecraft.entity.EntityList.func_188429_b(id, world);
        if (!(made instanceof legacybridge.v1122.net.minecraft.entity.EntityLiving mob)) return made;
        mob.func_70012_b(x, y, z, world.field_73012_v.nextFloat() * 360F, 0F);
        mob.field_70759_as = mob.field_70177_z; mob.field_70761_aq = mob.field_70177_z; // head and body the same way
        mob.func_180482_a(world.func_175649_E(new legacybridge.v1122.net.minecraft.util.math.BlockPos(mob)), null); // onInitialSpawn
        if (!world.func_72838_d(mob)) return null;
        mob.func_70642_aH(); // playLivingSound
        return mob;
    }
}
