package legacybridge.backend;

import legacybridge.facade.backend.Backend;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.AbstractSoundInstance;
import net.minecraft.client.resources.sounds.Sound;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.client.resources.sounds.TickableSoundInstance;
import net.minecraft.client.sounds.AudioStream;
import net.minecraft.client.sounds.JOrbisAudioStream;
import net.minecraft.client.sounds.LoopingAudioStream;
import net.minecraft.client.sounds.SoundBufferLibrary;
import net.minecraft.client.sounds.SoundManager;
import net.minecraft.client.sounds.WeighedSoundEvents;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.valueproviders.ConstantFloat;

import java.util.concurrent.CompletableFuture;

/**
 * Client (D20 sound): sounds a 1.12.2 mod plays itself from its own files (through Paul's SoundSystem), played by the
 * modern sound engine: one sound instance per source, streaming the mod's Ogg file.
 */
final class LegacySounds {
    private LegacySounds() {}

    /** Every legacy sound file played so far (the multiplayer test checks the treetap's). */
    static final java.util.Set<String> LOGGED = java.util.concurrent.ConcurrentHashMap.newKeySet();

    /** Every sound the client engine was asked to play (multiplayer test only). */
    static final java.util.List<String> SEEN = new java.util.concurrent.CopyOnWriteArrayList<>();

    /**
     * Forge 1.12.2's PlaySoundEvent for each sound the game plays (IC2's drill swaps a block's break sound for its own there).
     * The handlers' result replaces the sound, or cancels it when null.
     */
    static void onPlay(net.neoforged.neoforge.client.event.sound.PlaySoundEvent e) {
        var s = e.getSound();
        if (s != null && Boolean.getBoolean("legacybridge.mpTest")) SEEN.add(s.getIdentifier().toString()); // the multiplayer test's place-sound check
        if (s == null || s instanceof Source) return; // a mod's own file through Paul's SoundSystem: 1.12.2 posted no event for those
        var id = s.getIdentifier();
        float volume = 1F, pitch = 1F;
        try { volume = s.getVolume(); pitch = s.getPitch(); } catch (NullPointerException unresolved) {} // not resolved yet (block break sounds, music): 1.12.2 handlers saw 1; skipping them silenced IC2's drill (its break swap)
        var category = legacybridge.v1122.net.minecraft.util.SoundCategory.MASTER;
        try { category = legacybridge.v1122.net.minecraft.util.SoundCategory.valueOf(s.getSource().name()); } catch (IllegalArgumentException ignored) {} // UI: no 1.12.2 category
        // 1.12.2 played the mining hit sound as NEUTRAL (PlayerControllerMP), today's game as BLOCKS; mods test for NEUTRAL
        if (category == legacybridge.v1122.net.minecraft.util.SoundCategory.BLOCKS && id.getPath().endsWith(".hit")) category = legacybridge.v1122.net.minecraft.util.SoundCategory.NEUTRAL;
        var legacy = new legacybridge.v1122.net.minecraft.client.audio.PositionedSoundRecord(new legacybridge.v1122.net.minecraft.util.SoundEvent(
                new legacybridge.v1122.net.minecraft.util.ResourceLocation(id.toString())), category, volume, pitch, (float) s.getX(), (float) s.getY(), (float) s.getZ());
        var event = new legacybridge.v1122.net.minecraftforge.client.event.sound.PlaySoundEvent(legacybridge.v1122.net.minecraft.client.audio.SoundManager.LEGACY_BRIDGE, legacy);
        legacybridge.v1122.net.minecraftforge.common.ForgeHooks.legacyBridgePost(event);
        var result = event.getResultSound();
        if (result == legacy) return;
        e.setSound(result instanceof legacybridge.v1122.net.minecraft.client.audio.PositionedSound p && p.func_147650_b() != null ? new net.minecraft.client.resources.sounds.SimpleSoundInstance(
                net.minecraft.sounds.SoundEvent.createVariableRangeEvent(Identifier.parse(p.func_147650_b().toString())), modern(p.func_184365_d()), p.func_147653_e(), p.func_147655_f(),
                SoundInstance.createUnseededRandom(), p.func_147649_g(), p.func_147654_h(), p.func_147651_i()) : null);
    }

    private static SoundSource modern(legacybridge.v1122.net.minecraft.util.SoundCategory c) {
        try { return c == null ? SoundSource.MASTER : SoundSource.valueOf(c.name()); } catch (IllegalArgumentException e) { return SoundSource.MASTER; }
    }

    /** A 1.12.2 ISound given to SoundHandler.playSound: its place, loop and attenuation, and an ITickableSound moved and ended by its own code. */
    static final class Played extends AbstractSoundInstance implements TickableSoundInstance {
        /** By identity; client thread only. */
        private static final java.util.Map<legacybridge.v1122.net.minecraft.client.audio.ISound, Played> ACTIVE = new java.util.IdentityHashMap<>();
        private final legacybridge.v1122.net.minecraft.client.audio.ISound legacy;
        private boolean stopped;

