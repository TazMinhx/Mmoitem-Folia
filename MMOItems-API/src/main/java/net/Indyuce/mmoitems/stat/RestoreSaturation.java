package net.Indyuce.mmoitems.stat;

import io.lumine.mythic.lib.MythicLib;
import net.Indyuce.mmoitems.api.item.mmoitem.VolatileMMOItem;
import net.Indyuce.mmoitems.stat.annotation.HasCategory;
import net.Indyuce.mmoitems.stat.behaviour.PlayerConsumable;
import net.Indyuce.mmoitems.stat.component.builtin.DoubleComponent;
import net.Indyuce.mmoitems.stat.type.DoubleStat;
import net.Indyuce.mmoitems.util.MMOUtils;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;

/**
 * When a consumable is eaten, restores saturation.
 *
 * @author Gunging
 */
@HasCategory(cat = "consumables")
public class RestoreSaturation extends DoubleStat implements PlayerConsumable {
    public RestoreSaturation() {
        super("RESTORE_SATURATION", Material.GOLDEN_CARROT, "Saturation Restoration", "Saturation given when consumed.", new String[]{"consumable"});
    }

    @Override
    public void onConsume(@NotNull VolatileMMOItem mmo, @NotNull Player player, boolean vanillaEating) {

        DoubleComponent component = mmo.getComponent(this);
        final double vanillaSaturation = getSaturationRestored(mmo.getNBT().getItem());
        double saturation = component != null ? component.getValue() : vanillaSaturation;
        if (vanillaEating) saturation -= vanillaSaturation;

        // Any saturation being provided?
        if (saturation != 0) MMOUtils.saturate(player, saturation);
    }

    private float getSaturationRestored(ItemStack item) {
        try {
            return MythicLib.plugin.getVersion().getWrapper().getSaturationRestored(item);
        } catch (Exception ignored) {

            // If it is not a food item
            return 0;
        }
    }
}
