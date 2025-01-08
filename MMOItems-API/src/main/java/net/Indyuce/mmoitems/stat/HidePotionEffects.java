package net.Indyuce.mmoitems.stat;

import io.lumine.mythic.lib.UtilityMethods;
import io.lumine.mythic.lib.util.annotation.BackwardsCompatibility;
import net.Indyuce.mmoitems.api.item.build.ItemStackBuilder;
import net.Indyuce.mmoitems.api.item.mmoitem.ReadMMOItem;
import net.Indyuce.mmoitems.stat.annotation.HasCategory;
import net.Indyuce.mmoitems.stat.component.builtin.BooleanComponent;
import net.Indyuce.mmoitems.stat.type.BooleanStat;
import org.bukkit.Material;
import org.bukkit.inventory.ItemFlag;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Arrays;

@HasCategory(cat = "tooltip")
public class HidePotionEffects extends BooleanStat {
    public HidePotionEffects() {
        super("HIDE_POTION_EFFECTS", Material.POTION, "Hide Additional Tooltips",
                "Hides potion effects & additional vanilla tooltips from the item lore.",
                null);

        setCompatibleMaterials(Material.POTION, Material.SPLASH_POTION, Material.LINGERING_POTION, Material.TIPPED_ARROW);

        setDisplayInLore(false);
    }

    @BackwardsCompatibility(version = "1.20.5")
    public static final ItemFlag ITEM_FLAG = UtilityMethods.resolveField(ItemFlag::valueOf,
            () -> Arrays.stream(ItemFlag.values()).findAny().get(),
            "HIDE_ADDITIONAL_TOOLTIP", "HIDE_POTION_EFFECTS");

    @Override
    public void write(ItemStackBuilder builder, @NotNull BooleanComponent component) {
        if (component.getValue()) builder.getMeta().addItemFlags(ITEM_FLAG);
    }

    @Nullable
    @Override
    public BooleanComponent read(ReadMMOItem mmoitem) {
        return mmoitem.getNBT().getItem().getItemMeta().hasItemFlag(ITEM_FLAG) ? new BooleanComponent(true) : null;
    }
}