        private Played(legacybridge.v1122.net.minecraft.client.audio.ISound s) {
            super(Identifier.parse(s.func_147650_b().toString()), modern(s.func_184365_d()), SoundInstance.createUnseededRandom());
            legacy = s;
            looping = s.func_147657_c();
            delay = s.func_147652_d();
            boolean none = s.func_147656_j() == legacybridge.v1122.net.minecraft.client.audio.ISound.AttenuationType.NONE;
            attenuation = none ? Attenuation.NONE : Attenuation.LINEAR;
            read();
            relative = none && x == 0 && y == 0 && z == 0; // a UI sound: at the listener
        }

        private void read() {
            volume = legacy.func_147653_e(); pitch = legacy.func_147655_f();
            x = legacy.func_147649_g(); y = legacy.func_147654_h(); z = legacy.func_147651_i();
        }

        static void play(legacybridge.v1122.net.minecraft.client.audio.ISound s) {
            LegacyNetwork.Client.runOnClient(() -> {
                var manager = Minecraft.getInstance().getSoundManager();
                if (s.func_184365_d() == legacybridge.v1122.net.minecraft.util.SoundCategory.MUSIC) LegacyBridgeMod.LOG.info("legacy music {}", s.func_147650_b());
                ACTIVE.values().removeIf(p -> !manager.isActive(p));
                var p = new Played(s);
                ACTIVE.put(s, p);
                manager.play(p);
            });
        }
        static void stop(legacybridge.v1122.net.minecraft.client.audio.ISound s) {
            LegacyNetwork.Client.runOnClient(() -> {
                var p = ACTIVE.remove(s);
                if (p != null) Minecraft.getInstance().getSoundManager().stop(p);
            });
        }
        static boolean playing(legacybridge.v1122.net.minecraft.client.audio.ISound s) {
            var p = ACTIVE.get(s);
            return p != null && Minecraft.getInstance().getSoundManager().isActive(p);
        }

        @Override public boolean isStopped() { return stopped; }
        @Override public void tick() {
            if (!(legacy instanceof legacybridge.v1122.net.minecraft.client.audio.ITickableSound t)) return;
            try {
                t.func_73660_a();
                stopped = t.func_147667_k();
                read();
            } catch (RuntimeException e) {
                LegacyBridgeMod.LOG.error("legacy sound {} failed, stopped", getIdentifier(), e);
                stopped = true;
            }
        }
    }

    static final class Source extends AbstractSoundInstance implements TickableSoundInstance, Backend.SoundSource {
        private final java.net.URL file;
        private final int distance;
        private volatile boolean stopped, queued;

        Source(java.net.URL file, boolean loop, float x, float y, float z, float distance) {
            super(Identifier.fromNamespaceAndPath("legacybridge", "legacy_sound"), SoundSource.BLOCKS, SoundInstance.createUnseededRandom());
            this.file = file;
            this.looping = loop;
            this.x = x; this.y = y; this.z = z;
            this.distance = distance > 0 ? Math.round(distance) : 16;
            this.attenuation = Attenuation.LINEAR;
        }

        /** No sound event behind it: the one sound is this source's file, streamed. */
        @Override public WeighedSoundEvents getOrResolve(SoundManager manager) {
            this.sound = new Sound(getIdentifier(), ConstantFloat.of(1F), ConstantFloat.of(1F), 1, Sound.Type.FILE, true, false, distance);
            this.soundEvent = new WeighedSoundEvents(getIdentifier(), null);
            return this.soundEvent;
        }

        @Override public CompletableFuture<AudioStream> getStream(SoundBufferLibrary buffers, Sound sound, boolean loop) {
            return CompletableFuture.supplyAsync(() -> {
                try {
                    var in = file.openStream();
                    AudioStream stream = loop ? new LoopingAudioStream(JOrbisAudioStream::new, in) : new JOrbisAudioStream(in);
                    if (LOGGED.add(file.toString())) LegacyBridgeMod.LOG.info("legacy sound: playing {} ({})", file, stream.getFormat());
                    return stream;
                } catch (java.io.IOException e) {
                    throw new java.util.concurrent.CompletionException(e);
                }
            }, net.minecraft.util.Util.nonCriticalIoPool());
        }

        @Override public boolean isStopped() { return stopped; }
        @Override public void tick() {}

        @Override public void play() {
            queued = true; // counts as playing until the game thread has handed it to the engine
            Minecraft.getInstance().execute(() -> { if (!stopped) Minecraft.getInstance().getSoundManager().play(this); queued = false; });
        }
        @Override public void stop() {
            stopped = true;
            Minecraft.getInstance().execute(() -> Minecraft.getInstance().getSoundManager().stop(this));
        }
        @Override public boolean playing() { return !stopped && (queued || Minecraft.getInstance().getSoundManager().isActive(this)); }
        @Override public void set(float volume, float pitch, float x, float y, float z) {
            this.volume = volume; this.pitch = pitch;
            this.x = x; this.y = y; this.z = z;
        }
    }
}
