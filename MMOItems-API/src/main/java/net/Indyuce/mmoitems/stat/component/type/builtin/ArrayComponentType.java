package net.Indyuce.mmoitems.stat.component.type.builtin;

import io.lumine.mythic.lib.gson.JsonArray;
import io.lumine.mythic.lib.gson.JsonElement;
import io.lumine.mythic.lib.util.annotation.BackwardsCompatibility;
import net.Indyuce.mmoitems.api.item.build.MMOItemBuilder;
import net.Indyuce.mmoitems.stat.component.LoreWrapper;
import net.Indyuce.mmoitems.stat.component.StatComponent;
import net.Indyuce.mmoitems.stat.component.builtin.ArrayComponent;
import net.Indyuce.mmoitems.stat.component.model.Model;
import net.Indyuce.mmoitems.stat.component.model.builtin.ArrayModel;
import net.Indyuce.mmoitems.stat.component.type.ComponentType;
import net.Indyuce.mmoitems.util.Pair;
import org.apache.commons.lang.Validate;
import org.bukkit.ChatColor;
import org.bukkit.configuration.ConfigurationSection;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.function.Predicate;

public class ArrayComponentType<C extends StatComponent> extends ComponentType<ArrayModel<C>, ArrayComponent<C>> {

    /**
     * The component type that you can find inside the array.
     * This must be specified for MMOItems to parse tags containing
     * arrays of arbitrary types into component objects.
     */
    private ComponentType<?, C> subtype;

    private boolean fullUiDisplay;

    private boolean ymlListFormat;

    private MergeMethod mergeMethod = MergeMethod.APPEND;

    /**
     * Ignores some keys in the configuration section. This helps
     * when parsing flattened subcomponents.
     */
    @BackwardsCompatibility(version = "7.0")
    private Predicate<String> keyValidator;

    private String listCountFormat = "Element Count: %s";
    private String listElementPrefix = "";
    private String emptyList = ChatColor.RED + "None";

    @NotNull
    public ComponentType<?, C> getSubType() {
        return subtype;
    }

    @NotNull
    @Override
    public ComponentType<?, ?> getChildType(String key) {
        // No matter the key, subtype is always the same
        return subtype;
    }

    public boolean isYmlListFormat() {
        return ymlListFormat;
    }

    @Override
    public void displayInEditor(LoreWrapper lore, ArrayModel<C> model) {

        // Display all the elements in clear in the UI
        if (fullUiDisplay) {

            // Empty list
            List<Pair<String, Model<?>>> list = model.getKeyedModels();
            if (list.isEmpty()) {
                lore.append(emptyList);
                return;
            }

            // Display full list
            lore.releaseBuffer();
            for (Pair<String, Model<?>> submodel : list) {
                lore.buffer(listElementPrefix);
                ((ComponentType) subtype).displayInEditor(lore, submodel.getValue()); // May throw casting errors
            }
        }

        // Simply print number of elements
        else {
            lore.clearBuffer();
            lore.append(String.format(listCountFormat, model.getKeyedModels().size()));
        }
    }

    @Override
    public ArrayModel<C> fromConfig(@NotNull Object object) {

        // Load from config section. Ignore keys and just take values
        if (object instanceof ConfigurationSection) {
            Validate.isTrue(!ymlListFormat, "Expecting a config section");
            ArrayModel<C> model = new ArrayModel<>();

            for (String key : ((ConfigurationSection) object).getKeys(false)) {

                // Validate key
                if (keyValidator != null && !keyValidator.test(key)) continue;

                Object value = ((ConfigurationSection) object).get(key);
                Validate.notNull(value, "Null value while constructing array model");
                model.getKeyedModels().add(Pair.of(key, subtype.fromConfig(value)));
            }

            return model;
        }

        // Load from list. In YAML format, you can do lists of anything, including config sections for instance
        if (object instanceof List) {
            Validate.isTrue(ymlListFormat, "Expecting a list");
            ArrayModel<C> model = new ArrayModel<>();

            int counter = 0;
            for (Object element : (List<?>) object)
                model.getKeyedModels().add(Pair.of(String.valueOf(counter++), subtype.fromConfig(element)));

            return model;
        }

        // Wrong format
        throw new IllegalArgumentException("Expected either a config section or list, got " + object.getClass().getSimpleName());
    }

