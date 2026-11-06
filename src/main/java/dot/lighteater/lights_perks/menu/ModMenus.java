package dot.lighteater.lights_perks.menu;

import dot.lighteater.lights_perks.LightsPerks;
import dot.lighteater.lights_perks.menu.appraisal.AppraisalBagMenu;
import dot.lighteater.lights_perks.menu.appraisal.AppraisalStationMenu;
import dot.lighteater.lights_perks.menu.artian.ArtianStationMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraftforge.common.extensions.IForgeMenuType;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModMenus {

    public static final DeferredRegister<MenuType<?>> MENUS =
            DeferredRegister.create(
                    ForgeRegistries.MENU_TYPES,
                    LightsPerks.MODID
            );

    public static final RegistryObject<MenuType<PerkMenu>> PERK_MENU =
            MENUS.register("perk_menu",
                    () -> IForgeMenuType.create(PerkMenu::new)
            );

    public static final RegistryObject<MenuType<AppraisalBagMenu>> APPRAISAL_BAG =
            MENUS.register("appraisal_bag",
                    () -> IForgeMenuType.create(AppraisalBagMenu::new));

    public static final RegistryObject<MenuType<AppraisalStationMenu>> APPRAISAL_STATION =
            MENUS.register("appraisal_station",
                    () -> IForgeMenuType.create(AppraisalStationMenu::new));

    public static final RegistryObject<MenuType<ArtianStationMenu>> ARTIAN_STATION =
            MENUS.register("artian_station",
                    () -> IForgeMenuType.create(ArtianStationMenu::new));
}