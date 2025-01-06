package net.Indyuce.mmoitems.stat.component.builtin.api;

import net.Indyuce.mmoitems.stat.component.StatComponent;
import net.Indyuce.mmoitems.stat.component.builtin.DoubleComponent;
import net.Indyuce.mmoitems.stat.component.builtin.ObjectComponent;
import net.Indyuce.mmoitems.stat.component.builtin.SimpleComponent;
import org.bukkit.enchantments.Enchantment;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Arrays;
import java.util.Collection;
import java.util.function.BiConsumer;

@Deprecated
public class EnchantComponent extends ObjectComponent {
    private SimpleComponent<Enchantment> enchant;
    private DoubleComponent level;

    @Override
    public void set(@NotNull String key, @NotNull StatComponent component) {
        switch (key) {
            case "level":
                level = (DoubleComponent) component;
            case "enchant":
                enchant = (SimpleComponent<Enchantment>) component;
        }
    }

    public Enchantment getEnchant() {
        return enchant.getValue();
    }

    public int getLevel() {
        return (int) Math.round(level.getValue());
    }

    @Nullable
    @Override
    public StatComponent get(@NotNull String key) {
        switch (key) {
            case "enchant":
                return enchant;
            case "level":
                return level;
            default:
                return null;
        }
    }

    @Override
    public void forEachComponent(@NotNull BiConsumer<String, StatComponent> action) {
        action.accept("enchant", enchant);
        action.accept("level", level);
    }

    @NotNull
    @Override
    public Collection<String> getComponentKeys() {
        return Arrays.asList("enchant", "level");
    }
}
