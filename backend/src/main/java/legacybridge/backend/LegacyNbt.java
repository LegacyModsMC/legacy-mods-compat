package legacybridge.backend;

import legacybridge.v1122.net.minecraft.nbt.*;
import net.minecraft.nbt.*;

/** Legacy (1.12.2 facade) NBT <-> modern NBT, for saving legacy tile entities in modern chunks (D16). */
final class LegacyNbt {
    private LegacyNbt() {}

    static Tag toModern(NBTBase b) {
        return switch (b.func_74732_a()) {
            case 1 -> ByteTag.valueOf(((NBTPrimitive) b).func_150290_f());
            case 2 -> ShortTag.valueOf(((NBTPrimitive) b).func_150289_e());
            case 3 -> IntTag.valueOf(((NBTPrimitive) b).func_150287_d());
            case 4 -> LongTag.valueOf(((NBTPrimitive) b).func_150291_c());
            case 5 -> FloatTag.valueOf(((NBTPrimitive) b).func_150288_h());
            case 6 -> DoubleTag.valueOf(((NBTPrimitive) b).func_150286_g());
            case 7 -> new ByteArrayTag(((NBTTagByteArray) b).func_150292_c().clone());
            case 8 -> StringTag.valueOf(((NBTTagString) b).func_150285_a_());
            case 9 -> {
                ListTag l = new ListTag();
                for (NBTBase e : (NBTTagList) b) l.add(toModern(e));
                yield l;
            }
            case 10 -> {
                CompoundTag c = new CompoundTag();
                NBTTagCompound lc = (NBTTagCompound) b;
                for (String k : lc.func_150296_c()) c.put(k, toModern(lc.func_74781_a(k)));
                yield c;
            }
            case 11 -> new IntArrayTag(((NBTTagIntArray) b).func_150302_c().clone());
            default -> throw new IllegalArgumentException("legacy NBT tag type " + b.func_74732_a() + " has no modern form");
        };
    }

    static NBTBase toLegacy(Tag t) {
        return switch (t) {
            case ByteTag(byte v) -> new NBTTagByte(v);
            case ShortTag(short v) -> new NBTTagShort(v);
            case IntTag(int v) -> new NBTTagInt(v);
            case LongTag(long v) -> new NBTTagLong(v);
            case FloatTag(float v) -> new NBTTagFloat(v);
            case DoubleTag(double v) -> new NBTTagDouble(v);
            case StringTag(String v) -> new NBTTagString(v);
            case ByteArrayTag a -> new NBTTagByteArray(a.getAsByteArray().clone());
            case IntArrayTag a -> new NBTTagIntArray(a.getAsIntArray().clone());
            case ListTag l -> {
                NBTTagList out = new NBTTagList();
                for (Tag e : l) out.func_74742_a(toLegacy(e));
                yield out;
            }
            case CompoundTag c -> {
                NBTTagCompound out = new NBTTagCompound();
                for (String k : c.keySet()) out.func_74782_a(k, toLegacy(c.get(k)));
                yield out;
            }
            default -> throw new IllegalArgumentException("modern NBT " + t.getClass().getSimpleName() + " has no 1.12.2 form");
        };
    }
}
