package net.Indyuce.mmoitems.stat.type;

import io.lumine.mythic.lib.MythicLib;
import io.lumine.mythic.lib.api.item.ItemTag;
import io.lumine.mythic.lib.gson.JsonElement;
import io.lumine.mythic.lib.gson.JsonParser;
import io.lumine.mythic.lib.util.annotation.BackwardsCompatibility;
import net.Indyuce.mmoitems.MMOItems;
import net.Indyuce.mmoitems.api.Type;
import net.Indyuce.mmoitems.api.item.build.ItemStackBuilder;
import net.Indyuce.mmoitems.api.item.mmoitem.ReadMMOItem;
import net.Indyuce.mmoitems.api.item.template.MMOItemTemplate;
import net.Indyuce.mmoitems.stat.annotation.VersionDependant;
import net.Indyuce.mmoitems.stat.category.StatCategory;
import net.Indyuce.mmoitems.stat.component.StatComponent;
import net.Indyuce.mmoitems.stat.component.builtin.ArrayComponent;
import net.Indyuce.mmoitems.stat.component.builtin.StringComponent;
import net.Indyuce.mmoitems.stat.component.model.Model;
import net.Indyuce.mmoitems.stat.component.type.ComponentType;
import net.Indyuce.mmoitems.stat.data.random.RandomStatData;
import net.Indyuce.mmoitems.stat.data.type.StatData;
import net.Indyuce.mmoitems.stat.yaml.SyntaxAdapter;
import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;

public abstract class ItemStat<C extends StatComponent> {
    private final String id, languagePath, nbtPath;

    private ComponentType<?, StatComponent> componentType;

    @Nullable
    private List<String> compatibleTypes = new ArrayList<>();

    @Nullable
    private List<Material> compatibleMaterials = new ArrayList<>();

    @NotNull
    private String[] aliases = {};

    /**
     * Toggled on by default as most stats do save something in the item NBT.
     * Some stats like Shield Pattern, vanilla durability... do not save
     * anything as they are based on a vanilla item data.
     * <p>
     * However, that does not mean they have no corresponding JSON formatting.
     * MMOItems still needs to keep the history of these stats. No NBT cache tag
     * is formed, but stat history still keeps track of it.
     */
    private boolean itemMetaSaved = true;

    /**
     * @see #readTranslationFile(ConfigurationSection)
     */
    private String legacyLanguagePath;

    /**
     * Toggle this off to prevent this stat from displaying inside the item lore.
     */
    private boolean displayInLore = true;

    /**
     * The stat can be enabled or not, depending on the server version to
     * prevent from displaying useless editable stats in the edition menu.
     */
    private boolean enabled = true;

    private StatCategory category;

    public ItemStat(@NotNull String id) {
        this.id = id;

        this.languagePath = id.toLowerCase().replace("_", "-");
        this.nbtPath = "MMOITEMS_" + id;
    }

    /**
     * Initializes an item stat
     *
     * @param id        The item stat ID, used internally. Also determines the
     *                  lower case path for config files
     * @param material  The material used to display the stat in the item edition GUI
     * @param name      The stat name which has a translation in the language files
     * @param lore      The stat description used in the edition GUI
     * @param types     Compatible types. See {@link #isCompatible(Type)}
     * @param materials Materials compatible with the item stat (e.g Shield Pattern), any if empty
     */
    @Deprecated
    public ItemStat(@NotNull String id, @NotNull Material material, @NotNull String name, @Nullable String[] lore, @Nullable String[] types, @Nullable Material... materials) {
        this.id = id;
        if (types != null) this.compatibleTypes = Arrays.asList(types);
        if (materials != null) setCompatibleMaterials(materials);

        this.languagePath = id.toLowerCase().replace("_", "-");
        this.nbtPath = "MMOITEMS_" + id;

        // Version dependency
        if (getClass().isAnnotationPresent(VersionDependant.class)) {
            final VersionDependant implVersion = getClass().getAnnotation(VersionDependant.class);
            if (MythicLib.plugin.getVersion().isUnder(implVersion.version())) disable();
        }
    }

