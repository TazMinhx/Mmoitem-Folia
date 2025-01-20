package net.Indyuce.mmoitems.stat.component.type.builtin;

import io.lumine.mythic.lib.MythicLib;
import io.lumine.mythic.lib.UtilityMethods;
import io.lumine.mythic.lib.gson.JsonElement;
import io.lumine.mythic.lib.gson.JsonPrimitive;
import io.lumine.mythic.lib.skill.trigger.TriggerType;
import io.lumine.mythic.lib.util.Lazy;
import net.Indyuce.mmoitems.MMOItems;
import net.Indyuce.mmoitems.api.ItemSet;
import net.Indyuce.mmoitems.api.ItemTier;
import net.Indyuce.mmoitems.api.Type;
import net.Indyuce.mmoitems.api.item.build.MMOItemBuilder;
import net.Indyuce.mmoitems.stat.Enchants;
import net.Indyuce.mmoitems.stat.component.LoreWrapper;
import net.Indyuce.mmoitems.stat.component.builtin.StringComponent;
import net.Indyuce.mmoitems.stat.component.model.builtin.StringModel;
import net.Indyuce.mmoitems.stat.component.type.ComponentType;
import net.Indyuce.mmoitems.util.HintedString;
import net.Indyuce.mmoitems.util.MMOUtils;
import org.apache.commons.lang.Validate;
import org.bukkit.DyeColor;
import org.bukkit.Material;
import org.bukkit.Particle;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.potion.PotionEffectType;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.stream.Collectors;

public class StringComponentType extends ComponentType<StringModel, StringComponent> {

    private int maximumDisplayLength = -1;

    /**
     * This makes sure any input string (from user, config or item) is properly formatted.
     * This throws an exception otherwise.
     */
    @Nullable
    private Function<String, String> adaptor;

    private MergeMethod mergeMethod = MergeMethod.REPLACE;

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

    @Override
    public StringComponent generateEmptyComponent() {
        return new StringComponent();
    }

    @Override
    public void displayInEditor(LoreWrapper lore, StringModel model) {
        String str;
        if (maximumDisplayLength > 0)
            str = model.getValue().length() > maximumDisplayLength ? model.getValue().substring(0, maximumDisplayLength) : model.getValue();
        else str = model.getValue();

        lore.append(str);
    }

    @Override
    public StringModel fromConfig(@NotNull Object object) {
        return new StringModel(adapt(object.toString()));
    }

    @Override
    public Object inputToConfig(@NotNull String playerInput) {
        // Adapting technically not needed, but increases the
        // readability of config for the user after they input.
        return adapt(playerInput);
    }

    @NotNull
    @Override
    public StringComponent fromJson(@NotNull JsonElement json) {
        // No adapting needed, should already have been done before.
        return new StringComponent(json.getAsString());
    }

    private String adapt(@NotNull String input) {
        return adaptor == null ? input : adaptor.apply(input);
    }

    @Override
    public JsonElement toJson(@NotNull StringComponent component) {
        // TODO rules. keep empty or null? etc
        return component.getValue() == null ? null : new JsonPrimitive(component.getValue());
    }

    @Override
    public StringComponent randomize(StringModel model, MMOItemBuilder builder) {
        return new StringComponent(model.getValue());
    }

    //region Merging

    @Override
    public void mergeComponents(@NotNull StringComponent base, @NotNull StringComponent extra) {
        base.mergeWith(mergeMethod, extra);
    }

    public static enum MergeMethod {

        /**
         * Second string is concatenated on the right of the first string.
         */
        APPEND_RIGHT,

        /**
         * Second string is concatenated on the left of the first string.
         */
        APPEND_LEFT,

        /**
         * By default, strings just replace each other.
         */
        REPLACE,

    }

    //endregion

    //region Build

    public static Builder init() {
        return new StringComponentType().new Builder();
    }

    public static Builder skillHandler() {
        return new StringComponentType().new Builder().adaptor(input -> {
            input = UtilityMethods.enumName(input);
            MythicLib.plugin.getSkills().getHandlerOrThrow(input); // Validate
            return input;
        });
        // TODO Add an option to provide a list of possible skill handlers? list might be long af
    }

    public static <M> Builder fromEnum(@NotNull Function<String, M> valueSupplier, @NotNull Lazy<List<HintedString>> valuesSupplier) {

        return new StringComponentType().new Builder().adaptor(input -> {
            input = UtilityMethods.enumName(input);
            valueSupplier.apply(input); // Ignore result, just trigger an error if necessary
            return input;
        }).valueIndicator(valuesSupplier);
    }

    private static final Lazy<List<HintedString>> PARTICLE_NAMES = Lazy.of(() -> Arrays.stream(Particle.values()).map(tt -> new HintedString(tt.name())).collect(Collectors.toList()));

    public static Builder particleEnum() {
        Builder builder = fromEnum(Particle::valueOf, PARTICLE_NAMES);

        builder.icon(Material.BLAZE_POWDER).name("Particle").trimdesc("The particle being spawned, such as FLAME, SMOKE...");

        return builder;
    }

