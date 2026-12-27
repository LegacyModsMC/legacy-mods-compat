package legacybridge.backend;

/** How long an Ogg Vorbis file plays: the last page's sample position over the sample rate. */
final class OggLength {
    private OggLength() {}

    static float seconds(byte[] ogg) {
        if (ogg == null) return 0;
        int rate = 0;
        for (int i = 0; i + 16 <= ogg.length && rate == 0; i++) // the identification header: 1 "vorbis" version(4) channels(1) rate(4)
            if (ogg[i] == 1 && is(ogg, i + 1, "vorbis")) rate = (int) little(ogg, i + 12, 4);
        for (int i = ogg.length - 14; i >= 0; i--)
            if (is(ogg, i, "OggS")) return rate <= 0 ? 0 : little(ogg, i + 6, 8) / (float) rate;
        return 0;
    }

    private static boolean is(byte[] data, int at, String text) {
        for (int i = 0; i < text.length(); i++) if (data[at + i] != text.charAt(i)) return false;
        return true;
    }

    private static long little(byte[] data, int at, int bytes) {
        long v = 0;
        for (int i = bytes - 1; i >= 0; i--) v = v << 8 | data[at + i] & 0xFF;
        return v;
    }
}
