package legacybridge.backend;

import legacybridge.facade.lifecycle.LegacyLifecycle;
import legacybridge.facade.lifecycle.LegacyLifecycle.Phase;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.fml.event.lifecycle.FMLLoadCompleteEvent;
import net.neoforged.fml.event.lifecycle.InterModProcessEvent;
import net.neoforged.neoforge.event.server.ServerStartingEvent;
import net.neoforged.neoforge.event.server.ServerStoppingEvent;
import net.neoforged.neoforge.registries.NewRegistryEvent;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.server.ServerStartedEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;

/** Tier 3 entry point on NeoForge 26.3. */
@Mod(LegacyBridgeMod.MOD_ID)
public final class LegacyBridgeMod {
    public static final String MOD_ID = "legacybridge";
    static final Logger LOG = LoggerFactory.getLogger("LegacyBridge");

    public LegacyBridgeMod(IEventBus modBus, net.neoforged.fml.ModContainer container) {
        LOG.info("Legacy Mods Compat backend constructed (NeoForge 26.3)");
        LegacyBiomes.bootstrap();
        legacybridge.v1122.net.minecraft.entity.player.EntityPlayer.legacyBridgeOpenNow = LegacyMenus::openNow;
        // 1.12.2 lifecycle mapped onto NeoForge's loading sequence (DECISIONS D11).
        // preInit: after every mod is constructed, before registration (1.12.2 mods create blocks here).
        modBus.addListener(NewRegistryEvent.class, e -> { run(Phase.PREINIT); run(Phase.REGISTRIES); });
        // Then the composition bridge: one modern block/item per legacy one, under the legacy id (D12).
        modBus.addListener(net.neoforged.neoforge.registries.RegisterEvent.class, LegacyRegistration::onRegister);
        modBus.addListener(net.neoforged.neoforge.event.AddPackFindersEvent.class, LegacyClientAssets::onAddPackFinders);
        modBus.addListener(net.neoforged.neoforge.event.AddPackFindersEvent.class, LegacyDataPack::onAddPackFinders);
        modBus.addListener(net.neoforged.neoforge.event.ModifyDefaultComponentsEvent.class, LegacyContent::rarities);
        LegacyLoot.MODIFIERS.register(modBus);
        // Parallel-dispatch phases: legacy code is single-threaded, so run it on the main thread.
        modBus.addListener(FMLCommonSetupEvent.class, e -> e.enqueueWork(() -> { run(Phase.INIT); LegacyRegistration.registerLateEntityTypes(); }));
        modBus.addListener(InterModProcessEvent.class, e -> e.enqueueWork(() -> { run(Phase.POSTINIT); LegacyRegistration.registerLateEntityTypes(); }));
        modBus.addListener(FMLLoadCompleteEvent.class, e -> e.enqueueWork(() -> { run(Phase.LOAD_COMPLETE); LegacyContent.loaded(); LegacyDispense.register(); }));
        NeoForge.EVENT_BUS.addListener(net.neoforged.neoforge.event.server.ServerAboutToStartEvent.class, e -> { LegacyNetwork.Ids.ofWorld(e.getServer()); LegacyBiomePlacement.onServerAboutToStart(e.getServer()); run(Phase.SERVER_ABOUT_TO_START); }); // before the levels load (K25)
        NeoForge.EVENT_BUS.addListener(net.neoforged.neoforge.event.TagsUpdatedEvent.class, e -> NeoForgeWorldAccess.forgetVanilla());
        NeoForge.EVENT_BUS.addListener(ServerStartingEvent.class, e -> { LegacyEmcRecipes.feed(); run(Phase.SERVER_STARTING); }); // ProjectE maps EMC in its serverStarting
        NeoForge.EVENT_BUS.addListener(ServerStartedEvent.class, e -> run(Phase.SERVER_STARTED)); // before the smoke/showcase listeners below
        NeoForge.EVENT_BUS.addListener(net.neoforged.neoforge.event.server.ServerStoppedEvent.class, e -> { run(Phase.SERVER_STOPPED); LegacyExit.onServerStopped(e.getServer()); }); // K32
        NeoForge.EVENT_BUS.addListener(net.neoforged.neoforge.event.RegisterCommandsEvent.class, LegacyCommands::onRegisterCommands);
        NeoForge.EVENT_BUS.addListener(net.neoforged.neoforge.event.ItemAttributeModifierEvent.class, LegacyAttributes::onModifiers); // weapon damage
        // D16: legacy worlds tick with their modern level; legacy server tick events around each server tick
        // the block-read cache holds one chunk, for one tick at most
        NeoForge.EVENT_BUS.addListener(net.neoforged.neoforge.event.tick.ServerTickEvent.Pre.class, e -> NeoForgeWorldAccess.forgetChunk());
        NeoForge.EVENT_BUS.addListener(net.neoforged.neoforge.event.level.ChunkEvent.Unload.class, e -> NeoForgeWorldAccess.forgetChunk());
        NeoForge.EVENT_BUS.addListener(net.neoforged.neoforge.event.level.ChunkEvent.Load.class, LegacyWorldGen::onChunkLoad);
        NeoForge.EVENT_BUS.addListener(net.neoforged.neoforge.event.level.ChunkEvent.Load.class, LegacyChunkData::onLoad); // K24
        NeoForge.EVENT_BUS.addListener(net.neoforged.neoforge.event.level.ChunkDataEvent.Save.class, LegacyChunkData::onSave);
        LegacySleep.register();
        net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener(net.neoforged.neoforge.event.entity.ProjectileImpactEvent.class, LegacyEffects::splash);
        LegacyInteract.register(NeoForge.EVENT_BUS);
        LegacyForgeEvents.register(NeoForge.EVENT_BUS);
        LegacyMobEvents.register(NeoForge.EVENT_BUS);
        LegacyCombat.register(NeoForge.EVENT_BUS); // before the armour: 1.12.2 told mods of the hit first
        NeoForge.EVENT_BUS.addListener(net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent.class, LegacyArmor::onIncomingDamage);
        NeoForge.EVENT_BUS.addListener(net.neoforged.neoforge.event.entity.living.LivingFallEvent.class, LegacyFall::onFall); // IC2 quantum boots, ProjectE gem armour
        NeoForge.EVENT_BUS.addListener(net.neoforged.neoforge.event.entity.EntityJoinLevelEvent.class, LegacyJoinWorld::onJoin); // BuildCraft markers, Baubles/Thaumcraft player sync
        NeoForge.EVENT_BUS.addListener(net.neoforged.neoforge.event.entity.EntityEvent.EnteringSection.class, LegacyEnteringChunk::onEnter); // Portal Gun chunk-loads its flying shot
        NeoForge.EVENT_BUS.addListener(net.neoforged.neoforge.event.level.block.BreakBlockEvent.class, LegacyBridgeItem::onBreak); // Forge's onBlockStartBreak
        NeoForge.EVENT_BUS.addListener(net.neoforged.neoforge.event.tick.LevelTickEvent.Post.class, e -> {
            if (e.getLevel() instanceof net.minecraft.server.level.ServerLevel sl) { LegacyWorlds.tick(sl); LegacyDimensions.tick(sl); LegacyWorldGen.tick(sl); LegacySpawner.tick(sl); LegacyItemEntityView.commitAll(); LegacyMobEvents.joined(sl); LegacyMobView.tick(sl); }
            else LegacyWorlds.tick(e.getLevel()); // the client's legacy tile entities tick too, as in 1.12.2
        });
        NeoForge.EVENT_BUS.addListener(net.neoforged.neoforge.event.tick.ServerTickEvent.Pre.class, e -> legacybridge.v1122.net.minecraftforge.common.ForgeHooks.legacyBridgePost(
                new legacybridge.v1122.net.minecraftforge.fml.common.gameevent.TickEvent.ServerTickEvent(legacybridge.v1122.net.minecraftforge.fml.common.gameevent.TickEvent.Phase.START)));
        NeoForge.EVENT_BUS.addListener(net.neoforged.neoforge.event.tick.ServerTickEvent.Post.class, e -> legacybridge.v1122.net.minecraftforge.common.ForgeHooks.legacyBridgePost(
                new legacybridge.v1122.net.minecraftforge.fml.common.gameevent.TickEvent.ServerTickEvent(legacybridge.v1122.net.minecraftforge.fml.common.gameevent.TickEvent.Phase.END)));
        // 1.12.2 saved data (MapStorage) is written whenever a world saves, and forgotten when the server stops
        NeoForge.EVENT_BUS.addListener(net.neoforged.neoforge.event.level.LevelEvent.Save.class, e -> {
            fireWorld(e.getLevel(), legacybridge.v1122.net.minecraftforge.event.world.WorldEvent.Save::new); // EnderStorage writes its shared inventories here
            if (e.getLevel() instanceof net.minecraft.server.level.ServerLevel sl) LegacyPendingBlocks.save(sl);
            legacybridge.v1122.net.minecraft.world.storage.MapStorage.saveAll();
            if (e.getLevel() instanceof net.minecraft.server.level.ServerLevel sl) LegacyDimensions.save(sl);
        });
        // 1.12.2's client connect and disconnect (mods make their client-side stores there); before the first client world is bridged
        if (net.neoforged.fml.loading.FMLEnvironment.getDist() == net.neoforged.api.distmarker.Dist.CLIENT) {
            boolean[] connected = {false};
            NeoForge.EVENT_BUS.addListener(net.neoforged.bus.api.EventPriority.HIGH, false, net.neoforged.neoforge.event.level.LevelEvent.Load.class, e -> {
                if (!e.getLevel().isClientSide() || connected[0]) return;
                connected[0] = true;
                legacybridge.v1122.net.minecraftforge.common.ForgeHooks.legacyBridgePost(new legacybridge.v1122.net.minecraftforge.fml.common.network.FMLNetworkEvent.ClientConnectedToServerEvent());
            });
            NeoForge.EVENT_BUS.addListener(net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent.LoggingOut.class, e -> {
                if (!connected[0]) return;
                connected[0] = false;
                legacybridge.v1122.net.minecraftforge.common.ForgeHooks.legacyBridgePost(new legacybridge.v1122.net.minecraftforge.fml.common.network.FMLNetworkEvent.ClientDisconnectionFromServerEvent());
            });
            NeoForge.EVENT_BUS.addListener(net.neoforged.bus.api.EventPriority.LOW, false, net.neoforged.neoforge.event.level.LevelEvent.Load.class, e -> {
                if (e.getLevel() instanceof net.minecraft.client.multiplayer.ClientLevel cl) LegacyClientSky.apply(cl);
            });
        }
        // 1.12.2's world load: EnderStorage reads its saved inventories, Thaumcraft starts the world's aura
        NeoForge.EVENT_BUS.addListener(net.neoforged.neoforge.event.level.LevelEvent.Load.class, e -> {
            if (e.getLevel() instanceof net.minecraft.server.level.ServerLevel sl) legacybridge.v1122.net.minecraftforge.common.ForgeChunkManager.legacyBridgeLoad(LegacyWorlds.get(sl));
            fireWorld(e.getLevel(), legacybridge.v1122.net.minecraftforge.event.world.WorldEvent.Load::new);
        });
        // not every stop fires LevelEvent.Save: what a generator still has to place and a mod sky's state are noted while the levels exist, closeAll writes them
        NeoForge.EVENT_BUS.addListener(net.neoforged.neoforge.event.server.ServerStoppingEvent.class, e -> e.getServer().getAllLevels().forEach(l -> { LegacyPendingBlocks.save(l); LegacyDimensions.save(l); }));
        NeoForge.EVENT_BUS.addListener(net.neoforged.neoforge.event.server.ServerStoppedEvent.class, e -> legacybridge.v1122.net.minecraft.world.storage.MapStorage.closeAll());
        NeoForge.EVENT_BUS.addListener(net.neoforged.neoforge.event.level.LevelEvent.Unload.class, e -> {
            if (e.getLevel() instanceof net.minecraft.server.level.ServerLevel sl) legacybridge.v1122.net.minecraftforge.common.ForgeChunkManager.legacyBridgeUnload(LegacyWorlds.get(sl));
            fireWorld(e.getLevel(), legacybridge.v1122.net.minecraftforge.event.world.WorldEvent.Unload::new);
            if (e.getLevel() instanceof net.minecraft.world.level.Level l) LegacyWorlds.unload(l); // the client's too: each rejoin or dimension change makes a new one
        });
        // a vanilla crafting result taken: legacy mods hear it as FML's ItemCraftedEvent (legacy crafting slots fire their own). shortcut: craftMatrix is null (the modern grid is not an IInventory), fill it if a mod reads it
        NeoForge.EVENT_BUS.addListener(net.neoforged.neoforge.event.entity.player.PlayerEvent.ItemCraftedEvent.class, e -> {
            if (e.getEntity() instanceof net.minecraft.server.level.ServerPlayer sp && !e.getCrafting().isEmpty())
                legacybridge.v1122.net.minecraftforge.common.ForgeHooks.legacyBridgePost(new legacybridge.v1122.net.minecraftforge.fml.common.gameevent.PlayerEvent.ItemCraftedEvent(LegacyMenus.player(sp), LegacyStacks.toLegacy(e.getCrafting()), null));
        });
        // 1.12.2's pickup and wake-up events: Thaumcraft unlocks its first research and hands out the dream journal from them
        NeoForge.EVENT_BUS.addListener(net.neoforged.neoforge.event.entity.player.ItemEntityPickupEvent.Pre.class, e -> {
            if (e.getItemEntity().hasPickUpDelay() || !(e.getPlayer() instanceof net.minecraft.server.level.ServerPlayer sp)) return; // 1.12.2 asked only once it could be picked up
            var item = LegacyItemEntityView.of(LegacyWorlds.get(sp.level()), e.getItemEntity());
            if (item == null) return;
            var lp = LegacyMenus.player(sp);
            if (lp.legacyBridgeSynced != sp.level().getGameTime()) { LegacyMenus.close(lp, LegacyMenus.syncInventory(sp, lp)); lp.legacyBridgeSynced = sp.level().getGameTime(); } // ProjectE looks for its bag in every slot
            var event = new legacybridge.v1122.net.minecraftforge.event.entity.player.EntityItemPickupEvent(lp, item);
            legacybridge.v1122.net.minecraftforge.common.ForgeHooks.legacyBridgePost(event);
            item.commit();
            if (event.isCanceled() || e.getItemEntity().isRemoved()) e.setCanPickup(net.minecraft.util.TriState.FALSE);
        });
        NeoForge.EVENT_BUS.addListener(net.neoforged.neoforge.event.entity.player.PlayerWakeUpEvent.class, e -> firePlayer(e.getEntity(), legacybridge.v1122.net.minecraftforge.event.entity.player.PlayerWakeUpEvent::new));
        // 1.12.2's "a client joined" (mods send it their dimensions and settings), before the player events
        NeoForge.EVENT_BUS.addListener(net.neoforged.neoforge.event.entity.player.PlayerEvent.PlayerLoggedInEvent.class, e -> {
            if (e.getEntity() instanceof net.minecraft.server.level.ServerPlayer sp)
                legacybridge.v1122.net.minecraftforge.common.ForgeHooks.legacyBridgePost(new legacybridge.v1122.net.minecraftforge.fml.common.network.FMLNetworkEvent.ServerConnectionFromClientEvent(LegacyMenus.player(sp).field_71135_a));
            if (e.getEntity() instanceof net.minecraft.server.level.ServerPlayer sp)
                legacybridge.v1122.net.minecraftforge.fml.common.network.NetworkRegistry.INSTANCE.legacyBridgeHandshake(LegacyMenus.player(sp));
        });
        // FML's player events (ProjectE sends its EMC values and knowledge at login)
        NeoForge.EVENT_BUS.addListener(net.neoforged.neoforge.event.entity.player.PlayerEvent.PlayerLoggedInEvent.class, e -> firePlayer(e.getEntity(), lp -> new legacybridge.v1122.net.minecraftforge.fml.common.gameevent.PlayerEvent.PlayerLoggedInEvent(lp)));
        NeoForge.EVENT_BUS.addListener(net.neoforged.neoforge.event.entity.player.PlayerEvent.PlayerLoggedOutEvent.class, e -> firePlayer(e.getEntity(), lp -> new legacybridge.v1122.net.minecraftforge.fml.common.gameevent.PlayerEvent.PlayerLoggedOutEvent(lp)));
        NeoForge.EVENT_BUS.addListener(net.neoforged.neoforge.event.entity.player.PlayerEvent.PlayerRespawnEvent.class, e -> firePlayer(e.getEntity(), lp -> new legacybridge.v1122.net.minecraftforge.fml.common.gameevent.PlayerEvent.PlayerRespawnEvent(lp, e.isEndConquered())));
        NeoForge.EVENT_BUS.addListener(net.neoforged.neoforge.event.entity.player.PlayerEvent.PlayerChangedDimensionEvent.class, e -> firePlayer(e.getEntity(), lp -> new legacybridge.v1122.net.minecraftforge.fml.common.gameevent.PlayerEvent.PlayerChangedDimensionEvent(lp, LegacyDimensions.numberOf(e.getFrom()), LegacyDimensions.numberOf(e.getTo()))));
        if (net.neoforged.fml.loading.FMLEnvironment.getDist() == net.neoforged.api.distmarker.Dist.CLIENT)
            modBus.addListener(net.neoforged.neoforge.client.event.RegisterMenuScreensEvent.class, LegacyScreen::register);
        if (net.neoforged.fml.loading.FMLEnvironment.getDist() == net.neoforged.api.distmarker.Dist.CLIENT)
            // 1.12.2 made a new EntityPlayerSP per join, so mods' AttachCapabilitiesEvent (ProjectE's knowledge) reaches it; the one made at startup asked too early
            NeoForge.EVENT_BUS.addListener(net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent.LoggingIn.class,
                    e -> legacybridge.v1122.net.minecraft.client.Minecraft.func_71410_x().field_71439_g = legacybridge.v1122.net.minecraft.client.entity.EntityPlayerSP.legacyBridgeCreate());
        if (net.neoforged.fml.loading.FMLEnvironment.getDist() == net.neoforged.api.distmarker.Dist.CLIENT) {
            modBus.addListener(net.neoforged.neoforge.client.event.RegisterColorHandlersEvent.BlockTintSources.class, LegacyScreen::registerTints);
            modBus.addListener(net.neoforged.neoforge.client.event.RegisterColorHandlersEvent.ItemTintSources.class, LegacyScreen::registerItemTints);
            if (!"false".equals(System.getProperty("legacybridge.looks"))) { // D20 looks: blocks drawn as their 1.12.2 actual state (-Plooks=false turns it off)
                modBus.addListener(net.neoforged.neoforge.client.event.ModelEvent.RegisterStandalone.class, LegacyLooks::registerStandalone);
                modBus.addListener(net.neoforged.neoforge.client.event.ModelEvent.ModifyBakingResult.class, LegacyLooks::wrap);
                modBus.addListener(net.neoforged.neoforge.client.event.ModelEvent.BakingCompleted.class, LegacyLooks::bakingCompleted);
            }
            modBus.addListener(net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent.class, LegacyKeys::register);
            NeoForge.EVENT_BUS.addListener(net.neoforged.neoforge.event.tick.PlayerTickEvent.Pre.class, e -> LegacyPlayerTick.Client.tick(e.getEntity(), true));
            NeoForge.EVENT_BUS.addListener(net.neoforged.neoforge.event.tick.PlayerTickEvent.Post.class, e -> LegacyPlayerTick.Client.tick(e.getEntity(), false));
            NeoForge.EVENT_BUS.addListener(net.neoforged.neoforge.client.event.MovementInputUpdateEvent.class, LegacyPlayerTick.Client::input);
            NeoForge.EVENT_BUS.addListener(net.neoforged.neoforge.client.event.ScreenEvent.Init.Post.class, LegacyClientEvents::screenInit);
            NeoForge.EVENT_BUS.addListener(net.neoforged.neoforge.client.event.ViewportEvent.ComputeFogColor.class, LegacyClientEvents::fogColor);
            NeoForge.EVENT_BUS.addListener(net.neoforged.neoforge.client.event.ViewportEvent.RenderFog.class, LegacyClientEvents::fog);
            NeoForge.EVENT_BUS.addListener(net.neoforged.neoforge.client.event.ExtractBlockScreenEffectEvent.class, LegacyClientEvents::overlay);
            NeoForge.EVENT_BUS.addListener(net.neoforged.neoforge.client.event.ScreenEvent.Render.Post.class, LegacyClientEvents::screenRender);
            NeoForge.EVENT_BUS.addListener(net.neoforged.neoforge.client.event.ScreenEvent.MouseButtonPressed.Pre.class, LegacyClientEvents::screenClick);
            modBus.addListener(net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent.class, LegacyArmorLooks::register);
            modBus.addListener(net.neoforged.neoforge.client.event.RegisterFluidModelsEvent.class, LegacyFluids.Client::register);
            modBus.addListener(net.neoforged.neoforge.client.event.RegisterItemModelsEvent.class, LegacyItemModel::register);
            modBus.addListener(net.neoforged.neoforge.client.event.RegisterItemModelsEvent.class, LegacyBuiltinItem::register);
            // D20 TESRs: 1.12.2 tile entity renderers draw the bridge block entities they're bound to
            modBus.addListener(net.neoforged.neoforge.client.event.EntityRenderersEvent.RegisterRenderers.class, LegacyTesr::register);
            modBus.addListener(net.neoforged.neoforge.client.event.RegisterRenderPipelinesEvent.class, LegacySkyRender::registerPipelines);
            modBus.addListener(net.neoforged.neoforge.client.event.RegisterPictureInPictureRenderersEvent.class, LegacyViewRender::register);
            modBus.addListener(net.neoforged.neoforge.client.event.RegisterCustomEnvironmentEffectRendererEvent.class, LegacySkyRender::register);
            container.registerConfig(net.neoforged.fml.config.ModConfig.Type.CLIENT, LegacyPortalView.SPEC); // config/legacybridge-client.toml
            NeoForge.EVENT_BUS.addListener(net.neoforged.neoforge.client.event.FrameGraphSetupEvent.class, LegacyPortalView::setupFrame);
            modBus.addListener(net.neoforged.neoforge.client.event.RegisterGuiLayersEvent.class, e -> e.registerAboveAll(net.minecraft.resources.Identifier.fromNamespaceAndPath("legacybridge", "hud"), LegacyHud::render));
            NeoForge.EVENT_BUS.addListener(net.neoforged.neoforge.client.event.ComputeFovModifierEvent.class, LegacyHud::fov);
            NeoForge.EVENT_BUS.addListener(net.neoforged.neoforge.client.event.RenderPlayerEvent.Pre.class, LegacyPlayerLooks::before);
            NeoForge.EVENT_BUS.addListener(net.neoforged.neoforge.client.event.RenderPlayerEvent.Post.class, LegacyPlayerLooks::after);
            NeoForge.EVENT_BUS.addListener(net.neoforged.neoforge.client.event.RenderHandEvent.class, LegacyPlayerLooks::hand);
            NeoForge.EVENT_BUS.addListener(net.neoforged.neoforge.client.event.RenderFrameEvent.Pre.class, e -> LegacyHud.frameStart(e.getPartialTick()));
            NeoForge.EVENT_BUS.addListener(net.neoforged.neoforge.client.event.RenderFrameEvent.Post.class, e -> LegacyHud.frameEnd());
            NeoForge.EVENT_BUS.addListener(net.neoforged.neoforge.client.event.lifecycle.ClientStoppedEvent.class, e -> LegacyExit.onClientStopped());
            NeoForge.EVENT_BUS.addListener(net.neoforged.neoforge.client.event.ViewportEvent.ComputeFov.class, LegacyHud::computeFov);
            NeoForge.EVENT_BUS.addListener(net.neoforged.neoforge.client.event.SubmitCustomGeometryEvent.class, LegacyWorldLast::onSubmit);
            modBus.addListener(net.neoforged.neoforge.client.event.EntityRenderersEvent.RegisterRenderers.class, LegacyEntityRenderer::register);
            // D20: after every client resource load, legacy reload listeners run again (IC2 loads its strings there)
            modBus.addListener(net.neoforged.neoforge.client.event.AddClientReloadListenersEvent.class, e -> e.addListener(
                    net.minecraft.resources.Identifier.fromNamespaceAndPath("legacybridge", "legacy_resources"),
                    (net.minecraft.server.packs.resources.ResourceManagerReloadListener) rm -> { LegacyClientAssets.restitch(); LegacyClientAssets.rebake(); legacybridge.v1122.net.minecraft.client.Minecraft.func_71410_x().legacyBridgeResourcesReloaded(); LegacyClientAssets.restitch(); }));
            NeoForge.EVENT_BUS.addListener(net.neoforged.neoforge.client.event.ClientTickEvent.Pre.class, e -> LegacyNetwork.Client.tick(true));
            NeoForge.EVENT_BUS.addListener(net.neoforged.neoforge.client.event.sound.PlaySoundEvent.class, LegacySounds::onPlay);
            // Forge's KeyInputEvent: ProjectE's armour toggle and other mods read their KeyBinding.isPressed() from it
            NeoForge.EVENT_BUS.addListener(net.neoforged.neoforge.client.event.InputEvent.Key.class, e -> legacybridge.v1122.net.minecraftforge.common.ForgeHooks.legacyBridgePost(new legacybridge.v1122.net.minecraftforge.fml.common.gameevent.InputEvent.KeyInputEvent()));
            NeoForge.EVENT_BUS.addListener(net.neoforged.neoforge.event.entity.player.ItemTooltipEvent.class, LegacyTooltips::onTooltip); // Forge's ItemTooltipEvent for legacy handlers
            NeoForge.EVENT_BUS.addListener(net.neoforged.neoforge.client.event.RenderTooltipEvent.GatherComponents.class, LegacyTooltipDraw::gather); // Forge's RenderTooltipEvent.Post*: Thaumcraft's aspects
            modBus.addListener(net.neoforged.neoforge.client.event.RegisterClientTooltipComponentFactoriesEvent.class, LegacyTooltipDraw::register); // not a lambda here: its types would load on a server
            NeoForge.EVENT_BUS.addListener(net.neoforged.neoforge.client.event.ExtractBlockOutlineRenderStateEvent.class, e -> { if (LegacyWorldLast.hideOutline) e.setCanceled(true); });
            NeoForge.EVENT_BUS.addListener(net.neoforged.neoforge.client.event.ClientTickEvent.Post.class, e -> LegacyNetwork.Client.tick(false));
        }
        // the release jar leaves the test classes out (build.gradle): name them only behind their own switch
        if (Boolean.getBoolean("legacybridge.showcase")) {
            NeoForge.EVENT_BUS.addListener(net.neoforged.neoforge.event.server.ServerStartedEvent.class, e -> LegacyShowcase.onServerStarted(e.getServer()));
            NeoForge.EVENT_BUS.addListener(net.neoforged.neoforge.event.entity.player.PlayerEvent.PlayerLoggedInEvent.class, e -> LegacyShowcase.onPlayerJoin(e.getEntity()));
        }
        if (Boolean.getBoolean("legacybridge.showcase") && net.neoforged.fml.loading.FMLEnvironment.getDist() == net.neoforged.api.distmarker.Dist.CLIENT)
            NeoForge.EVENT_BUS.addListener(net.neoforged.neoforge.client.event.ClientTickEvent.Post.class, LegacyShowcaseClient::tick);
        if (Boolean.getBoolean("legacybridge.mpTest")) { // tools/scripts/multiplayer.sh: a dedicated server and a real client joining it
            if (net.neoforged.fml.loading.FMLEnvironment.getDist() == net.neoforged.api.distmarker.Dist.CLIENT) {
                NeoForge.EVENT_BUS.addListener(net.neoforged.neoforge.client.event.ClientTickEvent.Post.class, LegacyMultiplayerTest.Client::tick);
                NeoForge.EVENT_BUS.addListener(net.neoforged.neoforge.client.event.ClientChatReceivedEvent.System.class, LegacyMultiplayerTest.Client::chat);
            } else {
                NeoForge.EVENT_BUS.addListener(net.neoforged.neoforge.event.entity.player.PlayerEvent.PlayerLoggedInEvent.class, e -> LegacyMultiplayerTest.onLogin(e.getEntity()));
                NeoForge.EVENT_BUS.addListener(net.neoforged.neoforge.event.tick.ServerTickEvent.Post.class, e -> LegacyMultiplayerTest.onServerTick(e.getServer()));
            }
        }
        modBus.addListener(net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent.class, LegacyNetwork::register); // D20 channels
        modBus.addListener(net.neoforged.neoforge.network.event.RegisterConfigurationTasksEvent.class, e -> e.register(new LegacyNetwork.SendIds(e.getListener())));
        modBus.addListener(net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent.class, LegacyFluidHandler::register); // D20 fluid bridge
        modBus.addListener(net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent.class, LegacyItemFluids::register);
        modBus.addListener(net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent.class, LegacyItemHandler::register); // hoppers and pipes reach legacy machines
        modBus.addListener(net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent.class, LegacyEnergyHandler::register); // modern cables and machines reach legacy FE blocks
        if (Boolean.getBoolean("legacybridge.smokeTest")) modBus.addListener(net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent.class, LegacySmokeEnergyConverters::register); // a modern FE machine for the smoke
        // D20: real players stand in their legacy world's player list (mods send machine data to players in range)
        NeoForge.EVENT_BUS.addListener(net.neoforged.neoforge.event.tick.PlayerTickEvent.Post.class, e -> {
            if (e.getEntity() instanceof net.minecraft.server.level.ServerPlayer sp) LegacyMenus.player(sp);
        });
        // Forge's EntityMountEvent (the Aether's mount advancement) and PlayerEvent.Visibility (its invisibility cape)
        NeoForge.EVENT_BUS.addListener(net.neoforged.neoforge.event.entity.EntityMountEvent.class, e -> {
            if (e.getLevel().isClientSide() || !e.isMounting()) return;
            var rider = LegacyBridgeEntity.legacyOf(e.getEntityMounting());
            var mount = LegacyBridgeEntity.legacyOf(e.getEntityBeingMounted());
            if (rider == null || mount == null) return;
            var legacy = new legacybridge.v1122.net.minecraftforge.event.entity.EntityMountEvent(rider, mount);
            if (legacybridge.v1122.net.minecraftforge.common.ForgeHooks.legacyBridgePost(legacy)) e.setCanceled(true);
        });
        NeoForge.EVENT_BUS.addListener(net.neoforged.neoforge.event.entity.living.LivingEvent.LivingVisibilityEvent.class, e -> {
            if (!(e.getEntity() instanceof net.minecraft.server.level.ServerPlayer sp)) return;
            var legacy = new legacybridge.v1122.net.minecraftforge.event.entity.player.PlayerEvent.Visibility(LegacyMenus.player(sp));
            legacybridge.v1122.net.minecraftforge.common.ForgeHooks.legacyBridgePost(legacy);
            e.modifyVisibility(legacy.getVisibilityModifier());
        });
        NeoForge.EVENT_BUS.addListener(net.neoforged.neoforge.event.entity.player.PlayerEvent.PlayerLoggedInEvent.class, e -> {
            if (e.getEntity() instanceof net.minecraft.server.level.ServerPlayer sp) LegacyAdvancements.join(sp);
        });
        // D20 player motion: Forge 1.12.2's PlayerTickEvent on both sides, with the player's motion shared
        NeoForge.EVENT_BUS.addListener(net.neoforged.neoforge.event.tick.PlayerTickEvent.Pre.class, e -> LegacyPlayerTick.onServer(e.getEntity(), true));
        NeoForge.EVENT_BUS.addListener(net.neoforged.neoforge.event.tick.PlayerTickEvent.Post.class, e -> LegacyPlayerTick.onServer(e.getEntity(), false));
        NeoForge.EVENT_BUS.addListener(net.neoforged.neoforge.event.entity.player.PlayerEvent.PlayerLoggedOutEvent.class, e -> { LegacyPlayerCaps.save(e.getEntity()); LegacyMenus.player(e.getEntity()).leave(); });
        NeoForge.EVENT_BUS.addListener(net.neoforged.neoforge.event.entity.player.PlayerEvent.SaveToFile.class, e -> LegacyPlayerCaps.save(e.getEntity()));
        NeoForge.EVENT_BUS.addListener(net.neoforged.neoforge.event.entity.player.PlayerEvent.Clone.class, e -> { // death: the new player keeps what mods attached to the old one
            LegacyPlayerCaps.save(e.getOriginal());
            if (LegacyPlayerCaps.SAVED != null && e.getOriginal().hasData(LegacyPlayerCaps.SAVED)) e.getEntity().setData(LegacyPlayerCaps.SAVED, e.getOriginal().getData(LegacyPlayerCaps.SAVED));
            LegacyCombat.cloned(e); // after the copy: the handlers see both
        });
        NeoForge.EVENT_BUS.addListener(ServerStartedEvent.class, e -> LegacyDimensions.started(e.getServer()));
        NeoForge.EVENT_BUS.addListener(net.neoforged.neoforge.event.tick.ServerTickEvent.Post.class, e -> { if (e.getServer().getTickCount() % 100 == 0) LegacyDimensions.unloadEmpty(e.getServer()); });
        NeoForge.EVENT_BUS.addListener(ServerStoppingEvent.class, e -> run(Phase.SERVER_STOPPING));
        if (Boolean.getBoolean("legacybridge.smokeTest")) {
            NeoForge.EVENT_BUS.addListener(net.neoforged.neoforge.event.server.ServerAboutToStartEvent.class, e -> LegacySpawner.remember());
            NeoForge.EVENT_BUS.addListener(LegacyBridgeMod::onServerStarted);
        }
    }

