package net.Indyuce.mmoitems.stat.component.builtin.composite;

import net.Indyuce.mmoitems.stat.annotation.InvalidComponentKeyException;
import net.Indyuce.mmoitems.stat.component.StatComponent;
import net.Indyuce.mmoitems.stat.component.builtin.IntegerComponent;
import net.Indyuce.mmoitems.stat.component.builtin.ObjectComponent;
import net.Indyuce.mmoitems.stat.component.builtin.StringComponent;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;
import java.util.function.BiConsumer;

public class SoulboundComponent extends ObjectComponent {
    private StringComponent uuid, name;
    private IntegerComponent level;

    private static final String UUID = "UUID";
    private static final String NAME = "Name";
    private static final String LEVEL = "Level";

    public SoulboundComponent() {
        // Empty
    }

    //region API

    public SoulboundComponent(@NotNull Player player, int level) {
        setUniqueId(player.getUniqueId());
        setName(player.getName());
        setLevel(level);
        this.level = new IntegerComponent(level);
    }

    @Nullable
    public UUID getUniqueId() {
        return StringComponent.asUniqueId(uuid);
    }

    public void setUniqueId(@Nullable UUID uniqueId) {
        this.uuid = uniqueId == null ? null : new StringComponent(uniqueId.toString());
    }

    public int getLevel() {
        return IntegerComponent.asInteger(level);
    }

    public void setLevel(int level) {
        this.level = level == 0 ? null : new IntegerComponent(level);
    }

    public String getName() {
        return StringComponent.getValue(name);
    }

    public void setName(@Nullable String name) {
        this.name = name == null ? null : new StringComponent(name);
    }

    //endregion

    //region ObjectComponent Interface

    @Override
    public void set(@NotNull String key, @Nullable StatComponent component) {
        switch (key) {
            case UUID:
                uuid = (StringComponent) component;
                return;
            case NAME:
                name = (StringComponent) component;
                return;
            case LEVEL:
                level = (IntegerComponent) component;
            default:
                throw new InvalidComponentKeyException(this, key);
        }
    }

    @Nullable
    @Override
    public StatComponent get(@NotNull String key) {
        switch (key) {
            case UUID:
                return uuid;
            case NAME:
                return name;
            case LEVEL:
                return level;
            default:
                throw new InvalidComponentKeyException(this, key);
        }
    }

    @Override
    public void forEachComponent(@NotNull BiConsumer<String, StatComponent> action) {
        if (uuid != null) action.accept(UUID, uuid);
        if (name != null) action.accept(NAME, name);
        if (level != null) action.accept(LEVEL, level);
    }

    @Override
    public StatComponent clone() {
        SoulboundComponent clone = new SoulboundComponent();

        clone.uuid = clone(uuid);
        clone.name = clone(name);
        clone.level = clone(level);

        return clone;
    }

    //endregion
}
