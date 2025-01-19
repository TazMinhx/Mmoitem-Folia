package net.Indyuce.mmoitems.stat;

import io.lumine.mythic.lib.util.Lazy;
import net.Indyuce.mmoitems.api.item.build.ItemStackBuilder;
import net.Indyuce.mmoitems.api.item.mmoitem.ReadMMOItem;
import net.Indyuce.mmoitems.stat.annotation.HasCategory;
import net.Indyuce.mmoitems.stat.component.builtin.composite.ShieldStyleComponent;
import net.Indyuce.mmoitems.stat.component.type.ComponentType;
import net.Indyuce.mmoitems.stat.component.type.builtin.ArrayComponentType;
import net.Indyuce.mmoitems.stat.component.type.builtin.ObjectComponentType;
import net.Indyuce.mmoitems.stat.component.type.builtin.StringComponentType;
import net.Indyuce.mmoitems.stat.type.ItemStat;
import net.Indyuce.mmoitems.util.HintedString;
import org.bukkit.DyeColor;
import org.bukkit.Material;
import org.bukkit.block.Banner;
import org.bukkit.block.banner.Pattern;
import org.bukkit.block.banner.PatternType;
import org.bukkit.inventory.meta.BlockStateMeta;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@HasCategory(cat = "item")
public class ShieldPatternStat extends ItemStat<ShieldStyleComponent> {

    private static final Lazy<List<HintedString>> PATTERN_TYPE_NAMES = Lazy.of(() -> Arrays.stream(PatternType.values())
            .map(t -> new HintedString(t.name()))
            .collect(Collectors.toList()));

    public ShieldPatternStat() {
        super("SHIELD_PATTERN", null);

        ComponentType<?, ?> layerComponentType = ObjectComponentType.init()
                .addField("Pattern", StringComponentType.fromEnum(PatternType::valueOf, PATTERN_TYPE_NAMES).build())
                .addField("Color", ObjectComponentType.color().build())
                .inputable(true)
                .build();

        setComponentType(ObjectComponentType.init()
                .addField("Color", ObjectComponentType.color()
                        .icon(Material.RED_WOOL)
                        .name("Base Color")
                        .trimdesc("The base/background color of your shield.")
                        .build())

                .addField("Layers", ArrayComponentType.arrayOf(layerComponentType)
                        .icon(Material.SHIELD)
                        .name("Layers")
                        .trimdesc("Edit pattern layers here")
                        .flattened(true)
                        .build())

                .icon(Material.SHIELD)
                .name("Shield Style")
                .trimdesc("The base color and patterns applied onto your shield.")
                .build());

        // Shield pattern is already saved in the item meta.
        setItemMetaSaved(true);

        setCompatibleMaterials(Material.SHIELD);

    }

    /*
        // TODO need a YAML syntax adapter. layers are at the same level as color, as if array 'Layers' did not exist
    @Override
    public ShieldPatternData whenInitialized(Object object) {
        Validate.isTrue(object instanceof ConfigurationSection, "Must specify a config section");
        ConfigurationSection config = (ConfigurationSection) object;

        ShieldPatternData shieldPattern = new ShieldPatternData(
                config.contains("color") ? DyeColor.valueOf(config.getString("color").toUpperCase().replace("-", "_").replace(" ", "_")) : null);

        // Apply patterns
        for (String key : config.getKeys(false))
            if (!key.equalsIgnoreCase("color")) {
                String format = config.getString(key + ".pattern").toUpperCase().replace("-", "_").replace(" ", "_");
                PatternType type = PatternType.valueOf(format);

                format = config.getString(key + ".color").toUpperCase().replace("-", "_").replace(" ", "_");
                DyeColor color = DyeColor.valueOf(format);

                shieldPattern.add(new Pattern(color, type));
            }

        return shieldPattern;
    }
    */

    @Override
    public void write(ItemStackBuilder builder, @NotNull ShieldStyleComponent component) {
        BlockStateMeta meta = (BlockStateMeta) builder.getMeta();
        Banner banner = (Banner) meta.getBlockState();

        // Base color
        DyeColor baseColor = component.getBaseColor();
        if (baseColor != null) banner.setBaseColor(baseColor);

        // Patterns
        List<Pattern> patterns = component.patternsToBukkit();
        if (!patterns.isEmpty()) banner.setPatterns(patterns);

        ((BlockStateMeta) builder.getMeta()).setBlockState(banner);
        builder.getMeta().addItemFlags(HidePotionEffects.ITEM_FLAG);
    }

    @Nullable
    @Override
    public ShieldStyleComponent read(ReadMMOItem mmoitem) {
        if (mmoitem.getNBT().getItem().getItemMeta() instanceof BlockStateMeta
                && ((BlockStateMeta) mmoitem.getNBT().getItem().getItemMeta()).hasBlockState()
                && ((BlockStateMeta) mmoitem.getNBT().getItem().getItemMeta()).getBlockState() instanceof Banner) {

            // Load block state from meta
            Banner banner = (Banner) ((BlockStateMeta) mmoitem.getNBT().getItem().getItemMeta()).getBlockState();

            // Read as component
            return new ShieldStyleComponent(banner);
        }

        return null;
    }
}