    /**
     * Spike criterion 2 evidence: place every bridge block in the world and read it back. Reported per
     * legacy mod as step "placeBlock" (ok only if all of that mod's blocks placed), plus per block id.
     */
    private static java.util.Map<String, String> placeBridgeBlocks(net.minecraft.server.level.ServerLevel level) {
        var results = new java.util.TreeMap<String, String>();
        var perMod = new java.util.TreeMap<String, String>();
        int i = 0;
        // the kept world: what the last run placed has flowed and spread around the row, and its updates break what stands beside it (a candle)
        for (var p : net.minecraft.core.BlockPos.betweenClosed(-2, level.getMaxY() - 4, -2, 2 * LegacyRegistration.blocks().size() + 2, level.getMaxY(), 2))
            if (!level.getBlockState(p).isAir()) level.setBlock(p, net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(), 2);
        for (var e : LegacyRegistration.blocks().entrySet()) {
            var block = e.getValue();
            var id = net.minecraft.core.registries.BuiltInRegistries.BLOCK.getKey(block);
            var pos = new net.minecraft.core.BlockPos(2 * i++, level.getMaxY() - 2, 0);
            String result;
            try {
                // clear what the last run left (the world is kept): some blocks put another in their place when removed, Thaumcraft's infernal furnace lava
                for (int n = 0; n < 3 && !level.getBlockState(pos).isAir(); n++) level.setBlock(pos, net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(), 2);
                level.setBlock(pos, block.defaultBlockState(), 3);
                // some take themselves away in their own onBlockAdded, as in 1.12.2 (Thaumcraft's condenser lattice off a condenser): those are read back without it
                if (level.getBlockState(pos).isAir()) level.setBlock(pos, block.defaultBlockState(), 3 | net.minecraft.world.level.block.Block.UPDATE_SKIP_ON_PLACE);
                var got = level.getBlockState(pos).getBlock();
                result = got == block ? null : "read back " + got + " at " + pos + " (neighbours " + level.getBlockState(pos.west(2)).getBlock() + ", " + level.getBlockState(pos.east(2)).getBlock() + ")";
                // D15 loot tables: breaking it must drop its own item (if it has one). Plain bridged blocks drop what
                // their legacy block says (IC2 foam: nothing, leaves: a sapling now and then), so only the rest is checked.
                var item = block.asItem();
                boolean legacyDrops = block instanceof LegacyBridgeBlock && !(block instanceof LegacyBridgeEntityBlock);
                if (result == null && item != net.minecraft.world.item.Items.AIR && !legacyDrops) {
                    var drops = net.minecraft.world.level.block.Block.getDrops(level.getBlockState(pos), level, pos, null);
                    if (drops.isEmpty() || drops.get(0).getItem() != item) result = "drops " + drops + ", expected " + item;
                }
                // variants beyond legacy's 16 block metas (IC2 machines): the highest one places and drops as itself
                if (result == null && block instanceof LegacyBridgeBlock lb && lb.maxMeta() > 15) {
                    level.setBlock(pos, lb.defaultBlockState().setValue(lb.meta(), lb.maxMeta()), 3);
                    var drops = net.minecraft.world.level.block.Block.getDrops(level.getBlockState(pos), level, pos, null);
                    if (drops.isEmpty() || LegacyContent.metaOf(drops.get(0)) != lb.maxMeta())
                        result = "variant " + lb.maxMeta() + " drops " + drops;
                }
            } catch (RuntimeException ex) {
                result = ex.toString();
            }
            results.put(id.toString(), result == null ? "ok" : result);
            String modId = ((legacybridge.facade.registry.LegacyRegistry<?>) legacybridge.v1122.net.minecraftforge.fml.common.registry.ForgeRegistries.BLOCKS)
                    .ownerOf(((legacybridge.v1122.net.minecraft.block.Block) e.getKey()).getRegistryName());
            if (result != null) perMod.put(modId, id + ": " + result);
            else perMod.putIfAbsent(modId, null);
        }
        perMod.forEach((modId, err) -> LegacyStatus.report(modId, "placeBlock", err));
        LOG.info("SMOKE: placed {} bridge block(s): {}", results.size(), results);
        return results;
    }

