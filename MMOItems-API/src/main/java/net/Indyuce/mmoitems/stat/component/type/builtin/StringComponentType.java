package net.Indyuce.mmoitems.stat.component.type.builtin;

import io.lumine.mythic.lib.MythicLib;
import io.lumine.mythic.lib.UtilityMethods;
import io.lumine.mythic.lib.gson.JsonElement;
import io.lumine.mythic.lib.skill.trigger.TriggerType;
import io.lumine.mythic.lib.util.Lazy;
import net.Indyuce.mmoitems.MMOItems;
import net.Indyuce.mmoitems.api.ItemSet;
import net.Indyuce.mmoitems.stat.component.LoreWrapper;
import net.Indyuce.mmoitems.stat.component.builtin.StringComponent;
import net.Indyuce.mmoitems.stat.component.type.ComponentType;
import net.Indyuce.mmoitems.util.HintedString;
import org.apache.commons.lang.Validate;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.stream.Collectors;

public class StringComponentType extends ComponentType<StringComponent, StringComponent> {

    private static final Lazy<List<HintedString>> TRIGGER_TYPE_NAMES = Lazy.of(() -> TriggerType.values().stream().map(tt -> new HintedString(tt.name())).collect(Collectors.toList()));
    private int maximumDisplayLength = -1;
    /**
     * This makes sure any input string (from user, config or item) is properly formatted.
     * This throws an exception otherwise.
     */
    @Nullable
    private Function<String, String> adaptor;
    /**
     * Only for user end interaction. This returns a collection of possible values the string
     * component can take at this instant in time. For instance, if this component corresponds
     * to an item set ID, it should return the list of IDs of existing MMOItems item sets.
     */
    @Nullable
    private Supplier<List<HintedString>> fetchCandidates;
    /**
     * Is this a string component with a fixed set of choices?
     */
    private boolean choice;

    @NotNull
    public static StringComponentType.Builder init() {
        return new StringComponentType().new Builder();
    }

    @NotNull
    public static StringComponentType.Builder skillHandler() {
        return new StringComponentType().new Builder().adaptor(input -> {
            input = UtilityMethods.enumName(input);
            MythicLib.plugin.getSkills().getHandlerOrThrow(input); // Validate
            return input;
        })
                // Add an option to provide a list of possible skill handlers?
                // List might be very very long
                ;
    }

    @NotNull
    public static StringComponentType.Builder triggerType() {
        return new StringComponentType().new Builder().adaptor(input -> {
                    input = UtilityMethods.enumName(input);
                    TriggerType.valueOf(input);
                    return input;
                })
                .valueIndicator(TRIGGER_TYPE_NAMES)
                ;
    }

    @NotNull
    public static StringComponentType.Builder itemSet() {
        return new StringComponentType().new Builder().adaptor(input -> {
            input = UtilityMethods.enumName(input);
            if (MMOItems.plugin.getSets().get(input) == null)
                throw new IllegalArgumentException("Could not find item set with ID '%s'");
            return input;
        }).valueIndicator(() -> {
            List<HintedString> values = new ArrayList<>();
            for (ItemSet set : MMOItems.plugin.getSets().getAll())
                values.add(new HintedString(set.getId(), set.getName()));
            return values;
        });
    }

    public static StringComponentType.Builder withChoices(@NotNull HintedString... candidates) {
        return withChoices(Arrays.asList(candidates));
    }

    public static StringComponentType.Builder withChoices(@NotNull List<HintedString> candidates) {
        return new StringComponentType().new Builder().adaptor(input -> {
            // Upper case always? Might be made an option later
            input = UtilityMethods.enumName(input);
            for (HintedString candidate : candidates)
                if (candidate.getId().equals(input)) return input;
            // Candidate not found
            throw new IllegalArgumentException(String.format("Choice '%' not found", input));
        }).valueIndicator(() -> candidates).enableChoices();
    }

    @Override
    public void editionUiFormat(LoreWrapper lore, StringComponent model) {
        String str;
        if (maximumDisplayLength > 0)
            str = model.getValue().length() > maximumDisplayLength ? model.getValue().substring(0, maximumDisplayLength) : model.getValue();
        else str = model.getValue();

        lore.append(str);
    }

