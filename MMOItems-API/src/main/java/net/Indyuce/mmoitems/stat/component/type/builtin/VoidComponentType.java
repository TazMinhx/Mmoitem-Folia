package net.Indyuce.mmoitems.stat.component.type.builtin;

import io.lumine.mythic.lib.gson.JsonElement;
import net.Indyuce.mmoitems.stat.component.LoreWrapper;
import net.Indyuce.mmoitems.stat.component.builtin.VoidComponent;
import net.Indyuce.mmoitems.stat.component.type.ComponentType;
import org.bukkit.ChatColor;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class VoidComponentType extends ComponentType<VoidComponent, VoidComponent> {
    private static VoidComponentType SINGLETON;

    public static VoidComponentType get() {
        if (SINGLETON == null) {
            Builder builder = new VoidComponentType().new Builder();
            builder.setTerminal(true);
            SINGLETON = builder.build();
        }
        return SINGLETON;
    }

    private static final String UI_NO_VAL = ChatColor.RED + "No Input";

    @Override
    public void editionUiFormat(LoreWrapper lore, VoidComponent model) {
        lore.append(UI_NO_VAL);
    }

    @Override
    public VoidComponent fromConfig(@NotNull Object object) {
        return new VoidComponent();
    }

    @Nullable
    @Override
    public Object inputToConfig(@NotNull String playerInput) {
        return null;
    }

    @Override
    public VoidComponent fromJson(@NotNull JsonElement json) {
        return new VoidComponent();
    }

    public class Builder extends ComponentType<VoidComponent, VoidComponent>.Builder {
        Builder() {
            setTerminal(true);
        }

        @NotNull
        public VoidComponentType build() {
            return (VoidComponentType) super.build();
        }
    }
}
