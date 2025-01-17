package net.Indyuce.mmoitems.stat.component.builtin.composite;

import net.Indyuce.mmoitems.stat.annotation.InvalidComponentKeyException;
import net.Indyuce.mmoitems.stat.component.StatComponent;
import net.Indyuce.mmoitems.stat.component.builtin.ArrayComponent;
import net.Indyuce.mmoitems.stat.component.builtin.ObjectComponent;
import net.Indyuce.mmoitems.stat.component.builtin.StringComponent;
import org.bukkit.DyeColor;
import org.bukkit.block.Banner;
import org.bukkit.block.banner.Pattern;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.function.BiConsumer;

public class ShieldStyleComponent extends ObjectComponent {
    private StringComponent baseColor;
    private ArrayComponent<ShieldPatternComponent> layers;

    public ShieldStyleComponent() {
        // Empty constructor
    }

    public ShieldStyleComponent(@Nullable DyeColor baseColor) {
        setBaseColor(baseColor);
    }

    public ShieldStyleComponent(@NotNull Banner banner) {
        setBaseColor(banner.getBaseColor());
        patternsFromBukkit(banner.getPatterns());
    }

    private static final String BASE_COLOR = "Color";
    private static final String LAYERS = "Layers";

    //region API

    public void setBaseColor(@Nullable DyeColor baseColor) {
        this.baseColor = baseColor == null ? null : new StringComponent(baseColor.name());
    }

    @Nullable
    public DyeColor getBaseColor() {
        return baseColor == null ? null : DyeColor.valueOf(baseColor.getValue());
    }

    public void setLayers(@Nullable ArrayComponent<ShieldPatternComponent> layers) {
        this.layers = layers;
    }

    @Nullable
    public ArrayComponent<ShieldPatternComponent> getLayers() {
        return layers;
    }

    @NotNull
    public List<Pattern> patternsToBukkit() {
        List<Pattern> list = new ArrayList<>();
        if (layers != null) for (ShieldPatternComponent layer : layers.asList())
            try {
                list.add(layer.toBukkit());
            } catch (NullPointerException exception) {
                // Ignore
            }
        return list;
    }

    public void patternsFromBukkit(List<Pattern> patterns) {
        this.layers = new ArrayComponent<>();
        for (Pattern pattern : patterns)
            this.layers.asList().add(new ShieldPatternComponent(pattern));
    }

    //endregion

    //region ObjectComponent Interface

    @Override
    public void set(@NotNull String key, @NotNull StatComponent component) {
        switch (key) {
            case BASE_COLOR:
                baseColor = (StringComponent) component;
                return;
            case LAYERS:
                layers = (ArrayComponent<ShieldPatternComponent>) component;
                return;
            default:
                throw new InvalidComponentKeyException(this, key);
        }
    }

    @Nullable
    @Override
    public StatComponent get(@NotNull String key) {
        switch (key) {
            case BASE_COLOR:
                return baseColor;
            case LAYERS:
                return layers;
            default:
                throw new InvalidComponentKeyException(this, key);
        }
    }

    @Override
    public void forEachComponent(@NotNull BiConsumer<String, StatComponent> action) {
        if (baseColor != null) action.accept(BASE_COLOR, baseColor);
        if (layers != null) action.accept(LAYERS, layers);
    }

    @NotNull
    @Override
    public Collection<String> getComponentKeys() {
        return List.of(BASE_COLOR, LAYERS);
    }

    @Override
    public StatComponent clone() {
        ShieldStyleComponent clone = new ShieldStyleComponent();

        clone.baseColor = StatComponent.clone(baseColor);
        clone.layers = StatComponent.clone(layers);

        return clone;
    }

    //endregion
}
