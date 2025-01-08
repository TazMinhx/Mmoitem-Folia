package net.Indyuce.mmoitems.stat.component.model.builtin;

import net.Indyuce.mmoitems.api.item.build.MMOItemBuilder;
import net.Indyuce.mmoitems.stat.component.builtin.BooleanComponent;
import net.Indyuce.mmoitems.stat.component.model.Model;
import net.Indyuce.mmoitems.stat.component.type.builtin.BooleanComponentType;
import org.apache.commons.lang.Validate;

import java.util.Random;

public class BooleanModel implements Model<BooleanComponent> {

    private final double chance;
    private final Boolean value;
    // TODO add string expression

    private static final Random RANDOM = new Random();

    public BooleanModel(Object object) {

        // Boolean value
        if (object instanceof Boolean) {
            this.value = (boolean) object;
            this.chance = 0;
        }

        // String
        else if (object instanceof String) {
            this.value = Boolean.parseBoolean(object.toString());
            this.chance = 0;
        }

        // Flat nb
        else if (object instanceof Number) {
            this.value = null;
            this.chance = Double.parseDouble(object.toString());
            Validate.isTrue(chance >= 0 && chance <= 1, "Chance must be between 0 and 1");
        }

        // Invalid input
        else
            throw new IllegalArgumentException("Must be a number or boolean value, got " + object.getClass().getSimpleName());
    }

    public double getChance() {
        return chance;
    }

    public Boolean getValue() {
        return value;
    }

    public BooleanComponent randomize(BooleanComponentType componentType, MMOItemBuilder builder) {
        boolean value = this.value != null ? this.value : chance < RANDOM.nextDouble();
        return new BooleanComponent(value);
    }
}
