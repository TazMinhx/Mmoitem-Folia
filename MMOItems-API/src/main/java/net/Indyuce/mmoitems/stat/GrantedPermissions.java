package net.Indyuce.mmoitems.stat;

import net.Indyuce.mmoitems.stat.annotation.HasCategory;
import net.Indyuce.mmoitems.stat.type.StringListStat;
import org.bukkit.Material;

@HasCategory(cat = "misc")
public class GrantedPermissions extends StringListStat {
    public GrantedPermissions() {
        super("GRANTED_PERMISSIONS",
                Material.NAME_TAG,
                "Granted Permissions",
                new String[]{"A list of permissions that will,", "be granted by the item."},
                new String[0]);

        setGemstoneTransferrable(false);
    }
}
