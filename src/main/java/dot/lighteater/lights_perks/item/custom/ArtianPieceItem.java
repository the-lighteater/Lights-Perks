package dot.lighteater.lights_perks.item.custom;

import dot.lighteater.lights_perks.artian.ArtianEffect;
import dot.lighteater.lights_perks.artian.ArtianEffectLoader;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraftforge.registries.ForgeRegistries;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class ArtianPieceItem extends Item implements IArtianItem{

    private final String ARTIAN_TYPE;

    public ArtianPieceItem(Properties pProperties, String artianType) {
        super(pProperties);
        this.ARTIAN_TYPE = artianType;
    }

    @Override
    public void appendHoverText(ItemStack pStack, @Nullable Level pLevel, List<Component> pTooltipComponents, TooltipFlag pIsAdvanced) {
        super.appendHoverText(pStack, pLevel, pTooltipComponents, pIsAdvanced);

        for (ArtianEffect artianEffect : ArtianEffectLoader.getEntries()) {
            if (!(artianEffect.artianID.equals(ARTIAN_TYPE))) continue;

            pTooltipComponents.add(Component.literal("Artian Type: " + artianEffect.artianDisplay));
        }
    }

    @Override
    public String getArtianType() {
        return ARTIAN_TYPE;
    }
}
