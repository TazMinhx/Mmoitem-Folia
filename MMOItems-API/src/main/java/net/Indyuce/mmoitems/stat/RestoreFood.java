package net.Indyuce.mmoitems.stat;

import io.lumine.mythic.lib.MythicLib;
import io.lumine.mythic.lib.api.util.ui.SilentNumbers;
import io.lumine.mythic.lib.util.annotation.BackwardsCompatibility;
import net.Indyuce.mmoitems.ItemStats;
import net.Indyuce.mmoitems.api.item.mmoitem.VolatileMMOItem;
import net.Indyuce.mmoitems.stat.annotation.HasCategory;
import net.Indyuce.mmoitems.stat.behaviour.PlayerConsumable;
import net.Indyuce.mmoitems.stat.data.DoubleData;
import net.Indyuce.mmoitems.stat.type.DoubleStat;
import net.Indyuce.mmoitems.stat.yaml.SyntaxAdapter;
import net.Indyuce.mmoitems.util.MMOUtils;
import org.apache.commons.lang.Validate;
import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;

/**
 * When a consumable is eaten, restores food.
 *
 * @author Gunging
 */
@HasCategory(cat = "consumables")
public class RestoreFood extends DoubleStat implements PlayerConsumable {
    public RestoreFood() {
        super("RESTORE_FOOD",
                Material.PORKCHOP,
                "Food Restoration",
                new String[]{"Food units given when consumed."},
                new String[]{"consumable"});

        registerAlternateYAMLSyntax(ALTERNATE_SYNTAX);
    }

    @Override
    public void onConsume(@NotNull VolatileMMOItem mmo, @NotNull Player player, boolean vanillaEating) {

        // No data no service
        if (!mmo.hasData(ItemStats.RESTORE_FOOD))
            return;

        // Get value
        DoubleData d = (DoubleData) mmo.getData(ItemStats.RESTORE_FOOD);
        int actualValue = SilentNumbers.ceil(d.getValue() - (vanillaEating ? getFoodRestored(mmo.getNBT().getItem()) : 0));

        // Any food being provided?
        if (actualValue != 0)
            MMOUtils.feed(player, actualValue);
    }

    private int getFoodRestored(ItemStack item) {
        try {
            return MythicLib.plugin.getVersion().getWrapper().getFoodRestored(item);
        } catch (Exception ignored) {

            // If it is not a food item
            return 0;
        }
    }

    @BackwardsCompatibility(version = "6.7ish")
    public static final SyntaxAdapter ALTERNATE_SYNTAX = new SyntaxAdapter("restore", (template, obj) -> {
        Validate.isTrue(obj instanceof ConfigurationSection, "Not a configuration section");
        ConfigurationSection config = (ConfigurationSection) obj;

        Object configObject = config.get("food");
        if (configObject != null) readModelFromConfig(ItemStats.RESTORE_FOOD, template, configObject);

        configObject = config.get("health");
        if (configObject != null) readModelFromConfig(ItemStats.RESTORE_HEALTH, template, configObject);

        configObject = config.get("mana");
        if (configObject != null) readModelFromConfig(ItemStats.RESTORE_FOOD, template, configObject);

        configObject = config.get("saturation");
        if (configObject != null) readModelFromConfig(ItemStats.RESTORE_FOOD, template, configObject);

        configObject = config.get("stamina");
        if (configObject != null) readModelFromConfig(ItemStats.RESTORE_STAMINA, template, configObject);
    });
}