package net.Indyuce.mmoitems.stat.component.builtin.composite;

import net.Indyuce.mmoitems.stat.annotation.InvalidComponentKeyException;
import net.Indyuce.mmoitems.stat.component.StatComponent;
import net.Indyuce.mmoitems.stat.component.builtin.DoubleComponent;
import net.Indyuce.mmoitems.stat.component.builtin.IntegerComponent;
import net.Indyuce.mmoitems.stat.component.builtin.ObjectComponent;
import net.Indyuce.mmoitems.stat.component.builtin.StringComponent;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Collection;
import java.util.List;
import java.util.Objects;
import java.util.function.BiConsumer;

public class PotionEffectComponent extends ObjectComponent {
    private StringComponent type;
    private DoubleComponent duration;
    private IntegerComponent level;

    public PotionEffectComponent() {
        // Empty constructor
    }

    public PotionEffectComponent(@NotNull PotionEffect effect) {
        type = new StringComponent(effect.getType().getName());
        setDuration(effect.getDuration() * 20);
        setLevel(effect.getAmplifier() + 1);
    }

    private static final String TYPE = "Type";
    private static final String DURATION = "Duration";
    private static final String LEVEL = "Level";

    //region API

    public void setType(@Nullable PotionEffectType type) {
        this.type = type == null ? null : new StringComponent(type.getName());
    }

    @Nullable
    public PotionEffectType getType() {
        return type == null ? null : PotionEffectType.getByName(type.getValue());
    }

    public void setDuration(double duration) {
        this.duration = duration == 0 ? null : new DoubleComponent(duration);
    }

    public double getDuration() {
        return duration == null ? 0 : duration.getValue();
    }

    public void setLevel(int level) {
        this.level = level == 0 ? null : new IntegerComponent(level);
    }

    public int getLevel() {
        return level == null ? 0 : level.getValue();
    }

    @NotNull
    public PotionEffect toBukkit() {
        PotionEffectType type = Objects.requireNonNull(getType(), "Type cannot be null");
        int duration = (int) (getDuration() * 20);
        int amplifier = getLevel() - 1;
        return new PotionEffect(type, duration, amplifier);
    }

    //endregion

    //region ObjectComponent Interface

    @Override
    public void set(@NotNull String key, @NotNull StatComponent component) {
        switch (key) {
            case TYPE:
                type = (StringComponent) component;
                return;
            case DURATION:
                duration = (DoubleComponent) component;
                return;
            case LEVEL:
                level = (IntegerComponent) component;
                return;
            default:
                throw new InvalidComponentKeyException(this, key);
        }
    }

    @Nullable
    @Override
    public StatComponent get(@NotNull String key) {
        switch (key) {
            case TYPE:
                return type;
            case DURATION:
                return duration;
            case LEVEL:
                return level;
            default:
                throw new InvalidComponentKeyException(this, key);
        }
    }

    @Override
    public void forEachComponent(@NotNull BiConsumer<String, StatComponent> action) {
        if (type != null) action.accept(TYPE, type);
        if (duration != null) action.accept(DURATION, duration);
        if (level != null) action.accept(LEVEL, level);
    }

    @NotNull
    @Override
    public Collection<String> getComponentKeys() {
        return List.of(TYPE, DURATION, LEVEL);
    }

    @Override
    public StatComponent clone() {
        PotionEffectComponent clone = new PotionEffectComponent();

        clone.type = StatComponent.clone(type);
        clone.duration = StatComponent.clone(duration);
        clone.level = StatComponent.clone(level);

        return clone;
    }

    //endregion
}
