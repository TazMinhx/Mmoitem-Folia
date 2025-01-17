package net.Indyuce.mmoitems.stat.component.builtin.composite;

import net.Indyuce.mmoitems.stat.annotation.InvalidComponentKeyException;
import net.Indyuce.mmoitems.stat.component.StatComponent;
import net.Indyuce.mmoitems.stat.component.builtin.IntegerComponent;
import net.Indyuce.mmoitems.stat.component.builtin.ObjectComponent;
import net.Indyuce.mmoitems.stat.component.builtin.StringComponent;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Collection;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import java.util.function.BiConsumer;

public class GemstoneComponent extends ObjectComponent {
    private StringComponent name;
    private StringComponent uuid;
    private StringComponent mmoitemType;
    private StringComponent mmoitemId;
    private StringComponent socketColor;
    private IntegerComponent level;

    public GemstoneComponent() {

    }

    private static final String NAME = "Name";
    private static final String HISTORIC_UUID = "History";
    private static final String MMOITEM_TYPE = "Type";
    private static final String MMOITEM_ID = "Id";
    private static final String LEVEL = "Level";
    private static final String SOCKET_COLOR = "Color";

    //region API
    @NotNull
    public String getName() {
        return Objects.requireNonNull(name).toString();
    }

    @NotNull
    public UUID getUniqueId() {
        return UUID.fromString(String.valueOf(uuid));
    }

    public void setName(@NotNull String name) {
        this.name = new StringComponent(Objects.requireNonNull(name, "Name cannot be null"));
    }

    public void setUUID(@NotNull UUID uuid) {
        this.uuid = new StringComponent(Objects.requireNonNull(uuid, "UUID cannot be null").toString());
    }

    public int getLevel() {
        return level == null ? 0 : level.getValue();
    }

    //endregion

    //region ObjectComponent Interface

    @Override
    public void set(@NotNull String key, @NotNull StatComponent component) {
        switch (key) {
            case NAME:
                name = (StringComponent) component;
                return;
            case HISTORIC_UUID:
                uuid = (StringComponent) component;
                return;
            case MMOITEM_TYPE:
                mmoitemType = (StringComponent) component;
                return;
            case MMOITEM_ID:
                mmoitemId = (StringComponent) component;
                return;
            case SOCKET_COLOR:
                socketColor = (StringComponent) component;
                return;
            case LEVEL:
                level = (IntegerComponent) component;
                return;
            default:
                throw new InvalidComponentKeyException(this, key);
        }
    }

    @Nullable
    @Override
    public StatComponent get(@NotNull String key) {
        switch (key) {
            case NAME:
                return name;
            case HISTORIC_UUID:
                return uuid;
            case MMOITEM_TYPE:
                return mmoitemType;
            case MMOITEM_ID:
                return mmoitemId;
            case SOCKET_COLOR:
                return socketColor;
            case LEVEL:
                return level;
            default:
                throw new InvalidComponentKeyException(this, key);
        }
    }

    @Override
    public void forEachComponent(@NotNull BiConsumer<String, StatComponent> action) {
        action.accept(NAME, name);
        action.accept(HISTORIC_UUID, uuid);
        if (mmoitemId != null) action.accept(MMOITEM_ID, mmoitemId);
        if (mmoitemType != null) action.accept(MMOITEM_TYPE, mmoitemType);
        if (socketColor != null) action.accept(SOCKET_COLOR, socketColor);
        if (level != null) action.accept(LEVEL, level);
    }

    @NotNull
    @Override
    public Collection<String> getComponentKeys() {
        return List.of(NAME, HISTORIC_UUID, MMOITEM_TYPE, MMOITEM_ID, SOCKET_COLOR, LEVEL);
    }

    //endregion
}

