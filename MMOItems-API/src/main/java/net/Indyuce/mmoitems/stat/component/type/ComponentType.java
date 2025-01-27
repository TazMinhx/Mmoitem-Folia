package net.Indyuce.mmoitems.stat.component.type;

import io.lumine.mythic.lib.gson.JsonElement;
import net.Indyuce.mmoitems.api.item.build.MMOItemBuilder;
import net.Indyuce.mmoitems.stat.annotation.TerminalComponentException;
import net.Indyuce.mmoitems.stat.component.LoreWrapper;
import net.Indyuce.mmoitems.stat.component.StatComponent;
import net.Indyuce.mmoitems.stat.component.model.Model;
import net.Indyuce.mmoitems.util.MMOUtils;
import org.apache.commons.lang.Validate;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Arrays;
import java.util.List;
import java.util.function.Function;

public abstract class ComponentType<M extends Model<C>, C extends StatComponent> {

    /**
     * A terminal component type is the type for a component
     * which holds a terminal value like a string, integer,
     * double, boolean, or even custom object types like abilities,
     * ...
     * <p>
     * Such terminal components can be directly edited by the player
     * by clicking on that component in the editor UI. No further sub-UI
     * can be opened to access its subcomponents.
     */
    private boolean terminal;

    /**
     * Internal stats can be used to store specific item data and cannot be
     * edited in the item edition GUI since they only exist once the item is
     * physically generated.
     * <p>
     * Internal stats have been generalized to components as some subcomponents
     * of object-component-based stats are not editable in the UI. Some examples:
     * - the 'gemstones' array part of the 'Gem Sockets' stats
     * - the 'level' integer part of the Upgrade stat
     *
     * @see net.Indyuce.mmoitems.stat.UpgradeStat
     * @see net.Indyuce.mmoitems.stat.GemSockets
     */
    private boolean internal;

    private boolean flattened;

    private boolean inputable;

    private Function<M, ItemStack> icon;
    private Function<M, String> name;
    private Function<M, List<String>> description;

    protected List<String> actionLoreTags = DEFAULT_ACTION_LORE_TAGS;

    protected static final List<String> DEFAULT_ACTION_LORE_TAGS = Arrays.asList("Left click to change this value.", "Right click to reset this value.");

    public boolean isTerminal() {
        return terminal;
    }

    public boolean isInputable() {
        return inputable;
    }

    @NotNull
    public ItemStack provideIcon(@Nullable M model) {
        return icon.apply(model);
    }

    public String provideName(@Nullable M model) {
        return name.apply(model);
    }

    @Nullable
    public List<String> provideDescription(@Nullable M model) {
        return description == null ? null : description.apply(model);
    }

    public List<String> getActionLoreTags() {
        return actionLoreTags;
    }

    public boolean isInternal() {
        return internal;
    }

    public boolean isFlattened() {
        return flattened;
    }

    /*
    public void flatten(@NotNull List<Pair<ComponentType<?>, StatComponent>> list, @Nullable S statComponent) {
        Validate.isTrue(terminal, "Basic impl for terminal components");
        list.add(Pair.of(this, statComponent));
    }
     */

    public static final String NO_VALUE = ChatColor.RED + "---";
    public static final String CURRENT_VALUE = "Current Value: ";

    public void editionUiDisplay(LoreWrapper lore, @Nullable M model) {

        // Display nothing
        if (model == null) {
            lore.append("");
            lore.append(CURRENT_VALUE + NO_VALUE);
            return;
        }

        // Error handling
        try {
            lore.append("");
            lore.buffer(CURRENT_VALUE);
            displayInEditor(lore, model);
            lore.clearBuffer();
        } catch (Exception exception) {
            lore.clearBuffer();
            lore.append(ChatColor.RED + "!! ERROR !!");
            // TODO improve error handling lore.addLine(ChatColor.RED + "Error: " + exception.getMessage());
        }
    }

    public abstract void displayInEditor(LoreWrapper lore, M model);

    /**
     * TODO define Nullable or NotNull as return type annotation???
     *
     * @param object Object read from a YAML config
     * @return Model to be saved in the item template
     */
    public abstract M fromConfig(@NotNull Object object);

    /**
     * @param playerInput Player chat or anvil input
     * @return Object wrote in the configuration section, or null if
     *         the (key, value) pair should be removed from the config.
     */
    @Nullable
    public abstract Object inputToConfig(@NotNull String playerInput);

    /**
     * @param json Json object containing all info of a component
     * @return The read component
     * @see #toJson(StatComponent)
     */
    @NotNull
    public abstract C fromJson(@NotNull JsonElement json);

