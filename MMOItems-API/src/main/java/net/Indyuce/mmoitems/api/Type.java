package net.Indyuce.mmoitems.api;

import io.lumine.mythic.lib.MythicLib;
import io.lumine.mythic.lib.UtilityMethods;
import io.lumine.mythic.lib.api.item.NBTItem;
import io.lumine.mythic.lib.player.cooldown.CooldownObject;
import io.lumine.mythic.lib.player.modifier.ModifierSource;
import io.lumine.mythic.lib.skill.handler.SkillHandler;
import io.lumine.mythic.lib.util.PostLoadAction;
import io.lumine.mythic.lib.util.PreloadedObject;
import io.lumine.mythic.lib.util.annotation.BackwardsCompatibility;
import net.Indyuce.mmoitems.MMOItems;
import net.Indyuce.mmoitems.api.interaction.*;
import net.Indyuce.mmoitems.api.interaction.weapon.Weapon;
import net.Indyuce.mmoitems.api.interaction.weapon.untargeted.Lute;
import net.Indyuce.mmoitems.api.interaction.weapon.untargeted.Musket;
import net.Indyuce.mmoitems.api.item.util.identify.UnidentifiedItem;
import net.Indyuce.mmoitems.api.player.PlayerData;
import net.Indyuce.mmoitems.manager.TypeManager;
import net.Indyuce.mmoitems.stat.type.ItemStat;
import net.Indyuce.mmoitems.util.MMOUtils;
import org.apache.commons.lang.Validate;
import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;

import javax.annotation.Nullable;
import java.util.*;
import java.util.function.BiFunction;
import java.util.stream.Collectors;

public class Type implements CooldownObject, PreloadedObject {
    private static Map<String, BiFunction<PlayerData, NBTItem, UseItem>> HARDCODED_INTERACTION_PROVIDERS = new HashMap<>();

    static {
        HARDCODED_INTERACTION_PROVIDERS.put("MUSKET", Musket::new);
        HARDCODED_INTERACTION_PROVIDERS.put("LUTE", Lute::new);
        HARDCODED_INTERACTION_PROVIDERS.put("TOOL", Tool::new);
        HARDCODED_INTERACTION_PROVIDERS.put("CONSUMABLE", Consumable::new);
        HARDCODED_INTERACTION_PROVIDERS.put("GEM_STONE", GemStone::new);
        HARDCODED_INTERACTION_PROVIDERS.put("SKIN", ItemSkin::new);
    }

    private final String id;
    private final BiFunction<PlayerData, NBTItem, UseItem> interactionProvider;
    private final String name;
    private final ModifierSource modifierSource;
    private final String attackCooldownKey;
    private final UnidentifiedItem unidentifiedTemplate;
    private final boolean meleeAttacks, hideInGame;

    @Nullable
    private final String loreFormat;

    /**
     * Used to display the item in the item explorer and in the item recipes
     * list in the advanced workbench. can also be edited using the config
     * files.
     */
    private final ItemStack item;

    /**
     * The parent item type determines:
     * - the item options compatible with this new item type
     * - if this item type is a weapon or not
     * - types of modifiers an item of this type would give
     * - the lore format
     */
    private final Type parent;

    private SkillHandler<?> onLeftClick, onRightClick, onAttack, onEntityInteract;

    /**
     * Cached list of stats which can be applied onto an item with this type
     */
    private List<ItemStat<?>> statCache;

    private final PostLoadAction postLoadAction = new PostLoadAction(config -> {

        // Load action scripts
        onLeftClick = config.contains("on-left-click") ? MythicLib.plugin.getSkills().loadSkillHandler(config.get("on-left-click")) : null;
        onRightClick = config.contains("on-right-click") ? MythicLib.plugin.getSkills().loadSkillHandler(config.get("on-right-click")) : null;
        onAttack = config.contains("on-attack") ? MythicLib.plugin.getSkills().loadSkillHandler(config.get("on-attack")) : null;
        onEntityInteract = config.contains("on-entity-interact") ? MythicLib.plugin.getSkills().loadSkillHandler(config.get("on-entity-interact")) : null;
    });

    /**
     * Load type from a configuration file
     */
    public Type(@NotNull TypeManager manager, @NotNull ConfigurationSection config) {
        id = UtilityMethods.enumName(config.getName());

        name = config.getString("name");
        item = MMOUtils.readIcon(config.getString("display", Material.STONE.toString()));
        unidentifiedTemplate = new UnidentifiedItem(config.getConfigurationSection("unident-item"));
        attackCooldownKey = config.getString("attack-cooldown-key", "default");
        meleeAttacks = !config.getBoolean("disable-melee-attacks");
        hideInGame = config.getBoolean("hide-in-game");

        // Find parent
        if (config.contains("parent")) {
            String parentFormat = UtilityMethods.enumName(config.getString("parent"));
            parent = manager.getOrThrow(parentFormat);
            Validate.notNull(parent, "Could not find parent item type '" + parentFormat + "'");
        } else parent = null;

        // Other options
        loreFormat = config.getString("LoreFormat", parent != null ? parent.loreFormat : null);
        unidentifiedTemplate.update(config.contains("unident-item") ? config.getConfigurationSection("unident-item") : MMOItems.plugin.getConfig().getConfigurationSection("default_unidentified_item_template"));

        // Modifier source
        if (config.contains("modifier-source"))
            modifierSource = ModifierSource.valueOf(UtilityMethods.enumName(config.getString("modifier-source")));
        else if (parent != null) modifierSource = parent.modifierSource;
        else throw new RuntimeException("No modifier source provided");

        // Interaction provider
        BiFunction<PlayerData, NBTItem, UseItem> hardcodedFound = HARDCODED_INTERACTION_PROVIDERS.get(id);
        if (hardcodedFound != null) interactionProvider = hardcodedFound;
        else if (parent != null) interactionProvider = parent.interactionProvider;
        else interactionProvider = modifierSource.isWeapon() ? Weapon::new : UseItem::new;
    }

