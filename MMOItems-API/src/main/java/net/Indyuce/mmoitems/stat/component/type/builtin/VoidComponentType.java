package net.Indyuce.mmoitems.stat.component.type.builtin;

import io.lumine.mythic.lib.gson.JsonElement;
import net.Indyuce.mmoitems.api.item.build.MMOItemBuilder;
import net.Indyuce.mmoitems.stat.component.LoreWrapper;
import net.Indyuce.mmoitems.stat.component.builtin.VoidComponent;
import net.Indyuce.mmoitems.stat.component.type.ComponentType;
import org.bukkit.ChatColor;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class VoidComponentType extends ComponentType<VoidComponent, VoidComponent> {
    private static final String UI_NO_VAL = ChatColor.RED + "No Input";

    @Override
    public void displayInEditor(LoreWrapper lore, VoidComponent model) {
        lore.append(UI_NO_VAL);
    }

    @Override
    public VoidComponent fromConfig(@NotNull Object object) {
        throw new RuntimeException("Not supported");
    }

    @Nullable
    @Override
    public Object inputToConfig(@NotNull String playerInput) {
        throw new RuntimeException("Not supported");
    }

    @NotNull
    @Override
    public VoidComponent fromJson(@NotNull JsonElement json) {
        throw new RuntimeException("Not supported");
    }

    @Nullable
    @Override
    public JsonElement toJson(@NotNull VoidComponent component) {
        throw new RuntimeException("Not supported");
    }

    @Override
    public VoidComponent generateEmptyComponent() {
        throw new RuntimeException("Not supported");
    }

    @Override
    public VoidComponent randomize(VoidComponent model, MMOItemBuilder builder) {
        throw new RuntimeException("Not supported");
    }

    //region Build

    public static Builder init() {
        return new VoidComponentType().new Builder();
    }

    public class Builder extends ComponentType<VoidComponent, VoidComponent>.Builder {
        Builder() {
            terminal(true);
        }

        @NotNull
        public VoidComponentType build() {
            return (VoidComponentType) super.build();
        }
    }

    //endregion
}
