package net.Indyuce.mmoitems.stat.component.builtin.composite;

import net.Indyuce.mmoitems.stat.component.builtin.IntegerComponent;
import net.Indyuce.mmoitems.stat.component.builtin.MapComponent;
import net.Indyuce.mmoitems.stat.component.builtin.NumberComponent;
import org.bukkit.potion.PotionEffectType;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;

public class PermanentEffectMapComponent extends MapComponent<NumberComponent> {

    //region API

    public int getLevel(@NotNull PotionEffectType potionEffectType) {
        NumberComponent found = super.asMap().get(potionEffectType.getKey().toString());
        return found == null ? 0 : found.intValue();
    }

    public void setLevel(@NotNull PotionEffectType potionEffectType, int level) {
        if (level == 0) super.asMap().remove(potionEffectType.getKey().toString());
        else super.asMap().put(potionEffectType.getKey().toString(), new IntegerComponent(level));
    }

    @NotNull
    public List<PotionEffectType> getPotionEffectTypes() {
        List<PotionEffectType> enchantments = new ArrayList<>();
        for (String key : asMap().keySet()) enchantments.add(PotionEffectType.getByName(key));
        return enchantments;
    }

    //endregion

    @Override
    public PermanentEffectMapComponent clone() {
        PermanentEffectMapComponent clone = new PermanentEffectMapComponent();

        asMap().forEach((key, val) -> clone.asMap().put(key, (NumberComponent) val.clone()));

        return clone;
    }
}
