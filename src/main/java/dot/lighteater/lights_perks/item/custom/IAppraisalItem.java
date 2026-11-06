package dot.lighteater.lights_perks.item.custom;

import net.minecraft.world.item.ItemStack;

public interface IAppraisalItem {
    ItemStack appraiseSingle(ItemStack stack);
    ItemStack appraiseTable(ItemStack stack);
    ItemStack appraise(ItemStack stack);
}