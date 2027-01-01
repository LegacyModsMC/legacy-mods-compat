package legacybridge.v1122.net.minecraft.tileentity;

public enum BannerPattern {
    BASE, SQUARE_BOTTOM_LEFT, SQUARE_BOTTOM_RIGHT, SQUARE_TOP_LEFT, SQUARE_TOP_RIGHT, STRIPE_BOTTOM, STRIPE_TOP, STRIPE_LEFT, STRIPE_RIGHT, STRIPE_CENTER, STRIPE_MIDDLE, STRIPE_DOWNRIGHT, STRIPE_DOWNLEFT, STRIPE_SMALL, CROSS, STRAIGHT_CROSS, TRIANGLE_BOTTOM, TRIANGLE_TOP, TRIANGLES_BOTTOM, TRIANGLES_TOP, DIAGONAL_LEFT, DIAGONAL_RIGHT, DIAGONAL_LEFT_MIRROR, DIAGONAL_RIGHT_MIRROR, CIRCLE_MIDDLE, RHOMBUS_MIDDLE, HALF_VERTICAL, HALF_HORIZONTAL, HALF_VERTICAL_MIRROR, HALF_HORIZONTAL_MIRROR, BORDER, CURLY_BORDER, CREEPER, GRADIENT, GRADIENT_UP, BRICKS, SKULL, FLOWER, MOJANG;
    private final String file, hash;
    // shortcut: the vanilla constants carry no names, and a mod's added pattern is not a banner pattern in the game (no looms).
    BannerPattern() { file = name().toLowerCase(java.util.Locale.ROOT); hash = file; }
    /** A mod's added pattern (Forge's addBannerPattern, through EnumHelper). */
    BannerPattern(String file, String hash) { this.file = file; this.hash = hash; }
    /** getFileName */
    public String func_190997_a() { return file; }
    /** getHashname */
    public String func_190993_b() { return hash; }
}
