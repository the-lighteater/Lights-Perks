package dot.lighteater.lights_perks.item.custom;

import dot.lighteater.lights_perks.menu.appraisal.AppraisalBagMenu;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraftforge.network.NetworkHooks;

public class AppraisalBagItem extends Item {

    public AppraisalBagItem(Item.Properties properties) {
        super(properties.stacksTo(1));
    }

    @Override
    public InteractionResultHolder<ItemStack> use(
            Level level,
            Player player,
            InteractionHand hand
    ) {
        ItemStack stack = player.getItemInHand(hand);

        if (!level.isClientSide && player instanceof ServerPlayer serverPlayer) {

            int inventorySlot = hand == InteractionHand.MAIN_HAND
                    ? player.getInventory().selected
                    : 40; // Offhand inventory index

            NetworkHooks.openScreen(
                    serverPlayer,
                    new net.minecraft.world.MenuProvider() {

                        @Override
                        public Component getDisplayName() {
                            return Component.translatable(
                                    "container.lights_perks.appraisal_bag"
                            );
                        }

                        @Override
                        public net.minecraft.world.inventory.AbstractContainerMenu
                        createMenu(
                                int containerId,
                                net.minecraft.world.entity.player.Inventory inventory,
                                Player player
                        ) {
                            return new AppraisalBagMenu(
                                    containerId,
                                    inventory,
                                    inventorySlot
                            );
                        }
                    },
                    buffer -> buffer.writeInt(inventorySlot)
            );
        }

        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }
}
