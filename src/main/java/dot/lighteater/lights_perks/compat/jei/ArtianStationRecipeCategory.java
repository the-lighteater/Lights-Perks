
package dot.lighteater.lights_perks.compat.jei;

import dot.lighteater.lights_perks.block.ModBlocks;
import dot.lighteater.lights_perks.recipe.ArtianStationRecipe;
import dot.lighteater.lights_perks.recipe.ArtianStationRecipe.CostRequirement;

import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.category.IRecipeCategory;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;

public class ArtianStationRecipeCategory
        implements IRecipeCategory<ArtianStationRecipe> {

    private static final int WIDTH = 176;
    private static final int HEIGHT = 112;

    private final IDrawable background;
    private final IDrawable icon;

    public ArtianStationRecipeCategory(IGuiHelper guiHelper) {

        background = guiHelper.createBlankDrawable(WIDTH, HEIGHT);

        icon = guiHelper.createDrawableItemLike(
                ModBlocks.ARTIAN_STATION_BLOCK.get()
        );
    }

    @Override
    public RecipeType<ArtianStationRecipe> getRecipeType() {
        return ArtianStationJEIPlugin.ARTIAN_STATION;
    }

    @Override
    public Component getTitle() {
        return Component.translatable(
                "jei_compat.lights_perks.artian_station"
        );
    }

    @Override
    public IDrawable getIcon() {
        return icon;
    }

    @Override
    public int getWidth() {
        return WIDTH;
    }

    @Override
    public int getHeight() {
        return HEIGHT;
    }

    @Override
    public void setRecipe(
            IRecipeLayoutBuilder builder,
            ArtianStationRecipe recipe,
            IFocusGroup focuses
    ) {

        // Artian pieces: diamond formation.
        int[][] artianPositions = {
                {42, 14}, // Top
                {18, 36}, // Left
                {66, 36}, // Right
                {42, 58}  // Bottom
        };

        for (int i = 0; i < 4; i++) {

            List<ItemStack> ingredientStacks = new ArrayList<>();

            for (ItemStack stack :
                    recipe.getArtianIngredients().get(i).getItems()) {

                ingredientStacks.add(stack.copy());
            }

            builder.addSlot(
                    RecipeIngredientRole.INPUT,
                    artianPositions[i][0],
                    artianPositions[i][1]
            ).addItemStacks(ingredientStacks);
        }

        // Three cost slots in a horizontal row.
        int displayIndex = 0;

        for (CostRequirement cost : recipe.getCosts()) {

            List<ItemStack> costStacks = new ArrayList<>();

            for (ItemStack stack : cost.ingredient().getItems()) {

                ItemStack copy = stack.copy();
                copy.setCount(cost.count());

                costStacks.add(copy);
            }

            builder.addSlot(
                    RecipeIngredientRole.INPUT,
                    18 + (displayIndex * 24),
                    90
            ).addItemStacks(costStacks);

            displayIndex++;
        }

        // Recipe output.
        builder.addSlot(
                RecipeIngredientRole.OUTPUT,
                145,
                35
        ).addItemStack(recipe.getResult());
    }

    @Override
    public void draw(
            ArtianStationRecipe recipe,
            IRecipeSlotsView recipeSlotsView,
            GuiGraphics graphics,
            double mouseX,
            double mouseY
    ) {

        var font = Minecraft.getInstance().font;

        // Artian label.
        graphics.drawString(
                font,
                Component.literal("Artian"),
                5,
                2,
                0x404040,
                false
        );

        // Costs label.
        graphics.drawString(
                font,
                Component.literal("Costs"),
                5,
                78,
                0x404040,
                false
        );

        // Result label.
        graphics.drawString(
                font,
                Component.literal("Result"),
                137,
                23,
                0x404040,
                false
        );

        // Crafting duration.
        graphics.drawString(
                font,
                Component.literal("70 ticks"),
                105,
                68,
                0x404040,
                false
        );

        // Arrow connecting ingredients to output.
        graphics.drawString(
                font,
                Component.literal("→"),
                108,
                43,
                0x404040,
                false
        );
    }
}
