package dot.lighteater.lights_perks.item.custom;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

public class ChargeBladeEffects {

    public static void standardGuard(Player player) {
        if (!(player.level() instanceof ServerLevel level)) return;

        level.playSound(null, player.blockPosition(),
                SoundEvents.SHIELD_BLOCK,
                SoundSource.PLAYERS,
                0.8f,
                0.9f + level.random.nextFloat()
        );

        level.sendParticles(
                ParticleTypes.CRIT,
                player.getX(),
                player.getY() + 1.0,
                player.getZ(),
                5,
                0.25, 0.3, 0.25,
                0.04
        );
    }

    public static void shieldCharged(Player player) {
        if (!(player.level() instanceof ServerLevel level)) return;

        level.playSound(null, player.blockPosition(),
                SoundEvents.BEACON_POWER_SELECT,
                SoundSource.PLAYERS,
                0.9f, 1.2f
        );

        level.sendParticles(
                ParticleTypes.ENCHANT,
                player.getX(),
                player.getY() + 1.0,
                player.getZ(),
                30,
                0.5, 0.7, 0.5,
                0.8
        );

        level.sendParticles(
                ParticleTypes.ELECTRIC_SPARK,
                player.getX(),
                player.getY() + 1.0,
                player.getZ(),
                12,
                0.45, 0.6, 0.45,
                0.08
        );
    }

    public static void perfectGuard(Player player) {
        if (!(player.level() instanceof ServerLevel level)) return;

        Vec3 look = player.getLookAngle();

        double x = player.getX() + look.x * 0.8;
        double y = player.getY() + player.getBbHeight() * 0.65;
        double z = player.getZ() + look.z * 0.8;

        level.playSound(null, player.blockPosition(),
                SoundEvents.AMETHYST_BLOCK_CHIME,
                SoundSource.PLAYERS,
                1f, 1.35f
        );

        level.sendParticles(
                ParticleTypes.ENCHANT,
                x, y, z,
                12,
                0.3, 0.3, 0.3,
                0.5
        );

        level.sendParticles(
                ParticleTypes.ELECTRIC_SPARK,
                x, y, z,
                16,
                0.35, 0.35, 0.35,
                0.12
        );
    }
}