    private static void run(Phase phase) {
        LegacyLifecycle.runPhase(phase).forEach((modId, error) -> LegacyStatus.report(modId, phase.step, error));
    }

    /** A chunk forced this tick can't hold entities until the level has ticked: load the ones sections drop or spawn things in at once (IC2 530..575, Tinkers' slimes 540..567). */
    private static void smokeEntityChunks(net.minecraft.server.level.ServerLevel level) {
        for (int cx = 32; cx <= 36; cx++) for (int cz = 32; cz <= 36; cz++) level.setChunkForced(cx, cz, true);
        level.setChunkForced(40, 40, true); // LegacySmokeGraviSuite's spot: its tools drop things
        for (int i = 0; i < 500; i++) {
            level.tick(() -> true);
            while (level.getChunkSource().pollTask()) {} // finished chunk loads
            boolean ready = level.isPositionEntityTicking(new net.minecraft.core.BlockPos(640, 64, 640));
            for (int cx = 32; cx <= 36; cx++) for (int cz = 32; cz <= 36; cz++) ready &= level.isPositionEntityTicking(new net.minecraft.core.BlockPos(cx << 4, 64, cz << 4));
            if (ready) { LOG.info("smoke: entity chunks ready after {} ticks", i + 1); return; }
            try { Thread.sleep(10); } catch (InterruptedException e) { return; }
        }
        LOG.warn("smoke: entity chunks not ready after 500 ticks");
    }

