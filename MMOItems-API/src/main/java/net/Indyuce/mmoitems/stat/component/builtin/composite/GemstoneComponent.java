package net.Indyuce.mmoitems.stat.component.builtin.composite;

import net.Indyuce.mmoitems.api.item.mmoitem.LiveMMOItem;
import net.Indyuce.mmoitems.stat.annotation.InvalidComponentKeyException;
import net.Indyuce.mmoitems.stat.component.StatComponent;
import net.Indyuce.mmoitems.stat.component.builtin.IntegerComponent;
import net.Indyuce.mmoitems.stat.component.builtin.ObjectComponent;
import net.Indyuce.mmoitems.stat.component.builtin.StringComponent;
import net.Indyuce.mmoitems.util.MMOUtils;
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
        // Nothing
    }

    public GemstoneComponent(@NotNull LiveMMOItem gemStoneMMOItem, @Nullable String color) {
        this(gemStoneMMOItem, color, UUID.randomUUID());
    }

    public GemstoneComponent(@NotNull LiveMMOItem gemStoneMMOItem, @Nullable String color, @NotNull UUID forcedHistoryUUID) {
        setName(MMOUtils.getDisplayName(gemStoneMMOItem.getNBT().getItem()));
        setUniqueId(forcedHistoryUUID);  // Generate own historic UUID
        setItemId(gemStoneMMOItem.getId());
        setItemType(gemStoneMMOItem.getType().getId());
        setSocketColor(color);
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

    public void setUniqueId(@NotNull UUID uuid) {
        this.uuid = new StringComponent(Objects.requireNonNull(uuid, "UUID cannot be null").toString());
    }

    /**
     * This is at which level (of the item) the gemstone was placed onto the item.
     * <p>A null level means this gem does not scale.</p>
     * <p></p>
     * For scaling purposes of stat {@link net.Indyuce.mmoitems.stat.GemUpgradeScaling}
     */
    @Nullable
    public Integer getLevel() {
        return level == null ? null : level.getValue();
    }

    public void setLevel(@Nullable Integer level) {
        this.level = level == null ? null : new IntegerComponent(level);
    }

    @Nullable
    public String getSocketColor() {
        return socketColor == null ? null : socketColor.getValue();
    }

    public void setSocketColor(@Nullable String socketColor) {
        this.socketColor = socketColor == null ? null : new StringComponent(socketColor);
    }

    public boolean isScaling() {
        return level != null;
    }

    @Nullable
    public String getItemId() {
        return StringComponent.getValue(mmoitemId);
    }

    public void setItemId(@Nullable String mmoitemId) {
        this.mmoitemId = mmoitemId == null ? null : new StringComponent(mmoitemId);
    }

    @Nullable
    public String getItemType() {
        return StringComponent.getValue(mmoitemType);
    }

    public void setItemType(String mmoitemType) {
        this.mmoitemType = mmoitemType == null ? null : new StringComponent(mmoitemType);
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

    @Override
    public StatComponent clone() {
        GemstoneComponent clone = new GemstoneComponent();

        clone.name = StatComponent.clone(name);
        clone.uuid = StatComponent.clone(uuid);
        clone.mmoitemType = StatComponent.clone(mmoitemType);
        clone.mmoitemId = StatComponent.clone(mmoitemId);
        clone.socketColor = StatComponent.clone(socketColor);
        clone.level = StatComponent.clone(level);

        return clone;
    }

    //endregion
}

