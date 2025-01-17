package net.Indyuce.mmoitems.stat.component.builtin.composite;

import net.Indyuce.mmoitems.stat.annotation.InvalidComponentKeyException;
import net.Indyuce.mmoitems.stat.component.StatComponent;
import net.Indyuce.mmoitems.stat.component.builtin.ArrayComponent;
import net.Indyuce.mmoitems.stat.component.builtin.ObjectComponent;
import net.Indyuce.mmoitems.stat.component.builtin.StringComponent;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Collection;
import java.util.List;
import java.util.function.BiConsumer;

public class GemstonesComponent extends ObjectComponent {
    private ArrayComponent<GemstoneComponent> gemstones;
    private ArrayComponent<StringComponent> sockets;

    private static final String SOCKETS = "EmptySlots";
    private static final String GEMSTONES = "Gemstones";

    public void setGemstones(@Nullable ArrayComponent<GemstoneComponent> gemstones) {
        this.gemstones = gemstones;
    }

    public void setSockets(@Nullable ArrayComponent<StringComponent> sockets) {
        this.sockets = sockets;
    }

    @Nullable
    public ArrayComponent<GemstoneComponent> getGemstones() {
        return gemstones;
    }

    @Nullable
    public ArrayComponent<StringComponent> getSockets() {
        return sockets;
    }

    @Override
    public void set(@NotNull String key, @NotNull StatComponent component) {
        switch (key) {
            case SOCKETS:
                sockets = (ArrayComponent<StringComponent>) component;
                return;
            case GEMSTONES:
                gemstones = (ArrayComponent<GemstoneComponent>) component;
                return;
            default:
                throw new InvalidComponentKeyException(this, key);
        }
    }

    @Nullable
    @Override
    public StatComponent get(@NotNull String key) {
        switch (key) {
            case SOCKETS:
                return sockets;
            case GEMSTONES:
                return gemstones;
            default:
                throw new InvalidComponentKeyException(this, key);
        }
    }

    @Override
    public void forEachComponent(@NotNull BiConsumer<String, StatComponent> action) {
        if (sockets != null) action.accept(SOCKETS, sockets);
        if (gemstones != null) action.accept(GEMSTONES, gemstones);
    }

    @NotNull
    @Override
    public Collection<String> getComponentKeys() {
        return List.of(SOCKETS, GEMSTONES);
    }
}
