package net.Indyuce.mmoitems.stat;

import net.Indyuce.mmoitems.stat.annotation.HasCategory;
import net.Indyuce.mmoitems.stat.component.type.builtin.StringComponentType;
import net.Indyuce.mmoitems.stat.type.StringStat;
import org.bukkit.Material;

@HasCategory(cat = "abilities")
public class ActionRightClick extends StringStat {
    public ActionRightClick() {
        super("ON_RIGHT_CLICK", new String[]{"weapon"});

        setComponentType(StringComponentType.skillHandler()
                .icon(Material.COMMAND_BLOCK_MINECART)
                .name("Right Click Action")
                .trimDescription("ID of skill ran when right clicking. When used, The item will naturally apply item costs like mana, stamina, cooldown. This option overrides the script/skill provided by the item type.")
                .build());

        setDisplayInLore(false);
    }
}

