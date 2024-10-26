package net.Indyuce.mmoitems.stat.component.type.builtin;

import io.lumine.mythic.lib.MythicLib;
import net.Indyuce.mmoitems.stat.component.builtin.BooleanComponent;
import net.Indyuce.mmoitems.stat.component.model.builtin.BooleanModel;
import net.Indyuce.mmoitems.stat.component.type.ComponentType;
import org.jetbrains.annotations.NotNull;

import java.util.Collections;
import java.util.List;

public class BooleanComponentType extends ComponentType<BooleanModel, BooleanComponent> {

    public MergeMecanism mergeMecanism = MergeMecanism.OR;

    @NotNull
    @Override
    public List<String> editionUiFormat(BooleanModel model) {

        if (model.getValue() != null)
            return Collections.singletonList(model.getValue().toString());

        // Format boolean
        return Collections.singletonList(MythicLib.plugin.getMMOConfig().decimal.format(100 * model.getChance()) + "% Chance");
    }

    @Override
    public BooleanModel initialize(@NotNull Object object) {
        return new BooleanModel(object);
    }

    @NotNull
    public static Builder toggle() {
        return new BooleanComponentType().new Builder();
    }

    public class Builder extends ComponentType<BooleanModel, BooleanComponent>.Builder {
        public Builder() {
            setActionLoreTags("Left click to switch this value.", "Right click to reset this option.");
            setTerminal(true);
        }

        public BooleanComponentType build() {
            return (BooleanComponentType) super.build();
        }
    }

    public static enum MergeMecanism {

        OR,

        AND,

        /**
         * This could definitely be used in a fun way...
         */
        XOR,
    }
}
