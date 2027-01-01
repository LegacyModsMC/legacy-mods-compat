package legacybridge.backend;

import legacybridge.facade.backend.Backend;
import net.neoforged.neoforge.server.ServerLifecycleHooks;
import com.mojang.authlib.GameProfile;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import legacybridge.v1122.net.minecraft.block.state.IBlockState;
import legacybridge.v1122.net.minecraft.client.audio.ISound;
import legacybridge.v1122.net.minecraft.entity.Entity;
import legacybridge.v1122.net.minecraft.entity.player.EntityPlayer;
import legacybridge.v1122.net.minecraft.item.ItemStack;
import legacybridge.v1122.net.minecraft.util.EnumActionResult;
import legacybridge.v1122.net.minecraft.util.EnumHand;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundAnimatePacket;
import net.minecraft.network.protocol.game.ClientboundGameEventPacket;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.permissions.Permissions;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Leashable;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.loading.FMLEnvironment;

/** Tier 3 implementation of the facade's Backend for NeoForge / Minecraft 26.3. */
final class NeoForgeBackend implements Backend {
    /** The legacy window being drawn (client, D17): set by LegacyScreen. */
    static volatile Backend.GuiDraw guiDraw;

    @Override public Backend.GuiDraw guiDraw() { return guiDraw; }

    @Override public String blockLook(Object legacyState) {
        var s = (IBlockState) legacyState;
        return LegacyModelFixes.lookOf(s.func_177230_c(), s);
    }

    @Override public Entity changeDimension(Entity entity, int dimension, legacybridge.v1122.net.minecraftforge.common.util.ITeleporter teleporter) { return LegacyTeleport.change(entity, dimension, teleporter); }
    @Override public void moveEntity(Entity entity) { LegacyTeleport.move(entity); }
    @Override public void snapPlayer(Entity e) {
        if (!(LegacyTeleport.modern(e) instanceof ServerPlayer sp) || sp.connection == null) return;
        var to = new Vec3(e.field_70165_t, e.field_70163_u, e.field_70161_v);
        if (LegacyPlayerTick.fromClient && !(Double.isFinite(to.x) && Double.isFinite(to.y) && Double.isFinite(to.z) && Float.isFinite(e.field_70177_z) && Float.isFinite(e.field_70125_A)
                && LegacyPortalTravellerView.portalNear(sp.level(), sp.position(), 16) && LegacyPortalTravellerView.portalNear(sp.level(), to, 8))) { // 16: a falling player is ahead of what the server knows
            LegacyBridgeMod.LOG.warn("{} asked to be moved from {} to {} with no portal there: refused", sp.getName().getString(), sp.position(), to);
            sp.connection.teleport(sp.getX(), sp.getY(), sp.getZ(), sp.getYRot(), sp.getXRot());
            return;
        }
        sp.snapTo(e.field_70165_t, e.field_70163_u, e.field_70161_v, e.field_70177_z, e.field_70125_A);
        sp.connection.resetPosition(); // or the client's next move from there counts as "moved too quickly"
    }
    @Override public void portalPlayerExit(EntityPlayer p, int nx, int ny, int nz, double plane) {
        LegacyPortalTravellerView.Client.exit(p, nx, ny, nz, plane);
    }

    @Override public java.nio.file.Path saveRoot() {
        var server = ServerLifecycleHooks.getCurrentServer();
        return server == null ? null : server.getWorldPath(net.minecraft.world.level.storage.LevelResource.ROOT).normalize();
    }

    @Override public Object serverWorld(int dimension) {
        var server = ServerLifecycleHooks.getCurrentServer();
        if (server == null) return null;
        for (var level : server.getAllLevels()) {
            var w = LegacyWorlds.get(level);
            if (w.field_73011_w.getDimension() == dimension) return w;
        }
        return null;
    }
    @Override public void loadDimension(int dimension) { LegacyDimensions.level(dimension); }

    @Override public void jeiRecipeTransfer(legacybridge.v1122.mezz.jei.network.packets.PacketRecipeTransfer packet) {
        if (isPhysicalClient()) LegacyNetwork.Client.sendToServer(LegacyNetwork.JEI_TRANSFER, LegacyNetwork.encode(packet));
    }

    @Override public ItemStack[] vanillaCraft(ItemStack[] grid, int width, int height) {
        var server = ServerLifecycleHooks.getCurrentServer();
        if (server == null || !server.isSameThread() || width * height != grid.length) return null;
        var items = new ArrayList<net.minecraft.world.item.ItemStack>();
        for (var l : grid) items.add(l == null || l.func_190926_b() ? net.minecraft.world.item.ItemStack.EMPTY : LegacyStacks.toModern(l));
        if (items.stream().allMatch(net.minecraft.world.item.ItemStack::isEmpty)) return null;
        var input = net.minecraft.world.item.crafting.CraftingInput.of(width, height, items);
        var level = server.overworld();
        var found = server.getRecipeManager().getRecipeFor(net.minecraft.world.item.crafting.RecipeType.CRAFTING, input, level);
        if (found.isEmpty()) return null;
        var recipe = found.get().value();
        var result = LegacyStacks.toLegacy(recipe.assemble(input));
        if (result == null || result.func_190926_b()) return null;
        var remaining = recipe.getRemainingItems(input);
        var out = new ItemStack[grid.length + 1];
        out[0] = result;
        // CraftingInput.of keeps the whole grid, so remaining items line up with the legacy slots
        for (int i = 0; i < grid.length; i++) {
            var r = i < remaining.size() ? LegacyStacks.toLegacy(remaining.get(i)) : null;
            out[i + 1] = r == null ? ItemStack.field_190927_a : r;
        }
        return out;
    }

