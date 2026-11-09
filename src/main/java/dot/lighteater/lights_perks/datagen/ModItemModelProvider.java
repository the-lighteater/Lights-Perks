package dot.lighteater.lights_perks.datagen;

import dot.lighteater.lights_perks.LightsPerks;
import dot.lighteater.lights_perks.item.ModItems;
import dot.lighteater.lights_perks.item.custom.ArtianPieceItem;
import dot.lighteater.lights_perks.item.custom.PerkItem;
import dot.lighteater.lights_perks.item.custom.PouchItem;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraftforge.client.model.generators.ItemModelBuilder;
import net.minecraftforge.client.model.generators.ItemModelProvider;
import net.minecraftforge.common.data.ExistingFileHelper;
import net.minecraftforge.registries.RegistryObject;

// Item Model Generation
// Makes the item models with runData.
// Code credit goes to Kaupenjoe for the simpleItem method and in general this file.

public class ModItemModelProvider extends ItemModelProvider {
    public ModItemModelProvider(PackOutput output, ExistingFileHelper existingFileHelper) {
        super(output, LightsPerks.MODID, existingFileHelper);
    }

    @Override
    protected void registerModels() {
            simpleItem(ModItems.TORN_POUCH);

            simpleItem(ModItems.MUDDIED_POUCH);

            simpleItem(ModItems.OLD_POUCH);

            simpleItem(ModItems.ANCIENT_POUCH);

            simpleItem(ModItems.ATTACK_UP_PERK);
            simpleItem(ModItems.FIRE_ASPECT_PERK);
            simpleItem(ModItems.FORTUNE_PERK);
            simpleItem(ModItems.HASTE_PERK);
            simpleItem(ModItems.HEAVY_HITTER_PERK);
            simpleItem(ModItems.IRON_SKIN_PERK);
            simpleItem(ModItems.LOOTING_PERK);
            simpleItem(ModItems.MENDING_PERK);
            simpleItem(ModItems.NIGHT_VISION_PERK);
            simpleItem(ModItems.REGENERATION_PERK);
            simpleItem(ModItems.RESISTANCE_PERK);
            simpleItem(ModItems.SPEED_BOOST_PERK);
            simpleItem(ModItems.STAR_POWER_PERK);
            simpleItem(ModItems.UNBREAKING_PERK);
            simpleItem(ModItems.MINING_SURGE_PERK);
            simpleItem(ModItems.SPRINT_ATTACK_PERK);
            simpleItem(ModItems.COALESCENCE_PERK);
            simpleItem(ModItems.PURIFIED_BLOOD_PERK);
            simpleItem(ModItems.WITHERED_FURY_PERK);
            simpleItem(ModItems.PEAK_PERFORMANCE_PERK);
            simpleItem(ModItems.AIRBORNE_PERK);
            simpleItem(ModItems.FLAWLESS_ARMOR_PERK);
            simpleItem(ModItems.FLEETFOOT_PERK);
            simpleItem(ModItems.HEROICS_PERK);
            simpleItem(ModItems.JUMP_MASTER_PERK);
            simpleItem(ModItems.MAXIMUM_MIGHT_PERK);
            simpleItem(ModItems.RESUSCITATE_PERK);
            simpleItem(ModItems.VOID_CLEANSED_PERK);

            for (RegistryObject<Item> item : ModItems.ITEMS.getEntries()) {
                if (item.get() instanceof ArtianPieceItem)
                    simpleArtianItem(item);
            }
    }

    private ItemModelBuilder simpleItem(RegistryObject<Item> item) {
        return withExistingParent(item.getId().getPath(),
                new ResourceLocation("item/generated")).texture("layer0",
                new ResourceLocation(LightsPerks.MODID, "item/" + item.getId().getPath()));
    }

    private ItemModelBuilder simpleArtianItem(RegistryObject<Item> item) {

        String itemName = item.getId().getPath();

        String textureName;

        if (itemName.startsWith("artian_blade_")) textureName = "artian_blade";
        else if (itemName.startsWith("artian_wire_")) textureName = "artian_wire";
        else if (itemName.startsWith("artian_device_")) textureName = "artian_device";
        else if (itemName.startsWith("artian_tubes_")) textureName = "artian_tubes";
        else textureName = itemName;

        return withExistingParent(
                itemName,
                new ResourceLocation("item/generated")
        ).texture(
                "layer0",
                new ResourceLocation(
                        LightsPerks.MODID,
                        "item/" + textureName
                )
        );
    }
}
