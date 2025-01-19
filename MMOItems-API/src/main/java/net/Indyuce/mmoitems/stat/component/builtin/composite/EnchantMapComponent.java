package net.Indyuce.mmoitems.stat.component.builtin.composite;

import net.Indyuce.mmoitems.stat.Enchants;
import net.Indyuce.mmoitems.stat.component.builtin.IntegerComponent;
import net.Indyuce.mmoitems.stat.component.builtin.MapComponent;
import net.Indyuce.mmoitems.stat.component.builtin.NumberComponent;
import org.bukkit.enchantments.Enchantment;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;

public class EnchantMapComponent extends MapComponent<NumberComponent> {

    //region API

    public int getLevel(@NotNull Enchantment enchantment) {
        NumberComponent found = super.asMap().get(enchantment.getKey().toString());
        return found == null ? 0 : found.intValue();
    }

    public void setLevel(@NotNull Enchantment enchantment, int level) {
        if (level == 0) super.asMap().remove(enchantment.getKey().toString());
        else super.asMap().put(enchantment.getKey().toString(), new IntegerComponent(level));
    }

    @NotNull
    public List<Enchantment> getEnchants() {
        List<Enchantment> enchantments = new ArrayList<>();
        for (String key : asMap().keySet()) enchantments.add(Enchants.getEnchant(key));
        return enchantments;
    }

    //endregion

    @Override
    public EnchantMapComponent clone() {
        EnchantMapComponent clone = new EnchantMapComponent();

        asMap().forEach((key, val) -> clone.asMap().put(key, (NumberComponent) val.clone()));

        return clone;
    }
}
