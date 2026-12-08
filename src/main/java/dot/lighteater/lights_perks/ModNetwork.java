package dot.lighteater.lights_perks;

import dot.lighteater.lights_perks.item.custom.ChargeBladeData;
import dot.lighteater.lights_perks.item.custom.ChargeBladeItem;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;

import java.nio.channels.Channel;
import java.util.function.Supplier;

public class ModNetwork {

    private static final String PROTOCOL = "1";

    public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            new ResourceLocation(LightsPerks.MODID, "main"),
            () -> PROTOCOL,
            PROTOCOL::equals,
            PROTOCOL::equals
    );

    private static int packetId = 0;

    private static int id() {
        return packetId++;
    }

    public static void init() {
        CHANNEL.registerMessage(
                id(),
                OpenPerkMenuPacket.class,
                (packet, buffer) -> {
                },
                buffer -> new OpenPerkMenuPacket(),
                OpenPerkMenuPacket::handle
        );

        CHANNEL.registerMessage(
                id(),
                SkillActivationPacket.class,
                SkillActivationPacket::encode,
                SkillActivationPacket::new,
                SkillActivationPacket::handle
        );

        CHANNEL.registerMessage(
                id(),
                LoadVialsPacket.class,
                LoadVialsPacket::encode,
                LoadVialsPacket::decode,
                LoadVialsPacket::handle
        );

        CHANNEL.registerMessage(
                id(),
                StartShieldChargePacket.class,
                StartShieldChargePacket::encode,
                StartShieldChargePacket::decode,
                StartShieldChargePacket::handle
        );

        CHANNEL.registerMessage(
                id(),
                ToggleAxeModePacket.class,
                ToggleAxeModePacket::encode,
                ToggleAxeModePacket::decode,
                ToggleAxeModePacket::handle
        );
    }

    public static void sendStartShieldChargeRequest() {
        CHANNEL.sendToServer(new StartShieldChargePacket());
    }

    public static void sendLoadVialsRequest() {
        CHANNEL.sendToServer(new LoadVialsPacket());
    }

    public static void sendToggleAxeModeRequest() {
        CHANNEL.sendToServer(new ToggleAxeModePacket());
    }

    public static void sendOpenPerkMenu() {
        LightsPerks.LOGGER.debug("Sending packet");
        CHANNEL.sendToServer(new OpenPerkMenuPacket());
    }

    public static void sendSkillActivation(
            net.minecraft.server.level.ServerPlayer player,
            String message,
            boolean activated
    ) {
        CHANNEL.send(
                net.minecraftforge.network.PacketDistributor.PLAYER.with(() -> player),
                new SkillActivationPacket(message, activated)
        );
    }

    public static class LoadVialsPacket {

        public LoadVialsPacket() {}

        public static void encode(
                LoadVialsPacket packet,
                FriendlyByteBuf buf
        ) {
            // No fields to encode.
        }

        public static LoadVialsPacket decode(FriendlyByteBuf buf) {
            return new LoadVialsPacket();
        }

        public static void handle(
                LoadVialsPacket packet,
                Supplier<NetworkEvent.Context> contextSupplier
        ) {
            NetworkEvent.Context context = contextSupplier.get();

            context.enqueueWork(() -> {
                ServerPlayer player = context.getSender();

                if (player == null) {
                    return;
                }

                ItemStack stack = player.getMainHandItem();

                if (!(stack.getItem() instanceof ChargeBladeItem)) {
                    return;
                }

                if (!player.isUsingItem()) return;

                ChargeBladeData.loadVials(stack);

                LightsPerks.LOGGER.debug(
                        "Vial states: {}",
                        ChargeBladeData.getVialStates(stack)
                );
            });

            context.setPacketHandled(true);
        }
    }

    public static class StartShieldChargePacket {
        public StartShieldChargePacket() {}

        public static void encode(
                StartShieldChargePacket packet,
                FriendlyByteBuf buf
        ) {
        }

        public static StartShieldChargePacket decode(FriendlyByteBuf buf) {
            return new StartShieldChargePacket();
        }

        public static void handle(StartShieldChargePacket packet, Supplier<NetworkEvent.Context> contextSupplier) {
            NetworkEvent.Context context = contextSupplier.get();

            context.enqueueWork(() -> {
                ServerPlayer player = context.getSender();

                if (player == null) {
                    return;
                }

                ItemStack stack = player.getMainHandItem();

                if (!(stack.getItem() instanceof ChargeBladeItem)) {
                    return;
                }
                boolean started = ChargeBladeData.beginShieldCharge(stack, player.level().getGameTime());

                if (started) {
                    player.stopUsingItem();
                }

            });

            context.setPacketHandled(true);
        }
    }

    public static class ToggleAxeModePacket {
        public ToggleAxeModePacket() {}

        public static void encode(
                ToggleAxeModePacket packet,
                FriendlyByteBuf buf
        ) {
        }

        public static ToggleAxeModePacket decode(FriendlyByteBuf buf) {
            return new ToggleAxeModePacket();
        }

        public static void handle(ToggleAxeModePacket packet, Supplier<NetworkEvent.Context> contextSupplier) {
            NetworkEvent.Context context = contextSupplier.get();

            context.enqueueWork(() -> {
                ServerPlayer player = context.getSender();

                if (player == null) {
                    return;
                }

                ItemStack stack = player.getMainHandItem();

                if (!(stack.getItem() instanceof ChargeBladeItem)) {
                    return;
                }

                boolean axeMode = ChargeBladeData.toggleAxeMode(stack);

                player.displayClientMessage(
                        Component.literal(
                                axeMode ? "Axe Mode" : "Sword & Shield Mode"
                        ), true
                );

                player.level().playSound(null, player.blockPosition()
                ,axeMode ? SoundEvents.IRON_GOLEM_ATTACK : SoundEvents.SHIELD_BLOCK,
                        SoundSource.PLAYERS, 0.7f, axeMode ? 0.8f : 1.2f);

            });

            context.setPacketHandled(true);
        }
    }
}