    /** Recipe ingredients that were another item in 1.12.2 (its black dye was the ink sac). Recipes only: as a real stack the swap would turn a player's item into another. */
    private static final Map<net.minecraft.world.item.Item, net.minecraft.world.item.Item> OLD_INGREDIENT = Map.of(
            Items.DYE.black(), Items.INK_SAC, Items.DYE.brown(), Items.COCOA_BEANS,
            Items.DYE.blue(), Items.LAPIS_LAZULI, Items.DYE.white(), Items.BONE_MEAL,
            Items.PUMPKIN, Items.CARVED_PUMPKIN);

    @Override public List<legacybridge.v1122.net.minecraft.item.crafting.IRecipe> vanillaRecipes() {
        var server = ServerLifecycleHooks.getCurrentServer();
        var out = new ArrayList<legacybridge.v1122.net.minecraft.item.crafting.IRecipe>();
        if (server == null) return out;
        var empty = net.minecraft.world.item.crafting.CraftingInput.of(1, 1, List.of(net.minecraft.world.item.ItemStack.EMPTY));
        for (var holder : server.getRecipeManager().getRecipes()) {
            if (holder.id().identifier().getNamespace().equals("legacybridge")) continue; // the mods' own recipes are in the registry already
            var recipe = holder.value();
            if (!(recipe instanceof net.minecraft.world.item.crafting.ShapedRecipe) && !(recipe instanceof net.minecraft.world.item.crafting.ShapelessRecipe)) continue;
            var result = LegacyStacks.toLegacy(((net.minecraft.world.item.crafting.CraftingRecipe) recipe).assemble(empty));
            if (result == null || result.func_190926_b()) continue; // newer than 1.12.2
            var ingredients = legacybridge.v1122.net.minecraft.util.NonNullList.<legacybridge.v1122.net.minecraft.item.crafting.Ingredient>func_191196_a();
            boolean ok = true;
            for (var ing : recipe.placementInfo().ingredients()) {
                var alternatives = ing.items().map(h -> LegacyStacks.toLegacy(new net.minecraft.world.item.ItemStack(OLD_INGREDIENT.getOrDefault(h.value(), h.value())))).filter(l -> l != null && !l.func_190926_b()).toArray(ItemStack[]::new);
                if (alternatives.length == 0) { ok = false; break; } // needs something newer than 1.12.2
                ingredients.add(legacybridge.v1122.net.minecraft.item.crafting.Ingredient.func_193369_a(alternatives));
            }
            if (ok && !ingredients.isEmpty()) out.add(new legacybridge.v1122.net.minecraft.item.crafting.ShapelessRecipes("", result, ingredients));
        }
        return out;
    }

    @Override public boolean modernModLoaded(String id) { return net.neoforged.fml.ModList.get() != null ? net.neoforged.fml.ModList.get().isLoaded(id) : net.neoforged.fml.loading.FMLLoader.getCurrent().getLoadingModList().getModFileById(id) != null; }
    @Override public void uploadTexture(String name, int width, int height, int[] argb) { if (isPhysicalClient()) LegacyGuiDraw.Textures.upload(name, width, height, argb); }
    @Override public void paintAtlas(int[][] levels, int width, int height, int x, int y) { if (isPhysicalClient()) LegacyGuiDraw.Textures.paintAtlas(levels, width, height, x, y); }
    @Override public void showClientScreen(Object screen) { if (isPhysicalClient()) LegacyPlainScreen.show((legacybridge.v1122.net.minecraft.client.gui.GuiScreen) screen); }
    @Override public int clientPermissionLevel() {
        if (!isPhysicalClient()) return 0;
        var player = net.minecraft.client.Minecraft.getInstance().player;
        if (player == null) return 0;
        var p = player.permissions();
        return p.hasPermission(Permissions.COMMANDS_OWNER) ? 4 : p.hasPermission(Permissions.COMMANDS_ADMIN) ? 3
                : p.hasPermission(Permissions.COMMANDS_GAMEMASTER) ? 2 : p.hasPermission(Permissions.COMMANDS_MODERATOR) ? 1 : 0;
    }
    @Override public void closeClientScreen() { if (isPhysicalClient()) LegacyScreen.Close.now(); }
    @Override public void drawPlayer(int x, int y, int scale, float mouseX, float mouseY) { if (isPhysicalClient()) LegacyClientEvents.drawPlayer(x, y, scale, mouseX, mouseY); }
    @Override public void openInventoryScreen() { if (isPhysicalClient()) LegacyClientEvents.openInventory(); }
    @Override public void releaseTexture(String name) { if (isPhysicalClient()) LegacyGuiDraw.Textures.release(name); }

    @Override public void particle(String type, double x, double y, double z, double dx, double dy, double dz, int[] args) {
        if (isPhysicalClient()) LegacyParticles.Client.add(type, x, y, z, dx, dy, dz, args);
    }

    @Override public void legacyParticle(legacybridge.v1122.net.minecraft.client.particle.Particle particle) {
        if (isPhysicalClient()) LegacyParticles.Client.add(particle);
    }

    @Override public void registerCommand(Object legacyCommand) { LegacyCommands.register((legacybridge.v1122.net.minecraft.command.ICommand) legacyCommand); }

