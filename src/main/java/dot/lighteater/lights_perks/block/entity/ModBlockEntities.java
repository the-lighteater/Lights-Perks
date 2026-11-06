package dot.lighteater.lights_perks.block.entity;

import dot.lighteater.lights_perks.LightsPerks;
import dot.lighteater.lights_perks.block.ModBlocks;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModBlockEntities {
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(ForgeRegistries.BLOCK_ENTITY_TYPES, LightsPerks.MODID);

    public static final RegistryObject<BlockEntityType<ArtianStationBlockEntity>> ARTIAN_STATION_BE =
            BLOCK_ENTITIES.register("artian_station_be", () ->
                    BlockEntityType.Builder.of(ArtianStationBlockEntity::new,
                            ModBlocks.ARTIAN_STATION_BLOCK.get()).build(null));

    public static final RegistryObject<BlockEntityType<AppraisalStationBlockEntity>> APPRAISAL_STATION_BE =
            BLOCK_ENTITIES.register("appraisal_station_be", () ->
                    BlockEntityType.Builder.of(AppraisalStationBlockEntity::new,
                            ModBlocks.APPRAISAL_STATION_BLOCK.get()).build(null));


    public static void register(IEventBus eventBus) {
        BLOCK_ENTITIES.register(eventBus);
    }
}