    public ItemStat(@NotNull String id, @Nullable String[] types) {
        this.id = id;
        this.compatibleTypes = types == null ? new ArrayList<>() : Arrays.asList(types);
        this.languagePath = id.toLowerCase().replace("_", "-");
        this.nbtPath = "MMOITEMS_" + id;

        // Version dependency
        if (getClass().isAnnotationPresent(VersionDependant.class)) {
            final VersionDependant implVersion = getClass().getAnnotation(VersionDependant.class);
            if (MythicLib.plugin.getVersion().isUnder(implVersion.version())) disable();
        }
    }

    public boolean isInternal() {
        return getComponentType().isInternal();
    }

    public void setDisplayInLore(boolean displayInLore) {
        this.displayInLore = displayInLore;
    }

    public boolean displaysInLore() {
        return displayInLore;
    }

    public void setComponentType(ComponentType componentType) {
        this.componentType = (ComponentType<?, StatComponent>) componentType;

        // Validate.isTrue(componentType.getKey().equals(getId()), "Stat ID and component key do not match");
    }

    @BackwardsCompatibility(version = "unspecified")
    public void setLegacyLanguagePath(@Nullable String legacyLanguagePath) {
        this.legacyLanguagePath = legacyLanguagePath;
    }

    public ComponentType getComponentType() {
        return componentType;
    }

    @NotNull
    public ItemStat<C> setCompatibleMaterials(@NotNull Material... compatibleMaterials) {
        return setCompatibleMaterials(Arrays.asList(compatibleMaterials));
    }

    @NotNull
    public ItemStat<C> setCompatibleMaterials(@Nullable List<Material> compatibleMaterials) {
        this.compatibleMaterials = compatibleMaterials;
        return this;
    }

    public void registerAlternateYAMLSyntax(@NotNull SyntaxAdapter adapter) {
        MMOItems.plugin.getStats().registerYAMLSyntaxAdapter(adapter);
    }

    /**
     * When random stat data is being read from a config file
     *
     * @param object Could be a config section, a string, a string list, etc.
     * @return Random stat data read from config, or throws an IAE
     */
    public RandomStatData<?> whenInitialized(Object object) {
        throw new RuntimeException("implemented via component types");
    }

    /**
     * Called when applying a stat onto an mmoitem builder instance. Applies
     * item tags, adds required lines to the item lore, etc.
     *
     * @param item MMOItem builder which must be completed
     * @param data Stat data being applied
     */
    public void whenApplied(@NotNull ItemStackBuilder item, @NotNull StatData data) {
        throw new RuntimeException("implemented via component types");
    }

    /**
     * Usually called within <code>whenApplied</code>, this generates the
     * actual NBT tag that will be written onto the item. Reverses
     * <code>fromAppliedNBT()</code> actually.
     * <p></p>
     * Note that only the following types are supported:
     * <p><b>+ </b> Number
     * </p><b>+ </b> String
     * <p><b>+ </b> Boolean
     * </p><b>+ </b> List of any of these
     *
     * @author gunging
     */
    @NotNull
    public ArrayList<ItemTag> getAppliedNBT(@NotNull StatData data) {
        throw new RuntimeException("todo finish impl via stat components");
    }

    /**
     * Called when stat data is read from an ItemStack in a player inventory
     *
     * @param mmoitem NBTItem being read and transformed into a MMOItem instance
     */
    public void whenLoaded(@NotNull ReadMMOItem mmoitem) {
        throw new RuntimeException("todo finish impl via stat components");
    }

    /**
     * Usually called within <code>whenLoaded</code>, this generates the
     * actual Stat Data from the NBT stored within the item. Reverses
     * <code>getAppliedNBT()</code> actually.
     * <p></p>
     * Shall return null if the tags passed don't provide enough
     * information to generate a usable StatData.
     *
     * @author gunging
     */
    @Nullable
    public StatData getLoadedNBT(@NotNull ArrayList<ItemTag> storedTags) {
        throw new RuntimeException("todo finish impl via stat components");
    }

    /**
     * Directly load data from a live generated MMOItem. This is used when
     * selectively loading one stat without loading the others.
     * <p>
     * When modifying an item, for now we need to load all stat data. This is only
     * used when READING stat data from an item.
     */
    @Nullable
    public abstract C read(ReadMMOItem mmoitem);

