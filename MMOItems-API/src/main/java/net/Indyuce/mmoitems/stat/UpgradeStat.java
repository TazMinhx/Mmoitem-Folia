package net.Indyuce.mmoitems.stat;

import io.lumine.mythic.lib.api.item.NBTItem;
import io.lumine.mythic.lib.api.item.SupportedNBTTagValues;
import io.lumine.mythic.lib.api.util.AltChar;
import io.lumine.mythic.lib.gson.JsonParser;
import io.lumine.mythic.lib.gson.JsonSyntaxException;
import io.lumine.mythic.lib.version.Sounds;
import net.Indyuce.mmoitems.ItemStats;
import net.Indyuce.mmoitems.MMOItems;
import net.Indyuce.mmoitems.api.Type;
import net.Indyuce.mmoitems.api.event.item.UpgradeItemEvent;
import net.Indyuce.mmoitems.api.interaction.Consumable;
import net.Indyuce.mmoitems.api.item.build.ItemStackBuilder;
import net.Indyuce.mmoitems.api.item.mmoitem.LiveMMOItem;
import net.Indyuce.mmoitems.api.item.mmoitem.MMOItem;
import net.Indyuce.mmoitems.api.item.mmoitem.ReadMMOItem;
import net.Indyuce.mmoitems.api.item.mmoitem.VolatileMMOItem;
import net.Indyuce.mmoitems.api.player.PlayerData;
import net.Indyuce.mmoitems.api.util.message.Message;
import net.Indyuce.mmoitems.gui.edition.EditionInventory;
import net.Indyuce.mmoitems.stat.annotation.HasCategory;
import net.Indyuce.mmoitems.stat.behaviour.ConsumableItemInteraction;
import net.Indyuce.mmoitems.stat.component.builtin.composite.UpgradeComponent;
import net.Indyuce.mmoitems.stat.component.type.builtin.BooleanComponentType;
import net.Indyuce.mmoitems.stat.component.type.builtin.NumberComponentType;
import net.Indyuce.mmoitems.stat.component.type.builtin.ObjectComponentType;
import net.Indyuce.mmoitems.stat.component.type.builtin.StringComponentType;
import net.Indyuce.mmoitems.stat.type.ItemStat;
import net.Indyuce.mmoitems.util.MMOUtils;
import org.apache.commons.lang.Validate;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Random;

@HasCategory(cat = "upgrading")
public class UpgradeStat extends ItemStat<UpgradeComponent> implements ConsumableItemInteraction {
    private static final Random RANDOM = new Random();

    public UpgradeStat() {
        super("UPGRADE", new String[]{"equipment"});

        /*


	public UpgradeData(ConfigurationSection section) {
		destroy = section.getBoolean("destroy");
		success = section.getDouble("success") / 100;
	}

        public UpgradeData(JsonObject object) {
        destroy = object.get("Destroy").getAsBoolean();
        level = object.get("Level").getAsInt();
        success = object.get("Success").getAsDouble();
        }


         */

        setComponentType(ObjectComponentType.init()
                .implementation(UpgradeComponent::new)
                .addField("Template", StringComponentType.init()
                        .icon(Material.ANVIL)
                        .name("Upgrade Template")
                        .trimdesc("The upgrade template dictates how stats are incremented/improved when the item is upgraded. You will find more information on the wiki for setting up upgrading templates.")
                        .build())
                .addField("Reference", StringComponentType.init()
                        .icon(Material.NAME_TAG)
                        .name("Upgrade Reference")
                        .trimdesc("This option dictates ")
                        .build())
                .addField("Max", NumberComponentType.integer()
                        .icon(Material.EXPERIENCE_BOTTLE)
                        .name("Maximum Level")
                        .trimdesc("The maximum upgrade count your item can undergo.")
                        .build())
                .addField("Min", NumberComponentType.integer()
                        .icon(Material.EXPERIENCE_BOTTLE)
                        .name("Minimum Level")
                        .trimdesc("The minimum level your item will be able to reach when downgraded to, either when dying or by breaking. If none of these options is enabled, you can ignore this option.")
                        .build())
                .addField("Success", NumberComponentType.decimal()
                        .icon(Material.EMERALD)
                        .name("Success Chance")
                        .trimdesc("The chance of a successful upgrade.")
                        .build())
                .addField("Workbench", BooleanComponentType.toggle()
                        .icon(Material.CRAFTING_TABLE)
                        .name("Workbench?")
                        .trimdesc("Whether or not upgrades of this item can only be made through upgrading recipes of crafting stations.")
                        .build())
                .addField("Destroy", BooleanComponentType.toggle()
                        .icon(Material.DAMAGED_ANVIL)
                        .name("Destroy on fail?")
                        .trimdesc("When toggled on, the item will be destroyed if upgrading fails.")
                        .build())
                .addField("Level", NumberComponentType.integer()
                        .internal(true)
                        .build())

                .icon(Material.FLINT)
                .name("Item Upgrading")
                .trimdesc("Upgrading your item improves its current stats. It requires either a consumable or a specific crafting station.")
                .build());
    }

    @Nullable
    @Override
    public UpgradeComponent read(ReadMMOItem mmoitem) {
        return readJsonFromNbt(mmoitem);
    }

    @Override
    public void write(ItemStackBuilder builder, @NotNull UpgradeComponent component) {

        // Write to NBT
        writeJsonToNbt(builder, component);

        // Special placeholder
        builder.getLore().registerPlaceholder("upgrade_level", String.valueOf(component.getLevel()));

        // Write to lore
        if (component.getMax() > 0)
            builder.getLore().insert(getPath(),
                    getGeneralStatFormat().replace("{value}", String.valueOf(component.getMax())));
    }

