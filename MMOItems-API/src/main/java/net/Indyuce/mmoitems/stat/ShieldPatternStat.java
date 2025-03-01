package net.Indyuce.mmoitems.stat;

import io.lumine.mythic.lib.util.Lazy;
import io.lumine.mythic.lib.UtilityMethods;
import io.lumine.mythic.lib.api.item.ItemTag;
import io.lumine.mythic.lib.api.util.AltChar;
import io.lumine.mythic.lib.util.annotation.BackwardsCompatibility;
import net.Indyuce.mmoitems.ItemStats;
import net.Indyuce.mmoitems.MMOItems;
import net.Indyuce.mmoitems.api.edition.StatEdition;
import net.Indyuce.mmoitems.api.item.build.ItemStackBuilder;
import net.Indyuce.mmoitems.api.item.mmoitem.ReadMMOItem;
import net.Indyuce.mmoitems.stat.annotation.HasCategory;
import net.Indyuce.mmoitems.stat.component.builtin.composite.ShieldLayerComponent;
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
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.event.inventory.InventoryAction;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.meta.BlockStateMeta;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Arrays;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@HasCategory(cat = "item")
public class ShieldPatternStat extends ItemStat<ShieldStyleComponent> {

    private static final Lazy<List<HintedString>> PATTERN_TYPE_NAMES = Lazy.of(() -> Arrays.stream(PatternType.values())
            .map(t -> new HintedString(t.name()))
            .collect(Collectors.toList()));

    // TODO fix usage of this method for backwards compatibility
    @BackwardsCompatibility(version = "1.21.2")
    private final Method PatternType__valueOf, PatternType__name;

    public ShieldPatternStat() {
        super("SHIELD_PATTERN", null);

        ComponentType<?, ?> layerComponentType = ObjectComponentType.init()
                .implementation(ShieldLayerComponent::new)
                .addField("Pattern", StringComponentType.fromEnum(PatternType::valueOf, PATTERN_TYPE_NAMES).build())
                .addField("Color", StringComponentType.dyeColor().build())
                .inputable(true)
                .build();

        setComponentType(ObjectComponentType.init()
                .implementation(ShieldStyleComponent::new)

                .addField("Color", StringComponentType.dyeColor()
                        .icon(Material.RED_WOOL)
                        .name("Base Color")
                        .trimdesc("The base/background color of your shield.")
                        .build())

                .addField("Layers", ArrayComponentType.arrayOf(layerComponentType)
                        .validateConfigKeys(key -> !key.equals("color")) // Syntax backwards compatibility
                        .icon(Material.SHIELD)
                        .name("Layers")
                        .trimdesc("Edit pattern layers here")
                        .flattened(true) // Syntax backwards compatibility
                        .build())

                .icon(Material.SHIELD)
                .name("Shield Style")
                .trimdesc("The base color and patterns applied onto your shield.")
                .build());

        // Shield pattern is already saved in the item meta.
        setItemMetaSaved(true);

        setCompatibleMaterials(Material.SHIELD);

        try {
            PatternType__valueOf = PatternType.class.getDeclaredMethod("valueOf", String.class);
            PatternType__name = PatternType.class.getMethod("name");
        } catch (Exception exception) {
            throw new RuntimeException("Reflection error: " + exception.getMessage());
        }
    }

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
