package net.Indyuce.mmoitems.stat.component.builtin.composite;

import net.Indyuce.mmoitems.stat.annotation.InvalidComponentKeyException;
import net.Indyuce.mmoitems.stat.component.StatComponent;
import net.Indyuce.mmoitems.stat.component.builtin.IntegerComponent;
import net.Indyuce.mmoitems.stat.component.builtin.NumberComponent;
import net.Indyuce.mmoitems.stat.component.builtin.ObjectComponent;
import net.Indyuce.mmoitems.stat.component.builtin.SimpleComponent;
import org.bukkit.enchantments.Enchantment;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Arrays;
import java.util.Collection;
import java.util.function.BiConsumer;

public class EnchantComponent extends ObjectComponent {
    // TODO is this a string component of enchantment component
    private SimpleComponent<Enchantment> enchant;
    private IntegerComponent level;

    @Override
    public void set(@NotNull String key, @NotNull StatComponent component) {
        switch (key) {
            case "Level":
                level = new IntegerComponent(((NumberComponent) component).intValue());
            case "Enchant":
                enchant = (SimpleComponent<Enchantment>) component;
        }
    }

    public Enchantment getEnchant() {
        return enchant.getValue();
    }

    public int getLevel() {
        return level.getValue();
    }

    @Nullable
    @Override
    public StatComponent get(@NotNull String key) {
        switch (key) {
            case "Enchant":
                return enchant;
            case "Level":
                return level;
            default:
                throw new InvalidComponentKeyException();
        }
    }

    @Override
    public void forEachComponent(@NotNull BiConsumer<String, StatComponent> action) {
        action.accept("Enchant", enchant);
        action.accept("Level", level);
    }

    @NotNull
    @Override
    public Collection<String> getComponentKeys() {
        return Arrays.asList("enchant", "level");
    }
}
