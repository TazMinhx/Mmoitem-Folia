package net.Indyuce.mmoitems.stat.component.type.builtin;

import io.lumine.mythic.lib.MythicLib;
import io.lumine.mythic.lib.gson.JsonElement;
import net.Indyuce.mmoitems.stat.component.LoreWrapper;
import net.Indyuce.mmoitems.stat.component.builtin.BooleanComponent;
import net.Indyuce.mmoitems.stat.component.model.builtin.BooleanModel;
import net.Indyuce.mmoitems.stat.component.type.ComponentType;
import net.Indyuce.mmoitems.util.MMOUtils;
import org.apache.commons.lang.Validate;
import org.bukkit.ChatColor;
import org.jetbrains.annotations.NotNull;

public class BooleanComponentType extends ComponentType<BooleanModel, BooleanComponent> {
    public MergeMecanism mergeMecanism = MergeMecanism.OR;

    @Override
    public void editionUiFormat(LoreWrapper lore, BooleanModel model) {
        Boolean effectiveValue;
        if (model.getValue() != null) effectiveValue = model.getValue();
        else if (model.getChance() >= 1) effectiveValue = true;
        else if (model.getChance() <= 0) effectiveValue = false;
        else effectiveValue = null;

        if (effectiveValue != null) lore.append(effectiveValue ? ChatColor.GREEN + "True" : ChatColor.RED + "False");
        else
            lore.append(ChatColor.GREEN + MythicLib.plugin.getMMOConfig().decimal.format(model.getChance() * 100) + "% Chance");
    }

    @Override
    public BooleanModel fromConfig(@NotNull Object object) {
        return new BooleanModel(object);
    }

    @Override
    public Object inputToConfig(@NotNull String playerInput) {
        double probability = MMOUtils.parseDouble(playerInput);
        Validate.isTrue(probability >= 0 && probability <= 100, "Chance must be between 0 and 100");
        return probability / 100;
    }

    @Override
    public BooleanComponent fromJson(@NotNull JsonElement json) {
        return new BooleanComponent(json.getAsBoolean());
    }

    @NotNull
    public static Builder toggle() {
        return new BooleanComponentType().new Builder();
    }

    public class Builder extends ComponentType<BooleanModel, BooleanComponent>.Builder {
        Builder() {
            setActionLoreTags("Left click to switch this value.", "Right click to choose a probability to have this option.");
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