    private static final Lazy<List<HintedString>> TRIGGER_TYPE_NAMES = Lazy.of(() -> TriggerType.values().stream().map(tt -> new HintedString(tt.name())).collect(Collectors.toList()));

    public static Builder triggerType() {
        return fromEnum(TriggerType::valueOf, TRIGGER_TYPE_NAMES);
    }

    private static final Lazy<List<HintedString>> ENCHANT_NAMES = Lazy.of(() -> Arrays.stream(PotionEffectType.values()).map(eff -> new HintedString(eff.getName())).collect(Collectors.toList()));

    public static Builder enchant() {
        return new StringComponentType().new Builder().adaptor(input -> {
            Enchantment found = Enchants.getEnchant(input);
            if (found == null)
                throw new IllegalArgumentException(String.format("Could not find enchant with ID '%s'", input));
            return found.getKey().toString();
        }).valueIndicator(() -> {
            // Not as a Lazy as it can change with reloads, due to enchant plugins
            List<HintedString> values = new ArrayList<>();
            for (Enchantment enchant : Enchantment.values())
                values.add(new HintedString(enchant.getKey().toString()));
            return values;
        });
    }

    private static final Lazy<List<HintedString>> POTION_EFECT_TYPE_NAMES = Lazy.of(() -> Arrays.stream(PotionEffectType.values()).map(eff -> new HintedString(eff.getName())).collect(Collectors.toList()));

    public static Builder potionEffectType() {
        return fromEnum(MMOUtils::potionEffectTypeValueOf, POTION_EFECT_TYPE_NAMES);
    }

    private static final Lazy<List<HintedString>> DYE_COLOR_NAMES = Lazy.of(() -> Arrays.stream(DyeColor.values()).map(tt -> new HintedString(tt.name())).collect(Collectors.toList()));

    public static Builder dyeColor() {
        return fromEnum(DyeColor::valueOf, DYE_COLOR_NAMES);
    }

    public static Builder uuid() {
        return new StringComponentType().new Builder().adaptor(input -> {
            UUID.fromString(input);
            return input;
        });
    }

    public static Builder itemType() {
        return new StringComponentType().new Builder().adaptor(input -> {
            input = UtilityMethods.enumName(input);
            if (MMOItems.plugin.getTypes().get(input) == null)
                throw new IllegalArgumentException(String.format("Could not find item type with ID '%s'", input));
            return input;
        }).valueIndicator(() -> {
            // Not as a Lazy as it can change with reloads
            List<HintedString> values = new ArrayList<>();
            for (Type type : MMOItems.plugin.getTypes().getAll())
                values.add(new HintedString(type.getId(), type.getName()));
            return values;
        });
    }

    public static Builder itemTier() {
        return new StringComponentType().new Builder().adaptor(input -> {
            input = UtilityMethods.enumName(input);
            if (MMOItems.plugin.getTiers().get(input) == null)
                throw new IllegalArgumentException(String.format("Could not find item tier with ID '%s'", input));
            return input;
        }).valueIndicator(() -> {
            // Not as a Lazy as it can change with reloads
            List<HintedString> values = new ArrayList<>();
            for (ItemTier tier : MMOItems.plugin.getTiers().getAll())
                values.add(new HintedString(tier.getId(), tier.getName()));
            return values;
        });
    }

    public static Builder itemSet() {
        return new StringComponentType().new Builder().adaptor(input -> {
            input = UtilityMethods.enumName(input);
            if (MMOItems.plugin.getSets().get(input) == null)
                throw new IllegalArgumentException(String.format("Could not find item set with ID '%s'", input));
            return input;
        }).valueIndicator(() -> {
            // Not as a Lazy as it can change with reloads
            List<HintedString> values = new ArrayList<>();
            for (ItemSet set : MMOItems.plugin.getSets().getAll())
                values.add(new HintedString(set.getId(), set.getName()));
            return values;
        });
    }

    public static Builder withChoices(@NotNull HintedString... candidates) {
        return withChoices(Arrays.asList(candidates));
    }

    public static Builder withChoices(@NotNull List<HintedString> candidates) {
        return new StringComponentType().new Builder().adaptor(input -> {
            // Upper case always? Might be made an option later
            input = UtilityMethods.enumName(input);
            for (HintedString candidate : candidates)
                if (candidate.getId().equals(input)) return input;
            // Candidate not found
            throw new IllegalArgumentException(String.format("Choice '%s' not found", input));
        }).valueIndicator(() -> candidates).enableChoices();
    }

    public class Builder extends ComponentType<StringModel, StringComponent>.Builder {
        Builder() {
            actionLoreTags("Left click to edit this string.", "Right click to remove this option.");
            terminal(true);
            inputable(true);
        }

        public Builder mergeMethod(MergeMethod mergeMethod) {
            Validate.notNull(mergeMethod, "Merge method cannot be null");

            StringComponentType.this.mergeMethod = mergeMethod;
            return this;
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

    //endregion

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
