package dot.lighteater.lights_perks.event;

import dot.lighteater.lights_perks.LightsPerks;
import dot.lighteater.lights_perks.artian.ArtianEffect;
import dot.lighteater.lights_perks.artian.ArtianEffectLoader;
import dot.lighteater.lights_perks.item.custom.artian.ArtianWeaponData;

import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.ItemAttributeModifierEvent;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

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

        for (ArtianEffect artianEffect : ArtianEffectLoader.getEntries()) {
            if (!(artianEffect.artianID.equals(artianType))) continue;

            event.getToolTip().add(
                    Component.literal("Artian Type: " + artianEffect.artianDisplay)
            );
        }
    }

    @SubscribeEvent
    public static void onAttributeModify(ItemAttributeModifierEvent event) {
        ItemStack stack = event.getItemStack();
        EquipmentSlot slot = event.getSlotType();

        if (!ArtianWeaponData.hasArtianType(stack) || !slot.equals(EquipmentSlot.MAINHAND)) return;

        String type = ArtianWeaponData.getArtianType(stack);

        if (type.isEmpty()) return;

        applyAttributes(stack, type, event);
    }

    public static void applyAttributes(ItemStack stack, String type, ItemAttributeModifierEvent event) {
        List<ArtianEffect.AttributeEntry> attributes = new ArrayList<>();

        for (ArtianEffect artianEffect : ArtianEffectLoader.getEntries()) {
            if (!(artianEffect.artianID.equals(type))) continue;

            for (ArtianEffect.AttributeEntry effect : artianEffect.attributes) {
                Attribute attr = ForgeRegistries.ATTRIBUTES.getValue(new ResourceLocation(effect.attrRL));

                if (attr == null || effect.amount == 0 || effect.operation == null) continue;

                event.addModifier(attr, new AttributeModifier(
                        getItemUUID(stack, "artian" + "_" + type + "_bonus"),
                        "lights_perks." + type + "." + effect.attrRL,
                        effect.amount, effect.operation
                ));
            }
        }
    }

    public static UUID getItemUUID(ItemStack stack, String attributeKey) {
        String base = stack.getOrCreateTag().getString("lights_perks:artian_uuid");

        if (base.isEmpty()) {
            base = UUID.randomUUID().toString();
            stack.getOrCreateTag().putString("lights_perks:artian_uuid", base);
        }

        return UUID.nameUUIDFromBytes((base + attributeKey).getBytes());
    }
}