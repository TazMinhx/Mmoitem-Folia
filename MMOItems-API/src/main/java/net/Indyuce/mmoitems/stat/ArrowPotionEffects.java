package net.Indyuce.mmoitems.stat;

import io.lumine.mythic.lib.MythicLib;
import net.Indyuce.mmoitems.MMOItems;
import net.Indyuce.mmoitems.api.item.build.ItemStackBuilder;
import net.Indyuce.mmoitems.api.item.mmoitem.ReadMMOItem;
import net.Indyuce.mmoitems.stat.annotation.HasCategory;
import net.Indyuce.mmoitems.stat.component.builtin.ArrayComponent;
import net.Indyuce.mmoitems.stat.component.builtin.ObjectComponent;
import net.Indyuce.mmoitems.stat.component.type.builtin.ArrayComponentType;
import net.Indyuce.mmoitems.stat.type.ItemStat;
import net.Indyuce.mmoitems.util.MMOUtils;
import org.bukkit.Material;
import org.bukkit.potion.PotionEffectType;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

@HasCategory(cat = "misc")
public class ArrowPotionEffects extends ItemStat<ArrayComponent<ObjectComponent>> {
    public ArrowPotionEffects() {
        super("ARROW_POTION_EFFECTS", new String[]{"bow", "crossbow"});

        setComponentType(ArrayComponentType.arrayOf(Effects.potionEffectComponentType())
                .icon(Material.TIPPED_ARROW)
                .name("Arrow Potion Effects")
                .trimdesc("The effects to be applied when entities are shot by this bow")
                .build());
    }

    @Nullable
    @Override
    public ArrayComponent<ObjectComponent> read(ReadMMOItem mmoitem) {
        return readJsonFromNbt(mmoitem);
    }

    @Override
    public void write(ItemStackBuilder builder, @NotNull ArrayComponent<ObjectComponent> component) {
        List<String> lore = new ArrayList<>();

        String permEffectFormat = getGeneralStatFormat();

        for (ObjectComponent effect : component.asList()) {
            PotionEffectType type = PotionEffectType.getByName(effect.get("type").getAsString());
            int level = effect.get("level").getAsInteger();
            double duration = effect.get("duration").getAsDouble();

            lore.add(permEffectFormat.replace("{effect}",
                    MMOItems.plugin.getLanguage().getPotionEffectName(type)
                            + " " + MMOUtils.intToRoman(level)
                            + "(" + MythicLib.plugin.getMMOConfig().decimal.format(duration) + "s)"));
        }

        builder.getLore().insert(getPath(), lore);

        writeJsonToNbt(builder, component);
    }
}
