package net.Indyuce.mmoitems.api.item.mmoitem;

import io.lumine.mythic.lib.api.item.NBTItem;
import net.Indyuce.mmoitems.api.Type;
import net.Indyuce.mmoitems.stat.component.StatComponent;
import net.Indyuce.mmoitems.stat.type.ItemStat;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

// TODO
@Deprecated
public class LiveItemEditor extends MMOItem {

    public LiveItemEditor(NBTItem nbtItem) {
        super(Type.get(item.getType()), item.getString("MMOITEMS_ITEM_ID"));
    }
}
