package dot.lighteater.lights_perks.event;

import dot.lighteater.lights_perks.LightsPerks;
import dot.lighteater.lights_perks.item.custom.ChargeBladeData;
import dot.lighteater.lights_perks.item.custom.ChargeBladeEffects;
import dot.lighteater.lights_perks.item.custom.ChargeBladeItem;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.living.LivingKnockBackEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.LogicalSide;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = LightsPerks.MODID)
public class ChargeBladeEvents {

    private static final String GUARD_START = "lights_perks_guard_start";

    private static final String PERFECT_GUARD_TICK = "lights_perks_perfect_guard_tick";

    private static final String NORMAL_GUARD_TICK = "lights_perks_normal_guard_tick";


    @SubscribeEvent
    public static void onChargeBladeBlock(LivingHurtEvent event) {
        if (!(event.getEntity() instanceof Player player)) return;

        if (!player.isUsingItem()) return;

        if (!(player.getUseItem().getItem() instanceof ChargeBladeItem)) return;

        long gameTime = player.level().getGameTime();

        long guardStart = player.getPersistentData().getLong(GUARD_START);

        long elapsed = gameTime - guardStart;

        if (elapsed >= 0 && elapsed <= ChargeBladeData.perfectGuardWindowTicks) {
            event.setCanceled(true);

            ChargeBladeEffects.perfectGuard(player);

            LightsPerks.LOGGER.debug("Perfect Guard fired...");

            player.getPersistentData().putLong(PERFECT_GUARD_TICK, gameTime);

            ChargeBladeData.addCharge(ChargeBladeData.perfectGuardChargeReward, player.getUseItem());

            player.level().playLocalSound(
                    BlockPos.containing(player.position()),
                    SoundEvents.TOTEM_USE,
                    SoundSource.PLAYERS,
                    1,
                    1,
                    false
            );

            return;
        }

        if (event.getSource().getEntity() == null) return;

        Vec3 dirToAttacker = event.getSource().getEntity().position().subtract(player.position()).normalize();

        Vec3 lookDir = player.getLookAngle();

        float FRONT_DOT_THRESHOLD = 0.0f;
        float DAMAGE_REDUCTION = ChargeBladeData.normalGuardDamageReduction;

        if (ChargeBladeData.isShieldCharged(player.getUseItem(), player.level().getGameTime())) {
            DAMAGE_REDUCTION = ChargeBladeData.chargedGuardDamageReduction;
            LightsPerks.LOGGER.debug("Charged Normal Guard fired...");
        } else {
            ChargeBladeEffects.standardGuard(player);
        }

        if (lookDir.dot(dirToAttacker) <= FRONT_DOT_THRESHOLD) return;

        float rewardAmount = event.getAmount() * (1.0f + (DAMAGE_REDUCTION / 4));
        float newAmount = event.getAmount() * (1.0f - DAMAGE_REDUCTION);

        player.level().playLocalSound(
                BlockPos.containing(player.position()),
                SoundEvents.SHIELD_BLOCK,
                SoundSource.PLAYERS,
                1,
                1,
                false
        );

        player.getPersistentData().putLong(NORMAL_GUARD_TICK, gameTime);

        ChargeBladeData.addCharge(rewardAmount, player.getUseItem());

        event.setAmount(newAmount);
    }

    @SubscribeEvent
    public static void onKnockback(LivingKnockBackEvent event) {
        if (!(event.getEntity() instanceof Player player)) return;

        if (!player.isUsingItem()) return;

        if (!(player.getUseItem().getItem() instanceof ChargeBladeItem)) return;

        long gameTime = player.level().getGameTime();

        long guardStart = player.getPersistentData().getLong(GUARD_START);

        long elapsed = gameTime - guardStart;

        if (elapsed >= 0 && elapsed <= ChargeBladeData.perfectGuardWindowTicks) {
            event.setCanceled(true);

            player.getPersistentData().putLong(PERFECT_GUARD_TICK, gameTime);

            ChargeBladeData.addCharge(ChargeBladeData.perfectGuardChargeReward, player.getUseItem());

            player.level().playLocalSound(
                    BlockPos.containing(player.position()),
                    SoundEvents.TOTEM_USE,
                    SoundSource.PLAYERS,
                    1,
                    1,
                    false
            );

            return;
        }

        float knockbackStrength = event.getOriginalStrength();

        if (ChargeBladeData.isShieldCharged(player.getUseItem(), player.level().getGameTime())) {
            knockbackStrength *= (1.0f - ChargeBladeData.chargedGuardKnockbackReduction);
        } else {
            knockbackStrength *= (1.0f - ChargeBladeData.normalGuardKnockbackReduction);
        }

        player.getPersistentData().putLong(NORMAL_GUARD_TICK, gameTime);

        event.setStrength(knockbackStrength);
    }

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || event.side != LogicalSide.SERVER) return;

        Player player = event.player;
        ItemStack stack = player.getMainHandItem();

        if (!ChargeBladeData.isShieldChargePending(stack)) return;

        if (!(stack.getItem() instanceof ChargeBladeItem)) {
            ChargeBladeData.cancelShieldCharge(stack);
            return;
        }

        boolean activated = ChargeBladeData.finishShieldCharge(stack, player.level().getGameTime());

        if (activated) ChargeBladeEffects.shieldCharged(player);
    }
}