    @Override public Object customBlockModel(String look) {
        return isPhysicalClient() && look.startsWith(LegacyLooks.CUSTOM) ? LegacyLooks.customModel(look) : null;
    }
    @Override public float[] spriteUv(String name) { return LegacyLooks.spriteUv(name); }
    @Override public String blockSprite(Object legacyState) { return LegacyLooks.blockSprite((IBlockState) legacyState); }
    @Override public List<legacybridge.v1122.net.minecraft.client.renderer.block.model.BakedQuad> blockQuads(Object legacyState, legacybridge.v1122.net.minecraft.util.EnumFacing side) {
        return isPhysicalClient() ? LegacyLooks.blockQuads((IBlockState) legacyState, side) : null;
    }
    @Override public String itemSprite(ItemStack stack) { return LegacyLooks.itemSprite(stack); }
    @Override public boolean[] spriteOpaque(String name) { return LegacyLooks.spriteOpaque(name); }

    @Override public void chat(UUID player, String text, boolean actionBar) {
        var message = Component.literal(text);
        if (player == null) { LegacyNetwork.Client.chat(message, actionBar); return; }
        var server = ServerLifecycleHooks.getCurrentServer();
        var sp = server == null ? null : server.getPlayerList().getPlayer(player);
        if (sp == null) return;
        server.execute(() -> { if (actionBar) sp.sendOverlayMessage(message); else sp.sendSystemMessage(message); });
    }

    @Override public SoundSource soundSource(java.net.URL file, boolean loop, float x, float y, float z, float distance) {
        return isPhysicalClient() ? new LegacySounds.Source(file, loop, x, y, z, distance) : null;
    }

