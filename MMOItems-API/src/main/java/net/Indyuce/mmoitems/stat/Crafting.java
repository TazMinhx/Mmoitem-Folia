package net.Indyuce.mmoitems.stat;

import io.lumine.mythic.lib.api.crafting.uimanager.ProvidedUIFilter;
import io.lumine.mythic.lib.api.crafting.uimanager.UIFilterManager;
import io.lumine.mythic.lib.api.util.ui.QuickNumberRange;
import io.lumine.mythic.lib.api.util.ui.SilentNumbers;
import net.Indyuce.mmoitems.MMOItems;
import net.Indyuce.mmoitems.api.item.build.ItemStackBuilder;
import net.Indyuce.mmoitems.api.item.mmoitem.ReadMMOItem;
import net.Indyuce.mmoitems.gui.edition.EditionInventory;
import net.Indyuce.mmoitems.gui.edition.recipe.RecipeTypeListGUI;
import net.Indyuce.mmoitems.gui.edition.recipe.button.RecipeButtonAction;
import net.Indyuce.mmoitems.gui.edition.recipe.gui.RecipeEditorGUI;
import net.Indyuce.mmoitems.gui.edition.recipe.interpreter.RMG_RecipeInterpreter;
import net.Indyuce.mmoitems.stat.annotation.HasCategory;
import net.Indyuce.mmoitems.stat.component.builtin.VoidComponent;
import net.Indyuce.mmoitems.stat.component.type.builtin.VoidComponentType;
import net.Indyuce.mmoitems.stat.type.ItemStat;
import net.Indyuce.mmoitems.stat.type.TemplateOption;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.event.inventory.InventoryAction;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

@HasCategory(cat = "misc")
public class Crafting extends ItemStat<VoidComponent> implements TemplateOption {
    public Crafting() {
        super("CRAFTING", null);

        setComponentType(VoidComponentType.init()
                .icon(Material.CRAFTING_TABLE)
                .name("Crafting Recipes")
                .trimDescription("The crafting recipes of your item. Changing a recipe requires &o/mi reload recipes&7.")
                .build());
    }

    @Override
    public void write(ItemStackBuilder builder, @NotNull VoidComponent component) {
        throw new RuntimeException("Not supported");
    }

    @Deprecated
    public void whenClicked(@NotNull EditionInventory inv, @NotNull InventoryClickEvent event) {
        if (event.getAction() == InventoryAction.PICKUP_ALL)
            new RecipeTypeListGUI(inv.getNavigator(), inv.getEdited()).open();

        else if (event.getAction() == InventoryAction.PICKUP_HALF && inv.getEditedSection().contains("crafting")) {
            inv.getEditedSection().set("crafting", null);
            inv.registerTemplateEdition();
            inv.getPlayer()
                    .sendMessage(MMOItems.plugin.getPrefix() + "Crafting recipes successfully removed. Make sure you reload active recipes using "
                            + ChatColor.RED + "/mi reload recipes" + ChatColor.GRAY + ".");
        }
    }

    @Nullable
    @Override
    public VoidComponent read(ReadMMOItem mmoitem) {
        throw new RuntimeException("Not supported");
    }

    @Deprecated
    public void whenInput(@NotNull EditionInventory inv, @NotNull String message, Object... info) {

        /*
         * #1 Type - Is it input, output, or a button being pressed?
         */
        int type = (int) info[0];

        switch (type) {
            case RecipeEditorGUI.INPUT:
            case RecipeEditorGUI.OUTPUT:

                //region Transcribe from old format to new
                int spc = message.indexOf(' ');
                QuickNumberRange qnr = null;
                if (spc > 0) {

                    // Any space? attempt to parse that as a number
                    String qnrp = message.substring(spc + 1);

                    // Is it just a number 'X' ?
                    if (SilentNumbers.DoubleTryParse(qnrp)) {

                        /*
                         * In technical QNR jargon, X means "requires exactly this",
                         * however, many times when crafting, specifying X means that
                         * crafting it once requires that many ingredients.
                         *
                         * Translating the crafting intention into QNR outputs X..
                         *
                         * If anyone truly means that the recipe can only be crafted
                         * having X in the same slot of the crafting table, they will
                         * have to write X..X
                         */
                        qnrp += "..";
                    }

                    // Parse QNR
                    qnr = QuickNumberRange.getFromString(qnrp);
                }

                /*
                 * Changes easy MMOItems input into MythicLib NBT Filter.
                 */
                if (spc <= 0 || qnr != null) {

                    // No amount specified=
                    if (qnr == null) {

                        // Default is one and onward, 1..
                        qnr = new QuickNumberRange(1D, null);

                        // Amount was specified
                    } else {

                        // Crop from message
                        message = message.substring(0, spc);
                    }

                    // MMOItem?
                    if (message.contains(".")) {

                        // Split
                        String[] midSplit = message.split("\\.");

                        // MMOItem UIFilter
                        message = "m " + midSplit[0] + " " + midSplit[1] + " " + qnr;

                        // Vanilla material
                    } else {

                        // Vanilla UIFilter
                        message = "v " + message + " - " + qnr;
                    }
                }
                //endregion

                /*
                 * #2 Recipe Interpreter - Correctly edits the configuration section in the files,
                 *                         depending on how the recipe is supposed to be saved.
                 */
                RMG_RecipeInterpreter interpreter = (RMG_RecipeInterpreter) info[1];

                /*
                 * #3 Slot - Which slot was pressed?
                 */
                int slot = (int) info[2];

                // Attempt to get
                ProvidedUIFilter read = UIFilterManager.getUIFilter(message, inv.getFFP());

                // Null? Cancel
                if (read == null) {
                    throw new IllegalArgumentException("");
                }
                if (!read.isValid(inv.getFFP())) {
                    throw new IllegalArgumentException("");
                }

                // Find section
                ConfigurationSection section = RecipeEditorGUI.getSection(inv.getEditedSection(), "crafting");
                section = RecipeEditorGUI.getSection(section, ((RecipeEditorGUI) inv).getRecipeRegistry().getRecipeConfigPath());
                section = RecipeEditorGUI.getSection(section, ((RecipeEditorGUI) inv).getRecipeName());

                // Redirect
                if (type == RecipeEditorGUI.INPUT) {
                    interpreter.editInput(read, slot);

                    // It must be output
                } else {
                    interpreter.editOutput(read, slot);
                }

                // Save changes
                inv.registerTemplateEdition();

                break;
            case RecipeEditorGUI.PRIMARY:
            case RecipeEditorGUI.SECONDARY:

                /*
                 * No Button Action? That's the end, and is not necessarily
                 * an error (the button might have done what it had to do
                 * already when pressed, if it needed no user input).
                 */
                if (info.length < 2) {
                    return;
                }
                if (!(info[1] instanceof RecipeButtonAction)) {
                    return;
                }

                // Delegate

                if (type == RecipeEditorGUI.PRIMARY) {
                    ((RecipeButtonAction) info[1]).primaryProcessInput(message, info);

                } else {
                    ((RecipeButtonAction) info[1]).secondaryProcessInput(message, info);
                }

                // Save changes
                inv.registerTemplateEdition();
                break;

            default:
                inv.registerTemplateEdition();
                break;
        }
    }
}
