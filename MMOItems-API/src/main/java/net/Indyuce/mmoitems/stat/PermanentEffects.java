package net.Indyuce.mmoitems.stat;

import net.Indyuce.mmoitems.MMOItems;
import net.Indyuce.mmoitems.api.item.build.ItemStackBuilder;
import net.Indyuce.mmoitems.api.item.mmoitem.ReadMMOItem;
import net.Indyuce.mmoitems.stat.annotation.HasCategory;
import net.Indyuce.mmoitems.stat.component.builtin.ArrayComponent;
import net.Indyuce.mmoitems.stat.component.builtin.composite.PotionEffectComponent;
import net.Indyuce.mmoitems.stat.component.type.builtin.ArrayComponentType;
import net.Indyuce.mmoitems.stat.type.ItemStat;
import net.Indyuce.mmoitems.util.MMOUtils;
import org.bukkit.Material;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

@HasCategory(cat = "misc")
public class PermanentEffects extends ItemStat<ArrayComponent<PotionEffectComponent>> {
    public PermanentEffects() {
        super("PERM_EFFECTS", new String[]{"!miscellaneous", "!block", "all"});

        setComponentType(ArrayComponentType.arrayOf(Effects.potionEffectComponentType())
                .icon(Material.POTION)
                .name("Permanent Effects")
                .trimdesc("Permanent potion effects granted as long as the item is handheld/worn/equipped.")
                .build());

        setLegacyLanguagePath("perm-effect");

        // TODO dictionary needed with key

        // TODO syntax adapting required
    }

    @Nullable
    @Override
    public ArrayComponent<PotionEffectComponent> read(ReadMMOItem mmoitem) {
        return readJsonFromNbt(mmoitem);
    }

    @Override
    public void write(ItemStackBuilder builder, @NotNull ArrayComponent<PotionEffectComponent> component) {
        List<String> lore = new ArrayList<>();

        String permEffectFormat = getGeneralStatFormat();
        for (PotionEffectComponent effect : component.asList()) {
            lore.add(permEffectFormat
                    .replace("{effect}", MMOItems.plugin.getLanguage().getPotionEffectName(effect.getType())
                            + " " + MMOUtils.intToRoman(effect.getLevel())));
        }

        builder.getLore().insert("perm-effects", lore);

        // Add to NBT
        writeJsonToNbt(builder, component);
    }
}
