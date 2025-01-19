package net.Indyuce.mmoitems.stat;

import net.Indyuce.mmoitems.ItemStats;
import net.Indyuce.mmoitems.api.item.build.ItemStackBuilder;
import net.Indyuce.mmoitems.api.item.mmoitem.ReadMMOItem;
import net.Indyuce.mmoitems.api.item.mmoitem.VolatileMMOItem;
import net.Indyuce.mmoitems.stat.annotation.HasCategory;
import net.Indyuce.mmoitems.stat.behaviour.PlayerConsumable;
import net.Indyuce.mmoitems.stat.component.builtin.ArrayComponent;
import net.Indyuce.mmoitems.stat.component.builtin.ObjectComponent;
import net.Indyuce.mmoitems.stat.component.builtin.composite.PotionEffectComponent;
import net.Indyuce.mmoitems.stat.component.type.ComponentType;
import net.Indyuce.mmoitems.stat.component.type.builtin.ArrayComponentType;
import net.Indyuce.mmoitems.stat.component.type.builtin.NumberComponentType;
import net.Indyuce.mmoitems.stat.component.type.builtin.ObjectComponentType;
import net.Indyuce.mmoitems.stat.component.type.builtin.StringComponentType;
import net.Indyuce.mmoitems.stat.data.PotionEffectData;
import net.Indyuce.mmoitems.stat.data.PotionEffectListData;
import net.Indyuce.mmoitems.stat.type.ItemStat;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

@HasCategory(cat = "consumables")
public class Effects extends ItemStat<ArrayComponent<ObjectComponent>> implements PlayerConsumable {
    public Effects() {
        super("EFFECTS", new String[]{"consumable"});

        setComponentType(ArrayComponentType.arrayOf(potionEffectComponentType())
                .icon(Material.POTION)
                .name("Applied Potion Effects")
                .trimdesc("The potion effects the consumable grants when consumed.")
                .build());

        setLegacyLanguagePath("effect");
    }

    @Deprecated
    public static ComponentType<?, ?> potionEffectComponentType() {
        return ObjectComponentType.init()
                .implementation(PotionEffectComponent::new)
                .stringSeparatedStringFormat(" ", false)
                .addField("Type", StringComponentType.potionEffectType()
                        .icon(Material.POTION)
                        .name("Potion Effect Type")
                        .trimdesc("What potion effect is actually being applied, like 'SPEED'").build())
                .addField("Duration", NumberComponentType.decimal()
                        .icon(Material.CLOCK)
                        .name("Potion Effect Duration")
                        .trimdesc("Duration of potion effect, in seconds").build())
                .addField("Level", NumberComponentType.integer()
                        .icon(Material.EXPERIENCE_BOTTLE)
                        .name("Potion Effect Level")
                        .trimdesc("Minimum and default value is 0, maximum value is 255").build())
                .inputable(true)
                .icon(Material.POTION)
                .name(m -> {
                    return "%potion_effect_name%";
                })
                .build();
    }

    @Nullable
    @Override
    public ArrayComponent<ObjectComponent> read(ReadMMOItem mmoitem) {
        return readJsonFromNbt(mmoitem);
    }

    @Override
    public void write(ItemStackBuilder builder, @NotNull ArrayComponent<ObjectComponent> component) {

        /*
        TODO write to lore
        // Process Lore
        List<String> lore = new ArrayList<>();
        String effectFormat = getGeneralStatFormat();
        data.getEffects().forEach(effect -> lore.add(effectFormat
                .replace("{effect}",
                        MMOItems.plugin.getLanguage().getPotionEffectName(effect.getType())
                                + (effect.getLevel() < 2 ? "" : " " + MMOUtils.intToRoman(effect.getLevel())))
                .replace("{duration}", MythicLib.plugin.getMMOConfig().decimal.format(effect.getDuration()))));
        item.getLore().insert("effects", lore);
        */

        // Add tags to item
        writeJsonToNbt(builder, component);
    }

    @Override
    public void onConsume(@NotNull VolatileMMOItem mmo, @NotNull Player player, boolean vanillaEating) {
        // Does it have effects?
        if (!mmo.hasData(ItemStats.EFFECTS))
            return;

        // Get Data
        PotionEffectListData pelData = (PotionEffectListData) mmo.getData(ItemStats.EFFECTS);

        // Apply
        for (PotionEffectData ped : pelData.getEffects()) {
            if (ped == null)
                continue;
            player.removePotionEffect(ped.getType());
            player.addPotionEffect(ped.toEffect());
        }
    }
}
