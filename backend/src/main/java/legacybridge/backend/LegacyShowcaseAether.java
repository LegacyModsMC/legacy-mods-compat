package legacybridge.backend;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;
import java.util.function.Consumer;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

/**
 * -PshowcaseAether=true (with -PshowcaseBc etc. off): in the Aether dimension, screenshots of its sky by day and night,
 * every mob, every block, the chests and bed close up, every item, a player wearing accessories and the overlays;
 * then another player wearing them, standing and walking, the bosses, the boss bar, a record put in a jukebox and the sounds the client's engine started; and the list of Aether blocks,
 * items, mobs and sounds with a missing texture, model or renderer ("showcaseAether: MISSING n"). Run with SHOTS=20 WAIT=200.
 */
final class LegacyShowcaseAether {
    private LegacyShowcaseAether() {}

    private static final String NS = "aether_legacy";
    private static final int Y = 200; // above the Aether's islands
    private static final Set<String> MISSING = new TreeSet<>();
    private static final List<Entity> MOBS = new ArrayList<>();
    private static final List<net.minecraft.world.phys.Vec3> SPOTS = new ArrayList<>();
    private static int shots;

    static void tick(Minecraft mc, int t) {
        if (mc.getSingleplayerServer() == null) return;
        if (t == 2) listen();
        if (t == 150 && mc.player.isDeadOrDying()) { mc.player.respawn(); mc.gui.setScreen(null); } // the last run left the player dead
        if (t == 200) { mc.getTutorial().setStep(net.minecraft.client.tutorial.TutorialSteps.NONE); server(mc, LegacyShowcaseAether::arrive); }
        if (t == 250) { blocksAndItems(mc); sounds(mc); }
        if (t > 200 && t < 1185) server(mc, LegacyShowcaseAether::hold);
        // 1: eternal day (the overworld is at midnight), looking out and down at the islands
        if (t == 500) server(mc, sp -> look(sp, 0.5, Y + 3, 0.5, 0F, 25F));
        if (t == 700) shot(mc, "sky: eternal day, overworld at midnight");
        // 2: the Sun Spirit gone, night falls
        if (t == 710) server(mc, sp -> { eternalDay(sp, false); look(sp, 0.5, Y + 3, 0.5, 0F, -20F); });
        if (t == 790) shot(mc, "sky: night");
        if (t == 800) server(mc, sp -> { eternalDay(sp, true); platform(sp); });
        // 3, 4: the mobs, peaceful ones then hostile ones
        if (t == 810) server(mc, sp -> mobs(sp, false));
        if (t == 900) { count(mc); entities(mc); shot(mc, "mobs: animals"); }
        if (t == 910) server(mc, sp -> mobs(sp, true));
        if (t == 1000) { count(mc); entities(mc); shot(mc, "mobs: hostile and bosses"); }
        if (t == 1030) server(mc, sp -> { clearMobs(sp); blocks(sp); });
        if (t == 1140) shot(mc, "blocks");
        if (t == 1145) server(mc, sp -> closeUp(sp));
        if (t == 1180) shot(mc, "treasure chest, mimic chest, skyroot bed, whirlwind");
        if (t == 1182) server(mc, sp -> clearMobs(sp));
        if (t == 1185) creativeTab(mc);
        if (t == 1205) shot(mc, "creative tab");
        if (t == 1220) mc.gui.setScreen(new AllItems());
        if (t == 1250) shot(mc, "items");
        if (t == 1270) mc.gui.setScreen(null);
        if (t == 1280) server(mc, sp -> { platform(sp); wear(sp); look(sp, 0.5, Y, 0.5, 180F, 10F); });
        if (t == 1340) mc.options.setCameraType(CameraType.THIRD_PERSON_FRONT);
        if (t == 1360) shot(mc, "accessories: front");
        if (t == 1365) mc.options.setCameraType(CameraType.THIRD_PERSON_BACK);
        if (t == 1385) shot(mc, "accessories: back");
        if (t == 1390) mc.options.setCameraType(CameraType.FIRST_PERSON);
        if (t == 1420) shot(mc, "gloves: first person");
        if (t > 1430 && t < 1470) client("poisonTime", 1000);
        if (t == 1460) shot(mc, "overlay: poison");
        if (t == 1470) client("poisonTime", 0);
        if (t > 1480 && t < 1520) { client("portalAnimTime", 0.8F); client("prevPortalAnimTime", 0.8F); }
        if (t == 1510) shot(mc, "overlay: portal");
        if (t == 1530) server(mc, sp -> ride(sp));
        if (t == 1610) shot(mc, "overlay: moa jumps, extra hearts");
        if (t == 1620) { mc.options.setCameraType(CameraType.FIRST_PERSON); LegacyBridgeMod.LOG.info("showcaseAether: MISSING {} {}", MISSING.size(), MISSING); }
        if (t == 1630) { shot(mc, "done"); server(mc, sp -> { sp.stopRiding(); sp.setGameMode(net.minecraft.world.level.GameType.CREATIVE); }); }
        more(mc, t);
    }

