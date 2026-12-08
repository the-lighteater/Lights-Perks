package dot.lighteater.lights_perks.event;

import dot.lighteater.lights_perks.LightsPerks;
import dot.lighteater.lights_perks.ModKeyBindings;
import dot.lighteater.lights_perks.ModNetwork;
import dot.lighteater.lights_perks.item.custom.ChargeBladeItem;
import net.minecraft.client.Minecraft;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(
        modid = LightsPerks.MODID,
        value = Dist.CLIENT
)
public class ClientEvents {

    private static final int holdThresholdTicks = 12;

    private static int holdTicks = 0;
    private static boolean chargeRequestSent = false;

    @SubscribeEvent
    public static void clientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END)
            return;

        Minecraft minecraft = Minecraft.getInstance();

        if (minecraft.player == null) {
            holdTicks = 0;
            chargeRequestSent = false;
            return;
        }

        while (ModKeyBindings.OPEN_PERKS.consumeClick()) {
            ModNetwork.sendOpenPerkMenu();
        }

        if (!(minecraft.player.getMainHandItem().getItem() instanceof ChargeBladeItem)) {
            holdTicks = 0;
            chargeRequestSent = false;
            return;
        }

        while (ModKeyBindings.CHARGE_BLADE_TOGGLE_AXE_MODE.consumeClick()) {
            ModNetwork.sendToggleAxeModeRequest();
        }

        boolean down = ModKeyBindings.CHARGE_BLADE_ADDITIONAL_KEYBIND.isDown();

        if (down) {
            holdTicks++;

            if (holdTicks >= holdThresholdTicks && !chargeRequestSent) {
                chargeRequestSent = true;
                ModNetwork.sendStartShieldChargeRequest();
            }
        } else {
            if (holdTicks > 0 && !chargeRequestSent) {
                ModNetwork.sendLoadVialsRequest();
            }

            holdTicks = 0;
            chargeRequestSent = false;
        }
    }
}