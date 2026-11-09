package dot.lighteater.lights_perks.block.entity;

import dot.lighteater.lights_perks.item.custom.IArtianItem;
import dot.lighteater.lights_perks.item.custom.artian.ArtianWeaponData;
import dot.lighteater.lights_perks.menu.artian.ArtianStationMenu;
import dot.lighteater.lights_perks.recipe.ArtianStationRecipe;
import dot.lighteater.lights_perks.recipe.ModRecipes;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.Containers;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.ItemStackHandler;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.Map;

public class ArtianStationBlockEntity extends BlockEntity implements MenuProvider {

    private static final int ARTIAN_SLOTS = 4;
    private static final int RESULT_SLOT = 4;
    private static final int COST_SLOTS = 5;
    private static final int INVENTORY_SIZE = 8;

    private static final int MAX_PROGRESS = 70;

    private int progress = 0;

    @Nullable
    private ResourceLocation activeRecipeId = null;

    // Prevents the inventory from resetting its processing position
    // when the station replaces an item with its artian result.
    private boolean processing = false;

    private final ItemStackHandler itemHandler = new ItemStackHandler(INVENTORY_SIZE) {

        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            if (slot >= 0 && slot < ARTIAN_SLOTS) {
                return (stack.getItem() instanceof IArtianItem);
            }

            if (slot == RESULT_SLOT) return false;

            return (slot >= COST_SLOTS && slot < INVENTORY_SIZE);

        }

        @Override
        protected void onContentsChanged(int slot) {
            super.onContentsChanged(slot);

            // Only changes to ingredients and costs interrupt processing.
            if (!processing && slot != RESULT_SLOT) {
                progress = 0;
                activeRecipeId = null;
            }

            setChanged();
        }

        @Override
        public @NotNull ItemStack extractItem(int slot, int amount, boolean simulate) {
            return super.extractItem(slot, amount, simulate);
        }

        @Override
        public int getSlotLimit(int slot) {
            return switch(slot) {
                case 5, 6, 7 -> 64;
                default -> 1;
            };
        }
    };

    // Automation-only handler.
