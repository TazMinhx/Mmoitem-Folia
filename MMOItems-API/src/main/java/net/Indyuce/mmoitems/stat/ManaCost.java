package net.Indyuce.mmoitems.stat;

import io.lumine.mythic.lib.api.item.NBTItem;
import net.Indyuce.mmoitems.ItemStats;
import net.Indyuce.mmoitems.api.item.mmoitem.VolatileMMOItem;
import net.Indyuce.mmoitems.api.player.PlayerData;
import net.Indyuce.mmoitems.api.player.RPGPlayer;
import net.Indyuce.mmoitems.api.util.message.Message;
import net.Indyuce.mmoitems.stat.annotation.HasCategory;
import net.Indyuce.mmoitems.stat.behaviour.ItemRestriction;
import net.Indyuce.mmoitems.stat.behaviour.PlayerConsumable;
import net.Indyuce.mmoitems.stat.component.builtin.DoubleComponent;
import net.Indyuce.mmoitems.stat.type.DoubleStat;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

/**
 * mmoitems
 *
 * @author Roch Blondiaux
 * @date 24/10/2022
 */
@HasCategory(cat = "use_cost")
public class ManaCost extends DoubleStat implements ItemRestriction, PlayerConsumable {
    public ManaCost() {
        super("MANA_COST", Material.LAPIS_LAZULI, "Mana Cost", "Mana spent by your weapon to be used.", new String[]{"weapon"});
    }

    @Override
    public boolean canUse(RPGPlayer player, NBTItem item, boolean message) {
        // No data no service
        double manaCost = item.getDouble(ItemStats.MANA_COST.getNBTPath());
        if (manaCost <= 0) return true;

        boolean result = manaCost > 0 && player.getMana() >= manaCost;
        if (!result) Message.NOT_ENOUGH_MANA.format(ChatColor.RED).send(player.getPlayer());
        return result;
    }

    @Override
    public void onConsume(@NotNull VolatileMMOItem mmo, @NotNull Player player, boolean vanillaEating) {
        DoubleComponent d = mmo.getComponent(this);
        if (d == null) return;

        if (d.getValue() > 0) {
            final RPGPlayer rpgPlayer = PlayerData.get(player).getRPG();
            rpgPlayer.setMana(rpgPlayer.getMana() - d.getValue());
        }
    }
}
