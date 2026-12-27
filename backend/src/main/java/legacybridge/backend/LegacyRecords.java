package legacybridge.backend;

import com.google.gson.JsonObject;
import legacybridge.v1122.net.minecraft.item.ItemRecord;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.JukeboxSong;

/** 1.12.2's music discs (ItemRecord) as 26.3 jukebox songs: one data-pack song per disc, named like the item. */
final class LegacyRecords {
    private LegacyRecords() {}

    static ResourceKey<JukeboxSong> key(Identifier item) { return ResourceKey.create(Registries.JUKEBOX_SONG, item); }

    static void write(java.nio.file.Path dir) throws java.io.IOException {
        for (LegacyRegistration.Bridged b : LegacyRegistration.bridgedItems()) {
            if (!(b.legacy() instanceof ItemRecord record) || record.legacyBridgeSound() == null) continue;
            String event = record.legacyBridgeSound().func_187503_a().toString();
            JsonObject sound = new JsonObject(), name = new JsonObject(), song = new JsonObject();
            sound.addProperty("sound_id", event);
            name.addProperty("translate", "item.record." + record.legacyBridgeRecordName() + ".desc");
            song.add("sound_event", sound);
            song.add("description", name);
            song.addProperty("length_in_seconds", seconds(event));
            song.addProperty("comparator_output", 1);
            LegacyClientAssets.write(dir.resolve("data/" + b.id().getNamespace() + "/jukebox_song/" + b.id().getPath() + ".json"), song);
        }
    }

    /** The length of the sound event's first file, from the mod's sounds.json; three minutes if it can't be read. */
    private static float seconds(String event) {
        int colon = event.indexOf(':');
        String ns = event.substring(0, colon), text = LegacyContent.jarText("assets/" + ns + "/sounds.json");
        try {
            var first = com.google.gson.JsonParser.parseString(text).getAsJsonObject().getAsJsonObject(event.substring(colon + 1)).getAsJsonArray("sounds").get(0);
            String file = first.isJsonObject() ? first.getAsJsonObject().get("name").getAsString() : first.getAsString();
            int c = file.indexOf(':');
            byte[] ogg = LegacyContent.jarBytes("assets/" + (c < 0 ? ns : file.substring(0, c)) + "/sounds/" + file.substring(c + 1) + ".ogg");
            float length = OggLength.seconds(ogg);
            return length > 0 ? length : 180F;
        } catch (RuntimeException e) {
            LegacyBridgeMod.LOG.warn("legacy record {}: length unknown, taking three minutes ({})", event, e.toString());
            return 180F;
        }
    }
}