    @Override
    public StringComponent fromConfig(@NotNull Object object) {
        return new StringComponent(adapt(object.toString()));
    }

    @Override
    public Object inputToConfig(@NotNull String playerInput) {
        return adapt(playerInput);
    }

    @Override
    public StringComponent fromJson(@NotNull JsonElement json) {
        return fromConfig(json.getAsString());
    }

    private String adapt(@NotNull String input) {
        return adaptor == null ? input : adaptor.apply(input);
    }

    public class Builder extends ComponentType<StringComponent, StringComponent>.Builder {
        Builder() {
            setActionLoreTags("Left click to edit this string.", "Right click to remove this option.");
            setTerminal(true);
        }

        public Builder adaptor(@Nullable Function<String, String> adaptor) {
            StringComponentType.this.adaptor = adaptor;
            return this;
        }

        public Builder valueIndicator(@Nullable Supplier<List<HintedString>> fetchCandidates) {
            StringComponentType.this.fetchCandidates = fetchCandidates;
            return this;
        }

        public Builder enableChoices() {
            Validate.notNull(StringComponentType.this.fetchCandidates, "fetchCandidates cannot be null");
            Validate.notNull(StringComponentType.this.adaptor, "adaptor cannot be null");
            StringComponentType.this.choice = true;
            return this;
        }

        public Builder maxUiDisplayLength(int length) {
            maximumDisplayLength = length;
            return this;
        }

        @NotNull
        public StringComponentType build() {
            return (StringComponentType) super.build();
        }
    }

    /*

     @Deprecated
    public void whenClicked(@NotNull EditionInventory inv, @NotNull InventoryClickEvent event) {
        Validate.isTrue(!choices.isEmpty(), "Invalid choice-based stat '" + getId() + ": no options to choose from.");

        // If removing, reset to default
        if (event.getAction() == InventoryAction.PICKUP_HALF) {

            // Edits into persistent files
            inv.getEditedSection().set(getPath(), null);
            inv.registerTemplateEdition();

            // Mention that it was removed
            inv.getPlayer().sendMessage(MMOItems.plugin.getPrefix() + "Successfully removed " + getName() + ".");

        } else {

            // Get current
            String found = inv.getEditedSection().getString(getPath());
            int currentIndex = found == null ? -1 : choices.indexOf(getChoice(found));

            // Increase and Cap
            if (++currentIndex >= choices.size()) currentIndex = 0;

            // Edits into persistent files
            HintedString current = choices.get(currentIndex);
            inv.getEditedSection().set(getPath(), current.getId());
            inv.registerTemplateEdition();

            // Sends a message
            inv.getPlayer().sendMessage(MMOItems.plugin.getPrefix() + getName() + " successfully changed to " + current + ChatColor.GRAY + ".");
        }
    }

    @Deprecated
    public void whenDisplayed(List<String> lore, Optional<StringData> statData) {
        Validate.isTrue(!choices.isEmpty(), "Invalid choice-based stat '" + getId() + ": no options to choose from.");

        // To display current choosing, gets the very first element
        @Nullable HintedString found = statData.isPresent() ? getChoice(statData.get().toString()) : null;
        lore.add(ChatColor.GRAY + "Current Value: " + (found != null ? ChatColor.GREEN + found.getId() : ChatColor.RED + "None"));

        // Display Definition
        if (found != null && found.getHint() != null)
            for (String definition : MMOUtils.trimString(LORE_LINE_WIDTH, found.getHint()))
                lore.add(ChatColor.GRAY + " " + definition);

        lore.add("");
        lore.add(ChatColor.YELLOW + AltChar.listDash + " Right click to return to default value.");
        lore.add(ChatColor.YELLOW + AltChar.listDash + " Left click to cycle through the available options:");
        for (HintedString existing : choices) {

            // Is it the one?
            String pick = existing.equals(found) ? ChatColor.RED.toString() + ChatColor.BOLD : ChatColor.GOLD.toString();
            lore.add(pick + "  " + AltChar.smallListDash + " " + ChatColor.GRAY + existing.getId());
        }
    }

     */
}