    /**
     * Directly writes data to a live generated MMOItem. This is used both when
     * TODO finish description after understanding when this is even used
     * <p>
     * TODO check all implementations and maybe create a function #isEmpty() for components first for readability?
     *
     * @param builder   Item being built
     * @param component Component to be applied onto the item
     */
    public abstract void write(ItemStackBuilder builder, @NotNull C component);

    // TODO allow to load from a nbttag directly to allow for better complexity when loading an entire item.

    /**
     * Not used in every stat
     * TODO remove it from useless classes
     * TODO honestly it's ok
     */
    protected String generalStatFormat;

    public void readTranslationFile(@NotNull ConfigurationSection translationFile) {
        String path = getPath();
        Object obj = translationFile.get(path);
        if (obj == null && legacyLanguagePath != null) obj = translationFile.get(legacyLanguagePath);
        generalStatFormat = obj == null ? "<TranslationNotFound:" + path + ">" : String.valueOf(obj);
    }

    public String getGeneralStatFormat() {
        return generalStatFormat;
    }

    @Nullable
    public StatCategory getCategory() {
        return category;
    }

    @NotNull
    public ItemStat<C> setCategory(@Nullable StatCategory category) {
        this.category = category;
        return this;
    }

    public void setItemMetaSaved(boolean itemMetaSaved) {
        this.itemMetaSaved = itemMetaSaved;
    }

    @NotNull
    public String getName() {
        return componentType.provideName(null);
    }

    /**
     * The internal name of this ItemStat.
     * <p></p>
     * Example, from attack damage: <b>ATTACK_DAMAGE</b>
     */
    @NotNull
    public String getId() {
        return id;
    }

    /**
     * Mainly for backwards compatibility. Aliases are basically
     * other string identifiers that point to the same item stat.
     * Useful when changing stat keys inside the item configs.
     * <p>
     * Aliases have to follow the UPPER_CASE stat identifier format.
     */
    @NotNull
    public String[] getAliases() {
        return aliases;
    }

    /**
     * @see #getAliases()
     */
    public void setAliases(String... aliases) {
        this.aliases = aliases;
    }

    /**
     * @return The stat ID
     * @deprecated Use getId() instead. Type is no longer an util since they can
     *         now be registered from external plugins
     */
    @Deprecated
    @NotNull
    public String name() {
        return id;
    }

    /**
     * @return Path being used to reference this item stat in MMOItems config files. It's the stat path users are familiar with
     */
    @NotNull
    public String getPath() {
        return languagePath;
    }

    /**
     * @return The NBT path used by the stat to save data in an item's NBTTags.
     *         The format is 'MMOITEMS_' followed by the stat name in capital
     *         letters only using _
     */
    @NotNull
    public String getNBTPath() {
        return nbtPath;
    }

    @Deprecated
    public Material getDisplayMaterial() {
        return componentType.provideIcon(null).getType();
    }

    public boolean isEnabled() {
        return enabled;
    }

    @Deprecated
    public String[] getLore() {
        List<String> lore = componentType.provideDescription(null);
        if (lore == null) return new String[0];
        return lore.toArray(new String[0]);
    }

    @NotNull
    public List<String> getCompatibleTypes() {
        return compatibleTypes;
    }

    /**
     * @param type The item type to check
     * @return If a certain item type is compatible with this item stat
     */
    public boolean isCompatible(@NotNull Type type) {

        // By default, compatible with anything
        if (compatibleTypes == null || compatibleTypes.isEmpty()) return true;

        // Blacklist
        final String lower = type.getSupertype().getId().toLowerCase();
        if (compatibleTypes.contains("!" + lower)) return false;

        // Compatible with anything
        if (compatibleTypes.contains("all")) return true;

        // Hard-Coded rules
        if (type.getModifierSource().isWeapon() && compatibleTypes.contains("weapon")) return true;
        if (type.getModifierSource().isEquipment() && compatibleTypes.contains("equipment")) return true;
        if (type.getModifierSource().isHandheld() && compatibleTypes.contains("handheld")) return true;

        // Supertype/parent/root type
        return compatibleTypes.contains(lower);
    }

