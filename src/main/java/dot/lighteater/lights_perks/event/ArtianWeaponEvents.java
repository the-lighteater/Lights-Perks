package dot.lighteater.lights_perks.event;

import dot.lighteater.lights_perks.LightsPerks;
import dot.lighteater.lights_perks.item.custom.ArtianWeaponData;

import net.minecraft.network.chat.Component;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(
        modid = LightsPerks.MODID,
        bus = Mod.EventBusSubscriber.Bus.FORGE
)
public class ArtianWeaponEvents {

    @SubscribeEvent
    public static void onItemTooltip(ItemTooltipEvent event) {

        if (!ArtianWeaponData.hasArtianType(event.getItemStack())) {
            return;
        }

        String artianType = ArtianWeaponData.getArtianType(
                event.getItemStack()
        );

        event.getToolTip().add(
                Component.literal("Artian Type: " + artianType)
        );
    }
}