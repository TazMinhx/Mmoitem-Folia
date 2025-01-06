package net.Indyuce.mmoitems.stat;

import io.lumine.mythic.lib.UtilityMethods;
import io.lumine.mythic.lib.api.item.ItemTag;
import net.Indyuce.mmoitems.api.item.build.ItemStackBuilder;
import net.Indyuce.mmoitems.stat.annotation.HasCategory;
import net.Indyuce.mmoitems.stat.component.type.builtin.StringComponentType;
import net.Indyuce.mmoitems.stat.data.StringData;
import net.Indyuce.mmoitems.stat.type.StringStat;
import org.bukkit.Material;
import org.jetbrains.annotations.NotNull;

@HasCategory(cat = "abilities")
public class ActionRightClick extends StringStat {
    public ActionRightClick() {
        super("ON_RIGHT_CLICK", new String[]{"weapon"});

        setComponentType(StringComponentType.skillHandler()
                .setIcon(Material.COMMAND_BLOCK_MINECART)
                .setName("Right Click Action")
                .trimLore("ID of skill ran when right clicking. When used, The item will naturally apply item costs like mana, stamina, cooldown. This option overrides the script/skill provided by the item type.")
                .build());
    }

    @Override
    public void whenApplied(@NotNull ItemStackBuilder item, @NotNull StringData data) {
        item.addItemTag(new ItemTag(getNBTPath(), UtilityMethods.enumName(data.toString())));
        // No lore insertion
    }
}

