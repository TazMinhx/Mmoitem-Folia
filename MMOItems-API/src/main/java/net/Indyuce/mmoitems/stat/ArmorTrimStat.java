package net.Indyuce.mmoitems.stat;

import io.lumine.mythic.lib.util.annotation.BackwardsCompatibility;
import net.Indyuce.mmoitems.ItemStats;
import net.Indyuce.mmoitems.api.item.build.ItemStackBuilder;
import net.Indyuce.mmoitems.api.item.mmoitem.ReadMMOItem;
import net.Indyuce.mmoitems.stat.annotation.HasCategory;
import net.Indyuce.mmoitems.stat.annotation.VersionDependant;
import net.Indyuce.mmoitems.stat.component.builtin.ObjectComponent;
import net.Indyuce.mmoitems.stat.component.builtin.ObjectComponentImpl;
import net.Indyuce.mmoitems.stat.component.builtin.StringComponent;
import net.Indyuce.mmoitems.stat.component.model.builtin.ObjectModel;
import net.Indyuce.mmoitems.stat.component.model.builtin.StringModel;
import net.Indyuce.mmoitems.stat.component.type.ComponentType;
import net.Indyuce.mmoitems.stat.component.type.builtin.ObjectComponentType;
import net.Indyuce.mmoitems.stat.component.type.builtin.StringComponentType;
import net.Indyuce.mmoitems.stat.type.ItemStat;
import net.Indyuce.mmoitems.stat.yaml.SyntaxAdapter;
import net.Indyuce.mmoitems.util.HintedString;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.Registry;
import org.bukkit.inventory.meta.ArmorMeta;
import org.bukkit.inventory.meta.trim.ArmorTrim;
import org.bukkit.inventory.meta.trim.TrimMaterial;
import org.bukkit.inventory.meta.trim.TrimPattern;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Objects;
import java.util.stream.Collectors;

/**
 * Both armor trim pattern and material
 *
 * @author Jules
 */
@HasCategory(cat = "item")
@VersionDependant(version = {1, 20})
public class ArmorTrimStat extends ItemStat<ObjectComponent> {
    public ArmorTrimStat() {
        super("ARMOR_TRIM", new String[]{"armor", "skin"});

        setAliases("TRIM");

        setItemMetaSaved(true);
        setGemstoneTransferable(false);

        if (!isEnabled()) return;
        // VERSION DEPENDENT CODE AHEAD!!

        setComponentType(ObjectComponentType.init()
                .addField("Material", StringComponentType
                        .withChoices(Registry.TRIM_MATERIAL.stream().map(mat -> new HintedString(mat.getKey().toString())).collect(Collectors.toList()))
                        .adaptor(ArmorTrimStat::fixNamespacedKey)
                        .icon(Material.LEATHER_CHESTPLATE)
                        .name("Trim Material")
                        .trimdesc("Material to trim your armor with.")
                        .build())
                .addField("Pattern", StringComponentType
                        .withChoices(Registry.TRIM_PATTERN.stream().map(pattern -> new HintedString(pattern.getKey().toString())).collect(Collectors.toList()))
                        .adaptor(ArmorTrimStat::fixNamespacedKey)
                        .icon(Material.LEATHER_CHESTPLATE)
                        .name("Trim Pattern")
                        .trimdesc("Material to trim your armor with.")
                        .build())
                .icon(Material.LEATHER_CHESTPLATE)
                .name("Armor Trim")
                .trimdesc("Options for armor trim.")
                .build());

        // Support for older YML syntaxes
        registerAlternateYAMLSyntax(LEGACY_SYNTAX_MATERIAL);
        registerAlternateYAMLSyntax(LEGACY_SYNTAX_PATTERN);
    }