// Insertion accepts artian items; extraction only allows artian results.
    private final IItemHandler automationItemHandler = new IItemHandler() {

        @Override
        public int getSlots() {
            return itemHandler.getSlots();
        }

        @Override
        public ItemStack getStackInSlot(int slot) {
            return itemHandler.getStackInSlot(slot);
        }

        @Override
        public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
            // The underlying handler already validates IArtianItem.
            return itemHandler.insertItem(slot, stack, simulate);
        }

        @Override
        public ItemStack extractItem(int slot, int amount, boolean simulate) {
            if (slot != RESULT_SLOT) {
                return ItemStack.EMPTY;
            }

            return itemHandler.extractItem(slot, amount, simulate);
        }

        @Override
        public int getSlotLimit(int slot) {
            return itemHandler.getSlotLimit(slot);
        }

        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return itemHandler.isItemValid(slot, stack);
        }
    };

    private LazyOptional<IItemHandler> lazyItemHandler = LazyOptional.empty();

    protected final ContainerData data = new ContainerData() {

        @Override
        public int get(int index) {
            return switch (index) {
                case 0 -> progress;
                case 1 -> MAX_PROGRESS;
                default -> 0;
            };
        }

        @Override
        public void set(int index, int value) {
            switch (index) {
                case 0 -> progress = value;
                case 1 -> {
                    // Maximum progress is fixed at MAX_PROGRESS.
                }
            }
        }

        @Override
        public int getCount() {
            return 2;
        }
    };

    public ArtianStationBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.ARTIAN_STATION_BE.get(), pos, state);
    }

    public ItemStackHandler getItemHandler() {
        return itemHandler;
    }

    public ContainerData getContainerData() {
        return data;
    }

    // Capability handling

    @Override
    public @NotNull <T> LazyOptional<T> getCapability(
            @NotNull Capability<T> cap,
            @Nullable Direction side
    ) {
        if (cap == ForgeCapabilities.ITEM_HANDLER) {
            return lazyItemHandler.cast();
        }

        return super.getCapability(cap, side);
    }

    @Override
    public void onLoad() {
        super.onLoad();
        lazyItemHandler = LazyOptional.of(() -> automationItemHandler);
    }

    @Override
    public void invalidateCaps() {
        super.invalidateCaps();
        lazyItemHandler.invalidate();
    }

    // Inventory dropping

    public void drops() {
        if (level == null || level.isClientSide()) {
            return;
        }

        for (int i = 0; i < itemHandler.getSlots(); i++) {
            ItemStack stack = itemHandler.getStackInSlot(i);

            if (!stack.isEmpty()) {
                Containers.dropItemStack(
                        level,
                        worldPosition.getX(),
                        worldPosition.getY(),
                        worldPosition.getZ(),
                        stack
                );
            }
        }
    }

    // Menu

    @Override
    public Component getDisplayName() {
        return Component.translatable("block.lights_perks.artian_station_block");
    }

    @Nullable
    @Override
    public AbstractContainerMenu createMenu(
            int containerId,
            Inventory playerInventory,
            Player player
    ) {
        return new ArtianStationMenu(
                containerId,
                playerInventory,
                this
        );
    }

    // Saving and loading

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);

        tag.put("inventory", itemHandler.serializeNBT());
        tag.putInt("artian_station.progress", progress);

        if (activeRecipeId != null) {
            tag.putString("artian_station.active_recipe", activeRecipeId.toString());
        }
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);

        itemHandler.deserializeNBT(tag.getCompound("inventory"));

        progress = tag.getInt("artian_station.progress");

        progress = Math.max(0, Math.min(progress, MAX_PROGRESS));

        if (tag.contains("artian_station.active_recipe")) {
            activeRecipeId = ResourceLocation.tryParse(
                    tag.getString("artian_station.active_recipe")
            );
        } else {
            activeRecipeId = null;
        }
    }


    public void tick(Level level, BlockPos pos, BlockState state) {
        if (level.isClientSide()) {
            return;
        }

        ArtianStationRecipe recipe = findMatchingRecipe();

        // No valid recipe: reset the machine.
        if (recipe == null) {
            resetProcessing();
            return;
        }

        // The result slot must be empty before processing can begin.
        if (!canAcceptResult(recipe)) {
            resetProcessing();
            return;
        }

        ResourceLocation recipeId = recipe.getId();

        // A different recipe was inserted. Start its progress from zero.
        if (activeRecipeId == null || !activeRecipeId.equals(recipeId)) {
            activeRecipeId = recipeId;
            progress = 0;
            setChanged();
        }

        // Advance conversion progress.
        progress++;

        setChanged();

        if (progress >= MAX_PROGRESS) {
            completeRecipe(recipe);
        }
    }

    private void resetProcessing() {
        if (progress != 0 || activeRecipeId != null) {
            progress = 0;
            activeRecipeId = null;
            setChanged();
        }
    }

    private boolean canAcceptResult(ArtianStationRecipe recipe) {
        ItemStack output = itemHandler.getStackInSlot(RESULT_SLOT);
        ItemStack result = recipe.getResult();

        return output.isEmpty()
                && !result.isEmpty()
                && result.getCount() <= itemHandler.getSlotLimit(RESULT_SLOT);
    }

    private void completeRecipe(ArtianStationRecipe recipe) {

        // Confirm the recipe is still valid before consuming anything.
        ArtianStationRecipe currentRecipe = findMatchingRecipe();

        if (currentRecipe == null
                || !currentRecipe.getId().equals(recipe.getId())
                || !canAcceptResult(recipe)) {
            resetProcessing();
            return;
        }

        ItemStack result = recipe.getResult();

        // Determine the Artian type before consuming the inputs.
        String artianType = getCraftedArtianType();

        // Store the inherited type on the crafted weapon.
        ArtianWeaponData.setArtianType(result, artianType);

        processing = true;

        try {
            // Consume one item from each of the four Artian slots.
            for (int slot = 0; slot < ARTIAN_SLOTS; slot++) {

                itemHandler.extractItem(slot, 1, false);
            }

            for (ArtianStationRecipe.CostRequirement cost : recipe.getCosts()) {
                int remaining = cost.count();

                for (int slot = COST_SLOTS; slot < INVENTORY_SIZE; slot++) {
                    ItemStack stack = itemHandler.getStackInSlot(slot);

                    if (stack.isEmpty() || !cost.ingredient().test(stack)) {
                        continue;
                    }

                    int consumed = Math.min(remaining, stack.getCount());

                    itemHandler.extractItem(slot, consumed, false);

                    remaining -= consumed;

                    if (remaining <= 0) {
                        break;
                    }
                }
            }

            // Place the crafted item into the result slot.
            itemHandler.setStackInSlot(RESULT_SLOT, result);

        } finally {
            processing = false;
        }

        // Conversion is finished.
        progress = 0;
        activeRecipeId = null;

        setChanged();
    }

    private String getCraftedArtianType() {
        Map<String, Integer> typeCounts = new HashMap<>();

        for (int slot = 0; slot < ARTIAN_SLOTS; slot++) {
            ItemStack stack = itemHandler.getStackInSlot(slot);

            if (stack.isEmpty() || !(stack.getItem() instanceof IArtianItem artianItem)) {
                continue;
            }

            String type = artianItem.getArtianType();

            if (type == null || type.isBlank()) {
                continue;
            }

            typeCounts.merge(type, 1, Integer::sum);
        }

        for (Map.Entry<String, Integer> entry : typeCounts.entrySet()) {
            if (entry.getValue() >= 3) {
                return entry.getKey();
            }
        }

        return "Raw";
    }

    @Nullable
    private ArtianStationRecipe findMatchingRecipe() {
        if (level == null) {
            return null;
        }

        // Create a temporary inventory containing copies of all 8 slots.
        SimpleContainer inventory = new SimpleContainer(INVENTORY_SIZE);

        for (int i = 0; i < INVENTORY_SIZE; i++) {
            inventory.setItem(
                    i,
                    itemHandler.getStackInSlot(i).copy()
            );
        }

        return level.getRecipeManager()
                .getAllRecipesFor(ModRecipes.ARTIAN_STATION_TYPE)
                .stream()
                .filter(recipe -> recipe.matches(inventory, level))
                .findFirst()
                .orElse(null);
    }
}