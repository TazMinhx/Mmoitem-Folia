package net.Indyuce.mmoitems.api.item.mmoitem;

import io.lumine.mythic.lib.api.item.NBTItem;
import net.Indyuce.mmoitems.api.Type;

// TODO
@Deprecated
public class LiveItemEditor extends MMOItem {

    public LiveItemEditor(NBTItem item) {
        super(Type.get(item.getType()), item.getString("MMOITEMS_ITEM_ID"));
    }
}