    private static ServerPlayer serverPlayer(UUID id) {
        var server = ServerLifecycleHooks.getCurrentServer();
        var sp = server == null ? null : server.getPlayerList().getPlayer(id);
        return sp != null ? sp : LegacyMenus.modern(id) instanceof ServerPlayer p ? p : null;
    }
    /** The living creature a legacy one stands for, on the server; null if it is gone. */
    private static LivingEntity living(Entity e) {
        return LegacyTeleport.modern(e) instanceof LivingEntity l && !l.level().isClientSide() ? l : null;
    }
    @Override public boolean hurt(Entity e, legacybridge.v1122.net.minecraft.util.DamageSource source, float amount) { return LegacyTeleport.modern(e) instanceof net.minecraft.world.entity.Entity m && LegacyDamage.hurt(m, source, amount); }
    @Override public Float health(Entity e) { var l = living(e); return l == null ? null : l.getHealth(); }
    @Override public void setHealth(Entity e, float health) { var l = living(e); if (l != null) l.setHealth(health); }
    @Override public Double attribute(Entity e, String name) {
        var l = living(e);
        // shortcut: the ones mods here read; armour is counted apart (EntityLivingBase.getTotalArmorValue), speeds have another scale
        var a = l == null ? null : switch (name) {
            case "generic.maxHealth" -> Attributes.MAX_HEALTH;
            case "generic.attackDamage" -> Attributes.ATTACK_DAMAGE;
            case "generic.attackSpeed" -> Attributes.ATTACK_SPEED;
            case "generic.knockbackResistance" -> Attributes.KNOCKBACK_RESISTANCE;
            default -> null;
        };
        return a == null || l.getAttribute(a) == null ? null : l.getAttributeValue(a);
    }
    private net.minecraft.world.entity.ai.attributes.AttributeInstance modifiable(Entity e, String name) {
        var l = living(e);
        var a = l == null ? null : switch (name) {
            case "generic.maxHealth" -> Attributes.MAX_HEALTH;
            case "generic.attackDamage" -> Attributes.ATTACK_DAMAGE;
            case "generic.movementSpeed" -> Attributes.MOVEMENT_SPEED;
            case "generic.attackSpeed" -> Attributes.ATTACK_SPEED;
            case "generic.knockbackResistance" -> Attributes.KNOCKBACK_RESISTANCE;
            case "generic.reachDistance" -> Attributes.BLOCK_INTERACTION_RANGE;
            default -> null;
        };
        return a == null ? null : l.getAttribute(a);
    }
    static Identifier modifierId(UUID id) { return Identifier.fromNamespaceAndPath("legacybridge", id.toString()); }
    @Override public Boolean hasModifier(Entity e, String name, UUID id) {
        var a = modifiable(e, name);
        return a == null ? null : a.getModifier(modifierId(id)) != null;
    }
    @Override public void setModifier(Entity e, String name, UUID id, double amount, int operation, boolean saved) {
        var a = modifiable(e, name);
        if (a == null) return;
        var m = new AttributeModifier(modifierId(id), amount, AttributeModifier.Operation.values()[operation]);
        if (saved) a.addOrReplacePermanentModifier(m); else a.addOrUpdateTransientModifier(m);
    }
    @Override public void removeModifier(Entity e, String name, UUID id) {
        var a = modifiable(e, name);
        if (a != null) a.removeModifier(modifierId(id));
    }
    @Override public void setInvisible(Entity e, boolean invisible) {
        var l = living(e);
        // only a change the mod made counts: false must not undo an invisibility potion every tick
        if (l == null || l.getPersistentData().getBooleanOr("legacybridgeInvisible", false) == invisible) return;
        l.getPersistentData().putBoolean("legacybridgeInvisible", invisible);
        l.setInvisible(invisible || l.hasEffect(net.minecraft.world.effect.MobEffects.INVISIBILITY));
    }
    @Override public boolean burning(Entity e) { var l = living(e); return l != null && l.isOnFire(); }
    @Override public void playerAttack(EntityPlayer player, Entity target) {
        if (LegacyTeleport.modern(player) instanceof ServerPlayer sp && LegacyTeleport.modern(target) instanceof net.minecraft.world.entity.Entity t && t != sp) sp.attack(t);
    }
    @Override public boolean shearable(Entity e, ItemStack tool) {
        var l = living(e);
        return l instanceof net.neoforged.neoforge.common.IShearable s && s.isShearable(null, LegacyStacks.toModern(tool), l.level(), l.blockPosition());
    }
    @Override public List<ItemStack> shear(Entity e, ItemStack tool) {
        var l = living(e);
        if (!(l instanceof net.neoforged.neoforge.common.IShearable s)) return List.of();
        return s.onSheared(null, LegacyStacks.toModern(tool), l.level(), l.blockPosition()).stream().map(LegacyStacks::toLegacy).toList();
    }
    @Override public void burn(Entity e, int ticks) { var l = living(e); if (l != null) { if (ticks <= 0) l.clearFire(); else l.igniteForTicks(ticks); } }
    @Override public void addEffect(Entity e, String effect, int duration, int amplifier, boolean ambient, boolean particles) {
        var l = living(e);
        if (l != null) onServer(l, () -> LegacyEffects.add(l, effect, duration, amplifier, ambient, particles));
    }
    private static void onServer(net.minecraft.world.entity.Entity e, Runnable r) {
        var server = e.level().getServer();
        if (server.isSameThread()) r.run(); else server.execute(r);
    }
    private static net.minecraft.core.Holder<net.minecraft.world.effect.MobEffect> effectHolder(String effect) {
        var id = Identifier.tryParse(effect);
        return id == null ? null : BuiltInRegistries.MOB_EFFECT.get(id).orElse(null);
    }
    @Override public boolean lieDown(EntityPlayer player, int x, int y, int z) {
        return !(LegacyTeleport.modern(player) instanceof ServerPlayer sp) || LegacySleep.lieDown(sp, new BlockPos(x, y, z));
    }
    @Override public int sleepTimer(EntityPlayer player) {
        return LegacyTeleport.modern(player) instanceof net.minecraft.world.entity.player.Player p && p.isSleeping() ? p.getSleepTimer() : -1;
    }
    @Override public void setSpawnPoint(EntityPlayer player, int dimension, int x, int y, int z, boolean forced) {
        if (LegacyTeleport.modern(player) instanceof ServerPlayer sp) LegacySleep.setSpawn(sp, LegacyDimensions.level(dimension), new BlockPos(x, y, z), forced);
    }
    @Override public int[] spawnPoint(EntityPlayer player, int dimension) {
        if (!(LegacyTeleport.modern(player) instanceof ServerPlayer sp) || sp.getRespawnConfig() == null) return null;
        var data = sp.getRespawnConfig().respawnData();
        var level = LegacyDimensions.level(dimension);
        return level != null && data.dimension() == level.dimension() ? new int[] {data.pos().getX(), data.pos().getY(), data.pos().getZ()} : null;
    }
    @Override public void clearEffects(Entity e) { var l = living(e); if (l != null) onServer(l, () -> l.removeAllEffects()); }
    @Override public void removeEffect(Entity e, String effect) {
        var l = living(e);
        var h = effectHolder(effect);
        if (l != null && h != null) onServer(l, () -> l.removeEffect(h));
    }
    @Override public int[] effect(Entity e, String effect) {
        var l = living(e);
        var h = effectHolder(effect);
        var now = l == null || h == null ? null : l.getEffect(h);
        return now == null ? null : new int[] {now.getDuration(), now.getAmplifier()};
    }
    @Override public int air(UUID player) { var sp = serverPlayer(player); return sp == null ? 300 : sp.getAirSupply(); }
    @Override public void setAir(UUID player, int air) { var sp = serverPlayer(player); if (sp != null) sp.setAirSupply(air); }
    @Override public int useTicksLeft(legacybridge.v1122.net.minecraft.entity.EntityLivingBase player) { return LegacyTeleport.modern(player) instanceof LivingEntity l ? l.getUseItemRemainingTicks() : 0; }
    @Override public void startUsing(UUID player, boolean offHand) {
        var sp = serverPlayer(player);
        if (sp != null) sp.startUsingItem(offHand ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND);
    }
    @Override public boolean paintMap(UUID player, String name, int centerX, int centerZ, int scale, byte[] colors) { return LegacyMaps.paint(player, name, centerX, centerZ, scale, colors); }
    @Override public int mapColor(byte packed) { return net.minecraft.world.level.material.MapColor.getColorFromPackedId(packed & 255); }
    @Override public void exhaust(UUID player, float exhaustion) {
        var sp = serverPlayer(player);
        if (sp != null) sp.causeFoodExhaustion(exhaustion);
    }
    @Override public int stat(UUID player, String name) {
        if (!(LegacyMenus.modern(player) instanceof ServerPlayer sp)) return 0;
        java.util.function.ToIntFunction<Identifier> of = id -> sp.getStats().getValue(Stats.CUSTOM.get(id));
        return switch (name) {
            case "stat.walkOneCm" -> of.applyAsInt(Stats.WALK_ONE_CM);
            case "stat.sprintOneCm" -> of.applyAsInt(Stats.SPRINT_ONE_CM);
            case "stat.swimOneCm" -> of.applyAsInt(Stats.SWIM_ONE_CM) + of.applyAsInt(Stats.WALK_ON_WATER_ONE_CM); // 1.12.2 counted all movement in water with the head out as swimming
            case "stat.jump" -> of.applyAsInt(Stats.JUMP);
            default -> 0;
        };
    }
    @Override public void giveExperience(legacybridge.facade.world.BridgedPlayer player, int points, int levels) {
        var sp = serverPlayer(player.legacyBridgeId());
        if (sp == null) return;
        LegacyMenus.experience(sp, player); // what the mod wrote itself first
        if (points != 0) sp.giveExperiencePoints(points);
        if (levels != 0) sp.giveExperienceLevels(levels);
        LegacyMenus.experience(sp, player);
    }
    @Override public int foodLevel(UUID player) {
        var sp = serverPlayer(player);
        return sp == null ? 20 : sp.getFoodData().getFoodLevel();
    }
    @Override public float saturation(UUID player) { var sp = serverPlayer(player); return sp == null ? 5 : sp.getFoodData().getSaturationLevel(); }
    @Override public void setFoodLevel(UUID player, int food) { var sp = serverPlayer(player); if (sp != null) sp.getFoodData().setFoodLevel(food); }
    @Override public boolean giveItem(UUID player, ItemStack stack) {
        var sp = serverPlayer(player);
        if (sp != null) sp.getInventory().placeItemBackInInventory(LegacyStacks.toModern(stack), net.minecraft.util.Prediction.SERVER_ONLY);
        return sp != null;
    }
    @Override public float attackStrength(UUID player, float partialTicks) { var sp = serverPlayer(player); return sp == null ? 1 : sp.getAttackStrengthScale(partialTicks); }
    @Override public void resetAttackStrength(UUID player) { var sp = serverPlayer(player); if (sp != null) sp.resetAttackStrengthTicker(); }
    @Override public float absorption(UUID player) { var sp = serverPlayer(player); return sp == null ? 0 : sp.getAbsorptionAmount(); }
    @Override public void setAbsorption(UUID player, float amount) { var sp = serverPlayer(player); if (sp != null) absorb(sp, amount); }
    @Override public Float absorption(Entity e) { var l = living(e); return l == null ? null : l.getAbsorptionAmount(); }
    @Override public void setAbsorption(Entity e, float amount) { var l = living(e); if (l != null) absorb(l, amount); }
    @Override public byte[] creatureData(Entity e) { return LegacyTeleport.modern(e) instanceof net.minecraft.world.entity.Entity m && !m.level().isClientSide() && (m instanceof Mob || m instanceof net.minecraft.world.entity.decoration.HangingEntity) ? LegacyMobView.save(m) : null; }
    @Override public String creatureId(Entity e) { return living(e) instanceof Mob m ? BuiltInRegistries.ENTITY_TYPE.getKey(m.getType()).toString() : e.legacyBridgeNewer; }
    @Override public Entity newerCreature(String id, legacybridge.v1122.net.minecraft.world.World world) { return LegacyMobView.newer(id, world); }
    @Override public String entityName(Entity e) { var l = living(e); return l == null ? null : l.getName().getString(); }
    @Override public void setEntityName(Entity e, String name) { var l = living(e); if (l != null) l.setCustomName(name.isEmpty() ? null : Component.literal(name)); }
    @Override public void persist(Entity e) { if (living(e) instanceof Mob m) m.setPersistenceRequired(); }
    @Override public void keepAttributes(Entity e, legacybridge.v1122.net.minecraft.nbt.NBTTagCompound tag) { if (LegacyTeleport.modern(e) instanceof net.minecraft.world.entity.Entity m) LegacyMobEvents.keep(m, tag); }
    private static void absorb(LivingEntity sp, float amount) {
        // today's absorption is capped by an attribute (0 by default), 1.12.2's wasn't: raise the cap to what the mod gives, as the absorption effect does
        var max = sp.getAttribute(Attributes.MAX_ABSORPTION);
        var id = Identifier.fromNamespaceAndPath("legacybridge", "absorption");
        if (max != null) {
            max.removeModifier(id);
            if (amount > max.getValue()) max.addTransientModifier(new AttributeModifier(id, amount - max.getValue(), AttributeModifier.Operation.ADD_VALUE));
        }
        sp.setAbsorptionAmount(amount);
    }
    @Override public boolean pvp() { var server = ServerLifecycleHooks.getCurrentServer(); return server == null || server.overworld().isPvpAllowed(); }
    @Override public int viewDistance() { var server = ServerLifecycleHooks.getCurrentServer(); return server == null ? 10 : server.getPlayerList().getViewDistance(); }
    @Override public BossBar bossBar(String name, String color, String overlay) {
        if (ServerLifecycleHooks.getCurrentServer() == null) return null;
        var bar = new net.minecraft.server.level.ServerBossEvent(UUID.randomUUID(), Component.literal(name),
                net.minecraft.world.BossEvent.BossBarColor.valueOf(color), net.minecraft.world.BossEvent.BossBarOverlay.valueOf(overlay));
        return new BossBar() {
            @Override public void progress(float part) { bar.setProgress(net.minecraft.util.Mth.clamp(part, 0F, 1F)); }
            @Override public void name(String n) { bar.setName(Component.literal(n)); }
            @Override public void darkenSky(boolean dark) { bar.setDarkenScreen(dark); }
            @Override public void player(UUID id, boolean shown) {
                var sp = serverPlayer(id);
                if (sp == null) return;
                if (shown) bar.addPlayer(sp); else bar.removePlayer(sp);
            }
        };
    }
    @Override public void feed(UUID player, int food, float saturation) {
        var sp = serverPlayer(player);
        if (sp != null) sp.getFoodData().eat(food, saturation);
    }

