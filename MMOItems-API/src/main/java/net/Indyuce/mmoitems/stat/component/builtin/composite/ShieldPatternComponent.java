package net.Indyuce.mmoitems.stat.component.builtin.composite;

import net.Indyuce.mmoitems.stat.annotation.InvalidComponentKeyException;
import net.Indyuce.mmoitems.stat.component.StatComponent;
import net.Indyuce.mmoitems.stat.component.builtin.ObjectComponent;
import net.Indyuce.mmoitems.stat.component.builtin.StringComponent;
import org.apache.commons.lang.Validate;
import org.bukkit.DyeColor;
import org.bukkit.block.banner.Pattern;
import org.bukkit.block.banner.PatternType;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Collection;
import java.util.List;
import java.util.function.BiConsumer;

public class ShieldPatternComponent extends ObjectComponent {
    private StringComponent dyeColor;
    private StringComponent patternType;

    private static final String DYE_COLOR = "Color";
    private static final String PATTERN_TYPE = "Pattern";

    public ShieldPatternComponent() {
        // Empty constructor
    }

    public ShieldPatternComponent(@Nullable PatternType patternType, @Nullable DyeColor dyeColor) {
        setDyeColor(dyeColor);
        setPatternType(patternType);
    }

    public ShieldPatternComponent(@NotNull Pattern pattern) {
        dyeColor = new StringComponent(pattern.getPattern().name());
        patternType = new StringComponent(pattern.getPattern().name());
    }

    //region API

    @Nullable
    public DyeColor getDyeColor() {
        return dyeColor == null ? null : DyeColor.valueOf(dyeColor.getValue());
    }

    @Nullable
    public PatternType getPatternType() {
        return patternType == null ? null : PatternType.valueOf(patternType.getValue());
    }

    public void setDyeColor(@Nullable DyeColor dyeColor) {
        this.dyeColor = dyeColor == null ? null : new StringComponent(dyeColor.name());
    }

    public void setPatternType(@Nullable PatternType patternType) {
        this.patternType = patternType == null ? null : new StringComponent(patternType.name());
    }

    @NotNull
    public Pattern toBukkit() {
        Validate.notNull(dyeColor, "Null dye color");
        Validate.notNull(patternType, "Null pattern type");
        return new Pattern(DyeColor.valueOf(dyeColor.getValue()), PatternType.valueOf(patternType.getValue()));
    }

    //endregion

    //region ObjectComponent Interface

    @Override
    public void set(@NotNull String key, @NotNull StatComponent component) {
        switch (key) {
            case DYE_COLOR:
                dyeColor = (StringComponent) component;
                return;
            case PATTERN_TYPE:
                patternType = (StringComponent) component;
                return;
            default:
                throw new InvalidComponentKeyException(this, key);
        }
    }

    @Nullable
    @Override
    public StatComponent get(@NotNull String key) {
        switch (key) {
            case DYE_COLOR:
                return dyeColor;
            case PATTERN_TYPE:
                return patternType;
            default:
                throw new InvalidComponentKeyException(this, key);
        }
    }

    @Override
    public void forEachComponent(@NotNull BiConsumer<String, StatComponent> action) {
        if (dyeColor != null) action.accept(DYE_COLOR, dyeColor);
        if (patternType != null) action.accept(PATTERN_TYPE, patternType);
    }

    @NotNull
    @Override
    public Collection<String> getComponentKeys() {
        return List.of(DYE_COLOR, PATTERN_TYPE);
    }

    @Override
    public StatComponent clone() {
        ShieldPatternComponent clone = new ShieldPatternComponent();

        clone.dyeColor = StatComponent.clone(dyeColor);
        clone.patternType = StatComponent.clone(patternType);

        return clone;
    }

    //endregion
}
