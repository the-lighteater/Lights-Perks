package dot.lighteater.lights_perks.recipe;

import dot.lighteater.lights_perks.LightsPerks;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModRecipes {

    public static final DeferredRegister<RecipeSerializer<?>> RECIPE_SERIALIZERS =
            DeferredRegister.create(
                    ForgeRegistries.RECIPE_SERIALIZERS,
                    LightsPerks.MODID
            );

    public static final RegistryObject<RecipeSerializer<ArtianStationRecipe>>
            ARTIAN_STATION_SERIALIZER =
            RECIPE_SERIALIZERS.register(
                    "artian_station",
                    ArtianStationRecipeSerializer::new
            );

    // RecipeType is a singleton identity key, not a serializer registry entry.
    public static final RecipeType<ArtianStationRecipe> ARTIAN_STATION_TYPE =
            new RecipeType<>() {
                @Override
                public String toString() {
                    return LightsPerks.MODID + ":artian_station";
                }
            };

    public static void register(IEventBus eventBus) {
        RECIPE_SERIALIZERS.register(eventBus);
    }
}