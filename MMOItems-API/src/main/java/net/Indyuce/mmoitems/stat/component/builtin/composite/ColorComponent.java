package net.Indyuce.mmoitems.stat.component.builtin.composite;

import net.Indyuce.mmoitems.stat.annotation.InvalidComponentKeyException;
import net.Indyuce.mmoitems.stat.component.StatComponent;
import net.Indyuce.mmoitems.stat.component.builtin.IntegerComponent;
import net.Indyuce.mmoitems.stat.component.builtin.ObjectComponent;
import net.Indyuce.mmoitems.stat.component.type.builtin.ObjectComponentType;
import org.bukkit.Color;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Collection;
import java.util.List;
import java.util.function.BiConsumer;

/**
 * @see ObjectComponentType#color()
 */
public class ColorComponent extends ObjectComponent {
    private IntegerComponent red, green, blue;

    private static final String RED = "Red";
    private static final String GREEN = "Green";
    private static final String BLUE = "Blue";

    public ColorComponent() {
        // Empty
    }

    public ColorComponent(Color color) {
        red = new IntegerComponent(color.getRed());
        green = new IntegerComponent(color.getGreen());
        blue = new IntegerComponent(color.getBlue());
    }

    //region API

    public int getRed() {
        return IntegerComponent.asInteger(red);
    }

    public void setRed(int red) {
        this.red = red <= 0 ? null : new IntegerComponent(red);
    }

    public int getGreen() {
        return IntegerComponent.asInteger(green);
    }

    public void setGreen(int green) {
        this.green = green <= 0 ? null : new IntegerComponent(green);
    }

    public int getBlue() {
        return IntegerComponent.asInteger(blue);
    }

    public void setBlue(int blue) {
        this.blue = blue <= 0 ? null : new IntegerComponent(blue);
    }

    @NotNull
    public Color toColor() {
        return Color.fromRGB(getRed(), getGreen(), getBlue());
    }

    //endregion

    //region

    @Override
    public void set(@NotNull String key, @NotNull StatComponent component) {
        switch (key) {
            case RED:
                red = (IntegerComponent) component;
                return;
            case GREEN:
                green = (IntegerComponent) component;
                return;
            case BLUE:
                blue = (IntegerComponent) component;
                return;
            default:
                throw new InvalidComponentKeyException(this, key);
        }
    }

    @Nullable
    @Override
    public StatComponent get(@NotNull String key) {
        switch (key) {
            case RED:
                return red;
            case GREEN:
                return green;
            case BLUE:
                return blue;
            default:
                throw new InvalidComponentKeyException(this, key);
        }
    }

    @Override
    public void forEachComponent(@NotNull BiConsumer<String, StatComponent> action) {
        if (red != null) action.accept(RED, red);
        if (red != null) action.accept(GREEN, red);
        if (red != null) action.accept(BLUE, red);
    }

    @NotNull
    @Override
    public Collection<String> getComponentKeys() {
        return List.of(RED, GREEN, BLUE);
    }


    @Override
    public StatComponent clone() {
        ColorComponent clone = new ColorComponent();

        clone.red = StatComponent.clone(red);
        clone.green = StatComponent.clone(green);
        clone.blue = StatComponent.clone(blue);

        return clone;
    }

    //endregion
}
