package net.Indyuce.mmoitems.listener.reforging;

import net.Indyuce.mmoitems.ItemStats;
import net.Indyuce.mmoitems.api.event.MMOItemReforgeEvent;
import net.Indyuce.mmoitems.stat.component.builtin.composite.UpgradeComponent;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;

/**
 * Prevent upgrade level from being lost when reforging.
 *
 * @author Gunging
 */
public class RFGKeepUpgrades implements Listener {

    @EventHandler
    public void onReforge(MMOItemReforgeEvent event) {
        final UpgradeComponent upgrade = event.getOldMMOItem().getComponent(ItemStats.UPGRADE);
        final UpgradeComponent newOne = event.getNewMMOItem().getComponent(ItemStats.UPGRADE);

        if (!event.getOptions().shouldKeepUpgrades()
                || upgrade == null
                || newOne == null
                || newOne.getMaxUpgrades() <= 0)
            return;

        // Clone existing, set level and reset
        // TODO unnecessary cloning? Just edit current.
        UpgradeComponent processed = newOne.clone();
        processed.setLevel(Math.min(upgrade.getLevel(), newOne.getMaxUpgrades()));
        event.getNewMMOItem().setComponent(ItemStats.UPGRADE, processed);
    }
}