    @Deprecated
    public void whenInput(@NotNull EditionInventory inv, @NotNull String message, Object... info) {

        if (info[0].equals("ref")) {
            inv.getEditedSection().set("upgrade.reference", message);
            inv.registerTemplateEdition();
            inv.getPlayer().sendMessage(
                    MMOItems.plugin.getPrefix() + "Upgrading reference successfully changed to " + ChatColor.GOLD + message + ChatColor.GRAY + ".");
            return;
        }

        if (info[0].equals("max")) {
            int i = Integer.parseInt(message);
            inv.getEditedSection().set("upgrade.max", i);
            inv.registerTemplateEdition();
            inv.getPlayer()
                    .sendMessage(MMOItems.plugin.getPrefix() + "Max upgrades successfully set to " + ChatColor.GOLD + i + ChatColor.GRAY + ".");
            return;
        }

        if (info[0].equals("min")) {
            int i = Integer.parseInt(message);
            inv.getEditedSection().set("upgrade.min", i);
            inv.registerTemplateEdition();
            inv.getPlayer()
                    .sendMessage(MMOItems.plugin.getPrefix() + "Min level successfully set to " + ChatColor.GOLD + i + ChatColor.GRAY + ".");
            return;
        }

        if (info[0].equals("rate")) {
            double d = MMOUtils.parseDouble(message);
            inv.getEditedSection().set("upgrade.success", d);
            inv.registerTemplateEdition();
            inv.getPlayer().sendMessage(
                    MMOItems.plugin.getPrefix() + "Upgrading rate successfully set to " + ChatColor.GOLD + d + "%" + ChatColor.GRAY + ".");
            return;
        }

        Validate.isTrue(MMOItems.plugin.getUpgrades().hasTemplate(message), "Could not find any upgrade template with ID '" + message + "'.");
        inv.getEditedSection().set("upgrade.template", message);
        inv.registerTemplateEdition();
        inv.getPlayer().sendMessage(
                MMOItems.plugin.getPrefix() + "Upgrading template successfully changed to " + ChatColor.GOLD + message + ChatColor.GRAY + ".");
    }

    @Override
    public boolean handleConsumableEffect(@NotNull InventoryClickEvent event, @NotNull PlayerData playerData, @NotNull Consumable consumable, @NotNull NBTItem target, Type targetType) {
        VolatileMMOItem mmoitem = consumable.getMMOItem();
        Player player = playerData.getPlayer();

        if (mmoitem.hasComponent(ItemStats.UPGRADE) && target.hasTag(ItemStats.UPGRADE.getNBTPath())) {
            if (target.getItem().getAmount() > 1) {
                Message.CANT_UPGRADED_STACK.format(ChatColor.RED).send(player);
                player.playSound(player.getLocation(), Sounds.ENTITY_VILLAGER_NO, 1, 2);
                return false;
            }

            MMOItem targetMMO = new LiveMMOItem(target);
            UpgradeComponent targetSharpening = targetMMO.getComponent(ItemStats.UPGRADE);
            if (targetSharpening.isWorkbench())
                return false;

            if (!targetSharpening.canLevelUp()) {
                Message.MAX_UPGRADES_HIT.format(ChatColor.RED).send(player);
                player.playSound(player.getLocation(), Sounds.ENTITY_VILLAGER_NO, 1, 2);
                return false;
            }

            UpgradeComponent consumableSharpening = mmoitem.getComponent(ItemStats.UPGRADE);
            if (!MMOUtils.checkReference(consumableSharpening.getReference(), targetSharpening.getReference())) {
                Message.WRONG_UPGRADE_REFERENCE.format(ChatColor.RED).send(player);
                player.playSound(player.getLocation(), Sounds.ENTITY_VILLAGER_NO, 1, 2);
                return false;
            }

            UpgradeItemEvent called = new UpgradeItemEvent(playerData, mmoitem, targetMMO, consumableSharpening, targetSharpening);
            Bukkit.getPluginManager().callEvent(called);
            if (called.isCancelled())
                return false;

            targetSharpening.upgrade(targetMMO);
            NBTItem result = targetMMO.newBuilder().buildNBT();

            /*
             * Safe check, if the specs the item has after ugprade are too high
             * for the player, then cancel upgrading because the player would
             * not be able to use it.
             */
            if (MMOItems.plugin.getLanguage().upgradeRequirementsCheck && !playerData.getRPG().canUse(result, false)) {
                Message.UPGRADE_REQUIREMENT_SAFE_CHECK.format(ChatColor.RED).send(player);
                player.playSound(player.getLocation(), Sounds.ENTITY_VILLAGER_NO, 1, 2);
                return false;
            }

            if (RANDOM.nextDouble() > consumableSharpening.getSuccess() * targetSharpening.getSuccess()) {
                Message.UPGRADE_FAIL.format(ChatColor.RED).send(player);
                if (targetSharpening.destroysOnFail())
                    event.getCurrentItem().setAmount(0);
                player.playSound(player.getLocation(), Sounds.ENTITY_ITEM_BREAK, 1, 2);
                return true;
            }

            Message.UPGRADE_SUCCESS.format(ChatColor.YELLOW, "#item#", MMOUtils.getDisplayName(event.getCurrentItem())).send(player);
            event.getCurrentItem().setItemMeta(result.toItem().getItemMeta());
            player.playSound(player.getLocation(), Sounds.ENTITY_PLAYER_LEVELUP, 1, 2);
            return true;
        }
        return false;
    }
}
