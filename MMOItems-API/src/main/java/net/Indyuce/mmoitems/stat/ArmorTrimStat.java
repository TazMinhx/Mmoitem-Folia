package net.Indyuce.mmoitems.stat;

import net.Indyuce.mmoitems.api.item.build.ItemStackBuilder;
import net.Indyuce.mmoitems.api.item.mmoitem.ReadMMOItem;
import net.Indyuce.mmoitems.stat.annotation.HasCategory;
import net.Indyuce.mmoitems.stat.annotation.VersionDependant;
import net.Indyuce.mmoitems.stat.behaviour.GemStoneStat;
import net.Indyuce.mmoitems.stat.component.builtin.ObjectComponent;
import net.Indyuce.mmoitems.stat.component.builtin.ObjectComponentImpl;
import net.Indyuce.mmoitems.stat.component.builtin.StringComponent;
import net.Indyuce.mmoitems.stat.component.type.builtin.ObjectComponentType;
import net.Indyuce.mmoitems.stat.component.type.builtin.StringComponentType;
import net.Indyuce.mmoitems.stat.type.ItemStat;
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
public class ArmorTrimStat extends ItemStat<ObjectComponent> implements GemStoneStat {
    public ArmorTrimStat() {
        super("ARMOR_TRIM", new String[]{"armor", "skin"});

        setAliases("TRIM");

        setItemMetaSaved(true);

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

        // TODO syntax adapter from 'trim-material' and 'trim-pattern' instead. syntax of pre-MI7
    }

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
