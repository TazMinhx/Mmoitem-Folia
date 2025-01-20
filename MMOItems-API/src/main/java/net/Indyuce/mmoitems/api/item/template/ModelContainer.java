package net.Indyuce.mmoitems.api.item.template;

import net.Indyuce.mmoitems.stat.component.StatComponent;
import net.Indyuce.mmoitems.stat.component.model.Model;
import net.Indyuce.mmoitems.stat.type.ItemStat;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public interface ModelContainer {

    public <C extends StatComponent> void setModel(@NotNull ItemStat<C> stat, @NotNull Model<C> model);

    @Nullable
    public <C extends StatComponent, M extends Model<C>> M getModel(@NotNull ItemStat<C> stat);
}
