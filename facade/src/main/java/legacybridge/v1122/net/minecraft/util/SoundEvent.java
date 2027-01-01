package legacybridge.v1122.net.minecraft.util;

public class SoundEvent extends legacybridge.v1122.net.minecraftforge.registries.IForgeRegistryEntry.Impl {
    private final ResourceLocation field_187506_b; // soundName
    public SoundEvent(ResourceLocation name) { field_187506_b = name; }
    protected SoundEvent() { this(null); }
    /** getSoundName */
    public ResourceLocation func_187503_a() { return field_187506_b; }
}
