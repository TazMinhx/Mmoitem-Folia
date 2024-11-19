package net.Indyuce.mmoitems.stat.component.type;

import io.lumine.mythic.lib.gson.JsonElement;
import net.Indyuce.mmoitems.stat.component.LoreWrapper;
import net.Indyuce.mmoitems.stat.component.StatComponent;
import net.Indyuce.mmoitems.stat.component.model.Model;
import net.Indyuce.mmoitems.util.MMOUtils;
import net.Indyuce.mmoitems.util.Pair;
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

    private Function<M, ItemStack> icon;
    private Function<M, String> name;
    private Function<M, List<String>> description;

    /**
     * A template option which saves no data inside the item but only
     * uses components to store information about the template, like
     * crafting recipes, browser indices...
     */
    private boolean templateOption;

    private List<String> actionLoreTags = Arrays.asList("Left click to change this value.", "Right click to reset this value.");

    public boolean isTerminal() {
        return terminal;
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

    /*
    public void flatten(@NotNull List<Pair<ComponentType<?>, StatComponent>> list, @Nullable S statComponent) {
        Validate.isTrue(terminal, "Basic impl for terminal components");
        list.add(Pair.of(this, statComponent));
    }
     */

    // TODO adapt to arrays
    @NotNull
    public List<Pair<String, ComponentType<?, ?>>> getChildrenTypes() {
        throw new RuntimeException("Not supported");
    }

    // TODO adapt to arrays
    public ComponentType<?, ?> getChildType(String key) {
        throw new RuntimeException("Not supported");
    }

    public static final String NO_VALUE = ChatColor.RED + "---";
    public static final String CURRENT_VALUE = "Current Value: ";

    public void editionUiDisplay(LoreWrapper lore, @Nullable M model) {

        // Display nothing
        if (model == null) {
            lore.addLine(CURRENT_VALUE + NO_VALUE);
            return;
        }

        // Error handling
        List<String> disp;
        try {
            disp = editionUiFormat(model);
        } catch (Exception exception) {
            lore.addLine(CURRENT_VALUE + NO_VALUE);
            // TODO improve error handling lore.addLine(ChatColor.RED + "Error: " + exception.getMessage());
            return;
        }

        // Display it
        if (disp.size() == 1) lore.addLine("Current Value: " + ChatColor.GREEN + disp.getFirst());
        else {
            lore.addLine("Current Value:");
            lore.addLines(disp);
        }
    }

    // TODO remove overhead of using intermediate List<String>
    @NotNull
    public abstract List<String> editionUiFormat(M model);

    public abstract M fromConfig(@NotNull Object object);

    /**
     * @param playerInput Player chat or anvil input
     * @return Object wrote in the configuration section, or null if
     *         the (key, value) pair should be removed from the config.
     */
    @Nullable
    public abstract Object fromInput(@NotNull String playerInput);

    public abstract C fromJson(@NotNull JsonElement json);

    public class Builder {
        public Builder setTerminal(boolean terminal) {
            ComponentType.this.terminal = terminal;
            return this;
        }

        public Builder setIcon(@NotNull Material material) {
            return setIcon(ignored -> new ItemStack(material));
        }

        public Builder setIcon(@NotNull ItemStack icon) {
            return setIcon(ignored -> icon);
        }

        public Builder setIcon(@NotNull Function<M, ItemStack> material) {
            ComponentType.this.icon = material;
            return this;
        }

        public Builder setActionLoreTags(@NotNull String... tags) {
            ComponentType.this.actionLoreTags = Arrays.asList(tags);
            return this;
        }

        public Builder setActionLoreTagHint(@NotNull String hint) {
            return setActionLoreTags("Left click to edit this " + hint + ".", "Right click to remove this " + hint + ".");
        }

        public Builder setName(@NotNull String name) {
            return setName(ignored -> name);
        }

        public Builder setName(@NotNull Function<M, String> name) {
            ComponentType.this.name = name;
            return this;
        }

        public Builder setLore(@NotNull String... lore) {
            return setLore(Arrays.asList(lore));
        }

        public Builder setLore(@NotNull List<String> lore) {
            return setLore(ignored -> lore);
        }

        public Builder setLore(@NotNull Function<M, List<String>> lore) {
            ComponentType.this.description = lore;
            return this;
        }

        public Builder templateOption() {
            ComponentType.this.templateOption = true;
            return this;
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

        public Builder trimLore(@NotNull String lore) {
            return setLore(MMOUtils.trimString(40, lore));
        }

        /**
         * Should return an exception if one of the fields is not correct
         *
         * @return Built component type
         */
        public ComponentType<M, C> build() {
            Validate.notNull(icon, "Icon cannot be null");
            Validate.notNull(name, "Name cannot be null");
            return ComponentType.this;
        }
    }
}
