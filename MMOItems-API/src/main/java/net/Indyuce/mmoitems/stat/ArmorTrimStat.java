package net.Indyuce.mmoitems.stat;

import net.Indyuce.mmoitems.api.item.build.ItemStackBuilder;
import net.Indyuce.mmoitems.api.item.mmoitem.ReadMMOItem;
import net.Indyuce.mmoitems.stat.annotation.HasCategory;
import net.Indyuce.mmoitems.stat.annotation.VersionDependant;
import net.Indyuce.mmoitems.stat.behaviour.GemStoneStat;
import net.Indyuce.mmoitems.stat.component.type.ComponentType;
import net.Indyuce.mmoitems.stat.component.type.builtin.ObjectComponentType;
import net.Indyuce.mmoitems.stat.component.type.builtin.StringComponentType;
import net.Indyuce.mmoitems.stat.data.StringData;
import net.Indyuce.mmoitems.stat.type.StringStat;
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

import java.util.stream.Collectors;

/**
 * @author Jules
 */
@HasCategory(cat = "item")
@VersionDependant(version = {1, 20})
public class ArmorTrimStat extends StringStat implements GemStoneStat {
    public ArmorTrimStat() {
        super("ARMOR_TRIM", new String[]{"armor", "skin"});

        setAliases("TRIM");

        if (!isEnabled()) return;
        // VERSION DEPENDENT CODE AHEAD!!

        ComponentType<?, ?> trimMaterialSubtype = StringComponentType
                .withChoices(Registry.TRIM_MATERIAL.stream().map(mat -> new HintedString(mat.getKey().toString())).collect(Collectors.toList()))
                .adaptor(ArmorTrimStat::fixNamespacedKey)
                .setIcon(Material.LEATHER_CHESTPLATE)
                .setName("Trim Material")
                .trimLore("Material to trim your armor with.")
                .build();

        ComponentType<?, ?> trimPatternSubtype = StringComponentType
                .withChoices(Registry.TRIM_PATTERN.stream().map(pattern -> new HintedString(pattern.getKey().toString())).collect(Collectors.toList()))
                .adaptor(ArmorTrimStat::fixNamespacedKey)
                .setIcon(Material.LEATHER_CHESTPLATE)
                .setName("Trim Pattern")
                .trimLore("Material to trim your armor with.")
                .build();

        setComponentType(ObjectComponentType.object()
                .addField("material", trimMaterialSubtype)
                .addField("pattern", trimPatternSubtype)
                .setIcon(Material.LEATHER_CHESTPLATE)
                .setName("Armor Trim")
                .trimLore("Options for armor trim.")
                .build());

        // TODO legacy config adapter from 'trim-material' and 'trim-pattern' instead.
    }

    public static String fixNamespacedKey(String str) {
        return NamespacedKey.fromString(str.toLowerCase().replace("-", "_")).toString();
    }

    @Override
    public void whenApplied(@NotNull ItemStackBuilder item, @NotNull StringData data) {
        if (!(item.getMeta() instanceof ArmorMeta)) return;

        @Nullable TrimMaterial material = Registry.TRIM_MATERIAL.get(NamespacedKey.fromString(data.toString().toLowerCase()));
        if (material == null) return;

        final ArmorMeta meta = (ArmorMeta) item.getMeta();
        final ArmorTrim currentTrim = meta.hasTrim() ? meta.getTrim() : new ArmorTrim(TrimMaterial.AMETHYST, TrimPattern.COAST);
        meta.setTrim(new ArmorTrim(material, currentTrim.getPattern()));
    }

    @Override
    public void whenLoaded(@NotNull ReadMMOItem mmoitem) {
        if (!(mmoitem.getNBT().getItem().getItemMeta() instanceof ArmorMeta)) return;
        final ArmorMeta meta = (ArmorMeta) mmoitem.getNBT().getItem().getItemMeta();
        if (!meta.hasTrim()) return;
        mmoitem.setData(this, new StringData(meta.getTrim().getMaterial().getKey().toString()));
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
