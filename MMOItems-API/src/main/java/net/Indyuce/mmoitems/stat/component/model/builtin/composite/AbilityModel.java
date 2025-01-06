package net.Indyuce.mmoitems.stat.component.model.builtin.composite;

import net.Indyuce.mmoitems.api.item.build.MMOItemBuilder;
import net.Indyuce.mmoitems.stat.component.builtin.AbilityComponent;
import net.Indyuce.mmoitems.stat.component.model.Model;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class AbilityModel implements Model<AbilityComponent> {


    @Override
    public AbilityComponent randomizeComponent(MMOItemBuilder builder) {
        return null;
    }

    @Nullable
    @Override
    public Model<?> getModel(@NotNull String key) {
        return Model.super.getModel(key);
    }
}
