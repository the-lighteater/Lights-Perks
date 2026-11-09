package dot.lighteater.lights_perks.artian;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;

import java.util.ArrayList;
import java.util.List;

public class ArtianEffect {

    public String artianID;
    public String artianDisplay;
    public List<AttributeEntry> attributes = new ArrayList<>();

    public static class AttributeEntry {
        public String attrRL;
        public double amount;
        public AttributeModifier.Operation operation;
        public String operationString;

        public AttributeEntry(String rl, double amount, String operationString) {
            this.attrRL = rl;
            this.amount = amount;
            this.operationString = operationString;

            switch (this.operationString) {
                case "ADDITION" -> operation = AttributeModifier.Operation.ADDITION;
                case "MULTIPLY_BASE" -> operation = AttributeModifier.Operation.MULTIPLY_BASE;
                case "MULTIPLY_TOTAL" -> operation = AttributeModifier.Operation.MULTIPLY_TOTAL;
                default -> operation = null;
            }
        }
    }

    public List<AttributeEntry> getAttributes() {
        return attributes;
    }
}
