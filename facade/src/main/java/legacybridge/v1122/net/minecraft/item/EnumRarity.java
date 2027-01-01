package legacybridge.v1122.net.minecraft.item;

import legacybridge.v1122.net.minecraft.util.text.TextFormatting;

public enum EnumRarity implements legacybridge.v1122.net.minecraftforge.common.IRarity {
    COMMON(TextFormatting.WHITE), UNCOMMON(TextFormatting.YELLOW), RARE(TextFormatting.AQUA), EPIC(TextFormatting.LIGHT_PURPLE);
    EnumRarity(TextFormatting colour) { field_77937_e = colour; }
    public TextFormatting field_77937_e; // rarityColor
}
