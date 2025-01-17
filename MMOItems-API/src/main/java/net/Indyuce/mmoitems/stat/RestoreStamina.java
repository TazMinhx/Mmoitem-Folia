package net.Indyuce.mmoitems.stat;

import net.Indyuce.mmoitems.ItemStats;
import net.Indyuce.mmoitems.api.item.mmoitem.VolatileMMOItem;
import net.Indyuce.mmoitems.api.player.PlayerData;
import net.Indyuce.mmoitems.stat.annotation.HasCategory;
import net.Indyuce.mmoitems.stat.behaviour.PlayerConsumable;
import net.Indyuce.mmoitems.stat.component.builtin.DoubleComponent;
import net.Indyuce.mmoitems.stat.type.DoubleStat;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

/**
 * When a consumable is eaten, restores stamina.
 *
 * @author Gunging
 */
@HasCategory(cat = "consumables")
public class RestoreStamina extends DoubleStat implements PlayerConsumable {
    public RestoreStamina() {
        super("RESTORE_STAMINA", Material.LIGHT_GRAY_DYE, "Restore Stamina", "The amount of stamina/power your consumable restores.", new String[]{"consumable"});
    }

    @Override
    public void onConsume(@NotNull VolatileMMOItem mmo, @NotNull Player player, boolean vanillaEating) {

        // Get value
        DoubleComponent d = mmo.getComponent(ItemStats.RESTORE_STAMINA);
        if (d == null) return;

        // Any stamina being provided?
        if (d.getValue() != 0) PlayerData.get(player).getRPG().giveStamina(d.getValue());
    }
}