    /** Every Aether sound the client's sound engine gave a channel to, in order. */
    private static final Set<String> PLAYED = new java.util.LinkedHashSet<>();

    private static void listen() {
        net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener(net.neoforged.neoforge.client.event.sound.PlaySoundSourceEvent.class, e -> played("sound", e.getSound()));
        net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener(net.neoforged.neoforge.client.event.sound.PlayStreamingSourceEvent.class, e -> played("stream", e.getSound()));
    }

    private static void played(String kind, net.minecraft.client.resources.sounds.SoundInstance i) {
        if (i.getIdentifier().getNamespace().equals(NS) && PLAYED.add(kind + " " + i.getIdentifier().getPath() + " " + (i.getSound() == null ? "?" : i.getSound().getLocation().getPath())))
            LegacyBridgeMod.LOG.info("showcaseAether: engine started {} {} ({})", kind, i.getIdentifier(), i.getSource());
    }

    private static net.minecraft.client.player.RemotePlayer other;
    private static LegacyBridgeEntity spirit, phyg;
    private static final BlockPos JUKEBOX = new BlockPos(0, Y, -2);

    /** After the first shots: another player's accessories and cape, the bosses and their bar, a jukebox, sounds. */
    private static void more(Minecraft mc, int t) {
        if (t == 1640) {
            server(mc, sp -> { platform(sp); wear(sp); look(sp, 0.5, Y, 0.5, 180F, 15F); });
            mc.options.setCameraType(CameraType.THIRD_PERSON_BACK);
        }
        if (t == 1680) { // another player, as the client has one: a RemotePlayer, here without a server behind it
            other = new net.minecraft.client.player.RemotePlayer(mc.level, new com.mojang.authlib.GameProfile(java.util.UUID.randomUUID(), "Friend"));
            other.setId(987654);
            place(other, 2.0, -3.0);
            mc.level.addEntity(other);
        }
        if (other != null && t > 1680 && t < 1900) place(other, t < 1750 ? 2.0 : Math.max(-6.0, 6.0 - (t - 1750) * 0.2), -3.0);
        if (t == 1700) { // what PacketAccessory does on a client: the world finds the player by id, the capability gets the accessories
            var own = legacyData(legacybridge.v1122.net.minecraft.client.Minecraft.func_71410_x().field_71439_g);
            var found = legacybridge.v1122.net.minecraft.client.Minecraft.func_71410_x().field_71441_e.func_73045_a(other.getId());
            if (!(found instanceof legacybridge.v1122.net.minecraft.entity.player.EntityPlayer p)) MISSING.add("other player: not found by entity id");
            else try {
                var inventory = own.getClass().getMethod("getAccessoryInventory").invoke(own);
                var data = legacyData(p);
                data.getClass().getMethod("setAccessoryInventory", Class.forName("com.gildedgames.the_aether.api.player.util.IAccessoryInventory", true, data.getClass().getClassLoader())).invoke(data, inventory);
            } catch (ReflectiveOperationException e) { LegacyBridgeMod.LOG.error("showcaseAether: other player's accessories", e); }
        }
        if (t == 1740) shot(mc, "another player: accessories, standing");
        if (t == 1770) shot(mc, "another player: walking, the cape lifted");
        if (t == 1900) {
            mc.level.removeEntity(other.getId(), Entity.RemovalReason.DISCARDED);
            other = null;
            mc.options.setCameraType(CameraType.FIRST_PERSON);
            server(mc, sp -> bosses(sp));
        }
        if (t > 1900 && t < 2120) server(mc, LegacyShowcaseAether::hold);
        if (t == 1990) shot(mc, "Sun Spirit and Valkyrie Queen");
        if (t == 2040) { // the last line of the Sun Spirit's talk (set by bosses()) starts the fight
            var e = find(mc, "sun_spirit", "sunspirit");
            if (e == null) MISSING.add("boss bar: no Sun Spirit on the client");
            else LegacyBridgeMod.LOG.info("showcaseAether: right-click the Sun Spirit: {}", mc.gameMode.interact(mc.player, e, new net.minecraft.world.phys.EntityHitResult(e), net.minecraft.world.InteractionHand.MAIN_HAND));
        }
        if (t == 2090) {
            var data = legacyData(legacybridge.v1122.net.minecraft.client.Minecraft.func_71410_x().field_71439_g);
            try {
                Object boss = data.getClass().getMethod("getFocusedBoss").invoke(data);
                LegacyBridgeMod.LOG.info("showcaseAether: focused boss {}", boss);
                if (boss == null) MISSING.add("boss bar: the client has no focused boss");
            } catch (ReflectiveOperationException e) { LegacyBridgeMod.LOG.error("showcaseAether: boss", e); }
            shot(mc, "boss bar");
        }
        if (t == 2120) server(mc, sp -> { clearMobs(sp); jukebox(sp); });
        if (t == 2180) {
            var hit = new net.minecraft.world.phys.BlockHitResult(net.minecraft.world.phys.Vec3.atCenterOf(JUKEBOX).add(0, 0.5, 0), net.minecraft.core.Direction.UP, JUKEBOX, false);
            LegacyBridgeMod.LOG.info("showcaseAether: put {} in the jukebox: {}", mc.player.getMainHandItem(), mc.gameMode.useItemOn(mc.player, net.minecraft.world.InteractionHand.MAIN_HAND, hit));
        }
        if (t == 2220) {
            var e = find(mc, "aerbunny"); // its sounds are the Aether's own (a Phyg's are the pig's)
            if (e == null) MISSING.add("mob sound: no Aerbunny on the client"); else mc.gameMode.attack(mc.player, e);
        }
        if (t == 2280) {
            var st = mc.level.getBlockState(JUKEBOX);
            LegacyBridgeMod.LOG.info("showcaseAether: jukebox {}; engine started {}", st, PLAYED);
            if (!st.hasProperty(BlockStateProperties.HAS_RECORD) || !st.getValue(BlockStateProperties.HAS_RECORD)) MISSING.add("jukebox: no record in it");
            if (PLAYED.stream().noneMatch(p -> p.contains("record"))) MISSING.add("sound engine: no record started");
            if (PLAYED.stream().noneMatch(p -> p.contains("music") && p.contains("aether"))) MISSING.add("sound engine: no Aether music started");
            if (PLAYED.stream().noneMatch(p -> p.contains("aemob."))) MISSING.add("sound engine: no mob sound started");
            shot(mc, "jukebox playing");
            LegacyBridgeMod.LOG.info("showcaseAether: MISSING {} {}", MISSING.size(), MISSING);
        }
    }

