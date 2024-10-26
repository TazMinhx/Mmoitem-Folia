package net.Indyuce.mmoitems.stat.component.model.builtin;

import net.Indyuce.mmoitems.api.item.build.MMOItemBuilder;
import net.Indyuce.mmoitems.stat.component.StatComponent;
import net.Indyuce.mmoitems.stat.component.builtin.ArrayComponent;
import net.Indyuce.mmoitems.stat.component.model.Model;
import org.apache.commons.lang.NotImplementedException;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

// TODO merge with component?
public class ArrayModel<C extends StatComponent> implements Model<ArrayComponent<C>> {

    @Override
    public ArrayComponent<C> randomizeComponent(MMOItemBuilder builder) {
        throw new NotImplementedException();
    }

    @Nullable
    @Override
    public Model<?> getModel(@NotNull String key) {
        throw new NotImplementedException();
    }
}
