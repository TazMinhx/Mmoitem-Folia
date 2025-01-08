package net.Indyuce.mmoitems.stat.component.builtin.composite;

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

    public ColorComponent(Color color) {
        red = new DoubleComponent(color.getRed());
        green = new DoubleComponent(color.getGreen());
        blue = new DoubleComponent(color.getBlue());
    }

    @Override
    public void set(@NotNull String key, @NotNull StatComponent component) {
        switch (key) {
            case "red":
                red = (DoubleComponent) component;
                break;
            case "green":
                green = (DoubleComponent) component;
                break;
            case "blue":
                blue = (DoubleComponent) component;
                break;
            default:
                throw new IllegalArgumentException("Illegal key");
        }
    }

    @Nullable
    @Override
    public StatComponent get(@NotNull String key) {
        switch (key) {
            case "red":
                return red;
            case "green":
                return green;
            case "blue":
                return blue;
            default:
                throw new IllegalArgumentException("Illegal key");
        }
    }

    @Override
    public void forEachComponent(@NotNull BiConsumer<String, StatComponent> action) {
        action.accept("red", red);
        action.accept("green", red);
        action.accept("blue", red);
    }

    @NotNull
    @Override
    public Collection<String> getComponentKeys() {
        return List.of("red", "green", "blue");
    }

    public Color toColor() {
        return Color.fromRGB((int) red.getValue(), (int) green.getValue(), (int) blue.getValue());
    }
}