    /** What a section takes from another: a chunk "worldgen" made, the area "drops" keeps loaded, pipes "buildcraft" lays. */
    private static final java.util.Map<String, String> SMOKE_NEEDS = java.util.Map.of("thaumcraft", "worldgen", "fixes", "drops", "chickens", "buildcraft");

    /** Whether the smoke run includes this section: all of them, or those asked for and what they need. */
    private static boolean smokes(String name) {
        return LegacyMpTimeline.section(name) || SMOKE_NEEDS.entrySet().stream().anyMatch(e -> e.getValue().equals(name) && LegacyMpTimeline.section(e.getKey()));
    }

    private static void onServerStarted(ServerStartedEvent event) {
        var server = event.getServer();
        var placed = placeBridgeBlocks(server.overworld());
        if (LegacyMpTimeline.SECTIONS.isEmpty()) try { // the client asset generation, timed here too (it runs on the render thread while the game loads)
            LegacyClientAssets.generate(net.neoforged.fml.loading.FMLPaths.GAMEDIR.get().resolve("legacybridge").resolve("smoke-assets"));
        } catch (Exception ex) { LOG.error("SMOKE: client assets failed", ex); }
        // D16: let IC2 machines run for a while before reporting
        if (server instanceof net.minecraft.server.dedicated.DedicatedServer ds) ds.setPauseWhenEmptySeconds(-1); // an empty server sleeps after 60 s: the smoke runs longer than that
        if (LegacySmokeIc2Classic.loaded()) { // the Classic set (D21): the Experimental-based sections below don't apply
            LegacySmokeIc2Classic.run(server.overworld());
            if (LegacySmokeIc2Classic.RESULT.containsKey("status")) { writeReport(server, placed); return; } // setup failed
            LegacySmokeIridium.run(server); // Iridium Source also supports Classic (its ore washer/centrifuge recipes are Experimental-only, recorded not failed)
            int[] t = {0};
            NeoForge.EVENT_BUS.addListener(net.neoforged.neoforge.event.tick.ServerTickEvent.Post.class, e -> {
                LegacySmokeIc2Classic.tick(server.overworld(), t[0] + 1);
                if (++t[0] == LegacySmokeIc2Classic.TICKS) { LegacySmokeIc2Classic.finish(server.overworld()); LegacySmokeIridium.finish(); writeReport(server, placed); }
            });
            return;
        }
        smokeEntityChunks(server.overworld());
        if (smokes("network")) LegacySmokeNetwork.start(server.overworld());
        if (smokes("worldgen")) LegacySmokeWorldGen.start(server.overworld());
        if (smokes("entities")) LegacySmokeEntities.start(server.overworld());
        if (smokes("mobs")) LegacySmokeMobs.start(server.overworld());
        if (smokes("events")) LegacySmokeEvents.start(server.overworld());
        if (smokes("boats")) LegacySmokeBoats.start(server.overworld());
        if (smokes("fluids")) LegacySmokeFluids.start(server.overworld());
        if (smokes("reactor")) LegacySmokeReactor.start(server.overworld());
        if (smokes("buildcraft")) LegacySmokeBuildCraft.start(server.overworld());
        if (smokes("tinkers")) LegacySmokeTinkers.run(server.overworld());
        if (smokes("rendering")) LegacySmokeRendering.run();
        if (smokes("ic2")) LegacySmokeIc2.run(server.overworld());
        if (smokes("gravisuite")) LegacySmokeGraviSuite.run(server.overworld());
        if (smokes("compactsolars")) LegacySmokeCompactSolars.run(server.overworld());
        if (smokes("iridiumsource")) LegacySmokeIridium.run(server);
        if (smokes("enderstorage")) LegacySmokeEnderStorage.run(server.overworld());
        if (smokes("energyconverters")) LegacySmokeEnergyConverters.run(server.overworld());
        if (smokes("projecte")) LegacySmokeProjectE.run(server.overworld());
        if (smokes("thaumcraft")) LegacySmokeThaumcraft.run(server.overworld());
        if (smokes("chickens")) LegacySmokeChickens.run(server.overworld());
        if (smokes("hatchery")) LegacySmokeHatchery.run(server.overworld());
        if (smokes("openblocks")) LegacySmokeOpenBlocks.run(server.overworld());
        if (smokes("wireless")) LegacySmokeWireless.run(server.overworld());
        if (smokes("chickenbones")) LegacySmokeChickenBones.run(server.overworld());
        if (smokes("mystcraft")) LegacySmokeMystcraft.run(server.overworld());
        if (smokes("mocreatures")) LegacySmokeMoCreatures.run(server.overworld());
        if (smokes("logisticspipes")) LegacySmokeLogisticsPipes.run(server.overworld());
        if (smokes("portalgun")) LegacySmokePortalGun.start(server.overworld());
        if (smokes("dimensions")) LegacySmokeDimensions.start(server);
        if (smokes("aetherItems")) LegacySmokeAetherItems.start(server.overworld());
        if (smokes("aetherDungeons")) LegacySmokeAetherDungeons.start(server);
        if (smokes("aetherPlayer")) LegacySmokeAetherPlayer.start(server.overworld());
        if (smokes("unidict")) LegacySmokeUniDict.run(server);
        if (smokes("drops")) LegacySmokeDrops.run(server.overworld());
        if (smokes("machineSweep")) LegacySmokeMachineSweep.start(server.overworld());
        if (!smokes("machines") || LegacySmokeMachines.start(server.overworld())) {
            // the sections that need no running time finish as soon as their area can hold entities, when nothing else was asked for
            boolean quick = !LegacyMpTimeline.SECTIONS.isEmpty() && java.util.Set.of("fixes", "drops", "recipes", "rendering", "unidict").containsAll(LegacyMpTimeline.SECTIONS);
            int[] ticks = {0};
            NeoForge.EVENT_BUS.addListener(net.neoforged.neoforge.event.tick.ServerTickEvent.Post.class, e -> {
                if (smokes("entities")) LegacySmokeEntities.tick();
                if (smokes("mobs")) LegacySmokeMobs.tick();
                if (smokes("events")) LegacySmokeEvents.tick();
                if (smokes("boats")) LegacySmokeBoats.tick();
                if (smokes("fluids")) LegacySmokeFluids.tick();
                if (smokes("reactor")) LegacySmokeReactor.tick();
                if (smokes("buildcraft")) LegacySmokeBuildCraft.tick();
                if (smokes("machineSweep")) LegacySmokeMachineSweep.tick();
                if (smokes("ic2")) LegacySmokeIc2.tick();
                if (smokes("compactsolars")) LegacySmokeCompactSolars.tick();
                if (smokes("energyconverters")) LegacySmokeEnergyConverters.tick();
                if (smokes("projecte")) LegacySmokeProjectE.tick();
                if (smokes("chickens")) LegacySmokeChickens.tick(ticks[0]);
                if (smokes("hatchery")) LegacySmokeHatchery.tick();
                if (smokes("openblocks")) LegacySmokeOpenBlocks.tick(); if (smokes("wireless")) LegacySmokeWireless.tick(); if (smokes("chickenbones")) LegacySmokeChickenBones.tick();
                if (smokes("logisticspipes")) LegacySmokeLogisticsPipes.tick();
                if (smokes("portalgun")) LegacySmokePortalGun.tick();
                if (smokes("aetherItems")) LegacySmokeAetherItems.tick();
                if (++ticks[0] == LegacySmokeMachines.TICKS || quick && ticks[0] >= 40 && ticks[0] < LegacySmokeMachines.TICKS && server.overworld().isPositionEntityTicking(LegacySmokeDrops.BASE)) {
                    if (quick) ticks[0] = LegacySmokeMachines.TICKS; // once
                     if (smokes("entities")) LegacySmokeEntities.finish(); if (smokes("mobs")) LegacySmokeMobs.finish(); if (smokes("events")) LegacySmokeEvents.finish(); if (smokes("boats")) LegacySmokeBoats.finish(); if (smokes("fluids")) LegacySmokeFluids.finish(); if (smokes("reactor")) LegacySmokeReactor.finish(); if (smokes("buildcraft")) LegacySmokeBuildCraft.finish(); if (smokes("tinkers")) LegacySmokeTinkers.finish(); if (smokes("machineSweep")) LegacySmokeMachineSweep.finish(); if (smokes("ic2")) LegacySmokeIc2.finish(); if (smokes("compactsolars")) LegacySmokeCompactSolars.finish(); if (smokes("iridiumsource")) LegacySmokeIridium.finish(); if (smokes("enderstorage")) LegacySmokeEnderStorage.finish(); if (smokes("energyconverters")) LegacySmokeEnergyConverters.finish(); if (smokes("projecte")) LegacySmokeProjectE.finish(); if (smokes("machines")) LegacySmokeMachines.finish(); if (smokes("thaumcraft")) LegacySmokeThaumcraft.finish(); if (smokes("chickens")) LegacySmokeChickens.finish(); if (smokes("hatchery")) LegacySmokeHatchery.finish(); if (smokes("openblocks")) LegacySmokeOpenBlocks.finish(); if (smokes("wireless")) LegacySmokeWireless.finish(); if (smokes("chickenbones")) LegacySmokeChickenBones.finish(); if (smokes("mystcraft")) LegacySmokeMystcraft.finish(server); if (smokes("logisticspipes")) LegacySmokeLogisticsPipes.finish(); if (smokes("portalgun")) LegacySmokePortalGun.finish(); if (smokes("dimensions")) LegacySmokeDimensions.finish(); if (smokes("aetherItems")) LegacySmokeAetherItems.finish(); if (smokes("aetherDungeons")) LegacySmokeAetherDungeons.finish(); if (smokes("aetherPlayer")) LegacySmokeAetherPlayer.finish(); if (smokes("drops")) LegacySmokeDrops.finish(server.overworld()); if (smokes("fixes")) LegacySmokeFixes.finish(server.overworld()); if (smokes("network")) LegacySmokeNetwork.finish(); if (smokes("worldgen")) LegacySmokeWorldGen.finish(); if (smokes("recipes")) LegacySmokeRecipes.run(server); writeReport(server, placed); }
            });
            return;
        }
        writeReport(server, placed);
    }

