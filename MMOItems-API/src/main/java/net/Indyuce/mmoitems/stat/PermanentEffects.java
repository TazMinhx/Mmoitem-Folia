package net.Indyuce.mmoitems.stat;

import net.Indyuce.mmoitems.MMOItems;
import net.Indyuce.mmoitems.api.item.build.ItemStackBuilder;
import net.Indyuce.mmoitems.api.item.mmoitem.ReadMMOItem;
import net.Indyuce.mmoitems.stat.annotation.HasCategory;
import net.Indyuce.mmoitems.stat.component.builtin.composite.PermanentEffectMapComponent;
import net.Indyuce.mmoitems.stat.component.type.builtin.MapComponentType;
import net.Indyuce.mmoitems.stat.component.type.builtin.NumberComponentType;
import net.Indyuce.mmoitems.stat.type.ItemStat;
import net.Indyuce.mmoitems.util.MMOUtils;
import org.bukkit.Material;
import org.bukkit.potion.PotionEffectType;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

@HasCategory(cat = "misc")
public class PermanentEffects extends ItemStat<PermanentEffectMapComponent> {
    public PermanentEffects() {
        super("PERM_EFFECTS", new String[]{"!miscellaneous", "!block", "all"});

        setComponentType(MapComponentType.mapOf(NumberComponentType.integer().build())
                .implementation(PermanentEffectMapComponent::new)
                .icon(Material.POTION)
                .name("Permanent Effects")
                .trimdesc("Permanent potion effects granted as long as the item is handheld/worn/equipped.")
                .build());

        setLegacyLanguagePath("perm-effect");
    }

    @Nullable
    @Override
    public PermanentEffectMapComponent read(ReadMMOItem mmoitem) {
        return readJsonFromNbt(mmoitem);
    }

    @Override
    public void write(ItemStackBuilder builder, @NotNull PermanentEffectMapComponent component) {
        List<String> lore = new ArrayList<>();

        String permEffectFormat = getGeneralStatFormat();
        for (PotionEffectType effect : component.getPotionEffectTypes()) {
            int level = component.getLevel(effect);

            lore.add(permEffectFormat.replace("{effect}",
                    MMOItems.plugin.getLanguage().getPotionEffectName(effect) + " " + MMOUtils.intToRoman(level)));
        }

        builder.getLore().insert("perm-effects", lore);

        // Add to NBT
        writeJsonToNbt(builder, component);
    }
}