    private static void place(net.minecraft.client.player.RemotePlayer p, double x, double z) {
        p.setPos(x, Y, z);
        p.setYRot(90F);
        p.yBodyRot = p.yHeadRot = p.yBodyRotO = p.yHeadRotO = 90F;
        p.setOnGround(true);
    }

    private static Entity find(Minecraft mc, String... names) {
        for (var e : mc.level.entitiesForRendering())
            for (String n : names) if (BuiltInRegistries.ENTITY_TYPE.getKey(e.getType()).getPath().equals(n)) return e;
        return null;
    }

    private static void bosses(ServerPlayer sp) {
        platform(sp);
        for (var type : mobTypes()) {
            String name = BuiltInRegistries.ENTITY_TYPE.getKey(type).getPath();
            double x = name.equals("sun_spirit") || name.equals("sunspirit") ? 0.5 : name.contains("queen") ? -3.5 : Double.NaN;
            if (Double.isNaN(x)) continue;
            var e = type.create(sp.level(), net.minecraft.world.entity.EntitySpawnReason.COMMAND);
            var at = new net.minecraft.world.phys.Vec3(x, Y, -3.5);
            e.setPos(at.x, at.y, at.z);
            sp.level().addFreshEntity(e);
            MOBS.add(e);
            SPOTS.add(at);
            if (x > 0 && e instanceof LegacyBridgeEntity b && b.legacy() != null)
                try { b.legacy().getClass().getMethod("setChatLine", int.class).invoke(b.legacy(), 9); } // the eight lines before it take 40 s
                catch (ReflectiveOperationException ex) { LegacyBridgeMod.LOG.error("showcaseAether: spirit talk", ex); }
        }
        look(sp, -0.5, Y + 0.5, 1.5, 180F, 0F);
    }