    /**
     * Smoke-test mode: write a machine-readable report of how far each legacy mod got and which
     * unimplemented legacy APIs were hit, then stop. Checked by `./gradlew :backend:smokeTest`.
     */
    private static void writeReport(net.minecraft.server.MinecraftServer server, java.util.Map<String, String> placed) {
        var report = new com.google.gson.JsonObject();
        report.addProperty("time", Instant.now().toString());
        report.addProperty("serverStarted", true);
        var savedTiles = LegacySmokeSavedTiles.run(server.overworld()); // the settings of every machine still standing
        var gson = new com.google.gson.GsonBuilder().setPrettyPrinting().create();
        report.add("legacyMods", gson.toJsonTree(LegacyStatus.snapshot()));
        report.add("stubHits", gson.toJsonTree(legacybridge.facade.Stub.hits()));
        report.add("bridged", gson.toJsonTree(LegacyRegistration.bridgedCounts()));
        report.add("savedTiles", gson.toJsonTree(savedTiles));
        report.add("placedBlocks", gson.toJsonTree(placed));
        report.add("machines", gson.toJsonTree(LegacySmokeMachines.RESULT));
        report.add("network", gson.toJsonTree(LegacySmokeNetwork.RESULT));
        report.add("worldgen", gson.toJsonTree(LegacySmokeWorldGen.RESULT));
        report.add("recipes", gson.toJsonTree(LegacySmokeRecipes.RESULT));
        report.add("entities", gson.toJsonTree(LegacySmokeEntities.RESULT));
        report.add("mocreatures", gson.toJsonTree(LegacySmokeMoCreatures.RESULT));
        report.add("mobs", gson.toJsonTree(LegacySmokeMobs.RESULT));
        report.add("events", gson.toJsonTree(LegacySmokeEvents.RESULT));
        report.add("boats", gson.toJsonTree(LegacySmokeBoats.RESULT));
        report.add("fluids", gson.toJsonTree(LegacySmokeFluids.RESULT));
        report.add("reactor", gson.toJsonTree(LegacySmokeReactor.RESULT));
        report.add("buildcraft", gson.toJsonTree(LegacySmokeBuildCraft.RESULT));
        report.add("tinkers", gson.toJsonTree(LegacySmokeTinkers.RESULT));
        report.add("rendering", gson.toJsonTree(LegacySmokeRendering.RESULT));
        report.add("ic2", gson.toJsonTree(LegacySmokeIc2.RESULT));
        report.add("gravisuite", gson.toJsonTree(LegacySmokeGraviSuite.RESULT));
        report.add("compactsolars", gson.toJsonTree(LegacySmokeCompactSolars.RESULT));
        report.add("iridiumsource", gson.toJsonTree(LegacySmokeIridium.RESULT));
        report.add("enderstorage", gson.toJsonTree(LegacySmokeEnderStorage.RESULT));
        report.add("projecte", gson.toJsonTree(LegacySmokeProjectE.RESULT));
        report.add("thaumcraft", gson.toJsonTree(LegacySmokeThaumcraft.RESULT));
        report.add("chickens", gson.toJsonTree(LegacySmokeChickens.RESULT));
        report.add("hatchery", gson.toJsonTree(LegacySmokeHatchery.RESULT));
        report.add("openblocks", gson.toJsonTree(LegacySmokeOpenBlocks.RESULT));
        report.add("wireless", gson.toJsonTree(LegacySmokeWireless.RESULT));
        report.add("chickenbones", gson.toJsonTree(LegacySmokeChickenBones.RESULT));
        report.add("logisticspipes", gson.toJsonTree(LegacySmokeLogisticsPipes.RESULT));
        report.add("mystcraft", gson.toJsonTree(LegacySmokeMystcraft.RESULT));
        report.add("portalgun", gson.toJsonTree(LegacySmokePortalGun.RESULT));
        report.add("dimensions", gson.toJsonTree(LegacySmokeDimensions.RESULT));
        report.add("aetherItems", gson.toJsonTree(LegacySmokeAetherItems.RESULT));
        report.add("aetherDungeons", gson.toJsonTree(LegacySmokeAetherDungeons.RESULT));
        report.add("aetherPlayer", gson.toJsonTree(LegacySmokeAetherPlayer.RESULT));
        report.add("unidict", gson.toJsonTree(LegacySmokeUniDict.RESULT));
        report.add("drops", gson.toJsonTree(LegacySmokeDrops.RESULT));
        report.add("fixes", gson.toJsonTree(LegacySmokeFixes.RESULT));
        report.add("ic2classic", gson.toJsonTree(LegacySmokeIc2Classic.RESULT));
        report.add("energyconverters", gson.toJsonTree(LegacySmokeEnergyConverters.RESULT));
        report.add("machineSweep", gson.toJsonTree(LegacySmokeMachineSweep.RESULT));
        { // what legacy recipes exist, by class (for the recipe bridge)
            java.util.Map<String, Integer> byClass = new java.util.TreeMap<>();
            for (Object r : legacybridge.v1122.net.minecraftforge.fml.common.registry.ForgeRegistries.RECIPES.getValues()) byClass.merge(r.getClass().getName(), 1, Integer::sum);
            report.add("legacyRecipes", gson.toJsonTree(byClass));
            report.addProperty("legacySmelting", legacybridge.v1122.net.minecraft.item.crafting.FurnaceRecipes.func_77602_a().func_77599_b().size());
        }
        { // what the run left in memory: a leak shows as chunks or heap that grow from run to run
            System.gc();
            var rt = Runtime.getRuntime();
            var chunks = new java.util.TreeMap<String, Integer>();
            for (var l : server.getAllLevels()) if (l.getChunkSource().getLoadedChunksCount() > 0) chunks.put(l.dimension().identifier().toString(), l.getChunkSource().getLoadedChunksCount());
            report.addProperty("heap", (rt.totalMemory() - rt.freeMemory() >> 20) + " MB of " + (rt.maxMemory() >> 20) + ", loaded chunks " + chunks);
            LOG.info("SMOKE: heap {}", report.get("heap"));
        }
        try {
            Files.writeString(Path.of("legacybridge-smoke.json"), gson.toJson(report));
        } catch (IOException e) {
            LOG.error("could not write smoke report", e);
        }
        LOG.info("SMOKE: server started with Legacy Mods Compat loaded; stopping");
        server.halt(false);
        // UniDict (via WanionLib) runs its integrations on an Executors pool it never shuts down;
        // those non-daemon threads keep this smoke JVM alive past the report, so it would hang until
        // smoke.sh's 1700s timeout. The report is already on disk. Let the server save its world to the end, however long
        // (cut off, the next run's restart checks read half a world), then force the JVM down. `halt(0)` skips shutdown hooks so it can't hang.
        Thread forceExit = new Thread(() -> {
            try { server.getRunningThread().join(600_000); } catch (InterruptedException ignored) {}
            Runtime.getRuntime().halt(0);
        }, "legacybridge-smoke-exit");
        forceExit.setDaemon(true);
        forceExit.start();
    }

    /** Posts a 1.12.2 FML player event for a server player; a failing listener is logged, not thrown into the modern game. */
    private static void firePlayer(net.minecraft.world.entity.player.Player p, java.util.function.Function<legacybridge.v1122.net.minecraft.entity.player.EntityPlayer, legacybridge.v1122.net.minecraftforge.fml.common.eventhandler.Event> event) {
        if (p instanceof net.minecraft.server.level.ServerPlayer sp)
            legacybridge.v1122.net.minecraftforge.common.ForgeHooks.legacyBridgePost(event.apply(LegacyMenus.player(sp)));
    }

    /** Posts a 1.12.2 WorldEvent for a modern level (either side), as its legacy world; a failing listener is logged. */
    private static void fireWorld(net.minecraft.world.level.LevelAccessor level, java.util.function.Function<legacybridge.v1122.net.minecraft.world.World, legacybridge.v1122.net.minecraftforge.fml.common.eventhandler.Event> event) {
        if (level instanceof net.minecraft.world.level.Level l)
            legacybridge.v1122.net.minecraftforge.common.ForgeHooks.legacyBridgePost(event.apply(LegacyWorlds.get(l)));
    }
}
