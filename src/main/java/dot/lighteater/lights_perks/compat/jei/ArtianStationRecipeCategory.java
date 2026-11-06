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
    private static final int HEIGHT = 72;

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
        // Four Artian ingredients.
        for (int i = 0; i < 4; i++) {
            List<ItemStack> ingredientStacks = new ArrayList<>();

            for (ItemStack stack : recipe.getArtianIngredients()
                    .get(i).getItems()) {
                ingredientStacks.add(stack.copy());
            }

            builder.addSlot(
                    RecipeIngredientRole.INPUT,
                    5 + (i * 20),
                    15
            ).addItemStacks(ingredientStacks);
        }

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
                    5 + (displayIndex * 20),
                    51
            ).addItemStacks(costStacks);

            displayIndex++;
        }

        // Recipe output.
        builder.addSlot(
                RecipeIngredientRole.OUTPUT,
                145,
                32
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
        graphics.drawString(
                Minecraft.getInstance().font,
                Component.literal("Artian"),
                5,
                3,
                0x404040,
                false
        );

        graphics.drawString(
                Minecraft.getInstance().font,
                Component.literal("Costs"),
                5,
                39,
                0x404040,
                false
        );

        graphics.drawString(
                Minecraft.getInstance().font,
                Component.literal("Result"),
                137,
                14,
                0x404040,
                false
        );

        graphics.drawString(
                Minecraft.getInstance().font,
                Component.literal("70 ticks"),
                91,
                45,
                0x404040,
                false
        );

        // Simple arrow connecting ingredients to output.
        graphics.drawString(
                Minecraft.getInstance().font,
                Component.literal("→"),
                108,
                33,
                0x404040,
                false
        );
    }
}