package dot.lighteater.lights_perks.menu.artian;

import com.ibm.icu.impl.Pair;
import dot.lighteater.lights_perks.block.ModBlocks;
import dot.lighteater.lights_perks.block.entity.ArtianStationBlockEntity;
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

import java.util.ArrayList;
import java.util.List;

public class ArtianStationMenu extends AbstractContainerMenu {

    private final ArtianStationBlockEntity blockEntity;
    private final ContainerLevelAccess levelAccess;
    private final ContainerData data;

    public final int screenWidth = 176;
    public final int screenHeight = 226;

    private final int slotSize = 18;

    public final List<Pair<Integer, Integer>> slotCoords = new ArrayList<>();

    // Server constructor
    public ArtianStationMenu(
            int containerId,
            Inventory playerInventory,
            ArtianStationBlockEntity blockEntity
    ) {
        this(
                containerId,
                playerInventory,
                blockEntity,
                blockEntity.getContainerData()
        );
    }

    private ArtianStationMenu(
            int containerId,
            Inventory playerInventory,
            ArtianStationBlockEntity blockEntity,
            ContainerData data
    ) {
        super(ModMenus.ARTIAN_STATION.get(), containerId);

        this.blockEntity = blockEntity;
        this.levelAccess = ContainerLevelAccess.create(
                playerInventory.player.level(),
                blockEntity.getBlockPos()
        );
        this.data = data;

        addArtianSlots(0, ((this.screenWidth / 2) - (this.slotSize / 2)), 18);

        addArtianSlots(1, ((this.screenWidth / 4) - (this.slotSize / 2)), 54);

        addArtianSlots(2, ((3 * (this.screenWidth / 4)) - (this.slotSize / 2)), 54);

        addArtianSlots(3, ((this.screenWidth / 2) - (this.slotSize / 2)), 90);

        addArtianSlots(4, ((this.screenWidth / 2) - (this.slotSize / 2)), 54);

        addArtianSlots(5, ((this.screenWidth / 2) - (this.slotSize / 2) - 36), 114);
        addArtianSlots(6, ((this.screenWidth / 2) - (this.slotSize / 2)), 114);
        addArtianSlots(7, ((this.screenWidth / 2) - (this.slotSize / 2) + 36), 114);

        // Player inventory.
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                this.addSlot(new Slot(
                        playerInventory,
                        col + row * 9 + 9,
                        8 + col * 18,
                        144 + row * 18
                ));
            }
        }

        // Player hotbar.
        for (int col = 0; col < 9; col++) {
            this.addSlot(new Slot(
                    playerInventory,
                    col,
                    8 + col * 18,
                    202
            ));
        }

        addDataSlots(data);
    }

    private void addArtianSlots(int slotID, int x, int y) {
        this.addSlot(new SlotItemHandler(
                blockEntity.getItemHandler(),
                slotID,
                x,
                y
        ));

        slotCoords.add(Pair.of(x, y));
    }

    // Client constructor
    public ArtianStationMenu(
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

    private static ArtianStationBlockEntity getBlockEntity(
            Inventory playerInventory,
            BlockPos pos
    ) {
        if (playerInventory.player.level().getBlockEntity(pos)
                instanceof ArtianStationBlockEntity blockEntity) {
            return blockEntity;
        }

        throw new IllegalStateException("Artian Station block entity not found!");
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
                ModBlocks.ARTIAN_STATION_BLOCK.get()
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
        if (index < 8) {

            if (!this.moveItemStackTo(stack, 8, 44, true)) {
                return ItemStack.EMPTY;
            }
        }

        // Player inventory -> station.
        else {

            if (!this.moveItemStackTo(stack, 0, 8, false)) {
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