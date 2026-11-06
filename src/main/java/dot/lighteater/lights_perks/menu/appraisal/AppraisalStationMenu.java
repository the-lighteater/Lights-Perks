package dot.lighteater.lights_perks.menu.appraisal;

import dot.lighteater.lights_perks.block.ModBlocks;
import dot.lighteater.lights_perks.block.entity.AppraisalStationBlockEntity;

import dot.lighteater.lights_perks.item.custom.IAppraisalItem;
import dot.lighteater.lights_perks.menu.ModMenus;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

import net.minecraftforge.items.SlotItemHandler;

public class AppraisalStationMenu extends AbstractContainerMenu {

    private final AppraisalStationBlockEntity blockEntity;
    private final ContainerLevelAccess levelAccess;
    private final ContainerData data;

    // Server constructor
    public AppraisalStationMenu(
            int containerId,
            Inventory playerInventory,
            AppraisalStationBlockEntity blockEntity
    ) {
        this(
                containerId,
                playerInventory,
                blockEntity,
                blockEntity.getContainerData()
        );
    }

    private AppraisalStationMenu(
            int containerId,
            Inventory playerInventory,
            AppraisalStationBlockEntity blockEntity,
            ContainerData data
    ) {
        super(ModMenus.APPRAISAL_STATION.get(), containerId);

        this.blockEntity = blockEntity;
        this.levelAccess = ContainerLevelAccess.create(
                playerInventory.player.level(),
                blockEntity.getBlockPos()
        );
        this.data = data;

        // Station inventory: 3 rows x 9 columns.
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                int slot = col + row * 9;

                this.addSlot(new AppraisalSlot(
                        blockEntity.getItemHandler(),
                        slot,
                        8 + col * 18,
                        18 + row * 18
                ));
            }
        }

        // Player inventory.
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                this.addSlot(new Slot(
                        playerInventory,
                        col + row * 9 + 9,
                        8 + col * 18,
                        84 + row * 18
                ));
            }
        }

        // Player hotbar.
        for (int col = 0; col < 9; col++) {
            this.addSlot(new Slot(
                    playerInventory,
                    col,
                    8 + col * 18,
                    142
            ));
        }

        addDataSlots(data);
    }

    // Client constructor
    public AppraisalStationMenu(
            int containerId,
            Inventory playerInventory,
            FriendlyByteBuf buffer
    ) {
        this(
                containerId,
                playerInventory,
                getBlockEntity(playerInventory, buffer.readBlockPos())
        );
    }

    private static AppraisalStationBlockEntity getBlockEntity(
            Inventory playerInventory,
            BlockPos pos
    ) {
        if (playerInventory.player.level().getBlockEntity(pos)
                instanceof AppraisalStationBlockEntity blockEntity) {
            return blockEntity;
        }

        throw new IllegalStateException("Appraisal Station block entity not found!");
    }

    public int getProgress() {
        return data.get(0);
    }

    public int getMaxProgress() {
        return data.get(1);
    }

    public int getCurrentSlot() {
        return data.get(2);
    }

    @Override
    public boolean stillValid(Player player) {
        return stillValid(
                levelAccess,
                player,
                ModBlocks.APPRAISAL_STATION_BLOCK.get()
        );
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {

        if (index < 0 || index >= this.slots.size()) {
            return ItemStack.EMPTY;
        }

        Slot slot = this.slots.get(index);

        if (!slot.hasItem()) {
            return ItemStack.EMPTY;
        }

        ItemStack stack = slot.getItem();
        ItemStack original = stack.copy();

        // Station -> player inventory.
        if (index < 27) {

            // Do not allow unprocessed appraisal items to be extracted.
            if (stack.getItem() instanceof IAppraisalItem) {
                return ItemStack.EMPTY;
            }

            if (!this.moveItemStackTo(stack, 27, 63, true)) {
                return ItemStack.EMPTY;
            }
        }

        // Player inventory -> station.
        else {

            // Only appraisal items can enter the station.
            if (!(stack.getItem() instanceof IAppraisalItem)) {
                return ItemStack.EMPTY;
            }

            if (!this.moveItemStackTo(stack, 0, 27, false)) {
                return ItemStack.EMPTY;
            }
        }

        if (stack.isEmpty()) {
            slot.set(ItemStack.EMPTY);
        } else {
            slot.setChanged();
        }

        slot.onTake(player, stack);

        return original;
    }
}