    public boolean hasValidMaterial(ItemStack item) {
        return compatibleMaterials.isEmpty() || compatibleMaterials.contains(item.getType());
    }

    public void disable() {
        enabled = false;
    }

    /**
     * @deprecated See {@link DoubleStat#formatPath(String, String, boolean, boolean, double, double)}
     */
    @Deprecated
    public String formatNumericStat(double value, String... replace) {
        String format = getGeneralStatFormat().replace("<plus>", value > 0 ? "+" : "");
        for (int j = 0; j < replace.length; j += 2)
            format = format.replace(replace[j], replace[j + 1]);
        return format;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        ItemStat<?> itemStat = (ItemStat<?>) o;
        return id.equals(itemStat.id);
    }


    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Deprecated
    public static String translate(String path) {
        return MMOItems.plugin.getLanguage().getStatFormat(path);
    }

    /**
     * The default value of this ItemStat.
     * <p></p>
     * Must be blank, easiest examples are <code>DoubleStat</code>s which
     * usually return a <code>new DoubleData(0.0)</code>.
     * <p></p>
     * Used when a gem stone is applied onto an item, but this item did
     * not have the stat provided by the gem stone. In this case, the 'original'
     * value of the item will be given by this.
     * <p></p>
     * Also used to know what kind of data to expect, because it may not be super obvious.
     * <p>Take <code>Commands</code> stat that has a data of <code>CommandListData</code>
     * where one may thing it takes a <code>StringListData</code></p>
     *
     * @author gunging
     */
    @NotNull
    public StatData getClearStatData() {
        throw new RuntimeException("not called anymore");
    }

    //region Util Methods for NBT application and reading

    /**
     * @see #writeJsonToNbt(ItemStackBuilder, StatComponent)
     */
    @Nullable
    protected C readJsonFromNbt(ReadMMOItem mmoItem) {
        String format = mmoItem.getNBT().getString(getNBTPath());

        // If null or empty, skip
        if (format == null || format.isEmpty()) return null;

        // Parse and adapt
        return ((ComponentType<?, C>) getComponentType()).fromJson(JsonParser.parseString(format));
    }

    /**
     * @see #readJsonFromNbt(ReadMMOItem)
     */
    protected void writeJsonToNbt(ItemStackBuilder builder, C component) {
        JsonElement jsonized = ((ComponentType<?, C>) getComponentType()).toJson(component);

        // Might sometimes happen to spare some space
        if (jsonized == null) return;

        builder.addItemTag(new ItemTag(getNBTPath(), jsonized.toString()));
    }

    @Nullable
    protected ArrayComponent<StringComponent> readStringSeparatedStringArray(ReadMMOItem mmoItem, String separator) {
        String format = mmoItem.getNBT().getString(getNBTPath());

        // If null or empty, skip
        if (format == null || format.isEmpty()) return null;

        String[] split = format.split(separator);
        ArrayComponent<StringComponent> array = new ArrayComponent<>();
        for (String s : split) array.asList().add(new StringComponent(s));
        return array;
    }

    @Nullable
    protected void writeStringSeparatedStringArray(ItemStackBuilder builder, ArrayComponent<StringComponent> component, String separator) {

        boolean notEmpty = false;
        StringBuilder fullString = new StringBuilder();

        for (StringComponent subcomp : component.asList()) {
            fullString.append(subcomp.getValue());
            if (notEmpty) fullString.append(separator);
            else notEmpty = true;
        }

        builder.addItemTag(new ItemTag(getNBTPath(), fullString.toString()));
    }

    @Deprecated
    protected void previewPlaceholderTodo(ItemStackBuilder builder) {
        builder.getLore().insert(getPath(), String.format("{preview_todo_%s}", getId().toLowerCase()));
    }

    //endregion

    /**
     * @see SyntaxAdapter
     */
    protected static void readModelFromConfig(@NotNull ItemStat<?> stat, @NotNull MMOItemTemplate template, @NotNull Object configObject) {
        Model<?> model = stat.getComponentType().fromConfig(configObject);
        if (model != null) template.getModels().put(stat, model);
    }
}