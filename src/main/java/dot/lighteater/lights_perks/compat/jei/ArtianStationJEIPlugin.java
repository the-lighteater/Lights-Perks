package dot.lighteater.lights_perks.compat.jei;

import dot.lighteater.lights_perks.LightsPerks;
import dot.lighteater.lights_perks.block.ModBlocks;
import dot.lighteater.lights_perks.recipe.ArtianStationRecipe;
import dot.lighteater.lights_perks.recipe.ModRecipes;

import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.registration.IRecipeCategoryRegistration;
import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeRegistration;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

@JeiPlugin
public class ArtianStationJEIPlugin implements IModPlugin {

    public static final RecipeType<ArtianStationRecipe> ARTIAN_STATION =
            RecipeType.create(
                    LightsPerks.MODID,
                    "artian_station",
                    ArtianStationRecipe.class
            );

    @Override
    public ResourceLocation getPluginUid() {
        return new ResourceLocation(
                LightsPerks.MODID,
                "artian_station_jei"
        );
    }

    @Override
    public void registerCategories(IRecipeCategoryRegistration registration) {
        registration.addRecipeCategories(
                new ArtianStationRecipeCategory(
                        registration.getJeiHelpers().getGuiHelper()
                )
        );
    }

    @Override
    public void registerRecipes(IRecipeRegistration registration) {
        ClientLevel level = Minecraft.getInstance().level;

        // The client level supplies the datapack-loaded recipes.
        if (level == null) {
            return;
        }

        registration.addRecipes(
                ARTIAN_STATION,
                level.getRecipeManager().getAllRecipesFor(
                        ModRecipes.ARTIAN_STATION_TYPE
                )
        );
    }

    @Override
    public void registerRecipeCatalysts(
            IRecipeCatalystRegistration registration
    ) {
        registration.addRecipeCatalyst(
                new ItemStack(ModBlocks.ARTIAN_STATION_BLOCK.get()),
                ARTIAN_STATION
        );
    }
}