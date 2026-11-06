package dot.lighteater.lights_perks.item.custom.artian;

import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tier;

public class ArtianSwordItem extends SwordItem {

    public ArtianSwordItem(
            Tier tier,
            int attackDamage,
            float attackSpeed,
            Properties properties
    ) {
        super(tier, attackDamage, attackSpeed, properties);
    }
}