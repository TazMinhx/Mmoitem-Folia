package net.Indyuce.mmoitems.api.item;

import io.lumine.mythic.lib.player.cooldown.CooldownReference;
import net.Indyuce.mmoitems.MMOItems;
import net.Indyuce.mmoitems.api.Type;
import org.bukkit.NamespacedKey;

/**
 * Referenced objects are either item templates or MMOItems. They contain the
 * reference for an item template and can be used as inputs in many methods to
 * find some data
 *
 * @author indyuce
 */
public interface ItemReference extends CooldownReference {

    /**
     * MMOItem templates have two identifiers: <b>TYPE</b> and ID
     * <p>
     * This method returns their TYPE.
     * <p>
     * Example: <b>GREATSWORD</b> STEEL_CLAYMORE
     */
    Type getType();

    /**
     * MMOItem templates have two identifiers: TYPE and <b>ID</b>
     * <p>
     * This method returns their ID.
     * <p>
     * Example: GREATSWORD <b>STEEL_CLAYMORE</b>
     */
    String getId();

    @Override
    default NamespacedKey getCooldownKey() {
        return new NamespacedKey(MMOItems.plugin, getId());
    }
}
