package dot.lighteater.lights_perks.block.entity;

import dot.lighteater.lights_perks.item.custom.IAppraisalItem;
import dot.lighteater.lights_perks.item.custom.PouchItem;
import dot.lighteater.lights_perks.menu.appraisal.AppraisalStationMenu;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.Containers;
import net.minecraft.world.MenuProvider;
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

public class AppraisalStationBlockEntity extends BlockEntity implements MenuProvider {

    private static final int INVENTORY_SIZE = 27;

    private static final int MAX_PROGRESS = 70;

    private int currentSlot = 0;
    private int progress = 0;

    // Prevents the inventory from resetting its processing position
    // when the station replaces an item with its appraisal result.
    private boolean processing = false;

    private final ItemStackHandler itemHandler = new ItemStackHandler(INVENTORY_SIZE) {

        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return processing || stack.getItem() instanceof IAppraisalItem;
        }

        @Override
        protected void onContentsChanged(int slot) {
            super.onContentsChanged(slot);

            if (!processing) {
                currentSlot = 0;
                progress = 0;
            }

            setChanged();
        }

        @Override
        public @NotNull ItemStack extractItem(int slot, int amount, boolean simulate) {
            return super.extractItem(slot, amount, simulate);
        }

        @Override
        public int getSlotLimit(int slot) {
            return 1;
        }
    };

    // Automation-only handler.
// Insertion accepts appraisal items; extraction only allows appraisal results.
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
            // The underlying handler already validates IAppraisalItem.
            return itemHandler.insertItem(slot, stack, simulate);
        }

        @Override
        public ItemStack extractItem(int slot, int amount, boolean simulate) {
            ItemStack stack = itemHandler.getStackInSlot(slot);

            // Automation cannot extract items that are still awaiting appraisal.
            if (stack.isEmpty() || stack.getItem() instanceof IAppraisalItem) {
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
                case 2 -> currentSlot;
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
                case 2 -> currentSlot = value;
            }
        }

        @Override
        public int getCount() {
            return 3;
        }
    };

    public AppraisalStationBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.APPRAISAL_STATION_BE.get(), pos, state);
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
        return Component.translatable("block.lights_perks.appraisal_station");
    }

    @Nullable
    @Override
    public AbstractContainerMenu createMenu(
            int containerId,
            Inventory playerInventory,
            Player player
    ) {
        return new AppraisalStationMenu(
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
        tag.putInt("appraisal_station.progress", progress);
        tag.putInt("appraisal_station.current_slot", currentSlot);
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);

        itemHandler.deserializeNBT(tag.getCompound("inventory"));

        progress = tag.getInt("appraisal_station.progress");

        currentSlot = tag.getInt("appraisal_station.current_slot");

        currentSlot = Math.max(0, Math.min(currentSlot, INVENTORY_SIZE));
        progress = Math.max(0, Math.min(progress, MAX_PROGRESS));
    }

    // Appraisal processing

    public void tick(Level level, BlockPos pos, BlockState state) {
        if (level.isClientSide()) {
            return;
        }

        // Skip empty slots and items that cannot be appraised.
        while (currentSlot < INVENTORY_SIZE) {
            ItemStack stack = itemHandler.getStackInSlot(currentSlot);

            if (!stack.isEmpty() && stack.getItem() instanceof IAppraisalItem) {
                break;
            }

            currentSlot++;
            progress = 0;
            setChanged();
        }

        // All 27 slots have been checked.
        if (currentSlot >= INVENTORY_SIZE) {
            return;
        }

        ItemStack input = itemHandler.getStackInSlot(currentSlot);

        // Advance appraisal progress.
        progress++;

        setChanged();

        if (progress >= MAX_PROGRESS) {
            appraiseCurrentItem(input);
        }
    }

    private void appraiseCurrentItem(ItemStack input) {
        if (input.isEmpty() || !(input.getItem() instanceof IAppraisalItem appraisalItem)) {
            currentSlot++;
            progress = 0;
            setChanged();
            return;
        }

        // Give the appraisal item a copy so it cannot accidentally
        // modify the inventory stack directly.
        ItemStack result = appraisalItem.appraise(input.copy());

        if (result == null) {
            result = ItemStack.EMPTY;
        }

        // Replace the original item in the same slot.
        processing = true;

        try {
            itemHandler.setStackInSlot(currentSlot, result.copy());
        } finally {
            processing = false;
        }

        // Move to the next slot.
        currentSlot++;
        progress = 0;

        setChanged();
    }
}