    @BackwardsCompatibility(version = "7.0")
    private static final SyntaxAdapter LEGACY_SYNTAX_PATTERN = new SyntaxAdapter("trim-pattern", (container, object) -> {

        ObjectModel model = container.getModel(ItemStats.ARMOR_TRIM);
        if (model == null) container.setModel(ItemStats.ARMOR_TRIM, model = new ObjectModel());

        ComponentType<StringModel, StringComponent> patternComponentType = ItemStats.ARMOR_TRIM.getComponentType().getChildType("Pattern");
        StringModel submodel = patternComponentType.fromConfig(object);
        model.getModels().put("Pattern", submodel);
    });

    @BackwardsCompatibility(version = "7.0")
    private static final SyntaxAdapter LEGACY_SYNTAX_MATERIAL = new SyntaxAdapter("trim-material", (container, object) -> {

        ObjectModel model = container.getModel(ItemStats.ARMOR_TRIM);
        if (model == null) container.setModel(ItemStats.ARMOR_TRIM, model = new ObjectModel());

        ComponentType<StringModel, StringComponent> materialComponentType = ItemStats.ARMOR_TRIM.getComponentType().getChildType("Material");
        StringModel submodel = materialComponentType.fromConfig(object);
        model.getModels().put("Material", submodel);
    });

    @Nullable
    @Override
    public ObjectComponent read(ReadMMOItem mmoitem) {
        if (!(mmoitem.getNBT().getItem().getItemMeta() instanceof ArmorMeta)) return null;

        final ArmorMeta meta = (ArmorMeta) mmoitem.getNBT().getItem().getItemMeta();
        ArmorTrim trim = meta.getTrim();
        if (trim == null) return null;

        ObjectComponent component = new ObjectComponentImpl();
        component.set("Material", new StringComponent(trim.getMaterial().getKey().toString()));
        component.set("Pattern", new StringComponent(trim.getPattern().getKey().toString()));
        return component;
    }

    @Override
    public void write(ItemStackBuilder builder, @NotNull ObjectComponent component) {
        if (!(builder.getMeta() instanceof ArmorMeta)) return;

        TrimMaterial material = Registry.TRIM_MATERIAL.get(NamespacedKey.fromString(Objects.requireNonNull(component.get("Material"), "No trim material").getAsString()));
        TrimPattern pattern = Registry.TRIM_PATTERN.get(NamespacedKey.fromString(Objects.requireNonNull(component.get("Pattern"), "No trim pattern").getAsString()));
        if (material == null || pattern == null) return;

        ((ArmorMeta) builder.getMeta()).setTrim(new ArmorTrim(material, pattern));
    }

    public static String fixNamespacedKey(String str) {
        return NamespacedKey.fromString(str.toLowerCase().replace("-", "_")).toString();
    }

    /*

      @Nullable
    @Override
    public HintedString getChoice(String id) {
        return super.getChoice(fixNamespacedKey(id).toString());
    }

    @Override
    public void whenApplied(@NotNull ItemStackBuilder item, @NotNull StringData data) {
        if (!(item.getMeta() instanceof ArmorMeta)) return;

        @Nullable TrimPattern pattern = Registry.TRIM_PATTERN.get(fixNamespacedKey(data.toString()));
        if (pattern == null) return;

        final ArmorMeta meta = (ArmorMeta) item.getMeta();
        final ArmorTrim currentTrim = meta.hasTrim() ? meta.getTrim() : new ArmorTrim(TrimMaterial.AMETHYST, TrimPattern.COAST);
        meta.setTrim(new ArmorTrim(currentTrim.getMaterial(), pattern));
    }

    @Override
    public void whenLoaded(@NotNull ReadMMOItem mmoitem) {
        if (!(mmoitem.getNBT().getItem().getItemMeta() instanceof ArmorMeta)) return;
        final ArmorMeta meta = (ArmorMeta) mmoitem.getNBT().getItem().getItemMeta();
        if (!meta.hasTrim()) return;
        mmoitem.setData(this, new StringData(meta.getTrim().getPattern().getKey().toString()));
    }

     */
}