    @Override public Object keyBinding(String description, int legacyKeyCode, String category) { return isPhysicalClient() ? LegacyKeys.create(description, legacyKeyCode, category) : null; }
    @Override public Object vanillaKey(String name) { return isPhysicalClient() ? name : null; }
    @Override public boolean keyDown(Object handle) { return isPhysicalClient() && LegacyKeys.down(handle); }
    @Override public boolean keyPressed(Object handle) { return isPhysicalClient() && LegacyKeys.pressed(handle); }
    @Override public int keyCode(Object handle, int unresolved) { return isPhysicalClient() ? LegacyKeys.code(handle, unresolved) : unresolved; }
    @Override public boolean legacyKeyDown(int legacyKeyCode) { return isPhysicalClient() && LegacyKeys.legacyDown(legacyKeyCode); }
    @Override public void setKeyDown(int legacyKeyCode, boolean down) { if (isPhysicalClient()) LegacyKeys.set(legacyKeyCode, down); }
    @Override public void clickWindowButton(int button) { if (isPhysicalClient()) LegacyScreen.clickButton(button); }
    @Override public void nowPlaying(String text) { if (isPhysicalClient()) LegacyScreen.nowPlaying(text); }
    @Override public void clickWindowSlot(int slot, int button, String type) { if (isPhysicalClient()) LegacyScreen.clickSlot(slot, button, type); }
    @Override public void sendChat(String text) { if (isPhysicalClient()) LegacyScreen.sendChat(text); }
    @Override public void clearChat(boolean sentToo) { if (isPhysicalClient()) LegacyScreen.clearChat(sentToo); }
    @Override public List<String> sentChat() { return isPhysicalClient() ? LegacyScreen.sentChat() : new ArrayList<>(); }
    @Override public void addSentChat(String line) { if (isPhysicalClient()) LegacyScreen.addSentChat(line); }
    @Override public int serverTicks() { var s = ServerLifecycleHooks.getCurrentServer(); return s == null ? 0 : s.getTickCount(); }
    @Override public String[] operatorNames() { var s = ServerLifecycleHooks.getCurrentServer(); return s == null ? new String[0] : s.getPlayerList().getOpNames(); }
    @Override public EnumActionResult useItemOn(EntityPlayer player, EnumHand hand, legacybridge.v1122.net.minecraft.util.math.BlockPos pos, legacybridge.v1122.net.minecraft.util.EnumFacing face, float x, float y, float z) {
        if (!(LegacyMenus.modern(player.func_110124_au()) instanceof ServerPlayer sp)) return EnumActionResult.FAIL;
        var h = hand == EnumHand.OFF_HAND ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND;
        var at = new BlockPos(pos.func_177958_n(), pos.func_177956_o(), pos.func_177952_p());
        var hit = new net.minecraft.world.phys.BlockHitResult(Vec3.atLowerCornerOf(at).add(x, y, z), net.minecraft.core.Direction.from3DDataValue(face.ordinal()), at, false);
        return sp.gameMode.useItemOn(sp, sp.level(), sp.getItemInHand(h), h, hit).consumesAction() ? EnumActionResult.SUCCESS : EnumActionResult.PASS;
    }
    @Override public String legacyKeyName(int legacyKeyCode) { return isPhysicalClient() && LegacyKeys.key(legacyKeyCode) != com.mojang.blaze3d.platform.InputConstants.UNKNOWN ? LegacyKeys.key(legacyKeyCode).getDisplayName().getString() : null; }
    @Override public boolean gamePaused() { return isPhysicalClient() && LegacyKeys.paused(); }
    @Override public String[] sessionUser() {
        if (!isPhysicalClient()) return null;
        var mc = net.minecraft.client.Minecraft.getInstance();
        if (mc == null) return null; // mods ask during loading, before the game object exists
        var u = mc.getUser();
        return new String[] {u.getName(), u.getProfileId().toString()};
    }
    @Override public String languageCode() { return isPhysicalClient() ? LegacyKeys.languageCode() : "en_us"; }

