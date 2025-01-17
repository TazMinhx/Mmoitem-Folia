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
    private ArrayComponent<ShieldPatternComponent> patterns;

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

    public void setPatterns(@Nullable ArrayComponent<ShieldPatternComponent> patterns) {
        this.patterns = patterns;
    }

    @Nullable
    public ArrayComponent<ShieldPatternComponent> getPatterns() {
        return patterns;
    }

    @NotNull
    public List<Pattern> patternsToBukkit() {
        List<Pattern> list = new ArrayList<>();
        if (patterns != null) for (ShieldPatternComponent layer : patterns.asList())
            try {
                list.add(layer.toBukkit());
            } catch (NullPointerException exception) {
                // Ignore
            }
        return list;
    }

    public void patternsFromBukkit(List<Pattern> patterns) {
        this.patterns = new ArrayComponent<>();
        for (Pattern pattern : patterns)
            this.patterns.asList().add(new ShieldPatternComponent(pattern));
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
                patterns = (ArrayComponent<ShieldPatternComponent>) component;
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
                return patterns;
            default:
                throw new InvalidComponentKeyException(this, key);
        }
    }

    @Override
    public void forEachComponent(@NotNull BiConsumer<String, StatComponent> action) {
        if (baseColor != null) action.accept(BASE_COLOR, baseColor);
        if (patterns != null) action.accept(LAYERS, patterns);
    }

    @NotNull
    @Override
    public Collection<String> getComponentKeys() {
        return List.of(BASE_COLOR, LAYERS);
    }

    //endregion
}
