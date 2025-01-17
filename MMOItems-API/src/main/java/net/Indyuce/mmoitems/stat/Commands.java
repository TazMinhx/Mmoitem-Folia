package net.Indyuce.mmoitems.stat;

import net.Indyuce.mmoitems.api.item.build.ItemStackBuilder;
import net.Indyuce.mmoitems.api.item.mmoitem.ReadMMOItem;
import net.Indyuce.mmoitems.stat.annotation.HasCategory;
import net.Indyuce.mmoitems.stat.component.builtin.ArrayComponent;
import net.Indyuce.mmoitems.stat.component.builtin.composite.CommandComponent;
import net.Indyuce.mmoitems.stat.component.type.ComponentType;
import net.Indyuce.mmoitems.stat.component.type.builtin.*;
import net.Indyuce.mmoitems.stat.type.ItemStat;
import org.bukkit.Material;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

@HasCategory(cat = "abilities")
public class Commands extends ItemStat<ArrayComponent<CommandComponent>> {
    public Commands() {
        super("COMMANDS", new String[]{"!armor", "!block", "!gem_stone", "all"});

        ComponentType<?, ?> commandComponentType = ObjectComponentType.init()
                .implementation(CommandComponent::new)
                .addField("Command", StringComponentType.init()
                        .icon(Material.COMMAND_BLOCK_MINECART)
                        .name("Command Sent")
                        .trimdesc("The command being ran.")
                        .build())
                .addField("Delay", NumberComponentType.decimal()
                        .icon(Material.CLOCK)
                        .name("Delay")
                        .trimdesc("Delay/cooldown of this command. Cooldowns of commands on a given item are all independent.")
                        .build())
                .addField("Console", BooleanComponentType.toggle()
                        .icon(Material.GOLD_NUGGET)
                        .name("Console Command?")
                        .trimdesc("Should this command be ran from the console?")
                        .build())
                .addField("Op", BooleanComponentType.toggle()
                        .icon(Material.IRON_NUGGET)
                        .name("Op Command")
                        .trimdesc("When toggled on, MMOItems will temporarily make the command sender a server operator to give him extra permissions.")
                        .build())
                .build();

        setComponentType(ArrayComponentType.arrayOf(commandComponentType)
                .icon(Material.COMMAND_BLOCK_MINECART)
                .name("Commands")
                .trimdesc("A set of commands ran when right clicking your item. These commands are independent of each other and will execute sequentially.")
                .build());

        setLegacyLanguagePath("command");
    }

/*
    @Deprecated
    public void whenInput(@NotNull EditionInventory inv, @NotNull String message, Object... info) {
        if (inv.getEditedSection().contains("commands"))
            if (inv.getEditedSection().getConfigurationSection("commands").getKeys(false).size() >= MAXIMUM_COMMANDS) {
                inv.getPlayer().sendMessage(MMOItems.plugin.getPrefix() + "Your item has reached the " + MAXIMUM_COMMANDS + " commands limit.");
                return;
            }

        double delay = 0;
        boolean console = false, op = false;

        String[] split = message.split(" ");
        for (int j = 0; j < split.length && split[j].startsWith("-"); j++) {
            String arg = split[j];
            if (arg.startsWith("-d:")) {
                delay = MMOUtils.parseDouble(arg.substring(3));
                message = message.replaceFirst(arg + " ", "");
            } else if (arg.equalsIgnoreCase("-c")) {
                console = true;
                message = message.replaceFirst(arg + " ", "");
            } else if (arg.equalsIgnoreCase("-op")) {
                op = true;
                message = message.replaceFirst(arg + " ", "");
            }
        }

        /*
         * determine the command ID based on the command IDs which have been
         * registered before.
         *
        ConfigurationSection commands = inv.getEditedSection().getConfigurationSection("commands");
        String path = "cmd" + (MAXIMUM_COMMANDS + 1);
        if (commands == null)
            path = "cmd0";
        else
            for (int j = 0; j < MAXIMUM_COMMANDS; j++)
                if (!commands.contains("cmd" + j)) {
                    path = "cmd" + j;
                    break;
                }

        inv.getEditedSection().set("commands." + path + ".format", message);
        inv.getEditedSection().set("commands." + path + ".delay", delay);
        inv.getEditedSection().set("commands." + path + ".console", console ? console : null);
        inv.getEditedSection().set("commands." + path + ".op", op ? op : null);
        inv.registerTemplateEdition();
        inv.getPlayer().sendMessage(MMOItems.plugin.getPrefix() + "Command successfully registered.");
    }
    */

    @Nullable
    @Override
    public ArrayComponent<CommandComponent> read(ReadMMOItem mmoitem) {
        return readJsonFromNbt(mmoitem);
    }

    @Override
    public void write(ItemStackBuilder builder, @NotNull ArrayComponent<CommandComponent> component) {
        writeJsonToNbt(builder, component);
    }

    /*
    @Override
    public void whenApplied(@NotNull ItemStackBuilder item, @NotNull CommandListData data) {

        // Addlore
        List<String> lore = new ArrayList<>();
        String commandFormat = getGeneralStatFormat();
        data.getCommands().forEach(command -> lore.add(commandFormat
                .replace("{format}", "/" + command.getCommand())
                .replace("{cooldown}", String.valueOf(command.getDelay()))));
        item.getLore().insert("commands", lore);
    }
    */
}
