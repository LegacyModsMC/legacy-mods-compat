package legacybridge.v1122.paulscode.sound;

import java.net.URL;

public class SoundSystem {
    /**
     * Paul's SoundSystem, the sound library 1.12.2 shipped, which mods also drove directly (IC2: looping machine sounds
     * from its own files). Here its sources play through the modern game's sound engine (D20 sound).
     * shortcut: Ogg Vorbis files only; pause and cull stop the sound (play or activate starts it over); priorities and
     * attenuation models other than "carries this far" are ignored. Add them when a mod needs them.
     */
    private static final class Source {
        URL file; boolean loop; float x, y, z, distance, volume = 1, pitch = 1;
        legacybridge.facade.backend.Backend.SoundSource playing;
        boolean temporary, culled;
    }
    private final java.util.Map<String, Source> sources = new java.util.HashMap<>();
    private int quick;

    public SoundSystem() {}

    public synchronized void newSource(boolean priority, String name, URL file, String identifier, boolean loop, float x, float y, float z, int attenuationModel, float distOrRoll) {
        removeSource(name);
        Source s = new Source();
        s.file = file; s.loop = loop; s.x = x; s.y = y; s.z = z;
        s.distance = attenuationModel == 2 ? distOrRoll : 0; // 2: linear, the value is the distance; 1: rolloff factor
        sources.put(name, s);
    }
    /** A one-off sound: plays now and is forgotten when it ends. */
    public synchronized String quickPlay(boolean priority, URL file, String identifier, boolean loop, float x, float y, float z, int attenuationModel, float distOrRoll) {
        sources.values().removeIf(s -> s.temporary && (s.playing == null || !s.playing.playing()));
        String name = "legacybridge_quick_" + quick++;
        newSource(priority, name, file, identifier, loop, x, y, z, attenuationModel, distOrRoll);
        sources.get(name).temporary = true;
        play(name);
        return name;
    }
    public synchronized void setPosition(String name, float x, float y, float z) {
        Source s = sources.get(name);
        if (s == null) return;
        s.x = x; s.y = y; s.z = z;
        update(s);
    }
    public synchronized void setVolume(String name, float volume) {
        Source s = sources.get(name);
        if (s == null) return;
        s.volume = volume;
        update(s);
    }
    public synchronized float getVolume(String name) {
        Source s = sources.get(name);
        return s == null ? 0F : s.volume;
    }
    public synchronized void setPitch(String name, float pitch) {
        Source s = sources.get(name);
        if (s == null) return;
        s.pitch = pitch;
        update(s);
    }
    private static void update(Source s) { if (s.playing != null) s.playing.set(s.volume, s.pitch, s.x, s.y, s.z); }
    public synchronized void play(String name) {
        Source s = sources.get(name);
        if (s == null || s.file == null) return;
        s.culled = false;
        if (s.playing != null && s.playing.playing()) return;
        s.playing = legacybridge.facade.backend.Backend.Holder.get().soundSource(s.file, s.loop, s.x, s.y, s.z, s.distance);
        if (s.playing == null) return;
        update(s);
        s.playing.play();
    }
    public synchronized void pause(String name) { stop(name); }
    public synchronized void stop(String name) {
        Source s = sources.get(name);
        if (s == null) return;
        s.culled = false;
        if (s.playing == null) return;
        s.playing.stop();
        s.playing = null;
    }
    public void flush(String name) { stop(name); }
    /** Culled: silenced to free a channel, but still "on"; activate brings it back. */
    public synchronized void cull(String name) {
        Source s = sources.get(name);
        if (s == null || s.playing == null) return;
        stop(name);
        s.culled = true;
    }
    public synchronized void activate(String name) {
        Source s = sources.get(name);
        if (s != null && s.culled) play(name);
    }
    public synchronized void removeSource(String name) {
        stop(name);
        sources.remove(name);
    }
    public synchronized boolean playing(String name) {
        Source s = sources.get(name);
        return s != null && s.playing != null && s.playing.playing();
    }
    public java.util.Random randomNumberGenerator;
}
