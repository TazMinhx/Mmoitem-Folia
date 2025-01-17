package net.Indyuce.mmoitems.stat.component.builtin.composite;

import net.Indyuce.mmoitems.stat.Enchants;
import net.Indyuce.mmoitems.stat.annotation.InvalidComponentKeyException;
import net.Indyuce.mmoitems.stat.component.StatComponent;
import net.Indyuce.mmoitems.stat.component.builtin.IntegerComponent;
import net.Indyuce.mmoitems.stat.component.builtin.NumberComponent;
import net.Indyuce.mmoitems.stat.component.builtin.ObjectComponent;
import net.Indyuce.mmoitems.stat.component.builtin.StringComponent;
import org.bukkit.enchantments.Enchantment;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Arrays;
import java.util.Collection;
import java.util.function.BiConsumer;

@Deprecated
public class EnchantComponent extends ObjectComponent {
    private StringComponent enchant;
    private IntegerComponent level;

    private static final String ENCHANT = "Enchant";
    private static final String LEVEL = "Level";

    public EnchantComponent() {
        // Empty constructor
    }

    public EnchantComponent(@Nullable Enchantment enchant, int level) {
        setEnchant(enchant);
        setLevel(level);
    }

    //region API

    @Nullable
    public Enchantment getEnchant() {
        return enchant == null ? null : Enchants.getEnchant(enchant.toString());
    }

    public void setEnchant(@Nullable Enchantment enchant) {
        this.enchant = enchant == null ? null : new StringComponent(enchant.getKey().toString());
    }

    public int getLevel() {
        return level.getValue();
    }

    public void setLevel(int level) {
        this.level = level == 0 ? null : new IntegerComponent(level);
    }

    //endregion

    //region ObjectComponent Interface

    @Override
    public void set(@NotNull String key, @NotNull StatComponent component) {
        switch (key) {
            case ENCHANT:
                enchant = (StringComponent) component;
                return;
            case LEVEL:
                level = new IntegerComponent(((NumberComponent) component).intValue());
                return;
            default:
                throw new InvalidComponentKeyException(this, key);
        }
    }

    @Nullable
    @Override
    public StatComponent get(@NotNull String key) {
        switch (key) {
            case ENCHANT:
                return enchant;
            case LEVEL:
                return level;
            default:
                throw new InvalidComponentKeyException(this, key);
        }
    }

    @Override
    public void forEachComponent(@NotNull BiConsumer<String, StatComponent> action) {
        if (enchant != null) action.accept("Enchant", enchant);
        if (level != null) action.accept("Level", level);
    }

    @NotNull
    @Override
    public Collection<String> getComponentKeys() {
        return Arrays.asList("enchant", "level");
    }


    @Override
    public StatComponent clone() {
        EnchantComponent clone = new EnchantComponent();

        clone.enchant = StatComponent.clone(enchant);
        clone.level = StatComponent.clone(level);

        return clone;
    }

    //endregion
}