    @Override public void playSound(ISound s) { if (isPhysicalClient()) LegacySounds.Played.play(s); }
    @Override public void stopSound(ISound s) { if (isPhysicalClient()) LegacySounds.Played.stop(s); }
    @Override public boolean soundPlaying(ISound s) { return isPhysicalClient() && LegacySounds.Played.playing(s); }

    @Override public void uiClick() {
        if (isPhysicalClient()) LegacyNetwork.Client.uiClick();
    }

    @Override public String vanillaName(ItemStack stack) {
        if (!Items.STICK.builtInRegistryHolder().areComponentsBound()) return null; // mods still loading (BuildCraft's guide): no stacks yet
        var modern = LegacyStacks.toModern(stack);
        return modern.isEmpty() || !BuiltInRegistries.ITEM.getKey(modern.getItem()).getNamespace().equals("minecraft") ? null : modern.getItemName().getString();
    }

    @Override public String translate(String key) {
        var lang = net.minecraft.locale.Language.getInstance();
        if (lang.has(key)) return lang.getOrDefault(key);
        return LegacyContent.englishString(key); // as 1.12.2's server: every mod's en_us.lang (a dedicated server has no client language)
    }

    @Override public java.io.InputStream clientResource(String namespace, String path) {
        if (path.startsWith("blockstates/")) { // the game has the bridge's own file by that name; a mod's code means the one in its jar
            byte[] own = LegacyContent.jarBytes("assets/" + namespace + "/" + path);
            if (own != null) return new java.io.ByteArrayInputStream(own);
        }
        return FMLEnvironment.getDist() == Dist.CLIENT ? LegacyGuiDraw.resource(namespace, path) : null;
    }

