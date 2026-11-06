package dot.lighteater.lights_perks.menu.appraisal;

import dot.lighteater.lights_perks.item.custom.AppraisalBagItem;
import dot.lighteater.lights_perks.item.custom.IAppraisalItem;

import dot.lighteater.lights_perks.menu.ModMenus;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

import net.minecraftforge.items.ItemStackHandler;
import net.minecraftforge.items.SlotItemHandler;

public class AppraisalBagMenu extends AbstractContainerMenu {

    private static final String INVENTORY_TAG = "AppraisalItems";
    private static final int BAG_SLOTS = 27;

    private final Inventory playerInventory;
    private final ItemStack bagStack;
    private final int bagInventorySlot;
    private final ItemStackHandler bagInventory;

    // Server constructor
    public AppraisalBagMenu(
            int containerId,
            Inventory playerInventory,
            int bagInventorySlot
    ) {
        super(ModMenus.APPRAISAL_BAG.get(), containerId);

        this.playerInventory = playerInventory;
        this.bagInventorySlot = bagInventorySlot;
        this.bagStack = playerInventory.getItem(bagInventorySlot);

        this.bagInventory = createInventory(bagStack);

        // Appraisal bag: 3 rows x 9 columns
        for (int row = 0; row < 3; row++) {
            for (int column = 0; column < 9; column++) {
                int slot = column + row * 9;

                addSlot(new SlotItemHandler(
                        bagInventory,
                        slot,
                        8 + column * 18,
                        18 + row * 18
                ));
            }
        }

        // Player inventory
        for (int row = 0; row < 3; row++) {
            for (int column = 0; column < 9; column++) {

                int inventorySlot = column + row * 9 + 9;

                addPlayerSlot(
                        playerInventory,
                        inventorySlot,
                        8 + column * 18,
                        84 + row * 18
                );
            }
        }

        // Hotbar
        for (int column = 0; column < 9; column++) {
            addPlayerSlot(
                    playerInventory,
                    column,
                    8 + column * 18,
                    142
            );
        }
    }

    // Client constructor
    public AppraisalBagMenu(
            int containerId,
            Inventory playerInventory,
            FriendlyByteBuf buffer
    ) {
        this(containerId, playerInventory, buffer.readInt());
    }

    private ItemStackHandler createInventory(ItemStack stack) {

        ItemStackHandler handler = new ItemStackHandler(BAG_SLOTS) {

            @Override
            public boolean isItemValid(int slot, ItemStack stack) {
                return !stack.isEmpty()
                        && stack.getItem() instanceof IAppraisalItem;
            }

            @Override
            protected void onContentsChanged(int slot) {
                if (!playerInventory.player.level().isClientSide) {
                    saveInventory();
                }
            }
        };

        if (stack.hasTag() && stack.getTag().contains(INVENTORY_TAG)) {
            handler.deserializeNBT(
                    stack.getTag().getCompound(INVENTORY_TAG)
            );
        }

        return handler;
    }

    private void saveInventory() {
        if (!bagStack.isEmpty()
                && bagStack.getItem() instanceof AppraisalBagItem) {

            bagStack.getOrCreateTag().put(
                    INVENTORY_TAG,
                    bagInventory.serializeNBT()
            );
        }
    }

    private void addPlayerSlot(
            Inventory inventory,
            int inventorySlot,
            int x,
            int y
    ) {
        // Prevent moving the bag while its menu is open.
        if (inventorySlot == bagInventorySlot) {
            addSlot(new Slot(inventory, inventorySlot, x, y) {

                @Override
                public boolean mayPickup(Player player) {
                    return false;
                }

                @Override
                public boolean mayPlace(ItemStack stack) {
                    return false;
                }
            });
        } else {
            addSlot(new Slot(inventory, inventorySlot, x, y));
        }
    }

    @Override
    public boolean stillValid(Player player) {
        return !player.isRemoved()
                && player.getInventory().getItem(bagInventorySlot) == bagStack
                && bagStack.getItem() instanceof AppraisalBagItem;
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {

        ItemStack empty = ItemStack.EMPTY;

        if (index < 0 || index >= slots.size()) {
            return empty;
        }

        Slot slot = slots.get(index);

        if (!slot.hasItem()) {
            return empty;
        }

        ItemStack sourceStack = slot.getItem();
        ItemStack copy = sourceStack.copy();

        // Moving from bag to player inventory.
        if (index < BAG_SLOTS) {

            if (!moveItemStackTo(
                    sourceStack,
                    BAG_SLOTS,
                    slots.size(),
                    true
            )) {
                return empty;
            }

        } else {

            if (sourceStack.getItem() instanceof IAppraisalItem) {

                if (!moveItemStackTo(sourceStack, 0, BAG_SLOTS, false)) {
                    return ItemStack.EMPTY;
                }

            } else {

                // Normal player inventory <-> hotbar movement.
                if (index < 54) {
                    if (!moveItemStackTo(sourceStack, 54, 63, false)) {
                        return ItemStack.EMPTY;
                    }
                } else {
                    if (!moveItemStackTo(sourceStack, 27, 54, false)) {
                        return ItemStack.EMPTY;
                    }
                }
            }
        }

        if (sourceStack.isEmpty()) {
            slot.set(ItemStack.EMPTY);
        } else {
            slot.setChanged();
        }

        slot.onTake(player, sourceStack);

        return copy;
    }

    @Override
    public void removed(Player player) {
        super.removed(player);

        if (!player.level().isClientSide) {
            saveInventory();
        }
    }
}
