package net.Indyuce.mmoitems.listener.reforging;

import net.Indyuce.mmoitems.ItemStats;
import net.Indyuce.mmoitems.api.event.MMOItemReforgeEvent;
import net.Indyuce.mmoitems.stat.component.builtin.composite.SoulboundComponent;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;

/**
 * Prevent soulbound from being lost when reforging.
 * Applies automatic soulbound config option.
 *
 * @author Gunging
 */
public class RFGKeepSoulbound implements Listener {

    @EventHandler
    public void onReforge(MMOItemReforgeEvent event) {
        if (!event.getOptions().shouldKeepSoulBind()) return;

        SoulboundComponent soul = event.getOldMMOItem().getComponent(ItemStats.SOULBOUND);
        if (soul == null) return;

        event.getNewMMOItem().setComponent(ItemStats.SOULBOUND, soul);
    }
}
