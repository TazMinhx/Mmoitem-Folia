package net.Indyuce.mmoitems.stat.component.builtin;

import io.lumine.mythic.lib.UtilityMethods;
import net.Indyuce.mmoitems.MMOItems;
import net.Indyuce.mmoitems.api.item.build.MMOItemBuilder;
import net.Indyuce.mmoitems.skill.RegisteredSkill;
import net.Indyuce.mmoitems.stat.component.StatComponent;
import net.Indyuce.mmoitems.stat.component.model.Model;
import net.Indyuce.mmoitems.stat.component.type.ComponentType;
import org.apache.commons.lang.NotImplementedException;
import org.apache.commons.lang3.Validate;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Collections;
import java.util.List;

public class AbilityComponent extends StatComponent implements Model<AbilityComponent> {
    private RegisteredSkill ability;

    @NotNull
    public RegisteredSkill getValue() {
        return ability;
    }

    @NotNull
    public static Type.Builder type() {
        return new Type().new Builder();
    }

    @Override
    public AbilityComponent randomizeComponent(MMOItemBuilder builder) {
        return this;
    }

    public static class Type extends ComponentType<AbilityComponent, AbilityComponent> {

        @NotNull
        @Override
        public List<String> editionUiFormat(AbilityComponent data) {
            return Collections.singletonList(data.getValue().getName());
            /*
            List<String> format = new ArrayList<>(1 + data.getComponentKeys().size());
            format.add("Ability: " + data.getAbility().getName());
            data.forEachModifier((key, comp) -> format.add(key + ": " + comp.getValue()));
            return format;
            */
        }

        @Nullable
        @Override
        public Object fromInput(@NotNull String playerInput) {
            String format = UtilityMethods.enumName(playerInput);
            RegisteredSkill skill = MMOItems.plugin.getSkills().getSkill(format);
            Validate.notNull(skill, String.format("Could not find ability called '%s'", format));
            return format;
        }

        @Override
        public AbilityComponent fromConfig(@NotNull Object object) {
            throw new NotImplementedException();
        }

        public class Builder extends ComponentType<AbilityComponent, AbilityComponent>.Builder {
            public Builder() {
                setActionLoreTagHint("ability");
            }

            public Type build() {
                return (Type) super.build();
            }
        }
    }
}