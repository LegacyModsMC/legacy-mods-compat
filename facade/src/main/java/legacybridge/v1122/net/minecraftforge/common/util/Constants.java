package legacybridge.v1122.net.minecraftforge.common.util;

/** Forge's named numbers: NBT tag types and the flags of World.setBlockState. */
public class Constants {
    public static class NBT {
        public static final int TAG_END = 0, TAG_BYTE = 1, TAG_SHORT = 2, TAG_INT = 3, TAG_LONG = 4, TAG_FLOAT = 5, TAG_DOUBLE = 6,
                TAG_BYTE_ARRAY = 7, TAG_STRING = 8, TAG_LIST = 9, TAG_COMPOUND = 10, TAG_INT_ARRAY = 11, TAG_LONG_ARRAY = 12, TAG_ANY_NUMERIC = 99;
    }
    public static class BlockFlags {
        public static final int NOTIFY_NEIGHBORS = 1, SEND_TO_CLIENTS = 2, NO_RERENDER = 4, RERENDER_MAIN_THREAD = 8, NO_OBSERVERS = 16, DEFAULT = 3, DEFAULT_AND_RERENDER = 11;
    }
}
