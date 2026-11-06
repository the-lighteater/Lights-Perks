package dot.lighteater.lights_perks.util;

import dot.lighteater.lights_perks.LightsPerks;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;

public class ModItemTags {

    public static final TagKey<Item> ARTIAN_DEVICES =
            createTag("artian_devices");

    public static final TagKey<Item> ARTIAN_WIRES =
            createTag("artian_wires");

    public static final TagKey<Item> ARTIAN_TUBES =
            createTag("artian_tubes");

    public static final TagKey<Item> ARTIAN_BLADES =
            createTag("artian_blades");

    public static final TagKey<Item> ARTIAN_PIECES =
            createTag("artian_pieces");

    private static TagKey<Item> createTag(String name) {
        return TagKey.create(
                Registries.ITEM,
                new ResourceLocation(LightsPerks.MODID, name)
        );
    }
}