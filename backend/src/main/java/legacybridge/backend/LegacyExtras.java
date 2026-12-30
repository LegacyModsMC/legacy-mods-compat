package legacybridge.backend;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;

import org.jspecify.annotations.Nullable;

import legacybridge.v1122.net.minecraft.nbt.NBTTagCompound;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtAccounter;
import net.minecraft.nbt.NbtIo;
import net.minecraft.nbt.NbtOps;
import net.minecraft.resources.RegistryOps;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.server.ServerLifecycleHooks;

/**
 * What a modern stack carries that 1.12.2 has no form for (a shulker box's contents, a potion's effect, a name, enchantments
 * newer than 1.12.2) travels inside the legacy stack's NBT and comes back out: otherwise a filled shulker box put in a legacy
 * chest, pipe or bag would come out empty. Bytes, not legacy NBT: today's lists may mix types, 1.12.2's can't.
 */
final class LegacyExtras {
    private LegacyExtras() {}
    static final String KEY = "legacybridge:components";

    /** False when m carries something that can't be packed: the stack must then stay out of legacy code. */
    static boolean pack(ItemStack m, legacybridge.v1122.net.minecraft.item.ItemStack out) {
        var patch = m.getComponentsPatch();
        if (patch.isEmpty()) return true;
        boolean bridged = m.getItem() instanceof LegacyBridgeItem || m.getItem() instanceof LegacyBridgeBlockItem;
        var extra = patch.forget(t -> t == DataComponents.CUSTOM_DATA || t == DataComponents.ENCHANTMENTS || t == DataComponents.DAMAGE
                || bridged && t == DataComponents.CUSTOM_MODEL_DATA); // the bridge's own: variant and NBT, already in the legacy stack
        var name = m.get(DataComponents.CUSTOM_NAME);
        if (name != null && name.equals(net.minecraft.network.chat.Component.literal(name.getString()))) extra = extra.forget(t -> t == DataComponents.CUSTOM_NAME); // plain: 1.12.2's own display.Name holds it all
        var newer = LegacyEnchantments.newer(m);
        if (extra.isEmpty() && newer.isEmpty()) return true;
        var registries = registries();
        if (registries == null) return true; // a client between worlds: only shown
        try {
            var all = DataComponentPatch.builder();
            if (!newer.isEmpty()) all.set(DataComponents.ENCHANTMENTS, newer);
            var tag = new CompoundTag();
            var ops = RegistryOps.create(NbtOps.INSTANCE, registries);
            if (!extra.isEmpty()) tag.put("c", DataComponentPatch.CODEC.encodeStart(ops, extra).getOrThrow());
            if (!newer.isEmpty()) tag.put("e", DataComponentPatch.CODEC.encodeStart(ops, all.build()).getOrThrow());
            var bytes = new ByteArrayOutputStream();
            NbtIo.write(tag, new DataOutputStream(bytes));
            var nbt = out.func_77978_p() == null ? new NBTTagCompound() : out.func_77978_p();
            nbt.func_74773_a(KEY, bytes.toByteArray());
            out.func_77982_d(nbt);
            return true;
        } catch (java.io.IOException | RuntimeException e) {
            LegacyBridgeMod.LOG.error("{} carries data that can't go into legacy code; it stays where it is", m, e);
            return bridged; // a mod's own item must still work in its own code
        }
    }

    /** Puts what {@link #pack} stored back onto the modern stack; returns the legacy tag without it (null when nothing is left). */
    static @Nullable NBTTagCompound unpack(@Nullable NBTTagCompound tag, ItemStack out) {
        if (tag == null || !tag.func_74764_b(KEY)) return tag;
        var registries = registries();
        if (registries != null)
            try {
                var t = NbtIo.read(new DataInputStream(new ByteArrayInputStream(tag.func_74770_j(KEY))), NbtAccounter.unlimitedHeap());
                var ops = RegistryOps.create(NbtOps.INSTANCE, registries);
                for (String k : new String[] {"c", "e"})
                    if (t.contains(k)) out.applyComponents(DataComponentPatch.CODEC.parse(ops, t.get(k)).getOrThrow());
            } catch (java.io.IOException | RuntimeException e) {
                LegacyBridgeMod.LOG.error("the modern data of {} can't be read back", out, e);
                return tag; // kept in the stack's NBT rather than lost
            }
        var rest = tag.func_74737_b();
        rest.func_82580_o(KEY);
        return rest.func_82582_d() ? null : rest;
    }

    private static @Nullable RegistryAccess registries() {
        var server = ServerLifecycleHooks.getCurrentServer();
        if (server != null) return server.registryAccess();
        return net.neoforged.fml.loading.FMLEnvironment.getDist() == net.neoforged.api.distmarker.Dist.CLIENT ? Client.registries() : null;
    }

    /** Separate class: exists only in the client. */
    private static final class Client {
        static @Nullable RegistryAccess registries() {
            var level = net.minecraft.client.Minecraft.getInstance().level;
            return level == null ? null : level.registryAccess();
        }
    }
}
