package dot.lighteater.lights_perks.datagen;


import dot.lighteater.lights_perks.LightsPerks;
import dot.lighteater.lights_perks.item.ModItems;
import dot.lighteater.lights_perks.util.ModItemTags;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.tags.ItemTagsProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.common.data.ExistingFileHelper;
import org.jetbrains.annotations.Nullable;

import java.util.concurrent.CompletableFuture;

public class ModItemTagGenerator extends ItemTagsProvider {
    public ModItemTagGenerator(PackOutput p_275343_, CompletableFuture<HolderLookup.Provider> p_275729_,
                               CompletableFuture<TagLookup<Block>> p_275322_, @Nullable ExistingFileHelper existingFileHelper) {
        super(p_275343_, p_275729_, p_275322_, LightsPerks.MODID, existingFileHelper);
    }

    @Override
    protected void addTags(HolderLookup.Provider pProvider) {
        this.tag(ModItemTags.ARTIAN_BLADES)
                .add(ModItems.ARTIAN_BLADE_RAW.get())
                .addOptional(new ResourceLocation(
                        "lights_perks", "artian_blade_critical_chance"
                ))
                .addOptional(new ResourceLocation(
                        "lights_perks", "artian_blade_critical_damage"
                ));

        this.tag(ModItemTags.ARTIAN_TUBES)
                .add(ModItems.ARTIAN_TUBES_RAW.get())
                .addOptional(new ResourceLocation(
                        "lights_perks", "artian_tubes_critical_chance"
                ))
                .addOptional(new ResourceLocation(
                        "lights_perks", "artian_tubes_critical_damage"
                ));

        this.tag(ModItemTags.ARTIAN_WIRES)
                .add(ModItems.ARTIAN_WIRE_RAW.get())
                .addOptional(new ResourceLocation(
                        "lights_perks", "artian_wire_critical_chance"
                ))
                .addOptional(new ResourceLocation(
                "lights_perks", "artian_wire_critical_damage"
                ));

        this.tag(ModItemTags.ARTIAN_DEVICES)
                .add(ModItems.ARTIAN_DEVICE_RAW.get())
                .addOptional(new ResourceLocation(
                        "lights_perks", "artian_device_critical_chance"
                ))
                .addOptional(new ResourceLocation(
                        "lights_perks", "artian_device_critical_damage"
                ));

        this.tag(ModItemTags.ARTIAN_PIECES)
                .add(ModItems.ARTIAN_DEVICE_RAW.get())
                .add(ModItems.ARTIAN_WIRE_RAW.get())
                .add(ModItems.ARTIAN_BLADE_RAW.get())
                .add(ModItems.ARTIAN_TUBES_RAW.get())
                .addOptional(new ResourceLocation(
                        "lights_perks", "artian_device_critical_chance"
                ))
                .addOptional(new ResourceLocation(
                        "lights_perks", "artian_wire_critical_chance"
                ))
                .addOptional(new ResourceLocation(
                        "lights_perks", "artian_blade_critical_chance"
                ))
                .addOptional(new ResourceLocation(
                        "lights_perks", "artian_tubes_critical_chance"
                ))
                .addOptional(new ResourceLocation(
                        "lights_perks", "artian_device_critical_damage"
                ))
                .addOptional(new ResourceLocation(
                        "lights_perks", "artian_wire_critical_damage"
                ))
                .addOptional(new ResourceLocation(
                        "lights_perks", "artian_blade_critical_damage"
                ))
                .addOptional(new ResourceLocation(
                        "lights_perks", "artian_tubes_critical_damage"
                ));
    }
}