    @Override
    public boolean isPhysicalClient() {
        return FMLEnvironment.getDist() == Dist.CLIENT;
    }

    @Override public GameProfile profile(String name, boolean lookUp) {
        var server = ServerLifecycleHooks.getCurrentServer();
        if (server == null) return null;
        var cache = server.services().nameToIdCache();
        if (!lookUp) try { // asking the cache itself would go to Mojang for an unknown name
            var f = net.minecraft.server.players.CachedUserNameToIdResolver.class.getDeclaredField("profilesByName");
            f.setAccessible(true);
            if (!((Map<?, ?>) f.get(cache)).containsKey(name.toLowerCase(java.util.Locale.ROOT))) return null;
        } catch (ReflectiveOperationException e) { throw new IllegalStateException(e); }
        return profile(cache.get(name));
    }
    @Override public GameProfile profile(UUID id) {
        var server = ServerLifecycleHooks.getCurrentServer();
        return server == null ? null : profile(server.services().nameToIdCache().get(id));
    }
    private static GameProfile profile(java.util.Optional<net.minecraft.server.players.NameAndId> known) {
        return known.map(p -> new GameProfile(p.id(), p.name())).orElse(null);
    }

    @Override public void runOn(boolean client, Runnable task) {
        if (client) { LegacyNetwork.Client.runOnClient(task); return; }
        var server = ServerLifecycleHooks.getCurrentServer();
        if (server == null) { task.run(); return; }
        Runnable wrapped = () -> LegacyPlayerTick.withWriteBack(server, task);
        if (server.isSameThread()) wrapped.run(); else server.execute(wrapped);
    }

    @Override public void writeNbt(Object compound, java.io.DataOutput out) throws java.io.IOException {
        net.minecraft.nbt.NbtIo.write((net.minecraft.nbt.CompoundTag) LegacyNbt.toModern((legacybridge.v1122.net.minecraft.nbt.NBTBase) compound), out);
    }
    @Override public Object readNbt(java.io.DataInput in, long max) throws java.io.IOException {
        return LegacyNbt.toLegacy(net.minecraft.nbt.NbtIo.read(in, net.minecraft.nbt.NbtAccounter.create(max)));
    }

