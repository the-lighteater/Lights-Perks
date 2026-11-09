package dot.lighteater.lights_perks.item.custom.artian;

import net.minecraft.world.item.ItemStack;

public final class ArtianWeaponData {

    private static final String ARTIAN_TYPE_KEY = "ArtianType";

    private ArtianWeaponData() {
    }

    public static void setArtianType(ItemStack stack, String artianType) {
        if (stack.isEmpty() || artianType == null || artianType.isBlank()) {
            return;
        }

        stack.getOrCreateTag().putString(ARTIAN_TYPE_KEY, artianType);
    }

    public static String getArtianType(ItemStack stack) {
        if (stack.isEmpty() || !stack.hasTag()) {
            return "";
        }

        return stack.getTag().getString(ARTIAN_TYPE_KEY);
    }

    public static boolean hasArtianType(ItemStack stack) {
        return !getArtianType(stack).isBlank();
    }
}