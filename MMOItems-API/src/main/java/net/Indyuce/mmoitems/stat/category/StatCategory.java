package net.Indyuce.mmoitems.stat.category;

import net.Indyuce.mmoitems.stat.type.ItemStat;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class StatCategory {
    private final String id, name, loreTag;

    /**
     * When set to true, this stat category will have its own edition UI.
     * This is useful for categories containing many stats, which quickly
     * becomes ugly when browsing through the item editor UI.
     */
    private final boolean specificUi;

    /**
     * Just like stats
     */
    private final List<ItemStat<?, ?>> statCache = new ArrayList<>();

    public StatCategory(String id, String name, String loreTag) {
        this(id, name, loreTag, false);
    }

    /**
     * @param id      Internal identifier of stat category. Must be unique
     * @param name    Name used to identify the category in the item browser
     * @param loreTag Lore tag added to stats with the given category
     */
    public StatCategory(String id, String name, String loreTag, boolean specificUi) {
        this.id = id;
        this.name = name;
        this.loreTag = loreTag;
        this.specificUi = specificUi;
    }

    @NotNull
    public String getId() {
        return id;
    }

    @NotNull
    public String getName() {
        return name;
    }

    @NotNull
    public String getLoreTag() {
        return loreTag;
    }

    public boolean hasSpecificUi() {
        return specificUi;
    }

    @NotNull
    public List<ItemStat<?, ?>> getStatCache() {
        return statCache;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        StatCategory category = (StatCategory) o;
        return Objects.equals(id, category.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