    @Override public void sendToClients(String channel, byte[] data, UUID player) { LegacyNetwork.sendToClients(channel, data, player); }
    @Override public void leash(Entity mob, Entity holder, boolean drop) {
        if (!(LegacyTeleport.modern(mob) instanceof net.minecraft.world.entity.Entity m) || m.level().isClientSide() || !(m instanceof Leashable l)) return;
        if (holder == null) { if (drop) l.dropLeash(); else l.removeLeash(); }
        else if (LegacyTeleport.modern(holder) instanceof net.minecraft.world.entity.Entity h) l.setLeashedTo(h, true);
    }
    @Override public boolean leashed(Entity mob) {
        return LegacyTeleport.modern(mob) instanceof Leashable l && (l.getLeashHolder() != null || l.getLeashData() != null && l.getLeashData().delayedLeashInfo != null);
    }
    @Override public Entity leashHolder(Entity mob) {
        return LegacyTeleport.modern(mob) instanceof Leashable l && l.getLeashHolder() != null ? LegacyBridgeEntity.riderOf(l.getLeashHolder()) : null;
    }
    @Override public boolean sendPacket(legacybridge.v1122.net.minecraft.entity.player.EntityPlayerMP to, legacybridge.v1122.net.minecraft.network.Packet packet) {
        if (!(packet instanceof legacybridge.v1122.net.minecraft.network.play.server.SPacketSetSlot || packet instanceof legacybridge.v1122.net.minecraft.network.play.server.SPacketAnimation
                || packet instanceof legacybridge.v1122.net.minecraft.network.play.server.SPacketSetPassengers || packet instanceof legacybridge.v1122.net.minecraft.network.play.server.SPacketEntityVelocity
                || packet instanceof legacybridge.v1122.net.minecraft.network.play.server.SPacketEntityStatus || packet instanceof legacybridge.v1122.net.minecraft.network.play.server.SPacketSoundEffect || packet instanceof legacybridge.v1122.net.minecraft.network.play.server.SPacketChangeGameState)) return false;
        if (to == null || !(LegacyTeleport.modern(to) instanceof ServerPlayer sp) || sp.connection == null) return true;
        if (packet instanceof legacybridge.v1122.net.minecraft.network.play.server.SPacketSetSlot) resendInventory(to);
        else if (packet instanceof legacybridge.v1122.net.minecraft.network.play.server.SPacketSetPassengers p && modernOf(p.legacyBridgeEntity) instanceof net.minecraft.world.entity.Entity m)
            sp.connection.send(new net.minecraft.network.protocol.game.ClientboundSetPassengersPacket(m));
        else if (packet instanceof legacybridge.v1122.net.minecraft.network.play.server.SPacketEntityVelocity p && modernOf(p.legacyBridgeEntity) instanceof net.minecraft.world.entity.Entity m)
            sp.connection.send(new net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket(m.getId(), new Vec3(p.legacyBridgeEntity.field_70159_w, p.legacyBridgeEntity.field_70181_x, p.legacyBridgeEntity.field_70179_y)));
        else if (packet instanceof legacybridge.v1122.net.minecraft.network.play.server.SPacketEntityStatus p && modernOf(p.legacyBridgeEntity) instanceof net.minecraft.world.entity.Entity m) {
            if (p.legacyBridgeState != 21 && p.legacyBridgeState != 63) sp.connection.send(new net.minecraft.network.protocol.game.ClientboundEntityEventPacket(m, p.legacyBridgeState)); // those two: see NeoForgeWorldAccess.entityState
        } else if (packet instanceof legacybridge.v1122.net.minecraft.network.play.server.SPacketSoundEffect p && p.legacyBridgeSound != null)
            sp.connection.send(new net.minecraft.network.protocol.game.ClientboundSoundPacket(net.minecraft.core.Holder.direct(net.minecraft.sounds.SoundEvent.createVariableRangeEvent(Identifier.parse(p.legacyBridgeSound.func_187503_a().toString()))),
                    LegacySounds.modern(p.legacyBridgeCategory), p.legacyBridgeAt[0], p.legacyBridgeAt[1], p.legacyBridgeAt[2], p.legacyBridgeVolume, p.legacyBridgePitch, sp.level().getRandom().nextLong()));
        else if (packet instanceof legacybridge.v1122.net.minecraft.network.play.server.SPacketChangeGameState p) { // shortcut: only what doesn't change the player's game behind the server's back; add a state when a mod needs it
            var type = switch (p.legacyBridgeState) {
                case 6 -> ClientboundGameEventPacket.PLAY_ARROW_HIT_SOUND;
                case 7 -> ClientboundGameEventPacket.RAIN_LEVEL_CHANGE;
                case 8 -> ClientboundGameEventPacket.THUNDER_LEVEL_CHANGE;
                default -> null;
            };
            if (type != null) sp.connection.send(new ClientboundGameEventPacket(type, p.legacyBridgeValue));
        }
        else if (packet instanceof legacybridge.v1122.net.minecraft.network.play.server.SPacketAnimation p && modernOf(p.legacyBridgeEntity) instanceof net.minecraft.world.entity.Entity m) switch (p.legacyBridgeType) {
            // hurt (1) and waking (2) come by themselves
            case 0, 3 -> {
                if (m instanceof LivingEntity l) sp.connection.send(new net.minecraft.network.protocol.game.ClientboundSwingAnimationPacket(l, p.legacyBridgeType == 0 ? InteractionHand.MAIN_HAND : InteractionHand.OFF_HAND, net.minecraft.world.item.component.SwingAnimation.DEFAULT));
                else if (p.legacyBridgeEntity instanceof legacybridge.v1122.net.minecraft.entity.EntityLivingBase l) l.func_184609_a(EnumHand.MAIN_HAND);
            }
            case 4, 5 -> sp.connection.send(new ClientboundAnimatePacket(m, p.legacyBridgeType == 4 ? ClientboundAnimatePacket.CRITICAL_HIT : ClientboundAnimatePacket.MAGIC_CRITICAL_HIT));
            default -> {}
        }
        return true;
    }
    private static net.minecraft.world.entity.Entity modernOf(Entity e) { return e == null ? null : LegacyTeleport.modern(e); }
    @Override public void resendInventory(EntityPlayer player) {
        // after the legacy code at work: what it did isn't in the real inventory yet
        if (LegacyTeleport.modern(player) instanceof ServerPlayer sp && sp.connection != null) sp.level().getServer().schedule(new net.minecraft.server.TickTask(0, () -> sp.containerMenu.sendAllDataToRemote()));
    }
    @Override public void pickedUp(Entity by, Entity item, int count) {
        if (modernOf(item) instanceof net.minecraft.world.entity.Entity m && modernOf(by) instanceof LivingEntity l && m.level() instanceof net.minecraft.server.level.ServerLevel level)
            level.getChunkSource().sendToTrackingPlayers(m, new net.minecraft.network.protocol.game.ClientboundTakeItemEntityPacket(m.getId(), l.getId(), count));
    }
    @Override public void sendToClientsNear(String channel, byte[] data, int dimension, double x, double y, double z, double range) { LegacyNetwork.sendToClientsNear(channel, data, dimension, x, y, z, range); }
    @Override public void sendToServer(String channel, byte[] data) {
        if (FMLEnvironment.getDist() == Dist.CLIENT) LegacyNetwork.Client.sendToServer(channel, data);
    }

    @Override
    public Entity entityByUuid(UUID id) {
        var server = ServerLifecycleHooks.getCurrentServer();
        if (server == null) return null;
        for (var level : server.getAllLevels()) {
            var e = level.getEntity(id);
            if (e != null) return LegacyBridgeEntity.legacyOf(e);
        }
        return null;
    }

    @Override
    public boolean isServerThread() {
        var server = ServerLifecycleHooks.getCurrentServer();
        return server != null && server.isSameThread();
    }

    @Override
    public java.nio.file.Path configDir() {
        return net.neoforged.fml.loading.FMLPaths.CONFIGDIR.get();
    }
}