    private static void jukebox(ServerPlayer sp) {
        platform(sp);
        var l = sp.level();
        l.setBlock(JUKEBOX, Blocks.JUKEBOX.defaultBlockState(), 3);
        for (var type : mobTypes()) {
            if (!BuiltInRegistries.ENTITY_TYPE.getKey(type).getPath().equals("aerbunny")) continue;
            var e = type.create(l, net.minecraft.world.entity.EntitySpawnReason.COMMAND);
            e.setPos(2.0, Y, -1.0);
            l.addFreshEntity(e);
        }
        for (var item : BuiltInRegistries.ITEM) {
            var key = BuiltInRegistries.ITEM.getKey(item);
            if (key.getNamespace().equals(NS) && new ItemStack(item).has(net.minecraft.core.component.DataComponents.JUKEBOX_PLAYABLE)) {
                sp.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, new ItemStack(item));
                break;
            }
        }
        look(sp, 0.5, Y, 0.5, 180F, 35F);
    }

    private static void shot(Minecraft mc, String what) {
        mc.gui.hud.getChat().clearMessages(false);
        LegacyBridgeMod.LOG.info("showcaseAether: shot {} {}", ++shots, what);
        Screenshot.grab(mc, false);
    }

    private static void server(Minecraft mc, Consumer<ServerPlayer> action) {
        var server = mc.getSingleplayerServer();
        var id = mc.player.getUUID();
        server.execute(() -> {
            var sp = server.getPlayerList().getPlayer(id);
            if (sp == null) return;
            try { action.accept(sp); }
            catch (RuntimeException | LinkageError e) { LegacyBridgeMod.LOG.error("showcaseAether: scene failed", e); }
        });
    }

    private static void arrive(ServerPlayer sp) {
        var server = sp.level().getServer();
        var level = server.getLevel(ResourceKey.create(Registries.DIMENSION, Identifier.fromNamespaceAndPath("legacybridge", "aetheri")));
        if (level == null) { MISSING.add("the Aether dimension"); return; }
        server.getCommands().performPrefixedCommand(server.createCommandSourceStack().withSuppressedOutput(), "time set midnight");
        server.getCommands().performPrefixedCommand(server.createCommandSourceStack().withSuppressedOutput(), "difficulty normal");
        sp.setGameMode(net.minecraft.world.level.GameType.CREATIVE);
        sp.getInventory().clearContent();
        sp.teleportTo(level, 0.5, Y, 0.5, Set.of(), 0F, 20F, true);
        eternalDay(sp, true); // whatever the last run left
        server.getCommands().performPrefixedCommand(server.createCommandSourceStack().withSuppressedOutput(), "weather clear");
        sp.getAbilities().flying = true;
        sp.onUpdateAbilities();
    }

    private static void look(ServerPlayer sp, double x, double y, double z, float yaw, float pitch) {
        sp.getAbilities().flying = true;
        sp.onUpdateAbilities();
        sp.teleportTo(sp.level(), x, y, z, Set.of(), yaw, pitch, true);
    }

    /** The Aether's own eternal-day switch (the Sun Spirit's defeat turns it off), through its provider. */
    private static void eternalDay(ServerPlayer sp, boolean on) {
        try {
            var provider = LegacyWorlds.get(sp.level()).field_73011_w;
            var manager = provider.getClass().getMethod("getEternalDayManager").invoke(provider);
            manager.getClass().getMethod("setEternalDay", boolean.class).invoke(manager, on);
            manager.getClass().getMethod("setShouldCycleCatchup", boolean.class).invoke(manager, false); // no hours of catching up
            if (on) { // the sun back at noon (eternal day keeps the hour it began at)
                manager.getClass().getMethod("setTime", long.class).invoke(manager, 6000L);
                provider.getClass().getMethod("setAetherTime", long.class).invoke(provider, 6000L);
            }
        } catch (ReflectiveOperationException | RuntimeException e) { LegacyBridgeMod.LOG.error("showcaseAether: eternal day", e); }
    }

    /** A grass floor from z -40 to 4, air above it. */
    private static void platform(ServerPlayer sp) {
        var grass = block("aether_grass").defaultBlockState();
        var l = sp.level();
        for (var old : l.getEntities(sp, new net.minecraft.world.phys.AABB(-48, Y - 8, -64, 48, Y + 40, 32))) old.discard(); // earlier runs' mobs
        for (int x = -24; x <= 24; x++)
            for (int z = -40; z <= 6; z++) {
                l.setBlock(new BlockPos(x, Y - 1, z), grass, 2);
                for (int y = Y; y < Y + 24; y++) l.setBlock(new BlockPos(x, y, z), Blocks.AIR.defaultBlockState(), 2);
            }
    }

    private static Block block(String name) { return BuiltInRegistries.BLOCK.getValue(Identifier.fromNamespaceAndPath(NS, name)); }

    private static List<EntityType<?>> mobTypes() {
        List<EntityType<?>> out = new ArrayList<>();
        for (var type : BuiltInRegistries.ENTITY_TYPE) if (BuiltInRegistries.ENTITY_TYPE.getKey(type).getNamespace().equals(NS)) out.add(type);
        return out;
    }

    private static final Set<String> ANIMALS = Set.of("moa", "phyg", "flyingcow", "flying_cow", "sheepuff", "aerbunny", "aerwhale");
    private static final Set<String> HOSTILE = Set.of("swet", "zephyr", "aechorplant", "aechor_plant", "cockatrice", "whirlwind", "sentry", "mimic", "slider", "valkyrie",
            "valkyriequeen", "valkyrie_queen", "sunspirit", "sun_spirit", "fireminion", "fire_minion");

    private static void clearMobs(ServerPlayer sp) {
        for (var e : MOBS) e.discard();
        MOBS.clear();
        SPOTS.clear();
    }

    /** One of each, in rows facing the camera; the animals that can wear a saddle stand there twice, once saddled. */
    private static void mobs(ServerPlayer sp, boolean hostile) {
        clearMobs(sp);
        List<EntityType<?>> types = new ArrayList<>();
        for (var type : mobTypes()) {
            String name = BuiltInRegistries.ENTITY_TYPE.getKey(type).getPath();
            if ((hostile ? HOSTILE : ANIMALS).contains(name)) {
                types.add(type);
                if (name.equals("moa") || name.equals("phyg") || name.contains("cow")) types.add(type);
            }
        }
        LegacyBridgeMod.LOG.info("showcaseAether: all Aether entity types {}", mobTypes().stream().map(t -> BuiltInRegistries.ENTITY_TYPE.getKey(t).getPath()).toList());
        types.sort(java.util.Comparator.comparingDouble(EntityType::getHeight));
        var l = sp.level();
        double x = 0;
        int row = 0, inRow = 0;
        var seen = new java.util.HashSet<EntityType<?>>();
        for (var type : types) {
            var e = type.create(l, net.minecraft.world.entity.EntitySpawnReason.COMMAND);
            if (e == null) { MISSING.add("mob not created: " + BuiltInRegistries.ENTITY_TYPE.getKey(type)); continue; }
            double wide = Math.max(1.6, e.getBbWidth() + 1.0);
            if (x + wide > 16 || inRow == 5) { row++; x = 0; inRow = 0; }
            var at = new net.minecraft.world.phys.Vec3(-8 + x + wide / 2, Y + row, -5 - row * 6);
            x += wide;
            inRow++;
            e.setPos(at.x, at.y, at.z);
            l.addFreshEntity(e); // as /summon does
            MOBS.add(e);
            SPOTS.add(at);
            var legacy = e instanceof LegacyBridgeEntity b ? b.legacy() : null;
            if (!seen.add(type) && legacy != null) call(legacy, "setSaddled", true);
        }
        look(sp, 0.5, Y + 6 + row * 2, 5.5, 180F, 30F);
    }

    private static void count(Minecraft mc) {
        List<String> seen = new ArrayList<>();
        for (var e : mc.level.entitiesForRendering())
            if (BuiltInRegistries.ENTITY_TYPE.getKey(e.getType()).getNamespace().equals(NS) && MOBS.stream().anyMatch(m -> m.getId() == e.getId()))
                seen.add(BuiltInRegistries.ENTITY_TYPE.getKey(e.getType()).getPath() + "@" + e.blockPosition().toShortString() + (e.isInvisible() ? " invisible" : ""));
        LegacyBridgeMod.LOG.info("showcaseAether: client sees {} of {} spawned, camera {} {}: {}", seen.size(), MOBS.size(), mc.player.blockPosition().toShortString(), mc.player.getXRot(), seen);
        if (seen.size() < MOBS.size()) MISSING.add("mobs: only " + seen.size() + " of " + MOBS.size() + " on the client");
    }

    /** Their AI walks them off: each tick, back to their spot facing the camera. */
    private static void hold(ServerPlayer sp) {
        for (int i = 0; i < MOBS.size(); i++) {
            var e = MOBS.get(i);
            var at = SPOTS.get(i);
            e.setPos(at.x, at.y, at.z);
            e.setDeltaMovement(net.minecraft.world.phys.Vec3.ZERO);
            e.setYRot(0F);
            e.setXRot(0F);
            if (e instanceof net.minecraft.world.entity.LivingEntity le) { le.yBodyRot = 0F; le.yHeadRot = 0F; }
            if (e instanceof LegacyBridgeEntity b && b.legacy() != null) {
                var o = b.legacy();
                o.func_70012_b(at.x, at.y, at.z, 0F, 0F);
                o.field_70159_w = o.field_70181_x = o.field_70179_y = 0;
            }
        }
    }

    private static void call(Object target, String method, boolean value) {
        try { target.getClass().getMethod(method, boolean.class).invoke(target, value); }
        catch (NoSuchMethodException ignored) {}
        catch (ReflectiveOperationException e) { LegacyBridgeMod.LOG.error("showcaseAether: {}", method, e); }
    }

    /** Every mod entity type has a 1.12.2 renderer; every live one draws something with textures that exist. */
    private static void entities(Minecraft mc) {
        for (var e : mc.level.entitiesForRendering()) {
            if (!(e instanceof LegacyBridgeEntity b) || !BuiltInRegistries.ENTITY_TYPE.getKey(e.getType()).getNamespace().equals(NS)) continue;
            String name = "mob " + BuiltInRegistries.ENTITY_TYPE.getKey(e.getType()).getPath();
            if (b.legacy() == null) { MISSING.add(name + ": no 1.12.2 object on the client"); continue; }
            if (legacybridge.v1122.net.minecraftforge.fml.client.registry.RenderingRegistry.legacyBridgeRender(b.legacy().getClass()) == null) { MISSING.add(name + ": no renderer"); continue; }
            var state = mc.getEntityRenderDispatcher().extractEntity(e, 1F);
            if (!(state instanceof LegacyEntityRenderer.State s)) continue;
            if (s.quads.isEmpty() && s.items.isEmpty() && s.blocks.isEmpty() && !name.endsWith("whirlwind")) MISSING.add(name + ": draws nothing");
            for (var q : s.quads) {
                var id = Identifier.tryParse(q.texture());
                if (id == null || mc.getResourceManager().getResource(id).isEmpty() && mc.getTextureManager().getTexture(id) == null) MISSING.add(name + ": texture " + q.texture());
                else if (mc.getResourceManager().getResource(id).isEmpty()) MISSING.add(name + ": texture file " + q.texture());
            }
        }
    }

    private static boolean isMissing(net.minecraft.client.resources.model.sprite.Material.Baked m) {
        return m == null || m.sprite().contents().name().equals(net.minecraft.client.renderer.texture.MissingTextureAtlasSprite.getLocation());
    }

    private static void blocksAndItems(Minecraft mc) {
        var models = mc.getModelManager().getBlockStateModelSet();
        for (var b : BuiltInRegistries.BLOCK) {
            var key = BuiltInRegistries.BLOCK.getKey(b);
            if (!key.getNamespace().equals(NS)) continue;
            for (var st : b.getStateDefinition().getPossibleStates()) {
                var model = models.get(st);
                if (model == models.missingModel() || isMissing(model.particleMaterial())) { MISSING.add("block " + key.getPath() + ": model or particle"); break; }
                var parts = new ArrayList<net.minecraft.client.renderer.block.dispatch.BlockStateModelPart>();
                model.collectParts(RandomSource.create(1), parts);
                for (var part : parts) {
                    var quads = new ArrayList<>(part.getQuads(null));
                    for (var d : net.minecraft.core.Direction.values()) quads.addAll(part.getQuads(d));
                    for (var q : quads)
                        if (q.materialInfo().sprite().contents().name().equals(net.minecraft.client.renderer.texture.MissingTextureAtlasSprite.getLocation())) MISSING.add("block " + key.getPath() + ": texture");
                }
            }
        }
        int items = 0, records = 0;
        for (var stack : stacks()) {
            items++;
            var state = new net.minecraft.client.renderer.item.ItemStackRenderState();
            mc.getItemModelResolver().updateForTopItem(state, stack, ItemDisplayContext.GUI, mc.level, mc.player, 0);
            var name = "item " + BuiltInRegistries.ITEM.getKey(stack.getItem()).getPath() + " (" + stack.getHoverName().getString() + ")";
            if (LegacyStacks.toLegacy(stack) != null && LegacyStacks.toLegacy(stack).func_77973_b() instanceof legacybridge.v1122.net.minecraft.item.ItemRecord) {
                records++;
                var playable = stack.get(net.minecraft.core.component.DataComponents.JUKEBOX_PLAYABLE);
                if (playable == null || !playable.song().isBound()) MISSING.add(name + ": no jukebox song");
            }
            if (state.isEmpty()) MISSING.add(name + ": no model");
            else if (!LegacyBuiltinItem.drew(stack) && isMissing(state.pickParticleMaterial(RandomSource.create(1)))) MISSING.add(name + ": texture or model");
            if (stack.getHoverName().getString().contains(".name") || stack.getHoverName().getString().startsWith("item.")) MISSING.add(name + ": no name");
        }
        LegacyBridgeMod.LOG.info("showcaseAether: checked {} item stacks, {} records", items, records);
    }

    private static net.minecraft.world.item.CreativeModeTab tab(Minecraft mc) {
        net.minecraft.world.item.CreativeModeTabs.tryRebuildTabContents(mc.level.enabledFeatures(), false, mc.level.registryAccess());
        return BuiltInRegistries.CREATIVE_MODE_TAB.getValue(Identifier.fromNamespaceAndPath("legacybridge", NS));
    }

    /** Every stack of the Aether's creative tab. */
    private static List<ItemStack> stacks() {
        var tab = tab(Minecraft.getInstance());
        return tab == null ? List.of() : List.copyOf(tab.getDisplayItems());
    }

    private static void creativeTab(Minecraft mc) {
        try {
            var f = net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen.class.getDeclaredField("selectedTab");
            f.setAccessible(true);
            f.set(null, tab(mc));
        } catch (ReflectiveOperationException e) { LegacyBridgeMod.LOG.warn("showcaseAether: can't preselect the creative tab: {}", e.toString()); }
        mc.setScreenAndShow(new net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen(mc.player, mc.level.enabledFeatures(), false));
    }

    private static void sounds(Minecraft mc) {
        int n = 0;
        for (var id : mc.getSoundManager().getAvailableSounds()) {
            if (!id.getNamespace().equals(NS)) continue;
            n++;
            var events = mc.getSoundManager().getSoundEvent(id);
            var sound = events.getSound(RandomSource.create(1));
            if (sound.getType() == net.minecraft.client.resources.sounds.Sound.Type.FILE && mc.getResourceManager().getResource(sound.getPath()).isEmpty()) MISSING.add("sound " + id.getPath() + ": " + sound.getPath());
        }
        if (n == 0) MISSING.add("sounds: none registered");
        LegacyBridgeMod.LOG.info("showcaseAether: checked {} sounds", n);
    }

    /** Every block state in rows on a wall in front of the camera; chests and the bed as a player places them. */
    private static void blocks(ServerPlayer sp) {
        platform(sp);
        var l = sp.level();
        List<BlockState> states = new ArrayList<>();
        for (LegacyRegistration.Bridged b : LegacyRegistration.bridgedItems()) {
            if (!b.id().getNamespace().equals(NS) || !(b.modern() instanceof net.minecraft.world.item.BlockItem bi)) continue;
            for (LegacyContent.Variant v : LegacyContent.variants(b.legacy(), NS, b.id().getPath()))
                if (bi.getBlock() instanceof LegacyBridgeBlock lb && v.meta() <= lb.maxMeta()) states.add(lb.defaultBlockState().setValue(lb.meta(), v.meta()));
        }
        int wide = 13;
        for (int i = 0; i < states.size(); i++) {
            var at = new BlockPos((i % wide) * 2 - wide + 1, Y + (i / wide) * 2, -13);
            l.setBlock(at.below(), Blocks.STONE.defaultBlockState(), 2);
            l.setBlock(at, states.get(i), 2);
        }
        look(sp, 0.5, Y + 6, 3.5, 180F, 8F);
    }

    /** The blocks drawn by the mod's own renderers, and the mob made only of particles, close to the camera. */
    private static void closeUp(ServerPlayer sp) {
        platform(sp);
        var l = sp.level();
        if (block("treasure_chest") instanceof LegacyBridgeBlock chest) l.setBlock(new BlockPos(-2, Y, -3), chest.defaultBlockState().setValue(chest.meta(), 3), 3);
        if (block("chest_mimic") instanceof LegacyBridgeBlock mimic) l.setBlock(new BlockPos(0, Y, -3), mimic.defaultBlockState().setValue(mimic.meta(), 3), 3);
        if (block("skyroot_bed") instanceof LegacyBridgeBlock bed) { // meta 0: head to the south; +8: the head half
            l.setBlock(new BlockPos(2, Y, -4), bed.defaultBlockState().setValue(bed.meta(), 0), 2);
            l.setBlock(new BlockPos(2, Y, -3), bed.defaultBlockState().setValue(bed.meta(), 8), 2); // no neighbour updates: a lone half would break
        }
        for (var type : mobTypes()) {
            if (!BuiltInRegistries.ENTITY_TYPE.getKey(type).getPath().equals("whirlwind")) continue;
            var wind = type.create(l, net.minecraft.world.entity.EntitySpawnReason.COMMAND);
            var at = new net.minecraft.world.phys.Vec3(-4.5, Y, -3);
            wind.setPos(at.x, at.y, at.z);
            l.addFreshEntity(wind);
            MOBS.add(wind);
            SPOTS.add(at);
        }
        look(sp, -0.5, Y + 2, 2, 180F, 25F);
    }

    private static Object legacyPlayer(net.minecraft.world.entity.player.Player p) { return legacyData(LegacyMenus.player(p)); }

    private static Object legacyData(legacybridge.v1122.net.minecraft.entity.player.EntityPlayer p) {
        try {
            var cl = ((LegacyBridgeItem) BuiltInRegistries.ITEM.getValue(Identifier.fromNamespaceAndPath(NS, "zanite_gemstone"))).legacy().getClass().getClassLoader();
            var api = Class.forName("com.gildedgames.the_aether.api.AetherAPI", true, cl);
            return api.getMethod("get", legacybridge.v1122.net.minecraft.entity.player.EntityPlayer.class).invoke(api.getMethod("getInstance").invoke(null), p);
        } catch (ReflectiveOperationException e) { throw new IllegalStateException(e); }
    }

    /** Sets a field of the client's PlayerAether (what its overlays read). */
    private static void client(String field, Object value) {
        try {
            var data = legacyData(legacybridge.v1122.net.minecraft.client.Minecraft.func_71410_x().field_71439_g);
            data.getClass().getField(field).set(data, value);
        } catch (ReflectiveOperationException | RuntimeException e) { MISSING.add("overlay " + field + ": " + e); }
    }

    private static void wear(ServerPlayer sp) {
        sp.getInventory().clearContent();
        try {
            var data = legacyPlayer(sp);
            var inventory = data.getClass().getMethod("getAccessoryInventory").invoke(data);
            var set = Class.forName("com.gildedgames.the_aether.api.player.util.IAccessoryInventory", true, data.getClass().getClassLoader())
                    .getMethod("setAccessorySlot", legacybridge.v1122.net.minecraft.item.ItemStack.class);
            for (String item : new String[] {"zanite_pendant", "red_cape", "repulsion_shield", "golden_feather", "iron_ring", "golden_ring", "gravitite_gloves"}) {
                var stack = new ItemStack(BuiltInRegistries.ITEM.getValue(Identifier.fromNamespaceAndPath(NS, item)));
                LegacyBridgeMod.LOG.info("showcaseAether: wear {} {}", item, set.invoke(inventory, LegacyStacks.toLegacy(stack)));
            }
        } catch (ReflectiveOperationException e) { LegacyBridgeMod.LOG.error("showcaseAether: accessories", e); }
    }

    /** On a saddled Moa (its jumps show at the top), with life shards used (extra hearts). */
    private static void ride(ServerPlayer sp) {
        platform(sp);
        look(sp, 0.5, Y, 0.5, 180F, 10F);
        sp.setGameMode(net.minecraft.world.level.GameType.SURVIVAL);
        var data = legacyPlayer(sp);
        try { data.getClass().getMethod("updateShardCount", int.class).invoke(data, 5); }
        catch (ReflectiveOperationException e) { LegacyBridgeMod.LOG.error("showcaseAether: life shards", e); }
        for (var type : mobTypes()) {
            if (!BuiltInRegistries.ENTITY_TYPE.getKey(type).getPath().equals("moa")) continue;
            var moa = type.create(sp.level(), net.minecraft.world.entity.EntitySpawnReason.COMMAND);
            moa.setPos(0.5, Y, 0.5);
            sp.level().addFreshEntity(moa);
            if (moa instanceof LegacyBridgeEntity b && b.legacy() != null) call(b.legacy(), "setSaddled", true);
            LegacyBridgeMod.LOG.info("showcaseAether: riding the moa {}", sp.startRiding(moa, true, false));
            MOBS.add(moa);
        }
        MOBS.clear();
    }

    /** Every Aether item stack in one grid. */
    private static final class AllItems extends Screen {
        AllItems() { super(Component.literal("Aether items")); }

        @Override
        public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float a) {
            g.fill(0, 0, width, height, 0xFF8B8B8B);
            var stacks = stacks();
            int perRow = (width - 4) / 17;
            for (int i = 0; i < stacks.size(); i++) g.item(stacks.get(i), 2 + i % perRow * 17, 2 + i / perRow * 17);
        }
    }
}