    /**
     * @param component Component to JSON-ify
     * @return Component in JSON format, ready to be saved inside a NBT tag
     *         or a stat history.
     * @see #fromJson(JsonElement)
     */
    @Nullable
    public abstract JsonElement toJson(@NotNull C component);

    /*
    /**
     * The use of an interface to cover tag containers (either an item NBT
     * directly, or just a list of tags in case of stat histories) makes it
     * possible to not use intermediates lists (perf improvement).
     * <p>
     * If null, no tag should be applied
     *
    @Deprecated
    @Nullable
    public abstract Object nbtTagObject(@NotNull C component);
    */

    public abstract C generateEmptyComponent();

    // TODO define if this could or should never return a null value.
    public abstract C randomize(M model, MMOItemBuilder builder);

    // TODO adapt it to Maps. or simply remove it and have it a detail of the ItemEdition UI
    @NotNull
    public ComponentType<?, ?> getChildType(String key) {
        throw new TerminalComponentException(this);
    }

    /**
     * Merges two components.
     *
     * @param base  Target component which should contain the result of the
     *              merge of the two components by the end of the method call.
     * @param extra Not modified component, to be appended to the first component.
     */
    public abstract void mergeComponents(@NotNull C base, @NotNull C extra);

    public class Builder {
        private static final int LORE_LINE_WIDTH = 30;

        public Builder terminal(boolean terminal) {
            if (terminal) {
                ComponentType.this.terminal = true;
                ComponentType.this.inputable = true;
            }
            return this;
        }

        public Builder internal(boolean internal) {
            ComponentType.this.internal = internal;
            return this;
        }

        public Builder flattened(boolean flattened) {
            ComponentType.this.flattened = flattened;
            return this;
        }

        public Builder inputable(boolean inputable) {
            ComponentType.this.inputable = inputable;
            return this;
        }

        public Builder icon(@NotNull Material material) {
            return icon(ignored -> new ItemStack(material));
        }

        public Builder icon(@NotNull ItemStack icon) {
            return icon(ignored -> icon);
        }

        public Builder icon(@NotNull Function<M, ItemStack> material) {
            ComponentType.this.icon = material;
            return this;
        }

        public Builder actionLoreTags(@NotNull String... tags) {
            ComponentType.this.actionLoreTags = Arrays.asList(tags);
            return this;
        }

        public Builder actionLoreTagHint(@NotNull String hint) {
            return actionLoreTags("Left click to edit this " + hint + ".", "Right click to remove this " + hint + ".");
        }

        public Builder name(@NotNull String name) {
            return name(ignored -> name);
        }

        public Builder name(@NotNull Function<M, String> name) {
            ComponentType.this.name = name;
            return this;
        }

        public Builder description(@NotNull List<String> lore) {
            return description(ignored -> lore);
        }

        public Builder description(@NotNull Function<M, List<String>> loreSupplier) {
            ComponentType.this.description = loreSupplier;
            return this;
        }

        public Builder trimdesc(@NotNull String lore) {
            return description(MMOUtils.trimString(LORE_LINE_WIDTH, lore));
        }

        public Builder trimdesc(@NotNull Function<M, String> loreSupplier) {
            return description(obj -> MMOUtils.trimString(LORE_LINE_WIDTH, loreSupplier.apply(obj)));
        }

        /*
        public Builder fromConfig(@NotNull ConfigurationSection config) {
            setName(config.getString("name", "{no_stat_name}"));

            Object lore = config.get("lore");
            if (lore == null) setLore(Collections.singletonList("{no_stat_description}"));
            else if (lore instanceof String) trimLore(lore.toString());
            else if (lore instanceof List) setLore((List<String>) lore);

            setIcon(MMOUtils.readIcon(config.getString("icon")));

            // TODO

            return this;
        }
        */

        /**
         * Should return an exception if one of the fields is not correct
         *
         * @return Built component type
         */
        public ComponentType<M, C> build() {
            if (icon == null) icon = model -> new ItemStack(Material.BARRIER);
            if (name == null) name = model -> ComponentType.this.getClass().getSimpleName().replace("Type", "");
            // Validate.notNull(icon, "Icon cannot be null");
            // Validate.notNull(name, "Name cannot be null");

            if (terminal) Validate.isTrue(inputable, "Terminal components must be inputable");
            // validate [icon,name != null] as long as its EXPLORABLE? define what that means

            return ComponentType.this;
        }
    }
}
