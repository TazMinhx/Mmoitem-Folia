package net.Indyuce.mmoitems.stat;

import io.lumine.mythic.lib.api.item.ItemTag;
import io.lumine.mythic.lib.api.util.AltChar;
import net.Indyuce.mmoitems.api.item.build.ItemStackBuilder;
import net.Indyuce.mmoitems.api.item.mmoitem.ReadMMOItem;
import net.Indyuce.mmoitems.stat.annotation.HasCategory;
import net.Indyuce.mmoitems.stat.component.type.builtin.ObjectComponentType;
import net.Indyuce.mmoitems.stat.data.ColorData;
import net.Indyuce.mmoitems.stat.type.ItemStat;
import org.apache.commons.lang.NotImplementedException;
import org.apache.commons.lang.Validate;
import org.bukkit.ChatColor;
import org.bukkit.Color;
import org.bukkit.Material;
import org.bukkit.inventory.meta.PotionMeta;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@HasCategory(cat = "item")
public class PotionColor extends ItemStat<ColorData, ColorData> {
    public PotionColor() {
        super("POTION_COLOR",
                new String[0]);

        setComponentType(ObjectComponentType.color()
                .setName("Potion Color")
                .setIcon(Material.POTION)
                .trimLore("The potion of your color. It is purely a cosmetic option and has no effect whatsoever on the potion effects.")
                .build());

        setCompatibleMaterials(Material.POTION, Material.SPLASH_POTION, Material.LINGERING_POTION, Material.TIPPED_ARROW);
    }

    @Override
    public ColorData whenInitialized(Object object) {
        Validate.isTrue(object instanceof String, "Must specify a string");
        return new ColorData((String) object);
    }

    @Override
    public void whenLoaded(@NotNull ReadMMOItem mmoitem) {
        if (!(mmoitem.getNBT().getItem().getItemMeta() instanceof PotionMeta))
            return;

        final Color color = ((PotionMeta) mmoitem.getNBT().getItem().getItemMeta()).getColor();
        if (color != null)
            mmoitem.setData(this, new ColorData(color));
    }

    @Nullable
    @Override
    public ColorData getLoadedNBT(@NotNull ArrayList<ItemTag> storedTags) {
        throw new RuntimeException("will be supported through components");
    }

    public void whenDisplayed(List<String> lore, Optional<ColorData> statData) {

        lore.add(statData.isPresent() ? ChatColor.GREEN + statData.get().toString() : ChatColor.RED + "Uncolored");

        lore.add("");
        lore.add(ChatColor.YELLOW + AltChar.listDash + " Click to change this value.");
        lore.add(ChatColor.YELLOW + AltChar.listDash + " Right click to remove the potion color.");
    }

    @NotNull
    @Override
    public ColorData getClearStatData() {
        return new ColorData(0, 0, 0);
    }

    @Override
    public void whenApplied(@NotNull ItemStackBuilder item, @NotNull ColorData data) {
        if (item.getItemStack().getType().name().contains("POTION") || item.getItemStack().getType() == Material.TIPPED_ARROW)
            ((PotionMeta) item.getMeta()).setColor(data.getColor());
    }

    @NotNull
    @Override
    public ArrayList<ItemTag> getAppliedNBT(@NotNull ColorData data) {
        throw new RuntimeException("will be supported through components");
    }
}
