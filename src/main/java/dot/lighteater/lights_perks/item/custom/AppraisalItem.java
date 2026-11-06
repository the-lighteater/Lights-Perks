package dot.lighteater.lights_perks.item.custom;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import java.util.List;
import java.util.Random;
import java.util.function.Supplier;

public class AppraisalItem extends Item implements IAppraisalItem {

    private final Supplier<? extends Item> resultItem;

    private final TagKey<Item> tableResultTag;

    public AppraisalItem(
            Item.Properties properties,
            Supplier<? extends Item> resultItem
    ) {
        super(properties);

        this.resultItem = resultItem;
        this.tableResultTag = null;
    }

    public AppraisalItem(
            Item.Properties properties,
            TagKey<Item> tableResultTag
    ) {
        super(properties);

        this.resultItem = null;
        this.tableResultTag = tableResultTag;
    }

    @Override
    public ItemStack appraise(ItemStack stack) {
        if (resultItem != null) {
            return appraiseSingle(stack);
        }

        if (tableResultTag != null) {
            return appraiseTable(stack);
        }

        return ItemStack.EMPTY;
    }

    @Override
    public ItemStack appraiseSingle(ItemStack stack) {
        if (resultItem == null) {
            return ItemStack.EMPTY;
        }

        return new ItemStack(resultItem.get());
    }

    @Override
    public ItemStack appraiseTable(ItemStack stack) {
        if (tableResultTag == null) {
            return ItemStack.EMPTY;
        }

        List<Item> possibleItems = BuiltInRegistries.ITEM
                .getTag(tableResultTag)
                .map(tag -> tag.stream()
                        .map(holder -> holder.value())
                        .toList())
                .orElse(List.of());

        if (possibleItems.isEmpty()) {
            return ItemStack.EMPTY;
        }

        Item selectedItem = possibleItems.get(
                new Random().nextInt(possibleItems.size())
        );

        return new ItemStack(selectedItem);
    }
}