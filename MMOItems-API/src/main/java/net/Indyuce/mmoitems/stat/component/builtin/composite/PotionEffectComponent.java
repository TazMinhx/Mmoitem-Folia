package net.Indyuce.mmoitems.stat.component.builtin.composite;

import net.Indyuce.mmoitems.stat.component.StatComponent;
import net.Indyuce.mmoitems.stat.component.builtin.ObjectComponent;
import org.bukkit.potion.PotionEffect;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Collection;
import java.util.List;
import java.util.function.BiConsumer;

public class PotionEffectComponent extends ObjectComponent {
    // TODO

    public PotionEffectComponent(PotionEffect bukkit) {

    }

    @Override
    public void set(@NotNull String key, @NotNull StatComponent component) {
        throw new RuntimeException("not implemented");
    }

    @Nullable
    @Override
    public StatComponent get(@NotNull String key) {
        throw new RuntimeException("not implemented");
    }

    @Override
    public void forEachComponent(@NotNull BiConsumer<String, StatComponent> action) {
        throw new RuntimeException("not implemented");
    }

    @NotNull
    @Override
    public Collection<String> getComponentKeys() {
        return List.of();
    }

    public PotionEffect toBukkit() {
        throw new RuntimeException("not implemented");
    }
}
