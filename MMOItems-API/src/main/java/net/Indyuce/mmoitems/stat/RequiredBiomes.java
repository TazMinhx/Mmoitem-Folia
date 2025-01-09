package net.Indyuce.mmoitems.stat;

import io.lumine.mythic.lib.api.item.NBTItem;
import io.lumine.mythic.lib.gson.JsonParser;
import net.Indyuce.mmoitems.api.player.RPGPlayer;
import net.Indyuce.mmoitems.stat.annotation.HasCategory;
import net.Indyuce.mmoitems.stat.behaviour.GemStoneStat;
import net.Indyuce.mmoitems.stat.behaviour.ItemRestriction;
import net.Indyuce.mmoitems.stat.component.builtin.ArrayComponent;
import net.Indyuce.mmoitems.stat.component.builtin.StringComponent;
import net.Indyuce.mmoitems.stat.type.StringListStat;
import org.bukkit.Material;

/**
 * @author Gunging
 */
@HasCategory(cat = "requirement")
public class RequiredBiomes extends StringListStat implements ItemRestriction, GemStoneStat {
    public RequiredBiomes() {
        super("REQUIRED_BIOMES", Material.JUNGLE_SAPLING, "Required Biomes", new String[]{"The biome the player must be within", "for this item to activate."}, new String[]{"!block", "all"});
    }

    @Override
    public boolean canUse(RPGPlayer player, NBTItem item, boolean message) {

        String format = item.getString(getNBTPath());
        if (format == null || format.isEmpty()) return true;

        ArrayComponent<StringComponent> biomes = (ArrayComponent<StringComponent>) getComponentType().fromJson(JsonParser.parseString(format));

        boolean counter = false;

        // Check every string, must match once
        for (StringComponent biome : biomes) {

            // Crop
            String tst = biome.toString().toLowerCase().replace(" ", "_").replace("-", "_");
            if (tst.startsWith("!")) {
                counter = true;
                tst = tst.substring(1);
            }

            // Get biome
            String b = player.getPlayer().getLocation().getBlock().getBiome().getKey().getKey();

            // Check
            if (b.contains(tst)) return !counter;
        }

        // If the biome evaded all restrictions it will return true; if the biome didn't met any specifications it will be false.
        return counter;
    }

    @Override
    public boolean isDynamic() {
        return true;
    }
}
