package dot.lighteater.lights_perks.recipe;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.ShapedRecipe;

import java.util.ArrayList;
import java.util.List;

public class ArtianStationRecipeSerializer implements RecipeSerializer<ArtianStationRecipe> {

    @Override
    public ArtianStationRecipe fromJson(
            ResourceLocation recipeId,
            JsonObject json
    ) {

        // Read the four Artian ingredients.
        JsonArray artianJson = GsonHelper.getAsJsonArray(json, "artian");

        if (artianJson.size() != 4) {
            throw new JsonParseException(
                    "Artian Station recipes must define exactly 4 Artian ingredients."
            );
        }

        List<Ingredient> artianIngredients = new ArrayList<>();

        for (int i = 0; i < artianJson.size(); i++) {
            artianIngredients.add(
                    Ingredient.fromJson(artianJson.get(i))
            );
        }

        JsonArray costsJson = GsonHelper.getAsJsonArray(json, "costs");
        List<ArtianStationRecipe.CostRequirement> costs = new ArrayList<>();

        for (JsonElement element : costsJson) {
            JsonObject costObject = element.getAsJsonObject();

            Ingredient ingredient = Ingredient.fromJson(
                    GsonHelper.getAsJsonObject(costObject, "ingredient")
            );

            int count = GsonHelper.getAsInt(costObject, "count");

            if (count < 1) {
                throw new JsonParseException("Cost count must be at least 1");
            }

            costs.add(new ArtianStationRecipe.CostRequirement(
                    ingredient,
                    count
            ));
        }

        // Read the result.
        ItemStack result = ShapedRecipe.itemStackFromJson(
                GsonHelper.getAsJsonObject(json, "result")
        );

        if (result.isEmpty()) {
            throw new JsonParseException(
                    "Artian Station recipe result cannot be empty."
            );
        }

        return new ArtianStationRecipe(
                recipeId,
                artianIngredients,
                costs,
                result
        );
    }

    @Override
    public ArtianStationRecipe fromNetwork(
            ResourceLocation recipeId,
            FriendlyByteBuf buffer
    ) {

        // Artian ingredients.
        List<Ingredient> artianIngredients = new ArrayList<>();

        for (int i = 0; i < 4; i++) {
            artianIngredients.add(
                    Ingredient.fromNetwork(buffer)
            );
        }

        int costCount = buffer.readVarInt();

        List<ArtianStationRecipe.CostRequirement> costs = new ArrayList<>();

        for (int i = 0; i < costCount; i++) {
            Ingredient ingredient = Ingredient.fromNetwork(buffer);
            int count = buffer.readVarInt();

            costs.add(new ArtianStationRecipe.CostRequirement(
                    ingredient,
                    count
            ));
        }

        // Result.
        ItemStack result = buffer.readItem();

        return new ArtianStationRecipe(
                recipeId,
                artianIngredients,
                costs,
                result
        );
    }

    @Override
    public void toNetwork(
            FriendlyByteBuf buffer,
            ArtianStationRecipe recipe
    ) {

        // Artian ingredients.
        for (Ingredient ingredient : recipe.getArtianIngredients()) {
            ingredient.toNetwork(buffer);
        }

        buffer.writeVarInt(recipe.getCosts().size());

        for (ArtianStationRecipe.CostRequirement cost : recipe.getCosts()) {
            cost.ingredient().toNetwork(buffer);
            buffer.writeVarInt(cost.count());
        }

        // Result.
        buffer.writeItem(recipe.getResult());
    }
}