    @NotNull
    @Override
    public PostLoadAction getPostLoadAction() {
        return postLoadAction;
    }

    public boolean isDisplayed() {
        return !hideInGame;
    }

    @NotNull
    public UseItem toUseItem(@NotNull Player player, @NotNull NBTItem item) {
        return toUseItem(PlayerData.get(player), item);
    }

    @NotNull
    public UseItem toUseItem(@NotNull PlayerData playerData, @NotNull NBTItem item) {
        return interactionProvider.apply(playerData, item);
    }

    /**
     * Example <code>OFF_CATALYST</code>
     *
     * @return Internal name in uppercase and no spaces.
     */
    public String getId() {
        return id;
    }

    public boolean isWeapon() {
        return modifierSource.isWeapon();
    }

    public boolean hasMeleeAttacks() {
        return meleeAttacks;
    }

    public String getName() {
        return name;
    }

    @NotNull
    public ModifierSource getModifierSource() {
        return modifierSource;
    }

    public ItemStack getItem() {
        return item.clone();
    }

    @Nullable
    public SkillHandler<?> onLeftClick() {
        return onLeftClick;
    }

    @Override
    public String getCooldownPath() {
        return "mmoitems_weapons:" + attackCooldownKey;
    }

    @Nullable
    public SkillHandler<?> onRightClick() {
        return onRightClick;
    }

    @Nullable
    public SkillHandler<?> onAttack() {
        return onAttack;
    }

    @Nullable
    public SkillHandler<?> onEntityInteract() {
        return onEntityInteract;
    }

    /**
     * @return Does it display as four rows in /mmoitems browse?
     */
    public boolean isFourGUIMode() {
        return getSupertype().modifierSource == ModifierSource.ARMOR;
    }

    /**
     * @return Default lore format used by this Type
     */
    @Nullable
    public String getLoreFormat() {
        return loreFormat;
    }

    /**
     * @return The highest parent of this type, or itself, if it has no parent.
     */
    @NotNull
    public Type getSupertype() {
        Type parentMost = this;
        while (parentMost.parent != null) parentMost = parentMost.parent;
        return parentMost;
    }

    /**
     * @return Either if the two types are the same,
     *         or if this type is a subtype of the given type.
     */
    public boolean corresponds(@NotNull Type type) {
        return getSupertype().equals(type);
    }

    /**
     * @return Either if the two types are the same,
     *         or if this type is a subtype of the given type.
     */
    public boolean corresponds(@NotNull String key) {
        return getSupertype().getId().equals(key);
    }

    /**
     * @return The collection of all stats which can be applied onto this
     *         specific item type. This list is precomputed when types are
     *         loaded and is a notable performance improvement.
     */
    public List<ItemStat<?>> getAvailableStats() {
        return statCache;
    }

    public void recomputeCompatibleStats() {
        statCache = MMOItems.plugin.getStats().getAll().stream().filter(stat -> stat.isCompatible(this)).collect(Collectors.toList());
    }

    /**
     * @return Finds the /item config file corresponding to the item type and
     *         loads it
     */
    public ConfigFile getConfigFile() {
        return new ConfigFile("/item", getId().toLowerCase());
    }

    public UnidentifiedItem getUnidentifiedTemplate() {
        return unidentifiedTemplate;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Type type = (Type) o;
        return id.equals(type.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return "Type{" + "id='" + id + '\'' + '}';
    }

    /**
     * Reads an ItemStack in hopes for finding its MMOItem Type.
     *
     * @param item The item to retrieve the type from
     * @return The type of the item, if it has a type.
     */
    @Nullable
    public static Type get(@Nullable ItemStack item) {
        if (item == null) {
            return null;
        }
        return get(NBTItem.get(item).getType());
    }

    /**
     * Used in command executors and completions for easier manipulation
     *
     * @param id The type id
     * @return The type or null if it couldn't be found
     */
    @Nullable
    public static Type get(@Nullable String id) {
        return id == null ? null : MMOItems.plugin.getTypes().get(UtilityMethods.enumName(id));
    }

    @Nullable
    public static Type get(@NotNull NBTItem item) {
        return get(item.getType());
    }

    /**
     * Used in command executors and completions for easier manipulation
     *
     * @param id The type id
     * @return If a registered type with this ID could be found
     */
    public static boolean isValid(@Nullable String id) {
        return id != null && MMOItems.plugin.getTypes().has(id.toUpperCase().replace("-", "_").replace(" ", "_"));
    }

    //region Deprecated API

    /**
     * @param stat The stat to check
     * @return If the stat can be handled by this type of item
     * @deprecated Use ItemStat.isCompatible(Type) instead
     */
    @Deprecated
    public boolean canHave(ItemStat stat) {
        return stat.isCompatible(this);
    }

    /**
     * @deprecated Use {@link #getSupertype()}
     */
    @Deprecated
    public boolean isSubtype() {
        return parent != null;
    }

    /**
     * @deprecated Use {@link #getSupertype()}
     */
    @Deprecated
    public Type getParent() {
        return parent;
    }

    /**
     * @deprecated Type is no longer an enum so that external plugins
     *         can register their own types. Use getId() instead
     */
    @Deprecated
    public String name() {
        return getId();
    }

    @BackwardsCompatibility(version = "7.0")
    public Collection<Type> LEGACY_TYPES = Arrays.asList(


    );

    //endregion
}
