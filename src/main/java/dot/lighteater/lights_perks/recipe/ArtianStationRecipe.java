package dot.lighteater.lights_perks.recipe;

import dot.lighteater.lights_perks.item.custom.ArtianWeaponData;
import dot.lighteater.lights_perks.item.custom.IArtianItem;
import dot.lighteater.lights_perks.recipe.ModRecipes;
import net.minecraft.core.NonNullList;
import net.minecraft.core.RegistryAccess;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class ArtianStationRecipe implements Recipe<Container> {

    private final ResourceLocation id;

    private final List<Ingredient> artianIngredients;
    private final List<CostRequirement> costs;
    private final ItemStack result;

    public ArtianStationRecipe(
            ResourceLocation id,
            List<Ingredient> artianIngredients,
            List<CostRequirement> costs,
            ItemStack result
    ) {
        this.id = id;
        this.artianIngredients = List.copyOf(artianIngredients);
        this.costs = List.copyOf(costs);
        this.result = result.copy();
    }

    @Override
    public boolean matches(Container container, Level level) {

        // Check the four Artian input slots.
        for (int slot = 0; slot < 4; slot++) {
            ItemStack stack = container.getItem(slot);

            if (stack.isEmpty()) {
                return false;
            }

            // Artian inputs must implement IArtianItem.
            if (!(stack.getItem() instanceof IArtianItem)) {
                return false;
            }

            if (!artianIngredients.get(slot).test(stack)) {
                return false;
            }
        }

// Check whether all required costs can be supplied
// by the three interchangeable cost slots.
        int[] availableCounts = new int[3];

        for (int i = 0; i < 3; i++) {
            ItemStack stack = container.getItem(5 + i);

            if (!stack.isEmpty()) {
                availableCounts[i] = stack.getCount();
            }
        }

        for (CostRequirement cost : costs) {
            int remaining = cost.count();

            for (int i = 0; i < 3; i++) {
                ItemStack stack = container.getItem(5 + i);

                if (availableCounts[i] <= 0 || !cost.ingredient().test(stack)) {
                    continue;
                }

                int consumed = Math.min(remaining, availableCounts[i]);

                remaining -= consumed;
                availableCounts[i] -= consumed;

                if (remaining <= 0) {
                    break;
                }
            }

            if (remaining > 0) {
                return false;
            }
        }

        return true;
    }

    @Override
    public ItemStack assemble(Container container, RegistryAccess registryAccess) {

        ItemStack output = result.copy();

        // Count the Artian types from the four input pieces.
        Map<String, Integer> typeCounts = new LinkedHashMap<>();

        for (int slot = 0; slot < 4; slot++) {

            ItemStack piece = container.getItem(slot);

            if (piece.isEmpty()) {
                continue;
            }

            if (!(piece.getItem() instanceof IArtianItem artianItem)) {
                continue;
            }

            String artianType = artianItem.getArtianType();

            if (artianType == null || artianType.isBlank()) {
                continue;
            }

            typeCounts.merge(artianType, 1, Integer::sum);
        }

        // Find the most common Artian type.
        String majorityType = typeCounts.entrySet()
                .stream()
                .max(Map.Entry.comparingByValue())
                .map(Map.Entry::getKey)
                .orElse(null);

        // Apply the inherited Artian type to the weapon.
        if (majorityType != null) {
            ArtianWeaponData.setArtianType(output, majorityType);
        }

        return output;
    }

    @Override
    public boolean canCraftInDimensions(int width, int height) {
        return true;
    }

    @Override
    public ItemStack getResultItem(RegistryAccess registryAccess) {
        return result.copy();
    }

    @Override
    public ResourceLocation getId() {
        return id;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return ModRecipes.ARTIAN_STATION_SERIALIZER.get();
    }

    @Override
    public RecipeType<?> getType() {
        return ModRecipes.ARTIAN_STATION_TYPE;
    }

    @Override
    public NonNullList<Ingredient> getIngredients() {
        NonNullList<Ingredient> ingredients = NonNullList.create();

        ingredients.addAll(artianIngredients);

        for (CostRequirement cost : costs) {
            ingredients.add(cost.ingredient());
        }

        return ingredients;
    }

    public List<Ingredient> getArtianIngredients() {
        return artianIngredients;
    }

    public List<CostRequirement> getCosts() {
        return costs;
    }

    public ItemStack getResult() {
        return result.copy();
    }

    /**
     * Represents a cost requirement for one of the three cost slots.
     *
     * Slot must be between 5 and 7.
     */
    public record CostRequirement(
            Ingredient ingredient,
            int count
    ) {
    }
}