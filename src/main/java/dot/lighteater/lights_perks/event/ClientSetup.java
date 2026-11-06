package dot.lighteater.lights_perks.event;

import dot.lighteater.lights_perks.LightsPerks;
import dot.lighteater.lights_perks.menu.ModMenus;
import dot.lighteater.lights_perks.menu.PerkScreen;
import dot.lighteater.lights_perks.menu.appraisal.AppraisalBagScreen;
import dot.lighteater.lights_perks.menu.appraisal.AppraisalStationScreen;
import dot.lighteater.lights_perks.menu.artian.ArtianStationScreen;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;

@Mod.EventBusSubscriber(
        modid = LightsPerks.MODID,
        bus = Mod.EventBusSubscriber.Bus.MOD,
        value = Dist.CLIENT
)
public class ClientSetup {

    @SubscribeEvent
    public static void clientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> MenuScreens.register(
                ModMenus.PERK_MENU.get(),
                PerkScreen::new
        ));

        event.enqueueWork(() -> MenuScreens.register(
                ModMenus.APPRAISAL_BAG.get(),
                AppraisalBagScreen::new
        ));

        event.enqueueWork(() -> MenuScreens.register(
                ModMenus.APPRAISAL_STATION.get(),
                AppraisalStationScreen::new
        ));

        event.enqueueWork(() -> MenuScreens.register(
                ModMenus.ARTIAN_STATION.get(),
                ArtianStationScreen::new
        ));
    }
}