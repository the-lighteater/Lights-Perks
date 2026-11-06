
package dot.lighteater.lights_perks.event;

import dot.lighteater.lights_perks.LightsPerks;
import dot.lighteater.lights_perks.ServerConfig;
import dot.lighteater.lights_perks.item.custom.PouchItem;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import top.theillusivec4.curios.api.CuriosApi;

import java.util.*;

@Mod.EventBusSubscriber(modid = LightsPerks.MODID)
public class PouchEvents {

    private static final String POUCH_SLOT = "pouch";

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onPlayerLoggedIn(PlayerEvent.PlayerLoggedInEvent event) {
        refreshPouchSlots(event.getEntity());
    }

    public static void refreshPouchSlots(Player player) {

        if (player.level().isClientSide) {
            return;
        }

        CuriosApi.getCuriosInventory(player).ifPresent(handler -> {

            // Find the equipped pouch stack.
            ItemStack equippedPouchStack = ItemStack.EMPTY;
            PouchItem equippedPouch = null;

            var pouchHandler = handler.getStacksHandler(POUCH_SLOT).orElse(null);

            if (pouchHandler != null) {
                for (int i = 0; i < pouchHandler.getSlots(); i++) {

                    ItemStack stack = pouchHandler.getStacks().getStackInSlot(i);

                    if (!stack.isEmpty() && stack.getItem() instanceof PouchItem pouch) {
                        equippedPouch = pouch;
                        equippedPouchStack = stack;
                        break;
                    }
                }
            }

            Set<String> availableSlots = new HashSet<>();

            for (String slot : handler.getCurios().keySet()) {

                if (slot.equals(POUCH_SLOT)) {
                    continue;
                }

                UUID modifierUUID = PouchItem.getModifierUUID(slot);

                handler.removeSlotModifier(slot, modifierUUID);

                var stacksHandler = handler.getStacksHandler(slot).orElse(null);

                if (stacksHandler == null) {
                    continue;
                }

                if (stacksHandler.getSlots() > 0) {

                    if (ServerConfig.blacklistedCurioIds.get().contains(slot)) {
                        LightsPerks.LOGGER.debug(
                                "[Pouch Loader] Skipping blacklisted slot: {}",
                                slot
                        );
                        continue;
                    }

                    availableSlots.add(slot);
                }
            }

            Map<String, Integer> desiredSlotAmounts =
                    equippedPouch == null
                            ? Collections.emptyMap()
                            : equippedPouch.getSlotAmounts(
                            equippedPouchStack,
                            availableSlots
                    );

            for (String slot : handler.getCurios().keySet()) {

                if (slot.equals(POUCH_SLOT)) continue;

                var stacksHandler = handler.getStacksHandler(slot).orElse(null);

                if (stacksHandler == null) continue;

                int currentSlots = stacksHandler.getSlots();

                int desiredSlots = Math.max(
                        0, desiredSlotAmounts.getOrDefault(slot, 0)
                );

                int modifierAmount = desiredSlots - currentSlots;

                if (modifierAmount != 0) {
                    handler.addTransientSlotModifier(
                            slot,
                            PouchItem.getModifierUUID(slot),
                            "lights_perks:pouch_slots",
                            modifierAmount,
                            net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation.ADDITION
                    );
                }
            }
        });
    }

    public static void initializePouchSlots(ItemStack pouchStack, Player player) {

        if (player.level().isClientSide || pouchStack.isEmpty()) {
            return;
        }

        if (!(pouchStack.getItem() instanceof PouchItem pouch)) {
            return;
        }

        // Do not regenerate an existing pouch.
        CompoundTag tag = pouchStack.getTag();

        if (tag != null && tag.contains("PouchSlots", Tag.TAG_COMPOUND)) {
            return;
        }

        CuriosApi.getCuriosInventory(player).ifPresent(handler -> {

            Set<String> availableSlots = new HashSet<>();

            for (String slot : handler.getCurios().keySet()) {

                if (slot.equals(POUCH_SLOT)) {
                    continue;
                }

                // Remove the pouch's existing modifier temporarily
                // so we can determine which slots are naturally available.
                handler.removeSlotModifier(
                        slot,
                        PouchItem.getModifierUUID(slot)
                );

                var stacksHandler = handler.getStacksHandler(slot).orElse(null);

                if (stacksHandler == null || stacksHandler.getSlots() <= 0) {
                    continue;
                }

                if (ServerConfig.blacklistedCurioIds.get().contains(slot)) {
                    LightsPerks.LOGGER.debug(
                            "[Pouch Loader] Skipping blacklisted slot: {}",
                            slot
                    );
                    continue;
                }

                availableSlots.add(slot);
            }

            // Generate and save the distribution on this specific ItemStack.
            pouch.getSlotAmounts(pouchStack, availableSlots);

            // Restore the currently equipped pouch's slot modifiers.
            refreshPouchSlots(player);
        });
    }
}
