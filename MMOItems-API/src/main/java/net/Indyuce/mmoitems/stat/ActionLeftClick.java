package net.Indyuce.mmoitems.stat;

import net.Indyuce.mmoitems.api.item.mmoitem.ReadMMOItem;
import net.Indyuce.mmoitems.stat.annotation.HasCategory;
import net.Indyuce.mmoitems.stat.component.builtin.StringComponent;
import net.Indyuce.mmoitems.stat.component.type.builtin.StringComponentType;
import net.Indyuce.mmoitems.stat.type.StringStat;
import org.bukkit.Material;
import org.jetbrains.annotations.Nullable;

@HasCategory(cat = "abilities")
public class ActionLeftClick extends StringStat {
    public ActionLeftClick() {
        super("ON_LEFT_CLICK", new String[]{"weapon"});

        // Staff spirit set as alias
        setAliases(LEGACY_ID);

        setComponentType(StringComponentType.skillHandler()
                .icon(Material.COMMAND_BLOCK_MINECART)
                .name("Left Click Action")
                .trimDescription("ID of skill ran when left clicking. When used, The item will naturally apply item costs like mana, stamina, cooldown. This option overrides the script/skill provided by the item type.")
                .build());

        setDisplayInLore(false);
    }

    public static final String LEGACY_ID = "STAFF_SPIRIT";
    public static final String LEGACY_PATH = "MMOITEMS_" + LEGACY_ID;

    /**
     * Implements backwards compatibility for the "staff spirit" old stat
     * which got replaced by a more general stat "Left Click Script"
     */
    @Nullable
    @Override
    public StringComponent read(ReadMMOItem mmoitem) {

        String match = mmoitem.getNBT().getString(getNBTPath());
        if (match != null && !match.isEmpty())
            return new StringComponent(match);

        match = mmoitem.getNBT().getString(LEGACY_PATH);
        if (match != null && !match.isEmpty())
            return new StringComponent(match);

        return null;
    }
}

