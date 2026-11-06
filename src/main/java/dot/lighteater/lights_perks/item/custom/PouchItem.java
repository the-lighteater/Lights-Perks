
package dot.lighteater.lights_perks.item.custom;

import dot.lighteater.lights_perks.LightsPerks;
import dot.lighteater.lights_perks.event.PouchEvents;
import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import top.theillusivec4.curios.api.SlotContext;
import top.theillusivec4.curios.api.type.capability.ICurioItem;

import java.nio.charset.StandardCharsets;
import java.util.*;

public class PouchItem extends Item implements ICurioItem {

    private final int level;

    private static final String SLOTS_TAG = "PouchSlots";

    public PouchItem(Item.Properties properties, int level) {
        super(properties);

        this.level = Math.max(1, Math.min(4, level));
    }

    @Override
    public void inventoryTick(
            ItemStack stack,
            Level level,
            Entity entity,
            int slotId,
            boolean isSelected
    ) {
        super.inventoryTick(stack, level, entity, slotId, isSelected);

        if (level.isClientSide || !(entity instanceof Player player)) {
            return;
        }

        CompoundTag tag = stack.getTag();

        // Already generated: do not reroll.
        if (tag != null && tag.contains(SLOTS_TAG, Tag.TAG_COMPOUND)) {
            return;
        }

        PouchEvents.initializePouchSlots(stack, player);
    }

    @Override
    public void appendHoverText(
            ItemStack stack,
            Level level,
            List<Component> tooltip,
            TooltipFlag flag
    ) {
        super.appendHoverText(stack, level, tooltip, flag);

        tooltip.add(Component.empty());

        tooltip.add(Component.literal("Level: " + getLevel())
                .withStyle(ChatFormatting.GOLD));

        CompoundTag tag = stack.getTag();

        if (tag == null || !tag.contains(SLOTS_TAG, Tag.TAG_COMPOUND)) {
            tooltip.add(Component.literal("Slots: Not generated")
                    .withStyle(ChatFormatting.GRAY));
            return;
        }

        CompoundTag slotsTag = tag.getCompound(SLOTS_TAG);

        List<String> sortedSlots = new ArrayList<>(slotsTag.getAllKeys());
        Collections.sort(sortedSlots);

        for (String slot : sortedSlots) {

            int amount = slotsTag.getInt(slot);

            if (amount <= 0) {
                continue;
            }

            tooltip.add(
                    Component.translatable("curios.identifier." + slot)
                            .append(Component.literal(": " + amount))
                            .withStyle(ChatFormatting.GRAY)
            );
        }
    }

    public static UUID getModifierUUID(String slot) {
        return UUID.nameUUIDFromBytes(
                ("lights_perks:pouch/" + slot)
                        .getBytes(StandardCharsets.UTF_8)
        );
    }

    @Override
    public void onEquip(
            SlotContext slotContext,
            ItemStack prevStack,
            ItemStack stack
    ) {
        if (slotContext.entity() instanceof Player player) {
            PouchEvents.refreshPouchSlots(player);
        }
    }

    @Override
    public void onUnequip(
            SlotContext slotContext,
            ItemStack newStack,
            ItemStack stack
    ) {
        if (slotContext.entity() instanceof Player player) {
            PouchEvents.refreshPouchSlots(player);
        }
    }

    public Map<String, Integer> getSlotAmounts(
            ItemStack stack,
            Collection<String> availableSlots
    ) {
        if (stack.isEmpty() || !(stack.getItem() instanceof PouchItem)) {
            return Collections.emptyMap();
        }

        CompoundTag tag = stack.getOrCreateTag();

        if (!tag.contains(SLOTS_TAG, Tag.TAG_COMPOUND)) {
            int level = getLevel();

            Map<String, Integer> generatedSlots =
                    generateCurioSlots(level, availableSlots);

            if (generatedSlots.isEmpty()) {
                return Collections.emptyMap();
            }

            CompoundTag slotsTag = new CompoundTag();

            for (Map.Entry<String, Integer> entry : generatedSlots.entrySet()) {
                slotsTag.putInt(entry.getKey(), entry.getValue());
            }

            tag.put(SLOTS_TAG, slotsTag);
        }

        CompoundTag slotsTag = tag.getCompound(SLOTS_TAG);
        Map<String, Integer> slots = new HashMap<>();

        for (String key : slotsTag.getAllKeys()) {
            int amount = slotsTag.getInt(key);

            if (amount > 0) {
                slots.put(key, amount);
            }
        }

        LightsPerks.LOGGER.info(
                "[Pouch Debug] Level: {}, Generated slots: {}, Total: {}",
                getLevel(),
                slots,
                slots.values().stream().mapToInt(Integer::intValue).sum()
        );

        return slots;
    }

    private Map<String, Integer> generateCurioSlots(
            int level,
            Collection<String> availableSlots
    ) {
        Map<String, Integer> curioSlots = new HashMap<>();

        if (availableSlots == null || availableSlots.isEmpty()) {
            LightsPerks.LOGGER.warn(
                    "[Pouch Loader] No enabled Curios slots available for level {}",
                    level
            );

            return curioSlots;
        }

        List<String> curioIDs = new ArrayList<>(availableSlots);
        Random rand = new Random();

        for (int i = 0; i < level * 2; i++) {
            String id = curioIDs.get(rand.nextInt(curioIDs.size()));

            curioSlots.merge(id, 1, Integer::sum);
        }

        LightsPerks.LOGGER.debug(
                "[Pouch Loader] Generated level {} pouch: {}",
                level,
                curioSlots
        );

        return curioSlots;
    }

    public int getLevel() {
        return level;
    }
}