    @Override
    public Object inputToConfig(@NotNull String playerInput) {
        // TODO make it possible to input this
        throw new RuntimeException("Cannot directly input arrays");
    }

    @NotNull
    @Override
    public ArrayComponent<C> fromJson(@NotNull JsonElement json) {
        ArrayComponent<C> arr = new ArrayComponent<>();

        for (JsonElement el : json.getAsJsonArray())
            arr.asList().add(subtype.fromJson(el));

        return arr;
    }

    @Override
    public JsonElement toJson(@NotNull ArrayComponent<C> component) {
        if (component.asList().isEmpty()) return null;

        JsonArray array = new JsonArray();

        for (C comp : component.asList()) {
            JsonElement subelement = subtype.toJson(comp);
            if (subelement != null) array.add(subelement);
        }

        return array;
    }

    @Override
    public ArrayComponent<C> randomize(ArrayModel<C> model, MMOItemBuilder builder) {
        return model.randomize(this, builder);
    }

    @Override
    public ArrayComponent<C> generateEmptyComponent() {
        return new ArrayComponent<>();
    }

    //region Merging

    @Override
    public void mergeComponents(@NotNull ArrayComponent<C> base, @NotNull ArrayComponent<C> extra) {
        base.mergeWith(mergeMethod, extra);
    }

    public static enum MergeMethod {

        /**
         * Base list is replaced by the new one.
         */
        REPLACE,

        /**
         * Default merge method. Both lists are append
         */
        APPEND,
    }

    //endregion

    //region Build

    @NotNull
    public static <M extends Model<C>, T extends ComponentType<M, C>, C extends StatComponent> ArrayComponentType<C>.Builder arrayOf(T of) {
        return new ArrayComponentType<C>().new Builder().of(of);
    }

    public class Builder extends ComponentType<ArrayModel<C>, ArrayComponent<C>>.Builder {
        Builder() {
        }

        public <M extends Model<C>> Builder of(@NotNull ComponentType<M, C> subtype) {
            ArrayComponentType.this.subtype = subtype;
            if (subtype.isTerminal()) { // Default properties
                ymlListFormat = true;
                fullUiDisplay = true;
            }
            return this;
        }

        public Builder mergeMethod(@NotNull MergeMethod mergeMethod) {
            Validate.notNull(mergeMethod, "Merge method cannot be null");

            ArrayComponentType.this.mergeMethod = mergeMethod;
            return this;
        }

        public Builder validateConfigKeys(Predicate<String> keyValidator) {
            ArrayComponentType.this.keyValidator = keyValidator;
            return this;
        }

        public Builder fullUiDisplay(boolean val) {
            ArrayComponentType.this.fullUiDisplay = val;
            return this;
        }

        public Builder uiFormat(@Nullable String listCountFormat, @Nullable String listElementPrefix, @Nullable String emptyList) {
            if (listCountFormat != null) ArrayComponentType.this.listCountFormat = listCountFormat;
            if (listElementPrefix != null) ArrayComponentType.this.listElementPrefix = listElementPrefix;
            if (emptyList != null) ArrayComponentType.this.emptyList = emptyList;
            //if (listHeader != null) ArrayComponentType.this.listHeader = listHeader;
            return this;
        }

        public ArrayComponentType<C> build() {
            Validate.notNull(subtype, "Subtype cannot be null");

            // Better action lore tags
            if (actionLoreTags.equals(DEFAULT_ACTION_LORE_TAGS) && subtype.isInputable()) {
                actionLoreTags("Left click to edit.", "Shift-left click to input one value.", "Right click to remove.", "Shift-right click to remove the last value.");
            }

            return (ArrayComponentType<C>) super.build();
        }
    }

    //endregion
}
