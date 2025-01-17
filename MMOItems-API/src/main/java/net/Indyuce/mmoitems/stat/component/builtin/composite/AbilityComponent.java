package net.Indyuce.mmoitems.stat.component.builtin.composite;

import io.lumine.mythic.lib.skill.trigger.TriggerType;
import net.Indyuce.mmoitems.MMOItems;
import net.Indyuce.mmoitems.skill.RegisteredSkill;
import net.Indyuce.mmoitems.stat.annotation.InvalidComponentKeyException;
import net.Indyuce.mmoitems.stat.component.StatComponent;
import net.Indyuce.mmoitems.stat.component.builtin.DoubleComponent;
import net.Indyuce.mmoitems.stat.component.builtin.MapComponent;
import net.Indyuce.mmoitems.stat.component.builtin.ObjectComponent;
import net.Indyuce.mmoitems.stat.component.builtin.StringComponent;
import net.Indyuce.mmoitems.util.PlayerAbility;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Collection;
import java.util.List;
import java.util.function.BiConsumer;

public class AbilityComponent extends ObjectComponent {
    private StringComponent skill;
    private StringComponent castingMode;
    private MapComponent<DoubleComponent> modifiers;

    public AbilityComponent() {
        // Nothing
    }

    private static final String SKILL = "Id";
    private static final String MODIFIERS = "Modifiers";
    private static final String CASTING_MODE = "CastMode";

    //region API

    public void setSkill(@Nullable RegisteredSkill skill) {
        this.skill = skill == null ? null : new StringComponent(skill.getHandler().getId());
    }

    @Nullable
    public RegisteredSkill getSkill() {
        return skill == null ? null : MMOItems.plugin.getSkills().getSkill(skill.getValue());
    }

    public void setCastingMode(@Nullable TriggerType triggerType) {
        castingMode = triggerType == null ? null : new StringComponent(triggerType.name());
    }

    @Nullable
    public TriggerType getCastingMode() {
        return castingMode == null ? null : TriggerType.valueOf(castingMode.getValue());
    }

    @NotNull
    public PlayerAbility toPlayerAbility() {
        PlayerAbility castable = new PlayerAbility(getSkill(), getCastingMode());
        modifiers.asMap().forEach((key, val) -> castable.setModifier(key, val.getValue()));
        return castable;
    }

    //endregion

    //region ObjectComponent Interface

    @Override
    public void set(@NotNull String key, @NotNull StatComponent component) {
        switch (key) {
            case SKILL:
                skill = (StringComponent) component;
                return;
            case CASTING_MODE:
                castingMode = (StringComponent) component;
                return;
            case MODIFIERS:
                modifiers = (MapComponent<DoubleComponent>) component;
                return;
            default:
                throw new InvalidComponentKeyException(this, key);
        }
    }

    @Nullable
    @Override
    public StatComponent get(@NotNull String key) {
        switch (key) {
            case SKILL:
                return skill;
            case CASTING_MODE:
                return castingMode;
            case MODIFIERS:
                return modifiers;
            default:
                throw new InvalidComponentKeyException(this, key);
        }
    }

    @Override
    public void forEachComponent(@NotNull BiConsumer<String, StatComponent> action) {
        if (skill != null) action.accept(SKILL, skill);
        if (castingMode != null) action.accept(CASTING_MODE, castingMode);
        if (modifiers != null) action.accept(MODIFIERS, modifiers);
    }

    @NotNull
    @Override
    public Collection<String> getComponentKeys() {
        return List.of(SKILL, CASTING_MODE, MODIFIERS);
    }

    @Override
    public StatComponent clone() {
        AbilityComponent clone = new AbilityComponent();

        clone.skill = StatComponent.clone(skill);
        clone.castingMode = StatComponent.clone(castingMode);
        clone.modifiers = StatComponent.clone(modifiers);

        return clone;
    }

    //endregion
}