package dot.lighteater.lights_perks.item.custom;

import com.github.alexthe666.citadel.repack.jcodec.common.DictionaryCompressor;
import dot.lighteater.lights_perks.LightsPerks;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.level.Level;

import javax.swing.plaf.basic.BasicMenuUI;
import java.util.HashMap;
import java.util.Map;


public class ChargeBladeItem extends SwordItem {

    public ChargeBladeItem(Tier pTier, int pAttackDamageModifier, float pAttackSpeedModifier, Properties pProperties) {
        super(pTier, pAttackDamageModifier, pAttackSpeedModifier, pProperties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level pLevel, Player pPlayer, InteractionHand pUsedHand) {
        ItemStack stack = pPlayer.getItemInHand(pUsedHand);

        if (pUsedHand != InteractionHand.MAIN_HAND) {
            return InteractionResultHolder.pass(stack);
        }

        if (ChargeBladeData.isShieldChargePending(stack)) {
            return InteractionResultHolder.sidedSuccess(stack, pLevel.isClientSide);
        }

        if (!pLevel.isClientSide) {
            pPlayer.getPersistentData().putLong(
                    "lights_perks_guard_start",
                    pLevel.getGameTime()
            );
        }

        pPlayer.startUsingItem(pUsedHand);

        return InteractionResultHolder.sidedSuccess(stack, pLevel.isClientSide);
    }

    @Override
    public UseAnim getUseAnimation(ItemStack pStack) {
        return UseAnim.BLOCK;
    }

    @Override
    public int getUseDuration(ItemStack pStack) {
        return 7200;
    }

    @Override
    public boolean hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        if (!attacker.level().isClientSide) {
            ChargeBladeData.addCharge(this.getDamage(), stack);
        }

        return super.hurtEnemy(stack, target, attacker);

    }
}
