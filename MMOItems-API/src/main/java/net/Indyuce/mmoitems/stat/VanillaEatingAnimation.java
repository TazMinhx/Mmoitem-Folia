package net.Indyuce.mmoitems.stat;

import net.Indyuce.mmoitems.stat.annotation.HasCategory;
import net.Indyuce.mmoitems.stat.type.BooleanStat;
import org.bukkit.Material;

@HasCategory(cat = "consumables")
public class VanillaEatingAnimation extends BooleanStat {
    public VanillaEatingAnimation() {
        super("VANILLA_EATING",
                Material.COOKED_BEEF,
                "Vanilla Eating Animation",
                "When enabled, players have to wait for the vanilla eating animation in order to eat the consumable. This only works on items that are actually edible in vanilla Minecraft.",
                new String[]{"consumable"});

        setDisplayInLore(false);
    }
}
