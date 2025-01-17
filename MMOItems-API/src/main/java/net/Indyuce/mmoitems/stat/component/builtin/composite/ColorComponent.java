package net.Indyuce.mmoitems.stat.component.builtin.composite;

import net.Indyuce.mmoitems.stat.annotation.InvalidComponentKeyException;
import net.Indyuce.mmoitems.stat.component.StatComponent;
import net.Indyuce.mmoitems.stat.component.builtin.DoubleComponent;
import net.Indyuce.mmoitems.stat.component.builtin.ObjectComponent;
import org.bukkit.Color;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Collection;
import java.util.List;
import java.util.function.BiConsumer;

public class ColorComponent extends ObjectComponent {
    private DoubleComponent red, green, blue;

    private static final String RED = "Red";
    private static final String GREEN = "Green";
    private static final String BLUE = "Blue";

    public ColorComponent() {
        // Nothing
    }

    public ColorComponent(Color color) {
        red = new DoubleComponent(color.getRed());
        green = new DoubleComponent(color.getGreen());
        blue = new DoubleComponent(color.getBlue());
    }

    //region API

    public Color toColor() {
        return Color.fromRGB((int) red.getValue(), (int) green.getValue(), (int) blue.getValue());
    }

    //endregion

    //region

    @Override
    public void set(@NotNull String key, @NotNull StatComponent component) {
        switch (key) {
            case RED:
                red = (DoubleComponent) component;
                return;
            case GREEN:
                green = (DoubleComponent) component;
                return;
            case BLUE:
                blue = (DoubleComponent) component;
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
